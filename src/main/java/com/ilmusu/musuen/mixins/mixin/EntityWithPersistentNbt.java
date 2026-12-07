package com.ilmusu.musuen.mixins.mixin;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.mixins.interfaces._IEntityPersistentNbt;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityWithPersistentNbt implements _IEntityPersistentNbt
{
    @Unique protected CompoundTag pnbt = new CompoundTag();

    @Override
    public CompoundTag getPNBT()
    {
        return pnbt;
    }

    @Override
    public void clone(_IEntityPersistentNbt other)
    {
        this.pnbt = other.getPNBT();
    }

    @Inject(method = "saveWithoutId", at = @At("TAIL"))
    public void writePocketsDataToNbt(ValueOutput output, CallbackInfo ci)
    {
        output.store(Resources.MOD_ID+".persistent_data", CompoundTag.CODEC, this.pnbt);
    }

    @Inject(method = "load", at = @At("TAIL"))
    public void readPocketsDataFromNbt(ValueInput input, CallbackInfo ci)
    {
        this.pnbt = input.read(Resources.MOD_ID+".persistent_data", CompoundTag.CODEC).orElseGet(CompoundTag::new);
    }

    static
    {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, isEndTeleport) ->
        {
            if(!isEndTeleport)
                return;
            ((_IEntityPersistentNbt)newPlayer).clone((_IEntityPersistentNbt)oldPlayer);
        });
    }
}