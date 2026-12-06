package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.MultiblockControllerBlock;
import com.halfsword.ultratech.menu.MultiblockControllerMenu;
import com.halfsword.ultratech.multiblock.MultiblockDefinition;
import com.halfsword.ultratech.multiblock.MultiblockCapabilityController;
import com.halfsword.ultratech.multiblock.MultiblockPatternEntry;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockRegistry;
import com.halfsword.ultratech.multiblock.MultiblockStructureValidator;
import com.halfsword.ultratech.multiblock.MultiblockValidationResult;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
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

/**
 * A generic controller foundation with the first concrete implementation:
 * the 3x3x3 multiblock blast furnace registered in {@link MultiblockRegistry}.
 */
public class MultiblockControllerBlockEntity extends BlockEntity implements MenuProvider, MultiblockCapabilityController {
    public static final int INPUT_SINTER_SLOT = 0;
    public static final int INPUT_COKE_SLOT = 1;
    public static final int OUTPUT_PIG_IRON_SLOT = 2;
    public static final int OUTPUT_SLAG_SLOT = 3;
    public static final int PROCESS_TICKS = 260;
    public static final int ENERGY_PER_TICK = 30;
    public static final int AIR_PER_TICK = 2;
    public static final int BLAST_GAS_PER_TICK = 2;

    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            markUpdated();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == INPUT_SINTER_SLOT) {
                return stack.is(ModItems.IRON_METALLURGY_ITEMS.get("iron_sinter").get());
            }
            if (slot == INPUT_COKE_SLOT) {
                return stack.is(ModItems.IRON_METALLURGY_ITEMS.get("coke").get());
            }
            return false;
        }
    };
    private final IItemHandler itemInputPort = new RangedWrapper(inventory, INPUT_SINTER_SLOT, INPUT_COKE_SLOT + 1);
    private final IItemHandler itemOutputPort = new RangedWrapper(inventory, OUTPUT_PIG_IRON_SLOT, OUTPUT_SLAG_SLOT + 1);
    private final ManagedEnergyStorage energy = new ManagedEnergyStorage(64_000, 4_096, 0);
    private final FluidTank compressedAirTank = new FluidTank(8_000,
            stack -> stack.getFluid().isSame(ModFluids.FLUID_SETS.get("compressed_air").source.get())) {
        @Override
        protected void onContentsChanged() {
            markUpdated();
        }
    };
    private final FluidTank blastGasTank = new FluidTank(8_000,
            stack -> stack.getFluid().isSame(ModFluids.FLUID_SETS.get("iron_blast_furnace_gas").source.get())) {
        @Override
        protected void onContentsChanged() {
            markUpdated();
        }
    };
    private LazyOptional<IItemHandler> itemCapability = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();
    private boolean formed;
    private int progress;
    private int validationCooldown;
    private String lastDiagnosticKey = "gui.ultratech.multiblock.not_formed";

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> formed ? 1 : 0;
                case 1 -> progress;
                case 2 -> PROCESS_TICKS;
                case 3 -> energy.getEnergyStored();
                case 4 -> energy.getMaxEnergyStored();
                case 5 -> compressedAirTank.getFluidAmount();
                case 6 -> compressedAirTank.getCapacity();
                case 7 -> blastGasTank.getFluidAmount();
                case 8 -> blastGasTank.getCapacity();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 1) {
                progress = Math.max(0, Math.min(PROCESS_TICKS, value));
            }
        }

        @Override
        public int getCount() {
            return 9;
        }
    };

    public MultiblockControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MULTIBLOCK_CONTROLLER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MultiblockControllerBlockEntity controller) {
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

        if (!formed || !canProcess()) {
            if (!formed) {
                progress = 0;
            }
            return;
        }

        energy.extractInternal(ENERGY_PER_TICK);
        compressedAirTank.drain(new FluidStack(ModFluids.FLUID_SETS.get("compressed_air").source.get(), AIR_PER_TICK),
                IFluidHandler.FluidAction.EXECUTE);
        blastGasTank.fill(new FluidStack(ModFluids.FLUID_SETS.get("iron_blast_furnace_gas").source.get(), BLAST_GAS_PER_TICK),
                IFluidHandler.FluidAction.EXECUTE);
        progress++;
        if (progress >= PROCESS_TICKS) {
            completeProcess();
            progress = 0;
        }
        markUpdated();
    }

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

    public void disassemble() {
        if (!formed) {
            return;
        }
        formed = false;
        progress = 0;
        unlinkPorts();
        markUpdated();
    }

    public void onControllerRemoved() {
        unlinkPorts();
    }

    private MultiblockValidationResult validateStructure() {
        if (level == null || !(getBlockState().getBlock() instanceof MultiblockControllerBlock)) {
            return new MultiblockValidationResult(java.util.List.of());
        }
        return MultiblockStructureValidator.validate(level, worldPosition, facing(), definition());
    }

    private void linkPorts() {
        if (level == null) {
            return;
        }
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (!entry.requirement().isPort()) {
                continue;
            }
            BlockPos memberPos = definition().toWorldPos(worldPosition, facing(), entry.localPos());
            if (level.getBlockEntity(memberPos) instanceof MultiblockPortBlockEntity port) {
                port.setController(worldPosition);
            }
        }
    }

    private void unlinkPorts() {
        if (level == null) {
            return;
        }
        for (MultiblockPatternEntry entry : definition().entries()) {
            if (!entry.requirement().isPort()) {
                continue;
            }
            BlockPos memberPos = definition().toWorldPos(worldPosition, facing(), entry.localPos());
            if (level.getBlockEntity(memberPos) instanceof MultiblockPortBlockEntity port
                    && port.isLinkedTo(worldPosition)) {
                port.clearController();
            }
        }
    }

    private boolean canProcess() {
        ItemStack sinter = inventory.getStackInSlot(INPUT_SINTER_SLOT);
        ItemStack coke = inventory.getStackInSlot(INPUT_COKE_SLOT);
        if (!sinter.is(ModItems.IRON_METALLURGY_ITEMS.get("iron_sinter").get())
                || !coke.is(ModItems.IRON_METALLURGY_ITEMS.get("coke").get())
                || energy.getEnergyStored() < ENERGY_PER_TICK
                || compressedAirTank.getFluidAmount() < AIR_PER_TICK) {
            return false;
        }
        if (blastGasTank.fill(new FluidStack(ModFluids.FLUID_SETS.get("iron_blast_furnace_gas").source.get(), BLAST_GAS_PER_TICK),
                IFluidHandler.FluidAction.SIMULATE) < BLAST_GAS_PER_TICK) {
            return false;
        }
        return canFit(OUTPUT_PIG_IRON_SLOT, new ItemStack(ModItems.IRON_METALLURGY_ITEMS.get("pig_iron").get()))
                && canFit(OUTPUT_SLAG_SLOT, new ItemStack(ModItems.IRON_METALLURGY_ITEMS.get("blast_furnace_slag").get()));
    }

    private boolean canFit(int slot, ItemStack result) {
        ItemStack existing = inventory.getStackInSlot(slot);
        return existing.isEmpty() || (ItemStack.isSameItemSameTags(existing, result)
                && existing.getCount() + result.getCount() <= existing.getMaxStackSize());
    }

    private void completeProcess() {
        inventory.extractItem(INPUT_SINTER_SLOT, 1, false);
        inventory.extractItem(INPUT_COKE_SLOT, 1, false);
        insertOutput(OUTPUT_PIG_IRON_SLOT, new ItemStack(ModItems.IRON_METALLURGY_ITEMS.get("pig_iron").get()));
        insertOutput(OUTPUT_SLAG_SLOT, new ItemStack(ModItems.IRON_METALLURGY_ITEMS.get("blast_furnace_slag").get()));
    }

    private void insertOutput(int slot, ItemStack result) {
        ItemStack existing = inventory.getStackInSlot(slot);
        if (existing.isEmpty()) {
            inventory.setStackInSlot(slot, result);
        } else {
            existing.grow(result.getCount());
        }
    }

    private MultiblockDefinition definition() {
        return MultiblockRegistry.BLAST_FURNACE;
    }

    private Direction facing() {
        return getBlockState().getValue(MultiblockControllerBlock.FACING);
    }

    public boolean isFormed() {
        return formed;
    }

    public IItemHandler getPortItemHandler(MultiblockPortType portType) {
        return switch (portType) {
            case ITEM_INPUT -> itemInputPort;
            case ITEM_OUTPUT -> itemOutputPort;
            default -> inventory;
        };
    }

    public IEnergyStorage getPortEnergyStorage() {
        return energy;
    }

    public IFluidHandler getPortFluidHandler(MultiblockPortType portType) {
        return portType == MultiblockPortType.FLUID_OUTPUT ? blastGasTank : compressedAirTank;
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
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.multiblock_blast_furnace");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new MultiblockControllerMenu(containerId, inventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        itemCapability = LazyOptional.of(() -> inventory);
        energyCapability = LazyOptional.of(() -> energy);
        fluidCapability = LazyOptional.of(() -> compressedAirTank);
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
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return itemCapability.cast();
        }
        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("formed", formed);
        tag.putInt("progress", progress);
        tag.putInt("energy", energy.getEnergyStored());
        tag.put("inventory", inventory.serializeNBT());
        tag.put("compressed_air", compressedAirTank.writeToNBT(new CompoundTag()));
        tag.put("blast_gas", blastGasTank.writeToNBT(new CompoundTag()));
        tag.putString("diagnostic", lastDiagnosticKey);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        formed = tag.getBoolean("formed");
        progress = tag.getInt("progress");
        energy.setEnergy(tag.getInt("energy"));
        inventory.deserializeNBT(tag.getCompound("inventory"));
        compressedAirTank.readFromNBT(tag.getCompound("compressed_air"));
        blastGasTank.readFromNBT(tag.getCompound("blast_gas"));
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
}
