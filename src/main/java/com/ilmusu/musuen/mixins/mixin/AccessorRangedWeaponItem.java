package com.ilmusu.musuen.mixins.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;

@Mixin(ProjectileWeaponItem.class)
public interface AccessorRangedWeaponItem
{
    @SuppressWarnings("unused")
    @Invoker("draw")
    static List<ItemStack> loadAccess(ItemStack stack, ItemStack projectileStack, LivingEntity shooter)
    {
        throw new AssertionError();
    }
}
