package com.ilmusu.musuen.entities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.UUIDUtil;
import com.ilmusu.musuen.client.particles.colored.ColoredParticleEffect;
import com.ilmusu.musuen.client.particles.eblock.BlockParticleEffect;
import com.ilmusu.musuen.entities.utils._IAdditionalSpawnData;
import com.ilmusu.musuen.mixins.interfaces._IModDamageSources;
import com.ilmusu.musuen.registries.ModEntities;
import com.ilmusu.musuen.utils.ModUtils;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ColossusEntity extends Entity implements _IAdditionalSpawnData
{
    public static final int DAMAGE_AFTER_TICKS = 15;
    public static final int DEATH_AFTER_TICKS = 100;

    @Nullable private UUID ownerUUID;
    @Nullable private Entity owner;

    protected ItemStack stack;
    protected Direction facing;
    protected int level;

    protected boolean hasDoneDamage = false;

    protected List<UUID> partsUUID = new ArrayList<>();

    public ColossusEntity(EntityType<?> type, Level world)
    {
        super(type, world);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    public void setColossusStack(ItemStack stack)
    {
        this.stack = stack.copy();
    }

    public ItemStack getColossusStack()
    {
        return this.stack;
    }

    public void setLevel(int level)
    {
        this.level = level;
    }

    public int getLevel()
    {
        return this.level;
    }

    public void setFacing(Direction facing)
    {
        this.facing = facing;
    }

    public Direction getNearestViewDirection()
    {
        return this.facing;
    }

    public void setOwner(Entity owner)
    {
        this.owner = owner;
        this.ownerUUID = this.owner.getUUID();
    }

    public Entity getOwner()
    {
        if(this.owner != null && !this.owner.isRemoved())
            return this.owner;
        if (this.ownerUUID != null && this.level() instanceof ServerLevel serverWorld)
            this.owner = serverWorld.getEntity(this.ownerUUID);
        return this.owner;
    }

    public static Pair<Float, Float> getDimensionsScale(int level, Direction facing, boolean collision)
    {
        float scale =  1.0F + (level - 1) * 0.5F;
        if(!collision || facing == Direction.UP || facing == Direction.DOWN)
            return new Pair<>(scale, scale);
        return new Pair<>(scale, scale*0.3F);
    }

    @Override
    public void tick()
    {
        super.tick();

        if(this.tickCount < DAMAGE_AFTER_TICKS)
        {
            if(this.level().isClientSide())
                spawnRumblingParticles();
        }

        if(!this.hasDoneDamage && this.tickCount > DAMAGE_AFTER_TICKS)
        {
            if(this.level().isClientSide())
                spawnExplosionParticles();
            else
            {
                // Spawning the parts that provide collisions here
                this.spawnParts();

                // Damaging all the entities
                List<Entity> entities = this.level().getEntities(this,
                        getBoxForDamage(), (entity) -> entity instanceof Entity);
                if(!entities.isEmpty())
                {
                    DamageSource source = createDamageSource();
                    float damage = this.computeStackDamage() * (this.getLevel())*2.0F;
                    for(Entity entity : entities)
                        entity.hurt(source, damage);
                }
            }

            this.hasDoneDamage = true;
        }

        if(this.tickCount > DEATH_AFTER_TICKS)
            this.remove(RemovalReason.DISCARDED);
    }

    protected AABB getBoxForDamage()
    {
        Direction facing = getNearestViewDirection();
        Direction side1 = Direction.values()[(facing.ordinal()+2)%Direction.values().length];
        Direction side2 = Direction.values()[(side1.ordinal()+2)%Direction.values().length];
        Pair<Float, Float> scale = getDimensionsScale(getLevel(), getNearestViewDirection(), false);
        float width = ModEntities.COLOSSUS_PART.getHeight()*scale.getFirst();
        float height = ModEntities.COLOSSUS_PART.getHeight()*scale.getSecond()*3;

        Vec3 v0 = new Vec3(facing.step());
        Vec3 v1 = new Vec3(side1.step());
        Vec3 v2 = new Vec3(side2.step());

        Vec3 heightVec = v0.scale(height);
        Vec3 sideVec = v1.add(v2).scale(width).scale(0.5);
        AABB box = new AABB(0, 0, 0, 0, 0, 0);
        box = box.expandTowards(heightVec.x, heightVec.y, heightVec.z);
        box = box.inflate(sideVec.x, sideVec.y, sideVec.z);
        return box.move(this.position());
    }

    protected void spawnParts()
    {
        Direction facing = getNearestViewDirection();
        Vec3 dir = new Vec3(facing.step());
        Pair<Float, Float> scale = getDimensionsScale(getLevel(), getNearestViewDirection(), true);
        float width = ModEntities.COLOSSUS_PART.getWidth()*scale.getFirst();
        float height = ModEntities.COLOSSUS_PART.getHeight()*scale.getSecond();

        Vec3 start = this.position();
        if(facing == Direction.DOWN)
            start = start.add(0, -width, 0);
        else if(facing != Direction.UP)
            start = start.add(0, -height/2, 0).add(dir.scale(width/2));

        for(int i=0; i<3; ++i)
        {
            ColossusPartEntity part = ColossusPartEntity.fromColossus(this);
            part.setPos(start.add(dir.scale(width*i)));
            this.level().addFreshEntity(part);

            this.partsUUID.add(part.getUUID());
        }
    }

    protected void removeParts()
    {
        ServerLevel server = (ServerLevel)this.level();
        for(UUID uuid : this.partsUUID)
            server.getEntity(uuid).remove(RemovalReason.DISCARDED);
    }

    @Override
    public void remove(RemovalReason reason)
    {
        super.remove(reason);
        if(!isRemoved() || reason != RemovalReason.DISCARDED)
            return;

        if(this.level() instanceof ServerLevel world)
        {
            // Returning the owner or dropping
            if(getOwner() instanceof Player living && !living.isRemoved())
                ModUtils.mergeStackOrDrop(this.getColossusStack(), living);
            else
                this.spawnAtLocation(world, this.getColossusStack(), 0.1F);
            // Removing the parts manually
            this.removeParts();
        }
    }

    @Override
    public void onClientRemoval()
    {
        super.onClientRemoval();
        spawnDespawnParticles();
    }

    protected BlockState getOnState()
    {
        return this.level().getBlockState(this.blockPosition().relative(getNearestViewDirection().getOpposite()));
    }

    protected void spawnRumblingParticles()
    {
        BlockState state = getOnState();
        if(state != null)
        {
            int life = ModUtils.range(this.random, 30, 40);
            float size = ModUtils.range(this.random, 0.05F, 0.10F);
            BlockParticleEffect particle = new BlockParticleEffect(state).life(life).size(size).gravity(0.7F);

            for(int i=0; i<5; ++i)
            {
                Vec3 pos = this.position().add(0,0.2,0).add(ModUtils.randomInCircle(this.random, 1.0F));
                Vec3 vel = ModUtils.randomInCircle(this.random, 0.2F);
                this.level().addParticle(particle, pos.x, pos.y, pos.z, vel.x, Math.abs(vel.y)+0.1F, vel.z);
            }
        }

        if(this.random.nextBoolean())
        {
            float pitch = ModUtils.range(this.random, 0.8F, 1.2F);
            SoundEvent sound = state.getSoundType().getBreakSound();
            this.level().playLocalSound(getX(), getY(), getZ(), sound, SoundSource.BLOCKS, 1.0F, pitch, false);
        }
    }

    protected void spawnExplosionParticles()
    {
        BlockState state = getOnState();
        if(state != null)
        {
            for (int i = 0; i < 20; ++i)
            {
                int life = ModUtils.range(this.random, 30, 40);
                float size = ModUtils.range(this.random, 0.07F, 0.13F);
                Vec3 pos = this.position().add(0, this.random.nextFloat() * 2, 0).add(ModUtils.randomInCircle(this.random, 0.4F));
                Vec3 vel = ModUtils.randomInCircle(this.random, 0.3F);
                BlockParticleEffect particle = new BlockParticleEffect(state).life(life).size(size).gravity(0.7F);
                this.level().addParticle(particle, pos.x, pos.y, pos.z, vel.x, Math.abs(vel.y) + 0.2F, vel.z);
            }
        }

        float pitch = ModUtils.range(this.random, 0.8F, 1.2F);
        SoundEvent sound = state.getSoundType().getBreakSound();
        this.level().playLocalSound(getX(), getY(), getZ(), sound, SoundSource.BLOCKS, 1.4F, pitch, false);
    }

    protected void spawnDespawnParticles()
    {
        for(int i=0; i<20; ++i)
        {
            int life = ModUtils.range(this.random, 30, 40);
            float size = ModUtils.range(this.random, 0.15F, 0.30F);
            Vec3 pos = this.position().add(0,this.random.nextFloat()*2,0).add(ModUtils.randomInCircle(this.random, 0.4F));
            Vec3 vel = ModUtils.randomInCircle(this.random, 0.1F);
            ColoredParticleEffect particle = new ColoredParticleEffect(Color.DARK_GRAY).life(life).size(size).gravity(0.7F);
            this.level().addParticle(particle, pos.x, pos.y, pos.z, vel.x, vel.y+0.1, vel.z);
        }
    }

    protected DamageSource createDamageSource()
    {
        return ((_IModDamageSources)this.level().damageSources()).colossus(this.getOwner());
    }

    protected float computeStackDamage()
    {
        AttributeInstance instance = new AttributeInstance(Attributes.ATTACK_DAMAGE, (instance1) -> {});
        instance.setBaseValue(0.0F);
        this.getColossusStack().forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) ->
        {
            if(attribute.is(Attributes.ATTACK_DAMAGE) && !instance.hasModifier(modifier.id()))
                instance.addTransientModifier(modifier);
        });
        return (float)instance.getValue();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance)
    {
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
        nbt.putInt("age", this.tickCount);
        nbt.store("colossus_stack", ItemStack.OPTIONAL_CODEC, this.registryAccess().createSerializationContext(NbtOps.INSTANCE), this.getColossusStack());
        nbt.putInt("facing", this.getNearestViewDirection().ordinal());
        nbt.putInt("level", this.getLevel());
        nbt.putBoolean("has_done_damage", this.hasDoneDamage);
        nbt.putFloat("yaw", this.getYRot());
        return nbt;
    }

    @Override
    public void readSpawnData(CompoundTag nbt)
    {
        this.tickCount = nbt.getIntOr("age", 0);
        this.setColossusStack(nbt.read("colossus_stack", ItemStack.OPTIONAL_CODEC, this.registryAccess().createSerializationContext(NbtOps.INSTANCE)).orElse(ItemStack.EMPTY));
        this.setFacing(Direction.values()[nbt.getIntOr("facing", 0)]);
        this.setLevel(nbt.getIntOr("level", 0));
        this.setYRot(nbt.getFloatOr("yaw", 0.0F));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output)
    {
        output.putInt("age", this.tickCount);
        output.storeNullable("owner_uuid", UUIDUtil.CODEC, this.ownerUUID);
        output.store("colossus_stack", ItemStack.OPTIONAL_CODEC, this.getColossusStack());
        output.putInt("facing", this.getNearestViewDirection().ordinal());
        output.putInt("level", this.getLevel());
        output.putBoolean("has_done_damage", this.hasDoneDamage);
        output.store("parts", UUIDUtil.CODEC.listOf(), this.partsUUID);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input)
    {
        this.tickCount = input.getIntOr("age", 0);
        this.ownerUUID = input.read("owner_uuid", UUIDUtil.CODEC).orElse(null);
        this.setColossusStack(input.read("colossus_stack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
        this.setFacing(Direction.values()[input.getIntOr("facing", 0)]);
        this.setLevel(input.getIntOr("level", 0));
        this.hasDoneDamage = input.getBooleanOr("has_done_damage", false);
        this.partsUUID.clear();
        this.partsUUID.addAll(input.read("parts", UUIDUtil.CODEC.listOf()).orElse(List.of()));
    }
}
