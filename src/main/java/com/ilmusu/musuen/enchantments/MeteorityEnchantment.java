package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.FireworkElytraSpeedCallback;
import com.ilmusu.musuen.registries.ModEnchantments;

public class MeteorityEnchantment implements _IEnchantmentExtensions
{
    static
    {
        FireworkElytraSpeedCallback.EVENT.register(((shooter, firework, velocity) ->
        {
            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.METEORITY, shooter);
            if(level == 0)
                return velocity;

            float speedBonus = 1.0F + level * 0.7F;
            return velocity.scale(speedBonus);
        }));
    }
}
