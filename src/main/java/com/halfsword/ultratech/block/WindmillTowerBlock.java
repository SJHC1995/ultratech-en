package com.halfsword.ultratech.block;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.blockentity.MaintainableMachine;
import com.halfsword.ultratech.blockentity.WindmillTowerBlockEntity;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class WindmillTowerBlock extends StageMachineBlock {
    private static final VoxelShape TWO_BLOCK_BODY = box(0.0D, 0.0D, 0.0D, 16.0D, 32.0D, 16.0D);
    private static final ThreadLocal<Boolean> REMOVING_UPPER_PART = ThreadLocal.withInitial(() -> false);
    private final StageMachine machine;

    public WindmillTowerBlock(Properties properties, StageMachine machine) {
        super(properties, machine);
        this.machine = machine;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        return canPlaceStructure(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WindmillTowerBlockEntity(pos, state, machine);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.WINDMILL_TOWER.get(), WindmillTowerBlockEntity::serverTick);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TWO_BLOCK_BODY;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TWO_BLOCK_BODY;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canPlaceStructure(level, pos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            placeUpperPart(level, pos);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && !REMOVING_UPPER_PART.get()) {
            removeUpperPart(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (WrenchItem.isMaintenanceWrench(player.getItemInHand(hand)) && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(FACING, state.getValue(FACING).getClockWise()), 3);
                WrenchItem.damageOne(player.getItemInHand(hand), player, hand);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && WrenchItem.isMaintenanceWrench(player.getItemInHand(hand)) && blockEntity instanceof MaintainableMachine maintainable) {
            return maintainable.repairWithWrench(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!level.isClientSide && blockEntity instanceof WindmillTowerBlockEntity machineBlockEntity && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, machineBlockEntity, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static boolean isRemovingUpperPart() {
        return REMOVING_UPPER_PART.get();
    }

    public static void removeWholeStructure(Level level, BlockPos masterPos, boolean dropMaster) {
        BlockState masterState = level.getBlockState(masterPos);
        if (!(masterState.getBlock() instanceof WindmillTowerBlock) || REMOVING_UPPER_PART.get()) {
            return;
        }
        REMOVING_UPPER_PART.set(true);
        try {
            removeUpperPart(level, masterPos);
            level.destroyBlock(masterPos, dropMaster);
        } finally {
            REMOVING_UPPER_PART.set(false);
        }
    }

    private static boolean canPlaceStructure(LevelReader level, BlockPos masterPos) {
        BlockPos upperPos = masterPos.above();
        BlockState upperState = level.getBlockState(upperPos);
        return upperState.canBeReplaced()
                || upperState.getBlock() instanceof WindmillTowerPlaceholderBlock
                || upperState.getBlock() instanceof KineticOutputShaftBlock;
    }

    private static void placeUpperPart(LevelAccessor level, BlockPos masterPos) {
        clearOutputSocket(level, masterPos);
    }

    private static void removeUpperPart(LevelAccessor level, BlockPos masterPos) {
        clearOutputSocket(level, masterPos);
    }

    public static void clearOutputSocket(LevelAccessor level, BlockPos masterPos) {
        REMOVING_UPPER_PART.set(true);
        try {
            BlockPos upperPos = masterPos.above();
            if (level.getBlockState(upperPos).getBlock() instanceof WindmillTowerPlaceholderBlock) {
                level.removeBlock(upperPos, false);
            }
        } finally {
            REMOVING_UPPER_PART.set(false);
        }
    }
}
