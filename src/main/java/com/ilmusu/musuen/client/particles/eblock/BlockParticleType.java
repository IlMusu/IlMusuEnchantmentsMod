package com.ilmusu.musuen.client.particles.eblock;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class BlockParticleType extends ParticleType<BlockParticleEffect>
{
    public BlockParticleType()
    {
        super(true);
    }

    @Override
    public MapCodec<BlockParticleEffect> codec()
    {
        return BlockParticleEffect.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, BlockParticleEffect> streamCodec()
    {
        return BlockParticleEffect.PACKET_CODEC;
    }
}
