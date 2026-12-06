package com.halfsword.ultratech.blockentity;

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
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

public class LunarFacilityBlockEntity extends BlockEntity {
    private static final int CAPACITY = 40_000;
    private static final int MAX_RECEIVE = 512;
    private static final int PROTECTION_COST = 120;

    private final ManagedEnergyStorage energy = new ManagedEnergyStorage(CAPACITY, MAX_RECEIVE, 0);
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();

    public LunarFacilityBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LUNAR_FACILITY.get(), pos, state);
    }

    public static boolean consumeProtectionEnergy(Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof LunarFacilityBlockEntity facility)) {
            return false;
        }
        if (facility.energy.extractInternal(PROTECTION_COST) >= PROTECTION_COST) {
            facility.setChanged();
            return true;
        }
        return false;
    }

    public int energyStored() {
        return energy.getEnergyStored();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energy);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("energy", energy.getEnergyStored());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy.setEnergy(tag.getInt("energy"));
    }
}
