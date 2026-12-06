package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.MaintainableMachine;
import com.halfsword.ultratech.blockentity.SteamTurbineBlockEntity;
import com.halfsword.ultratech.content.SteamTurbineTier;
import com.halfsword.ultratech.item.WrenchItem;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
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
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class SteamTurbineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    private final SteamTurbineTier tier;

    public SteamTurbineBlock(Properties properties, SteamTurbineTier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ACTIVE, false));
    }

    public SteamTurbineTier tier() {
        return tier;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
        return new SteamTurbineBlockEntity(pos, state, tier);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.STEAM_TURBINE.get(), SteamTurbineBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!level.isClientSide && FluidContainerTransferHelper.isFluidContainer(player.getItemInHand(hand)) && blockEntity != null) {
            boolean transferred = blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, hit.getDirection())
                    .map(handler -> FluidContainerTransferHelper.transferHeldItem(player, hand, handler))
                    .orElse(false);
            if (transferred) {
                blockEntity.setChanged();
                return InteractionResult.CONSUME;
            }
        }
        if (!level.isClientSide && WrenchItem.isMaintenanceWrench(player.getItemInHand(hand)) && blockEntity instanceof MaintainableMachine maintainable) {
            return maintainable.repairWithWrench(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (!level.isClientSide && blockEntity instanceof SteamTurbineBlockEntity turbine && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, turbine, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE)) {
            return;
        }
        if (random.nextFloat() < 0.5F) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX() + 0.5D - facing.getStepX() * 0.45D;
            double z = pos.getZ() + 0.5D - facing.getStepZ() * 0.45D;
            level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + 0.62D, z,
                    -facing.getStepX() * 0.03D, 0.02D, -facing.getStepZ() * 0.03D);
        }
        if (random.nextFloat() < 0.12F) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX() + 0.5D + facing.getClockWise().getStepX() * 0.22D;
            double z = pos.getZ() + 0.5D + facing.getClockWise().getStepZ() * 0.22D;
            level.addParticle(ParticleTypes.FLAME, x, pos.getY() + 0.18D, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
