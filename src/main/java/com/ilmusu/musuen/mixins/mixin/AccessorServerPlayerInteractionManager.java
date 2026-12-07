package com.ilmusu.musuen.mixins.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerPlayerGameMode.class)
public interface AccessorServerPlayerInteractionManager
{
    @Accessor("destroyPos")
    BlockPos getCurrentMiningPos();

    @Accessor("isDestroyingBlock")
    boolean isMining();
}
