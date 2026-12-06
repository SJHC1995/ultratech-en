package com.halfsword.ultratech.block;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.blockentity.LowPressureSteamBoilerBlockEntity;
import com.halfsword.ultratech.blockentity.MaintainableMachine;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.Nullable;

public class LowPressureSteamBoilerBlock extends StageMachineBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty PREHEATING = BooleanProperty.create("preheating");

    public LowPressureSteamBoilerBlock(Properties properties, StageMachine machine) {
        super(properties, machine);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(ACTIVE, false)
                .setValue(PREHEATING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, ACTIVE, PREHEATING);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LowPressureSteamBoilerBlockEntity(pos, state, machine());
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.LOW_PRESSURE_STEAM_BOILER.get(), LowPressureSteamBoilerBlockEntity::serverTick);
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
        if (!level.isClientSide && blockEntity instanceof LowPressureSteamBoilerBlockEntity boiler && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, boiler, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVE) || state.getValue(PREHEATING)) {
            if (random.nextFloat() < 0.45F) {
                level.addParticle(ParticleTypes.SMOKE,
                        pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D,
                        pos.getY() + 1.02D,
                        pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D,
                        0.0D, 0.04D, 0.0D);
            }
            if (random.nextFloat() < 0.25F) {
                level.addParticle(ParticleTypes.FLAME,
                        pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.35D,
                        pos.getY() + 0.18D,
                        pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.35D,
                        0.0D, 0.01D, 0.0D);
            }
        }
    }
}

