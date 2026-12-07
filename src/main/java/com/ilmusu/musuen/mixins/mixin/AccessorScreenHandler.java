package com.ilmusu.musuen.mixins.mixin;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerMenu.class)
public interface AccessorScreenHandler
{
    @Invoker("addDataSlot")
    DataSlot addPropertyAccess(DataSlot property);

    @Invoker("addSlot")
    Slot addSlotAccess(Slot slot);
}
