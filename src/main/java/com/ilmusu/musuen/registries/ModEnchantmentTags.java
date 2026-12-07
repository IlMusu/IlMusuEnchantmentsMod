package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public class ModEnchantmentTags
{
    // The enchantments that can be obtained through the demonic enchanting
    public static final TagKey<Enchantment> DEMONIC = ModEnchantmentTags.of("demonic");

    private static TagKey<Enchantment> of(String identifier)
    {
        return TagKey.of(RegistryKeys.ENCHANTMENT, Resources.identifier(identifier));
    }
}
