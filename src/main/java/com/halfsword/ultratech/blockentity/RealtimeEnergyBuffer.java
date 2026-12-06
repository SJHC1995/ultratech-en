package com.halfsword.ultratech.blockentity;

import net.minecraftforge.energy.IEnergyStorage;

public class RealtimeEnergyBuffer implements IEnergyStorage {
    private final int capacity;
    private int energy;

    public RealtimeEnergyBuffer(int capacity) {
        this.capacity = capacity;
    }

    public void setRealtimeEnergy(int energy) {
        this.energy = Math.max(0, Math.min(capacity, energy));
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return 0;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int extracted = Math.min(energy, Math.max(0, maxExtract));
        if (!simulate) {
            energy -= extracted;
        }
        return extracted;
    }

    @Override
    public int getEnergyStored() {
        return energy;
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }

    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public boolean canReceive() {
        return false;
    }
}
