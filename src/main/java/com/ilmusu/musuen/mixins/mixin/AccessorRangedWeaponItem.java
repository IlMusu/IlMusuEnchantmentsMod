package com.ilmusu.musuen.mixins.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(RangedWeaponItem.class)
public interface AccessorRangedWeaponItem
{
    @SuppressWarnings("unused")
    @Invoker("load")
    static List<ItemStack> loadAccess(ItemStack stack, ItemStack projectileStack, LivingEntity shooter)
    {
        throw new AssertionError();
    }
}
