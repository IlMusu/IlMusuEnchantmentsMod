package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.ItemEntityStackCallback;
import com.ilmusu.musuen.registries.ModEnchantments;

public class EverlastingEnchantment
{
    static
    {
        ItemEntityStackCallback.EVENT.register((entity, stack) ->
        {
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.EVERLASTING, stack);
            if(level == 0)
                return;

            // Sets the item entity to never despawn
            entity.setUnlimitedLifetime();
        });
    }
}
