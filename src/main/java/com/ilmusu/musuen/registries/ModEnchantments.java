package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.enchantments.*;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public class ModEnchantments
{
    public static final ResourceKey<Enchantment> LACERATION = key("laceration");
    public static final ResourceKey<Enchantment> SKEWERING = key("skewering");
    public static final ResourceKey<Enchantment> BERSERKER = key("berserker");
    public static final ResourceKey<Enchantment> UNEARTHING = key("unearthing");
    public static final ResourceKey<Enchantment> OVERCHARGED = key("overcharged");
    public static final ResourceKey<Enchantment> PHASING = key("phasing");
    public static final ResourceKey<Enchantment> GUILLOTINING = key("guillotining");
    public static final ResourceKey<Enchantment> DEMONCTION = key("demonction");
    public static final ResourceKey<Enchantment> REACHING = key("reaching");
    public static final ResourceKey<Enchantment> POCKETED = key("pocketed");
    public static final ResourceKey<Enchantment> VEIN_MINER = key("vein_miner");
    public static final ResourceKey<Enchantment> ATTRACTION = key("attraction");
    public static final ResourceKey<Enchantment> METEORITY = key("meteority");
    public static final ResourceKey<Enchantment> WINGSPAN = key("wingspan");
    public static final ResourceKey<Enchantment> ALIGHTING = key("alighting");
    public static final ResourceKey<Enchantment> TELEKINESIS = key("telekinesis");
    public static final ResourceKey<Enchantment> SKY_JUMP = key("sky_jump");
    public static final ResourceKey<Enchantment> LONG_JUMP = key("long_jump");
    public static final ResourceKey<Enchantment> SKYHOOK = key("skyhook");
    public static final ResourceKey<Enchantment> REFLECTION = key("reflection");
    public static final ResourceKey<Enchantment> SHOCKWAVE = key("shockwave");
    public static final ResourceKey<Enchantment> COVERAGE = key("coverage");
    public static final ResourceKey<Enchantment> EVERLASTING = key("everlasting");
    public static final ResourceKey<Enchantment> ZERO_GRAVITY = key("zero_gravity");
    public static final ResourceKey<Enchantment> DREAMLIKE = key("dreamlike");
    public static final ResourceKey<Enchantment> GLUTTONY = key("gluttony");
    public static final ResourceKey<Enchantment> MULTI_ARROW = key("multi_arrow");
    public static final ResourceKey<Enchantment> SCYTHING = key("scything");
    public static final ResourceKey<Enchantment> EVOLVING = key("evolving");
    public static final ResourceKey<Enchantment> EXPERIENCING = key("experiencing");
    public static final ResourceKey<Enchantment> CRITTING = key("critting");
    public static final ResourceKey<Enchantment> COLOSSUS = key("colossus");

    // The code extensions of the enchantments (additional attack damage, break speed, ...)
    private static final Map<ResourceKey<Enchantment>, _IEnchantmentExtensions> EXTENSIONS = new HashMap<>();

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

    private static ResourceKey<Enchantment> key(String name)
    {
        return ResourceKey.create(Registries.ENCHANTMENT, Resources.identifier(name));
    }

    private static void registerEnchantment(ResourceKey<Enchantment> key, Supplier<Object> constructor)
    {
        // Creating the enchantment logic, which also registers all the callbacks it needs
        Object logic = constructor.get();
        if(logic instanceof _IEnchantmentExtensions extensions)
            EXTENSIONS.put(key, extensions);
    }

    @Nullable
    public static _IEnchantmentExtensions getExtensions(Holder<Enchantment> enchantment)
    {
        return enchantment.unwrapKey().map(EXTENSIONS::get).orElse(null);
    }
}
