package com.ilmusu.musuen.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;

public final class ModCompatibilities
{
    public static final boolean TRINKETS_LOADED = FabricLoader.getInstance().isModLoaded("trinkets");

    private ModCompatibilities() {}

    public static int getEquipmentLevel(Enchantment enchantment, LivingEntity entity)
    {
        int level = EnchantmentHelper.getEquipmentLevel(enchantment, entity);
        if(TRINKETS_LOADED)
            level = Math.max(level, TrinketsCompatibility.getEquippedLevel(enchantment, entity));
        return level;
    }
}
