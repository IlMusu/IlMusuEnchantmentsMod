package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.PhantomSpawnCallback;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;

public class DreamlikeEnchantment
{
    static
    {
        PhantomSpawnCallback.BEFORE.register((player, insomniaAmount) ->
        {
            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.DREAMLIKE, player);
            if(level == 0)
                return 1.0F;

            // Reducing the insomnia amount with a percentage at a given level
            int maxLevel = ModEnchantmentHelper.getMaxLevel(player.getWorld(), ModEnchantments.DREAMLIKE);
            return new ModUtils.Linear(0.0F, 1.0F, maxLevel, 0.0F).of(level);
        });
    }
}
