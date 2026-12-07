package com.ilmusu.musuen.networking.messages;

import com.ilmusu.musuen.Resources;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.LevelChunk;
import java.lang.reflect.InvocationTargetException;

public abstract class _Message implements CustomPacketPayload
{
	public final Identifier IDENTIFIER;
	public final CustomPacketPayload.Type<_Message> ID;

	public _Message(String name)
	{
		IDENTIFIER = Resources.identifier(name);
		ID = new CustomPacketPayload.Type<>(IDENTIFIER);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return ID;
	}

	public StreamCodec<RegistryFriendlyByteBuf, _Message> createCodec()
	{
		return StreamCodec.ofMember((message, buf) -> message.encode(buf), buf ->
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

	public abstract FriendlyByteBuf encode(FriendlyByteBuf buf);
	public abstract void decode(FriendlyByteBuf buf);
	public abstract void handle(Player player);

	public void sendToClient(ServerPlayer player)
	{
		ServerPlayNetworking.send(player, this);
	}

	public void sendToClientsTracking(LevelChunk chunk)
	{
		PlayerLookup.tracking((ServerLevel)chunk.getLevel(), chunk.getPos()).forEach(this::sendToClient);
	}

	public void sendToClientsTracking(Entity entity)
	{
		PlayerLookup.tracking(entity).forEach(this::sendToClient);
	}

	public void sendToClientsTrackingAndSelf(ServerPlayer player)
	{
		this.sendToClientsTracking(player);
		this.sendToClient(player);
	}

	public void sendToClientsTrackingAndSelf(Entity entity)
	{
		this.sendToClientsTracking(entity);
		if(entity instanceof ServerPlayer player)
			this.sendToClient(player);
	}

	@Environment(EnvType.CLIENT)
	public void sendToServer()
	{
		ClientPlayNetworking.send(this);
	}
}
