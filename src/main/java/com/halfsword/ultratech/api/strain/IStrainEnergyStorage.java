package com.halfsword.ultratech.api.strain;

/**
 * UltraTech mechanical strain capability.
 * Values are expressed in milli-SU so early machines can output fractional SU/t, e.g. 0.5 SU = 500.
 */
public interface IStrainEnergyStorage {
    int receiveStrain(int maxReceive, boolean simulate);

    int extractStrain(int maxExtract, boolean simulate);

    int getStrainStored();

    int getMaxStrainStored();

    boolean canReceive();

    boolean canExtract();
}
