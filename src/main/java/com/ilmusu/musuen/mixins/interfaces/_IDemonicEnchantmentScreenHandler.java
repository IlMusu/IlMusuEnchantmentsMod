package com.ilmusu.musuen.mixins.interfaces;

import com.ilmusu.musuen.registries.ModConfigurations;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface _IDemonicEnchantmentScreenHandler
{
    List<BlockPos> SKULLS_OFFSETS = BlockPos.betweenClosedStream(-1, 0, -1, 1, 0, 1).map(BlockPos::immutable).toList();

    boolean hasDemonicEnchantment(int slot);

    static boolean isDemonicEnchantingBlock(BlockState state)
    {
        return ModConfigurations.isDemonicEnchantingBlock(state);
    }
}