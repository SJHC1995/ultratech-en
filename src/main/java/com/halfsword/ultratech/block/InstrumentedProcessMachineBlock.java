package com.halfsword.ultratech.block;

import com.halfsword.ultratech.content.IndustrialProcessMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Optional activity indicator. No light emission, redstone signal or extra BE data. */
public final class InstrumentedProcessMachineBlock extends IndustrialProcessMachineBlock {
    public static final BooleanProperty RUNNING = BooleanProperty.create("running");
    public static final String PLATING_TANK = "electroplating_tank";

    public static boolean supports(String id) {
        return id.equals("water_electrolyzer") || id.equals("electrodialyzer") || id.equals(PLATING_TANK);
    }

    public InstrumentedProcessMachineBlock(Properties properties, IndustrialProcessMachine machine) {
        super(properties, machine);
        registerDefaultState(defaultBlockState().setValue(RUNNING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RUNNING);
    }

    public static void publishActivity(Level level, BlockPos pos, BlockState state, boolean running) {
        if (state.hasProperty(RUNNING) && state.getValue(RUNNING) != running) {
            level.setBlock(pos, state.setValue(RUNNING, running), Block.UPDATE_CLIENTS);
        }
    }
}
