package com.ilmusu.musuen.client.particles.colored_enchant;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleType;

public class ColoredGlyphParticleType extends ParticleType<ColoredGlyphParticleEffect>
{
    public ColoredGlyphParticleType()
    {
        super(true);
    }

    @Override
    public MapCodec<ColoredGlyphParticleEffect> getCodec()
    {
        return ColoredGlyphParticleEffect.CODEC;
    }

    @Override
    public PacketCodec<? super RegistryByteBuf, ColoredGlyphParticleEffect> getPacketCodec()
    {
        return ColoredGlyphParticleEffect.PACKET_CODEC;
    }
}
