package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WaterPoweredConveyorBlockEntity extends BlockEntity {
    private final ConveyorEnergyStorage energy = new ConveyorEnergyStorage(1_000, 32, 0);
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0;
        }
    };
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.empty();
    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();
    private int transferCooldown;

    public WaterPoweredConveyorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATER_POWERED_CONVEYOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterPoweredConveyorBlockEntity conveyor) {
        if (conveyor.transferCooldown > 0) {
            conveyor.transferCooldown--;
            return;
        }
        conveyor.transferCooldown = 20;
        if (conveyor.energy.getEnergyStored() > 0) {
            conveyor.energy.extractEnergyInternal(1);
            conveyor.transferOneItem();
            setChanged(level, pos, state);
        }
    }

    private void transferOneItem() {
        ItemStack input = items.extractItem(0, 1, true);
        if (input.isEmpty()) {
            return;
        }
        ItemStack remaining = items.insertItem(1, input.copy(), true);
        if (remaining.isEmpty()) {
            ItemStack extracted = items.extractItem(0, 1, false);
            items.insertItem(1, extracted, false);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyEnergy = LazyOptional.of(() -> energy);
        lazyItems = LazyOptional.of(() -> items);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyItems.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItems.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", items.serializeNBT());
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("transfer_cooldown", transferCooldown);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("items"));
        energy.setEnergy(tag.getInt("energy"));
        transferCooldown = tag.getInt("transfer_cooldown");
    }

    private static class ConveyorEnergyStorage extends EnergyStorage {
        ConveyorEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }

        void setEnergy(int value) {
            energy = Math.max(0, Math.min(capacity, value));
        }

        void extractEnergyInternal(int amount) {
            energy = Math.max(0, energy - Math.max(0, amount));
        }
    }
}
