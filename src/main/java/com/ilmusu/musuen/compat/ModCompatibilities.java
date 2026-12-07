package com.ilmusu.musuen.compat;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.entity.LivingEntity;

public final class ModCompatibilities
{
    public static final boolean TRINKETS_LOADED = FabricLoader.getInstance().isModLoaded("trinkets");

    private ModCompatibilities() {}

    public static int getEquipmentLevel(RegistryKey<Enchantment> enchantment, LivingEntity entity)
    {
        int level = ModEnchantmentHelper.getEquipmentLevel(enchantment, entity);
        if(TRINKETS_LOADED)
            level = Math.max(level, TrinketsCompatibility.getEquippedLevel(enchantment, entity));
        return level;
    }
}
