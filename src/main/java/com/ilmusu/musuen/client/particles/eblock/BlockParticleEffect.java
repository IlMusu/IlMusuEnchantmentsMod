package com.ilmusu.musuen.client.particles.eblock;

import com.ilmusu.musuen.registries.ModParticles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockParticleEffect implements ParticleOptions
{
    public static final MapCodec<BlockParticleEffect> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(
                    Codec.INT.fieldOf("state").forGetter((data) -> Block.BLOCK_STATE_REGISTRY.getId(data.state)),
                    Codec.FLOAT.fieldOf("size").forGetter((data) -> data.size),
                    Codec.FLOAT.fieldOf("gravity").forGetter((data) -> data.gravity),
                    Codec.INT.fieldOf("life").forGetter((data) -> data.life))
            .apply(builder, (id, s, gr, l) -> new BlockParticleEffect(Block.BLOCK_STATE_REGISTRY.byId(id)).size(s).life(l).gravity(gr)));

    public static final StreamCodec<RegistryFriendlyByteBuf, BlockParticleEffect> PACKET_CODEC = StreamCodec.ofMember(
        (effect, buffer) -> effect.write(buffer),
        (buffer) ->
        {
            BlockState state = Block.BLOCK_STATE_REGISTRY.byId(buffer.readVarInt());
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
    public void write(FriendlyByteBuf buffer)
    {
        buffer.writeVarInt(Block.BLOCK_STATE_REGISTRY.getId(this.state));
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
