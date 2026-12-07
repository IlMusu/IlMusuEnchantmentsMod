package com.ilmusu.musuen.mixins.mixin;

import net.minecraft.util.Prediction;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.PlayerDropInventoryCallback;
import com.ilmusu.musuen.mixins.interfaces._IPlayerPockets;
import com.ilmusu.musuen.networking.messages.PocketsLevelMessage;
import com.ilmusu.musuen.networking.messages.PocketsToggleMessage;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(Player.class)
public abstract class PlayerWithPockets implements _IPlayerPockets
{
    // The inventory containing the items in the pockets
    @Unique private final SimpleContainer pockets = new SimpleContainer(20);
    // The slots in the player inventory, they need to be stored because the indexes might change
    @Unique private final List<PocketSlot> slots = new ArrayList<>(20);

    // The current level of pockets
    @Unique private int pocketsLevel = 0;
    // If the pockets are currently open
    @Unique private boolean arePocketsOpen = false;

    @Override
    public Container getPockets()
    {
        return this.pockets;
    }

    @Override
    public boolean arePocketsOpen()
    {
        return this.arePocketsOpen;
    }

    @Override
    public int getPocketLevel()
    {
        return this.pocketsLevel;
    }

    @Override
    public void updatePocketSlot(PocketSlot slot)
    {
        this.slots.add(slot.getContainerSlot(), slot);
    }

    @Override
    public void setPocketsOpen(boolean open)
    {
        // Storing the current state of the pockets
        this.arePocketsOpen = open;

        // Setting the correct state for the pockets
        for(PocketSlot slot : this.slots)
            slot.arePocketsOpen = this.arePocketsOpen;

        Player player = (Player)(Object)this;
        if(player.level().isClientSide())
            new PocketsToggleMessage(player).sendToServer();
    }

    @Override
    public void updatePocketsLevel(Level world, int pocketsLevel)
    {
        // Storing the current level of the pockets
        this.pocketsLevel = pocketsLevel;

        // Enabling all the slots up to the correct one
        for(int i=0; i<pocketsLevel*4; ++i)
            this.slots.get(i).enabled = true;

        // Disabling all the other slots
        for(int i=pocketsLevel*4; i<20; ++i)
            this.slots.get(i).enabled = false;

        if(!world.isClientSide())
        {
            // Dropping the stacks in the pockets if the number of slots is decreased
            this.dropPocketsContents(pocketsLevel *4);
            // Syncing the client with the current level of the pockets
            ServerPlayer player = (ServerPlayer)(Object)this;
            new PocketsLevelMessage(player).sendToClient(player);
        }
    }

    @Unique
    private void dropPocketsContents(int startIndex)
    {
        // Dropping the stacks in the pockets if the number of slots is decreased
        for(int i=startIndex; i<20; ++i)
        {
            // Dropping the stacks in the pockets if the player decreases the number of slots
            ItemStack stack = this.getPockets().removeItemNoUpdate(i);
            if(!stack.isEmpty())
            {
                ServerPlayer player = (ServerPlayer)(Object)this;
                player.drop(stack, false, Prediction.SERVER_ONLY);
            }
        }
    }

    @Override
    public void clone(_IPlayerPockets other)
    {
        for (int i = 0; i < this.getPockets().getContainerSize(); ++i)
            this.getPockets().setItem(i, other.getPockets().getItem(i));
        this.arePocketsOpen = other.arePocketsOpen();
    }

    static
    {
        PlayerDropInventoryCallback.AFTER.register(player ->
        {
            _IPlayerPockets pockets = (_IPlayerPockets)player;
            for(int i=0; i<pockets.getPockets().getContainerSize(); ++i)
            {
                ItemStack stack = pockets.getPockets().removeItemNoUpdate(i);
                if(!stack.isEmpty())
                    player.drop(stack, false, Prediction.SERVER_ONLY);
            }
        });
    }

    @Inject(method = "aiStep", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;tick()V"
    ))
    private void updatePocketItems(CallbackInfo ci)
    {
        for(int i = 0; i<this.getPockets().getContainerSize(); ++i)
        {
            if (this.getPockets().getItem(i).isEmpty())
                continue;

            Player player = (Player)(Object)this;
            PocketSlot slot = this.slots.get(i);
            slot.getItem().inventoryTick(player.level(), player, null);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writePocketsDataToNbt(ValueOutput output, CallbackInfo ci)
    {
        ValueOutput pockets = output.child(Resources.MOD_ID+".pockets");
        // Writing items
        ValueOutput.TypedOutputList<ItemStackWithSlot> items = pockets.list("items", ItemStackWithSlot.CODEC);
        for(int slot = 0; slot<this.getPockets().getContainerSize(); ++slot)
        {
            ItemStack stack = this.getPockets().getItem(slot);
            if(!stack.isEmpty())
                items.add(new ItemStackWithSlot(slot, stack));
        }
        // Writing state
        pockets.putBoolean("open", this.arePocketsOpen);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readPocketsDataFromNbt(ValueInput input, CallbackInfo ci)
    {
        input.child(Resources.MOD_ID+".pockets").ifPresent(pockets ->
        {
            // Reading items
            for(ItemStackWithSlot item : pockets.listOrEmpty("items", ItemStackWithSlot.CODEC))
                if(item.isValidInContainer(this.getPockets().getContainerSize()))
                    this.getPockets().setItem(item.slot(), item.stack());
            // Reading state
            this.arePocketsOpen = pockets.getBooleanOr("open", false);
        });
    }

    @Mixin(InventoryMenu.class)
    public abstract static class AddPocketSlotsToPlayerInventory
    {
        @Inject(method = "<init>", at = @At("TAIL"))
        private void addPocketSlotsToInventory(Inventory inventory, boolean onServer, Player owner, CallbackInfo ci)
        {
            AccessorScreenHandler handler = (AccessorScreenHandler) this;
            _IPlayerPockets player = ((_IPlayerPockets)owner);
            Container pockets = player.getPockets();

            int id = 0;
            // The slots need to be always present but activated and visible only when necessary
            // Otherwise this might cause problems with iterating in the arrays
            for(int y=0; y<5; ++y)
            {
                // Adding pocket on the right
                for(int x=0; x<2; ++x)
                {
                    PocketSlot slot = new PocketSlot(pockets, id++, -46+18*x, 8+18*y);
                    player.updatePocketSlot(slot);
                    handler.addSlotAccess(slot);
                }
                // Adding pocket on the left
                for(int x=0; x<2; ++x)
                {
                    PocketSlot slot = new PocketSlot(pockets, id++, 189+18*x, 8+18*y);
                    player.updatePocketSlot(slot);
                    handler.addSlotAccess(slot);
                }
            }
        }
    }

    @Mixin(EffectsInInventory.class)
    public abstract static class RemoveStatusEffectsRenderingWhenPocketsOpen
    {
        @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
        private void removeStatusEffectsRendering(GuiGraphicsExtractor context, int mouseX, int mouseY, CallbackInfo ci)
        {
            _IPlayerPockets pockets = ((_IPlayerPockets)Minecraft.getInstance().player);
            if(pockets.arePocketsOpen())
                ci.cancel();
        }
    }

    @Mixin(InventoryScreen.class)
    public abstract static class RenderPocketsInPlayerInventory
    {
        @Unique private ImageButton pocketsButton;

        @Inject(method = "init", at = @At("TAIL"))
        private void initPocketsButton(CallbackInfo ci)
        {
            _IPlayerPockets pockets = ((_IPlayerPockets)Minecraft.getInstance().player);
            // The screen might have been replaced by the creative inventory
            if(Minecraft.getInstance().player.hasInfiniteMaterials())
                return;

            this.pocketsButton = new ImageButton(0, 0, 20, 18,
                    new WidgetSprites(Resources.POCKETS_BUTTON_NORMAL_TEXTURE, Resources.POCKETS_BUTTON_HIGHLIGHT_TEXTURE),
                    button -> pockets.setPocketsOpen(!pockets.arePocketsOpen()));
            this.updatePocketsButtonPos();

            ((AccessorScreen)this).getDrawables().add(this.pocketsButton);
            ((AccessorScreen)this).getChildren().add(this.pocketsButton);
            ((AccessorScreen)this).getSelectables().add(this.pocketsButton);
        }

        @Inject(method = "extractBackground", at = @At("TAIL"))
        private void renderPocketSlots(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci)
        {
            // Disabling the pockets button if the pockets are not open
            _IPlayerPockets pockets = ((_IPlayerPockets)Minecraft.getInstance().player);
            if(this.pocketsButton != null)
            {
                this.pocketsButton.visible = pockets.getPocketLevel() > 0;
                this.updatePocketsButtonPos();
            }

            // Do not render pockets if recipe book is open
            if(((AccessorRecipeBookScreen)this).getRecipeBookComponent().isVisible())
                return;

            if(pockets.getPocketLevel() == 0 || !pockets.arePocketsOpen())
                return;

            renderPockets(context, pockets.getPocketLevel(), true);
            renderPockets(context, pockets.getPocketLevel(), false);
        }


        @Unique
        @SuppressWarnings("unchecked")
        public void updatePocketsButtonPos()
        {
            int x = ((AccessorHandledScreen<InventoryMenu>)this).getX();
            int height = ((AccessorScreen)this).getHeight();
            this.pocketsButton.setPosition(x+126, height/2-22);
        }

        @Inject(method = "onRecipeBookButtonClick", at = @At("TAIL"))
        private void disablePocketsWhenRecipeBookOpen(CallbackInfo ci)
        {
            boolean isRecipeBookOpen = ((AccessorRecipeBookScreen)this).getRecipeBookComponent().isVisible();
            ((AccessorHandledScreen<?>)this).getHandler().slots.forEach((slot -> {
                if(slot instanceof PocketSlot pocketSlot)
                    pocketSlot.isRecipeBookOpen = isRecipeBookOpen;
            }));
        }

        @Unique
        private void renderPockets(GuiGraphicsExtractor context, int level, boolean left)
        {
            AccessorHandledScreen<?> accessor = (AccessorHandledScreen<?>)this;

            int x = accessor.getX() + (left ? -55 : accessor.getBackgroundWidth()+4);
            int y = accessor.getY();
            int u = 51*(level-1);
            int v = 0;
            int sizeX = 51;
            int sizeY = 32+18*(level-1);
            context.blit(RenderPipelines.GUI_TEXTURED, Resources.POCKETS_TEXTURE, x, y, u, v, sizeX, sizeY, 256, 256);
        }
    }

    @Mixin(AbstractRecipeBookScreen.class)
    public abstract static class ClickOutsidePocketsBounds
    {
        @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
        private void addPocketsOutsideInventoryBounds(double mouseX, double mouseY, int left, int top, CallbackInfoReturnable<Boolean> cir)
        {
            if(!((Object)this instanceof InventoryScreen))
                return;

            int level = ((_IPlayerPockets)Minecraft.getInstance().player).getPocketLevel();
            if(level == 0)
                return;

            // Mouse click is on the left or right pocket
            boolean isLeftX = mouseX>left-55 && mouseX<(left-55+51);
            boolean isRightX = mouseX>left+176+4 && mouseX<(left+176+4+51);
            if(mouseY>top && mouseY<(top+32+18*level) && (isLeftX || isRightX))
                cir.setReturnValue(false);
        }
    }

    @Mixin(CreativeModeInventoryScreen.class)
    public abstract static class DisablePocketsInCreativeInventory
    {
        @Inject(method = "selectTab", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/inventory/Slot;<init>(Lnet/minecraft/world/Container;III)V"
        ))
        private void removeAllPocketSlots(CreativeModeTab group, CallbackInfo ci)
        {
            // This is a fix which prevents using the @Redirect
            CreativeModeInventoryScreen screen = (CreativeModeInventoryScreen)(Object)this;
            screen.getMenu().slots.removeIf((slot) -> slot instanceof PocketSlot);
        }
    }

    static
    {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, isEndTeleport) ->
        {
            if(!isEndTeleport)
                return;

            // Copying the pockets from the old player to the new player
            // Only if this is the end teleportation since when dying the player does not preserve the items
            ((_IPlayerPockets)newPlayer).clone((_IPlayerPockets)oldPlayer);
        });

        ServerPlayConnectionEvents.JOIN.register(((handler, sender, server) ->
        {
            new PocketsToggleMessage(handler.player).sendToClient(handler.player);
        }));

        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(((player, origin, destination) ->
        {
            new PocketsLevelMessage(player).sendToClient(player);
            new PocketsToggleMessage(player).sendToClient(player);
        }));

        ServerPlayerEvents.AFTER_RESPAWN.register(((oldPlayer, newPlayer, isEndTeleport) ->
        {
            // The pockets contents are not copied after death because are dropped
            new PocketsLevelMessage(newPlayer).sendToClient(newPlayer);
            new PocketsToggleMessage(oldPlayer).sendToClient(newPlayer);
        }));
    }
}