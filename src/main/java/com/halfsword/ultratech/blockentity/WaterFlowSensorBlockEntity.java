package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.WaterFlowSensorBlock;
import com.halfsword.ultratech.block.WoodenAqueductBlock;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class WaterFlowSensorBlockEntity extends BlockEntity {
    public WaterFlowSensorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATER_FLOW_SENSOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterFlowSensorBlockEntity sensor) {
        int speed = sensor.detectSpeed(level, pos);
        int power = speed == 0 ? 0 : Math.min(15, speed * 3);
        if (state.hasProperty(WaterFlowSensorBlock.POWER) && state.getValue(WaterFlowSensorBlock.POWER) != power) {
            level.setBlock(pos, state.setValue(WaterFlowSensorBlock.POWER, power), 3);
            level.updateNeighborsAt(pos, state.getBlock());
        }
    }

    private int detectSpeed(Level level, BlockPos pos) {
        int best = 0;
        for (BlockPos check : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2))) {
            BlockState state = level.getBlockState(check);
            FluidState fluidState = state.getFluidState();
            double distance = Math.sqrt(check.distSqr(pos));
            if (fluidState.is(FluidTags.WATER)) {
                int local = fluidState.isSource() ? 1 : Math.max(2, Math.min(5, 9 - fluidState.getAmount()));
                local = Math.max(1, local - Math.max(0, (int) distance - 1));
                best = Math.max(best, local);
            } else if (state.getBlock() instanceof WoodenAqueductBlock) {
                best = Math.max(best, Math.max(1, 4 - Math.max(0, (int) distance - 1)));
            }
        }
        return Math.min(5, best);
    }
}
