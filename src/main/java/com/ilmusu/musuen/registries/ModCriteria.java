package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.advancements.criteria.DemonicEnchantCriterion;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModCriteria
{
    public static final DemonicEnchantCriterion DEMONIC_ENCHANTMENT = new DemonicEnchantCriterion();

    public static void register()
    {
        Registry.register(BuiltInRegistries.TRIGGER_TYPES, Resources.identifier("demonic_enchantment"), DEMONIC_ENCHANTMENT);
    }
}
