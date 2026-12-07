package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.ShieldCoverageCallback;
import com.ilmusu.musuen.registries.ModEnchantments;

public class CoverageEnchantment implements _IEnchantmentExtensions
{
    static
    {
        ShieldCoverageCallback.BEFORE.register(((user, shield, source) ->
        {
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.COVERAGE, shield);
            if(level == 0)
                return 0.0;

            return (double)level/ModEnchantmentHelper.getMaxLevel(user.getWorld(), ModEnchantments.COVERAGE);
        }));
    }
}
