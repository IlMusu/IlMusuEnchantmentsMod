package com.ilmusu.musuen.client.particles.eblock;

import com.ilmusu.musuen.registries.ModParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

public class BlockParticleEffect implements ParticleEffect
{
    public static final MapCodec<BlockParticleEffect> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(
                    Codec.INT.fieldOf("state").forGetter((data) -> Block.STATE_IDS.getRawId(data.state)),
                    Codec.FLOAT.fieldOf("size").forGetter((data) -> data.size),
                    Codec.FLOAT.fieldOf("gravity").forGetter((data) -> data.gravity),
                    Codec.INT.fieldOf("life").forGetter((data) -> data.life))
            .apply(builder, (id, s, gr, l) -> new BlockParticleEffect(Block.STATE_IDS.get(id)).size(s).life(l).gravity(gr)));

    public static final PacketCodec<RegistryByteBuf, BlockParticleEffect> PACKET_CODEC = PacketCodec.of(
        (effect, buffer) -> effect.write(buffer),
        (buffer) ->
        {
            BlockState state = Block.STATE_IDS.get(buffer.readVarInt());
            float size = buffer.readFloat();
            float gravity = buffer.readFloat();
            int life = buffer.readInt();
            return new BlockParticleEffect(state).size(size).life(life).gravity(gravity);
        });

    private final BlockState state;

    private float size = 1;
    private float gravity = 0.0F;
    private int life = 20;

    public BlockParticleEffect(BlockState state)
    {
        this.state = state;
    }

    public BlockParticleEffect size(float size)
    {
        this.size = size;
        return this;
    }

    public BlockParticleEffect life(int life)
    {
        this.life = life;
        return this;
    }

    public BlockParticleEffect gravity(float gravity)
    {
        this.gravity = gravity;
        return this;
    }

    @Override
    public ParticleType<?> getType()
    {
        return ModParticles.BLOCK;
    }
    public void write(PacketByteBuf buffer)
    {
        buffer.writeVarInt(Block.STATE_IDS.getRawId(this.state));
        buffer.writeFloat(this.size);
        buffer.writeFloat(this.gravity);
        buffer.writeInt(this.life);
    }

    @Environment(EnvType.CLIENT)
    public BlockState getState()
    {
        return this.state;
    }

    @Environment(EnvType.CLIENT)
    public float getSize()
    {
        return this.size;
    }

    @Environment(EnvType.CLIENT)
    public int getLife()
    {
        return this.life;
    }

    @Environment(EnvType.CLIENT)
    public float getGravity()
    {
        return this.gravity;
    }
}
