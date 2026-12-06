package com.halfsword.ultratech.api.energy;

import java.math.BigInteger;

/**
 * UltraTech big-number energy interface.
 * Forge Energy is limited to int per call, while late-game UltraTech machines need Yotta-scale FE.
 */
public interface IBigEnergyStorage {
    BigInteger receiveEnergy(BigInteger maxReceive, boolean simulate);

    BigInteger extractEnergy(BigInteger maxExtract, boolean simulate);

    BigInteger getEnergyStoredBig();

    BigInteger getMaxEnergyStoredBig();

    boolean canExtractBig();

    boolean canReceiveBig();
}
