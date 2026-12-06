package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class ThermoelectricGeneratorBlockEntity extends AbstractMachineBlockEntity {
    private static final double BASE_OUTPUT_SU = 820.0D;

    public ThermoelectricGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THERMOELECTRIC_GENERATOR.get(), pos, state, machine("thermoelectric_generator"), 0, stack -> false);
    }

    @Override
    protected MachineTickResult runMachine(Level level, BlockPos pos, BlockState state) {
        int hot = Integer.MIN_VALUE;
        int cold = Integer.MAX_VALUE;
        for (Direction direction : Direction.values()) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            hot = Math.max(hot, StirlingEngineBlockEntity.heatTemperature(neighbor));
            cold = Math.min(cold, StirlingEngineBlockEntity.coldTemperature(neighbor));
        }
        if (hot < 700 || cold > 0) {
            return MachineTickResult.stopped(hot == Integer.MIN_VALUE ? 0 : hot, cold == Integer.MAX_VALUE ? 0 : cold, 0);
        }
        int delta = hot - cold;
        double efficiency = Math.min(1.0D, delta / 1_000.0D);
        return new MachineTickResult(true, outputMilliSu(BASE_OUTPUT_SU * efficiency), hot, cold, delta);
    }
}
