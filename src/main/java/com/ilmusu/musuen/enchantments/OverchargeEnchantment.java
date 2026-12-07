package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.mixins.mixin.AccessorPersistentProjectileEntity;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.PlayerTickCallback;
import com.ilmusu.musuen.callbacks.ProjectileHitCallback;
import com.ilmusu.musuen.callbacks.ProjectileLoadCallback;
import com.ilmusu.musuen.callbacks.ProjectileShotCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.mixins.interfaces._IModDamageSources;
import com.ilmusu.musuen.mixins.mixin.AccessorCrossbowItem;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.HitResult;

public class OverchargeEnchantment implements _IDemonicEnchantment, _IEnchantmentExtensions
{
    private static final String OVERCHARGE_DAMAGE_TAG = Resources.MOD_ID+".overcharge_damage";

    private static final int OVERCHARGE_START_TICK = 40;
    private static final int DELTA_TIME_DAMAGE = 10;

    private static float getPullProgress(Player player, ItemStack stack)
    {
        if(!player.isUsingItem())
            return -1;

        if(stack.getItem() instanceof BowItem)
            return BowItem.getPowerForTime(player.getTicksUsingItem());
        if(stack.getItem() instanceof CrossbowItem)
            return AccessorCrossbowItem.getPullProgressAccess(player.getTicksUsingItem(), stack, player);
        if(stack.getItem() instanceof TridentItem)
            return 1.0F;

        return -1;
    }

    private static int getPullTime(LivingEntity user, ItemStack stack)
    {
        if(stack.getItem() instanceof BowItem)
            return 20;
        if(stack.getItem() instanceof CrossbowItem)
            return CrossbowItem.getChargeDuration(stack, user);
        if(stack.getItem() instanceof TridentItem)
            return 0;
        return -1;
    }

    protected static float getOverchargeAdditionalDamage(LivingEntity player, ItemStack stack)
    {
        int timeSinceFullCharge = player.getTicksUsingItem() - OverchargeEnchantment.getPullTime(player, stack);
        int damagesApplied = (int)Math.ceil(Math.max(0, timeSinceFullCharge-OVERCHARGE_START_TICK)/(float)DELTA_TIME_DAMAGE);
        int level = ModEnchantmentHelper.getLevel(ModEnchantments.OVERCHARGED, stack);
        return damagesApplied*(0.3F + level*0.2F);
    }

    static
    {
        PlayerTickCallback.AFTER.register((player ->
        {
            if(player.level().isClientSide() || !player.isUsingItem())
                return;

            // The item must be chargeable
            // Check if the enchantment is available
            ItemStack stack = player.getMainHandItem();
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.OVERCHARGED, stack);
            if(level == 0)
                return;

            // If the bow is not fully charged, remove the tag just to be sure
            float progress = OverchargeEnchantment.getPullProgress(player, stack);
            if(progress < 1.0F)
                return;

            // Gets the time since the stack was fully charged
            // And checks if the damage needs to be applied
            int timeSinceFullCharge = player.getTicksUsingItem() - OverchargeEnchantment.getPullTime(player, stack);
            if(timeSinceFullCharge < OVERCHARGE_START_TICK || timeSinceFullCharge % DELTA_TIME_DAMAGE != 0)
                return;

            // Applying damage to the player
            DamageSource source = ((_IModDamageSources)player.level().damageSources()).demonicDamage();
            player.hurt(source, 2.0F);
        }));

        ProjectileLoadCallback.BEFORE.register((shooter, stack) ->
        {
            // The stack must have the enchantment
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.OVERCHARGED, stack);
            if(level == 0)
                return;
            // Adding additional damage to the trident to the nbt
            float additionalDamage = OverchargeEnchantment.getOverchargeAdditionalDamage(shooter, stack);
            ModUtils.updateCustomNbt(stack, nbt -> nbt.putFloat(OVERCHARGE_DAMAGE_TAG, additionalDamage));
        });

        ProjectileShotCallback.AFTER.register((shooter, stack, projectile) ->
        {
            if(!(projectile instanceof AbstractArrow projectile1))
                return;

            // The stack must have the enchantment
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.OVERCHARGED, stack);
            if(level == 0)
                return;

            // If trident, the damage cannot be done here, storing it
            if(stack.getItem() instanceof TridentItem)
            {
                // Adding additional damage to the trident to the nbt
                float additionalDamage = OverchargeEnchantment.getOverchargeAdditionalDamage(shooter, stack);
                ModUtils.updateCustomNbt(stack, nbt -> nbt.putFloat(OVERCHARGE_DAMAGE_TAG, additionalDamage));
                return;
            }

            // Computing the additional damage
            float additionalDamage = 0;
            if(stack.getItem() instanceof BowItem)
                additionalDamage = OverchargeEnchantment.getOverchargeAdditionalDamage(shooter, stack);
            else if(stack.getItem() instanceof CrossbowItem)
                additionalDamage = ModUtils.getCustomFloat(stack, OVERCHARGE_DAMAGE_TAG);

            // Adding damage to the arrow
            projectile1.setBaseDamage(((AccessorPersistentProjectileEntity)projectile1).getBaseDamage() + additionalDamage);
        });
    }

    @Override
    public float getAdditionalAttackDamage(ItemStack stack, int level, Entity target)
    {
        // The trident entity gets the damage from the enchantments
        return ModUtils.getCustomFloat(stack, OVERCHARGE_DAMAGE_TAG);
    }

    static
    {
        ProjectileShotCallback.AFTER_MULTIPLE.register((shooter, stack, projectile) ->
            // Remove the eventual tag of the crossbow after shooting all projectiles
            ModUtils.removeCustomNbt(stack, OVERCHARGE_DAMAGE_TAG)
        );

        ProjectileHitCallback.AFTER.register(((projectile, result) ->
        {
            if(projectile.level().isClientSide() || result.getType() == HitResult.Type.MISS)
                return;

            // Removing the eventual tag of the trident after landing
            if(projectile instanceof AbstractArrow persistent)
                ModUtils.removeCustomNbt(persistent.getPickupItemStackOrigin(), OVERCHARGE_DAMAGE_TAG);
        }));
    }
}
