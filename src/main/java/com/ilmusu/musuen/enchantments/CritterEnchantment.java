package com.ilmusu.musuen.enchantments;

import net.minecraft.core.UUIDUtil;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.LivingEntityDamageCallback;
import com.ilmusu.musuen.callbacks.PlayerItemUseCallback;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import com.ilmusu.musuen.utils.raycasting.ModRaycast;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class CritterEnchantment
{
    private static final String CRITTER_ENTITY_UUID = Resources.MOD_ID+".critter_entity";

    protected static boolean validateRaycastTarget(Object target, LivingEntity ignore)
    {
        if(target instanceof BlockState state)
            return ModUtils.blocksMotion(state);
        if(target instanceof Entity)
            return target != ignore;
        return false;
    }

    static
    {
        PlayerItemUseCallback.EVENT.register(((player, hand, stack) ->
        {
            if(player.level().isClientSide())
                return;

            // Checking the level
            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.CRITTING, player);
            if(level == 0)
                return;

            HitResult result = ModRaycast.raycast(player, 20.0F, (object) -> validateRaycastTarget(object, player));
            if(!(result instanceof EntityHitResult entityHit))
                return;

            // Marking the entity that should be critted
            ModUtils.updateCustomNbt(stack, nbt -> nbt.store(CRITTER_ENTITY_UUID, UUIDUtil.CODEC, entityHit.getEntity().getUUID()));
        }));

        LivingEntityDamageCallback.BEFORE_PROTECTION.register(((entity, source, damage) ->
        {
            if(!(source.getEntity() instanceof Player player))
                return damage;

            // Checking the level
            ItemStack inHandStack = player.getMainHandItem();
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.CRITTING, inHandStack);
            if(level == 0)
                return damage;

            // Unmarking the critted entity
            CompoundTag nbt = ModUtils.getCustomNbt(inHandStack);
            UUID uuid = nbt.read(CRITTER_ENTITY_UUID, UUIDUtil.CODEC).orElse(null);
            ModUtils.removeCustomNbt(inHandStack, CRITTER_ENTITY_UUID);

            float multiplier = entity.getUUID().equals(uuid) ? 2.5F : 0.5F;
            return damage * multiplier;
        }));
    }
}
