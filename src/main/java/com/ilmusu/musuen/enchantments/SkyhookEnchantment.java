package com.ilmusu.musuen.enchantments;

import java.util.ArrayList;
import net.minecraft.core.UUIDUtil;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.EntityRendererCallback;
import com.ilmusu.musuen.callbacks.ProjectileShotCallback;
import com.ilmusu.musuen.mixins.interfaces._IEntityPersistentNbt;
import com.ilmusu.musuen.mixins.interfaces._IPlayerTickers;
import com.ilmusu.musuen.mixins.mixin.AccessorPersistentProjectileEntity;
import com.ilmusu.musuen.networking.messages.SkyhookLeashMessage;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

public class SkyhookEnchantment
{
    public static final String SKYHOOK_HOLDER = Resources.MOD_ID+".skyhook_holder";
    public static final String SKYHOOK_PROJECTILE = Resources.MOD_ID+".skyhook_projectile";

    static
    {
        ProjectileShotCallback.AFTER.register((shooter, container, projectile) ->
        {
            if(!(shooter instanceof Player player) || shooter.level().isClientSide())
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.SKYHOOK, shooter);
            int slot = ModUtils.findInInventory(player, Items.LEAD);
            if(level == 0 || (slot == -1))
                return;

            // Starting the skyhook
            CompoundTag nbt = ((_IEntityPersistentNbt)player).getPNBT();
            new SkyhookLeashMessage(projectile, player, true).sendToClientsTrackingAndSelf(player);
            nbt.store(SKYHOOK_PROJECTILE, UUIDUtil.CODEC, projectile.getUUID());
            // Removing the leash from the player inventory
            ItemStack leadStack = player.isCreative() ? ItemStack.EMPTY : player.getInventory().removeItem(slot, 1);

            int duration = 20*(level*2);
            ((_IPlayerTickers)player).addTicker(new _IPlayerTickers.Ticker(duration)
                .onTicking((ticker) -> {
                    // Conditions for prematurely stopping the skyhook
                    boolean isProjectileInGround = (projectile instanceof AccessorPersistentProjectileEntity p && p.inGround());
                    boolean isHoldingContainer = player.getMainHandItem() == container;
                    boolean isHooked = projectile.getUUID().equals(nbt.read(SKYHOOK_PROJECTILE, UUIDUtil.CODEC).orElse(null));
                    if(isProjectileInGround || !isHoldingContainer || !isHooked || projectile.isRemoved())
                    {
                        ticker.setFinished();
                        return;
                    }

                    // Computing the velocity for the given projectile
                    Vec3 diff = projectile.position().subtract(player.position());
                    float magnitude = ModUtils.clamp(0.0F, (float)diff.length(), 2.0F);
                    Vec3 velocity = diff.normalize().scale(magnitude);

                    player.setDeltaMovement(velocity);
                    player.syncVelocity = true;
                })
                .onExiting((ticker -> {
                    // Actually stopping the skyhook
                    new SkyhookLeashMessage(projectile, player, false).sendToClientsTrackingAndSelf(player);
                    if(projectile.getUUID().equals(nbt.read(SKYHOOK_PROJECTILE, UUIDUtil.CODEC).orElse(null)))
                        nbt.remove(SKYHOOK_PROJECTILE);
                    // Putting the leash back into the player inventory
                    player.getInventory().add(leadStack);
                })));
        });
    }

    @Environment(EnvType.CLIENT)
    public static class SkyhookEnchantmentRendering
    {
        public static void register()
        {
            EntityRendererCallback.AFTER_EXTRACTING_STATE.register(((entity, state, tickDelta) ->
            {
                CompoundTag nbt = ((_IEntityPersistentNbt)entity).getPNBT();
                if(!nbt.contains(SKYHOOK_HOLDER))
                    return;

                Entity holder = entity.level().getEntity(nbt.getIntOr(SKYHOOK_HOLDER, 0));
                if(holder == null)
                    return;

                // The lead is rendered by the vanilla renderer as if the entity was leashed
                EntityRenderState.LeashState leash = new EntityRenderState.LeashState();
                BlockPos leashedPos = BlockPos.containing(entity.getEyePosition(tickDelta));
                BlockPos holderPos = BlockPos.containing(holder.getEyePosition(tickDelta));
                leash.start = entity.getPosition(tickDelta);
                leash.end = holder.getRopeHoldPosition(tickDelta);
                leash.startBlockLight = entity.level().getBrightness(LightLayer.BLOCK, leashedPos);
                leash.endBlockLight = entity.level().getBrightness(LightLayer.BLOCK, holderPos);
                leash.startSkyLight = entity.level().getBrightness(LightLayer.SKY, leashedPos);
                leash.endSkyLight = entity.level().getBrightness(LightLayer.SKY, holderPos);

                if(state.leashStates == null)
                    state.leashStates = new ArrayList<>(1);
                state.leashStates.add(leash);
            }));
        }
    }
}
