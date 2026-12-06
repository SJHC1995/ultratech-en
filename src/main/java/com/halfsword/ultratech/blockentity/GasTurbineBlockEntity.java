package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class GasTurbineBlockEntity extends AbstractMachineBlockEntity {
    private static final int GAS_PER_TICK = 70;
    private static final double BASE_OUTPUT_SU = 760.0D;
    private static final int MAINTENANCE_TEMPERATURE = 950;
    private int bladeTemperature = 240;

    public GasTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GAS_TURBINE.get(), pos, state, machine("gas_turbine"), 12_000,
                stack -> acceptsFluid(stack, "petroleum_gas", "petroleum_cracked_gas"));
    }

    @Override
    protected MachineTickResult runMachine(Level level, BlockPos pos, BlockState state) {
        boolean alloyQualified = getMachine().stage() >= 11;
        boolean hasGas = hasAnyFluid(GAS_PER_TICK, "petroleum_gas", "petroleum_cracked_gas");
        if (!alloyQualified || !hasGas) {
            bladeTemperature = Math.max(180, bladeTemperature - 12);
            return MachineTickResult.stopped(bladeTemperature, alloyQualified ? 1 : 0, bladeTemperature >= MAINTENANCE_TEMPERATURE ? 1 : 0);
        }

        consumeFluid(GAS_PER_TICK);
        bladeTemperature = Math.min(1_200, bladeTemperature + 16);
        double output = bladeTemperature > 1_060 ? BASE_OUTPUT_SU * 0.65D : BASE_OUTPUT_SU;
        return new MachineTickResult(true, outputMilliSu(output), bladeTemperature, alloyQualified ? 1 : 0,
                bladeTemperature >= MAINTENANCE_TEMPERATURE ? 1 : 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("blade_temperature", bladeTemperature);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        bladeTemperature = tag.contains("blade_temperature") ? tag.getInt("blade_temperature") : 240;
    }
}
