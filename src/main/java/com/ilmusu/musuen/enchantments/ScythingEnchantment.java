package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.mixins.interfaces._IEntityPersistentNbt;
import com.ilmusu.musuen.registries.ModEnchantments;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ScythingEnchantment
{
    private static final String LABEL = "is_scything";

    static
    {
        PlayerBlockBreakEvents.AFTER.register(((world, player, pos, state, blockEntity) ->
        {
            if(world.isClientSide())
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.SCYTHING, player);
            if(level == 0)
                return;

            // If the player is currently scything, ignore this event
            CompoundTag nbt = ((_IEntityPersistentNbt)player).getPNBT();
            if(nbt.contains(LABEL) && Math.abs(nbt.getIntOr(LABEL, 0)-player.tickCount) < 5)
                return;

            // Marking the player as using scything
            nbt.putInt(LABEL, player.tickCount);

            for(int x=-level; x<=level; ++x)
                for(int z=-level; z<=level; ++z)
                {
                    BlockPos nearPos = pos.offset(x, 0, z);
                    BlockState block = world.getBlockState(nearPos);
                    if(!(block.getBlock() instanceof CropBlock))
                        continue;

                    if(!(((ServerPlayer)player).gameMode.destroyBlock(nearPos)))
                        continue;

                    // Damaging the stack a bit
                    player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                }

            // Unmarking the player as using scything
            nbt.remove(LABEL);
        }));
    }
}
