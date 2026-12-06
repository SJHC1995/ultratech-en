package com.halfsword.ultratech.api.energy;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class CapabilityBigEnergy {
    public static final Capability<IBigEnergyStorage> BIG_ENERGY = CapabilityManager.get(new CapabilityToken<>() {});

    private CapabilityBigEnergy() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(IBigEnergyStorage.class);
    }
}
