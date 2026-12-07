package com.ilmusu.musuen.mixins.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractArrow.class)
public interface AccessorPersistentProjectileEntity
{
    @Invoker("isInGround")
    boolean inGround();

    @Accessor("baseDamage")
    double getBaseDamage();
}