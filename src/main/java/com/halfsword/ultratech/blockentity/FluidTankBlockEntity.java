package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.FluidTankBlock;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.menu.FluidTankMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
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

import java.util.EnumMap;
import java.util.Map;

public class FluidTankBlockEntity extends BlockEntity implements MenuProvider, SideModeBlockEntity {
    private static final int DATA_COUNT = 11;

    private final FluidTankTier tier;
    private final FluidTank tank;
    private final SideFluidHandler[] sideHandlers = new SideFluidHandler[Direction.values().length];
    private final Map<Direction, LazyOptional<IFluidHandler>> sideCaps = new EnumMap<>(Direction.class);
    private final LazyOptional<IFluidHandler> internalCap;
    private final int[] sideModes = new int[Direction.values().length];
    // Publish only a completed world tick. Pipes can execute on either side of our ticker.
    private long meterTick = Long.MIN_VALUE;
    private int inputMb, outputMb, previousInputMb, previousOutputMb;

    private void meter(int in, int out) {
        if (level == null || level.isClientSide || (in <= 0 && out <= 0)) return;
        long now = level.getGameTime();
        if (now != meterTick) {
            previousInputMb = meterTick == now - 1 ? inputMb : 0;
            previousOutputMb = meterTick == now - 1 ? outputMb : 0;
            inputMb = outputMb = 0;
            meterTick = now;
        }
        inputMb = (int) Math.min(Integer.MAX_VALUE, (long) inputMb + in);
        outputMb = (int) Math.min(Integer.MAX_VALUE, (long) outputMb + out);
    }

    private int rate(boolean input) {
        if (level == null) return 0;
        long now = level.getGameTime();
        if (meterTick == now) return input ? previousInputMb : previousOutputMb;
        if (meterTick == now - 1) return input ? inputMb : outputMb;
        return 0;
    }

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> tank.getFluidAmount();
                case 1 -> tank.getCapacity();
                case 2 -> tier.transferRateMb();
                case 3 -> rate(true);
                case 4 -> rate(false);
                case 5, 6, 7, 8, 9, 10 -> sideModes[index - 5];
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index >= 5 && index <= 10) {
                sideModes[index - 5] = SideModeBlockEntity.clampMode(value);
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public FluidTankBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof FluidTankBlock tankBlock
                ? tankBlock.tier()
                : FluidTankTier.TIERS.get(0));
    }

    public FluidTankBlockEntity(BlockPos pos, BlockState state, FluidTankTier tier) {
        super(ModBlockEntities.FLUID_TANK.get(), pos, state);
        this.tier = tier;
        this.tank = new FluidTank(tier.capacityMb()) {
            @Override
            protected void onContentsChanged() {
                FluidTankBlockEntity.this.setChanged();
                if (level != null && !level.isClientSide) {
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
        };
        this.internalCap = LazyOptional.of(() -> new SideFluidHandler(null));
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
            sideHandlers[direction.ordinal()] = new SideFluidHandler(direction);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidTankBlockEntity blockEntity) {
        blockEntity.tickServer(level, pos);
    }

    private void tickServer(Level level, BlockPos pos) {
        if (tank.getSpace() > 0) pullFromInputs(level, pos);
        if (!tank.isEmpty()) pushToOutputs(level, pos);
    }

    private void pullFromInputs(Level level, BlockPos pos) {
        int remaining = tier.transferRateMb();
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                return;
            }
            if (!canSideInput(direction)) {
                continue;
            }
            BlockEntity sourceEntity = level.getBlockEntity(pos.relative(direction));
            if (sourceEntity == null) {
                continue;
            }
            IFluidHandler source = sourceEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (source == null) {
                continue;
            }
            FluidStack simulated = source.drain(remaining, IFluidHandler.FluidAction.SIMULATE);
            if (simulated.isEmpty()) {
                continue;
            }
            int accepted = tank.fill(simulated, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            FluidStack drained = source.drain(Math.min(remaining, accepted), IFluidHandler.FluidAction.EXECUTE);
            int filled = tank.fill(drained, IFluidHandler.FluidAction.EXECUTE);
            meter(filled, 0);
            remaining -= filled;
        }
    }

    private void pushToOutputs(Level level, BlockPos pos) {
        int remaining = Math.min(tier.transferRateMb(), tank.getFluidAmount());
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                return;
            }
            if (!canSideOutput(direction)) {
                continue;
            }
            BlockEntity targetEntity = level.getBlockEntity(pos.relative(direction));
            if (targetEntity == null) {
                continue;
            }
            IFluidHandler target = targetEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (target == null) {
                continue;
            }
            FluidStack offered = tank.drain(remaining, IFluidHandler.FluidAction.SIMULATE);
            if (offered.isEmpty()) {
                continue;
            }
            int accepted = target.fill(offered, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            FluidStack drained = tank.drain(Math.min(remaining, accepted), IFluidHandler.FluidAction.EXECUTE);
            int filled = target.fill(drained, IFluidHandler.FluidAction.EXECUTE);
            if (filled < drained.getAmount()) {
                tank.fill(new FluidStack(drained, drained.getAmount() - filled), IFluidHandler.FluidAction.EXECUTE);
            }
            meter(0, filled);
            remaining -= filled;
        }
    }

    public ContainerData getTankData() {
        return data;
    }

    public FluidStack getFluidStack() {
        return tank.getFluid().copy();
    }

    public FluidTankTier tier() {
        return tier;
    }

    public void handleMenuButton(int buttonId) {
        if (buttonId >= 0 && buttonId < Direction.values().length) {
            cycleSideMode(Direction.values()[buttonId], false);
        }
    }

    @Override
    public int getSideMode(Direction direction) {
        return sideModes[direction.ordinal()];
    }

    @Override
    public void setSideMode(Direction direction, int mode) {
        int next = SideModeBlockEntity.clampMode(mode);
        if (sideModes[direction.ordinal()] == next) return;
        sideModes[direction.ordinal()] = next;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.fluid_tank");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        // Spectator interaction bypasses FluidTankBlock.use and sends a vanilla
        // open packet without the required BlockPos. Use vanilla's refusal path.
        if (player.isSpectator()) return null;
        return new FluidTankMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        for (Direction direction : Direction.values()) {
            sideCaps.put(direction, LazyOptional.of(() -> sideHandlers[direction.ordinal()]));
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        sideCaps.values().forEach(LazyOptional::invalidate);
        sideCaps.clear();
        internalCap.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            if (side == null) {
                return internalCap.cast();
            }
            return sideCaps.computeIfAbsent(side, direction -> LazyOptional.of(() -> sideHandlers[direction.ordinal()])).cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("tank", tank.writeToNBT(new CompoundTag()));
        tag.putIntArray("side_modes", sideModes);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("tank")) {
            tank.readFromNBT(tag.getCompound("tank"));
        }
        if (tag.contains("side_modes")) {
            int[] modes = tag.getIntArray("side_modes");
            for (int i = 0; i < Math.min(sideModes.length, modes.length); i++) {
                sideModes[i] = SideModeBlockEntity.clampMode(modes[i]);
            }
        }
        // Activity is not inventory. Do not replay stale rates from older saves.
        meterTick = Long.MIN_VALUE;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            load(tag);
        }
    }

    private class SideFluidHandler implements IFluidHandler {
        private final @Nullable Direction side;

        private SideFluidHandler(@Nullable Direction side) {
            this.side = side;
        }

        @Override
        public int getTanks() {
            return tank.getTanks();
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tankIndex) {
            return tank.getFluidInTank(tankIndex);
        }

        @Override
        public int getTankCapacity(int tankIndex) {
            return tank.getTankCapacity(tankIndex);
        }

        @Override
        public boolean isFluidValid(int tankIndex, @NotNull FluidStack stack) {
            return tank.isFluidValid(tankIndex, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (side != null && !canSideInput(side)) {
                return 0;
            }
            int accepted = tank.fill(resource, action);
            if (action.execute()) meter(accepted, 0);
            return accepted;
        }

        @Override
        public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            if (side != null && !canSideOutput(side)) {
                return FluidStack.EMPTY;
            }
            FluidStack result = tank.drain(resource, action);
            if (action.execute()) meter(0, result.getAmount());
            return result;
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
            if (side != null && !canSideOutput(side)) {
                return FluidStack.EMPTY;
            }
            FluidStack result = tank.drain(maxDrain, action);
            if (action.execute()) meter(0, result.getAmount());
            return result;
        }
    }
}
