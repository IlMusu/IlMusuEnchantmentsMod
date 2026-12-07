package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.client.particles.colored.ColoredParticle;
import com.ilmusu.musuen.client.particles.colored.ColoredParticleType;
import com.ilmusu.musuen.client.particles.colored_enchant.ColoredGlyphParticle;
import com.ilmusu.musuen.client.particles.colored_enchant.ColoredGlyphParticleType;
import com.ilmusu.musuen.client.particles.eblock.BlockParticle;
import com.ilmusu.musuen.client.particles.eblock.BlockParticleType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModParticles
{
    public static final ColoredParticleType COLORED = new ColoredParticleType();
    public static final ColoredGlyphParticleType COLORED_GLYPH = new ColoredGlyphParticleType();
    public static final BlockParticleType BLOCK = new BlockParticleType();

    public static void register()
    {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Resources.identifier("colored"), COLORED);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Resources.identifier("colored_glyph"), COLORED_GLYPH);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Resources.identifier("block"), BLOCK);
    }

    @Environment(EnvType.CLIENT)
    public static void registerFactories()
    {
        ParticleProviderRegistry.getInstance().register(COLORED, ColoredParticle.Factory::new);
        ParticleProviderRegistry.getInstance().register(COLORED_GLYPH, ColoredGlyphParticle.Factory::new);
        ParticleProviderRegistry.getInstance().register(BLOCK, BlockParticle.Factory::new);
    }
}
