package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.enchantments.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModEnchantments
{
    // Since Minecraft 1.21 the enchantments are data driven: they are defined inside the data pack of the mod
    // (data/musuen/enchantment) and the code can only reference them through their registry keys.
    public static final RegistryKey<Enchantment> LACERATION = key("laceration");
    public static final RegistryKey<Enchantment> SKEWERING = key("skewering");
    public static final RegistryKey<Enchantment> BERSERKER = key("berserker");
    public static final RegistryKey<Enchantment> UNEARTHING = key("unearthing");
    public static final RegistryKey<Enchantment> OVERCHARGED = key("overcharged");
    public static final RegistryKey<Enchantment> PHASING = key("phasing");
    public static final RegistryKey<Enchantment> GUILLOTINING = key("guillotining");
    public static final RegistryKey<Enchantment> DEMONCTION = key("demonction");
    public static final RegistryKey<Enchantment> REACHING = key("reaching");
    public static final RegistryKey<Enchantment> POCKETED = key("pocketed");
    public static final RegistryKey<Enchantment> VEIN_MINER = key("vein_miner");
    public static final RegistryKey<Enchantment> ATTRACTION = key("attraction");
    public static final RegistryKey<Enchantment> METEORITY = key("meteority");
    public static final RegistryKey<Enchantment> WINGSPAN = key("wingspan");
    public static final RegistryKey<Enchantment> ALIGHTING = key("alighting");
    public static final RegistryKey<Enchantment> TELEKINESIS = key("telekinesis");
    public static final RegistryKey<Enchantment> SKY_JUMP = key("sky_jump");
    public static final RegistryKey<Enchantment> LONG_JUMP = key("long_jump");
    public static final RegistryKey<Enchantment> SKYHOOK = key("skyhook");
    public static final RegistryKey<Enchantment> REFLECTION = key("reflection");
    public static final RegistryKey<Enchantment> SHOCKWAVE = key("shockwave");
    public static final RegistryKey<Enchantment> COVERAGE = key("coverage");
    public static final RegistryKey<Enchantment> EVERLASTING = key("everlasting");
    public static final RegistryKey<Enchantment> ZERO_GRAVITY = key("zero_gravity");
    public static final RegistryKey<Enchantment> DREAMLIKE = key("dreamlike");
    public static final RegistryKey<Enchantment> GLUTTONY = key("gluttony");
    public static final RegistryKey<Enchantment> MULTI_ARROW = key("multi_arrow");
    public static final RegistryKey<Enchantment> SCYTHING = key("scything");
    public static final RegistryKey<Enchantment> EVOLVING = key("evolving");
    public static final RegistryKey<Enchantment> EXPERIENCING = key("experiencing");
    public static final RegistryKey<Enchantment> CRITTING = key("critting");
    public static final RegistryKey<Enchantment> COLOSSUS = key("colossus");

    // The code extensions of the enchantments (additional attack damage, break speed, ...)
    private static final Map<RegistryKey<Enchantment>, _IEnchantmentExtensions> EXTENSIONS = new HashMap<>();

    public static void register()
    {
        registerEnchantmentIfEnabled(LACERATION, LacerationEnchantment::new);
        registerEnchantmentIfEnabled(SKEWERING, SkeweringEnchantment::new);
        registerEnchantmentIfEnabled(BERSERKER, BerserkerEnchantment::new);
        registerEnchantmentIfEnabled(UNEARTHING, UnearthingEnchantment::new);
        registerEnchantmentIfEnabled(OVERCHARGED, OverchargeEnchantment::new);
        registerEnchantmentIfEnabled(PHASING, PhasingEnchantment::new);
        registerEnchantmentIfEnabled(GUILLOTINING, GuillotiningEnchantment::new);
        registerEnchantmentIfEnabled(LONG_JUMP, LongJumpEnchantment::new);
        registerEnchantmentIfEnabled(DEMONCTION, DemonctionEnchantment::new);
        registerEnchantmentIfEnabled(REACHING, ReachingEnchantment::new);
        registerEnchantmentIfEnabled(POCKETED, PocketedEnchantment::new);
        registerEnchantmentIfEnabled(VEIN_MINER, VeinMinerEnchantment::new);
        registerEnchantmentIfEnabled(ATTRACTION, AttractionEnchantment::new);
        registerEnchantmentIfEnabled(METEORITY, MeteorityEnchantment::new);
        registerEnchantmentIfEnabled(WINGSPAN, WingspanEnchantment::new);
        registerEnchantmentIfEnabled(ALIGHTING, AlightingEnchantment::new);
        registerEnchantmentIfEnabled(TELEKINESIS, TelekinesisEnchantment::new);
        registerEnchantmentIfEnabled(SKY_JUMP, SkyJumpEnchantment::new);
        registerEnchantmentIfEnabled(SKYHOOK, SkyhookEnchantment::new);
        registerEnchantmentIfEnabled(REFLECTION, ReflectionEnchantment::new);
        registerEnchantmentIfEnabled(SHOCKWAVE, ShockwaveEnchantment::new);
        registerEnchantmentIfEnabled(COVERAGE, CoverageEnchantment::new);
        registerEnchantmentIfEnabled(EVERLASTING, EverlastingEnchantment::new);
        registerEnchantmentIfEnabled(ZERO_GRAVITY, ZeroGravityEnchantment::new);
        registerEnchantmentIfEnabled(DREAMLIKE, DreamlikeEnchantment::new);
        registerEnchantmentIfEnabled(GLUTTONY, GluttonyEnchantment::new);
        registerEnchantmentIfEnabled(MULTI_ARROW, MultiArrowEnchantment::new);
        registerEnchantmentIfEnabled(SCYTHING, ScythingEnchantment::new);
        registerEnchantmentIfEnabled(EVOLVING, EvolvingEnchantment::new);
        registerEnchantmentIfEnabled(EXPERIENCING, ExperiencingEnchantment::new);
        //registerEnchantmentIfEnabled(CRITTING, CritterEnchantment::new);
        registerEnchantmentIfEnabled(COLOSSUS, ColossusEnchantment::new);

        // The enchantments which are disabled in the configuration are not loaded from the data pack
        ResourceConditions.register(EnchantmentEnabledCondition.TYPE);
    }

    private static RegistryKey<Enchantment> key(String name)
    {
        return RegistryKey.of(RegistryKeys.ENCHANTMENT, Resources.identifier(name));
    }

    private static void registerEnchantmentIfEnabled(RegistryKey<Enchantment> key, Supplier<Object> constructor)
    {
        // Registering the configs and checking if enabled
        String name = key.getValue().getPath();
        if(!ModConfigurations.registerEnchantmentConfig(name))
            return;

        // Creating the enchantment logic, which also registers all the callbacks it needs
        Object logic = constructor.get();
        if(logic instanceof _IEnchantmentExtensions extensions)
            EXTENSIONS.put(key, extensions);
    }

    @Nullable
    public static _IEnchantmentExtensions getExtensions(RegistryEntry<Enchantment> enchantment)
    {
        return enchantment.getKey().map(EXTENSIONS::get).orElse(null);
    }

    public record EnchantmentEnabledCondition(String enchantment) implements ResourceCondition
    {
        public static final MapCodec<EnchantmentEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("enchantment").forGetter(EnchantmentEnabledCondition::enchantment)
        ).apply(instance, EnchantmentEnabledCondition::new));

        public static final ResourceConditionType<EnchantmentEnabledCondition> TYPE =
            ResourceConditionType.create(Resources.identifier("enchantment_enabled"), CODEC);

        @Override
        public ResourceConditionType<?> getType()
        {
            return TYPE;
        }

        @Override
        public boolean test(@Nullable RegistryWrapper.WrapperLookup registryLookup)
        {
            return ModConfigurations.isEnchantmentEnabled(this.enchantment);
        }
    }

}
