package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;

public interface FireworkElytraSpeedCallback
{
    Event<FireworkElytraSpeedCallback> EVENT = EventFactory.createArrayBacked(FireworkElytraSpeedCallback.class,
            (listeners) -> (player, firework, velocity) ->
            {
                for (FireworkElytraSpeedCallback listener : listeners)
                    velocity = listener.handler(player, firework, velocity);
                return velocity;
            });

    Vec3 handler(LivingEntity shooter, FireworkRocketEntity firework, Vec3 velocity);
}
