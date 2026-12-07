package com.ilmusu.musuen.mixins;

import net.minecraft.core.RegistryAccess;

public class MixinSharedData
{
    public static boolean isGeneratingFromEnchantingTable = false;
    public static RegistryAccess enchantingTableRegistries = null;
    public static int skullsAroundEnchantingTable = 0;
}
