package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.HydraulicDeviceBlock;
import com.halfsword.ultratech.content.HydraulicDeviceSpec;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HydraulicDeviceBlockEntity extends BlockEntity {
    private final HydraulicDeviceSpec spec;
    private final FluidTank tank;
    private final ManagedEnergyStorage energy;
    private final ItemStackHandler filterInventory = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return spec.kind() == HydraulicDeviceSpec.Kind.FILTER && isFilterCartridge(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IFluidHandler inputHandler = new InputOnlyFluidHandler();
    private final IFluidHandler outputHandler = new OutputOnlyFluidHandler();
    private LazyOptional<IFluidHandler> inputCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> outputCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> internalCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private LazyOptional<IItemHandler> filterItemCapability = LazyOptional.empty();
    private int redstoneSignal;
    private int lastTransfer;
    private int filterMediumRemaining;

    public HydraulicDeviceBlockEntity(BlockPos pos, BlockState state, HydraulicDeviceSpec spec) {
        super(ModBlockEntities.HYDRAULIC_DEVICE.get(), pos, state);
        this.spec = spec;
        this.tank = new FluidTank(spec.capacity()) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
        this.energy = new ManagedEnergyStorage(Math.max(2_000, spec.energyPerTick() * 200),
                Math.max(100, spec.energyPerTick() * 20), 0);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HydraulicDeviceBlockEntity device) {
        device.tickServer(level, state);
    }

    public int redstoneSignal() {
        return redstoneSignal;
    }

    private void tickServer(Level level, BlockState state) {
        if (spec.isMeter()) {
            updateMeter(level, state);
            return;
        }
        if (spec.kind() == HydraulicDeviceSpec.Kind.FILTER && !ensureFilterMedium()) {
            lastTransfer = 0;
            return;
        }
        if (spec.isRedstoneControlled() && !level.hasNeighborSignal(worldPosition)) {
            return;
        }
        if (spec.energyPerTick() > 0 && energy.getEnergyStored() < spec.energyPerTick()) {
            return;
        }
        Direction output = state.getValue(HydraulicDeviceBlock.FACING);
        Direction input = output.getOpposite();
        int moved;
        int delivered;
        if (spec.kind() == HydraulicDeviceSpec.Kind.DISTRIBUTOR) {
            moved = pull(level, input, spec.transferRate());
            delivered = distribute(level, input, spec.transferRate());
            moved += delivered;
        } else if (spec.kind() == HydraulicDeviceSpec.Kind.SAFETY_VALVE) {
            moved = pull(level, input, spec.transferRate());
            if (tank.getFluidAmount() >= tank.getCapacity() * 3 / 4) {
                delivered = push(level, Direction.UP, spec.transferRate());
                moved += delivered;
            } else {
                delivered = 0;
            }
        } else {
            moved = pull(level, input, spec.transferRate());
            delivered = push(level, output, spec.transferRate());
            moved += delivered;
        }
        if (spec.kind() == HydraulicDeviceSpec.Kind.FILTER && delivered > 0) {
            consumeFilterMedium(delivered);
        }
        if (moved > 0) {
            if (spec.energyPerTick() > 0) {
                energy.extractEnergy(spec.energyPerTick(), false);
            }
            lastTransfer = moved;
            setChanged(level, worldPosition, state);
        } else {
            lastTransfer = 0;
        }
    }

    private int pull(Level level, Direction direction, int rate) {
        if (tank.getSpace() <= 0) {
            return 0;
        }
        BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
        if (neighbor == null) {
            return 0;
        }
        IFluidHandler source = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
        if (source == null) {
            return 0;
        }
        FluidStack offered = source.drain(rate, IFluidHandler.FluidAction.SIMULATE);
        if (offered.isEmpty()) {
            return 0;
        }
        int accepted = tank.fill(offered, IFluidHandler.FluidAction.SIMULATE);
        if (accepted <= 0) {
            return 0;
        }
        FluidStack drained = source.drain(Math.min(rate, accepted), IFluidHandler.FluidAction.EXECUTE);
        return tank.fill(drained, IFluidHandler.FluidAction.EXECUTE);
    }

    private int push(Level level, Direction direction, int rate) {
        if (tank.getFluid().isEmpty()) {
            return 0;
        }
        BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
        if (neighbor == null) {
            return 0;
        }
        IFluidHandler target = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
        if (target == null) {
            return 0;
        }
        FluidStack offered = tank.drain(rate, IFluidHandler.FluidAction.SIMULATE);
        int accepted = target.fill(offered, IFluidHandler.FluidAction.SIMULATE);
        if (accepted <= 0) {
            return 0;
        }
        FluidStack drained = tank.drain(Math.min(rate, accepted), IFluidHandler.FluidAction.EXECUTE);
        return target.fill(drained, IFluidHandler.FluidAction.EXECUTE);
    }

    private int distribute(Level level, Direction input, int rate) {
        int budget = rate;
        int moved = 0;
        int outputs = 0;
        for (Direction direction : Direction.values()) {
            if (direction == input || moved >= budget || outputs >= spec.ports()) {
                continue;
            }
            outputs++;
            moved += push(level, direction, Math.max(1, (budget - moved) / Math.max(1, spec.ports() - 1)));
        }
        return moved;
    }

    private void updateMeter(Level level, BlockState state) {
        Direction input = state.getValue(HydraulicDeviceBlock.FACING).getOpposite();
        int signal = switch (spec.kind()) {
            case FLOW_METER -> adjacentFlow(level, input);
            case PRESSURE_GAUGE -> adjacentLevel(level, input);
            case THERMOMETER -> temperatureSignal(level, input);
            case LEVEL_GAUGE -> adjacentLevel(level, input);
            default -> 0;
        };
        if (signal != redstoneSignal) {
            redstoneSignal = signal;
            level.updateNeighborsAt(worldPosition, state.getBlock());
        }
        setChanged(level, worldPosition, state);
    }

    private int adjacentFlow(Level level, Direction direction) {
        BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
        if (neighbor instanceof HydraulicPipeBlockEntity pipe) {
            return Math.min(15, pipe.lastTransfer() * 15 / Math.max(1, spec.transferRate()));
        }
        return Math.min(15, lastTransfer * 15 / Math.max(1, spec.transferRate()));
    }

    private int adjacentLevel(Level level, Direction direction) {
        BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
        if (neighbor == null) {
            return 0;
        }
        IFluidHandler handler = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
        if (handler == null || handler.getTanks() == 0) {
            return 0;
        }
        return Math.min(15, handler.getFluidInTank(0).getAmount() * 15 / Math.max(1, handler.getTankCapacity(0)));
    }

    private int temperatureSignal(Level level, Direction direction) {
        BlockEntity neighbor = level.getBlockEntity(worldPosition.relative(direction));
        IFluidHandler handler = neighbor == null ? null
                : neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
        FluidStack stack = handler != null && handler.getTanks() > 0
                ? handler.getFluidInTank(0) : tank.getFluid();
        if (stack.isEmpty()) {
            return 0;
        }
        ResourceLocation id = ForgeRegistries.FLUIDS.getKey(stack.getFluid());
        int temperature = IndustrialFluid.FLUIDS.stream()
                .filter(fluid -> id != null && fluid.id().equals(id.getPath()))
                .mapToInt(IndustrialFluid::boilingPoint)
                .findFirst()
                .orElse(20);
        return Math.min(15, Math.max(0, (temperature + 270) * 15 / 2_270));
    }

    private boolean ensureFilterMedium() {
        if (filterMediumRemaining > 0) {
            return true;
        }
        ItemStack cartridge = filterInventory.getStackInSlot(0);
        if (!isFilterCartridge(cartridge)) {
            return false;
        }
        filterInventory.extractItem(0, 1, false);
        filterMediumRemaining = filterCapacity();
        return true;
    }

    private void consumeFilterMedium(int amount) {
        filterMediumRemaining = Math.max(0, filterMediumRemaining - amount);
        setChanged();
    }

    private boolean isFilterCartridge(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String id = filterCartridgeId();
        return id != null && stack.is(ModItems.HYDRAULIC_FITTING_ITEMS.get(id).get());
    }

    private String filterCartridgeId() {
        return switch (spec.id()) {
            case "coarse_fluid_filter" -> "coarse_filter_cartridge";
            case "precision_fluid_filter" -> "precision_filter_cartridge";
            case "micro_fluid_filter" -> "micro_filter_cartridge";
            default -> null;
        };
    }

    private int filterCapacity() {
        return switch (spec.id()) {
            case "coarse_fluid_filter" -> 128_000;
            case "precision_fluid_filter" -> 64_000;
            case "micro_fluid_filter" -> 32_000;
            default -> 0;
        };
    }

    @Override
    public void onLoad() {
        super.onLoad();
        inputCapability = LazyOptional.of(() -> inputHandler);
        outputCapability = LazyOptional.of(() -> outputHandler);
        internalCapability = LazyOptional.of(() -> tank);
        energyCapability = LazyOptional.of(() -> energy);
        if (spec.kind() == HydraulicDeviceSpec.Kind.FILTER) {
            filterItemCapability = LazyOptional.of(() -> filterInventory);
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inputCapability.invalidate();
        outputCapability.invalidate();
        internalCapability.invalidate();
        energyCapability.invalidate();
        filterItemCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            if (side == null) {
                return internalCapability.cast();
            }
            Direction output = getBlockState().getValue(HydraulicDeviceBlock.FACING);
            if (side == output.getOpposite()) {
                return inputCapability.cast();
            }
            if (side == output || spec.kind() == HydraulicDeviceSpec.Kind.SAFETY_VALVE && side == Direction.UP) {
                return outputCapability.cast();
            }
            return LazyOptional.empty();
        }
        if (capability == ForgeCapabilities.ENERGY && spec.energyPerTick() > 0) {
            return energyCapability.cast();
        }
        if (capability == ForgeCapabilities.ITEM_HANDLER && spec.kind() == HydraulicDeviceSpec.Kind.FILTER) {
            return filterItemCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("fluid", tank.writeToNBT(new CompoundTag()));
        tag.putInt("energy", energy.getEnergyStored());
        tag.put("filter_inventory", filterInventory.serializeNBT());
        tag.putInt("filter_medium_remaining", filterMediumRemaining);
        tag.putInt("redstone_signal", redstoneSignal);
        tag.putInt("last_transfer", lastTransfer);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tank.readFromNBT(tag.getCompound("fluid"));
        energy.setEnergy(tag.getInt("energy"));
        if (tag.contains("filter_inventory")) {
            filterInventory.deserializeNBT(tag.getCompound("filter_inventory"));
        }
        filterMediumRemaining = tag.getInt("filter_medium_remaining");
        redstoneSignal = tag.getInt("redstone_signal");
        lastTransfer = tag.getInt("last_transfer");
    }

    private final class InputOnlyFluidHandler implements IFluidHandler {
        @Override public int getTanks() { return tank.getTanks(); }
        @Override public FluidStack getFluidInTank(int index) { return tank.getFluidInTank(index); }
        @Override public int getTankCapacity(int index) { return tank.getTankCapacity(index); }
        @Override public boolean isFluidValid(int index, FluidStack stack) { return tank.isFluidValid(index, stack); }
        @Override public int fill(FluidStack resource, FluidAction action) { return tank.fill(resource, action); }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    }

    private final class OutputOnlyFluidHandler implements IFluidHandler {
        @Override public int getTanks() { return tank.getTanks(); }
        @Override public FluidStack getFluidInTank(int index) { return tank.getFluidInTank(index); }
        @Override public int getTankCapacity(int index) { return tank.getTankCapacity(index); }
        @Override public boolean isFluidValid(int index, FluidStack stack) { return false; }
        @Override public int fill(FluidStack resource, FluidAction action) { return 0; }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return tank.drain(resource, action); }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return tank.drain(maxDrain, action); }
    }
}
