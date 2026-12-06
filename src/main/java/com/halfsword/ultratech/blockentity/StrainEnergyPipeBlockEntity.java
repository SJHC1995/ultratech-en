package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.IStrainEnergyStorage;
import com.halfsword.ultratech.block.ConnectedPipeBlock;
import com.halfsword.ultratech.block.StrainEnergyPipeBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class StrainEnergyPipeBlockEntity extends BlockEntity implements SideModeBlockEntity {
    private final PipeEndpoint[] endpoints = new PipeEndpoint[Direction.values().length];
    private final Map<Direction, LazyOptional<IStrainEnergyStorage>> sideCaps = new EnumMap<>(Direction.class);
    private final int[] sideModes = new int[Direction.values().length];
    private int pendingMilliSu;
    private int pendingMask;
    private int lastTransferredMilliSu;

    public StrainEnergyPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRAIN_ENERGY_PIPE.get(), pos, state);
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
            endpoints[direction.ordinal()] = new PipeEndpoint(direction);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StrainEnergyPipeBlockEntity pipe) {
        if (level.getGameTime() % 20L == 0L && state.getBlock() instanceof ConnectedPipeBlock connectedPipe) {
            connectedPipe.refreshConnections(level, pos);
        }
        pipe.tickServer(level, pos, state);
    }

    private void tickServer(Level level, BlockPos pos, BlockState state) {
        int remaining = pendingMilliSu;
        int transferred = 0;
        int inputMask = pendingMask;
        pendingMilliSu = 0;
        pendingMask = 0;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            if ((inputMask & (1 << direction.ordinal())) != 0) {
                continue;
            }
            if (!canSideOutput(direction)) {
                continue;
            }
            BlockEntity targetEntity = level.getBlockEntity(pos.relative(direction));
            if (targetEntity == null) {
                continue;
            }
            int offered = remaining;
            int moved = targetEntity.getCapability(CapabilityStrainEnergy.STRAIN, direction.getOpposite())
                    .map(target -> target.canReceive() ? target.receiveStrain(offered, false) : 0)
                    .orElse(0);
            if (moved > 0) {
                transferred += moved;
                remaining -= moved;
            }
        }
        lastTransferredMilliSu = transferred;
        if (transferred > 0 || remaining > 0) {
            setChanged(level, pos, state);
        }
    }

    public int lastTransferredMilliSu() {
        return lastTransferredMilliSu;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        for (Direction direction : Direction.values()) {
            sideCaps.put(direction, LazyOptional.of(() -> endpoints[direction.ordinal()]));
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        sideCaps.values().forEach(LazyOptional::invalidate);
        sideCaps.clear();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == CapabilityStrainEnergy.STRAIN) {
            Direction actual = side == null ? Direction.NORTH : side;
            return sideCaps.computeIfAbsent(actual, direction -> LazyOptional.of(() -> endpoints[direction.ordinal()])).cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("last_transferred_milli_su", lastTransferredMilliSu);
        tag.putIntArray("side_modes", sideModes);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        lastTransferredMilliSu = tag.getInt("last_transferred_milli_su");
        if (tag.contains("side_modes")) {
            int[] modes = tag.getIntArray("side_modes");
            for (int i = 0; i < Math.min(sideModes.length, modes.length); i++) {
                sideModes[i] = SideModeBlockEntity.clampMode(modes[i]);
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

    private class PipeEndpoint implements IStrainEnergyStorage {
        private final Direction side;

        private PipeEndpoint(Direction side) {
            this.side = side;
        }

        @Override
        public int receiveStrain(int maxReceive, boolean simulate) {
            if (maxReceive <= 0 || !canSideInput(side)) {
                return 0;
            }
            int transferLimit = getBlockState().getBlock() instanceof StrainEnergyPipeBlock pipe
                    ? pipe.transferMilliSu()
                    : UltraTechConfig.STRAIN_PIPE_TRANSFER_MILLI_SU.get();
            int accepted = Math.min(maxReceive, transferLimit);
            if (!simulate) {
                pendingMilliSu = Math.min(Integer.MAX_VALUE / 2, pendingMilliSu + accepted);
                pendingMask |= 1 << side.ordinal();
            }
            return accepted;
        }

        @Override
        public int extractStrain(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getStrainStored() {
            return 0;
        }

        @Override
        public int getMaxStrainStored() {
            return 0;
        }

        @Override
        public boolean canReceive() {
            return canSideInput(side);
        }

        @Override
        public boolean canExtract() {
            return false;
        }
    }
}
