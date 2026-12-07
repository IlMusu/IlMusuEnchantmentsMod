package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface PlayerBreakSpeedCallback
{
    Event<PlayerBreakSpeedCallback> AFTER = EventFactory.createArrayBacked(PlayerBreakSpeedCallback.class,
            (listeners) -> (player, stack, pos) ->
            {
                float multiplier = 1;
                for (PlayerBreakSpeedCallback listener : listeners)
                    multiplier *= listener.handler(player, stack, pos);
                return multiplier;
            });

    float handler(Player player, ItemStack stack, BlockPos pos);
}
