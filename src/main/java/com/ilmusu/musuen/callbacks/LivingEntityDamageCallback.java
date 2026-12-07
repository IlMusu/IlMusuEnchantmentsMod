package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public interface LivingEntityDamageCallback
{
    Event<LivingEntityDamageCallback> BEFORE_PROTECTION = EventFactory.createArrayBacked(LivingEntityDamageCallback.class,
            (listeners) -> (entity, source, damage) ->
            {
                for (LivingEntityDamageCallback listener : listeners)
                    damage = listener.handler(entity, source, damage);
                return damage;
            });

    Event<LivingEntityDamageCallback> BEFORE_FALL = EventFactory.createArrayBacked(LivingEntityDamageCallback.class,
            (listeners) -> (entity, source, damage) ->
            {
                for (LivingEntityDamageCallback listener : listeners)
                    damage = listener.handler(entity, source, damage);
                return damage;
            });

    Event<LivingEntityDamageCallback> AFTER = EventFactory.createArrayBacked(LivingEntityDamageCallback.class,
            (listeners) -> (entity, source, damage) ->
            {
                for (LivingEntityDamageCallback listener : listeners)
                    listener.handler(entity, source, damage);
                return damage;
            });

    float handler(LivingEntity entity, DamageSource source, float damage);
}
