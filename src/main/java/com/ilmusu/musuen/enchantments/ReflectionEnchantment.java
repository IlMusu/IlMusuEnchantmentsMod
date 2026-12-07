package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.ProjectileReflectionCallback;
import com.ilmusu.musuen.registries.ModEnchantments;
import net.minecraft.world.entity.LivingEntity;

public class ReflectionEnchantment implements _IEnchantmentExtensions
{
    static
    {
        ProjectileReflectionCallback.BEFORE.register((hit, projectile) ->
        {
            if(!(hit.getEntity() instanceof LivingEntity living))
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.REFLECTION, living);
            if(level == 0)
                return;

            float norm = level*3F;
            projectile.setDeltaMovement(projectile.getDeltaMovement().scale(norm));
        });
    }
}
