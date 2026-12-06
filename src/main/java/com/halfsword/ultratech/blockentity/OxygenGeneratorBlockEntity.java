package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.item.OxygenTankItem;
import com.halfsword.ultratech.menu.OxygenGeneratorMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class OxygenGeneratorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int ICE_SLOT = 0;
    public static final int TANK_SLOT = 1;
    public static final int SLOT_COUNT = 2;
    private static final int MAX_PROGRESS = 200;
    private static final int ENERGY_CAPACITY = 20_000;
    private static final int ENERGY_PER_TICK = 50;
    private static final int ENERGY_PER_CYCLE = ENERGY_PER_TICK * MAX_PROGRESS;

    private final ItemStackHandler itemHandler = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == ICE_SLOT ? stack.is(ModBlocks.WATER_ICE.get().asItem()) : stack.is(ModItems.OXYGEN_TANK.get());
        }
    };
    private final ManagedEnergyStorage energyStorage = new ManagedEnergyStorage(ENERGY_CAPACITY, 256, 0);

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private int progress;
    private int status;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> MAX_PROGRESS;
                case 2 -> status;
                case 3 -> oxygenInTank();
                case 4 -> energyStorage.getEnergyStored();
                case 5 -> energyStorage.getMaxEnergyStored();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                progress = value;
            } else if (index == 2) {
                status = value;
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public OxygenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OXYGEN_GENERATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OxygenGeneratorBlockEntity generator) {
        ItemStack ice = generator.itemHandler.getStackInSlot(ICE_SLOT);
        ItemStack tank = generator.itemHandler.getStackInSlot(TANK_SLOT);
        if (!ice.is(ModBlocks.WATER_ICE.get().asItem())) {
            if (generator.energyStorage.getEnergyStored() < ENERGY_PER_CYCLE) {
                generator.reset(1);
                return;
            }
        }
        if (!tank.is(ModItems.OXYGEN_TANK.get()) || OxygenTankItem.oxygen(tank) >= OxygenTankItem.CAPACITY) {
            generator.reset(2);
            return;
        }
        generator.status = 3;
        boolean hasIce = ice.is(ModBlocks.WATER_ICE.get().asItem());
        if (!hasIce && generator.energyStorage.extractInternal(ENERGY_PER_TICK) < ENERGY_PER_TICK) {
            generator.reset(4);
            return;
        }
        generator.progress++;
        if (generator.progress >= MAX_PROGRESS) {
            OxygenTankItem.fill(tank, 100);
            if (hasIce) {
                ice.shrink(1);
            }
            generator.progress = 0;
        }
        setChanged(level, pos, state);
    }

    private void reset(int status) {
        this.status = status;
        this.progress = 0;
        setChanged();
    }

    private int oxygenInTank() {
        ItemStack tank = itemHandler.getStackInSlot(TANK_SLOT);
        return tank.is(ModItems.OXYGEN_TANK.get()) ? OxygenTankItem.oxygen(tank) : 0;
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getData() {
        return data;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.oxygen_generator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new OxygenGeneratorMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
        lazyEnergy = LazyOptional.of(() -> energyStorage);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
        lazyEnergy.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("energy", energyStorage.getEnergyStored());
        tag.putInt("progress", progress);
        tag.putInt("status", status);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        energyStorage.setEnergy(tag.getInt("energy"));
        progress = tag.getInt("progress");
        status = tag.getInt("status");
    }
}
