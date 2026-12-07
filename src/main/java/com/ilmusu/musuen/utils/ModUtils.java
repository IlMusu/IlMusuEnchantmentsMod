package com.ilmusu.musuen.utils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Prediction;
import java.util.function.Consumer;

import com.ilmusu.musuen.mixins.mixin.AccessorClientPlayerInteractionManager;
import com.ilmusu.musuen.mixins.mixin.AccessorServerPlayerInteractionManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import java.awt.*;

public class ModUtils
{
    public static class Linear
    {
        private final float m;
        private final float q;

        public Linear(float x1, float y1, float x2, float y2)
        {
            this.m = (y2-y1)/(x2-x1);
            this.q = y1 - this.m * x1;
        }

        public float of(float x)
        {
            return this.m * x + q;
        }
    }

    public static int clamp(int min, int value, int max)
    {
        if(value < min)
            return min;
        if(value > max)
            return max;
        return value;
    }

    public static float clamp(float min, float value, float max)
    {
        if(value < min)
            return min;
        if(value > max)
            return max;
        return value;
    }

    //---------------------------------------------------------------------------------------------------------------------
    //----------------------------------------------------- ITEMSTACK UTILS --------------------------------------------------
    //---------------------------------------------------------------------------------------------------------------------

    public static List<ItemStack> getArmorStacks(LivingEntity entity)
    {
        List<ItemStack> stacks = new ArrayList<>();
        for(EquipmentSlot slot : EquipmentSlotGroup.ARMOR)
            stacks.add(entity.getItemBySlot(slot));
        return stacks;
    }

    public static void playNotifySound(Player player, SoundEvent sound, SoundSource source, float volume, float pitch)
    {
        // The sound is sent only to the player
        if(!(player instanceof ServerPlayer serverPlayer)) return;
        serverPlayer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
            source, player.getX(), player.getY(), player.getZ(), volume, pitch, player.getRandom().nextLong()));
    }

    public static boolean blocksMotion(BlockState state)
    {
        return !state.is(Blocks.COBWEB) && !state.is(Blocks.BAMBOO_SAPLING) && state.isSolid();
    }

    public static boolean isDiggerTool(ItemStack stack)
    {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);
    }

    public static CompoundTag getCustomNbt(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static boolean hasCustomNbt(ItemStack stack, String key)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().contains(key);
    }

    public static float getCustomFloat(ItemStack stack, String key)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getFloatOr(key, 0.0F);
    }

    public static boolean getCustomBoolean(ItemStack stack, String key)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBooleanOr(key, false);
    }

    public static void updateCustomNbt(ItemStack stack, Consumer<CompoundTag> updater)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, updater);
    }

    public static void removeCustomNbt(ItemStack stack, String key)
    {
        if(hasCustomNbt(stack, key))
            CustomData.update(DataComponents.CUSTOM_DATA, stack, nbt -> nbt.remove(key));
    }

    public static void mergeStackOrDrop(ItemStack stack, Player player)
    {
        if(!player.addItem(stack))
            player.drop(stack, false, Prediction.SERVER_ONLY);
    }

    // ### RANDOM UTILITIES ############################################################################

    public static double range(RandomSource rand, double min, double max)
    {
        return min + rand.nextDouble()*(max - min);
    }

    public static float range(RandomSource rand, float min, float max)
    {
        return min + rand.nextFloat()*(max - min);
    }

    public static int range(RandomSource rand, int min, int max)
    {
        return min + rand.nextInt(max - min);
    }

    public static Color randomizeColor(RandomSource random, Color color, int amount)
    {
        int red = color.getRed() + range(random, -amount, amount);
        int green = color.getGreen() + range(random, -amount, amount);
        int blue = color.getBlue() + range(random, -amount, amount);
        return new Color(clamp(0, red, 255), clamp(0, green, 255), clamp(0, blue, 255));
    }

    public static Vec3 randomInSphere(RandomSource rand)
    {
        return Vec3.directionFromRotation(rand.nextFloat()*360, rand.nextFloat()*360);
    }

    public static Vec3 randomInCircle(RandomSource rand)
    {
        return Vec3.directionFromRotation(0, rand.nextFloat()*360);
    }

    public static Vec3 randomInCircle(RandomSource rand, float maxLength)
    {
        return randomInCircle(rand).scale(rand.nextFloat()*maxLength);
    }

    // ### PLAYER UTILITIES ############################################################################

    public static BlockPos getCurrentMiningPos(Player player)
    {
        if(player.level().isClientSide())
            return getCurrentMiningPosClient();
        return getCurrentMiningPosServer((ServerPlayer) player);
    }

    private static BlockPos getCurrentMiningPosServer(ServerPlayer player)
    {
        AccessorServerPlayerInteractionManager manager = (AccessorServerPlayerInteractionManager)player.gameMode;
        return manager.isMining() ? manager.getCurrentMiningPos() : null;
    }

    @Environment(EnvType.CLIENT)
    @SuppressWarnings("DataFlowIssue")
    private static BlockPos getCurrentMiningPosClient()
    {
        MultiPlayerGameMode manager = Minecraft.getInstance().gameMode;
        AccessorClientPlayerInteractionManager accessor = (AccessorClientPlayerInteractionManager)manager;
        return manager.isDestroying() ? accessor.getCurrentMiningPos() : null;
    }

    public static int findInInventory(Player player, Item item)
    {
        for(int i=0; i<player.getInventory().getContainerSize(); ++i)
            if(player.getInventory().getItem(i).getItem() == item)
                return i;
        return -1;
    }

    public static void tryBreakBlockIfSuitable(Level world, Player player, ItemStack tool, BlockPos pos)
    {
        BlockState blockState = world.getBlockState(pos);
        if(!tool.isCorrectToolForDrops(blockState))
            return;

        // Using the minecraft logic for breaking the item
        ((ServerPlayer)player).gameMode.destroyBlock(pos);
    }
}
