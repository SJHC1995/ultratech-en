package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.HandCrankBlock;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HandCrankBlockEntity extends BlockEntity {
    public static final int OUTPUT_FE_PER_TICK = 2;
    private final RealtimeEnergyBuffer energyBuffer = new RealtimeEnergyBuffer(16);
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private int activeTicks;

    public HandCrankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HAND_CRANK.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HandCrankBlockEntity crank) {
        boolean active = crank.activeTicks > 0;
        if (active) {
            crank.activeTicks--;
            crank.energyBuffer.setRealtimeEnergy(OUTPUT_FE_PER_TICK);
            crank.pushEnergy(level, pos);
        } else {
            crank.energyBuffer.setRealtimeEnergy(0);
        }
        if (state.hasProperty(HandCrankBlock.ACTIVE) && state.getValue(HandCrankBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(HandCrankBlock.ACTIVE, active), 3);
        }
    }

    public void activate() {
        activeTicks = 20;
        setChanged();
    }

    private void pushEnergy(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (energyBuffer.getEnergyStored() <= 0) {
                return;
            }
            BlockEntity target = level.getBlockEntity(pos.relative(direction));
            if (target != null) {
                target.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).ifPresent(storage -> {
                    if (storage.canReceive()) {
                        int moved = storage.receiveEnergy(energyBuffer.getEnergyStored(), false);
                        energyBuffer.extractEnergy(moved, false);
                    }
                });
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energyBuffer);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("active_ticks", activeTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        activeTicks = tag.getInt("active_ticks");
    }
}
