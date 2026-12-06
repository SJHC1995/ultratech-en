package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.RealtimeStrainOutput;
import com.halfsword.ultratech.block.ConceptMachineBlock;
import com.halfsword.ultratech.menu.ConceptMachineMenu;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.scifi.ConceptMachineKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Runtime for the independent science-fiction machines. The implementations
 * intentionally keep their local structures and item buffers self-contained,
 * rather than routing through the terminal-scale megastructure controller.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class ConceptMachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_PRIMARY = 0;
    public static final int INPUT_SECONDARY = 1;
    public static final int OUTPUT_PRIMARY = 2;
    public static final int OUTPUT_SECONDARY = 3;
    private static final int ENERGY_CAPACITY = 200_000_000;
    private static final int TANK_CAPACITY = 64_000;
    private static final int STRUCTURE_CHECK_INTERVAL = 20;
    private static final int LAMINAR_RELEASE_TICKS = 100;
    private static final int LAMINAR_COOLDOWN_TICKS = 200;
    private static final int COSMIC_COOLDOWN_TICKS = 6_000;

    private final ConceptMachineKind kind;
    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < OUTPUT_PRIMARY && acceptsInput(slot, stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            markUpdated();
        }
    };
    private final ManagedEnergyStorage energy = new ManagedEnergyStorage(ENERGY_CAPACITY, 25_000_000, 25_000_000);
    private final FluidTank inputFluid = new FluidTank(TANK_CAPACITY, this::acceptsFluid) {
        @Override
        protected void onContentsChanged() {
            markUpdated();
        }
    };
    private final FluidTank outputFluid = new FluidTank(TANK_CAPACITY, this::acceptsOutputFluid) {
        @Override
        protected void onContentsChanged() {
            markUpdated();
        }
    };
    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public FluidStack getFluidInTank(int tank) { return tank == 0 ? inputFluid.getFluid() : outputFluid.getFluid(); }
        @Override public int getTankCapacity(int tank) { return tank == 0 ? inputFluid.getCapacity() : outputFluid.getCapacity(); }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return tank == 0 && acceptsFluid(stack); }
        @Override public int fill(FluidStack resource, FluidAction action) { return inputFluid.fill(resource, action); }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return outputFluid.drain(resource, action); }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return outputFluid.drain(maxDrain, action); }
    };
    private final RealtimeStrainOutput strainOutput = new RealtimeStrainOutput();
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> strainCapability = LazyOptional.empty();

    private int progress;
    private int status;
    private int structureCheckCooldown;
    private boolean structureReady;
    private int selectedVariant;
    private int dailyUses;
    private long dailyUseDay = -1;
    private int cooldown;
    private int laminarPhase;
    private int metric;
    private int outputRate;
    private long cumulativeOutput;
    private boolean cosmicFluidConsumed;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress();
                case 2 -> energy.getEnergyStored();
                case 3 -> energy.getMaxEnergyStored();
                case 4 -> inputFluid.getFluidAmount();
                case 5 -> inputFluid.getCapacity();
                case 6 -> outputFluid.getFluidAmount();
                case 7 -> outputFluid.getCapacity();
                case 8 -> kind.ordinal();
                case 9 -> status;
                case 10 -> structureReady ? 1 : 0;
                case 11 -> metric;
                case 12 -> selectedVariant;
                case 13 -> kind == ConceptMachineKind.DELAYED_CHOICE_SELECTOR ? 3 - dailyUses : cooldown;
                case 14 -> outputRate;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 15;
        }
    };

    public ConceptMachineBlockEntity(BlockPos pos, BlockState state, ConceptMachineKind kind) {
        super(ModBlockEntities.CONCEPT_MACHINE.get(), pos, state);
        this.kind = kind;
        this.structureReady = !kind.needsStructure();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ConceptMachineBlockEntity machine) {
        machine.tickServer();
    }

    private void tickServer() {
        if (++structureCheckCooldown >= STRUCTURE_CHECK_INTERVAL) {
            structureCheckCooldown = 0;
            structureReady = validateStructure();
        }
        outputRate = 0;
        if (!structureReady) {
            status = 1;
            progress = 0;
            markUpdated();
            return;
        }
        switch (kind) {
            case PASCAL_ENGINE -> tickPascalEngine();
            case BOSON_CONDENSER -> tickBosonCondenser();
            case ENTROPY_REDUCER -> tickEntropyReducer();
            case AXION_CONVERTER -> tickAxionConverter();
            case LAMINAR_SPACETIME_COMPRESSOR -> tickLaminarCompressor();
            case DELAYED_CHOICE_SELECTOR -> tickDelayedChoiceSelector();
            case FOUR_DIMENSIONAL_CUTTER -> tickFourDimensionalCutter();
            case SHADOW_MATTER_SYNTHESIZER -> tickShadowMatterSynthesizer();
            case FERMION_RECOMBINER -> tickFermionRecombiner();
            case OBSERVER_CORE -> tickObserverCore();
            case COSMIC_BENCHMARK_RESETTER -> tickCosmicBenchmarkResetter();
        }
        markUpdated();
    }

    private void tickPascalEngine() {
        if (!hasFluid("vacuum_energy_liquid", 50)) {
            status = 3;
            strainOutput.setOutputMilliSu(0);
            return;
        }
        inputFluid.drain(50, IFluidHandler.FluidAction.EXECUTE);
        outputRate = 10_000_000;
        metric = inputFluid.getFluidAmount();
        cumulativeOutput += 10_000;
        strainOutput.setOutputMilliSu(outputRate);
        RealtimeStrainOutputHelper.push(level, worldPosition, outputRate);
        status = 0;
    }

    private void tickBosonCondenser() {
        int temperature = hasFluid("liquid_helium", 200) && hasEnergy(50_000)
                ? Math.max(1, 50 - progress / 15) : Math.min(293_000, 50 + (600 - progress) * 300);
        metric = temperature;
        if (!hasOutputSpace(new ItemStack(conceptItem("bose_einstein_condensate")))) {
            status = 5;
            return;
        }
        if (!hasFluid("liquid_helium", 200)) {
            status = 3;
            return;
        }
        if (!hasEnergy(50_000)) {
            status = 2;
            return;
        }
        consumeEnergy(50_000);
        inputFluid.drain(200, IFluidHandler.FluidAction.EXECUTE);
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            insertOutput(new ItemStack(conceptItem("bose_einstein_condensate")));
            progress = 0;
        }
    }

    private void tickEntropyReducer() {
        ItemStack input = inventory.getStackInSlot(INPUT_PRIMARY);
        if (!isEntropyInput(input)) {
            status = 4;
            return;
        }
        if (!hasOutputSpace(new ItemStack(conceptItem("high_purity_single_crystal")))) {
            status = 5;
            return;
        }
        if (!hasFluid("liquid_nitrogen", 50)) {
            status = 3;
            return;
        }
        if (!hasEnergy(300_000)) {
            status = 2;
            return;
        }
        consumeEnergy(300_000);
        inputFluid.drain(50, IFluidHandler.FluidAction.EXECUTE);
        metric = 100;
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            ItemStack crystal = new ItemStack(conceptItem("high_purity_single_crystal"));
            crystal.getOrCreateTag().putString("source", itemId(input.getItem()));
            input.shrink(1);
            insertOutput(crystal);
            progress = 0;
        }
    }

    private void tickAxionConverter() {
        if (worldPosition.getY() <= 200) {
            status = 6;
            metric = 0;
            return;
        }
        if (!hasEnergy(100_000)) {
            status = 2;
            return;
        }
        if (outputFluid.getFluidAmount() > outputFluid.getCapacity() - 20) {
            status = 5;
            return;
        }
        double altitude = Mth.clamp((worldPosition.getY() - 200) / 120.0D, 0.0D, 1.0D);
        double rotation = (Math.sin((level.getGameTime() % 24_000L) * Math.PI * 2.0D / 24_000.0D) + 1.0D) * 0.5D;
        metric = (int) Math.round((0.35D + 0.65D * rotation) * 100.0D);
        outputRate = 30_000 + (int) Math.round(270_000.0D * altitude * (0.35D + 0.65D * rotation));
        consumeEnergy(100_000);
        outputFluid.fill(new FluidStack(ModFluids.FLUID_SETS.get("dark_matter_energy").source.get(), 20),
                IFluidHandler.FluidAction.EXECUTE);
        energy.receiveEnergy(outputRate, false);
        cumulativeOutput += outputRate;
        status = 0;
    }

    private void tickLaminarCompressor() {
        metric = laminarPhase;
        if (laminarPhase == 2) {
            cooldown = Math.max(0, cooldown - 1);
            status = 7;
            if (cooldown == 0) {
                laminarPhase = 0;
                progress = 0;
            }
            return;
        }
        if (!hasCoolant()) {
            status = 3;
            return;
        }
        int fluidCost = 20;
        if (laminarPhase == 0) {
            if (!hasEnergy(200_000)) {
                status = 2;
                return;
            }
            consumeEnergy(200_000);
            inputFluid.drain(fluidCost, IFluidHandler.FluidAction.EXECUTE);
            progress++;
            status = 0;
            if (progress >= kind.processTicks()) {
                laminarPhase = 1;
                progress = 0;
            }
            return;
        }
        inputFluid.drain(fluidCost, IFluidHandler.FluidAction.EXECUTE);
        energy.receiveEnergy(8_000_000, false);
        outputRate = 8_000_000;
        cumulativeOutput += outputRate;
        progress++;
        status = 0;
        if (progress >= LAMINAR_RELEASE_TICKS) {
            laminarPhase = 2;
            cooldown = LAMINAR_COOLDOWN_TICKS;
            progress = 0;
        }
    }

    private void tickDelayedChoiceSelector() {
        long day = level.getGameTime() / 24_000L;
        if (day != dailyUseDay) {
            dailyUseDay = day;
            dailyUses = 0;
        }
        metric = 3 - dailyUses;
        if (dailyUses >= 3) {
            status = 8;
            return;
        }
        ItemStack input = inventory.getStackInSlot(INPUT_PRIMARY);
        ItemStack output = new ItemStack(delayedChoiceOutput());
        if (input.isEmpty()) {
            status = 4;
            return;
        }
        if (!hasOutputSpace(output)) {
            status = 5;
            return;
        }
        if (!hasEnergy(500_000)) {
            status = 2;
            return;
        }
        consumeEnergy(500_000);
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            input.shrink(1);
            insertOutput(output);
            dailyUses++;
            progress = 0;
        }
    }

    private void tickFourDimensionalCutter() {
        ItemStack input = inventory.getStackInSlot(INPUT_PRIMARY);
        if (!isMetalIngot(input)) {
            status = 4;
            return;
        }
        if (!hasOutputSpace(new ItemStack(conceptItem("time_displaced_material")))) {
            status = 5;
            return;
        }
        if (!hasEnergy(400_000)) {
            status = 2;
            return;
        }
        consumeEnergy(400_000);
        progress++;
        metric = progress - 150;
        status = 0;
        if (progress >= kind.processTicks()) {
            ItemStack output = new ItemStack(conceptItem("time_displaced_material"));
            String[] properties = {"durability_20", "conductivity_30", "lightweight", "phase_hardened"};
            int property = RandomSource.create(level.getGameTime() ^ worldPosition.asLong()).nextInt(properties.length);
            output.getOrCreateTag().putString("source", itemId(input.getItem()));
            output.getOrCreateTag().putString("temporal_property", properties[property]);
            output.getOrCreateTag().putInt("offset", metric);
            input.shrink(1);
            insertOutput(output);
            progress = 0;
        }
    }

    private void tickShadowMatterSynthesizer() {
        ItemStack input = inventory.getStackInSlot(INPUT_PRIMARY);
        if (!isMetalIngot(input)) {
            status = 4;
            return;
        }
        if (!hasOutputSpace(new ItemStack(conceptItem("shadow_matter_ingot")))) {
            status = 5;
            return;
        }
        if (!hasEnergy(600_000)) {
            status = 2;
            return;
        }
        consumeEnergy(600_000);
        progress++;
        metric = Math.min(100, 65 + progress * 35 / kind.processTicks());
        status = 0;
        if (progress >= kind.processTicks()) {
            input.shrink(1);
            insertOutput(new ItemStack(conceptItem("shadow_matter_ingot")));
            progress = 0;
        }
    }

    private void tickFermionRecombiner() {
        ItemStack input = inventory.getStackInSlot(INPUT_PRIMARY);
        if (!isNonMetalInput(input)) {
            status = 4;
            return;
        }
        if (!hasOutputSpace(new ItemStack(conceptItem("bosonized_material")))) {
            status = 5;
            return;
        }
        if (!hasEnergy(500_000)) {
            status = 2;
            return;
        }
        consumeEnergy(500_000);
        progress++;
        metric = progress * 100 / kind.processTicks();
        status = 0;
        if (progress >= kind.processTicks()) {
            ItemStack output = new ItemStack(conceptItem("bosonized_material"));
            output.getOrCreateTag().putString("source", itemId(input.getItem()));
            output.getOrCreateTag().putString("predicted_property", predictedBosonProperty(input));
            input.shrink(1);
            insertOutput(output);
            progress = 0;
        }
    }

    private void tickObserverCore() {
        if (hasObserverInterference()) {
            status = 9;
            metric = 0;
            return;
        }
        outputRate = 50_000;
        energy.receiveEnergy(outputRate, false);
        cumulativeOutput += outputRate;
        metric = 1;
        status = 0;
    }

    private void tickCosmicBenchmarkResetter() {
        metric = cooldown;
        if (cooldown > 0) {
            cooldown--;
            status = 7;
            return;
        }
        Item cosmicString = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get();
        Item monopole = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("magnetic_monopole").get();
        if (countInput(cosmicString) < 4 || countInput(monopole) < 2) {
            status = 4;
            cosmicFluidConsumed = false;
            return;
        }
        if (!cosmicFluidConsumed) {
            if (!hasFluid("vacuum_energy_liquid", 100)) {
                status = 3;
                return;
            }
            inputFluid.drain(100, IFluidHandler.FluidAction.EXECUTE);
            cosmicFluidConsumed = true;
        }
        if (!hasEnergy(1_000_000)) {
            status = 2;
            return;
        }
        consumeEnergy(1_000_000);
        progress++;
        status = 0;
        if (progress >= kind.processTicks()) {
            consumeItem(cosmicString, 4);
            consumeItem(monopole, 2);
            energy.receiveEnergy(20_000_000, false);
            outputRate = 20_000_000;
            cumulativeOutput += outputRate;
            cooldown = COSMIC_COOLDOWN_TICKS;
            progress = 0;
            cosmicFluidConsumed = false;
        }
    }

    private int maxProgress() {
        if (kind == ConceptMachineKind.LAMINAR_SPACETIME_COMPRESSOR) {
            return laminarPhase == 1 ? LAMINAR_RELEASE_TICKS : kind.processTicks();
        }
        return kind.processTicks();
    }

    private boolean acceptsInput(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (kind == ConceptMachineKind.COSMIC_BENCHMARK_RESETTER) {
            return slot == INPUT_PRIMARY && stack.is(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get())
                    || slot == INPUT_SECONDARY && stack.is(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("magnetic_monopole").get());
        }
        if (slot != INPUT_PRIMARY) return false;
        return switch (kind) {
            case ENTROPY_REDUCER -> isEntropyInput(stack);
            case DELAYED_CHOICE_SELECTOR -> true;
            case FOUR_DIMENSIONAL_CUTTER, SHADOW_MATTER_SYNTHESIZER -> isMetalIngot(stack);
            case FERMION_RECOMBINER -> isNonMetalInput(stack);
            default -> false;
        };
    }

    private boolean acceptsFluid(FluidStack stack) {
        if (stack.isEmpty()) return false;
        return switch (kind) {
            case PASCAL_ENGINE, COSMIC_BENCHMARK_RESETTER -> isFluid(stack.getFluid(), "vacuum_energy_liquid");
            case BOSON_CONDENSER -> isFluid(stack.getFluid(), "liquid_helium");
            case ENTROPY_REDUCER -> isFluid(stack.getFluid(), "liquid_nitrogen");
            case LAMINAR_SPACETIME_COMPRESSOR -> isFluid(stack.getFluid(), "liquid_nitrogen")
                    || isFluid(stack.getFluid(), "liquid_helium");
            default -> false;
        };
    }

    private boolean acceptsOutputFluid(FluidStack stack) {
        return kind == ConceptMachineKind.AXION_CONVERTER
                && !stack.isEmpty() && isFluid(stack.getFluid(), "dark_matter_energy");
    }

    private boolean validateStructure() {
        if (!kind.needsStructure()) return true;
        if (level == null || !(getBlockState().getBlock() instanceof ConceptMachineBlock)) return false;
        Direction facing = getBlockState().getValue(ConceptMachineBlock.FACING);
        Direction right = facing.getClockWise();
        for (int y = 0; y < kind.size(); y++) {
            for (int x = 0; x < kind.size(); x++) {
                for (int z = 0; z < kind.size(); z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    BlockPos member = worldPosition.relative(right, x).relative(facing, z).above(y);
                    if (!isNihilityCasing(level.getBlockState(member).getBlock())) return false;
                }
            }
        }
        return true;
    }

    private static boolean isNihilityCasing(Block block) {
        return block == ModBlocks.multiblockCasing(MultiblockTier.NIHILITY).get()
                || block == ModBlocks.multiblockComponent(MultiblockTier.NIHILITY,
                MultiblockComponentType.REINFORCED_MACHINE_CASING).get();
    }

    public void checkStructureNow(ServerPlayer player) {
        structureReady = validateStructure();
        player.displayClientMessage(Component.translatable(structureReady
                ? "gui.ultratech.concept_machine.structure_ready"
                : "gui.ultratech.concept_machine.structure_missing", kind.size(), kind.size(), kind.size()), true);
        markUpdated();
    }

    public void setSelectedVariant(int selection) {
        if (!kind.hasSelection()) return;
        selectedVariant = Math.floorMod(selection, 3);
        markUpdated();
    }

    private Item delayedChoiceOutput() {
        return switch (selectedVariant) {
            case 1 -> conceptItem("shadow_matter_ingot");
            case 2 -> conceptItem("time_displaced_material");
            default -> conceptItem("high_purity_single_crystal");
        };
    }

    private Item conceptItem(String id) {
        return ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get(id).get();
    }

    private boolean hasCoolant() {
        FluidStack stack = inputFluid.getFluid();
        return inputFluid.getFluidAmount() >= 20 && (isFluid(stack.getFluid(), "liquid_nitrogen")
                || isFluid(stack.getFluid(), "liquid_helium"));
    }

    private boolean hasFluid(String id, int amount) {
        return inputFluid.getFluidAmount() >= amount && isFluid(inputFluid.getFluid().getFluid(), id);
    }

    private static boolean isFluid(Fluid fluid, String id) {
        ModFluids.FluidSet set = ModFluids.FLUID_SETS.get(id);
        return set != null && (fluid.isSame(set.source.get()) || fluid.isSame(set.flowing.get()));
    }

    private boolean hasEnergy(int amount) {
        return energy.getEnergyStored() >= amount;
    }

    private void consumeEnergy(int amount) {
        energy.extractInternal(amount);
    }

    private boolean hasOutputSpace(ItemStack proposed) {
        for (int slot = OUTPUT_PRIMARY; slot <= OUTPUT_SECONDARY; slot++) {
            ItemStack existing = inventory.getStackInSlot(slot);
            if (existing.isEmpty()) return true;
            if (ItemStack.isSameItemSameTags(existing, proposed) && existing.getCount() < existing.getMaxStackSize()) return true;
        }
        return false;
    }

    private void insertOutput(ItemStack output) {
        for (int slot = OUTPUT_PRIMARY; slot <= OUTPUT_SECONDARY && !output.isEmpty(); slot++) {
            ItemStack existing = inventory.getStackInSlot(slot);
            if (existing.isEmpty()) {
                inventory.setStackInSlot(slot, output.copy());
                output.setCount(0);
            } else if (ItemStack.isSameItemSameTags(existing, output)) {
                int accepted = Math.min(output.getCount(), existing.getMaxStackSize() - existing.getCount());
                existing.grow(accepted);
                output.shrink(accepted);
            }
        }
    }

    private int countInput(Item item) {
        int total = 0;
        for (int slot = INPUT_PRIMARY; slot <= INPUT_SECONDARY; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private void consumeItem(Item item, int amount) {
        for (int slot = INPUT_PRIMARY; slot <= INPUT_SECONDARY && amount > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.is(item)) continue;
            int used = Math.min(amount, stack.getCount());
            stack.shrink(used);
            amount -= used;
        }
    }

    private boolean hasObserverInterference() {
        if (level == null) return false;
        for (BlockPos candidate : BlockPos.betweenClosed(worldPosition.offset(-5, -5, -5), worldPosition.offset(5, 5, 5))) {
            if (candidate.equals(worldPosition)) continue;
            BlockEntity entity = level.getBlockEntity(candidate);
            if (entity instanceof ConceptMachineBlockEntity machine && machine.kind == ConceptMachineKind.OBSERVER_CORE) {
                return true;
            }
        }
        return false;
    }

    private static boolean isEntropyInput(ItemStack stack) {
        return stack.is(Items.DIRT) || stack.is(Items.SAND) || stack.is(Items.RED_SAND)
                || stack.is(Items.GRAVEL) || stack.is(Items.COBBLESTONE) || stack.is(Items.CLAY_BALL)
                || itemId(stack.getItem()).contains("slag") || itemId(stack.getItem()).contains("waste");
    }

    private static boolean isMetalIngot(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(Items.IRON_INGOT) || stack.is(Items.COPPER_INGOT) || stack.is(Items.GOLD_INGOT)
                || stack.is(Items.NETHERITE_INGOT) || itemId(stack.getItem()).contains("ingot")
                || itemId(stack.getItem()).contains("alloy");
    }

    private static boolean isNonMetalInput(ItemStack stack) {
        if (stack.isEmpty() || isMetalIngot(stack)) return false;
        return stack.is(Items.CLAY_BALL) || stack.is(Items.QUARTZ) || stack.is(Items.COAL)
                || stack.is(Items.CHARCOAL) || stack.is(Items.GLASS) || stack.is(Items.SLIME_BALL)
                || itemId(stack.getItem()).contains("rubber") || itemId(stack.getItem()).contains("ceramic");
    }

    private static String predictedBosonProperty(ItemStack input) {
        String id = itemId(input.getItem());
        if (id.contains("rubber")) return "superlubricant";
        if (id.contains("ceramic") || input.is(Items.CLAY_BALL)) return "room_temperature_superconductor";
        if (input.is(Items.QUARTZ) || input.is(Items.GLASS)) return "coherent_optical_medium";
        return "bosonic_structural_composite";
    }

    private static String itemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public ItemStackHandler inventory() { return inventory; }
    public ContainerData data() { return data; }
    public ConceptMachineKind kind() { return kind; }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech." + kind.id());
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ConceptMachineMenu(containerId, inventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        itemCapability = LazyOptional.of(() -> inventory);
        fluidCapability = LazyOptional.of(() -> fluidHandler);
        energyCapability = LazyOptional.of(() -> energy);
        strainCapability = LazyOptional.of(() -> strainOutput);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
        fluidCapability.invalidate();
        energyCapability.invalidate();
        strainCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        if (capability == ForgeCapabilities.FLUID_HANDLER) return fluidCapability.cast();
        if (capability == ForgeCapabilities.ENERGY) return energyCapability.cast();
        if (capability == CapabilityStrainEnergy.STRAIN && kind == ConceptMachineKind.PASCAL_ENGINE) {
            return strainCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    public void dropContents() {
        if (level == null) return;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    inventory.getStackInSlot(slot));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("energy", energy.getEnergyStored());
        tag.put("input_fluid", inputFluid.writeToNBT(new CompoundTag()));
        tag.put("output_fluid", outputFluid.writeToNBT(new CompoundTag()));
        tag.putInt("progress", progress);
        tag.putInt("status", status);
        tag.putBoolean("structure_ready", structureReady);
        tag.putInt("selection", selectedVariant);
        tag.putInt("daily_uses", dailyUses);
        tag.putLong("daily_day", dailyUseDay);
        tag.putInt("cooldown", cooldown);
        tag.putInt("laminar_phase", laminarPhase);
        tag.putInt("metric", metric);
        tag.putInt("output_rate", outputRate);
        tag.putLong("cumulative_output", cumulativeOutput);
        tag.putBoolean("cosmic_fluid_consumed", cosmicFluidConsumed);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
        energy.setEnergy(tag.getInt("energy"));
        inputFluid.readFromNBT(tag.getCompound("input_fluid"));
        outputFluid.readFromNBT(tag.getCompound("output_fluid"));
        progress = tag.getInt("progress");
        status = tag.getInt("status");
        structureReady = tag.contains("structure_ready") ? tag.getBoolean("structure_ready") : !kind.needsStructure();
        selectedVariant = tag.getInt("selection");
        dailyUses = tag.getInt("daily_uses");
        dailyUseDay = tag.getLong("daily_day");
        cooldown = tag.getInt("cooldown");
        laminarPhase = tag.getInt("laminar_phase");
        metric = tag.getInt("metric");
        outputRate = tag.getInt("output_rate");
        cumulativeOutput = tag.getLong("cumulative_output");
        cosmicFluidConsumed = tag.getBoolean("cosmic_fluid_consumed");
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public @Nullable ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) load(tag);
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
