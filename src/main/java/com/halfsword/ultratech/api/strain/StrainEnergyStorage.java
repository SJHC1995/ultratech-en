package com.halfsword.ultratech.api.strain;

public class StrainEnergyStorage implements IStrainEnergyStorage {
    protected final int capacity;
    protected final int maxReceive;
    protected final int maxExtract;
    protected int strain;

    public StrainEnergyStorage(int capacity, int maxReceive, int maxExtract) {
        this.capacity = Math.max(0, capacity);
        this.maxReceive = Math.max(0, maxReceive);
        this.maxExtract = Math.max(0, maxExtract);
    }

    @Override
    public int receiveStrain(int maxReceive, boolean simulate) {
        if (!canReceive()) {
            return 0;
        }
        int received = Math.min(capacity - strain, Math.min(this.maxReceive, Math.max(0, maxReceive)));
        if (!simulate && received > 0) {
            strain += received;
        }
        return received;
    }

    @Override
    public int extractStrain(int maxExtract, boolean simulate) {
        if (!canExtract()) {
            return 0;
        }
        int extracted = Math.min(strain, Math.min(this.maxExtract, Math.max(0, maxExtract)));
        if (!simulate && extracted > 0) {
            strain -= extracted;
        }
        return extracted;
    }

    @Override
    public int getStrainStored() {
        return strain;
    }

    @Override
    public int getMaxStrainStored() {
        return capacity;
    }

    @Override
    public boolean canReceive() {
        return maxReceive > 0;
    }

    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }

    public void setStrain(int value) {
        strain = Math.max(0, Math.min(capacity, value));
    }

    public int extractInternal(int amount) {
        int extracted = Math.min(strain, Math.max(0, amount));
        strain -= extracted;
        return extracted;
    }
}
