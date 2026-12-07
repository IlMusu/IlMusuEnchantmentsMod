package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface ProjectileShotCallback
{
    Event<ProjectileShotCallback> AFTER = EventFactory.createArrayBacked(ProjectileShotCallback.class,
            (listeners) -> (shooter, projectileContainer, projectile) ->
            {
                for (ProjectileShotCallback listener : listeners)
                    listener.handler(shooter, projectileContainer, projectile);
            });

    Event<ProjectileShotCallback> AFTER_MULTIPLE = EventFactory.createArrayBacked(ProjectileShotCallback.class,
            (listeners) -> (shooter, projectileContainer, projectile) ->
            {
                for(ProjectileShotCallback listener : listeners)
                    listener.handler(shooter, projectileContainer, projectile);
            });

    void handler(@Nullable LivingEntity shooter, ItemStack projectileContainer, @Nullable Projectile projectile);
}
