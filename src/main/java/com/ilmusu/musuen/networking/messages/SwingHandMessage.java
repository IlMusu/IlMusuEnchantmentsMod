package com.ilmusu.musuen.networking.messages;

import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public class SwingHandMessage extends _Message
{
    public SwingHandMessage()
    {
        super("swing_hand");
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf) {

    }

    @Override
    public void handle(Player player)
    {
        // Swinging the player hand
        player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
    }
}
