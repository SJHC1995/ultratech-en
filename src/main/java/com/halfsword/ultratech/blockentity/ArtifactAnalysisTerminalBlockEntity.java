package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.menu.ArtifactAnalysisTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.ruins.RuinPlanet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class ArtifactAnalysisTerminalBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int DATA_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int SLOT_COUNT = 3;
    public static final int PROCESS_TICKS = 600;
    public static final int FE_PER_TICK = 50_000;

    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && isArtifact(stack.getItem());
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final ManagedEnergyStorage energy = new ManagedEnergyStorage(50_000_000, 500_000, 0);
    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();
    private int progress;
    private int status;

    public ArtifactAnalysisTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARTIFACT_ANALYSIS_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ArtifactAnalysisTerminalBlockEntity terminal) {
        if (level.isClientSide) {
            return;
        }
        ItemStack input = terminal.items.getStackInSlot(INPUT_SLOT);
        AnalysisResult result = terminal.resultFor(input.getItem());
        if (result == null) {
            terminal.progress = 0;
            terminal.status = 0;
            return;
        }
        if (!terminal.canOutput(result)) {
            terminal.status = 2;
            return;
        }
        if (terminal.energy.getEnergyStored() < FE_PER_TICK) {
            terminal.status = 3;
            return;
        }
        terminal.energy.extractInternal(FE_PER_TICK);
        terminal.progress++;
        terminal.status = 1;
        if (terminal.progress >= PROCESS_TICKS) {
            input.shrink(1);
            terminal.insertResult(result);
            terminal.progress = 0;
            terminal.status = 4;
        }
        terminal.setChanged();
    }

    private boolean canOutput(AnalysisResult result) {
        ItemStack data = items.getStackInSlot(DATA_SLOT);
        ItemStack purified = items.getStackInSlot(OUTPUT_SLOT);
        return (data.isEmpty() || (data.is(result.dataItem().get()) && data.getCount() < data.getMaxStackSize()))
                && (purified.isEmpty() || (purified.is(ModItems.REFINED_ARTIFACT_MATERIAL.get())
                && purified.getCount() < purified.getMaxStackSize()));
    }

    private void insertResult(AnalysisResult result) {
        ItemStack data = items.getStackInSlot(DATA_SLOT);
        if (data.isEmpty()) {
            items.setStackInSlot(DATA_SLOT, new ItemStack(result.dataItem().get()));
        } else {
            data.grow(1);
        }
        ItemStack purified = items.getStackInSlot(OUTPUT_SLOT);
        if (purified.isEmpty()) {
            items.setStackInSlot(OUTPUT_SLOT, new ItemStack(ModItems.REFINED_ARTIFACT_MATERIAL.get(), result.purifiedCount()));
        } else {
            purified.grow(result.purifiedCount());
        }
    }

    private static boolean isArtifact(Item item) {
        if (item == ModItems.UNANALYSED_ARTIFACT.get()) {
            return true;
        }
        for (RuinPlanet planet : RuinPlanet.values()) {
            if (planet.artifacts().stream().anyMatch(entry -> entry.get() == item)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private AnalysisResult resultFor(Item item) {
        if (item == ModItems.UNANALYSED_ARTIFACT.get()) {
            return new AnalysisResult(ModItems.RESEARCH_DATA_ITEMS.get(25), 1);
        }
        if (matches(item, RuinPlanet.MOON)) {
            return new AnalysisResult(ModItems.RESEARCH_DATA_ITEMS.get(25), 2);
        }
        if (matches(item, RuinPlanet.MARS)) {
            return new AnalysisResult(ModItems.RESEARCH_DATA_ITEMS.get(26), 2);
        }
        if (matches(item, RuinPlanet.MERCURY) || matches(item, RuinPlanet.IO)) {
            return new AnalysisResult(ModItems.RESEARCH_DATA_ITEMS.get(27), 2);
        }
        if (matches(item, RuinPlanet.CERES)) {
            return new AnalysisResult(ModItems.RESEARCH_DATA_ITEMS.get(27), 1);
        }
        if (matches(item, RuinPlanet.PLUTO)) {
            return new AnalysisResult(ModItems.RESEARCH_DATA_ITEMS.get(29), 3);
        }
        return null;
    }

    private static boolean matches(Item item, RuinPlanet planet) {
        return planet.artifacts().stream().anyMatch(entry -> entry.get() == item);
    }

    public ItemStackHandler items() {
        return items;
    }

    public int progress() {
        return progress;
    }

    public int energyStored() {
        return energy.getEnergyStored();
    }

    public int status() {
        return status;
    }

    public ContainerData data() {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> progress;
                    case 1 -> PROCESS_TICKS;
                    case 2 -> energy.getEnergyStored();
                    case 3 -> energy.getMaxEnergyStored();
                    case 4 -> status;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 5;
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.artifact_analysis_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ArtifactAnalysisTerminalMenu(containerId, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", items.serializeNBT());
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("progress", progress);
        tag.putInt("status", status);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("items"));
        energy.setEnergy(tag.getInt("energy"));
        progress = tag.getInt("progress");
        status = tag.getInt("status");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable net.minecraft.core.Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            if (!energyCapability.isPresent()) {
                energyCapability = LazyOptional.of(() -> energy);
            }
            return energyCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    private record AnalysisResult(net.minecraftforge.registries.RegistryObject<Item> dataItem, int purifiedCount) {
    }
}
