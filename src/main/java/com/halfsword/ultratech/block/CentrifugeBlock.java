package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.RadiologicalProcessMachineBlockEntity;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

/** Keep the existing process ticker and BE type. Only the client advances the display. */
public final class CentrifugeBlock extends RadiologicalProcessMachineBlock {
    public static final String ID = "uranium_gas_centrifuge";
    public static final String ROTOR = ID + "_rotor";
    // Keep the existing running bit authoritative, including the last tick of a batch.
    public enum Pause implements StringRepresentable {
        WAITING, NO_POWER, BLOCKED;

        @Override public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }
    public static final EnumProperty<Pause> PAUSE = EnumProperty.create("pause", Pause.class);

    public CentrifugeBlock(Properties properties, IndustrialProcessMachine machine) {
        super(properties.pushReaction(PushReaction.BLOCK), machine);
        registerDefaultState(defaultBlockState().setValue(InstrumentedProcessMachineBlock.RUNNING, false)
                .setValue(PAUSE, Pause.WAITING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(InstrumentedProcessMachineBlock.RUNNING, PAUSE);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level world = context.getLevel();
        var top = context.getClickedPos().above();
        if (world.isOutsideBuildHeight(top) || !world.isEmptyBlock(top)
                || !world.isUnobstructed(ModBlocks.CENTRIFUGE_HEAD.get().defaultBlockState(), top,
                net.minecraft.world.phys.shapes.CollisionContext.empty())) return null;
        return super.getStateForPlacement(context);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        if (!level.isClientSide && !previous.is(this) && !level.isOutsideBuildHeight(pos.above())
                && level.isEmptyBlock(pos.above())) {
            level.setBlock(pos.above(), ModBlocks.CENTRIFUGE_HEAD.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !next.is(this) && level.getBlockState(pos.above()).is(ModBlocks.CENTRIFUGE_HEAD.get())) {
            level.removeBlock(pos.above(), false);
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                           BlockEntityType<T> type) {
        if (!level.isClientSide) return super.getTicker(level, state, type);
        return createTickerHelper(type, ModBlockEntities.RADIOLOGICAL_PROCESS_MACHINE.get(),
                (world, pos, current, machine) -> machine.tickRotor(current));
    }
}
