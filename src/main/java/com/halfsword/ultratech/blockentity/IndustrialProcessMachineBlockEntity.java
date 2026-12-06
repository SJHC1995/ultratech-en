package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.content.WaterQualityGrade;
import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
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

import java.util.Optional;

@SuppressWarnings({"deprecation", "removal"})

public class IndustrialProcessMachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_START = 0;
    public static final int INPUT_COUNT = 3;
    public static final int KILN_FUEL_SLOT = 2;
    public static final int OUTPUT_START = 3;
    public static final int OUTPUT_COUNT = 3;
    public static final int SLOT_COUNT = INPUT_COUNT + OUTPUT_COUNT;
    private static final String PRIMITIVE_KILN_ID = "primitive_kiln";
    private static final String PALM_PLANTATION_ID = "oil_palm_plantation";
    private static final String PALM_BIOMASS_FURNACE_ID = "palm_biomass_power_furnace";
    private static final java.util.Set<String> TREE_PLANTATION_IDS = java.util.Set.of(
            "pine_plantation", "eucalyptus_plantation", "eucommia_plantation", "lacquer_tree_plantation");
    private static final int PALM_BIOMASS_BURN_TICKS = 600;
    private static final int PALM_BIOMASS_OUTPUT = 40;

    private IndustrialProcessMachine machine;
    private final ItemStackHandler itemHandler = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot >= OUTPUT_START) {
                return false;
            }
            if (isPrimitiveKiln() && slot == KILN_FUEL_SLOT) {
                return isFuel(stack);
            }
            return true;
        }
    };
    private final MachineEnergyStorage energyStorage;
    private final FluidTankArray inputTanks;
    private final FluidTankArray outputTanks;
    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IFluidHandler> lazyInputFluid = LazyOptional.empty();
    private LazyOptional<IFluidHandler> lazyOutputFluid = LazyOptional.empty();
    private int progress;
    private int maxProgress;
    private int energyPerTick;
    private int kilnBurnTime;
    private int kilnMaxBurnTime;
    private boolean treeMature;
    private int treeRecoveryTicks;
    private boolean integrationInputAvailable;
    private boolean integrationOutputBlocked;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> energyStorage.getEnergyStored();
                case 3 -> energyStorage.getMaxEnergyStored();
                case 4 -> inputTanks.totalAmount();
                case 5 -> inputTanks.totalCapacity();
                case 6 -> outputTanks.totalAmount();
                case 7 -> outputTanks.totalCapacity();
                case 8 -> energyPerTick;
                case 9 -> kilnBurnTime;
                case 10 -> kilnMaxBurnTime;
                case 11 -> getMachineStatusPrimary();
                case 12 -> getMachineStatusSecondary();
                case 13 -> integrationInputAvailable ? 1 : 0;
                case 14 -> integrationOutputBlocked ? 1 : 0;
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
            return 13;
        }
    };

    public IndustrialProcessMachineBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, resolveMachine(state));
    }

    public IndustrialProcessMachineBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine) {
        this(pos, state, machine, ModBlockEntities.INDUSTRIAL_PROCESS_MACHINE.get());
    }

    protected IndustrialProcessMachineBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine,
                                                  BlockEntityType<?> blockEntityType) {
        super(blockEntityType, pos, state);
        this.machine = machine;
        this.maxProgress = machine.processTicks();
        boolean biomassGenerator = PALM_BIOMASS_FURNACE_ID.equals(machine.id());
        this.energyStorage = new MachineEnergyStorage(machine.energyCapacity(),
                biomassGenerator ? 0 : Math.max(0, machine.energyPerTick() * 8),
                biomassGenerator ? PALM_BIOMASS_OUTPUT : 0);
        this.inputTanks = new FluidTankArray(machine.inputTankCapacity());
        this.outputTanks = new FluidTankArray(machine.outputTankCapacity());
    }

    private static IndustrialProcessMachine resolveMachine(BlockState state) {
        if (state.getBlock() instanceof IndustrialProcessMachineBlock block) {
            return block.machine();
        }
        return IndustrialProcessMachine.MACHINES.get(0);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IndustrialProcessMachineBlockEntity blockEntity) {
        blockEntity.machine = resolveMachine(state);
        int previousMonitorSignal = blockEntity.isAnalogMonitor()
                ? blockEntity.getMachineStatusSecondary() : -1;
        if (blockEntity.treeRecoveryTicks > 0) {
            blockEntity.treeRecoveryTicks--;
        }
        if (blockEntity.isPalmBiomassFurnace()) {
            blockEntity.tickPalmBiomassFurnace(level, pos, state);
            blockEntity.updateAnalogMonitorSignal(level, pos, state, previousMonitorSignal);
            return;
        }
        if (blockEntity.isPrimitiveKiln() && blockEntity.kilnBurnTime > 0) {
            blockEntity.kilnBurnTime--;
        }
        Optional<IndustrialProcessRecipe> recipe = blockEntity.findRecipe();
        blockEntity.integrationInputAvailable = recipe.isPresent()
                && recipe.get().matches(blockEntity.inputContainer(), level)
                && blockEntity.hasRequiredFluids(recipe.get());
        blockEntity.integrationOutputBlocked = blockEntity.integrationInputAvailable
                && !blockEntity.canAcceptRecipeOutputs(recipe.get());
        if (recipe.isEmpty() || !blockEntity.canRun(recipe.get())) {
            if (blockEntity.progress > 0 && blockEntity.isDomainInfuser()) {
                blockEntity.applyInfusionInterruptionLoss();
            }
            blockEntity.progress = 0;
            blockEntity.energyPerTick = 0;
            setChanged(level, pos, state);
            blockEntity.updateAnalogMonitorSignal(level, pos, state, previousMonitorSignal);
            return;
        }

        IndustrialProcessRecipe current = recipe.get();
        blockEntity.maxProgress = current.processingTime();
        blockEntity.energyPerTick = current.energyPerTick();
        if (blockEntity.energyPerTick > 0) {
            blockEntity.energyStorage.extractEnergyInternal(blockEntity.energyPerTick);
        }
        blockEntity.progress += blockEntity.catalystProgressGain();
        if (blockEntity.progress >= blockEntity.maxProgress) {
            blockEntity.complete(current);
            blockEntity.consumeCatalystCycle();
            blockEntity.progress = 0;
        }
        setChanged(level, pos, state);
        blockEntity.updateAnalogMonitorSignal(level, pos, state, previousMonitorSignal);
    }

    private void tickPalmBiomassFurnace(Level level, BlockPos pos, BlockState state) {
        maxProgress = PALM_BIOMASS_BURN_TICKS;
        energyPerTick = -PALM_BIOMASS_OUTPUT;
        if (kilnBurnTime <= 0 && !consumePalmBiomass()) {
            progress = 0;
            energyPerTick = 0;
            setChanged(level, pos, state);
            return;
        }
        if (energyStorage.getEnergyStored() <= energyStorage.getMaxEnergyStored() - PALM_BIOMASS_OUTPUT) {
            energyStorage.addEnergy(PALM_BIOMASS_OUTPUT);
            kilnBurnTime--;
            progress = PALM_BIOMASS_BURN_TICKS - kilnBurnTime;
        }
        setChanged(level, pos, state);
    }

    private boolean consumePalmBiomass() {
        for (int slot = INPUT_START; slot < INPUT_START + INPUT_COUNT; slot++) {
            ItemStack stack = itemHandler.getStackInSlot(slot);
            if (isPalmBiomass(stack)) {
                stack.shrink(1);
                kilnBurnTime = PALM_BIOMASS_BURN_TICKS;
                kilnMaxBurnTime = PALM_BIOMASS_BURN_TICKS;
                return true;
            }
        }
        return false;
    }

    private boolean isPalmBiomass(ItemStack stack) {
        return stack.is(ModItems.OIL_PALM_ITEMS.get("empty_palm_bunch").get())
                || stack.is(ModItems.OIL_PALM_ITEMS.get("palm_fiber").get())
                || stack.is(ModItems.OIL_PALM_ITEMS.get("palm_shell").get())
                || stack.is(ModItems.OIL_PALM_ITEMS.get("palm_kernel_expeller").get());
    }

    private Optional<IndustrialProcessRecipe> findRecipe() {
        if (level == null) {
            return Optional.empty();
        }
        SimpleContainer container = inputContainer();
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.INDUSTRIAL_PROCESS_TYPE).stream()
                .filter(recipe -> recipe.machine().equals(machine.id()))
                .filter(recipe -> recipe.matches(container, level))
                .filter(recipe -> hasRequiredFluids(recipe))
                .findFirst();
    }

    private boolean hasRequiredFluids(IndustrialProcessRecipe recipe) {
        return recipe.fluidInputs().stream()
                .allMatch(entry -> inputTanks.contains(entry.fluid(), entry.amount()));
    }

    private SimpleContainer inputContainer() {
        SimpleContainer container = new SimpleContainer(INPUT_COUNT);
        for (int slot = 0; slot < INPUT_COUNT; slot++) {
            container.setItem(slot, itemHandler.getStackInSlot(slot));
        }
        return container;
    }

    private boolean canRun(IndustrialProcessRecipe recipe) {
        if (isPalmPlantation() && !isPalmPlantationBiome()) {
            return false;
        }
        if (isTreePlantation() && !isTreePlantationBiome()) {
            return false;
        }
        if (recipe.energyPerTick() > 0 && energyStorage.getEnergyStored() < recipe.energyPerTick()) {
            return false;
        }
        for (IndustrialProcessRecipe.FluidEntry entry : recipe.fluidInputs()) {
            if (!inputTanks.contains(entry.fluid(), entry.amount())) {
                return false;
            }
        }
        return canAcceptRecipeOutputs(recipe)
                && (!isPrimitiveKiln() || kilnBurnTime > 0 || consumeKilnFuel());
    }

    private boolean canAcceptRecipeOutputs(IndustrialProcessRecipe recipe) {
        if (isPalmPlantation()) {
            int fruitCount = hasPalmPlantationFertilizer() ? 4 : 2;
            return canInsertAllOutputs(java.util.List.of(
                    new ItemStack(ModItems.OIL_PALM_ITEMS.get("oil_palm_fresh_fruit_bunch").get(), fruitCount),
                    new ItemStack(ModItems.OIL_PALM_ITEMS.get("palm_wood").get())))
                    && outputTanks.canFillAll(recipe.fluidResults());
        }
        return canInsertAllOutputs(recipe.itemResults()) && outputTanks.canFillAll(recipe.fluidResults());
    }

    private boolean isPalmPlantationBiome() {
        if (level == null) {
            return false;
        }
        String biomeId = level.getBiome(worldPosition).unwrapKey()
                .map(key -> key.location().toString())
                .orElse("");
        return biomeId.contains("jungle") || biomeId.contains("savanna");
    }

    private boolean isTreePlantationBiome() {
        if (level == null) {
            return false;
        }
        String biomeId = level.getBiome(worldPosition).unwrapKey()
                .map(key -> key.location().getPath())
                .orElse("");
        return switch (machine.id()) {
            case "pine_plantation" -> biomeId.contains("taiga") || biomeId.contains("snowy") || biomeId.contains("mountain");
            case "eucalyptus_plantation" -> biomeId.contains("forest") || biomeId.contains("jungle") || biomeId.contains("savanna");
            case "eucommia_plantation" -> !biomeId.contains("frozen") && !biomeId.contains("snowy")
                    && !biomeId.contains("desert") && !biomeId.contains("badlands");
            case "lacquer_tree_plantation" -> biomeId.contains("forest") || biomeId.contains("jungle")
                    || biomeId.contains("hill") || biomeId.contains("grove");
            default -> false;
        };
    }

    private boolean hasPalmPlantationFertilizer() {
        for (int slot = INPUT_START + 1; slot < INPUT_START + INPUT_COUNT; slot++) {
            if (itemHandler.getStackInSlot(slot).is(Items.BONE_MEAL)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPrimitiveKiln() {
        return PRIMITIVE_KILN_ID.equals(machine.id());
    }

    private boolean isPalmPlantation() {
        return PALM_PLANTATION_ID.equals(machine.id());
    }

    private boolean isPalmBiomassFurnace() {
        return PALM_BIOMASS_FURNACE_ID.equals(machine.id());
    }

    private boolean isWaterQualityMonitor() {
        return "water_quality_monitoring_station".equals(machine.id());
    }

    private boolean isPneumaticMeter() {
        return "compressed_air_flow_meter".equals(machine.id())
                || "compressed_air_dewpoint_meter".equals(machine.id());
    }

    private boolean isAnalogMonitor() {
        return isWaterQualityMonitor() || isPneumaticMeter();
    }

    private void updateAnalogMonitorSignal(Level level, BlockPos pos, BlockState state, int previousSignal) {
        if (previousSignal >= 0 && previousSignal != getMachineStatusSecondary()) {
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }

    private boolean isTreePlantation() {
        return TREE_PLANTATION_IDS.contains(machine.id());
    }

    private boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0;
    }

    private boolean consumeKilnFuel() {
        ItemStack fuel = itemHandler.getStackInSlot(KILN_FUEL_SLOT);
        int burnTime = ForgeHooks.getBurnTime(fuel, RecipeType.SMELTING);
        if (burnTime <= 0) {
            return false;
        }
        kilnBurnTime = burnTime;
        kilnMaxBurnTime = burnTime;
        fuel.shrink(1);
        return true;
    }

    private boolean canInsertOutput(ItemStack result) {
        for (int slot = OUTPUT_START; slot < OUTPUT_START + OUTPUT_COUNT; slot++) {
            ItemStack existing = itemHandler.getStackInSlot(slot);
            if (existing.isEmpty()) {
                return result.getCount() <= result.getMaxStackSize();
            }
            if (ItemStack.isSameItemSameTags(existing, result)
                    && existing.getCount() + result.getCount() <= existing.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    private boolean canInsertAllOutputs(java.util.List<ItemStack> results) {
        ItemStack[] simulated = new ItemStack[OUTPUT_COUNT];
        for (int index = 0; index < OUTPUT_COUNT; index++) {
            simulated[index] = itemHandler.getStackInSlot(OUTPUT_START + index).copy();
        }
        for (ItemStack result : results) {
            ItemStack remaining = result.copy();
            for (ItemStack stack : simulated) {
                if (!stack.isEmpty() && ItemStack.isSameItemSameTags(stack, remaining)) {
                    int moved = Math.min(remaining.getCount(), stack.getMaxStackSize() - stack.getCount());
                    stack.grow(moved);
                    remaining.shrink(moved);
                }
            }
            for (int index = 0; index < simulated.length && !remaining.isEmpty(); index++) {
                if (simulated[index].isEmpty()) {
                    int moved = Math.min(remaining.getCount(), remaining.getMaxStackSize());
                    simulated[index] = remaining.copyWithCount(moved);
                    remaining.shrink(moved);
                }
            }
            if (!remaining.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void complete(IndustrialProcessRecipe recipe) {
        if (isPalmPlantation()) {
            completePalmPlantation();
            return;
        }
        if (isTreePlantation()) {
            completeTreePlantation(recipe);
            return;
        }
        consumeInputs(recipe);
        recipe.fluidInputs().forEach(entry -> inputTanks.drain(entry.fluid(), entry.amount(), IFluidHandler.FluidAction.EXECUTE));
        recipe.itemResults().forEach(result -> insertOutput(decorateItemResult(result)));
        recipe.fluidResults().forEach(entry -> outputTanks.fill(
                decorateFluidResult(new FluidStack(entry.fluid(), entry.amount())),
                IFluidHandler.FluidAction.EXECUTE));
    }

    private void completePalmPlantation() {
        int fruitCount = hasPalmPlantationFertilizer() ? 4 : 2;
        if (fruitCount > 2) {
            for (int slot = INPUT_START + 1; slot < INPUT_START + INPUT_COUNT; slot++) {
                ItemStack stack = itemHandler.getStackInSlot(slot);
                if (stack.is(Items.BONE_MEAL)) {
                    stack.shrink(1);
                    break;
                }
            }
        }
        insertOutput(new ItemStack(ModItems.OIL_PALM_ITEMS.get("oil_palm_fresh_fruit_bunch").get(), fruitCount));
        insertOutput(new ItemStack(ModItems.OIL_PALM_ITEMS.get("palm_wood").get()));
    }

    private void completeTreePlantation(IndustrialProcessRecipe recipe) {
        // Saplings stay planted in the plantation; each full cycle yields a new harvest.
        recipe.itemResults().forEach(this::insertOutput);
        recipe.fluidResults().forEach(entry ->
                outputTanks.fill(new FluidStack(entry.fluid(), entry.amount()), IFluidHandler.FluidAction.EXECUTE));
        treeMature = true;
    }

    /**
     * Called by the dedicated pine, Eucommia, and lacquer tools. The resource is deposited into
     * the normal output side so hoppers, pipes, and the existing screen stay authoritative.
     */
    public boolean harvestTreeResource(String expectedPlantationId, @Nullable net.minecraft.world.level.material.Fluid fluid,
                                       ItemStack item, int amount, int recovery, @Nullable Player player) {
        if (level == null || level.isClientSide || !machine.id().equals(expectedPlantationId)
                || !isTreePlantationBiome() || !treeMature || treeRecoveryTicks > 0) {
            return false;
        }
        if (fluid != null) {
            int filled = outputTanks.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
            if (filled != amount) {
                return false;
            }
        } else if (!item.isEmpty()) {
            if (!canInsertAllOutputs(java.util.List.of(item))) {
                return false;
            }
            insertOutput(item);
        } else {
            return false;
        }
        treeRecoveryTicks = Math.max(1, recovery);
        setChanged();
        if (player != null) {
            player.displayClientMessage(Component.translatable("message.ultratech.tree_plantation.harvested", amount), true);
        }
        return true;
    }

    private void consumeInputs(IndustrialProcessRecipe recipe) {
        for (IndustrialProcessRecipe.CountedIngredient ingredient : recipe.countedIngredients()) {
            int remaining = ingredient.count();
            for (int slot = INPUT_START; slot < INPUT_START + INPUT_COUNT && remaining > 0; slot++) {
                ItemStack stack = itemHandler.getStackInSlot(slot);
                if (ingredient.ingredient().test(stack)) {
                    int consume = Math.min(remaining, stack.getCount());
                    stack.shrink(consume);
                    remaining -= consume;
                }
            }
        }
    }

    private void insertOutput(ItemStack result) {
        ItemStack remaining = result.copy();
        for (int slot = OUTPUT_START; slot < OUTPUT_START + OUTPUT_COUNT && !remaining.isEmpty(); slot++) {
            ItemStack existing = itemHandler.getStackInSlot(slot);
            if (existing.isEmpty()) {
                itemHandler.setStackInSlot(slot, remaining.copy());
                remaining = ItemStack.EMPTY;
            } else if (ItemStack.isSameItemSameTags(existing, remaining)) {
                int move = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
                existing.grow(move);
                remaining.shrink(move);
            }
        }
    }

    /**
     * Domain infusers reserve eight substrate units per batch. On an active
     * interruption, exactly one locked unit (12.5%) is converted to a visible
     * recovery fragment; startup failures never reach this path.
     */
    private boolean isDomainInfuser() {
        return switch (machine.id()) {
            case "botanic_metallurgical_infuser", "hematic_polymer_infuser", "draconic_mineralizer" -> true;
            default -> false;
        };
    }

    private void applyInfusionInterruptionLoss() {
        for (int slot = INPUT_START; slot < INPUT_START + INPUT_COUNT; slot++) {
            ItemStack stack = itemHandler.getStackInSlot(slot);
            if (stack.is(ModItems.INFUSION_SUBSTRATE.get()) && stack.getCount() >= 1) {
                stack.shrink(1);
                insertOutput(new ItemStack(ModItems.INFUSION_FAILURE_FRAGMENT.get()));
                return;
            }
        }
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getData() {
        return data;
    }

    public IndustrialProcessMachine getMachine() {
        return machine;
    }

    /**
     * Extra values reserved for specialized process-machine menus. The base
     * implementation deliberately stays neutral so existing machines retain
     * their current menu protocol.
     */
    protected int getMachineStatusPrimary() {
        if (machine.module() == IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT) {
            return waterQualityGrade().ordinal();
        }
        if (machine.module() == IndustrialProcessModule.INDUSTRIAL_CATALYSIS) {
            return catalystQuality();
        }
        if (machine.module() == IndustrialProcessModule.COMPRESSED_AIR_SYSTEM) {
            return pneumaticPrimaryMetric();
        }
        return 0;
    }

    protected int getMachineStatusSecondary() {
        if (machine.module() == IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT) {
            if ("water_quality_monitoring_station".equals(machine.id())) {
                return outputTanks.totalAmount() > 0 ? 15 : 0;
            }
            return outputTanks.totalAmount() > 0 ? 100 : isProcessing() ? 92 : 0;
        }
        if (machine.module() == IndustrialProcessModule.INDUSTRIAL_CATALYSIS) {
            return catalystCycles();
        }
        if (machine.module() == IndustrialProcessModule.COMPRESSED_AIR_SYSTEM) {
            return pneumaticSecondaryMetric();
        }
        return 0;
    }

    private int pneumaticPrimaryMetric() {
        return switch (machine.id()) {
            case "piston_air_compressor" -> 1_200;
            case "centrifugal_air_compressor" -> 900;
            case "screw_air_compressor", "pneumatic_air_receiver", "compressed_air_distributor" -> 800;
            case "compressed_air_flow_meter" -> isProcessing() ? 1_000 : 0;
            case "compressed_air_dewpoint_meter" -> pneumaticDewPoint();
            case "desiccant_air_dryer" -> -40;
            case "refrigerated_air_dryer" -> 6;
            case "pneumatic_precision_filter" -> 10;
            default -> 760;
        };
    }

    private int pneumaticSecondaryMetric() {
        if ("compressed_air_flow_meter".equals(machine.id())) {
            return isProcessing() ? 15 : 0;
        }
        if ("compressed_air_dewpoint_meter".equals(machine.id())) {
            return pneumaticDewPoint() > -20 ? 15 : 0;
        }
        if (machine.id().equals("desiccant_air_dryer")) {
            return 100;
        }
        if (machine.id().equals("refrigerated_air_dryer")) {
            return 92;
        }
        return outputTanks.totalAmount() > 0 ? 100 : isProcessing() ? 88 : 0;
    }

    private int pneumaticDewPoint() {
        if (inputTanks.contains(ModFluids.FLUID_SETS.get("pneumatic_adsorption_dry_air").source.get(), 1)
                || inputTanks.contains(ModFluids.FLUID_SETS.get("pneumatic_clean_air").source.get(), 1)) {
            return -40;
        }
        if (inputTanks.contains(ModFluids.FLUID_SETS.get("pneumatic_refrigerated_dry_air").source.get(), 1)) {
            return 6;
        }
        return 24;
    }

    private ItemStack decorateItemResult(ItemStack result) {
        ItemStack decorated = result.copy();
        if (machine.module() != IndustrialProcessModule.INDUSTRIAL_CATALYSIS) {
            return decorated;
        }
        String path = BuiltInRegistries.ITEM.getKey(decorated.getItem()).getPath();
        if (path.contains("catalyst") || path.contains("zeolite") || path.contains("immobilized_enzyme")) {
            decorated.getOrCreateTag().putInt("UltraTechCatalystQuality", catalystQuality());
            decorated.getOrCreateTag().putInt("UltraTechCatalystCycles", catalystCycles());
        }
        return decorated;
    }

    private FluidStack decorateFluidResult(FluidStack result) {
        FluidStack decorated = result.copy();
        if (machine.module() == IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT) {
            decorated.getOrCreateTag().putString("UltraTechWaterQuality", waterQualityGrade().id());
            decorated.getOrCreateTag().putInt("UltraTechWaterQualityTier", waterQualityGrade().ordinal());
        }
        return decorated;
    }

    private WaterQualityGrade waterQualityGrade() {
        return switch (machine.id()) {
            case "industrial_water_intake_station", "water_coagulation_reactor", "water_sedimentation_basin" ->
                    WaterQualityGrade.INDUSTRIAL_RAW;
            case "multimedia_water_filter", "activated_carbon_water_filter", "wastewater_collection_basin",
                    "wastewater_ph_neutralization_tank", "dissolved_air_flotation_unit", "biological_wastewater_reactor",
                    "secondary_clarifier", "advanced_oxidation_system", "water_reclamation_system",
                    "sludge_dewatering_machine", "circulating_cooling_water_system" -> WaterQualityGrade.COOLING;
            case "water_softener", "boiler_deaerator" -> WaterQualityGrade.BOILER_FEED;
            case "ultrafiltration_system", "reverse_osmosis_system", "mixed_bed_ion_exchanger" ->
                    WaterQualityGrade.PROCESS_PURE;
            case "electrodeionization_system" -> WaterQualityGrade.HIGH_PURITY;
            case "terminal_ultrafilter", "water_quality_monitoring_station" -> WaterQualityGrade.ULTRAPURE;
            default -> WaterQualityGrade.INDUSTRIAL_RAW;
        };
    }

    private int catalystQuality() {
        return switch (machine.id()) {
            case "catalyst_carrier_forming_machine" -> 45;
            case "carrier_dryer" -> 55;
            case "carrier_calcination_furnace" -> 70;
            case "active_component_impregnation_machine" -> 78;
            case "catalyst_dryer" -> 82;
            case "catalyst_calcination_activation_furnace" -> 95;
            case "catalyst_reduction_activator" -> 100;
            case "catalyst_regeneration_furnace" -> 82;
            case "catalyst_acid_regeneration_tank" -> 76;
            case "molecular_sieve_synthesis_reactor" -> 88;
            case "molecular_sieve_ion_exchange_tank" -> 93;
            case "catalyst_coating_machine" -> 90;
            case "photocatalyst_preparation_system" -> 92;
            case "immobilized_enzyme_preparation_system" -> 86;
            case "precious_metal_catalyst_recovery_system" -> 30;
            default -> 80;
        };
    }

    private int catalystCycles() {
        return switch (machine.id()) {
            case "catalyst_regeneration_furnace" -> 12;
            case "catalyst_acid_regeneration_tank" -> 8;
            case "precious_metal_catalyst_recovery_system" -> 0;
            case "catalyst_evaluation_test_bench" -> 20;
            default -> 20;
        };
    }

    private int catalystProgressGain() {
        if (!acceptsCatalystBoost()) {
            return 1;
        }
        ItemStack catalyst = reusableCatalyst();
        if (catalyst.isEmpty()) {
            return 1;
        }
        int quality = catalyst.getTag().getInt("UltraTechCatalystQuality");
        return 1 + Math.max(1, Math.min(2, (quality + 49) / 50));
    }

    private void consumeCatalystCycle() {
        if (!acceptsCatalystBoost()) {
            return;
        }
        for (int slot = INPUT_START; slot < INPUT_START + INPUT_COUNT; slot++) {
            ItemStack stack = itemHandler.getStackInSlot(slot);
            if (!isReusableCatalyst(stack)) {
                continue;
            }
            int cycles = stack.getTag().getInt("UltraTechCatalystCycles") - 1;
            if (cycles > 0) {
                stack.getOrCreateTag().putInt("UltraTechCatalystCycles", cycles);
            } else {
                itemHandler.setStackInSlot(slot,
                        new ItemStack(ModItems.INDUSTRIAL_CATALYSIS_ITEMS.get("spent_catalyst").get()));
            }
            return;
        }
    }

    private ItemStack reusableCatalyst() {
        for (int slot = INPUT_START; slot < INPUT_START + INPUT_COUNT; slot++) {
            ItemStack stack = itemHandler.getStackInSlot(slot);
            if (isReusableCatalyst(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isReusableCatalyst(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag()
                && stack.getTag().contains("UltraTechCatalystQuality", Tag.TAG_INT)
                && stack.getTag().getInt("UltraTechCatalystCycles") > 0;
    }

    private boolean acceptsCatalystBoost() {
        return switch (machine.module()) {
            case SORGHUM_BIOPLASTIC, OIL_PALM, PINE_TREE, EUCALYPTUS_TREE, EUCOMMIA_TREE, LACQUER_TREE,
                    CASTOR, JOJOBA, CHLOR_ALKALI, ELECTROCHEMISTRY, NANOMATERIALS, BIOCHEMISTRY,
                    INDUSTRIAL_WATER_TREATMENT, INDUSTRIAL_CATALYSIS, PLASTIC_PROCESSING,
                    RUBBER_PROCESSING, PETROLEUM -> true;
            default -> false;
        };
    }

    protected boolean isProcessing() {
        return progress > 0 && energyPerTick > 0;
    }

    protected int evaporateOutputFluids(int millibucketsPerTank) {
        return outputTanks.evaporate(millibucketsPerTank);
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    itemHandler.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(machine.containerKey());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new IndustrialProcessMachineMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItems = LazyOptional.of(() -> itemHandler);
        lazyEnergy = LazyOptional.of(() -> energyStorage);
        lazyInputFluid = LazyOptional.of(() -> inputTanks);
        lazyOutputFluid = LazyOptional.of(() -> outputTanks);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItems.invalidate();
        lazyEnergy.invalidate();
        lazyInputFluid.invalidate();
        lazyOutputFluid.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItems.cast();
        }
        if (capability == ForgeCapabilities.ENERGY && machine.energyCapacity() > 0) {
            return lazyEnergy.cast();
        }
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return side == Direction.DOWN ? lazyOutputFluid.cast() : lazyInputFluid.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("machine", machine.id());
        tag.put("inventory", itemHandler.serializeNBT());
        tag.put("input_fluids", inputTanks.serializeNBT());
        tag.put("output_fluids", outputTanks.serializeNBT());
        tag.putInt("energy", energyStorage.getEnergyStored());
        tag.putInt("progress", progress);
        tag.putInt("max_progress", maxProgress);
        tag.putInt("kiln_burn_time", kilnBurnTime);
        tag.putInt("kiln_max_burn_time", kilnMaxBurnTime);
        tag.putBoolean("tree_mature", treeMature);
        tag.putInt("tree_recovery_ticks", treeRecoveryTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        machine = IndustrialProcessMachine.byId(tag.getString("machine"));
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        if (tag.contains("input_fluids", Tag.TAG_LIST)) {
            inputTanks.deserializeNBT(tag.getList("input_fluids", Tag.TAG_COMPOUND));
            outputTanks.deserializeNBT(tag.getList("output_fluids", Tag.TAG_COMPOUND));
        } else {
            inputTanks.readLegacy(tag.getCompound("input_fluid"));
            outputTanks.readLegacy(tag.getCompound("output_fluid"));
        }
        energyStorage.setEnergy(tag.getInt("energy"));
        progress = tag.getInt("progress");
        maxProgress = tag.contains("max_progress") ? tag.getInt("max_progress") : machine.processTicks();
        kilnBurnTime = tag.getInt("kiln_burn_time");
        kilnMaxBurnTime = tag.getInt("kiln_max_burn_time");
        treeMature = tag.getBoolean("tree_mature");
        treeRecoveryTicks = tag.getInt("tree_recovery_ticks");
    }

    private static class MachineEnergyStorage extends EnergyStorage {
        MachineEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }

        void setEnergy(int value) {
            this.energy = Math.max(0, Math.min(capacity, value));
        }

        void extractEnergyInternal(int amount) {
            energy = Math.max(0, energy - Math.max(0, amount));
        }

        void addEnergy(int amount) {
            energy = Math.min(capacity, energy + Math.max(0, amount));
        }
    }

    private static class FluidTankArray implements IFluidHandler {
        private static final int TANK_COUNT = 3;
        private final FluidTank[] tanks;

        FluidTankArray(int capacity) {
            if (capacity <= 0) {
                tanks = new FluidTank[0];
                return;
            }
            tanks = new FluidTank[TANK_COUNT];
            for (int index = 0; index < TANK_COUNT; index++) {
                tanks[index] = new FluidTank(capacity);
            }
        }

        int totalAmount() {
            int total = 0;
            for (FluidTank tank : tanks) {
                total += tank.getFluidAmount();
            }
            return total;
        }

        int totalCapacity() {
            int total = 0;
            for (FluidTank tank : tanks) {
                total += tank.getCapacity();
            }
            return total;
        }

        boolean contains(net.minecraft.world.level.material.Fluid fluid, int amount) {
            int found = 0;
            for (FluidTank tank : tanks) {
                FluidStack stored = tank.getFluid();
                if (!stored.isEmpty() && stored.getFluid().isSame(fluid)) {
                    found += stored.getAmount();
                }
            }
            return found >= amount;
        }

        boolean canFillAll(java.util.List<IndustrialProcessRecipe.FluidEntry> entries) {
            FluidStack[] simulated = new FluidStack[tanks.length];
            for (int index = 0; index < tanks.length; index++) {
                simulated[index] = tanks[index].getFluid().copy();
            }
            for (IndustrialProcessRecipe.FluidEntry entry : entries) {
                int remaining = entry.amount();
                for (int index = 0; index < simulated.length && remaining > 0; index++) {
                    FluidStack stored = simulated[index];
                    if (!stored.isEmpty() && stored.getFluid().isSame(entry.fluid())) {
                        int room = tanks[index].getCapacity() - stored.getAmount();
                        int inserted = Math.min(room, remaining);
                        stored.grow(inserted);
                        remaining -= inserted;
                    }
                }
                for (int index = 0; index < simulated.length && remaining > 0; index++) {
                    if (simulated[index].isEmpty()) {
                        int inserted = Math.min(tanks[index].getCapacity(), remaining);
                        simulated[index] = new FluidStack(entry.fluid(), inserted);
                        remaining -= inserted;
                    }
                }
                if (remaining > 0) {
                    return false;
                }
            }
            return true;
        }

        FluidStack drain(net.minecraft.world.level.material.Fluid fluid, int amount, FluidAction action) {
            int remaining = amount;
            FluidStack drained = FluidStack.EMPTY;
            for (FluidTank tank : tanks) {
                FluidStack stored = tank.getFluid();
                if (!stored.isEmpty() && stored.getFluid().isSame(fluid) && remaining > 0) {
                    FluidStack result = tank.drain(new FluidStack(fluid, remaining), action);
                    if (!result.isEmpty()) {
                        if (drained.isEmpty()) {
                            drained = result.copy();
                        } else {
                            drained.grow(result.getAmount());
                        }
                        remaining -= result.getAmount();
                    }
                }
            }
            return drained;
        }

        int evaporate(int millibucketsPerTank) {
            int evaporated = 0;
            for (FluidTank tank : tanks) {
                if (!tank.getFluid().isEmpty()) {
                    evaporated += tank.drain(millibucketsPerTank, FluidAction.EXECUTE).getAmount();
                }
            }
            return evaporated;
        }

        ListTag serializeNBT() {
            ListTag tag = new ListTag();
            for (FluidTank tank : tanks) {
                tag.add(tank.writeToNBT(new CompoundTag()));
            }
            return tag;
        }

        void deserializeNBT(ListTag tag) {
            for (int index = 0; index < tanks.length && index < tag.size(); index++) {
                tanks[index].readFromNBT(tag.getCompound(index));
            }
        }

        void readLegacy(CompoundTag tag) {
            if (tanks.length > 0) {
                tanks[0].readFromNBT(tag);
            }
        }

        @Override
        public int getTanks() {
            return tanks.length;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tanks[tank].getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tanks[tank].getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tanks[tank].isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }
            int remaining = resource.getAmount();
            for (FluidTank tank : tanks) {
                FluidStack stored = tank.getFluid();
                if (!stored.isEmpty() && stored.isFluidEqual(resource)) {
                    remaining -= tank.fill(new FluidStack(resource, remaining), action);
                    if (remaining <= 0) {
                        return resource.getAmount();
                    }
                }
            }
            for (FluidTank tank : tanks) {
                if (tank.getFluid().isEmpty()) {
                    remaining -= tank.fill(new FluidStack(resource, remaining), action);
                    if (remaining <= 0) {
                        return resource.getAmount();
                    }
                }
            }
            return resource.getAmount() - remaining;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return FluidStack.EMPTY;
            }
            return drain(resource.getFluid(), resource.getAmount(), action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : tanks) {
                if (!tank.getFluid().isEmpty()) {
                    return tank.drain(maxDrain, action);
                }
            }
            return FluidStack.EMPTY;
        }
    }
}
