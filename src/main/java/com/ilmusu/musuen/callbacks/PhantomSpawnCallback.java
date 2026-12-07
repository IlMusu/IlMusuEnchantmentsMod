package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;

public interface PhantomSpawnCallback
{
    Event<PhantomSpawnCallback> BEFORE = EventFactory.createArrayBacked(PhantomSpawnCallback.class,
            (listeners) -> (player, insomniaAmount) ->
            {
                for (PhantomSpawnCallback listener : listeners)
                    insomniaAmount *= listener.handler(player, insomniaAmount);
                return insomniaAmount;
            });

    float handler(Player player, float insomniaAmount);
}
