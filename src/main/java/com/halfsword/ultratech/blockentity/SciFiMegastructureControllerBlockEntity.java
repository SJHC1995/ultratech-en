package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.SciFiMegastructureControllerBlock;
import com.halfsword.ultratech.menu.SciFiMegastructureControllerMenu;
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
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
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

import java.math.BigInteger;
import java.util.UUID;

/**
 * Shared implementation for the five terminal-scale physical facilities.
 * Their structure is explicit and their logistics remain owned by the core,
 * with multiblock hatches acting only as capability proxies.
 */
public class SciFiMegastructureControllerBlockEntity extends BlockEntity implements MenuProvider, MultiblockCapabilityController {
    /**
     * Terminal facilities accept industrial-scale batches through their
     * hatches. The first six slots are shown in the compact controller UI;
     * the remaining slots are a port-fed bulk buffer for 1,024-4,096 item
     * mass charges.
     */
    public static final int INPUT_SLOT_COUNT = 96;
    public static final int OUTPUT_START = INPUT_SLOT_COUNT;
    public static final int SLOT_COUNT = OUTPUT_START + 8;
    private static final int ENERGY_CAPACITY = 1_500_000_000;

    private final SciFiMegastructureKind kind;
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
    private final IItemHandler inputItems = new RangedWrapper(inventory, 0, OUTPUT_START);
    private final IItemHandler outputItems = new RangedWrapper(inventory, OUTPUT_START, SLOT_COUNT);
    private final FluidTank coolant = new FluidTank(256_000, stack ->
            stack.getFluid().isSame(ModFluids.FLUID_SETS.get("liquid_helium").source.get()));
    private final FluidTank processFluid = new FluidTank(256_000, this::isProcessFluid);
    private final FluidTank outputFluid = new FluidTank(256_000, stack ->
            isOutputFluid(stack)) {
        @Override
        protected void onContentsChanged() {
            markUpdated();
        }
    };
    private final IFluidHandler inputFluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? coolant.getFluid() : tank == 1 ? processFluid.getFluid() : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? coolant.getCapacity() : tank == 1 ? processFluid.getCapacity() : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? coolant.isFluidValid(stack) : tank == 1 && processFluid.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (coolant.isFluidValid(resource)) {
                return coolant.fill(resource, action);
            }
            return processFluid.isFluidValid(resource) ? processFluid.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };
    private final ManagedEnergyStorage energy = new ManagedEnergyStorage(ENERGY_CAPACITY, 8_000_000, 8_000_000);
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> inputFluidCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> outputFluidCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private boolean formed;
    private boolean online;
    private int progress;
    private int status;
    private int stability;
    private int validationCooldown;
    @Nullable
    private UUID owner;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> formed ? 1 : 0;
                case 1 -> progress;
                case 2 -> kind.processTicks();
                case 3 -> energy.getEnergyStored();
                case 4 -> energy.getMaxEnergyStored();
                case 5 -> coolant.getFluidAmount();
                case 6 -> coolant.getCapacity();
                case 7 -> status;
                case 8 -> kind.ordinal();
                case 9 -> stability;
                case 10 -> online ? kind.outputFePerTick() : 0;
                case 11 -> itemCount(true);
                case 12 -> itemCount(false);
                case 13 -> outputFluid.getFluidAmount();
                case 14 -> outputFluid.getCapacity();
                case 15 -> processFluid.getFluidAmount();
                case 16 -> processFluid.getCapacity();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 17;
        }
    };

    public SciFiMegastructureControllerBlockEntity(BlockPos pos, BlockState state, SciFiMegastructureKind kind) {
        super(ModBlockEntities.SCIFI_MEGASTRUCTURE_CONTROLLER.get(), pos, state);
        this.kind = kind;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SciFiMegastructureControllerBlockEntity controller) {
        controller.tickServer();
    }

    private void tickServer() {
        if (++validationCooldown >= 100) {
            validationCooldown = 0;
            if (formed && !validateStructure().isFormed()) {
                disassemble();
                status = 1;
            }
        }
        if (!formed) {
            status = 1;
            stability = 0;
            return;
        }
        if (!canRun()) {
            progress = 0;
            stability = Math.max(0, stability - 1);
            markUpdated();
            return;
        }

        energy.extractInternal(kind.fePerTick());
        coolant.drain(kind.coolantPerTick(), IFluidHandler.FluidAction.EXECUTE);
        if (kind.processFluidPerTick() > 0) {
            processFluid.drain(kind.processFluidPerTick(), IFluidHandler.FluidAction.EXECUTE);
        }
        consumeRequiredCompute();
        progress++;
        stability = Math.min(100, stability + 1);
        status = 2;
        if (online && kind.outputFePerTick() > 0) {
            energy.receiveEnergy(kind.outputFePerTick(), false);
        }
        if (progress >= kind.processTicks()) {
            completeProcess();
            progress = 0;
            online = true;
        }
        markUpdated();
    }

    public MultiblockValidationResult attemptForm(ServerPlayer player) {
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        if (!player.isCreative() && research.unlockedStage() < kind.researchStage()) {
            status = 5;
            player.displayClientMessage(Component.translatable("gui.ultratech.scifi_megastructure.research_locked",
                    kind.researchStage()), true);
            markUpdated();
            return new MultiblockValidationResult(java.util.List.of());
        }
        if (!player.isCreative() && kind.requiredKnowledge() != null && !research.knows(kind.requiredKnowledge())) {
            status = 6;
            player.displayClientMessage(Component.translatable("gui.ultratech.scifi_megastructure.chain_locked"), true);
            markUpdated();
            return new MultiblockValidationResult(java.util.List.of());
        }
        MultiblockValidationResult result = validateStructure();
        if (!result.isFormed()) {
            formed = false;
            status = 1;
            markUpdated();
            return result;
        }
        formed = true;
        owner = player.getUUID();
        stability = 45;
        status = 2;
        validationCooldown = 0;
        linkPorts();
        markUpdated();
        return result;
    }

    @Override
    public MultiblockValidationResult attemptForm() {
        MultiblockValidationResult result = validateStructure();
        formed = result.isFormed();
        status = formed ? 2 : 1;
        if (formed) linkPorts();
        markUpdated();
        return result;
    }

    private boolean canRun() {
        if (energy.getEnergyStored() < kind.fePerTick()) {
            status = 3;
            return false;
        }
        if (!hasLiquidHelium(kind.coolantPerTick())) {
            status = 4;
            return false;
        }
        if (!hasProcessFluid()) {
            status = 8;
            return false;
        }
        if (!hasBatchInputs() || !hasOutputSpace()) {
            status = 7;
            return false;
        }
        if (!hasRequiredCompute()) {
            status = 9;
            return false;
        }
        return true;
    }

    private boolean hasBatchInputs() {
        return switch (kind) {
            case QUANTUM_COMPRESSION_WORKSHOP -> countBaseMetal() >= 64
                    && countOf(endgame("endgame_spacetime_alloy")) >= 16;
            case SPACETIME_RIFT_STABILIZER -> countOf(scifi("quantum_densified_matter")) >= 8
                    && countOf(scifi("compressed_alloy_block")) >= 32;
            case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> countOf(scifi("quantum_densified_matter")) >= 4
                    && hasReconstructableMatter();
            case HYPERDIMENSIONAL_ENERGY_WELL -> countOf(scifi("spacetime_anchor")) >= 8
                    && countOf(scifi("rift_stabilization_crystal")) >= 4
                    && countOf(scifi("compressed_alloy_block")) >= 64;
            case STARGATE_ARRAY -> countOf(scifi("spacetime_anchor")) >= 16
                    && countOf(scifi("dimensional_crystal")) >= 8
                    && countOf(scifi("higher_dimensional_particle")) >= 4
                    && countOf(scifi("compressed_alloy_block")) >= 128;
            case GRAVITY_WELL_ANCHOR -> countOf(scifi("compressed_alloy_block")) >= 64
                    && countOf(scifi("quantum_densified_matter")) >= 16
                    && countOf(superconductingCoil()) >= 32;
            case CASIMIR_INDUSTRIAL_ARRAY -> countOf(scifi("heavy_element_nucleus")) >= 128
                    && countOf(superconductingCoil()) >= 64
                    && countOf(scifi("compressed_alloy_block")) >= 128;
            case TIME_CRYSTAL_STABILIZER -> countOf(scifi("casimir_crystal")) >= 16
                    && countOf(superconductingCoil()) >= 48
                    && countOf(scifi("compressed_alloy_block")) >= 96;
            case STRANGE_MATTER_CULTIVATION_RING -> countOf(scifi("time_crystal_ingot")) >= 8
                    && countOf(superconductingCoil()) >= 96
                    && countOf(scifi("compressed_alloy_block")) >= 256
                    && countBaseMetal() >= 1_024;
            case ARTIFICIAL_SINGULARITY_FABRICATOR -> countOf(scifi("strange_matter_droplet")) >= 16
                    && countOf(scifi("time_crystal_ingot")) >= 16
                    && countOf(scifi("compressed_alloy_block")) >= 512
                    && countMassMaterial(4_096, scifi("strange_matter_droplet"), scifi("time_crystal_ingot"),
                    scifi("compressed_alloy_block"));
            case VACUUM_DECAY_TRIGGER_ARRAY -> countOf(scifi("micro_singularity_core")) >= 8
                    && countOf(scifi("strange_matter_droplet")) >= 16
                    && countOf(scifi("time_crystal_ingot")) >= 16
                    && countOf(superconductingCoil()) >= 128;
            case TOPOLOGICAL_DEFECT_MINE -> countOf(scifi("micro_singularity_core")) >= 4
                    && countOf(scifi("strange_matter_droplet")) >= 16
                    && countOf(scifi("compressed_alloy_block")) >= 512;
            case CAUSALITY_RESETTER -> countOf(scifi("cosmic_string_fragment")) >= 8
                    && countOf(scifi("time_crystal_ingot")) >= 16
                    && countOf(superconductingCoil()) >= 64;
            case DIMENSIONAL_FOLDING_ENGINE -> countOf(scifi("graviton_beam")) >= 16
                    && countOf(scifi("casimir_crystal")) >= 16;
            case INFORMATION_MATERIALIZATION_REACTOR -> countResearchData() >= 16
                    && findInformationTarget() != null;
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> countOf(scifi("magnetic_monopole")) >= 16
                    && countOf(scifi("folded_membrane_fragment")) >= 16;
            case SPACETIME_WEAVING_LOOM -> countOf(scifi("cosmic_string_fragment")) >= 32
                    && countOf(scifi("folded_membrane_fragment")) >= 32
                    && countOf(scifi("casimir_crystal")) >= 32;
            case NEGATIVE_ENERGY_FACTORY -> countOf(scifi("casimir_crystal")) >= 64
                    && countOf(scifi("time_crystal_ingot")) >= 32;
        };
    }

    private boolean hasOutputSpace() {
        return switch (kind) {
            case QUANTUM_COMPRESSION_WORKSHOP -> canInsert(scifi("compressed_alloy_block"), 1)
                    && canInsert(scifi("quantum_densified_matter"), 1)
                    && canInsert(scifi("strange_matter_precursor"), 1);
            case SPACETIME_RIFT_STABILIZER -> canInsert(scifi("spacetime_anchor"), 1)
                    && canInsert(scifi("rift_stabilization_crystal"), 1)
                    && canInsert(scifi("spatial_distortion_lens"), 1);
            case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> canInsert(scifi("reconstructed_matter"), 1)
                    && canInsert(scifi("waste_particle"), 1);
            case HYPERDIMENSIONAL_ENERGY_WELL -> canInsert(scifi("dimensional_crystal"), 2)
                    && canInsert(scifi("higher_dimensional_particle"), 1);
            case STARGATE_ARRAY -> canInsert(scifi("stargate_coordinate_data"), 1);
            case GRAVITY_WELL_ANCHOR -> canInsert(scifi("graviton_beam"), 4)
                    && canInsert(scifi("gravity_direction_matrix"), 1);
            case CASIMIR_INDUSTRIAL_ARRAY -> canInsert(scifi("casimir_crystal"), 8)
                    && outputFluid.getFluidAmount() <= outputFluid.getCapacity() - 16_000;
            case TIME_CRYSTAL_STABILIZER -> canInsert(scifi("time_crystal_ingot"), 4)
                    && canInsert(scifi("time_shift_field"), 1);
            case STRANGE_MATTER_CULTIVATION_RING -> canInsert(scifi("strange_matter_droplet"), 4)
                    && canInsert(scifi("anomalous_particle"), 16);
            case ARTIFICIAL_SINGULARITY_FABRICATOR -> canInsert(scifi("micro_singularity_core"), 4);
            case VACUUM_DECAY_TRIGGER_ARRAY -> canInsert(scifi("vacuum_shard"), 2);
            case TOPOLOGICAL_DEFECT_MINE -> canInsert(scifi("cosmic_string_fragment"), 4)
                    && canInsert(scifi("magnetic_monopole"), 2);
            case CAUSALITY_RESETTER -> canInsert(scifi("causal_loop"), 4)
                    && (findCausalTarget() == null || canInsert(findCausalTarget(), 1));
            case DIMENSIONAL_FOLDING_ENGINE -> canInsert(scifi("folded_membrane_fragment"), 4);
            case INFORMATION_MATERIALIZATION_REACTOR -> findInformationTarget() != null
                    && canInsert(findInformationTarget(), 1);
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> canInsert(scifi("pure_state_matter"), 16)
                    && canInsert(scifi("parallel_universe_data"), 1);
            case SPACETIME_WEAVING_LOOM -> canInsert(scifi("closed_loop_space_node"), 8)
                    && canInsert(scifi("space_topology_crystal"), 16);
            case NEGATIVE_ENERGY_FACTORY -> canInsert(scifi("negative_mass_particle"), 4)
                    && hasOutputFluidSpace(16_000);
        };
    }

    private void completeProcess() {
        switch (kind) {
            case QUANTUM_COMPRESSION_WORKSHOP -> {
                consumeBaseMetal(64);
                consume(endgame("endgame_spacetime_alloy"), 16);
                insert(scifi("compressed_alloy_block"), 1);
                insert(scifi("quantum_densified_matter"), 1);
                insert(scifi("strange_matter_precursor"), 1);
            }
            case SPACETIME_RIFT_STABILIZER -> {
                consume(scifi("quantum_densified_matter"), 8);
                consume(scifi("compressed_alloy_block"), 32);
                insert(scifi("spacetime_anchor"), 1);
                insert(scifi("rift_stabilization_crystal"), 2);
                insert(scifi("spatial_distortion_lens"), 1);
            }
            case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> {
                consume(scifi("quantum_densified_matter"), 4);
                consumeReconstructableMatter();
                insert(scifi("reconstructed_matter"), 2);
                insert(scifi("waste_particle"), 1);
            }
            case HYPERDIMENSIONAL_ENERGY_WELL -> {
                consume(scifi("spacetime_anchor"), 8);
                consume(scifi("rift_stabilization_crystal"), 4);
                consume(scifi("compressed_alloy_block"), 64);
                insert(scifi("dimensional_crystal"), 2);
                insert(scifi("higher_dimensional_particle"), 1);
            }
            case STARGATE_ARRAY -> {
                consume(scifi("spacetime_anchor"), 16);
                consume(scifi("dimensional_crystal"), 8);
                consume(scifi("higher_dimensional_particle"), 4);
                consume(scifi("compressed_alloy_block"), 128);
                insert(scifi("stargate_coordinate_data"), 1);
            }
            case GRAVITY_WELL_ANCHOR -> {
                consume(scifi("compressed_alloy_block"), 64);
                consume(scifi("quantum_densified_matter"), 16);
                consume(superconductingCoil(), 32);
                insert(scifi("graviton_beam"), 4);
                insert(scifi("gravity_direction_matrix"), 1);
            }
            case CASIMIR_INDUSTRIAL_ARRAY -> {
                consume(scifi("heavy_element_nucleus"), 128);
                consume(superconductingCoil(), 64);
                consume(scifi("compressed_alloy_block"), 128);
                insert(scifi("casimir_crystal"), 8);
                outputFluid.fill(new FluidStack(ModFluids.FLUID_SETS.get("vacuum_energy_liquid").source.get(), 16_000),
                        IFluidHandler.FluidAction.EXECUTE);
            }
            case TIME_CRYSTAL_STABILIZER -> {
                consume(scifi("casimir_crystal"), 16);
                consume(superconductingCoil(), 48);
                consume(scifi("compressed_alloy_block"), 96);
                insert(scifi("time_crystal_ingot"), 4);
                insert(scifi("time_shift_field"), 1);
            }
            case STRANGE_MATTER_CULTIVATION_RING -> {
                consume(scifi("time_crystal_ingot"), 8);
                consume(superconductingCoil(), 96);
                consume(scifi("compressed_alloy_block"), 256);
                consumeBaseMetal(1_024);
                insert(scifi("strange_matter_droplet"), 4);
                insert(scifi("anomalous_particle"), 16);
            }
            case ARTIFICIAL_SINGULARITY_FABRICATOR -> {
                consume(scifi("strange_matter_droplet"), 16);
                consume(scifi("time_crystal_ingot"), 16);
                consume(scifi("compressed_alloy_block"), 512);
                consumeMassMaterial(4_096, scifi("strange_matter_droplet"), scifi("time_crystal_ingot"),
                        scifi("compressed_alloy_block"));
                insert(scifi("micro_singularity_core"), 4);
            }
            case VACUUM_DECAY_TRIGGER_ARRAY -> {
                consume(scifi("micro_singularity_core"), 8);
                consume(scifi("strange_matter_droplet"), 16);
                consume(scifi("time_crystal_ingot"), 16);
                consume(superconductingCoil(), 128);
                insert(scifi("vacuum_shard"), 2);
            }
            case TOPOLOGICAL_DEFECT_MINE -> {
                consume(scifi("micro_singularity_core"), 4);
                consume(scifi("strange_matter_droplet"), 16);
                consume(scifi("compressed_alloy_block"), 512);
                insert(scifi("cosmic_string_fragment"), 4);
                insert(scifi("magnetic_monopole"), 2);
            }
            case CAUSALITY_RESETTER -> {
                consume(scifi("cosmic_string_fragment"), 8);
                consume(scifi("time_crystal_ingot"), 16);
                consume(superconductingCoil(), 64);
                Item target = findCausalTarget();
                if (target != null && countOf(scifi("causal_loop")) > 0) {
                    consume(scifi("causal_loop"), 1);
                    insert(target, 1);
                }
                insert(scifi("causal_loop"), 4);
            }
            case DIMENSIONAL_FOLDING_ENGINE -> {
                consume(scifi("graviton_beam"), 16);
                consume(scifi("casimir_crystal"), 16);
                insert(scifi("folded_membrane_fragment"), 4);
            }
            case INFORMATION_MATERIALIZATION_REACTOR -> {
                Item target = findInformationTarget();
                consumeResearchData(16);
                if (target != null) {
                    insert(target, 1);
                }
            }
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> {
                consume(scifi("magnetic_monopole"), 16);
                consume(scifi("folded_membrane_fragment"), 16);
                insert(scifi("pure_state_matter"), 16);
                insert(scifi("parallel_universe_data"), 1);
            }
            case SPACETIME_WEAVING_LOOM -> {
                consume(scifi("cosmic_string_fragment"), 32);
                consume(scifi("folded_membrane_fragment"), 32);
                consume(scifi("casimir_crystal"), 32);
                insert(scifi("closed_loop_space_node"), 8);
                insert(scifi("space_topology_crystal"), 16);
            }
            case NEGATIVE_ENERGY_FACTORY -> {
                consume(scifi("casimir_crystal"), 64);
                consume(scifi("time_crystal_ingot"), 32);
                insert(scifi("negative_mass_particle"), 4);
                outputFluid.fill(new FluidStack(ModFluids.FLUID_SETS.get("negative_energy_beam").source.get(), 16_000),
                        IFluidHandler.FluidAction.EXECUTE);
            }
        }
        unlockCompletion();
    }

    private void unlockCompletion() {
        if (level == null || owner == null || level.getServer() == null) return;
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(level.getServer());
        if (savedData.getOrCreate(owner).unlockKnowledge(kind.completionKnowledge())) {
            savedData.setDirty();
        }
    }

    private Item scifi(String id) {
        return ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get(id).get();
    }

    private Item endgame(String id) {
        return ModItems.ENDGAME_TECH_ITEMS.get(id).get();
    }

    private Item superconductingCoil() {
        return ModItems.COIL_ITEMS.get("superconducting")
                .get(com.halfsword.ultratech.content.CoilForm.FORMS.get(3)).get();
    }

    private boolean hasLiquidHelium(int amount) {
        FluidStack fluid = coolant.getFluid();
        return fluid.getAmount() >= amount && fluid.getFluid().isSame(ModFluids.FLUID_SETS.get("liquid_helium").source.get());
    }

    private boolean isProcessFluid(FluidStack stack) {
        return kind != null && kind.hasProcessFluidInput()
                && stack.getFluid().isSame(ModFluids.FLUID_SETS.get("vacuum_energy_liquid").source.get());
    }

    private boolean isOutputFluid(FluidStack stack) {
        return switch (kind) {
            case CASIMIR_INDUSTRIAL_ARRAY -> stack.getFluid().isSame(ModFluids.FLUID_SETS.get("vacuum_energy_liquid").source.get());
            case NEGATIVE_ENERGY_FACTORY -> stack.getFluid().isSame(ModFluids.FLUID_SETS.get("negative_energy_beam").source.get());
            default -> false;
        };
    }

    private boolean hasProcessFluid() {
        int amount = kind.processFluidPerTick();
        return amount <= 0 || (processFluid.getFluidAmount() >= amount
                && processFluid.getFluid().getFluid().isSame(ModFluids.FLUID_SETS.get("vacuum_energy_liquid").source.get()));
    }

    private boolean hasOutputFluidSpace(int amount) {
        return outputFluid.getFluidAmount() <= outputFluid.getCapacity() - amount;
    }

    private boolean hasRequiredCompute() {
        if (kind.computePerTick() <= 0) return true;
        if (level == null || level.getServer() == null || owner == null) return false;
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(level.getServer()).getOrCreate(owner);
        BigInteger requirement = BigInteger.valueOf(kind.computePerTick());
        String computeSource = PlayerResearchSavedData.machineRequestSource(
                "scifi_megastructure_controller", level, worldPosition);
        if (research.computeStored().compareTo(requirement) >= 0) {
            research.clearNetworkComputeRequest(computeSource);
            return true;
        }
        research.requestNetworkCompute(computeSource, requirement.subtract(research.computeStored()));
        PlayerResearchSavedData.get(level.getServer()).setDirty();
        return false;
    }

    private void consumeRequiredCompute() {
        if (kind.computePerTick() <= 0 || level == null || level.getServer() == null || owner == null) return;
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(level.getServer());
        if (savedData.getOrCreate(owner).consumeNetworkCompute(BigInteger.valueOf(kind.computePerTick()))) {
            savedData.setDirty();
        }
    }

    private int itemCount(boolean input) {
        int start = input ? 0 : OUTPUT_START;
        int end = input ? OUTPUT_START : SLOT_COUNT;
        int total = 0;
        for (int slot = start; slot < end; slot++) total += inventory.getStackInSlot(slot).getCount();
        return total;
    }

    private int countOf(Item item) {
        int count = 0;
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.is(item)) count += stack.getCount();
        }
        return count;
    }

    private int countResearchData() {
        int count = 0;
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (isResearchData(stack.getItem())) count += stack.getCount();
        }
        return count;
    }

    private static boolean isResearchData(Item item) {
        return ModItems.RESEARCH_DATA_ITEMS.values().stream().anyMatch(data -> item == data.get());
    }

    @Nullable
    private Item findCausalTarget() {
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            Item candidate = inventory.getStackInSlot(slot).getItem();
            if (ModItems.ENDGAME_TECH_ITEMS.values().stream().anyMatch(material -> candidate == material.get())) {
                return candidate;
            }
        }
        return null;
    }

    @Nullable
    private Item findInformationTarget() {
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && !isResearchData(stack.getItem())) {
                return stack.getItem();
            }
        }
        return null;
    }

    private void consumeResearchData(int amount) {
        for (int slot = 0; slot < OUTPUT_START && amount > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!isResearchData(stack.getItem())) continue;
            int consumed = Math.min(amount, stack.getCount());
            stack.shrink(consumed);
            amount -= consumed;
            inventory.setStackInSlot(slot, stack);
        }
    }

    private int countBaseMetal() {
        int count = 0;
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (isBaseMetal(stack.getItem())) count += stack.getCount();
        }
        return count;
    }

    private static boolean isBaseMetal(Item item) {
        return item == Items.IRON_INGOT || item == Items.COPPER_INGOT || item == Items.GOLD_INGOT
                || item == ModItems.NATIVE_INGOTS.get("tin").get()
                || item == ModItems.NATIVE_INGOTS.get("lead").get()
                || item == ModItems.NICKEL_INGOT.get()
                || item == ModItems.STEEL_INGOT.get()
                || item == ModItems.BRONZE_INGOT.get();
    }

    private boolean hasReconstructableMatter() {
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            Item item = inventory.getStackInSlot(slot).getItem();
            if (!inventory.getStackInSlot(slot).isEmpty() && item != scifi("quantum_densified_matter")
                    && item != scifi("compressed_alloy_block")) return true;
        }
        return false;
    }

    private void consumeReconstructableMatter() {
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && stack.getItem() != scifi("quantum_densified_matter")
                    && stack.getItem() != scifi("compressed_alloy_block")) {
                stack.shrink(1);
                inventory.setStackInSlot(slot, stack);
                return;
            }
        }
    }

    private boolean countMassMaterial(int required, Item... protectedItems) {
        int total = 0;
        for (int slot = 0; slot < OUTPUT_START; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && !isProtectedMaterial(stack.getItem(), protectedItems)) {
                total += stack.getCount();
                if (total >= required) return true;
            }
        }
        return false;
    }

    private void consumeMassMaterial(int amount, Item... protectedItems) {
        for (int slot = 0; slot < OUTPUT_START && amount > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty() || isProtectedMaterial(stack.getItem(), protectedItems)) continue;
            int consumed = Math.min(amount, stack.getCount());
            stack.shrink(consumed);
            amount -= consumed;
            inventory.setStackInSlot(slot, stack);
        }
    }

    private static boolean isProtectedMaterial(Item item, Item... protectedItems) {
        for (Item protectedItem : protectedItems) {
            if (item == protectedItem) return true;
        }
        return false;
    }

    private void consumeBaseMetal(int amount) {
        for (int slot = 0; slot < OUTPUT_START && amount > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!isBaseMetal(stack.getItem())) continue;
            int consumed = Math.min(amount, stack.getCount());
            stack.shrink(consumed);
            amount -= consumed;
            inventory.setStackInSlot(slot, stack);
        }
    }

    private void consume(Item item, int amount) {
        for (int slot = 0; slot < OUTPUT_START && amount > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.is(item)) continue;
            int consumed = Math.min(amount, stack.getCount());
            stack.shrink(consumed);
            amount -= consumed;
            inventory.setStackInSlot(slot, stack);
        }
    }

    private boolean canInsert(Item item, int amount) {
        int remaining = amount;
        for (int slot = OUTPUT_START; slot < SLOT_COUNT; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) return true;
            if (stack.is(item)) remaining -= stack.getMaxStackSize() - stack.getCount();
            if (remaining <= 0) return true;
        }
        return remaining <= 0;
    }

    private void insert(Item item, int count) {
        int remaining = count;
        for (int slot = OUTPUT_START; slot < SLOT_COUNT && remaining > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.is(item) && stack.getCount() < stack.getMaxStackSize()) {
                int added = Math.min(remaining, stack.getMaxStackSize() - stack.getCount());
                stack.grow(added);
                remaining -= added;
            }
        }
        for (int slot = OUTPUT_START; slot < SLOT_COUNT && remaining > 0; slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                int added = Math.min(remaining, item.getDefaultInstance().getMaxStackSize());
                inventory.setStackInSlot(slot, new ItemStack(item, added));
                remaining -= added;
            }
        }
    }

    private MultiblockValidationResult validateStructure() {
        if (level == null || !(getBlockState().getBlock() instanceof SciFiMegastructureControllerBlock)) {
            return new MultiblockValidationResult(java.util.List.of());
        }
        return MultiblockStructureValidator.validate(level, worldPosition, facing(), definition());
    }

    private MultiblockDefinition definition() {
        return MultiblockRegistry.scifiMegastructureDefinition(kind);
    }

    private Direction facing() {
        return getBlockState().getValue(SciFiMegastructureControllerBlock.FACING);
    }

    private void linkPorts() {
        if (level == null) return;
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (entry.requirement().isPort()) {
                BlockPos member = definition().toWorldPos(worldPosition, facing(), entry.localPos());
                if (level.getBlockEntity(member) instanceof MultiblockPortBlockEntity port) port.setController(worldPosition);
            }
        }
    }

    private void unlinkPorts() {
        if (level == null) return;
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (entry.requirement().isPort()) {
                BlockPos member = definition().toWorldPos(worldPosition, facing(), entry.localPos());
                if (level.getBlockEntity(member) instanceof MultiblockPortBlockEntity port && port.isLinkedTo(worldPosition)) {
                    port.clearController();
                }
            }
        }
    }

    public void disassemble() {
        formed = false;
        online = false;
        progress = 0;
        stability = 0;
        unlinkPorts();
        markUpdated();
    }

    public void onControllerRemoved() {
        unlinkPorts();
    }

    @Override public boolean isFormed() { return formed; }
    @Override public IItemHandler getPortItemHandler(MultiblockPortType portType) {
        return portType == MultiblockPortType.ITEM_OUTPUT ? outputItems : inputItems;
    }
    @Override public IEnergyStorage getPortEnergyStorage() { return energy; }
    @Override
    public IFluidHandler getPortFluidHandler(MultiblockPortType portType) {
        return portType == MultiblockPortType.FLUID_OUTPUT ? outputFluid : inputFluidHandler;
    }

    public ItemStackHandler inventory() { return inventory; }
    public ContainerData data() { return data; }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech." + kind.id());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new SciFiMegastructureControllerMenu(containerId, inventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        itemCapability = LazyOptional.of(() -> inventory);
        inputFluidCapability = LazyOptional.of(() -> inputFluidHandler);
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
        if (capability == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return (side != null && side.getAxisDirection() == Direction.AxisDirection.POSITIVE
                    ? outputFluidCapability : inputFluidCapability).cast();
        }
        if (capability == ForgeCapabilities.ENERGY) return energyCapability.cast();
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
        tag.putBoolean("online", online);
        tag.putInt("progress", progress);
        tag.putInt("status", status);
        tag.putInt("stability", stability);
        tag.putInt("energy", energy.getEnergyStored());
        tag.put("inventory", inventory.serializeNBT());
        tag.put("coolant", coolant.writeToNBT(new CompoundTag()));
        tag.put("process_fluid", processFluid.writeToNBT(new CompoundTag()));
        tag.put("output_fluid", outputFluid.writeToNBT(new CompoundTag()));
        if (owner != null) tag.putUUID("owner", owner);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        formed = tag.getBoolean("formed");
        online = tag.getBoolean("online");
        progress = tag.getInt("progress");
        status = tag.getInt("status");
        stability = tag.getInt("stability");
        energy.setEnergy(tag.getInt("energy"));
        inventory.deserializeNBT(tag.getCompound("inventory"));
        coolant.readFromNBT(tag.getCompound("coolant"));
        processFluid.readFromNBT(tag.getCompound("process_fluid"));
        outputFluid.readFromNBT(tag.getCompound("output_fluid"));
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    private void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
