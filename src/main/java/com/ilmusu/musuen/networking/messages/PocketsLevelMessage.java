package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.mixins.interfaces._IPlayerPockets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

public class PocketsLevelMessage extends _Message
{
    private int level;

    public PocketsLevelMessage()
    {
        super("pockets_level");
    }

    public PocketsLevelMessage(Player player)
    {
        this();
        this.level = ((_IPlayerPockets)player).getPocketLevel();
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        buf.writeInt(this.level);
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        this.level = buf.readInt();
    }

    @Override
    public void handle(Player player)
    {
        ((_IPlayerPockets)player).updatePocketsLevel(player.level(), this.level);
    }
}
