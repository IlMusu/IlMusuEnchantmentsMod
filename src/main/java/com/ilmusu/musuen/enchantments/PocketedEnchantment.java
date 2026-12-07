package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.PlayerEquipCallback;
import com.ilmusu.musuen.mixins.interfaces._IPlayerPockets;
import com.ilmusu.musuen.registries.ModEnchantments;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class PocketedEnchantment
{
    static
    {
        PlayerEquipCallback.ARMOR.register(((player, stack, slot) ->
        {
            if(player.getWorld().isClient || slot != EquipmentSlot.LEGS)
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.POCKETED, stack);
            ((_IPlayerPockets)player).updatePocketsLevel(player.getWorld(), level);
        }));

        ServerPlayConnectionEvents.JOIN.register(((handler, sender, server) ->
        {
            ItemStack stack = handler.player.getEquippedStack(EquipmentSlot.LEGS);
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.POCKETED, stack);
            ((_IPlayerPockets)handler.player).updatePocketsLevel(handler.player.getWorld(), level);
        }));
    }
}
