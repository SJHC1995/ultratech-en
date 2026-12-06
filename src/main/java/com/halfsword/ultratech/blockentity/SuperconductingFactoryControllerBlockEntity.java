package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.SuperconductingFactoryControllerBlock;
import com.halfsword.ultratech.menu.SuperconductingFactoryControllerMenu;
import com.halfsword.ultratech.multiblock.MultiblockCapabilityController;
import com.halfsword.ultratech.multiblock.MultiblockDefinition;
import com.halfsword.ultratech.multiblock.MultiblockPatternEntry;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockRegistry;
import com.halfsword.ultratech.multiblock.MultiblockStructureValidator;
import com.halfsword.ultratech.multiblock.MultiblockValidationResult;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SuperconductingFactoryControllerBlockEntity extends BlockEntity implements MenuProvider, MultiblockCapabilityController {
    public static final int INPUT_START = 0;
    public static final int OUTPUT_START = 2;
    public static final int SLOT_COUNT = 4;
    private static final int GRID_FUEL_PER_TICK = 270;
    private static final int SOLAR_COOLANT_PER_TICK = 25;
    private static final int THERMAL_FIELD_COOLANT_PER_TICK = 200;
    private static final int NUCLEAR_SALT_PER_TICK = 1_000;
    private final SuperconductingFactoryKind kind;
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < OUTPUT_START;
        }

        @Override
        protected void onContentsChanged(int slot) {
            markUpdated();
        }
    };
    private final IItemHandler inputItems = new RangedWrapper(inventory, INPUT_START, OUTPUT_START);
    private final IItemHandler outputItems = new RangedWrapper(inventory, OUTPUT_START, SLOT_COUNT);
    private final FluidTank inputFluid = new FluidTank(64_000);
    private final FluidTank outputFluid = new FluidTank(64_000);
    private final ManagedEnergyStorage energy;
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> inputFluidCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> outputFluidCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private boolean formed;
    private int progress;
    private int fieldLevel;
    private int status;
    private int thermalStateDeciKelvin;
    private int outputPowerPerTick;
    private int validationCooldown;
    private boolean produceHelium;
    private String diagnostic = "gui.ultratech.multiblock.not_formed";

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> formed ? 1 : 0;
                case 1 -> progress;
                case 2 -> kind.processTicks();
                case 3 -> energy.getEnergyStored();
                case 4 -> energy.getMaxEnergyStored();
                case 5 -> inputFluid.getFluidAmount();
                case 6 -> inputFluid.getCapacity();
                case 7 -> outputFluid.getFluidAmount();
                case 8 -> outputFluid.getCapacity();
                case 9 -> fieldLevel;
                case 10 -> status;
                case 11 -> kind.ordinal();
                case 12 -> thermalStateDeciKelvin;
                case 13 -> outputPowerPerTick;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 14;
        }
    };

    public SuperconductingFactoryControllerBlockEntity(BlockPos pos, BlockState state, SuperconductingFactoryKind kind) {
        super(ModBlockEntities.SUPERCONDUCTING_FACTORY_CONTROLLER.get(), pos, state);
        this.kind = kind;
        int capacity = Math.max(48_000_000, Math.min(Integer.MAX_VALUE / 2, kind.outputEnergyPerCycle() * 2));
        int receive = Math.max(2_097_152, kind.outputEnergyPerCycle());
        this.energy = new ManagedEnergyStorage(capacity, receive,
                Math.max(kind.outputFePerTick(), Math.max(2_097_152, kind.tier().energyTransferRate())));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SuperconductingFactoryControllerBlockEntity controller) {
        controller.tickServer();
    }

    private void tickServer() {
        if (++validationCooldown >= 20) {
            validationCooldown = 0;
            if (formed && !validateStructure().isFormed()) {
                disassemble();
                diagnostic = "gui.ultratech.multiblock.structure_changed";
            }
        }
        if (!formed) {
            status = 1;
            updateGuiMetrics(false);
            return;
        }

        fieldLevel = SuperconductingLinkBlockEntity.fieldNear(level, worldPosition);
        if (!canRun()) {
            progress = 0;
            updateGuiMetrics(false);
            return;
        }
        if (kind.fePerTick() > 0) {
            energy.extractInternal(kind.fePerTick());
        }
        progress++;
        status = 2;
        updateGuiMetrics(true);
        if (progress >= kind.processTicks()) {
            completeProcess();
            progress = 0;
        }
        markUpdated();
    }

    private void updateGuiMetrics(boolean running) {
        thermalStateDeciKelvin = switch (kind) {
            case ELECTROCHEMICAL_GRID_ARRAY -> 8_500;
            case PRECISION_SOLAR_ARRAY -> 6_200;
            case SOLAR_THERMAL_POWER_FIELD -> 9_200;
            case NUCLEAR_SALT_POWER_COMPLEX -> 10_400;
            case CRYOGENIC_CORE -> produceHelium ? 42 : 770;
            case SUPERCONDUCTOR_FABRICATION -> 770;
            case MAGNETIC_FIELD_RING -> 42;
            case MAGNETIC_CONFINEMENT -> 100_000;
            case MHD_GENERATOR -> 22_000;
        };
        outputPowerPerTick = running ? kind.outputFePerTick() : 0;
    }

    public MultiblockValidationResult attemptForm(ServerPlayer player) {
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(player.server).getOrCreate(player.getUUID());
        if (!player.isCreative() && research.unlockedStage() < kind.researchStage()) {
            diagnostic = "gui.ultratech.superconducting_factory.research_locked";
            status = 5;
            markUpdated();
            player.displayClientMessage(Component.translatable(diagnostic, kind.researchStage()), true);
            return new MultiblockValidationResult(java.util.List.of());
        }
        MultiblockValidationResult result = validateStructure();
        if (!result.isFormed()) {
            formed = false;
            diagnostic = "gui.ultratech.multiblock.invalid";
            status = 1;
            markUpdated();
            return result;
        }
        formed = true;
        validationCooldown = 0;
        diagnostic = "gui.ultratech.multiblock.formed";
        status = 2;
        linkPorts();
        markUpdated();
        return result;
    }

    @Override
    public MultiblockValidationResult attemptForm() {
        MultiblockValidationResult result = validateStructure();
        if (result.isFormed()) {
            formed = true;
            linkPorts();
            diagnostic = "gui.ultratech.multiblock.formed";
            status = 2;
        } else {
            formed = false;
            diagnostic = "gui.ultratech.multiblock.invalid";
            status = 1;
        }
        markUpdated();
        return result;
    }

    private boolean canRun() {
        if (kind.fePerTick() > 0 && energy.getEnergyStored() < kind.fePerTick()) {
            status = 3;
            return false;
        }
        return switch (kind) {
            case ELECTROCHEMICAL_GRID_ARRAY -> hasGridFuel(kind.processTicks())
                    && canStoreGeneratedEnergy();
            case PRECISION_SOLAR_ARRAY -> hasSolarCooling(kind.processTicks()) && solarExposure()
                    && canStoreGeneratedEnergy();
            case SOLAR_THERMAL_POWER_FIELD -> hasThermalFieldCooling(kind.processTicks()) && solarExposure()
                    && canStoreGeneratedEnergy();
            case NUCLEAR_SALT_POWER_COMPLEX -> hasNuclearSaltCooling(kind.processTicks())
                    && hasItem(moxFuelAssembly())
                    && canInsertOutput(spentFuelAssembly())
                    && canStoreGeneratedEnergy();
            case CRYOGENIC_CORE -> outputFluid.getFluidAmount() <= outputFluid.getCapacity() - 1_000;
            case SUPERCONDUCTOR_FABRICATION -> hasItem(ModItems.PRECISION_MANUFACTURING_ITEMS.get("superconducting_target").get())
                    && hasCryogenicInput(1_000) && canInsertOutput(coilItem());
            case MAGNETIC_FIELD_RING -> hasItem(coilItem().getItem()) && SuperconductingLinkBlockEntity.fieldNear(level, worldPosition)
                    < SuperconductingLinkBlockEntity.MAX_FIELD - 25_000;
            case MAGNETIC_CONFINEMENT -> inputFluid.getFluid().getFluid().isSame(
                    ModFluids.FLUID_SETS.get("subspace_field_plasma").source.get())
                    && inputFluid.getFluidAmount() >= 1_000 && fieldLevel >= 12_000
                    && canInsertOutput(ModItems.RESEARCH_DATA_ITEMS.get(27).get());
            case MHD_GENERATOR -> inputFluid.getFluid().getFluid().isSame(
                    ModFluids.FLUID_SETS.get("subspace_field_plasma").source.get())
                    && inputFluid.getFluidAmount() >= 1_500 && fieldLevel >= 8_000
                    && canStoreGeneratedEnergy();
        };
    }

    private void completeProcess() {
        switch (kind) {
            case ELECTROCHEMICAL_GRID_ARRAY -> {
                inputFluid.drain(GRID_FUEL_PER_TICK * kind.processTicks(), IFluidHandler.FluidAction.EXECUTE);
                energy.receiveEnergy(kind.outputEnergyPerCycle(), false);
            }
            case PRECISION_SOLAR_ARRAY -> {
                inputFluid.drain(SOLAR_COOLANT_PER_TICK * kind.processTicks(), IFluidHandler.FluidAction.EXECUTE);
                energy.receiveEnergy(kind.outputEnergyPerCycle(), false);
            }
            case SOLAR_THERMAL_POWER_FIELD -> {
                int coolant = THERMAL_FIELD_COOLANT_PER_TICK * kind.processTicks();
                inputFluid.drain(coolant, IFluidHandler.FluidAction.EXECUTE);
                outputFluid.fill(new FluidStack(ModFluids.FLUID_SETS.get("industrial_cooling_return_water").source.get(),
                        coolant), IFluidHandler.FluidAction.EXECUTE);
                energy.receiveEnergy(kind.outputEnergyPerCycle(), false);
            }
            case NUCLEAR_SALT_POWER_COMPLEX -> {
                int salt = NUCLEAR_SALT_PER_TICK * kind.processTicks();
                inputFluid.drain(salt, IFluidHandler.FluidAction.EXECUTE);
                outputFluid.fill(new FluidStack(ModFluids.FLUID_SETS.get("hot_molten_salt").source.get(), salt),
                        IFluidHandler.FluidAction.EXECUTE);
                consumeItem(moxFuelAssembly());
                insertOutput(spentFuelAssembly());
                energy.receiveEnergy(kind.outputEnergyPerCycle(), false);
            }
            case CRYOGENIC_CORE -> {
                FluidStack product = new FluidStack(ModFluids.FLUID_SETS.get(produceHelium ? "liquid_helium" : "liquid_nitrogen").source.get(),
                        produceHelium ? 500 : 1_000);
                if (outputFluid.fill(product, IFluidHandler.FluidAction.EXECUTE) == product.getAmount()) {
                    produceHelium = !produceHelium;
                }
            }
            case SUPERCONDUCTOR_FABRICATION -> {
                consumeItem(ModItems.PRECISION_MANUFACTURING_ITEMS.get("superconducting_target").get());
                inputFluid.drain(1_000, IFluidHandler.FluidAction.EXECUTE);
                insertOutput(coilItem());
            }
            case MAGNETIC_FIELD_RING -> {
                consumeItem(coilItem().getItem());
                SuperconductingLinkBlockEntity.injectField(level, worldPosition, 25_000);
            }
            case MAGNETIC_CONFINEMENT -> {
                inputFluid.drain(1_000, IFluidHandler.FluidAction.EXECUTE);
                SuperconductingLinkBlockEntity.drawField(level, worldPosition, 12_000);
                insertOutput(ModItems.RESEARCH_DATA_ITEMS.get(27).get());
            }
            case MHD_GENERATOR -> {
                inputFluid.drain(1_500, IFluidHandler.FluidAction.EXECUTE);
                SuperconductingLinkBlockEntity.drawField(level, worldPosition, 8_000);
                energy.receiveEnergy(kind.outputEnergyPerCycle(), false);
            }
        }
    }

    private boolean hasGridFuel(int cycles) {
        FluidStack fluid = inputFluid.getFluid();
        if (fluid.getAmount() < GRID_FUEL_PER_TICK * cycles) {
            return false;
        }
        return fluid.getFluid().isSame(ModFluids.FLUID_SETS.get("petroleum_gas").source.get())
                || fluid.getFluid().isSame(ModFluids.FLUID_SETS.get("petroleum_cracked_gas").source.get());
    }

    private boolean hasSolarCooling(int cycles) {
        return inputFluid.getFluidAmount() >= SOLAR_COOLANT_PER_TICK * cycles
                && inputFluid.getFluid().getFluid().isSame(Fluids.WATER);
    }

    private boolean hasThermalFieldCooling(int cycles) {
        int coolant = THERMAL_FIELD_COOLANT_PER_TICK * cycles;
        return inputFluid.getFluidAmount() >= coolant
                && inputFluid.getFluid().getFluid().isSame(
                ModFluids.FLUID_SETS.get("industrial_cooling_water").source.get())
                && outputFluid.getFluidAmount() <= outputFluid.getCapacity() - coolant;
    }

    private boolean hasNuclearSaltCooling(int cycles) {
        int salt = NUCLEAR_SALT_PER_TICK * cycles;
        return inputFluid.getFluidAmount() >= salt
                && inputFluid.getFluid().getFluid().isSame(ModFluids.FLUID_SETS.get("cold_molten_salt").source.get())
                && outputFluid.getFluidAmount() <= outputFluid.getCapacity() - salt;
    }

    private boolean solarExposure() {
        return level != null && level.isDay() && level.canSeeSky(worldPosition.above(kind.height()));
    }

    private boolean canStoreGeneratedEnergy() {
        return energy.getEnergyStored() <= energy.getMaxEnergyStored() - kind.outputEnergyPerCycle();
    }

    private boolean hasCryogenicInput(int amount) {
        FluidStack fluid = inputFluid.getFluid();
        return fluid.getAmount() >= amount && (fluid.getFluid().isSame(ModFluids.FLUID_SETS.get("liquid_nitrogen").source.get())
                || fluid.getFluid().isSame(ModFluids.FLUID_SETS.get("liquid_helium").source.get()));
    }

    private ItemStack coilItem() {
        return new ItemStack(ModItems.COIL_ITEMS.get("superconducting")
                .get(com.halfsword.ultratech.content.CoilForm.FORMS.get(3)).get());
    }

    private static Item moxFuelAssembly() {
        return ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("mox_fuel_assembly").get();
    }

    private static Item spentFuelAssembly() {
        return ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("spent_fuel_assembly").get();
    }

    private boolean hasItem(Item item) {
        return inventory.getStackInSlot(0).is(item) || inventory.getStackInSlot(1).is(item);
    }

    private void consumeItem(Item item) {
        for (int slot = INPUT_START; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.is(item)) {
                stack.shrink(1);
                return;
            }
        }
    }

    private boolean canInsertOutput(ItemStack result) {
        return canInsertOutput(result.getItem());
    }

    private boolean canInsertOutput(Item item) {
        for (int slot = OUTPUT_START; slot < SLOT_COUNT; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty() || (stack.is(item) && stack.getCount() < stack.getMaxStackSize())) {
                return true;
            }
        }
        return false;
    }

    private void insertOutput(ItemStack output) {
        insertOutput(output.getItem());
    }

    private void insertOutput(Item item) {
        for (int slot = OUTPUT_START; slot < SLOT_COUNT; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                inventory.setStackInSlot(slot, new ItemStack(item));
                return;
            }
            if (stack.is(item) && stack.getCount() < stack.getMaxStackSize()) {
                stack.grow(1);
                return;
            }
        }
    }

    private MultiblockValidationResult validateStructure() {
        if (level == null || !(getBlockState().getBlock() instanceof SuperconductingFactoryControllerBlock)) {
            return new MultiblockValidationResult(java.util.List.of());
        }
        return MultiblockStructureValidator.validate(level, worldPosition, facing(), definition());
    }

    private void linkPorts() {
        if (level == null) {
            return;
        }
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (entry.requirement().isPort()) {
                BlockPos member = definition().toWorldPos(worldPosition, facing(), entry.localPos());
                if (level.getBlockEntity(member) instanceof MultiblockPortBlockEntity port) {
                    port.setController(worldPosition);
                }
            }
        }
    }

    public void disassemble() {
        formed = false;
        progress = 0;
        unlinkPorts();
        markUpdated();
    }

    public void onControllerRemoved() {
        unlinkPorts();
    }

    private void unlinkPorts() {
        if (level == null) {
            return;
        }
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (entry.requirement().isPort()) {
                BlockPos member = definition().toWorldPos(worldPosition, facing(), entry.localPos());
                if (level.getBlockEntity(member) instanceof MultiblockPortBlockEntity port && port.isLinkedTo(worldPosition)) {
                    port.clearController();
                }
            }
        }
    }

    private MultiblockDefinition definition() {
        return MultiblockRegistry.superconductingDefinition(kind);
    }

    private Direction facing() {
        return getBlockState().getValue(SuperconductingFactoryControllerBlock.FACING);
    }

    @Override
    public boolean isFormed() {
        return formed;
    }

    @Override
    public IItemHandler getPortItemHandler(MultiblockPortType portType) {
        return portType == MultiblockPortType.ITEM_OUTPUT ? outputItems : inputItems;
    }

    @Override
    public IEnergyStorage getPortEnergyStorage() {
        return energy;
    }

    @Override
    public IFluidHandler getPortFluidHandler(MultiblockPortType portType) {
        return portType == MultiblockPortType.FLUID_OUTPUT ? outputFluid : inputFluid;
    }

    public SuperconductingFactoryKind kind() {
        return kind;
    }

    public ItemStackHandler inventory() {
        return inventory;
    }

    public ContainerData data() {
        return data;
    }

    public String diagnostic() {
        return diagnostic;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech." + kind.id());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new SuperconductingFactoryControllerMenu(containerId, inventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        itemCapability = LazyOptional.of(() -> inventory);
        inputFluidCapability = LazyOptional.of(() -> inputFluid);
        outputFluidCapability = LazyOptional.of(() -> outputFluid);
        energyCapability = LazyOptional.of(() -> energy);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
        inputFluidCapability.invalidate();
        outputFluidCapability.invalidate();
        energyCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return itemCapability.cast();
        }
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return (side == Direction.DOWN ? outputFluidCapability : inputFluidCapability).cast();
        }
        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void dropContents() {
        if (level != null) {
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                        inventory.getStackInSlot(slot));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("formed", formed);
        tag.putInt("progress", progress);
        tag.putInt("field_level", fieldLevel);
        tag.putInt("status", status);
        tag.putInt("thermal_state_deci_kelvin", thermalStateDeciKelvin);
        tag.putInt("output_power_per_tick", outputPowerPerTick);
        tag.putBoolean("produce_helium", produceHelium);
        tag.putInt("energy", energy.getEnergyStored());
        tag.put("inventory", inventory.serializeNBT());
        tag.put("input_fluid", inputFluid.writeToNBT(new CompoundTag()));
        tag.put("output_fluid", outputFluid.writeToNBT(new CompoundTag()));
        tag.putString("diagnostic", diagnostic);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        formed = tag.getBoolean("formed");
        progress = tag.getInt("progress");
        fieldLevel = tag.getInt("field_level");
        status = tag.getInt("status");
        thermalStateDeciKelvin = tag.getInt("thermal_state_deci_kelvin");
        outputPowerPerTick = tag.getInt("output_power_per_tick");
        produceHelium = tag.getBoolean("produce_helium");
        energy.setEnergy(tag.getInt("energy"));
        inventory.deserializeNBT(tag.getCompound("inventory"));
        inputFluid.readFromNBT(tag.getCompound("input_fluid"));
        outputFluid.readFromNBT(tag.getCompound("output_fluid"));
        diagnostic = tag.contains("diagnostic") ? tag.getString("diagnostic") : diagnostic;
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
