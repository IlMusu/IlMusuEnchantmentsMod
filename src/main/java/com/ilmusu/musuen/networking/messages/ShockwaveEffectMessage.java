package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.enchantments.ShockwaveEnchantment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ShockwaveEffectMessage extends _Message
{
    private Vec3 pos;
    private Vec3 direction;
    private float size;

    public ShockwaveEffectMessage()
    {
        super("shockwave_effect");
    }

    public ShockwaveEffectMessage(Vec3 pos, Vec3 direction, float size)
    {
        this();
        this.pos = pos;
        this.direction = direction;
        this.size = size;
    }

    @Override
    public FriendlyByteBuf encode(FriendlyByteBuf buf)
    {
        buf.writeDouble(this.pos.x);
        buf.writeDouble(this.pos.y);
        buf.writeDouble(this.pos.z);
        buf.writeDouble(this.direction.x);
        buf.writeDouble(this.direction.y);
        buf.writeDouble(this.direction.z);
        buf.writeFloat(this.size);
        return buf;
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        this.pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.direction = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.size = buf.readFloat();
    }

    @Override
    public void handle(Player player)
    {
        ShockwaveEnchantment.spawnShockwaveEffects(player.level(), player.getRandom(), this.pos, this.size, this.direction);
    }
}
