package com.ilmusu.musuen.client.particles.eblock;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class BlockParticle extends SingleQuadParticle
{
    private final SingleQuadParticle.Layer layer;
    private final float sampleU;
    private final float sampleV;

    protected BlockParticle(ClientLevel level, Vec3 pos, Vec3 vel, BlockParticleEffect options, BlockState state)
    {
        super(level, pos.x, pos.y, pos.z, Minecraft.getInstance().getModelManager().getBlockStateModelSet().getParticleMaterial(state).sprite());
        this.layer = SingleQuadParticle.Layer.bySprite(this.sprite);
        this.quadSize = options.getSize();
        this.lifetime = options.getLife();
        this.age = 0;
        this.xd = vel.x;
        this.yd = vel.y;
        this.zd = vel.z;
        this.hasPhysics = true;
        this.gravity = options.getGravity();
        this.sampleU = this.random.nextFloat() * 3.0f;
        this.sampleV = this.random.nextFloat() * 3.0f;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer()
    {
        return this.layer;
    }

    @Override
    protected float getU0()
    {
        return this.sprite.getU((this.sampleU + 1.0f) / 4.0f);
    }

    @Override
    protected float getU1()
    {
        return this.sprite.getU(this.sampleU / 4.0f);
    }

    @Override
    protected float getV0()
    {
        return this.sprite.getV(this.sampleV / 4.0f);
    }

    @Override
    protected float getV1()
    {
        return this.sprite.getV((this.sampleV + 1.0f) / 4.0f);
    }

    @SuppressWarnings("unused")
    public static class Factory implements ParticleProvider<BlockParticleEffect>
    {
        public Factory(SpriteSet sprite)
        {
        }

        @Override
        public Particle createParticle(BlockParticleEffect data, ClientLevel world, double x, double y, double z, double xs, double ys, double zs, RandomSource random)
        {
            return new BlockParticle(world, new Vec3(x, y, z), new Vec3(xs, ys, zs), data, data.getState());
        }
    }
}
