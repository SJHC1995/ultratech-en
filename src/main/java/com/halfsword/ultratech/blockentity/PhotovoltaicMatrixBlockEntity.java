package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class PhotovoltaicMatrixBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int MAX_OUTPUT_FE = 1_750;

    public PhotovoltaicMatrixBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PHOTOVOLTAIC_MATRIX.get(), pos, state, machine("photovoltaic_matrix"), 0, stack -> false, 0, false);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        int brightness = level.canSeeSky(pos.above()) && level.isDay() ? level.getMaxLocalRawBrightness(pos.above()) : 0;
        int percent = brightness <= 0 ? 0 : brightness <= 7
                ? brightness * 50 / 7
                : 50 + (brightness - 7) * 50 / 8;
        int output = MAX_OUTPUT_FE * percent / 100;
        return output > 0
                ? new ElectricTickResult(true, output, brightness, percent, 1)
                : ElectricTickResult.stopped(brightness, percent, 0);
    }
}
