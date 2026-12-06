package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public final class SolarThermalCollectorBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int WATER_PER_TICK = 20;
    private static final int MAX_OUTPUT_FE = 1_900;
    private static final int MAX_TEMPERATURE = 2_500;
    private int moltenSaltTemperature = 20;

    public SolarThermalCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_THERMAL_COLLECTOR.get(), pos, state, machine("solar_thermal_collector"),
                4_000, stack -> stack.getFluid().isSame(Fluids.WATER), 0, false);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        int brightness = level.canSeeSky(pos.above()) && level.isDay() ? level.getMaxLocalRawBrightness(pos.above()) : 0;
        boolean collecting = brightness > 0 && inputTank().getFluidAmount() >= WATER_PER_TICK;
        if (collecting) {
            consumeFluid(WATER_PER_TICK);
            moltenSaltTemperature = Math.min(MAX_TEMPERATURE, moltenSaltTemperature + 10 + brightness * 4);
        }

        int output = 0;
        if (moltenSaltTemperature > 180) {
            double heatRatio = Math.min(1.0D, (moltenSaltTemperature - 180) / 820.0D);
            output = Math.max(1, (int) Math.round(MAX_OUTPUT_FE * heatRatio));
            moltenSaltTemperature = Math.max(20, moltenSaltTemperature - (2 + output / 400));
        } else {
            moltenSaltTemperature = Math.max(20, moltenSaltTemperature - 1);
        }
        return output > 0
                ? new ElectricTickResult(true, output, moltenSaltTemperature, brightness, collecting ? 1 : 0)
                : ElectricTickResult.stopped(moltenSaltTemperature, brightness, collecting ? 1 : 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("solar_thermal_temperature", moltenSaltTemperature);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        moltenSaltTemperature = Math.max(20, Math.min(MAX_TEMPERATURE, tag.getInt("solar_thermal_temperature")));
    }
}
