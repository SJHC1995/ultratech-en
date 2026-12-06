package com.halfsword.ultratech.api.strain;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class CapabilityStrainEnergy {
    public static final Capability<IStrainEnergyStorage> STRAIN = CapabilityManager.get(new CapabilityToken<>() {});

    private CapabilityStrainEnergy() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(IStrainEnergyStorage.class);
    }
}
