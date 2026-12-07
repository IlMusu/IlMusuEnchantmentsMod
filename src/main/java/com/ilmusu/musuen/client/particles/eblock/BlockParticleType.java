package com.ilmusu.musuen.client.particles.eblock;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleType;

public class BlockParticleType extends ParticleType<BlockParticleEffect>
{
    public BlockParticleType()
    {
        super(true);
    }

    @Override
    public MapCodec<BlockParticleEffect> getCodec()
    {
        return BlockParticleEffect.CODEC;
    }

    @Override
    public PacketCodec<? super RegistryByteBuf, BlockParticleEffect> getPacketCodec()
    {
        return BlockParticleEffect.PACKET_CODEC;
    }
}
