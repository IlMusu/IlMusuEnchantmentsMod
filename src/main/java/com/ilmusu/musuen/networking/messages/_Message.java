package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.Resources;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.chunk.WorldChunk;

import java.lang.reflect.InvocationTargetException;

public abstract class _Message implements CustomPayload
{
	public final Identifier IDENTIFIER;
	public final CustomPayload.Id<_Message> ID;

	public _Message(String name)
	{
		IDENTIFIER = Resources.identifier(name);
		ID = new CustomPayload.Id<>(IDENTIFIER);
	}

	@Override
	public Id<? extends CustomPayload> getId()
	{
		return ID;
	}

	public PacketCodec<RegistryByteBuf, _Message> createCodec()
	{
		return PacketCodec.of((message, buf) -> message.encode(buf), buf ->
		{
			try
			{
				// Instantiating a new message and decoding the data contained in the buffer
				_Message message = this.getClass().getDeclaredConstructor().newInstance();
				message.decode(buf);
				return message;
			}
			catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e)
			{
				throw new IllegalStateException("Unable to decode message "+IDENTIFIER, e);
			}
		});
	}

	public abstract PacketByteBuf encode(PacketByteBuf buf);
	public abstract void decode(PacketByteBuf buf);
	public abstract void handle(PlayerEntity player);

	public void sendToClient(ServerPlayerEntity player)
	{
		ServerPlayNetworking.send(player, this);
	}

	public void sendToClientsTracking(WorldChunk chunk)
	{
		PlayerLookup.tracking((ServerWorld)chunk.getWorld(), chunk.getPos()).forEach(this::sendToClient);
	}

	public void sendToClientsTracking(Entity entity)
	{
		PlayerLookup.tracking(entity).forEach(this::sendToClient);
	}

	public void sendToClientsTrackingAndSelf(ServerPlayerEntity player)
	{
		this.sendToClientsTracking(player);
		this.sendToClient(player);
	}

	public void sendToClientsTrackingAndSelf(Entity entity)
	{
		this.sendToClientsTracking(entity);
		if(entity instanceof ServerPlayerEntity player)
			this.sendToClient(player);
	}

	@Environment(EnvType.CLIENT)
	public void sendToServer()
	{
		ClientPlayNetworking.send(this);
	}
}
