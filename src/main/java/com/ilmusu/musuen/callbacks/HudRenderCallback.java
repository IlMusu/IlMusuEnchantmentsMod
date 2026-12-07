package com.ilmusu.musuen.callbacks;

import com.ilmusu.musuen.Resources;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface HudRenderCallback
{
    Event<HudRenderCallback> AFTER_OVERLAYS = EventFactory.createArrayBacked(HudRenderCallback.class,
            (listeners) -> (context, tickDelta) ->
            {
                for (HudRenderCallback listener : listeners)
                    listener.handler(context, tickDelta);
            });

    void handler(GuiGraphicsExtractor context, float tickDelta);

    static void register()
    {
        // The overlays of the mod are rendered right after the vanilla ones
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Resources.identifier("overlays"),
            (context, tickCounter) -> AFTER_OVERLAYS.invoker().handler(context, tickCounter.getGameTimeDeltaPartialTick(false)));
    }
}
