package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class StirlingEngineBlockEntity extends AbstractMachineBlockEntity {
    private static final double BASE_OUTPUT_SU = 40.0D;

    public StirlingEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STIRLING_ENGINE.get(), pos, state, machine("stirling_engine"), 0, stack -> false);
    }

    @Override
    protected MachineTickResult runMachine(Level level, BlockPos pos, BlockState state) {
        int hot = Integer.MIN_VALUE;
        int cold = Integer.MAX_VALUE;
        for (Direction direction : Direction.values()) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            int heat = heatTemperature(neighbor);
            int chill = coldTemperature(neighbor);
            if (heat != Integer.MIN_VALUE) {
                hot = Math.max(hot, heat);
            }
            if (chill != Integer.MAX_VALUE) {
                cold = Math.min(cold, chill);
            }
        }
        if (hot == Integer.MIN_VALUE || cold == Integer.MAX_VALUE) {
            return MachineTickResult.stopped(hot == Integer.MIN_VALUE ? 0 : hot, cold == Integer.MAX_VALUE ? 0 : cold, 0);
        }
        int delta = Math.max(0, hot - cold);
        if (delta <= 0) {
            return MachineTickResult.stopped(hot, cold, delta);
        }
        return new MachineTickResult(true, outputMilliSu(BASE_OUTPUT_SU * delta / 100.0D), hot, cold, delta);
    }

    static int heatTemperature(BlockState state) {
        if (state.is(Blocks.LAVA)) return 1_000;
        if (state.is(Blocks.MAGMA_BLOCK)) return 700;
        if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) return 600;
        if (state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)) return 450;
        if (state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.FURNACE) || state.is(Blocks.SMOKER)) {
            return state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                    && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 400 : Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    static int coldTemperature(BlockState state) {
        if (state.is(Blocks.BLUE_ICE)) return -40;
        if (state.is(Blocks.PACKED_ICE) || state.is(ModBlocks.WATER_ICE.get())) return -25;
        if (state.is(Blocks.ICE) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW)) return -10;
        if (state.is(Blocks.WATER)) return 10;
        return Integer.MAX_VALUE;
    }
}
