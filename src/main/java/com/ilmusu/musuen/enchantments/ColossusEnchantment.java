package com.ilmusu.musuen.enchantments;

import net.minecraft.world.entity.EntitySpawnReason;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.entities.ColossusEntity;
import com.ilmusu.musuen.networking.messages.SwingHandMessage;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.registries.ModEntities;
import com.ilmusu.musuen.utils.raycasting.ModRaycast;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ColossusEnchantment
{
    protected static boolean filterTargets(Player caster, Object target)
    {
        if(target instanceof BlockState)
            return ((BlockState) target).isSolid();
        return target instanceof LivingEntity && target != caster;
    }

    public static void onColossusKeyBindingPress(Player player)
    {
        if(player.level().isClientSide() || player.isSpectator())
            return;

        // The item with the enchantment is searched in the main hand first and then in the off hand
        InteractionHand hand = InteractionHand.MAIN_HAND;
        ItemStack stack = player.getMainHandItem();
        int level = ModEnchantmentHelper.getLevel(ModEnchantments.COLOSSUS, stack);
        if(level == 0)
        {
            hand = InteractionHand.OFF_HAND;
            stack = player.getOffhandItem();
            level = ModEnchantmentHelper.getLevel(ModEnchantments.COLOSSUS, stack);
        }
        if(level == 0)
            return;

        Pair<Vec3, Direction> result = getColossusSpawningPos(player);
        if(result == null)
            return;

        Vec3 spawnPos = result.getFirst();
        Direction facing = result.getSecond();

        ColossusEntity colossus = ModEntities.COLOSSUS.create(player.level(), EntitySpawnReason.TRIGGERED);
        colossus.setPosRaw(spawnPos.x(), spawnPos.y(), spawnPos.z());
        colossus.setFacing(facing);
        colossus.setYRot(player.getRandom().nextFloat()*6.28F);
        colossus.setColossusStack(stack);
        colossus.setOwner(player);
        colossus.setLevel(level);

        player.level().addFreshEntity(colossus);

        if(hand == InteractionHand.MAIN_HAND)
            new SwingHandMessage().sendToClient((ServerPlayer)player);
        if(!player.isCreative())
            player.setItemInHand(hand, ItemStack.EMPTY);
    }

    protected static Pair<Vec3, Direction> getColossusSpawningPos(Player user)
    {
        HitResult result = ModRaycast.raycast(user, 30, (object) -> ColossusEnchantment.filterTargets(user, object));
        if(result.getType().equals(HitResult.Type.MISS))
            return null;

        if(result.getType().equals(HitResult.Type.BLOCK))
        {
            BlockHitResult blockResult = (BlockHitResult) result;
            BlockPos blockPos = blockResult.getBlockPos();
            Direction facing = blockResult.getDirection();
            Vec3 spawnPos = Vec3.atCenterOf(blockPos).add(new Vec3(facing.step()).scale(0.6));
            return new Pair<>(spawnPos, facing);
        }

        if(result.getType().equals(HitResult.Type.ENTITY))
        {
            BlockPos pos = ((EntityHitResult) result).getEntity().blockPosition();
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(pos.getX(), pos.getY()+1, pos.getZ());
            while(!user.level().getBlockState(mutable.move(Direction.DOWN)).isSolid() && mutable.getY() >= 0);

            if(mutable.getY() < 0)
                return null;

            Vec3 spawnPos = Vec3.atCenterOf(mutable).add(0, 0.6, 0);
            return new Pair<>(spawnPos, Direction.UP);
        }

        return null;
    }
}
