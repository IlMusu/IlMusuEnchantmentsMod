package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.networking.messages.ColossusKeyBindingMessage;
import com.ilmusu.musuen.networking.messages.PhasingKeyBindingMessage;
import com.ilmusu.musuen.networking.messages.ShockwaveKeyBindingMessage;
import com.ilmusu.musuen.networking.messages._KeyBindingMessage;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.function.BiFunction;

public class ModKeybindings
{
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Resources.identifier("keybindings"));
    public static final KeyMapping PHASING_ENCHANTMENT = new KeyMapping(Resources.key("phasing_enchantment"), InputConstants.Type.KEYBOARD, InputConstants.KEY_B, CATEGORY);
    public static final KeyMapping SHOCKWAVE_ENCHANTMENT = new KeyMapping(Resources.key("shockwave_enchantment"), InputConstants.Type.KEYBOARD, InputConstants.KEY_Z, CATEGORY);
    public static final KeyMapping COLOSSUS_ENCHANTMENT = new KeyMapping(Resources.key("colossus_enchantment"), InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY);

    public static void register()
    {
        register(PHASING_ENCHANTMENT, EnvType.SERVER, PhasingKeyBindingMessage::new, List.of(InputConstants.PRESS));
        register(SHOCKWAVE_ENCHANTMENT, EnvType.SERVER, ShockwaveKeyBindingMessage::new, List.of(InputConstants.PRESS));
        register(COLOSSUS_ENCHANTMENT, EnvType.SERVER, ColossusKeyBindingMessage::new, List.of(InputConstants.PRESS));
    }

    protected static void register(KeyMapping keyBinding, EnvType receiver, BiFunction<Integer, Integer, _KeyBindingMessage> construct, List<Integer> actions)
    {
        // Registering the KeyBinding
        if(KeyMappingHelper.registerKeyMapping(keyBinding) == null)
            Resources.LOGGER.error("Could not register KeyBinding: " + keyBinding);

        // Registering the handler for the KeyBinding
        ClientTickEvents.END_CLIENT_TICK.register((client) ->
        {
            // Consumes the existing clicks, but only once is handled
            boolean wasPressed = keyBinding.consumeClick();
            while(keyBinding.consumeClick());
            if(!wasPressed)
                return;

            // If in a gui, the click is consumed but not used
            if(Minecraft.getInstance().gui.screen() != null)
                return;

            _KeyBindingMessage message = construct.apply(InputConstants.PRESS, 0);

            if(receiver == EnvType.SERVER)
                message.sendToServer();
            else
                message.handle(Minecraft.getInstance().player);
        });
    }
}
