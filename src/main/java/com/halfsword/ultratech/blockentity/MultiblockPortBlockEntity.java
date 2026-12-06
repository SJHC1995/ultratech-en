package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.multiblock.MultiblockCapabilityController;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Capability proxy for a formed multiblock. It contains no inventory, energy,
 * or fluid itself; all state remains owned by the controller.
 */
public class MultiblockPortBlockEntity extends BlockEntity {
    private static final IItemHandler EMPTY_ITEMS = new ItemStackHandler(0);
    private static final IEnergyStorage EMPTY_ENERGY = new EnergyStorage(0);
    private static final IFluidHandler EMPTY_FLUID = new FluidTank(0);

    private final MultiblockPortType portType;
    private final MultiblockTier tier;
    @Nullable
    private BlockPos controllerPos;
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();

    public MultiblockPortBlockEntity(BlockPos pos, BlockState state, MultiblockTier tier, MultiblockPortType portType) {
        super(ModBlockEntities.MULTIBLOCK_PORT.get(), pos, state);
        this.tier = tier;
        this.portType = portType;
    }

    public MultiblockTier tier() {
        return tier;
    }

    public MultiblockPortType portType() {
        return portType;
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state,
                                  MultiblockPortBlockEntity port) {
        port.transferWithAdjacentContainer();
    }

    public void setController(BlockPos controllerPos) {
        this.controllerPos = controllerPos.immutable();
        markUpdated();
    }

    public void clearController() {
        controllerPos = null;
        markUpdated();
    }

    public boolean isLinkedTo(BlockPos pos) {
        return controllerPos != null && controllerPos.equals(pos);
    }

    @Nullable
    private MultiblockCapabilityController controller() {
        if (level == null || controllerPos == null || !(level.getBlockEntity(controllerPos) instanceof MultiblockCapabilityController controller)
                || !controller.isFormed()) {
            return null;
        }
        return controller;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (portType.supportsItems()) {
            itemCapability = LazyOptional.of(() -> new DelegatingItemHandler(portType));
        }
        if (portType.supportsEnergy()) {
            energyCapability = LazyOptional.of(DelegatingEnergyStorage::new);
        }
        if (portType.supportsFluids()) {
            fluidCapability = LazyOptional.of(DelegatingFluidHandler::new);
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
        energyCapability.invalidate();
        fluidCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER
                && portType.supportsItems()) {
            return itemCapability.cast();
        }
        if (capability == ForgeCapabilities.ENERGY && portType.supportsEnergy()) {
            return energyCapability.cast();
        }
        if (capability == ForgeCapabilities.FLUID_HANDLER
                && portType.supportsFluids()) {
            return fluidCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (controllerPos != null) {
            tag.putLong("controller", controllerPos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        controllerPos = tag.contains("controller") ? BlockPos.of(tag.getLong("controller")) : null;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(),
                    net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    private void transferWithAdjacentContainer() {
        if (level == null || level.isClientSide || controller() == null) {
            return;
        }
        Direction outward = getBlockState().getValue(com.halfsword.ultratech.block.MultiblockPortBlock.FACING);
        BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(outward));
        if (neighbor == null) {
            return;
        }
        Direction neighborSide = outward.getOpposite();
        if (portType.supportsItems()) {
            neighbor.getCapability(ForgeCapabilities.ITEM_HANDLER, neighborSide)
                    .ifPresent(handler -> transferItems(handler, portType == MultiblockPortType.ITEM_INPUT));
        } else if (portType.supportsEnergy()) {
            neighbor.getCapability(ForgeCapabilities.ENERGY, neighborSide)
                    .ifPresent(storage -> transferEnergy(storage, portType == MultiblockPortType.ENERGY_INPUT));
        } else if (portType.supportsFluids()) {
            neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, neighborSide)
                    .ifPresent(handler -> transferFluid(handler, portType == MultiblockPortType.FLUID_INPUT));
        }
    }

    private void transferItems(IItemHandler neighbor, boolean input) {
        IItemHandler local = controller() == null ? EMPTY_ITEMS : controller().getPortItemHandler(portType);
        int remaining = tier.itemTransferRate();
        if (input) {
            for (int slot = 0; slot < neighbor.getSlots() && remaining > 0; slot++) {
                ItemStack extracted = neighbor.extractItem(slot, remaining, true);
                if (extracted.isEmpty()) {
                    continue;
                }
                ItemStack remainder = insertInto(local, extracted, true);
                int accepted = extracted.getCount() - remainder.getCount();
                if (accepted <= 0) {
                    continue;
                }
                ItemStack moved = neighbor.extractItem(slot, accepted, false);
                insertInto(local, moved, false);
                remaining -= accepted;
            }
            return;
        }

        for (int slot = 0; slot < local.getSlots() && remaining > 0; slot++) {
            ItemStack extracted = local.extractItem(slot, remaining, true);
            if (extracted.isEmpty()) {
                continue;
            }
            ItemStack remainder = insertInto(neighbor, extracted, true);
            int accepted = extracted.getCount() - remainder.getCount();
            if (accepted <= 0) {
                continue;
            }
            ItemStack moved = local.extractItem(slot, accepted, false);
            insertInto(neighbor, moved, false);
            remaining -= accepted;
        }
    }

    private void transferEnergy(IEnergyStorage neighbor, boolean input) {
        IEnergyStorage local = controller() == null ? EMPTY_ENERGY : controller().getPortEnergyStorage();
        int limit = tier.energyTransferRate();
        if (input) {
            int received = local.receiveEnergy(Math.min(limit, neighbor.extractEnergy(limit, true)), true);
            if (received > 0) {
                local.receiveEnergy(neighbor.extractEnergy(received, false), false);
            }
        } else {
            int extracted = local.extractEnergy(Math.min(limit, neighbor.receiveEnergy(limit, true)), true);
            if (extracted > 0) {
                neighbor.receiveEnergy(local.extractEnergy(extracted, false), false);
            }
        }
    }

    private void transferFluid(IFluidHandler neighbor, boolean input) {
        IFluidHandler local = controller() == null ? EMPTY_FLUID : controller().getPortFluidHandler(portType);
        int limit = tier.fluidTransferRate();
        if (input) {
            FluidStack simulated = neighbor.drain(limit, IFluidHandler.FluidAction.SIMULATE);
            if (!simulated.isEmpty() && local.fill(simulated, IFluidHandler.FluidAction.SIMULATE) > 0) {
                FluidStack drained = neighbor.drain(Math.min(limit, simulated.getAmount()), IFluidHandler.FluidAction.EXECUTE);
                if (!drained.isEmpty()) {
                    local.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                }
            }
        } else {
            FluidStack simulated = local.drain(limit, IFluidHandler.FluidAction.SIMULATE);
            if (!simulated.isEmpty() && neighbor.fill(simulated, IFluidHandler.FluidAction.SIMULATE) > 0) {
                FluidStack drained = local.drain(Math.min(limit, simulated.getAmount()), IFluidHandler.FluidAction.EXECUTE);
                if (!drained.isEmpty()) {
                    neighbor.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                }
            }
        }
    }

    private static ItemStack insertInto(IItemHandler handler, ItemStack stack, boolean simulate) {
        ItemStack remainder = stack.copy();
        for (int slot = 0; slot < handler.getSlots() && !remainder.isEmpty(); slot++) {
            remainder = handler.insertItem(slot, remainder, simulate);
        }
        return remainder;
    }

    private final class DelegatingItemHandler implements IItemHandler {
        private final MultiblockPortType type;

        private DelegatingItemHandler(MultiblockPortType type) {
            this.type = type;
        }

        private IItemHandler delegate() {
            MultiblockCapabilityController controller = controller();
            return controller == null ? EMPTY_ITEMS : controller.getPortItemHandler(type);
        }

        @Override
        public int getSlots() {
            return delegate().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return delegate().getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return type == MultiblockPortType.ITEM_INPUT
                    ? delegate().insertItem(slot, stack, simulate)
                    : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return type == MultiblockPortType.ITEM_OUTPUT
                    ? delegate().extractItem(slot, amount, simulate)
                    : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return delegate().getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return delegate().isItemValid(slot, stack);
        }
    }

    private final class DelegatingEnergyStorage implements IEnergyStorage {
        private IEnergyStorage delegate() {
            MultiblockCapabilityController controller = controller();
            return controller == null ? EMPTY_ENERGY : controller.getPortEnergyStorage();
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return portType == MultiblockPortType.ENERGY_INPUT
                    ? delegate().receiveEnergy(Math.min(maxReceive, tier.energyTransferRate()), simulate)
                    : 0;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return portType == MultiblockPortType.ENERGY_OUTPUT
                    ? delegate().extractEnergy(Math.min(maxExtract, tier.energyTransferRate()), simulate)
                    : 0;
        }

        @Override
        public int getEnergyStored() {
            return delegate().getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            return delegate().getMaxEnergyStored();
        }

        @Override
        public boolean canExtract() {
            return portType == MultiblockPortType.ENERGY_OUTPUT && delegate().canExtract();
        }

        @Override
        public boolean canReceive() {
            return portType == MultiblockPortType.ENERGY_INPUT && delegate().canReceive();
        }
    }

    private final class DelegatingFluidHandler implements IFluidHandler {
        private IFluidHandler delegate() {
            MultiblockCapabilityController controller = controller();
            return controller == null ? EMPTY_FLUID : controller.getPortFluidHandler(portType);
        }

        @Override
        public int getTanks() {
            return delegate().getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return delegate().getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return delegate().getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return delegate().isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return portType == MultiblockPortType.FLUID_INPUT
                    ? delegate().fill(new FluidStack(resource, Math.min(resource.getAmount(), tier.fluidTransferRate())), action)
                    : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return portType == MultiblockPortType.FLUID_OUTPUT
                    ? delegate().drain(new FluidStack(resource, Math.min(resource.getAmount(), tier.fluidTransferRate())), action)
                    : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return portType == MultiblockPortType.FLUID_OUTPUT
                    ? delegate().drain(Math.min(maxDrain, tier.fluidTransferRate()), action)
                    : FluidStack.EMPTY;
        }
    }
}
