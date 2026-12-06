package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ProbeMonitorTerminalBlockEntity;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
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

public class ProbeMonitorTerminalMenu extends AbstractContainerMenu {
    private static final int RELAY_COUNT_BASE = 22;
    private static final int THREAD_DATA_BASE = RELAY_COUNT_BASE + SpaceBody.IMPLEMENTED.size();
    private static final int DATA_SLOT_COUNT = THREAD_DATA_BASE + 5;
    private final ProbeMonitorTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ProbeMonitorTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(DATA_SLOT_COUNT));
    }

    public ProbeMonitorTerminalMenu(int containerId, Inventory playerInventory, ProbeMonitorTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private ProbeMonitorTerminalMenu(int containerId, Inventory playerInventory, ProbeMonitorTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.PROBE_MONITOR_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static ProbeMonitorTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ProbeMonitorTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Probe monitor terminal block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 24 + column * 18, 164 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 24 + column * 18, 222));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            blockEntity.selectBody(serverPlayer, id);
        }
        return true;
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PROBE_MONITOR_TERMINAL.get());
    }

    public int body() { return data.get(0); }
    public int status() { return data.get(1); }
    public int progress() { return data.get(2); }
    public int signal() { return data.get(3); }
    public int x() { return data.get(4); }
    public int y() { return data.get(5); }
    public int z() { return data.get(6); }
    public int ticks() { return data.get(7); }
    public int phase() { return data.get(8); }
    public int lastEvent() { return data.get(9); }
    public int hullDurability() { return data.get(10); }
    public int antennaDurability() { return data.get(11); }
    public int engineDurability() { return data.get(12); }
    public int sensorDurability() { return data.get(13); }
    public String computeStoredDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(14), data.get(15)); }
    public String computeCapacityDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(16), data.get(17)); }
    public int linkStatus() { return data.get(18); }
    public int originRelayCount() { return data.get(19); }
    public int earthRelayCount() { return originRelayCount(); }
    public int targetRelayCount() { return data.get(20); }
    public int selectedBody() { return data.get(21); }
    public boolean isOverviewPage() { return selectedBody() < 0; }
    public int relayCount(int body) {
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        return data.get(RELAY_COUNT_BASE + clamped);
    }
    public int activeBody() { return data.get(THREAD_DATA_BASE); }
    public boolean hasSelectedProbe() { return data.get(THREAD_DATA_BASE + 1) > 0; }
    public int activeThreadCount() { return data.get(THREAD_DATA_BASE + 2); }
    public int maxActiveThreads() { return data.get(THREAD_DATA_BASE + 3); }
    public int activeBodyMask() { return data.get(THREAD_DATA_BASE + 4); }
    public boolean bodyActive(int body) {
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        return (activeBodyMask() & (1 << clamped)) != 0;
    }
}
