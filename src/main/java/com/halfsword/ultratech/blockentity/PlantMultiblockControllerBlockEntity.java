package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.PlantMultiblockControllerBlock;
import com.halfsword.ultratech.menu.PlantMultiblockControllerMenu;
import com.halfsword.ultratech.multiblock.MultiblockCapabilityController;
import com.halfsword.ultratech.multiblock.MultiblockDefinition;
import com.halfsword.ultratech.multiblock.MultiblockPatternEntry;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockRegistry;
import com.halfsword.ultratech.multiblock.MultiblockStructureValidator;
import com.halfsword.ultratech.multiblock.MultiblockValidationResult;
import com.halfsword.ultratech.multiblock.PlantMultiblockKind;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModRecipes;
import com.halfsword.ultratech.util.ItemOutputInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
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

import java.util.List;
import java.util.Optional;

/**
 * Recipe-backed controller for the tree industry multiblocks. The original
 * industrial-process recipe ids stay authoritative, so datapacks and JEI
 * retain the same recipes after the single-block upgrade.
 */
public class PlantMultiblockControllerBlockEntity extends BlockEntity implements MenuProvider, MultiblockCapabilityController {
    public static final int INPUT_START = 0;
    public static final int INPUT_COUNT = 3;
    public static final int OUTPUT_START = 3;
    public static final int OUTPUT_COUNT = 3;
    public static final int SLOT_COUNT = INPUT_COUNT + OUTPUT_COUNT;

    private final PlantMultiblockKind kind;
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            markUpdated();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < OUTPUT_START;
        }
    };
    private final IItemHandler itemInputPort = new RangedWrapper(inventory, INPUT_START, OUTPUT_START);
    private final IItemHandler itemOutputPort = new RangedWrapper(inventory, OUTPUT_START, SLOT_COUNT);
    private final ManagedEnergyStorage energy;
    private final TankArray inputFluids;
    private final TankArray outputFluids;
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> inputFluidCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> outputFluidCapability = LazyOptional.empty();
    private boolean formed;
    private int progress;
    private int maxProgress = 1;
    private int energyPerTick;
    private int validationCooldown;
    private String lastDiagnosticKey = "gui.ultratech.multiblock.not_formed";

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> formed ? 1 : 0;
                case 1 -> progress;
                case 2 -> maxProgress;
                case 3 -> energy.getEnergyStored();
                case 4 -> energy.getMaxEnergyStored();
                case 5 -> inputFluids.totalAmount();
                case 6 -> inputFluids.totalCapacity();
                case 7 -> outputFluids.totalAmount();
                case 8 -> outputFluids.totalCapacity();
                case 9 -> energyPerTick;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 1) {
                progress = Math.max(0, Math.min(maxProgress, value));
            }
        }

        @Override
        public int getCount() {
            return 10;
        }
    };

    public PlantMultiblockControllerBlockEntity(BlockPos pos, BlockState state, PlantMultiblockKind kind) {
        super(ModBlockEntities.PLANT_MULTIBLOCK_CONTROLLER.get(), pos, state);
        this.kind = kind;
        this.energy = new ManagedEnergyStorage(kind.tier().energyCapacity(), kind.tier().energyTransferRate(), 0);
        this.inputFluids = new TankArray(3, 8_000);
        this.outputFluids = new TankArray(3, 8_000);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PlantMultiblockControllerBlockEntity controller) {
        controller.tickServer();
    }

    private void tickServer() {
        if (++validationCooldown >= 20) {
            validationCooldown = 0;
            if (formed && !validateStructure().isFormed()) {
                disassemble();
                lastDiagnosticKey = "gui.ultratech.multiblock.structure_changed";
            }
        }
        Optional<IndustrialProcessRecipe> recipe = findRecipe();
        if (!formed || recipe.isEmpty() || !canRun(recipe.get())) {
            if (!formed || recipe.isEmpty()) {
                progress = 0;
                energyPerTick = 0;
            }
            return;
        }

        IndustrialProcessRecipe current = recipe.get();
        maxProgress = current.processingTime();
        energyPerTick = current.energyPerTick();
        energy.extractInternal(energyPerTick);
        progress++;
        if (progress >= maxProgress) {
            complete(current);
            progress = 0;
        }
        markUpdated();
    }

    @Override
    public MultiblockValidationResult attemptForm() {
        MultiblockValidationResult result = validateStructure();
        if (!result.isFormed()) {
            formed = false;
            lastDiagnosticKey = "gui.ultratech.multiblock.invalid";
            markUpdated();
            return result;
        }
        formed = true;
        validationCooldown = 0;
        lastDiagnosticKey = "gui.ultratech.multiblock.formed";
        linkPorts();
        markUpdated();
        return result;
    }

    @Override
    public void disassemble() {
        if (!formed) {
            return;
        }
        formed = false;
        progress = 0;
        energyPerTick = 0;
        unlinkPorts();
        markUpdated();
    }

    @Override
    public void onControllerRemoved() {
        unlinkPorts();
    }

    private Optional<IndustrialProcessRecipe> findRecipe() {
        if (level == null) {
            return Optional.empty();
        }
        SimpleContainer container = inputContainer();
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.INDUSTRIAL_PROCESS_TYPE).stream()
                .filter(recipe -> recipe.machine().equals(kind.id()))
                .filter(recipe -> recipe.matches(container, level))
                .filter(recipe -> recipe.planFluidInputs(inputFluids.contents()).isPresent())
                .findFirst();
    }

    private SimpleContainer inputContainer() {
        SimpleContainer container = new SimpleContainer(INPUT_COUNT);
        for (int slot = 0; slot < INPUT_COUNT; slot++) container.setItem(slot, inventory.getStackInSlot(slot));
        return container;
    }

    private boolean canRun(IndustrialProcessRecipe recipe) {
        if (energy.getEnergyStored() < recipe.energyPerTick()) {
            return false;
        }
        if (recipe.planFluidInputs(inputFluids.contents()).isEmpty()) return false;
        return canInsertAllOutputs(recipe.itemResults()) && outputFluids.canFillAll(recipe.fluidResults());
    }

    private boolean canInsertAllOutputs(List<ItemStack> results) {
        return ItemOutputInventory.canFit(inventory, OUTPUT_START, OUTPUT_COUNT, results);
    }

    private void complete(IndustrialProcessRecipe recipe) {
        Optional<List<ItemStack>> inputs = recipe.planItemInputs(inputContainer());
        Optional<List<FluidStack>> fluids = recipe.planFluidInputs(inputFluids.contents());
        if (inputs.isEmpty() || fluids.isEmpty()) return;
        ItemStackHandler stagedItems = new ItemStackHandler(SLOT_COUNT);
        for (int slot = 0; slot < SLOT_COUNT; slot++) stagedItems.setStackInSlot(slot, inventory.getStackInSlot(slot).copy());
        for (int slot = 0; slot < INPUT_COUNT; slot++) stagedItems.setStackInSlot(slot, inputs.get().get(slot));
        if (!ItemOutputInventory.insertAll(stagedItems, OUTPUT_START, OUTPUT_COUNT, recipe.itemResults())) return;
        TankArray stagedOutputs = outputFluids.copy();
        for (IndustrialProcessRecipe.FluidEntry entry : recipe.fluidResults()) {
            if (stagedOutputs.fill(new FluidStack(entry.fluid(), entry.amount()), IFluidHandler.FluidAction.EXECUTE)
                    != entry.amount()) return;
        }
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack before = inventory.getStackInSlot(slot);
            ItemStack after = stagedItems.getStackInSlot(slot);
            if (before.getCount() != after.getCount() || !ItemStack.isSameItemSameTags(before, after)) {
                inventory.setStackInSlot(slot, after);
            }
        }
        inputFluids.replaceContents(fluids.get());
        outputFluids.replaceContents(stagedOutputs.contents());
    }

    private MultiblockValidationResult validateStructure() {
        if (level == null || !(getBlockState().getBlock() instanceof PlantMultiblockControllerBlock)) {
            return new MultiblockValidationResult(List.of());
        }
        return MultiblockStructureValidator.validate(level, worldPosition, facing(), definition());
    }

    private void linkPorts() {
        if (level == null) {
            return;
        }
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (entry.requirement().isPort()) {
                BlockPos memberPos = definition().toWorldPos(worldPosition, facing(), entry.localPos());
                if (level.getBlockEntity(memberPos) instanceof MultiblockPortBlockEntity port) {
                    port.setController(worldPosition);
                }
            }
        }
    }

    private void unlinkPorts() {
        if (level == null) {
            return;
        }
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (entry.requirement().isPort()) {
                BlockPos memberPos = definition().toWorldPos(worldPosition, facing(), entry.localPos());
                if (level.getBlockEntity(memberPos) instanceof MultiblockPortBlockEntity port
                        && port.isLinkedTo(worldPosition)) {
                    port.clearController();
                }
            }
        }
    }

    private MultiblockDefinition definition() {
        return MultiblockRegistry.plantDefinition(kind);
    }

    private Direction facing() {
        return getBlockState().getValue(PlantMultiblockControllerBlock.FACING);
    }

    public PlantMultiblockKind kind() {
        return kind;
    }

    @Override
    public boolean isFormed() {
        return formed;
    }

    @Override
    public IItemHandler getPortItemHandler(MultiblockPortType portType) {
        return portType == MultiblockPortType.ITEM_OUTPUT ? itemOutputPort : itemInputPort;
    }

    @Override
    public IEnergyStorage getPortEnergyStorage() {
        return energy;
    }

    @Override
    public IFluidHandler getPortFluidHandler(MultiblockPortType portType) {
        return portType == MultiblockPortType.FLUID_OUTPUT ? outputFluids : inputFluids;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ContainerData getData() {
        return data;
    }

    public String lastDiagnosticKey() {
        return lastDiagnosticKey;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech." + kind.id());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PlantMultiblockControllerMenu(containerId, playerInventory, this);
    }

    @Override
    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    inventory.getStackInSlot(slot));
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        itemCapability = LazyOptional.of(() -> inventory);
        energyCapability = LazyOptional.of(() -> energy);
        inputFluidCapability = LazyOptional.of(() -> inputFluids);
        outputFluidCapability = LazyOptional.of(() -> outputFluids);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCapability.invalidate();
        energyCapability.invalidate();
        inputFluidCapability.invalidate();
        outputFluidCapability.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return itemCapability.cast();
        }
        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return side == Direction.DOWN ? outputFluidCapability.cast() : inputFluidCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("kind", kind.id());
        tag.putBoolean("formed", formed);
        tag.putInt("progress", progress);
        tag.putInt("max_progress", maxProgress);
        tag.putInt("energy_per_tick", energyPerTick);
        tag.putInt("energy", energy.getEnergyStored());
        tag.put("inventory", inventory.serializeNBT());
        tag.put("input_fluids", inputFluids.serializeNBT());
        tag.put("output_fluids", outputFluids.serializeNBT());
        tag.putString("diagnostic", lastDiagnosticKey);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        formed = tag.getBoolean("formed");
        progress = tag.getInt("progress");
        maxProgress = Math.max(1, tag.getInt("max_progress"));
        energyPerTick = tag.getInt("energy_per_tick");
        energy.setEnergy(tag.getInt("energy"));
        inventory.deserializeNBT(tag.getCompound("inventory"));
        inputFluids.deserializeNBT(tag.getList("input_fluids", 10));
        outputFluids.deserializeNBT(tag.getList("output_fluids", 10));
        lastDiagnosticKey = tag.contains("diagnostic") ? tag.getString("diagnostic") : "gui.ultratech.multiblock.not_formed";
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
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static final class TankArray implements IFluidHandler {
        private final FluidTank[] tanks;

        private TankArray(int count, int capacity) {
            tanks = new FluidTank[count];
            for (int index = 0; index < count; index++) {
                tanks[index] = new FluidTank(capacity);
            }
        }

        int totalAmount() {
            int amount = 0;
            for (FluidTank tank : tanks) {
                amount += tank.getFluidAmount();
            }
            return amount;
        }

        int totalCapacity() {
            int capacity = 0;
            for (FluidTank tank : tanks) {
                capacity += tank.getCapacity();
            }
            return capacity;
        }

        boolean contains(net.minecraft.world.level.material.Fluid fluid, int amount) {
            int total = 0;
            for (FluidTank tank : tanks) {
                if (tank.getFluid().getFluid().isSame(fluid)) {
                    total += tank.getFluidAmount();
                }
            }
            return total >= amount;
        }

        boolean canFillAll(List<IndustrialProcessRecipe.FluidEntry> entries) {
            TankArray staged = copy();
            for (IndustrialProcessRecipe.FluidEntry entry : entries) {
                if (staged.fill(new FluidStack(entry.fluid(), entry.amount()), FluidAction.EXECUTE) != entry.amount()) return false;
            }
            return true;
        }

        List<FluidStack> contents() {
            return java.util.Arrays.stream(tanks).map(tank -> tank.getFluid().copy()).toList();
        }

        void replaceContents(List<FluidStack> contents) {
            if (contents.size() != tanks.length) throw new IllegalArgumentException("Tank snapshot size changed");
            for (int index = 0; index < tanks.length; index++) tanks[index].setFluid(contents.get(index).copy());
        }

        TankArray copy() {
            TankArray result = new TankArray(tanks.length, tanks.length == 0 ? 0 : tanks[0].getCapacity());
            result.replaceContents(contents());
            return result;
        }

        ListTag serializeNBT() {
            ListTag values = new ListTag();
            for (FluidTank tank : tanks) {
                values.add(tank.writeToNBT(new CompoundTag()));
            }
            return values;
        }

        void deserializeNBT(ListTag values) {
            for (int index = 0; index < tanks.length && index < values.size(); index++) {
                tanks[index].readFromNBT(values.getCompound(index));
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
            int remainder = resource.getAmount();
            for (FluidTank tank : tanks) {
                if (!tank.getFluid().isEmpty() && tank.getFluid().isFluidEqual(resource)) {
                    remainder -= tank.fill(new FluidStack(resource, remainder), action);
                }
            }
            for (FluidTank tank : tanks) {
                if (remainder <= 0) {
                    break;
                }
                if (tank.getFluid().isEmpty()) {
                    remainder -= tank.fill(new FluidStack(resource, remainder), action);
                }
            }
            return resource.getAmount() - remainder;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) return FluidStack.EMPTY;
            int remaining = resource.getAmount();
            FluidStack result = FluidStack.EMPTY;
            for (FluidTank tank : tanks) {
                if (remaining > 0 && tank.getFluid().isFluidEqual(resource)) {
                    FluidStack drained = tank.drain(new FluidStack(resource, remaining), action);
                    if (!drained.isEmpty()) {
                        if (result.isEmpty()) result = drained.copy();
                        else result.grow(drained.getAmount());
                        remaining -= drained.getAmount();
                    }
                }
            }
            return result;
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
