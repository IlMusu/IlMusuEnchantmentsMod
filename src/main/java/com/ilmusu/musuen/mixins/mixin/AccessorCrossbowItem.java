package com.ilmusu.musuen.mixins.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CrossbowItem.class)
public interface AccessorCrossbowItem
{
    @SuppressWarnings("unused")
    @Invoker("getPowerForTime")
    static float getPullProgressAccess(int useTicks, ItemStack stack, LivingEntity user)
    {
        return 0;
    }
}