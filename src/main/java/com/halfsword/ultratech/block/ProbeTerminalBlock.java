package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.ProbeLaunchTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.ProbeMonitorTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.ProbeTransceiverTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.RelaySignalStationLaunchTerminalBlockEntity;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class ProbeTerminalBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final Kind kind;

    public ProbeTerminalBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ServerPlayerBoundTerminal terminal && player instanceof ServerPlayer serverPlayer) {
            terminal.bindOwner(serverPlayer);
            NetworkHooks.openScreen(serverPlayer, terminal.menuProvider(), pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case LAUNCH -> new ProbeLaunchTerminalBlockEntity(pos, state);
            case MONITOR -> new ProbeMonitorTerminalBlockEntity(pos, state);
            case TRANSCEIVER -> new ProbeTransceiverTerminalBlockEntity(pos, state);
            case RELAY_LAUNCH -> new RelaySignalStationLaunchTerminalBlockEntity(pos, state);
        };
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return switch (kind) {
            case LAUNCH -> createTickerHelper(type, ModBlockEntities.PROBE_LAUNCH_TERMINAL.get(), ProbeLaunchTerminalBlockEntity::serverTick);
            case MONITOR -> createTickerHelper(type, ModBlockEntities.PROBE_MONITOR_TERMINAL.get(), ProbeMonitorTerminalBlockEntity::serverTick);
            case TRANSCEIVER -> createTickerHelper(type, ModBlockEntities.PROBE_TRANSCEIVER_TERMINAL.get(), ProbeTransceiverTerminalBlockEntity::serverTick);
            case RELAY_LAUNCH -> createTickerHelper(type, ModBlockEntities.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get(), RelaySignalStationLaunchTerminalBlockEntity::serverTick);
        };
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ProbeLaunchTerminalBlockEntity launch) {
            launch.dropContents();
        }
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RelaySignalStationLaunchTerminalBlockEntity relayLaunch) {
            relayLaunch.dropContents();
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @SuppressWarnings({"deprecation", "removal"})

    public enum Kind {
        LAUNCH,
        MONITOR,
        TRANSCEIVER,
        RELAY_LAUNCH
    }

    @SuppressWarnings({"deprecation", "removal"})

    public interface ServerPlayerBoundTerminal {
        void bindOwner(ServerPlayer player);

        net.minecraft.world.MenuProvider menuProvider();
    }
}
