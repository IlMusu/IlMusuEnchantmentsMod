package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.ProjectileShotCallback;
import com.ilmusu.musuen.registries.ModEnchantments;

public class ZeroGravityEnchantment
{
    static
    {
        ProjectileShotCallback.AFTER.register((shooter, container, projectile) ->
        {
            if(shooter.level().isClientSide())
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.ZERO_GRAVITY, shooter);
            if(level == 0)
                return;

            // Setting the projectile to have no gravity
            projectile.setNoGravity(true);
        });
    }
}
