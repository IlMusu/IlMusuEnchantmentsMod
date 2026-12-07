package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public interface LivingEntityJumpCallback
{
    Event<LivingEntityJumpCallback> EVENT = EventFactory.createArrayBacked(LivingEntityJumpCallback.class,
            (listeners) -> (entity, velocity) ->
            {
                for (LivingEntityJumpCallback listener : listeners)
                    velocity = listener.handler(entity, velocity);
                return velocity;
            });

    Vec3 handler(LivingEntity entity, Vec3 velocity);
}
