package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ProbeTransceiverTerminalBlockEntity;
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

import java.util.UUID;

public class ProbeTransceiverTerminalMenu extends AbstractContainerMenu {
    private static final int DATA_SLOT_COUNT = 16;
    private final ProbeTransceiverTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ProbeTransceiverTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(DATA_SLOT_COUNT));
    }

    public ProbeTransceiverTerminalMenu(int containerId, Inventory playerInventory, ProbeTransceiverTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private ProbeTransceiverTerminalMenu(int containerId, Inventory playerInventory, ProbeTransceiverTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.PROBE_TRANSCEIVER_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static ProbeTransceiverTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ProbeTransceiverTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Probe transceiver terminal block entity was missing on client menu open");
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
        if (index < 27) {
            if (!moveItemStackTo(source, 27, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, 27, false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PROBE_TRANSCEIVER_TERMINAL.get());
    }

    public int status() { return data.get(0); }
    public int body() { return data.get(1); }
    public int progress() { return data.get(2); }
    public int signal() { return data.get(3); }
    public int lastAdvance() { return data.get(4); }
    public int probeStatus() { return data.get(5); }
    public int phase() { return data.get(6); }
    public int lastEvent() { return data.get(7); }
    public int hullDurability() { return data.get(8); }
    public int antennaDurability() { return data.get(9); }
    public int engineDurability() { return data.get(10); }
    public int sensorDurability() { return data.get(11); }
    public String computeStoredDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(12), data.get(13)); }
    public String computeCapacityDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(14), data.get(15)); }
}
