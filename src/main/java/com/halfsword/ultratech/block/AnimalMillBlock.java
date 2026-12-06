package com.halfsword.ultratech.block;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.blockentity.AnimalMillBlockEntity;
import com.halfsword.ultratech.blockentity.MaintainableMachine;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class AnimalMillBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BlockStateProperties.LIT;
    private final StageMachine machine;

    public AnimalMillBlock(Properties properties, StageMachine machine) {
        super(properties);
        this.machine = machine;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    public StageMachine machine() {
        return machine;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(ACTIVE, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AnimalMillBlockEntity(pos, state, machine);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.ANIMAL_MILL.get(), AnimalMillBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof AnimalMillBlockEntity mill) {
            if (player.getItemInHand(hand).is(Items.LEAD)) {
                if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                    mill.bindPlayerLeashedAnimals(serverPlayer);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
                if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                    mill.releaseBoundAnimals(serverPlayer);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        if (!level.isClientSide && WrenchItem.isMaintenanceWrench(player.getItemInHand(hand)) && blockEntity instanceof MaintainableMachine maintainable) {
            return maintainable.repairWithWrench(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (blockEntity instanceof AnimalMillBlockEntity mill && player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openScreen(serverPlayer, mill, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof AnimalMillBlockEntity mill) {
                mill.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}

