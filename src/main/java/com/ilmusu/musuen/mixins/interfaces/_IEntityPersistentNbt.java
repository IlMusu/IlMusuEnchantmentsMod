package com.ilmusu.musuen.mixins.interfaces;

import net.minecraft.nbt.CompoundTag;

public interface _IEntityPersistentNbt
{
    CompoundTag getPNBT();

    void clone(_IEntityPersistentNbt other);
}