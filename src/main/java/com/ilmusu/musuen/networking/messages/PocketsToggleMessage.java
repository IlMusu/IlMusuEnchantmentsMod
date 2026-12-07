package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.mixins.interfaces._IPlayerPockets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

public class PocketsToggleMessage extends _Message
{
    private boolean areOpen;

    public PocketsToggleMessage()
    {
        super("pockets_toggle");
    }

    public PocketsToggleMessage(Player player)
    {
        this();
        this.areOpen = ((_IPlayerPockets)player).arePocketsOpen();
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        buf.writeBoolean(this.areOpen);
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        this.areOpen = buf.readBoolean();
    }

    @Override
    public void handle(Player player)
    {
        ((_IPlayerPockets)player).setPocketsOpen(this.areOpen);
    }
}

