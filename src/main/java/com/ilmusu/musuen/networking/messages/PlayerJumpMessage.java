package com.ilmusu.musuen.networking.messages;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

public class PlayerJumpMessage extends _Message
{
    public PlayerJumpMessage()
    {
        super("player_jump");
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {

    }

    @Override
    public void handle(Player player)
    {
        // The player jumping mechanic is client side only but there are many problems with air jumps
        // Because of this reason the velocity needs to be synchronized on the server
        player.jumpFromGround();
        // The velocity does not need to be synced with the clients
        player.needsSync = false;
        // Resetting the fall distance also here
        player.fallDistance = 0.0F;
    }
}
