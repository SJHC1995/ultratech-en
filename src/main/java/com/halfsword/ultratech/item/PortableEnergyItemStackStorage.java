package com.halfsword.ultratech.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.energy.IEnergyStorage;

public class PortableEnergyItemStackStorage implements IEnergyStorage {
    private static final String ENERGY = "energy";
    private final ItemStack stack;
    private final int capacity;
    private final int maxReceive;
    private final int maxExtract;

    public PortableEnergyItemStackStorage(ItemStack stack, int capacity, int maxReceive, int maxExtract) {
        this.stack = stack;
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int energy = getEnergyStored();
        int received = Math.min(capacity - energy, Math.min(this.maxReceive, maxReceive));
        if (!simulate && received > 0) setEnergy(energy + received);
        return received;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int energy = getEnergyStored();
        int extracted = Math.min(energy, Math.min(this.maxExtract, maxExtract));
        if (!simulate && extracted > 0) setEnergy(energy - extracted);
        return extracted;
    }

    @Override
    public int getEnergyStored() {
        CompoundTag tag = stack.getOrCreateTag();
        return Math.max(0, Math.min(capacity, tag.getInt(ENERGY)));
    }

    public void setEnergy(int energy) {
        stack.getOrCreateTag().putInt(ENERGY, Math.max(0, Math.min(capacity, energy)));
    }

    @Override
    public int getMaxEnergyStored() { return capacity; }
    @Override
    public boolean canExtract() { return maxExtract > 0; }
    @Override
    public boolean canReceive() { return maxReceive > 0; }
}
