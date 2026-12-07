package com.ilmusu.musuen.mixins.interfaces;

import com.ilmusu.musuen.registries.ModConfigurations;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public interface _IDemonicEnchantmentScreenHandler
{
    List<BlockPos> SKULLS_OFFSETS = BlockPos.stream(-1, 0, -1, 1, 0, 1).map(BlockPos::toImmutable).toList();

    boolean hasDemonicEnchantment(int slot);

    static boolean isDemonicEnchantingBlock(BlockState state)
    {
        return ModConfigurations.isDemonicEnchantingBlock(state);
    }
}