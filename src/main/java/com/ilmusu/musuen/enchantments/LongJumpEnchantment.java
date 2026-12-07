package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.LivingEntityJumpCallback;
import com.ilmusu.musuen.registries.ModEnchantments;
import net.minecraft.util.Mth;

public class LongJumpEnchantment
{
    static
    {
        LivingEntityJumpCallback.EVENT.register(((entity, velocity) ->
        {
            // The entity must be sprinting
            if(!entity.isSprinting())
                return velocity;

            // The entity must have this enchantment on its armor
            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.LONG_JUMP, entity);
            if(level == 0)
                return velocity;

            float angle = entity.getYRot() * ((float)Math.PI / 180);
            float strength = level*0.2F;
            float up = strength*0.1F;
            return velocity.add(-Mth.sin(angle) * strength, up, Mth.cos(angle) * strength);
        }));
    }
}
