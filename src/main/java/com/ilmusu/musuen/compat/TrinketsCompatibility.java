package com.ilmusu.musuen.compat;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Pair;

final class TrinketsCompatibility
{
    private TrinketsCompatibility() {}

    static int getEquippedLevel(RegistryKey<Enchantment> enchantment, LivingEntity entity)
    {
        return TrinketsApi.getTrinketComponent(entity).map(component ->
        {
            int level = 0;
            for(Pair<SlotReference, ItemStack> pair : component.getAllEquipped())
                level = Math.max(level, ModEnchantmentHelper.getLevel(enchantment, pair.getRight()));
            return level;
        }).orElse(0);
    }
}
