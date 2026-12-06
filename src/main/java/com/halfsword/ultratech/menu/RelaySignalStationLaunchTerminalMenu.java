package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ProbeLaunchTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.RelaySignalStationLaunchTerminalBlockEntity;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.item.RelaySignalStationItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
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
import net.minecraftforge.items.SlotItemHandler;

import java.util.UUID;

public class RelaySignalStationLaunchTerminalMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = RelaySignalStationLaunchTerminalBlockEntity.SLOT_COUNT;
    private static final int RELAY_COUNT_BASE = 3;
    private static final int RELAY_COUNT_SLOTS = SpaceBody.IMPLEMENTED.size() + 1;
    private static final int RELAY_DETAIL_BASE = RELAY_COUNT_BASE + RELAY_COUNT_SLOTS;
    private static final int DATA_SLOT_COUNT = RELAY_DETAIL_BASE + 10;
    private final RelaySignalStationLaunchTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public RelaySignalStationLaunchTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(DATA_SLOT_COUNT));
    }

    public RelaySignalStationLaunchTerminalMenu(int containerId, Inventory playerInventory, RelaySignalStationLaunchTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private RelaySignalStationLaunchTerminalMenu(int containerId, Inventory playerInventory, RelaySignalStationLaunchTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static RelaySignalStationLaunchTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof RelaySignalStationLaunchTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Relay signal station launch terminal block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(blockEntity.items(), RelaySignalStationLaunchTerminalBlockEntity.RELAY_SLOT, 50, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof RelaySignalStationItem;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.items(), RelaySignalStationLaunchTerminalBlockEntity.FUEL_SLOT, 82, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ProbeLaunchTerminalBlockEntity.fuelTicks(stack) > 0;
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
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (id == 1) {
                blockEntity.cycleTarget(serverPlayer);
            } else {
                blockEntity.launch(serverPlayer);
            }
            broadcastChanges();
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
        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(source, MACHINE_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (source.getItem() instanceof RelaySignalStationItem) {
            if (!moveItemStackTo(source, RelaySignalStationLaunchTerminalBlockEntity.RELAY_SLOT, RelaySignalStationLaunchTerminalBlockEntity.RELAY_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (ProbeLaunchTerminalBlockEntity.fuelTicks(source) > 0) {
            if (!moveItemStackTo(source, RelaySignalStationLaunchTerminalBlockEntity.FUEL_SLOT, RelaySignalStationLaunchTerminalBlockEntity.FUEL_SLOT + 1, false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get());
    }

    public int selectedTarget() { return data.get(0); }
    public int status() { return data.get(1); }
    public boolean targetEligible() { return data.get(2) > 0; }
    public int relayCount(int target) { return data.get(Math.max(0, Math.min(RELAY_COUNT_SLOTS - 1, target)) + RELAY_COUNT_BASE); }
    public int fuelHeat() { return data.get(RELAY_DETAIL_BASE); }
    public int launchFuelCost() { return data.get(RELAY_DETAIL_BASE + 1); }
    public String launchComputeCostDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(RELAY_DETAIL_BASE + 2), data.get(RELAY_DETAIL_BASE + 3)); }
    public String computeStoredDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(RELAY_DETAIL_BASE + 4), data.get(RELAY_DETAIL_BASE + 5)); }
    public String computeCapacityDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(RELAY_DETAIL_BASE + 6), data.get(RELAY_DETAIL_BASE + 7)); }
    public int insertedRelayTier() { return data.get(RELAY_DETAIL_BASE + 8); }
    public int minRelayTier() { return data.get(RELAY_DETAIL_BASE + 9); }
}
