package com.ilmusu.musuen.mixins.interfaces;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public interface _IModDamageSources
{
    DamageSource demonicEnchanting();

    DamageSource demonicDamage();

    DamageSource colossus(@Nullable Entity attacker);
}
