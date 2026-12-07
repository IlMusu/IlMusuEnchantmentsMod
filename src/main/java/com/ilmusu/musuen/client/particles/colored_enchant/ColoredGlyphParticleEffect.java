package com.ilmusu.musuen.client.particles.colored_enchant;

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
import java.awt.*;

public class ColoredGlyphParticleEffect implements ParticleOptions
{
    public static final MapCodec<ColoredGlyphParticleEffect> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(
                    Codec.FLOAT.fieldOf("r").forGetter((data) -> data.red),
                    Codec.FLOAT.fieldOf("g").forGetter((data) -> data.green),
                    Codec.FLOAT.fieldOf("b").forGetter((data) -> data.blue),
                    Codec.FLOAT.fieldOf("a").forGetter((data) -> data.alpha),
                    Codec.FLOAT.fieldOf("size").forGetter((data) -> data.size))
            .apply(builder, (r, g, b, a, s) -> new ColoredGlyphParticleEffect(r, g, b, a).size(s)));

    public static final StreamCodec<RegistryFriendlyByteBuf, ColoredGlyphParticleEffect> PACKET_CODEC = StreamCodec.ofMember(
        (effect, buffer) -> effect.write(buffer),
        (buffer) ->
        {
            float r = buffer.readFloat();
            float g = buffer.readFloat();
            float b = buffer.readFloat();
            float a = buffer.readFloat();
            float size = buffer.readFloat();
            return new ColoredGlyphParticleEffect(r, g, b, a).size(size);
        });

    private final float red;
    private final float green;
    private final float blue;
    private final float alpha;

    private float size = 1;

    public ColoredGlyphParticleEffect(float red, float green, float blue, float alpha)
    {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
    }

    public ColoredGlyphParticleEffect(Color color)
    {
        this.red = color.getRed() / 255.0F;
        this.green = color.getGreen() / 255.0F;
        this.blue = color.getBlue() / 255.0F;
        this.alpha = color.getAlpha() / 255.0F;
    }

    public ColoredGlyphParticleEffect size(float size)
    {
        this.size = size;
        return this;
    }

    @Override
    public ParticleType<?> getType()
    {
        return ModParticles.COLORED_GLYPH;
    }
    public void write(FriendlyByteBuf buffer)
    {
        buffer.writeFloat(this.red);
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeFloat(this.alpha);
        buffer.writeFloat(this.size);
    }

    @Environment(EnvType.CLIENT)
    public float getRed()
    {
        return this.red;
    }

    @Environment(EnvType.CLIENT)
    public float getGreen()
    {
        return this.green;
    }

    @Environment(EnvType.CLIENT)
    public float getBlue()
    {
        return this.blue;
    }

    @Environment(EnvType.CLIENT)
    public float getAlpha()
    {
        return this.alpha;
    }

    @Environment(EnvType.CLIENT)
    public float getSize()
    {
        return this.size;
    }
}
