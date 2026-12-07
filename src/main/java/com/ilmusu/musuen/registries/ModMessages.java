package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.networking.messages.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import java.util.List;

public class ModMessages
{
    // The messages that the client sends to the server
    private static final List<_Message> SERVER_BOUND = List.of(
        new PhasingKeyBindingMessage(),
        new ShockwaveKeyBindingMessage(),
        new SkyJumpEffectMessage(),
        new PocketsToggleMessage(),
        new PlayerJumpMessage()
    );

    // The messages that the server sends to the client
    private static final List<_Message> CLIENT_BOUND = List.of(
        new PocketsLevelMessage(),
        new PocketsToggleMessage(),
        new PhasingSwitchMessage(),
        new SkyhookLeashMessage(),
        new SkyJumpEffectMessage(),
        new ShockwaveEffectMessage(),
        new SwingHandMessage(),
        new BerserkOverlayMessage()
    );

    public static void registerPayloads()
    {
        // Since Minecraft 1.20.5 the payload types must be registered on both sides
        SERVER_BOUND.forEach(message -> PayloadTypeRegistry.playC2S().register(message.ID, message.createCodec()));
        CLIENT_BOUND.forEach(message -> PayloadTypeRegistry.playS2C().register(message.ID, message.createCodec()));
    }

    public static class ServerHandlers
    {
        public static void register()
        {
            SERVER_BOUND.forEach(message -> ServerPlayNetworking.registerGlobalReceiver(message.ID, (payload, context) ->
                context.server().execute(() -> payload.handle(context.player()))
            ));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ClientHandlers
    {
        public static void register()
        {
            CLIENT_BOUND.forEach(message -> ClientPlayNetworking.registerGlobalReceiver(message.ID, (payload, context) ->
                context.client().execute(() -> payload.handle(context.player()))
            ));
        }
    }
}
