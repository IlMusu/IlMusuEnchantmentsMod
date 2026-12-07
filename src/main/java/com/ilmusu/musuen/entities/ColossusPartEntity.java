package com.ilmusu.musuen.entities;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.EntitySpawnReason;
import com.ilmusu.musuen.entities.utils._IAdditionalSpawnData;
import com.ilmusu.musuen.registries.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;

public class ColossusPartEntity extends Entity implements _IAdditionalSpawnData
{
    protected int level;
    protected Direction facing;

    public ColossusPartEntity(EntityType<?> type, Level world)
    {
        super(type, world);
    }


    public static ColossusPartEntity fromColossus(ColossusEntity owner)
    {
        ColossusPartEntity part = ModEntities.COLOSSUS_PART.create(owner.level(), EntitySpawnReason.TRIGGERED);
        part.level = owner.level;
        part.facing = owner.facing;
        part.refreshDimensions();
        return part;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    @Override
    public EntityDimensions getDimensions(Pose pose)
    {
        Pair<Float, Float> scale = ColossusEntity.getDimensionsScale(this.level, this.facing, true);
        return this.getType().getDimensions().scale(scale.getFirst(), scale.getSecond());
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other)
    {
        // Entities can walk on this entity
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount)
    {
        return false;
    }

    @Override
    public boolean isAttackable()
    {
        return false;
    }

    @Override
    public CompoundTag writeSpawnData(CompoundTag nbt)
    {
        nbt.putInt("facing", this.facing.ordinal());
        nbt.putInt("level", this.level);
        return nbt;
    }

    @Override
    public void readSpawnData(CompoundTag nbt)
    {
        this.facing = Direction.values()[nbt.getIntOr("facing", 0)];
        this.level = nbt.getIntOr("level", 0);
        this.refreshDimensions();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output)
    {
        output.putInt("facing", this.facing.ordinal());
        output.putInt("level", this.level);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input)
    {
        this.facing = Direction.values()[input.getIntOr("facing", 0)];
        this.level = input.getIntOr("level", 0);
        this.refreshDimensions();
    }
}
