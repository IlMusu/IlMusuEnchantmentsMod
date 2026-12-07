package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;

public interface PlayerHurtTiltCallback
{
    Event<PlayerHurtTiltCallback> EVENT = EventFactory.createArrayBacked(PlayerHurtTiltCallback.class,
            (listeners) -> (player) ->
            {
                float dumper = 1.0F;
                for (PlayerHurtTiltCallback listener : listeners)
                    dumper *= listener.handler(player);
                return dumper;
            });

    float handler(Player player);
}
