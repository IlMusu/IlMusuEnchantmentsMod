package com.ilmusu.musuen.client.particles.colored;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ColoredParticle extends SingleQuadParticle
{
	private final SpriteSet animatedSprite;

	protected ColoredParticle(ClientLevel level, Vec3 pos, Vec3 vel, ColoredParticleEffect options, SpriteSet sprite)
	{
		super(level, pos.x, pos.y, pos.z, sprite.first());

		this.animatedSprite = sprite;
		this.rCol = options.getRed();
		this.gCol = options.getGreen();
		this.bCol = options.getBlue();
		this.alpha = options.getAlpha();
		this.quadSize = options.getSize();
		this.lifetime = options.getLife();
		this.age = 0;
		this.xd = vel.x;
		this.yd = vel.y;
		this.zd = vel.z;
		this.hasPhysics = true;
		this.gravity = options.getGravity();
		this.setSpriteFromAge(this.animatedSprite);
	}

	@Override
	protected SingleQuadParticle.Layer getLayer()
	{
		return SingleQuadParticle.Layer.OPAQUE;
	}

	@Override
	public void tick()
	{
		super.tick();
		this.setSpriteFromAge(this.animatedSprite);
	}

	public static class Factory implements ParticleProvider<ColoredParticleEffect>
	{
		private final SpriteSet sprites;

		public Factory(SpriteSet sprite)
		{
			this.sprites = sprite;
		}

		@Override
		public Particle createParticle(ColoredParticleEffect data, ClientLevel world, double x, double y, double z, double xs, double ys, double zs, RandomSource random)
		{
			return new ColoredParticle(world, new Vec3(x, y, z), new Vec3(xs, ys, zs), data, this.sprites);
		}
	}
}
