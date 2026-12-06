package com.halfsword.ultratech.block;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.blockentity.WaterWheelBlockEntity;
import com.halfsword.ultratech.blockentity.MaintainableMachine;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class WaterWheelBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BlockStateProperties.LIT;
    private static final int HALF_WIDTH = 2;
    private static final int HEIGHT = 5;
    // 5x5 wheel occupancy in the wheel plane. Four corners, four inner pockets,
    // and the center shaft socket stay open; every true cell gets a placeholder.
    private static final boolean[][] WHEEL_STRUCTURE_MASK = {
            {false, true, true, true, false},
            {true, false, true, false, true},
            {true, true, true, true, true},
            {true, false, true, false, true},
            {false, true, true, true, false}
    };
    private static final ThreadLocal<Boolean> REMOVING_STRUCTURE = ThreadLocal.withInitial(() -> false);
    private final StageMachine machine;

    public WaterWheelBlock(Properties properties, StageMachine machine) {
        super(properties);
        this.machine = machine;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    public StageMachine machine() {
        return machine;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(ACTIVE, false);
        return canPlaceStructure(context.getLevel(), context.getClickedPos(), state.getValue(FACING)) ? state : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasValidSpace(level, pos, state.getValue(FACING), true);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            placePlaceholderStructure(level, pos, state.getValue(FACING));
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && !REMOVING_STRUCTURE.get()) {
            removePlaceholderStructure(level, pos, state.getValue(FACING));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterWheelBlockEntity(pos, state, machine);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide
                ? createTickerHelper(type, ModBlockEntities.WATER_WHEEL.get(), WaterWheelBlockEntity::clientTick)
                : createTickerHelper(type, ModBlockEntities.WATER_WHEEL.get(), WaterWheelBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (WrenchItem.isMaintenanceWrench(player.getItemInHand(hand)) && player.isShiftKeyDown()) {
            if (!level.isClientSide && rotateWholeStructure(level, pos, state.getValue(FACING).getClockWise())) {
                WrenchItem.damageOne(player.getItemInHand(hand), player, hand);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && WrenchItem.isMaintenanceWrench(player.getItemInHand(hand)) && blockEntity instanceof MaintainableMachine maintainable) {
            return maintainable.repairWithWrench(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!level.isClientSide && blockEntity instanceof WaterWheelBlockEntity wheel && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, wheel, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static boolean canPlaceStructure(LevelReader level, BlockPos masterPos, Direction facing) {
        return hasValidSpace(level, masterPos, facing, true);
    }

    public static BlockPos masterFromPart(BlockPos partPos, BlockState partState) {
        if (!(partState.getBlock() instanceof WaterWheelPlaceholderBlock) || !partState.hasProperty(WaterWheelPlaceholderBlock.OFFSET_X)
                || !partState.hasProperty(WaterWheelPlaceholderBlock.OFFSET_Y)) {
            return partPos;
        }
        Direction facing = partState.getValue(WaterWheelPlaceholderBlock.FACING);
        Direction widthDirection = widthDirection(facing);
        int offsetX = WaterWheelPlaceholderBlock.decodeOffsetX(partState.getValue(WaterWheelPlaceholderBlock.OFFSET_X));
        int offsetY = partState.getValue(WaterWheelPlaceholderBlock.OFFSET_Y);
        return partPos.relative(widthDirection, -offsetX).below(offsetY);
    }

    public static void removeWholeStructure(Level level, BlockPos masterPos, boolean dropMaster) {
        BlockState masterState = level.getBlockState(masterPos);
        if (!(masterState.getBlock() instanceof WaterWheelBlock) || REMOVING_STRUCTURE.get()) {
            return;
        }
        REMOVING_STRUCTURE.set(true);
        try {
            removePlaceholderStructure(level, masterPos, masterState.getValue(FACING));
            level.destroyBlock(masterPos, dropMaster);
        } finally {
            REMOVING_STRUCTURE.set(false);
        }
    }

    public static boolean rotateWholeStructure(Level level, BlockPos masterPos, Direction newFacing) {
        BlockState masterState = level.getBlockState(masterPos);
        if (!(masterState.getBlock() instanceof WaterWheelBlock) || !masterState.hasProperty(FACING) || REMOVING_STRUCTURE.get()) {
            return false;
        }
        Direction oldFacing = masterState.getValue(FACING);
        if (oldFacing == newFacing) {
            return false;
        }
        if (!hasValidSpace(level, masterPos, newFacing, true)) {
            return false;
        }

        REMOVING_STRUCTURE.set(true);
        try {
            removePlaceholderStructure(level, masterPos, oldFacing);
            level.setBlock(masterPos, masterState.setValue(FACING, newFacing), 3);
            placePlaceholderStructure(level, masterPos, newFacing);
        } finally {
            REMOVING_STRUCTURE.set(false);
        }
        return true;
    }

    public static boolean isRemovingStructure() {
        return REMOVING_STRUCTURE.get();
    }

    public static Direction widthDirection(Direction facing) {
        return facing.getClockWise();
    }

    private static boolean hasValidSpace(LevelReader level, BlockPos masterPos, Direction facing, boolean allowReplaceable) {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = -HALF_WIDTH; x <= HALF_WIDTH; x++) {
                if (!isWheelStructurePart(x, y)) {
                    continue;
                }
                if (isOutputSocket(x, y)) {
                    if (!isValidOutputSocket(level, masterPos, structurePos(masterPos, facing, x, y), allowReplaceable)) {
                        return false;
                    }
                    continue;
                }
                BlockPos checkPos = structurePos(masterPos, facing, x, y);
                if (checkPos.equals(masterPos)) {
                    continue;
                }
                BlockState checkState = level.getBlockState(checkPos);
                if (checkState.getBlock() instanceof WaterWheelPlaceholderBlock
                        && masterFromPart(checkPos, checkState).equals(masterPos)) {
                    continue;
                }
                if (allowReplaceable ? !checkState.canBeReplaced() : !checkState.is(ModBlocks.WATER_WHEEL_PLACEHOLDER.get())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void placePlaceholderStructure(LevelAccessor level, BlockPos masterPos, Direction facing) {
        BlockState placeholder = ModBlocks.WATER_WHEEL_PLACEHOLDER.get().defaultBlockState()
                .setValue(WaterWheelPlaceholderBlock.FACING, facing);
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = -HALF_WIDTH; x <= HALF_WIDTH; x++) {
                if (!isWheelStructurePart(x, y)) {
                    continue;
                }
                if (isOutputSocket(x, y)) {
                    continue;
                }
                BlockPos partPos = structurePos(masterPos, facing, x, y);
                if (partPos.equals(masterPos)) {
                    continue;
                }
                level.setBlock(partPos, placeholder
                        .setValue(WaterWheelPlaceholderBlock.OFFSET_X, WaterWheelPlaceholderBlock.encodeOffsetX(x))
                        .setValue(WaterWheelPlaceholderBlock.OFFSET_Y, y)
                        .setValue(WaterWheelPlaceholderBlock.WET, false), 3);
            }
        }
    }

    private static void removePlaceholderStructure(LevelAccessor level, BlockPos masterPos, Direction facing) {
        REMOVING_STRUCTURE.set(true);
        try {
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = -HALF_WIDTH; x <= HALF_WIDTH; x++) {
                    BlockPos partPos = structurePos(masterPos, facing, x, y);
                    if (partPos.equals(masterPos)) {
                        continue;
                    }
                    BlockState partState = level.getBlockState(partPos);
                    if (partState.getBlock() instanceof WaterWheelPlaceholderBlock && masterFromPart(partPos, partState).equals(masterPos)) {
                        level.removeBlock(partPos, false);
                    }
                }
            }
        } finally {
            REMOVING_STRUCTURE.set(false);
        }
    }

    private static BlockPos structurePos(BlockPos masterPos, Direction facing, int widthOffset, int yOffset) {
        return masterPos.relative(widthDirection(facing), widthOffset).above(yOffset);
    }

    private static boolean isWheelStructurePart(int widthOffset, int yOffset) {
        if (Math.abs(widthOffset) > HALF_WIDTH || yOffset < 0 || yOffset >= HEIGHT) {
            return false;
        }
        int x = widthOffset + HALF_WIDTH;
        return WHEEL_STRUCTURE_MASK[yOffset][x];
    }

    private static boolean isOutputSocket(int widthOffset, int yOffset) {
        return widthOffset == 0 && yOffset == 2;
    }

    private static boolean isValidOutputSocket(LevelReader level, BlockPos masterPos, BlockPos socketPos, boolean allowReplaceable) {
        BlockState socketState = level.getBlockState(socketPos);
        if (socketState.getBlock() instanceof WaterWheelPlaceholderBlock && masterFromPart(socketPos, socketState).equals(masterPos)) {
            return true;
        }
        if (socketState.getBlock() instanceof KineticOutputShaftBlock) {
            return true;
        }
        return allowReplaceable ? socketState.canBeReplaced() : socketState.isAir();
    }

    public static BlockPos outputSocketPos(BlockPos masterPos) {
        return masterPos.above(2);
    }

    public static void clearOutputSocket(LevelAccessor level, BlockPos masterPos, Direction facing) {
        BlockPos socketPos = outputSocketPos(masterPos);
        BlockState socketState = level.getBlockState(socketPos);
        if (socketState.getBlock() instanceof WaterWheelPlaceholderBlock && masterFromPart(socketPos, socketState).equals(masterPos)) {
            REMOVING_STRUCTURE.set(true);
            try {
                level.removeBlock(socketPos, false);
            } finally {
                REMOVING_STRUCTURE.set(false);
            }
        }
    }
}

