package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface PlayerItemUseCallback
{
    Event<PlayerItemUseCallback> EVENT = EventFactory.createArrayBacked(PlayerItemUseCallback.class,
            (listeners) -> (player, hand, stack) ->
            {
                for (PlayerItemUseCallback listener : listeners)
                    listener.handler(player, hand, stack);
            });

    void handler(Player player, InteractionHand hand, ItemStack stack);
}
