package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.mixins.interfaces._IModDamageSources;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

// Marker for the logic of the demonic enchantments, which are identified in game by the tag musuen:demonic
public interface _IDemonicEnchantment
{
    static float consumeHealthValue(LivingEntity entity, float percentage, boolean safe)
    {
        return consumeHealth(entity, percentage, safe).getSecond();
    }

    static float consumeHealthPercentage(LivingEntity entity, float percentage, boolean safe)
    {
        Pair<Float, Float> consumed = consumeHealth(entity, percentage, safe);
        return consumed.getSecond() / consumed.getFirst();
    }

    private static Pair<Float, Float> consumeHealth(LivingEntity entity, float percentage, boolean safe)
    {
        float healthToConsume = entity.getMaxHealth() * percentage;

        if(entity instanceof Player player && player.isCreative())
            return new Pair<>(healthToConsume, healthToConsume);

        // The health is not consumed if this is safe and the player does not have more that half hearth
        float initialHealth = entity.getHealth();
        if(safe && initialHealth < 1.0F)
            return new Pair<>(healthToConsume, 0.0F);

        // The health consumed leaves the player with half hearth if this is safe
        float remaining = Math.max(safe ? 1.0F : 0.0F, initialHealth-healthToConsume);

        DamageSource source = ((_IModDamageSources)entity.level().damageSources()).demonicDamage();
        entity.hurt(source, initialHealth-remaining);

        // Returning the health that would be consumed, notice that now there is the demonction
        // enchantment, therefore returning the actual health after the damage would not work
        return new Pair<>(healthToConsume, initialHealth-remaining);
    }
}
