package com.ilmusu.musuen.client.particles.colored_enchant;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ColoredGlyphParticle extends FlyTowardsPositionParticle
{
	protected ColoredGlyphParticle(ClientLevel level, Vec3 pos, Vec3 vel, ColoredGlyphParticleEffect options, TextureAtlasSprite sprite)
	{
		super(level, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z, sprite);

		this.rCol = options.getRed();
		this.gCol = options.getGreen();
		this.bCol = options.getBlue();
		this.alpha = options.getAlpha();
	}

	public static class Factory implements ParticleProvider<ColoredGlyphParticleEffect>
	{
		private final SpriteSet sprites;

		public Factory(SpriteSet sprite)
		{
			this.sprites = sprite;
		}

		@Override
		public Particle createParticle(ColoredGlyphParticleEffect data, ClientLevel world, double x, double y, double z, double xs, double ys, double zs, RandomSource random)
		{
			return new ColoredGlyphParticle(world, new Vec3(x, y, z), new Vec3(xs, ys, zs), data, this.sprites.get(random));
		}
	}
}
