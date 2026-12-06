package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.MultiblockPortBlockEntity;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class MultiblockPortBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final MultiblockPortType portType;
    private final MultiblockTier tier;

    public MultiblockPortBlock(Properties properties, MultiblockTier tier, MultiblockPortType portType) {
        super(properties);
        this.tier = tier;
        this.portType = portType;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public MultiblockPortType portType() {
        return portType;
    }

    public MultiblockTier tier() {
        return tier;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MultiblockPortBlockEntity(pos, state, tier, portType);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(net.minecraft.world.level.Level level, BlockState state,
                                                                    BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.MULTIBLOCK_PORT.get(),
                MultiblockPortBlockEntity::serverTick);
    }
}
