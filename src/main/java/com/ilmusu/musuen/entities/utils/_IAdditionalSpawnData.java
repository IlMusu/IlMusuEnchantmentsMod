package com.ilmusu.musuen.entities.utils;

import net.minecraft.nbt.CompoundTag;

public interface _IAdditionalSpawnData
{
    CompoundTag writeSpawnData(CompoundTag nbt);

    void readSpawnData(CompoundTag nbt);
}
