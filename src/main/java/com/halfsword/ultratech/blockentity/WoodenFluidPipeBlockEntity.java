package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class WoodenFluidPipeBlockEntity extends BlockEntity implements SideModeBlockEntity {
    private static final int TRANSFER_RATE = 50;
    private final int[] sideModes = new int[Direction.values().length];

    public WoodenFluidPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WOODEN_FLUID_PIPE.get(), pos, state);
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WoodenFluidPipeBlockEntity pipe) {
        pipe.transferWater(level, pos);
    }

    private void transferWater(Level level, BlockPos pos) {
        for (Direction from : Direction.values()) {
            if (!canSideInput(from)) {
                continue;
            }
            BlockEntity sourceEntity = level.getBlockEntity(pos.relative(from));
            if (sourceEntity == null) {
                continue;
            }
            IFluidHandler source = sourceEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, from.getOpposite()).orElse(null);
            if (source == null) {
                continue;
            }
            FluidStack simulated = source.drain(new FluidStack(Fluids.WATER, TRANSFER_RATE), IFluidHandler.FluidAction.SIMULATE);
            if (simulated.isEmpty() || !simulated.getFluid().isSame(Fluids.WATER)) {
                continue;
            }
            for (Direction to : Direction.values()) {
                if (to == from) {
                    continue;
                }
                if (!canSideOutput(to)) {
                    continue;
                }
                BlockEntity targetEntity = level.getBlockEntity(pos.relative(to));
                if (targetEntity == null) {
                    continue;
                }
                IFluidHandler target = targetEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, to.getOpposite()).orElse(null);
                if (target != null) {
                    int accepted = target.fill(simulated, IFluidHandler.FluidAction.SIMULATE);
                    if (accepted > 0) {
                        FluidStack drained = source.drain(new FluidStack(Fluids.WATER, Math.min(accepted, TRANSFER_RATE)), IFluidHandler.FluidAction.EXECUTE);
                        target.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                        setChanged(level, pos, getBlockState());
                        return;
                    }
                }
            }
        }
    }

    @Override
    public int getSideMode(Direction direction) {
        return sideModes[direction.ordinal()];
    }

    @Override
    public void setSideMode(Direction direction, int mode) {
        sideModes[direction.ordinal()] = SideModeBlockEntity.clampMode(mode);
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putIntArray("side_modes", sideModes);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("side_modes")) {
            int[] modes = tag.getIntArray("side_modes");
            for (int i = 0; i < Math.min(sideModes.length, modes.length); i++) {
                sideModes[i] = SideModeBlockEntity.clampMode(modes[i]);
            }
        }
    }
}
