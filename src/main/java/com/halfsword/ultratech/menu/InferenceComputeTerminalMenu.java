package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.InferenceComputeTerminalBlockEntity;
import com.halfsword.ultratech.item.ComputeProcessorItem;
import com.halfsword.ultratech.item.ComputeStorageItem;
import com.halfsword.ultratech.item.CreativeComputeProcessorItem;
import com.halfsword.ultratech.item.CreativeComputeStorageItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

import java.util.UUID;

public class InferenceComputeTerminalMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = InferenceComputeTerminalBlockEntity.SLOT_COUNT;
    private final InferenceComputeTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public InferenceComputeTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(14));
    }

    public InferenceComputeTerminalMenu(int containerId, Inventory playerInventory, InferenceComputeTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private InferenceComputeTerminalMenu(int containerId, Inventory playerInventory, InferenceComputeTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.INFERENCE_COMPUTE_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static InferenceComputeTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof InferenceComputeTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Inference compute terminal block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(blockEntity.items(), InferenceComputeTerminalBlockEntity.PROCESSOR_SLOT, 50, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof ComputeProcessorItem || stack.getItem() instanceof CreativeComputeProcessorItem;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.items(), InferenceComputeTerminalBlockEntity.STORAGE_SLOT, 82, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof ComputeStorageItem || stack.getItem() instanceof CreativeComputeStorageItem;
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 142 + column * 18, 153 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 142 + column * 18, 211));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(source, MACHINE_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (source.getItem() instanceof ComputeProcessorItem || source.getItem() instanceof CreativeComputeProcessorItem) {
            if (!moveItemStackTo(source, InferenceComputeTerminalBlockEntity.PROCESSOR_SLOT, InferenceComputeTerminalBlockEntity.PROCESSOR_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (source.getItem() instanceof ComputeStorageItem || source.getItem() instanceof CreativeComputeStorageItem) {
            if (!moveItemStackTo(source, InferenceComputeTerminalBlockEntity.STORAGE_SLOT, InferenceComputeTerminalBlockEntity.STORAGE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, MACHINE_SLOT_COUNT, slots.size(), false)) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.INFERENCE_COMPUTE_TERMINAL.get());
    }

    public String storedDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(0), data.get(1)); }
    public String capacityDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(2), data.get(3)); }
    public String productionDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(4), data.get(5)); }
    public String requestDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(10), data.get(11)); }
    public String demandDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(12), data.get(13)); }
    public int energy() { return data.get(6); }
    public int maxEnergy() { return data.get(7); }
    public String energyDisplay() { return ComputeBroadcastTerminalMenu.formatFe(energy()); }
    public String maxEnergyDisplay() { return ComputeBroadcastTerminalMenu.formatFe(maxEnergy()); }
    public int storedScaled(int width) {
        double cap = ComputeBroadcastTerminalMenu.compactAsDouble(data.get(2), data.get(3));
        return cap <= 0 ? 0 : (int) Math.min(width, ComputeBroadcastTerminalMenu.compactAsDouble(data.get(0), data.get(1)) * width / cap);
    }
    public int outputScaled(int width) {
        double requested = ComputeBroadcastTerminalMenu.compactAsDouble(data.get(10), data.get(11));
        double produced = ComputeBroadcastTerminalMenu.compactAsDouble(data.get(4), data.get(5));
        return requested <= 0 ? 0 : (int) Math.min(width, produced * width / requested);
    }
    public int energyScaled(int width) {
        return maxEnergy() <= 0 ? 0 : Math.min(width, energy() * width / maxEnergy());
    }

    public int processorDurabilityPercent() { return data.get(8); }
    public int storageDurabilityPercent() { return data.get(9); }
}
