package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.HydraulicPipeSpec;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HydraulicPipeBlockEntity extends BlockEntity implements SideModeBlockEntity {
    private final HydraulicPipeSpec spec;
    private final FluidTank tank;
    private final int[] sideModes = new int[Direction.values().length];
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();
    private int lastTransfer;
    private int lossRemainder;

    public HydraulicPipeBlockEntity(BlockPos pos, BlockState state, HydraulicPipeSpec spec) {
        super(ModBlockEntities.HYDRAULIC_PIPE.get(), pos, state);
        this.spec = spec;
        this.tank = new FluidTank(spec.capacity()) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HydraulicPipeBlockEntity pipe) {
        pipe.transfer(level);
    }

    private void transfer(Level level) {
        int budget = spec.transferRate();
        int moved = pullFromNeighbors(level, budget);
        moved += pushToNeighbors(level, Math.max(0, budget - moved));
        lastTransfer = moved;
        if (moved > 0) {
            setChanged(level, worldPosition, getBlockState());
        }
    }

    public int lastTransfer() {
        return lastTransfer;
    }

    private int pullFromNeighbors(Level level, int budget) {
        int moved = 0;
        for (Direction direction : Direction.values()) {
            if (moved >= budget || !canSideInput(direction)) {
                continue;
            }
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
            if (neighbor == null) {
                continue;
            }
            IFluidHandler source = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (source == null) {
                continue;
            }
            FluidStack offered = source.drain(budget - moved, IFluidHandler.FluidAction.SIMULATE);
            if (offered.isEmpty()) {
                continue;
            }
            int accepted = tank.fill(offered, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            FluidStack drained = source.drain(Math.min(accepted, budget - moved), IFluidHandler.FluidAction.EXECUTE);
            moved += tank.fill(drained, IFluidHandler.FluidAction.EXECUTE);
        }
        return moved;
    }

    private int pushToNeighbors(Level level, int budget) {
        int moved = 0;
        for (Direction direction : Direction.values()) {
            if (moved >= budget || !canSideOutput(direction) || tank.getFluid().isEmpty()) {
                continue;
            }
            BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
            if (neighbor == null) {
                continue;
            }
            IFluidHandler target = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (target == null) {
                continue;
            }
            FluidStack offered = tank.drain(budget - moved, IFluidHandler.FluidAction.SIMULATE);
            int accepted = target.fill(offered, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            int lossNumerator = accepted * spec.lossPermille() + lossRemainder;
            int loss = lossNumerator / 1_000;
            lossRemainder = lossNumerator % 1_000;
            int delivered = Math.max(0, accepted - loss);
            if (delivered <= 0) {
                tank.drain(Math.min(accepted, tank.getFluidAmount()), IFluidHandler.FluidAction.EXECUTE);
                continue;
            }
            FluidStack sent = tank.drain(delivered + loss, IFluidHandler.FluidAction.EXECUTE);
            int deliveredAmount = Math.max(0, sent.getAmount() - loss);
            if (deliveredAmount <= 0) {
                continue;
            }
            sent.setAmount(deliveredAmount);
            delivered = target.fill(sent, IFluidHandler.FluidAction.EXECUTE);
            moved += delivered;
        }
        return moved;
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
    public void onLoad() {
        super.onLoad();
        fluidCapability = LazyOptional.of(() -> tank);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("fluid", tank.writeToNBT(new CompoundTag()));
        tag.putIntArray("side_modes", sideModes);
        tag.putInt("last_transfer", lastTransfer);
        tag.putInt("loss_remainder", lossRemainder);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag.getCompound("fluid"));
        int[] stored = tag.getIntArray("side_modes");
        for (int index = 0; index < Math.min(stored.length, sideModes.length); index++) {
            sideModes[index] = SideModeBlockEntity.clampMode(stored[index]);
        }
        lastTransfer = tag.getInt("last_transfer");
        lossRemainder = tag.getInt("loss_remainder");
    }
}
