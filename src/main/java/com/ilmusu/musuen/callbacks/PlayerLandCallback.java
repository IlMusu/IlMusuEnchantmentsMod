package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;

public interface PlayerLandCallback
{
    Event<PlayerLandCallback> EVENT = EventFactory.createArrayBacked(PlayerLandCallback.class,
            (listeners) -> (player, fallDistance) ->
            {
                for (PlayerLandCallback listener : listeners)
                    listener.handler(player, fallDistance);
            });

    void handler(Player player, float fallDistance);
}
