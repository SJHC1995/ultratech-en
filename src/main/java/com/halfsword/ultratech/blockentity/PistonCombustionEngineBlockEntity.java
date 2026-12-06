package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class PistonCombustionEngineBlockEntity extends AbstractMachineBlockEntity {
    private static final int ETHANOL_PER_TICK = 50;
    private static final double BASE_OUTPUT_SU = 360.0D;
    private static final int FLYWHEEL_CAPACITY = 100_000;
    private int cycleTick;
    private int flywheelEnergy;

    public PistonCombustionEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PISTON_COMBUSTION_ENGINE.get(), pos, state, machine("piston_combustion_engine"), 8_000,
                stack -> acceptsFluid(stack, "fuel_ethanol", "ethanol", "palm_biodiesel"));
    }

    @Override
    protected MachineTickResult runMachine(Level level, BlockPos pos, BlockState state) {
        cycleTick = (cycleTick + 1) % 20;
        if (!hasAnyFluid(ETHANOL_PER_TICK, "fuel_ethanol", "ethanol", "palm_biodiesel")) {
            flywheelEnergy = Math.max(0, flywheelEnergy - 900);
            return MachineTickResult.stopped(flywheelPercent(), cycleTick, 0);
        }
        consumeFluid(ETHANOL_PER_TICK);
        boolean powerStroke = cycleTick < 4;
        double output = BASE_OUTPUT_SU * (powerStroke ? 1.80D : 0.55D);
        flywheelEnergy = Math.min(FLYWHEEL_CAPACITY, Math.max(0, flywheelEnergy - 300)
                + (powerStroke ? 5_000 : 1_050));
        return new MachineTickResult(true, outputMilliSu(output), flywheelPercent(), cycleTick, powerStroke ? 1 : 0);
    }

    private int flywheelPercent() {
        return flywheelEnergy * 100 / FLYWHEEL_CAPACITY;
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("piston_cycle", cycleTick);
        tag.putInt("flywheel_energy", flywheelEnergy);
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        cycleTick = tag.getInt("piston_cycle");
        flywheelEnergy = tag.getInt("flywheel_energy");
    }
}
