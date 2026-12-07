package com.ilmusu.musuen.client.particles.colored_enchant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class ColoredGlyphParticleType extends ParticleType<ColoredGlyphParticleEffect>
{
    public ColoredGlyphParticleType()
    {
        super(true);
    }

    @Override
    public MapCodec<ColoredGlyphParticleEffect> codec()
    {
        return ColoredGlyphParticleEffect.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, ColoredGlyphParticleEffect> streamCodec()
    {
        return ColoredGlyphParticleEffect.PACKET_CODEC;
    }
}
