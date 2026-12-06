package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PowerMonitorBlockEntity extends BlockEntity {
    private int observedRateMilliSu;
    private int redstoneSignal;

    public PowerMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_MONITOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PowerMonitorBlockEntity monitor) {
        int highest = 0;
        for (Direction direction : Direction.values()) {
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor instanceof MechanicalGearboxBlockEntity gearbox) {
                highest = Math.max(highest, gearbox.getCurrentOutputMilliSu());
            }
        }
        int newSignal = Math.min(15, highest / 10_000);
        if (newSignal != monitor.redstoneSignal) {
            monitor.redstoneSignal = newSignal;
            level.updateNeighborsAt(pos, state.getBlock());
        }
        monitor.observedRateMilliSu = highest;
        setChanged(level, pos, state);
    }

    public int getObservedRateMilliSu() {
        return observedRateMilliSu;
    }

    public int getRedstoneSignal() {
        return redstoneSignal;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("observed_rate_milli_su", observedRateMilliSu);
        tag.putInt("redstone_signal", redstoneSignal);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        observedRateMilliSu = tag.getInt("observed_rate_milli_su");
        redstoneSignal = tag.getInt("redstone_signal");
    }
}
