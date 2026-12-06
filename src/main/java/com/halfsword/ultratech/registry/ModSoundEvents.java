package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, UltraTech.MODID);

    public static final RegistryObject<SoundEvent> AMUR_BUTTER =
            register("cdk.amur_butter");
    public static final RegistryObject<SoundEvent> SCALES =
            register("cdk.scales");
    public static final RegistryObject<SoundEvent> EXACTLY_RIGHT =
            register("cdk.exactly_right");
    public static final RegistryObject<SoundEvent> MICROCONTROLLER_CHIPTUNE =
            register("cdk.microcontroller_chiptune");

    private ModSoundEvents() {
    }

    private static RegistryObject<SoundEvent> register(String id) {
        return SOUND_EVENTS.register(id, () -> SoundEvent.createVariableRangeEvent(UltraTech.id(id)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
