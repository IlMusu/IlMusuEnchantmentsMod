package com.ilmusu.musuen.mixins.interfaces;

import net.minecraft.world.damagesource.DamageSource;

public interface _IEntityDeathSource
{
    void setDeathDamageSource(DamageSource source);

    DamageSource getDeathDamageSource();
}
