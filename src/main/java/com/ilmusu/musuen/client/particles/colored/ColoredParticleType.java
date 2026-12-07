package com.ilmusu.musuen.client.particles.colored;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleType;

public class ColoredParticleType extends ParticleType<ColoredParticleEffect>
{
	public ColoredParticleType()
	{
		super(true);
	}

	@Override
	public MapCodec<ColoredParticleEffect> getCodec()
	{
		return ColoredParticleEffect.CODEC;
	}

	@Override
	public PacketCodec<? super RegistryByteBuf, ColoredParticleEffect> getPacketCodec()
	{
		return ColoredParticleEffect.PACKET_CODEC;
	}
}
