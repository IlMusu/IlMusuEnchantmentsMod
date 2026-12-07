package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

public interface EntityEquipmentDropCallback
{
    Event<EntityEquipmentDropCallback> EVENT = EventFactory.createArrayBacked(EntityEquipmentDropCallback.class,
            (listeners) -> (entity, source, causedByPlayer) ->
            {
                for (EntityEquipmentDropCallback listener : listeners)
                    listener.handler(entity, source, causedByPlayer);
            });

    void handler(Entity entity, DamageSource source, boolean causedByPlayer);
}
