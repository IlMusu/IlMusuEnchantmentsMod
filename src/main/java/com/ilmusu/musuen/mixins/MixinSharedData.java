package com.ilmusu.musuen.mixins;

import net.minecraft.registry.DynamicRegistryManager;

public class MixinSharedData
{
    public static boolean isGeneratingFromEnchantingTable = false;
    public static DynamicRegistryManager enchantingTableRegistries = null;
    public static int skullsAroundEnchantingTable = 0;
}
