package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.RealtimeStrainOutput;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.item.WrenchItem;
import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Common SU-generator plumbing for the stage 7-12 machines. Subclasses own
 * their input validation and output algorithm through {@link #runMachine}.
 */
public abstract class AbstractMachineBlockEntity extends StageMachineBlockEntity {
    private static final int METRIC_SCALE_MILLI_SU = 1_000_000;

    private final FluidTank inputTank;
    private final RealtimeStrainOutput strainOutput = new RealtimeStrainOutput();
    private LazyOptional<IFluidHandler> lazyFluid = LazyOptional.empty();
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> lazyStrain = LazyOptional.empty();

    private int realtimeOutputMilliSu;
    private int deliveredMilliSu;
    private int maintenanceMilli = 100_000;
    private int progress;
    private int metricPrimary;
    private int metricSecondary;
    private int metricTertiary;
    private boolean connected;
    private boolean idling;
    private boolean validInput;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> 100;
                case 2, 3 -> 0;
                case 4 -> getMachine().runtimePowerRate();
                case 5 -> getMachine().computeRequirement();
                case 6 -> getMachine().stage();
                case 7 -> inputTank.getFluidAmount();
                case 8 -> inputTank.getCapacity();
                case 9 -> realtimeOutputMilliSu;
                case 10 -> deliveredMilliSu;
                case 11 -> maintenancePercent();
                case 12 -> connected ? 1 : 0;
                case 13 -> idling ? 1 : 0;
                case 14 -> validInput ? 1 : 0;
                case 15 -> metricPrimary;
                case 16 -> metricSecondary;
                case 17 -> metricTertiary;
                case 18 -> METRIC_SCALE_MILLI_SU;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                progress = value;
            }
        }

        @Override
        public int getCount() {
            return 19;
        }
    };

    protected AbstractMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, StageMachine machine,
                                         int inputCapacity, Predicate<FluidStack> inputValidator) {
        super(type, pos, state, machine);
        this.inputTank = new FluidTank(Math.max(0, inputCapacity), inputValidator) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractMachineBlockEntity machine) {
        machine.tickMachine(level, pos, state);
    }

    private void tickMachine(Level level, BlockPos pos, BlockState state) {
        decayMaintenance();
        MachineTickResult result = runMachine(level, pos, state);
        validInput = result.validInput();
        metricPrimary = result.primaryMetric();
        metricSecondary = result.secondaryMetric();
        metricTertiary = result.tertiaryMetric();
        realtimeOutputMilliSu = maintenancePercent() < 20 ? 0 : Math.max(0, result.outputMilliSu());

        strainOutput.setOutputMilliSu(realtimeOutputMilliSu);
        RealtimeStrainOutputHelper.Result delivery = RealtimeStrainOutputHelper.push(level, pos, realtimeOutputMilliSu);
        deliveredMilliSu = delivery.deliveredMilliSu();
        connected = delivery.connected();
        idling = realtimeOutputMilliSu > 0 && delivery.discardedMilliSu() > 0;
        progress = (progress + (realtimeOutputMilliSu > 0 ? 5 : 1)) % 101;
        setChanged(level, pos, state);
    }

    protected abstract MachineTickResult runMachine(Level level, BlockPos pos, BlockState state);

    protected final boolean hasFluid(String fluidId, int amount) {
        return inputTank.getFluidAmount() >= amount && isFluid(inputTank.getFluid().getFluid(), fluidId);
    }

    protected final boolean hasAnyFluid(int amount, String... fluidIds) {
        return inputTank.getFluidAmount() >= amount
                && Arrays.stream(fluidIds).anyMatch(id -> isFluid(inputTank.getFluid().getFluid(), id));
    }

    protected final boolean consumeFluid(int amount) {
        return inputTank.drain(amount, IFluidHandler.FluidAction.EXECUTE).getAmount() == amount;
    }

    protected final FluidTank inputTank() {
        return inputTank;
    }

    protected final int outputMilliSu(double su) {
        return Math.max(0, (int) Math.round(su * 1000.0D));
    }

    protected static boolean acceptsFluid(FluidStack stack, String... fluidIds) {
        return !stack.isEmpty() && Arrays.stream(fluidIds).anyMatch(id -> isFluid(stack.getFluid(), id));
    }

    protected static boolean isFluid(Fluid fluid, String fluidId) {
        ModFluids.FluidSet set = ModFluids.FLUID_SETS.get(fluidId);
        return set != null && (fluid.isSame(set.source.get()) || fluid.isSame(set.flowing.get()));
    }

    protected static StageMachine machine(String id) {
        return StageMachine.MACHINES.stream()
                .filter(machine -> machine.id().equals(id))
                .findFirst()
                .orElse(StageMachine.MACHINES.get(0));
    }

    @Override
    protected void decayMaintenance() {
        if (!UltraTechConfig.ENABLE_MAINTENANCE.get()) {
            maintenanceMilli = 100_000;
            return;
        }
        int decayMilli = (int) Math.round(UltraTechConfig.MAINTENANCE_DECAY_PER_TICK.get() * 1_000.0D);
        maintenanceMilli = Math.max(0, maintenanceMilli - Math.max(0, decayMilli));
    }

    @Override
    public boolean repairWithWrench(Player player, InteractionHand hand) {
        if (maintenanceMilli >= 100_000) {
            return false;
        }
        maintenanceMilli = Math.min(100_000, maintenanceMilli
                + WrenchItem.repairPercent(player.getItemInHand(hand), UltraTechConfig.WRENCH_REPAIR_PER_USE.get()) * 1_000);
        WrenchItem.damageOne(player.getItemInHand(hand), player, hand);
        setChanged();
        return true;
    }

    @Override
    public int maintenancePercent() {
        return Math.max(0, Math.min(100, maintenanceMilli / 1_000));
    }

    @Override
    public ContainerData getData() {
        return data;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyFluid = LazyOptional.of(() -> inputTank);
        lazyStrain = LazyOptional.of(() -> strainOutput);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyFluid.invalidate();
        lazyStrain.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == CapabilityStrainEnergy.STRAIN) {
            return lazyStrain.cast();
        }
        if (capability == ForgeCapabilities.FLUID_HANDLER && inputTank.getCapacity() > 0) {
            return lazyFluid.cast();
        }
        if (capability == ForgeCapabilities.ENERGY) {
            return LazyOptional.empty();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("unique_input", inputTank.writeToNBT(new CompoundTag()));
        tag.putInt("unique_maintenance", maintenanceMilli);
        tag.putInt("unique_progress", progress);
        tag.putInt("unique_primary", metricPrimary);
        tag.putInt("unique_secondary", metricSecondary);
        tag.putInt("unique_tertiary", metricTertiary);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("unique_input")) {
            inputTank.readFromNBT(tag.getCompound("unique_input"));
        }
        maintenanceMilli = tag.getInt("unique_maintenance");
        progress = tag.getInt("unique_progress");
        metricPrimary = tag.getInt("unique_primary");
        metricSecondary = tag.getInt("unique_secondary");
        metricTertiary = tag.getInt("unique_tertiary");
    }

    protected record MachineTickResult(boolean validInput, int outputMilliSu,
                                       int primaryMetric, int secondaryMetric, int tertiaryMetric) {
        protected static MachineTickResult stopped(int primaryMetric, int secondaryMetric, int tertiaryMetric) {
            return new MachineTickResult(false, 0, primaryMetric, secondaryMetric, tertiaryMetric);
        }
    }
}
