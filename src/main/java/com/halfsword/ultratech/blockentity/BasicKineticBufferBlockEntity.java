package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.StrainEnergyStorage;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BasicKineticBufferBlockEntity extends BlockEntity {
    public static final int CAPACITY = 50_000;
    private static final int STRAIN_CAPACITY_MILLI_SU = CAPACITY * 1000;
    private final BufferEnergyStorage energy = new BufferEnergyStorage(CAPACITY, 256, 64);
    private final StrainEnergyStorage strain = new StrainEnergyStorage(STRAIN_CAPACITY_MILLI_SU, 512_000, 64_000);
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> lazyStrain = LazyOptional.empty();

    public BasicKineticBufferBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BASIC_KINETIC_BUFFER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BasicKineticBufferBlockEntity buffer) {
        buffer.convertStrainToFe();
        buffer.pushEnergy(level, pos);
        setChanged(level, pos, state);
    }

    private void convertStrainToFe() {
        if (strain.getStrainStored() <= 0) {
            return;
        }
        int convertibleFe = Math.min(64, strain.getStrainStored() / 1000);
        if (convertibleFe <= 0) {
            return;
        }
        int accepted = energy.receiveEnergyInternal(convertibleFe);
        if (accepted > 0) {
            strain.extractInternal(accepted * 1000);
        }
    }

    private void pushEnergy(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (energy.getEnergyStored() <= 0) {
                return;
            }
            BlockEntity target = level.getBlockEntity(pos.relative(direction));
            if (target == null || target instanceof WaterWheelBlockEntity || target instanceof AnimalMillBlockEntity) {
                continue;
            }
            target.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).ifPresent(storage -> {
                if (storage.canReceive()) {
                    int moved = storage.receiveEnergy(Math.min(64, energy.getEnergyStored()), false);
                    energy.extractEnergyInternal(moved);
                }
            });
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energy);
        lazyStrain = LazyOptional.of(() -> strain);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyStrain.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        if (capability == CapabilityStrainEnergy.STRAIN) {
            return lazyStrain.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("strain", strain.getStrainStored());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy.setEnergy(tag.getInt("energy"));
        strain.setStrain(tag.getInt("strain"));
    }

    private static class BufferEnergyStorage extends EnergyStorage {
        BufferEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }

        void setEnergy(int value) {
            energy = Math.max(0, Math.min(capacity, value));
        }

        int receiveEnergyInternal(int amount) {
            int received = Math.min(capacity - energy, Math.max(0, amount));
            energy += received;
            return received;
        }

        void extractEnergyInternal(int amount) {
            energy = Math.max(0, energy - Math.max(0, amount));
        }
    }
}
