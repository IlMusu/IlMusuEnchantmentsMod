package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

public interface EntityRendererCallback
{
    Event<EntityRendererCallback> AFTER_EXTRACTING_STATE = EventFactory.createArrayBacked(EntityRendererCallback.class,
            (listeners) -> (entity, state, tickDelta) ->
            {
                for (EntityRendererCallback listener : listeners)
                    listener.handler(entity, state, tickDelta);
            });

    void handler(Entity entity, EntityRenderState state, float tickDelta);
}
