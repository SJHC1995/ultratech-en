package com.halfsword.ultratech.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class RubberLogBlock extends RotatedPillarBlock {
    public static final EnumProperty<ResinState> RESIN_STATE = EnumProperty.create("resin", ResinState.class);
    public static final DirectionProperty RESIN_FACE = BlockStateProperties.HORIZONTAL_FACING;

    public RubberLogBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(AXIS, Direction.Axis.Y)
                .setValue(RESIN_STATE, ResinState.NONE)
                .setValue(RESIN_FACE, Direction.NORTH));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis axis = context.getClickedFace().getAxis();
        return defaultBlockState()
                .setValue(AXIS, axis)
                .setValue(RESIN_STATE, ResinState.NONE)
                .setValue(RESIN_FACE, context.getHorizontalDirection());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(RESIN_STATE) == ResinState.DRY && random.nextInt(4) == 0) {
            level.setBlock(pos, state.setValue(RESIN_STATE, ResinState.WET), 2);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(AXIS, RESIN_STATE, RESIN_FACE);
    }

    @SuppressWarnings({"deprecation", "removal"})

    public enum ResinState implements StringRepresentable {
        NONE("none"),
        WET("wet"),
        DRY("dry");

        private final String serializedName;

        ResinState(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
