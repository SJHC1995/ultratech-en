package com.halfsword.ultratech.blockentity;

import net.minecraftforge.energy.EnergyStorage;

public class ManagedEnergyStorage extends EnergyStorage {
    public ManagedEnergyStorage(int capacity, int maxReceive, int maxExtract) {
        super(capacity, maxReceive, maxExtract);
    }

    public void setEnergy(int energy) {
        this.energy = Math.max(0, Math.min(capacity, energy));
    }

    public int extractInternal(int amount) {
        int extracted = Math.min(energy, Math.max(0, amount));
        energy -= extracted;
        return extracted;
    }
}
