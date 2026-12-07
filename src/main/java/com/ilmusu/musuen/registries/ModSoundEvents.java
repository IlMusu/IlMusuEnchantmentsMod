package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class ModSoundEvents
{
    public static final SoundEvent LIVING_ELYTRA_WING_FLAP = SoundEvent.createVariableRangeEvent(Resources.identifier("entity.living.elytra_wing_flap"));
    public static final SoundEvent LIVING_STOMACH_RUMBLE = SoundEvent.createVariableRangeEvent(Resources.identifier("entity.living.stomach_rumble"));

    public static void register()
    {
        Registry.register(BuiltInRegistries.SOUND_EVENT, LIVING_ELYTRA_WING_FLAP.location(), LIVING_ELYTRA_WING_FLAP);
        Registry.register(BuiltInRegistries.SOUND_EVENT, LIVING_STOMACH_RUMBLE.location(), LIVING_STOMACH_RUMBLE);
    }
}
