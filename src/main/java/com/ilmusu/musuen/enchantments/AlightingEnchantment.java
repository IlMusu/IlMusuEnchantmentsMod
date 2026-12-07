package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.compat.ModCompatibilities;
import com.ilmusu.musuen.callbacks.LivingEntityDamageCallback;
import com.ilmusu.musuen.registries.ModEnchantments;

public class AlightingEnchantment
{
    static
    {
        LivingEntityDamageCallback.BEFORE_FALL.register(((entity, source, damage) ->
        {
            int level = ModCompatibilities.getEquipmentLevel(ModEnchantments.ALIGHTING, entity);
            if(level == 0)
                return damage;

            // Computing the damage reduction
            float reduction = level < ModEnchantmentHelper.getMaxLevel(entity.getWorld(), ModEnchantments.ALIGHTING) ? level*1.5F : damage;
            return Math.max(0, damage - reduction);
        }));
    }
}
