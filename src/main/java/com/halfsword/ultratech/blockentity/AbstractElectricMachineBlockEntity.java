package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.IStrainEnergyStorage;
import com.halfsword.ultratech.content.StageMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Shared FE plumbing for the stage 13-18 transition machines. Each subclass
 * retains ownership of its process validation and generation algorithm.
 */
public abstract class AbstractElectricMachineBlockEntity extends AbstractMachineBlockEntity {
    private final ElectricEnergyStorage energyStorage;
    private final ItemStackHandler itemHandler;
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();

    private int progress;
    private int generatedFe;
    private int deliveredFe;
    private int primaryMetric;
    private int secondaryMetric;
    private int tertiaryMetric;
    private boolean validInput;
    private boolean connected;
    private boolean idling;
    private int importedEnergyThisTick;

    private final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> 100;
                case 2 -> energyStorage.getEnergyStored();
                case 3 -> energyStorage.getMaxEnergyStored();
                case 4 -> getMachine().runtimePowerRate();
                case 5 -> getMachine().computeRequirement();
                case 6 -> getMachine().stage();
                case 7 -> inputTank().getFluidAmount();
                case 8 -> inputTank().getCapacity();
                case 9 -> generatedFe;
                case 10 -> deliveredFe;
                case 11 -> maintenancePercent();
                case 12 -> connected ? 1 : 0;
                case 13 -> idling ? 1 : 0;
                case 14 -> validInput ? 1 : 0;
                case 15 -> primaryMetric;
                case 16 -> secondaryMetric;
                case 17 -> tertiaryMetric;
                case 18 -> Math.max(1, getMachine().runtimePowerRate());
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                progress = Math.max(0, Math.min(100, value));
            }
        }

        @Override
        public int getCount() {
            return 19;
        }
    };

    protected AbstractElectricMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                                 StageMachine machine, int fluidCapacity,
                                                 Predicate<FluidStack> fluidValidator, int itemSlots,
                                                 boolean acceptsExternalFe) {
        super(type, pos, state, machine, fluidCapacity, fluidValidator);
        this.energyStorage = new ElectricEnergyStorage(machine.runtimeEnergyCapacity(), acceptsExternalFe);
        this.itemHandler = new ItemStackHandler(Math.max(0, itemSlots)) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, @NotNull net.minecraft.world.item.ItemStack stack) {
                return acceptsItem(slot, stack);
            }
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractElectricMachineBlockEntity machine) {
        machine.tickElectric(level, pos, state);
    }

    private void tickElectric(Level level, BlockPos pos, BlockState state) {
        decayMaintenance();
        importedEnergyThisTick = 0;
        ElectricTickResult result = runElectricMachine(level, pos, state);
        validInput = result.validInput();
        primaryMetric = result.primaryMetric();
        secondaryMetric = result.secondaryMetric();
        tertiaryMetric = result.tertiaryMetric();
        generatedFe = maintenancePercent() < 20 ? 0 : Math.max(0, result.generatedFe());
        if (generatedFe > 0) {
            energyStorage.receiveInternal(generatedFe);
        }
        deliveredFe = pushEnergy(level, pos, Math.min(getMachine().runtimePowerRate(), energyStorage.getEnergyStored()));
        connected = deliveredFe > 0;
        idling = generatedFe > 0 && deliveredFe == 0 && energyStorage.getEnergyStored() >= energyStorage.getMaxEnergyStored();
        progress = (progress + (generatedFe > 0 ? 4 : 1)) % 101;
        setChanged(level, pos, state);
    }

    protected abstract ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state);

    @Override
    protected final MachineTickResult runMachine(Level level, BlockPos pos, BlockState state) {
        return MachineTickResult.stopped(0, 0, 0);
    }

    protected boolean acceptsItem(int slot, net.minecraft.world.item.ItemStack stack) {
        return false;
    }

    protected final ItemStackHandler itemHandler() {
        return itemHandler;
    }

    public final IItemHandler getItemHandler() {
        return itemHandler;
    }

    public final int itemSlotCount() {
        return itemHandler.getSlots();
    }

    protected final int pullEnergy(Level level, BlockPos pos, int limit) {
        int remaining = Math.max(0, limit);
        int received = 0;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            int requested = Math.min(remaining, energyStorage.getMaxEnergyStored() - energyStorage.getEnergyStored());
            if (requested <= 0) {
                break;
            }
            int moved = neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                    .map(storage -> storage.canExtract() ? storage.extractEnergy(requested, false) : 0)
                    .orElse(0);
            if (moved > 0) {
                int accepted = energyStorage.receiveInternal(moved);
                received += accepted;
                importedEnergyThisTick += accepted;
                remaining -= accepted;
            }
        }
        return received;
    }

    protected final int pullStrain(Level level, BlockPos pos, int limit) {
        int remaining = Math.max(0, limit);
        int received = 0;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            int requested = remaining;
            int moved = neighbor.getCapability(CapabilityStrainEnergy.STRAIN, direction.getOpposite())
                    .map(storage -> storage.canExtract() ? storage.extractStrain(requested, false) : 0)
                    .orElse(0);
            received += Math.max(0, moved);
            remaining -= Math.max(0, moved);
        }
        return received;
    }

    protected final int storedEnergy() {
        return energyStorage.getEnergyStored();
    }

    protected final int consumeStoredEnergy(int amount) {
        return energyStorage.extractInternal(amount);
    }

    /**
     * Endgame machines must draw their startup or containment power from an
     * adjacent external FE source during this tick; retained output cannot
     * satisfy this demand by itself.
     */
    protected final boolean consumeExternalEnergy(Level level, BlockPos pos, int amount) {
        int required = Math.max(0, amount);
        pullEnergy(level, pos, Math.max(0, required - importedEnergyThisTick));
        if (importedEnergyThisTick < required) {
            return false;
        }
        importedEnergyThisTick -= required;
        return consumeStoredEnergy(required) == required;
    }

    /**
     * Draws a one-shot external energy burst without routing it through the
     * machine's normal FE buffer. This is used for fusion ignition costs that
     * are intentionally larger than the machine's ordinary operating buffer.
     */
    protected final boolean consumeExternalEnergyBurst(Level level, BlockPos pos, int amount) {
        int required = Math.max(0, amount);
        int available = 0;
        for (Direction direction : Direction.values()) {
            if (available >= required) {
                break;
            }
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            int remaining = required - available;
            int simulated = neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                    .map(storage -> storage.canExtract() ? storage.extractEnergy(remaining, true) : 0)
                    .orElse(0);
            available += Math.max(0, simulated);
        }
        if (available < required) {
            return false;
        }

        int remaining = required;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            int requested = remaining;
            int extracted = neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                    .map(storage -> storage.canExtract() ? storage.extractEnergy(requested, false) : 0)
                    .orElse(0);
            remaining -= Math.max(0, extracted);
        }
        return remaining <= 0;
    }

    protected final int scaledEndgameOutput(int baseOutput, int exponent) {
        long output = Math.max(0, baseOutput);
        for (int step = 0; step < Math.max(0, exponent); step++) {
            output = Math.min((long) getMachine().runtimePowerRate(), output * 2L);
        }
        return (int) Math.min(getMachine().runtimePowerRate(), output);
    }

    protected final boolean hasAdjacentBlock(Level level, BlockPos pos, net.minecraft.world.level.block.Block block) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(block)) {
                return true;
            }
        }
        return false;
    }

    protected final int countAdjacentBlocks(Level level, BlockPos pos, net.minecraft.world.level.block.Block block) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(block)) {
                count++;
            }
        }
        return count;
    }

    private int pushEnergy(Level level, BlockPos pos, int limit) {
        int remaining = Math.max(0, limit);
        int delivered = 0;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            int offered = remaining;
            int moved = neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                    .map(storage -> storage.canReceive() ? storage.receiveEnergy(offered, false) : 0)
                    .orElse(0);
            if (moved > 0) {
                energyStorage.extractInternal(moved);
                delivered += moved;
                remaining -= moved;
            }
        }
        return delivered;
    }

    @Override
    public net.minecraft.world.inventory.ContainerData getData() {
        return data;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energyStorage);
        lazyItems = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyItems.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        if (capability == ForgeCapabilities.ITEM_HANDLER && itemHandler.getSlots() > 0) {
            return lazyItems.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("electric_energy", energyStorage.getEnergyStored());
        tag.put("electric_items", itemHandler.serializeNBT());
        tag.putInt("electric_progress", progress);
        tag.putInt("electric_primary", primaryMetric);
        tag.putInt("electric_secondary", secondaryMetric);
        tag.putInt("electric_tertiary", tertiaryMetric);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energyStorage.setEnergy(tag.getInt("electric_energy"));
        if (tag.contains("electric_items")) {
            itemHandler.deserializeNBT(tag.getCompound("electric_items"));
        }
        progress = tag.getInt("electric_progress");
        primaryMetric = tag.getInt("electric_primary");
        secondaryMetric = tag.getInt("electric_secondary");
        tertiaryMetric = tag.getInt("electric_tertiary");
    }

    protected record ElectricTickResult(boolean validInput, int generatedFe,
                                        int primaryMetric, int secondaryMetric, int tertiaryMetric) {
        protected static ElectricTickResult stopped(int primaryMetric, int secondaryMetric, int tertiaryMetric) {
            return new ElectricTickResult(false, 0, primaryMetric, secondaryMetric, tertiaryMetric);
        }
    }

    private static final class ElectricEnergyStorage extends EnergyStorage {
        private final boolean acceptsExternalFe;

        private ElectricEnergyStorage(int capacity, boolean acceptsExternalFe) {
            super(Math.max(1, capacity), Math.max(1, capacity), Math.max(1, capacity));
            this.acceptsExternalFe = acceptsExternalFe;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return acceptsExternalFe ? super.receiveEnergy(maxReceive, simulate) : 0;
        }

        @Override
        public boolean canReceive() {
            return acceptsExternalFe;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        private int receiveInternal(int amount) {
            return super.receiveEnergy(Math.max(0, amount), false);
        }

        private int extractInternal(int amount) {
            return super.extractEnergy(Math.max(0, amount), false);
        }

        private void setEnergy(int value) {
            energy = Math.max(0, Math.min(capacity, value));
        }
    }
}
