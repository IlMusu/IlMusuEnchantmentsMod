package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

public class ModDamageTypeTags
{
    public static final TagKey<DamageType> BYPASSES_DEMONCTION = ModDamageTypeTags.of("bypasses_demonction");
    public static final TagKey<DamageType> IS_DEMONIC = ModDamageTypeTags.of("is_demonic");

    private static TagKey<DamageType> of(String identifier)
    {
        return TagKey.create(Registries.DAMAGE_TYPE, Resources.identifier(identifier));
    }
}
