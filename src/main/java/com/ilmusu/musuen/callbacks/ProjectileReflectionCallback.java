package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;

public interface ProjectileReflectionCallback
{
    Event<ProjectileReflectionCallback> BEFORE = EventFactory.createArrayBacked(ProjectileReflectionCallback.class,
            (listeners) -> (hit, projectile) ->
            {
                for (ProjectileReflectionCallback listener : listeners)
                    listener.handler(hit, projectile);
            });

    void handler(EntityHitResult hit, AbstractArrow projectile);
}
