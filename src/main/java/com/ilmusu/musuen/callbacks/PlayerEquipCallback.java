package com.ilmusu.musuen.callbacks;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface PlayerEquipCallback
{
    Event<PlayerEquipCallback> ARMOR = EventFactory.createArrayBacked(PlayerEquipCallback.class,
            (listeners) -> (player, stack, slot) ->
            {
                for (PlayerEquipCallback listener : listeners)
                    listener.handler(player, stack, slot);
            });

    Event<PlayerEquipCallback> MAINHAND = EventFactory.createArrayBacked(PlayerEquipCallback.class,
            (listeners) -> (player, stack, slot) ->
            {
                for (PlayerEquipCallback listener : listeners)
                    listener.handler(player, stack, slot);
            });

    void handler(Player player, ItemStack stack, EquipmentSlot slot);
}
