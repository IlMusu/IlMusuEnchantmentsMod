package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.enchantments.SkyJumpEnchantment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class SkyJumpEffectMessage extends _Message
{
    private Vec3 pos;

    public SkyJumpEffectMessage()
    {
        super("sky_jump_effects");
    }

    public SkyJumpEffectMessage(LivingEntity jumper)
    {
        this();
        this.pos = jumper.position();
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        buf.writeDouble(this.pos.x);
        buf.writeDouble(this.pos.y);
        buf.writeDouble(this.pos.z);
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        this.pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    @Override
    public void handle(Player player)
    {
        if(!player.level().isClientSide())
        {
            this.sendToClientsTrackingAndSelf(player);
            return;
        }

        SkyJumpEnchantment.spawnSkyJumpEffects(player.level(), this.pos, player.getRandom());
    }
}
