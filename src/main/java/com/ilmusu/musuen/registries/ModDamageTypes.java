package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class ModDamageTypes
{
    public static final ResourceKey<DamageType> DEMONIC_ENCHANTING = ModDamageTypes.of("demonic_enchanting");
    public static final ResourceKey<DamageType> DEMONIC_DAMAGE = ModDamageTypes.of("demonic_damage");
    public static final ResourceKey<DamageType> COLOSSUS = ModDamageTypes.of("colossus");

    public static ResourceKey<DamageType> of(String identifier)
    {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Resources.identifier(identifier));
    }
}
