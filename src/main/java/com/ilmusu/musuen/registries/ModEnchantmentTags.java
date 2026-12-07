package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;

public class ModEnchantmentTags
{
    // The enchantments that can be obtained through the demonic enchanting
    public static final TagKey<Enchantment> DEMONIC = ModEnchantmentTags.of("demonic");

    private static TagKey<Enchantment> of(String identifier)
    {
        return TagKey.create(Registries.ENCHANTMENT, Resources.identifier(identifier));
    }
}
