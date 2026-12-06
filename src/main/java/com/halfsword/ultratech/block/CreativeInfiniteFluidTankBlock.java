package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.CreativeInfiniteFluidTankBlockEntity;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

@SuppressWarnings({"deprecation", "removal"})

public class CreativeInfiniteFluidTankBlock extends BaseEntityBlock implements EntityBlock {
    private final String fluidId;
    private final Supplier<? extends Fluid> fluidSupplier;

    public CreativeInfiniteFluidTankBlock(Properties properties, IndustrialFluid fluid) {
        this(properties, fluid.id(), () -> ModFluids.FLUID_SETS.get(fluid.id()).source.get());
    }

    public CreativeInfiniteFluidTankBlock(Properties properties, String fluidId, Supplier<? extends Fluid> fluidSupplier) {
        super(properties);
        this.fluidId = fluidId;
        this.fluidSupplier = fluidSupplier;
    }

    public String fluidId() { return fluidId; }
    public Fluid sourceFluid() { return fluidSupplier.get(); }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreativeInfiniteFluidTankBlockEntity(pos, state, fluidId, sourceFluid());
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) { return null; }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!level.isClientSide && be != null && FluidContainerTransferHelper.isFluidContainer(player.getItemInHand(hand))) {
            boolean moved = be.getCapability(ForgeCapabilities.FLUID_HANDLER, hit.getDirection())
                    .map(handler -> FluidContainerTransferHelper.transferHeldItem(player, hand, handler)).orElse(false);
            if (moved) return InteractionResult.CONSUME;
        }
        if (!level.isClientSide && be instanceof CreativeInfiniteFluidTankBlockEntity tank && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, tank, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
