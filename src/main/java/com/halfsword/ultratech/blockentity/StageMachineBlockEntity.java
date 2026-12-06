package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.RealtimeStrainOutput;
import com.halfsword.ultratech.block.StageMachineBlock;
import com.halfsword.ultratech.block.SpiralAuxiliaryBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import com.halfsword.ultratech.menu.StageMachineMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StageMachineBlockEntity extends BlockEntity implements MenuProvider, MaintainableMachine {
    private static final int DEFAULT_MAX_PROGRESS = 200;
    private static final int LOW_STAGE_OUTPUT_BAR_MAX_MILLI_SU = 24_000;

    private StageMachine machine;
    private final MachineEnergyStorage energyStorage;
    private final FluidTank fluidTank;
    private final RealtimeStrainOutput strainOutput = new RealtimeStrainOutput();
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IFluidHandler> lazyFluid = LazyOptional.empty();
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> lazyStrain = LazyOptional.empty();

    private int progress;
    private int maxProgress;
    private int realtimeOutputMilliSu;
    private int deliveredMilliSu;
    private int maintenanceMilli = 100_000;
    private int targetType;
    private int environmentPrimary;
    private int environmentSecondary;
    private int environmentTertiary;
    private boolean connected;
    private boolean idling;
    @Nullable
    private SpiralAuxiliaryKind auxiliaryKind;
    private int outputMultiplierBps = 10_000;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> energyStorage.getEnergyStored();
                case 3 -> energyStorage.getMaxEnergyStored();
                case 4 -> scaledOutput(machine.runtimePowerRate());
                case 5 -> machine.computeRequirement();
                case 6 -> machine.stage();
                case 7 -> fluidTank.getFluidAmount();
                case 8 -> fluidTank.getCapacity();
                case 9 -> realtimeOutputMilliSu;
                case 10 -> deliveredMilliSu;
                case 11 -> maintenancePercent();
                case 12 -> connected ? 1 : 0;
                case 13 -> idling ? 1 : 0;
                case 14 -> targetType;
                case 15 -> environmentPrimary;
                case 16 -> environmentSecondary;
                case 17 -> environmentTertiary;
                case 18 -> LOW_STAGE_OUTPUT_BAR_MAX_MILLI_SU;
                case 19 -> outputMultiplierBps;
                case 20 -> auxiliaryKind == null ? -1 : auxiliaryKind.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                case 2 -> energyStorage.setEnergy(value);
            }
        }

        @Override
        public int getCount() {
            return 21;
        }
    };

    public StageMachineBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.STAGE_MACHINE.get(), pos, state, resolveMachine(state));
    }

    public StageMachineBlockEntity(BlockPos pos, BlockState state, StageMachine machine) {
        this(ModBlockEntities.STAGE_MACHINE.get(), pos, state, machine);
    }

    protected StageMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, StageMachine machine) {
        super(type, pos, state);
        this.machine = machine;
        this.maxProgress = DEFAULT_MAX_PROGRESS + machine.stage() * 8;
        int runtimePower = machine.runtimePowerRate();
        this.energyStorage = new MachineEnergyStorage(machine.runtimeEnergyCapacity(), runtimePower, runtimePower);
        this.fluidTank = new FluidTank(Math.max(0, machine.fluidCapacity()));
    }

    private static StageMachine resolveMachine(BlockState state) {
        if (state.getBlock() instanceof StageMachineBlock block) {
            return block.machine();
        }
        return StageMachine.MACHINES.get(0);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StageMachineBlockEntity blockEntity) {
        blockEntity.machine = resolveMachine(state);
        blockEntity.maxProgress = DEFAULT_MAX_PROGRESS + blockEntity.machine.stage() * 8;
        blockEntity.refreshAuxiliary(level, pos);

        if (blockEntity.machine.stage() <= 3) {
            blockEntity.tickRealtimeStrain(level, pos);
            setChanged(level, pos, state);
            return;
        }

        int runtimePower = blockEntity.scaledOutput(blockEntity.machine.runtimePowerRate());
        boolean generator = runtimePower >= blockEntity.machine.computeRequirement();
        if (generator) {
            blockEntity.energyStorage.receiveEnergyInternal(Math.max(1, runtimePower / 8));
            blockEntity.progress++;
        } else if (blockEntity.energyStorage.getEnergyStored() >= Math.max(1, runtimePower / 16)) {
            blockEntity.energyStorage.extractEnergyInternal(Math.max(1, runtimePower / 16));
            blockEntity.progress++;
        }

        if (blockEntity.progress >= blockEntity.maxProgress) {
            blockEntity.progress = 0;
            if (generator) {
                blockEntity.energyStorage.receiveEnergyInternal(runtimePower);
            }
        }

        setChanged(level, pos, state);
    }

    protected void tickRealtimeStrain(Level level, BlockPos pos) {
        decayMaintenance();
        if ("windmill_tower".equals(machine.id())) {
            tickWindmill(level, pos);
        } else {
            realtimeOutputMilliSu = 0;
            deliveredMilliSu = 0;
            connected = false;
            idling = false;
            targetType = RealtimeStrainOutputHelper.TARGET_NONE;
            strainOutput.setOutputMilliSu(0);
        }
    }

    private void tickWindmill(Level level, BlockPos pos) {
        int seaLevel = level.getSeaLevel();
        int heightBlocks = Math.max(0, pos.getY() - seaLevel);
        environmentPrimary = Math.min(100, heightBlocks);
        int sky = 0;
        int total = 0;
        for (BlockPos check : BlockPos.betweenClosed(pos.offset(-2, 1, -2), pos.offset(2, 1, 2))) {
            total++;
            if (level.canSeeSky(check)) {
                sky++;
            }
        }
        int opennessPercent = total == 0 ? 0 : sky * 100 / total;
        environmentSecondary = opennessPercent;
        double weather = level.isThundering() ? UltraTechConfig.WINDMILL_THUNDER_MULTIPLIER.get()
                : level.isRaining() ? UltraTechConfig.WINDMILL_RAIN_MULTIPLIER.get() : 1.0D;
        environmentTertiary = (int) Math.round(weather * 100.0D);

        double rawOutput = UltraTechConfig.WINDMILL_BASE_SU.get()
                + (heightBlocks / 16.0D) * UltraTechConfig.WINDMILL_HEIGHT_BONUS_PER_16_BLOCKS.get()
                + (opennessPercent / 100.0D) * UltraTechConfig.WINDMILL_OPENNESS_BONUS.get();
        rawOutput *= weather;
        realtimeOutputMilliSu = scaledOutput(applyMaintenance(rawOutput));
        strainOutput.setOutputMilliSu(realtimeOutputMilliSu);
        RealtimeStrainOutputHelper.Result result = RealtimeStrainOutputHelper.pushFrom(level, realtimeOutputMilliSu, pos, pos.above());
        deliveredMilliSu = result.deliveredMilliSu();
        connected = result.connected();
        idling = result.idling() || realtimeOutputMilliSu > 0 && !result.connected();
        targetType = result.targetType();
        progress = (progress + Math.max(1, realtimeOutputMilliSu / 1000)) % Math.max(1, maxProgress);
    }

    protected void decayMaintenance() {
        if (!UltraTechConfig.ENABLE_MAINTENANCE.get()) {
            maintenanceMilli = 100_000;
            return;
        }
        int decayMilli = (int) Math.round(UltraTechConfig.MAINTENANCE_DECAY_PER_TICK.get() * 1000.0D);
        maintenanceMilli = Math.max(0, maintenanceMilli - Math.max(0, decayMilli));
    }

    protected int applyMaintenance(double rawOutputSu) {
        double multiplier = 1.0D;
        if (UltraTechConfig.ENABLE_MAINTENANCE.get() && maintenancePercent() < 30) {
            multiplier = 0.1D + (maintenancePercent() / 30.0D) * 0.4D;
        }
        return Math.max(0, (int) Math.round(rawOutputSu * multiplier * 1000.0D));
    }

    private void refreshAuxiliary(Level level, BlockPos pos) {
        auxiliaryKind = null;
        outputMultiplierBps = 10_000;
        for (Direction direction : Direction.values()) {
            if (!(level.getBlockState(pos.relative(direction)).getBlock() instanceof SpiralAuxiliaryBlock module)
                    || !module.kind().supportsStage(machine.stage())) {
                continue;
            }
            if (auxiliaryKind == null || module.kind().outputMultiplierBps() > outputMultiplierBps) {
                auxiliaryKind = module.kind();
                outputMultiplierBps = module.kind().outputMultiplierBps();
            }
        }
    }

    private int scaledOutput(int value) {
        return Math.max(0, (int) Math.min(Integer.MAX_VALUE,
                Math.round(value * (outputMultiplierBps / 10_000.0D))));
    }

    @Override
    public boolean repairWithWrench(Player player, InteractionHand hand) {
        if (maintenanceMilli >= 100_000) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        maintenanceMilli = Math.min(100_000, maintenanceMilli + WrenchItem.repairPercent(stack, UltraTechConfig.WRENCH_REPAIR_PER_USE.get()) * 1000);
        WrenchItem.damageOne(stack, player, hand);
        setChanged();
        return true;
    }

    @Override
    public int maintenancePercent() {
        return Math.max(0, Math.min(100, maintenanceMilli / 1000));
    }

    public StageMachine getMachine() {
        return machine;
    }

    public ContainerData getData() {
        return data;
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(machine.containerKey());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new StageMachineMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energyStorage);
        lazyFluid = LazyOptional.of(() -> fluidTank);
        lazyStrain = LazyOptional.of(() -> strainOutput);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyFluid.invalidate();
        lazyStrain.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == CapabilityStrainEnergy.STRAIN && machine.stage() <= 3) {
            return lazyStrain.cast();
        }
        if (capability == ForgeCapabilities.ENERGY && machine.stage() > 3) {
            return lazyEnergy.cast();
        }
        if (capability == ForgeCapabilities.FLUID_HANDLER && machine.fluidCapacity() > 0) {
            return lazyFluid.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("machine", machine.id());
        tag.putInt("energy", energyStorage.getEnergyStored());
        tag.putInt("progress", progress);
        tag.putInt("maintenance_milli", maintenanceMilli);
        tag.putString("auxiliary_kind", auxiliaryKind == null ? "" : auxiliaryKind.id());
        tag.put("fluid", fluidTank.writeToNBT(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energyStorage.setEnergy(tag.getInt("energy"));
        progress = tag.getInt("progress");
        if (tag.contains("maintenance_milli")) {
            maintenanceMilli = tag.getInt("maintenance_milli");
        }
        if (tag.contains("fluid")) {
            fluidTank.readFromNBT(tag.getCompound("fluid"));
        }
        if (tag.contains("auxiliary_kind")) {
            String id = tag.getString("auxiliary_kind");
            for (SpiralAuxiliaryKind kind : SpiralAuxiliaryKind.values()) {
                if (kind.id().equals(id)) {
                    auxiliaryKind = kind;
                    outputMultiplierBps = kind.outputMultiplierBps();
                    break;
                }
            }
        }
    }

    private static class MachineEnergyStorage extends EnergyStorage {
        MachineEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }

        void setEnergy(int energy) {
            this.energy = Math.max(0, Math.min(capacity, energy));
        }

        int receiveEnergyInternal(int amount) {
            int received = Math.min(capacity - energy, Math.max(0, amount));
            energy += received;
            return received;
        }

        int extractEnergyInternal(int amount) {
            int extracted = Math.min(energy, Math.max(0, amount));
            energy -= extracted;
            return extracted;
        }
    }
}

