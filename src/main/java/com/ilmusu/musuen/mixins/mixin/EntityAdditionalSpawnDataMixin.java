package com.ilmusu.musuen.mixins.mixin;

import com.ilmusu.musuen.entities.utils._IAdditionalSpawnData;
import com.ilmusu.musuen.mixins.interfaces._IPacketAdditionalData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public abstract class EntityAdditionalSpawnDataMixin
{
    @Mixin(ClientboundAddEntityPacket.class)
    public static class EntitySpawnS2CPacketWithAdditionalData implements _IPacketAdditionalData
    {
        @Unique private CompoundTag data = new CompoundTag();

        @Override
        public CompoundTag getAdditionalData()
        {
            return this.data;
        }

        @Inject(method = "<init>(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerEntity;I)V", at = @At("TAIL"))
        private void createAdditionalDataOnPacketCreation(Entity entity, ServerEntity entry, int entityData, CallbackInfo ci)
        {
            if (entity instanceof _IAdditionalSpawnData spawnData)
                this.data = spawnData.writeSpawnData(new CompoundTag());
        }

        @Inject(method = "<init>(Lnet/minecraft/world/entity/Entity;ILnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
        private void createAdditionalDataOnPacketCreation(Entity entity, int entityData, BlockPos pos, CallbackInfo ci)
        {
            if (entity instanceof _IAdditionalSpawnData spawnData)
                this.data = spawnData.writeSpawnData(new CompoundTag());
        }

        @Inject(method = "write", at = @At("TAIL"))
        public void writeAdditionalDataIntoBuffer(RegistryFriendlyByteBuf buf, CallbackInfo ci)
        {
            buf.writeNbt(this.data);
        }

        @Inject(method = "<init>(Lnet/minecraft/network/RegistryFriendlyByteBuf;)V", at = @At("TAIL"))
        public void readAdditionalDataFromBuffer(RegistryFriendlyByteBuf buf, CallbackInfo ci)
        {
            CompoundTag nbt = buf.readNbt();
            this.data = nbt == null ? new CompoundTag() : nbt;
        }
    }

    @Mixin(Entity.class)
    public static class EntityReadAdditionalDataFromPacket
    {
        @Inject(method = "recreateFromPacket", at = @At("TAIL"))
        public void setAdditionalData(ClientboundAddEntityPacket packet, CallbackInfo ci)
        {
            if (this instanceof _IAdditionalSpawnData spawnData)
                spawnData.readSpawnData(((_IPacketAdditionalData) packet).getAdditionalData());
        }
    }

    @Mixin(LivingEntity.class)
    public static class LivingReadAdditionalDataFromPacket
    {
        @Inject(method = "recreateFromPacket", at = @At("TAIL"))
        public void setAdditionalData(ClientboundAddEntityPacket packet, CallbackInfo ci)
        {
            if (this instanceof _IAdditionalSpawnData spawnData)
                spawnData.readSpawnData(((_IPacketAdditionalData) packet).getAdditionalData());
        }
    }
}
