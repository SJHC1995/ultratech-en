package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.item.WrenchItem;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.util.FluidTankGeometry;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class FluidTankBlock extends BaseEntityBlock implements EntityBlock {
    private final FluidTankTier tier;

    public FluidTankBlock(Properties properties, FluidTankTier tier) {
        super(properties);
        this.tier = tier;
    }

    public FluidTankTier tier() {
        return tier;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, net.minecraft.core.Direction side) {
        // Only the two rim extensions have cullface metadata. The structural
        // shell, port and gauge must stay visible even against another tank.
        if (FluidTankGeometry.forTier(tier.id()) == FluidTankGeometry.ADVANCED
                && side.getAxis().isHorizontal()) {
            return !adjacent.isAir() && !(adjacent.getBlock() instanceof HydraulicPipeBlock);
        }
        return super.skipRendering(state, adjacent, side);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
        return FluidTankGeometry.forTier(tier.id()).shape();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidTankBlockEntity(pos, state, tier);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.FLUID_TANK.get(), FluidTankBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        ItemStack held = player.getItemInHand(hand);
        if (blockEntity instanceof SideModeBlockEntity sideModeBlockEntity && WrenchItem.isMaintenanceWrench(held)) {
            if (!level.isClientSide) {
                Direction side = hit.getDirection();
                int mode = sideModeBlockEntity.cycleSideMode(side, player.isShiftKeyDown());
                WrenchItem.damageOne(held, player, hand);
                player.displayClientMessage(Component.translatable("message.ultratech.side_mode",
                        Component.translatable("direction.ultratech." + side.getName()),
                        Component.translatable(sideModeKey(mode))), true);
                blockEntity.setChanged();
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && blockEntity != null && FluidContainerTransferHelper.isFluidContainer(held)) {
            boolean transferred = blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, hit.getDirection())
                    .map(handler -> FluidContainerTransferHelper.transferHeldItem(player, hand, handler))
                    .orElse(false);
            if (transferred) {
                blockEntity.setChanged();
                return InteractionResult.CONSUME;
            }
        }
        if (!level.isClientSide && blockEntity instanceof FluidTankBlockEntity tank && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, tank, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static String sideModeKey(int mode) {
        return switch (mode) {
            case SideModeBlockEntity.MODE_INPUT -> "side_mode.ultratech.input";
            case SideModeBlockEntity.MODE_OUTPUT -> "side_mode.ultratech.output";
            case SideModeBlockEntity.MODE_DISABLED -> "side_mode.ultratech.disabled";
            default -> "side_mode.ultratech.both";
        };
    }
}
