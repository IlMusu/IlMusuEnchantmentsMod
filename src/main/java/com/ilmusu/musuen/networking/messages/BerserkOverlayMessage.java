package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.enchantments.BerserkerEnchantment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

public class BerserkOverlayMessage extends _Message
{
    private int duration;

    public BerserkOverlayMessage()
    {
        super("berserk_overlay");
    }

    public BerserkOverlayMessage(int duration)
    {
        this();
        this.duration = duration;
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        buf.writeInt(this.duration);
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        this.duration = buf.readInt();
    }

    @Override
    public void handle(Player player)
    {
        BerserkerEnchantment.BerserkerOverlayRendering.setBerserkOverlay(this.duration);
    }
}
