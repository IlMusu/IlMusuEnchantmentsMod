package com.ilmusu.musuen.mixins.mixin;

import com.ilmusu.musuen.mixins.interfaces._IEntityDeathSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityWithDeathSource implements _IEntityDeathSource
{
    @Unique private DamageSource deathDamageSource;

    @Override
    public void setDeathDamageSource(DamageSource source)
    {
        this.deathDamageSource = source;
    }

    @Override
    public DamageSource getDeathDamageSource()
    {
        return this.deathDamageSource;
    }

    @Mixin(LivingEntity.class)
    public abstract static class LivingEntityTrackableDrops
    {
        @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
        private void beforeDroppingDrops(ServerLevel world, DamageSource source, CallbackInfo ci)
        {
            ((_IEntityDeathSource)this).setDeathDamageSource(source);
        }

        @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
        private void afterDroppingDrops(ServerLevel world, DamageSource source, CallbackInfo ci)
        {
            ((_IEntityDeathSource)this).setDeathDamageSource(null);
        }
    }
}