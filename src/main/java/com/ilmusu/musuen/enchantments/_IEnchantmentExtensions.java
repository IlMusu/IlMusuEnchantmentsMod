package com.ilmusu.musuen.enchantments;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public interface _IEnchantmentExtensions
{
    default float getAdditionalAttackDamage(ItemStack stack, int level, Entity target)
    {
        return 0.0F;
    }

    default float getAdditionalBreakSpeed(ItemStack stack, int level)
    {
        return 0.0F;
    }
}
