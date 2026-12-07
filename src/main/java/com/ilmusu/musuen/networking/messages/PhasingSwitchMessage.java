package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.enchantments.PhasingEnchantment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

public class PhasingSwitchMessage extends _Message
{
    private boolean entering;

    public PhasingSwitchMessage()
    {
        super("phasing_switch");
    }

    public PhasingSwitchMessage(boolean entering)
    {
        this();
        this.entering = entering;
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        buf.writeBoolean(this.entering);
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        this.entering = buf.readBoolean();
    }

    @Override
    public void handle(Player player)
    {
        PhasingEnchantment.onClientPlayerPhasing(this.entering);
    }
}
