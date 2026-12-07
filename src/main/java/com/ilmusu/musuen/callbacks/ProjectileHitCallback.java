package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;

public interface ProjectileHitCallback
{
    Event<ProjectileHitCallback> AFTER = EventFactory.createArrayBacked(ProjectileHitCallback.class,
            (listeners) -> (projectile, result) ->
            {
                for (ProjectileHitCallback listener : listeners)
                    listener.handler(projectile, result);
            });

    void handler(Projectile projectile, HitResult result);
}
