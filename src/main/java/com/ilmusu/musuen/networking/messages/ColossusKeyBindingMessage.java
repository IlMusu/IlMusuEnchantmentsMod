package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.enchantments.ColossusEnchantment;
import net.minecraft.world.entity.player.Player;

public class ColossusKeyBindingMessage extends _KeyBindingMessage
{
    public ColossusKeyBindingMessage()
    {
        super("colossus_binding");
    }

    public ColossusKeyBindingMessage(int action, int modifiers)
    {
        super("colossus_binding", action, modifiers);
    }

    @Override
    public void handle(Player player)
    {
        ColossusEnchantment.onColossusKeyBindingPress(player);
    }
}
