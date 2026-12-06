package com.halfsword.ultratech.api.strain;

public class RealtimeStrainOutput implements IStrainEnergyStorage {
    private int outputMilliSu;

    public void setOutputMilliSu(int outputMilliSu) {
        this.outputMilliSu = Math.max(0, outputMilliSu);
    }

    @Override
    public int receiveStrain(int maxReceive, boolean simulate) {
        return 0;
    }

    @Override
    public int extractStrain(int maxExtract, boolean simulate) {
        return Math.min(outputMilliSu, Math.max(0, maxExtract));
    }

    @Override
    public int getStrainStored() {
        return outputMilliSu;
    }

    @Override
    public int getMaxStrainStored() {
        return Math.max(1, outputMilliSu);
    }

    @Override
    public boolean canReceive() {
        return false;
    }

    @Override
    public boolean canExtract() {
        return true;
    }
}
