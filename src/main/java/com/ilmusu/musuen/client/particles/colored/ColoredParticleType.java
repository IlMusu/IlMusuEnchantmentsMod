package com.ilmusu.musuen.client.particles.colored;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class ColoredParticleType extends ParticleType<ColoredParticleEffect>
{
	public ColoredParticleType()
	{
		super(true);
	}

	@Override
	public MapCodec<ColoredParticleEffect> codec()
	{
		return ColoredParticleEffect.CODEC;
	}

	@Override
	public StreamCodec<? super RegistryFriendlyByteBuf, ColoredParticleEffect> streamCodec()
	{
		return ColoredParticleEffect.PACKET_CODEC;
	}
}
