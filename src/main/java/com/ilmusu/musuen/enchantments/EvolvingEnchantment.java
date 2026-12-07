package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.mixins.mixin.AccessorPersistentProjectileEntity;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.LivingEntityDamageCallback;
import com.ilmusu.musuen.callbacks.ProjectileShotCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

public class EvolvingEnchantment implements _IEnchantmentExtensions
{
    private static final String EVOLVING_TAG = Resources.MOD_ID+"."+"evolving_level";

    // The multipliers for computing the actual additional attack value
    private static final float ATTACK_MULTIPLIER = 0.5F;
    // The multipliers for computing the actual additional speed value
    private static final float SPEED_MULTIPLIER = 1.0F;

    @Override
    public float getAdditionalAttackDamage(ItemStack stack, int level, Entity target)
    {
        return getEvolvingAttackDamage(stack);
    }

    protected static float getMaxEvolvingAmount(int level)
    {
        return 10.0F*level;
    }

    protected static float getEvolvingAttackDamage(ItemStack stack)
    {
        if(ModUtils.isDiggerTool(stack))
            return 0.0F;
        return ModUtils.getCustomFloat(stack, EVOLVING_TAG) * ATTACK_MULTIPLIER;
    }

    @Override
    public float getAdditionalBreakSpeed(ItemStack stack, int level)
    {
        return getEvolvingBreakSpeed(stack);
    }

    protected static float getEvolvingBreakSpeed(ItemStack stack)
    {
        if(!(ModUtils.isDiggerTool(stack)))
            return 0.0F;
        return ModUtils.getCustomFloat(stack, EVOLVING_TAG) * SPEED_MULTIPLIER;
    }

    static
    {
        LivingEntityDamageCallback.AFTER.register(((entity, source, damage) ->
        {
            // Check the attacker, should be a living entity
            if(!(source.getEntity() instanceof LivingEntity living))
                return 0.0F;
            // Does not activate when using a mining tool for attacking
            ItemStack stack = living.getMainHandItem();
            if(ModUtils.isDiggerTool(stack))
                return 0.0F;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.EVOLVING, stack);
            if(level == 0)
            {
                // Removing the tag just in case the enchantment was removed
                ModUtils.removeCustomNbt(stack, EVOLVING_TAG);
                return 0.0F;
            }

            // Leveling the damage on the amount of damage
            float evolvingAmount = ModUtils.getCustomFloat(stack, EVOLVING_TAG);
            evolvingAmount += damage * 0.000005F * level;
            float newEvolvingAmount = Math.min(evolvingAmount, getMaxEvolvingAmount(level));
            ModUtils.updateCustomNbt(stack, nbt -> nbt.putFloat(EVOLVING_TAG, newEvolvingAmount));
            return 0.0F;
        }));

        PlayerBlockBreakEvents.AFTER.register(((world, player, pos, state, entity) ->
        {
            // Check the stack, should be a mining and suited for the state
            ItemStack stack = player.getMainHandItem();
            if(!(ModUtils.isDiggerTool(stack)) || !stack.isCorrectToolForDrops(state))
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.EVOLVING, stack);
            if(level == 0)
            {
                // Removing the tag just in case the enchantment was removed
                ModUtils.removeCustomNbt(stack, EVOLVING_TAG);
                return;
            }

            // Leveling the damage on the amount of damage
            float evolvingAmount = ModUtils.getCustomFloat(stack, EVOLVING_TAG);
            float newEvolvingAmount = evolvingAmount + state.getBlock().defaultDestroyTime() * 0.000005F * level;
            ModUtils.updateCustomNbt(stack, nbt -> nbt.putFloat(EVOLVING_TAG, newEvolvingAmount));
        }));

        ProjectileShotCallback.AFTER.register((shooter, stack, projectile) ->
        {
            if(!(projectile instanceof AbstractArrow projectile1))
                return;

            // The stack must have the enchantment
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.EVOLVING, stack);
            if(level == 0)
                return;

            // Getting the additional damage
            float additionalDamage = 0;
            if(stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem)
                additionalDamage = EvolvingEnchantment.getEvolvingAttackDamage(stack);

            // Adding damage to the arrow
            projectile1.setBaseDamage(((AccessorPersistentProjectileEntity)projectile1).getBaseDamage() + additionalDamage);
        });
    }
}
