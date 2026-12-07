package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.enchantments.*;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModEnchantments
{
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
        registerEnchantment(LACERATION, LacerationEnchantment::new);
        registerEnchantment(SKEWERING, SkeweringEnchantment::new);
        registerEnchantment(BERSERKER, BerserkerEnchantment::new);
        registerEnchantment(UNEARTHING, UnearthingEnchantment::new);
        registerEnchantment(OVERCHARGED, OverchargeEnchantment::new);
        registerEnchantment(PHASING, PhasingEnchantment::new);
        registerEnchantment(GUILLOTINING, GuillotiningEnchantment::new);
        registerEnchantment(LONG_JUMP, LongJumpEnchantment::new);
        registerEnchantment(DEMONCTION, DemonctionEnchantment::new);
        registerEnchantment(REACHING, ReachingEnchantment::new);
        registerEnchantment(POCKETED, PocketedEnchantment::new);
        registerEnchantment(VEIN_MINER, VeinMinerEnchantment::new);
        registerEnchantment(ATTRACTION, AttractionEnchantment::new);
        registerEnchantment(METEORITY, MeteorityEnchantment::new);
        registerEnchantment(WINGSPAN, WingspanEnchantment::new);
        registerEnchantment(ALIGHTING, AlightingEnchantment::new);
        registerEnchantment(TELEKINESIS, TelekinesisEnchantment::new);
        registerEnchantment(SKY_JUMP, SkyJumpEnchantment::new);
        registerEnchantment(SKYHOOK, SkyhookEnchantment::new);
        registerEnchantment(REFLECTION, ReflectionEnchantment::new);
        registerEnchantment(SHOCKWAVE, ShockwaveEnchantment::new);
        registerEnchantment(COVERAGE, CoverageEnchantment::new);
        registerEnchantment(EVERLASTING, EverlastingEnchantment::new);
        registerEnchantment(ZERO_GRAVITY, ZeroGravityEnchantment::new);
        registerEnchantment(DREAMLIKE, DreamlikeEnchantment::new);
        registerEnchantment(GLUTTONY, GluttonyEnchantment::new);
        registerEnchantment(MULTI_ARROW, MultiArrowEnchantment::new);
        registerEnchantment(SCYTHING, ScythingEnchantment::new);
        registerEnchantment(EVOLVING, EvolvingEnchantment::new);
        registerEnchantment(EXPERIENCING, ExperiencingEnchantment::new);
        //registerEnchantment(CRITTING, CritterEnchantment::new);
        registerEnchantment(COLOSSUS, ColossusEnchantment::new);

    }

    private static RegistryKey<Enchantment> key(String name)
    {
        return RegistryKey.of(RegistryKeys.ENCHANTMENT, Resources.identifier(name));
    }

    private static void registerEnchantment(RegistryKey<Enchantment> key, Supplier<Object> constructor)
    {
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
}
