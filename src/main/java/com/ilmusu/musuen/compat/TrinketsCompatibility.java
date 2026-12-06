package com.ilmusu.musuen.compat;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Pair;

final class TrinketsCompatibility
{
    private TrinketsCompatibility() {}

    static int getEquippedLevel(Enchantment enchantment, LivingEntity entity)
    {
        return TrinketsApi.getTrinketComponent(entity).map(component ->
        {
            int level = 0;
            for(Pair<SlotReference, ItemStack> pair : component.getAllEquipped())
                level = Math.max(level, EnchantmentHelper.getLevel(enchantment, pair.getRight()));
            return level;
        }).orElse(0);
    }
}
