package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ProbeLaunchTerminalBlockEntity;
import com.halfsword.ultratech.item.PlanetaryProbeItem;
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
import net.minecraftforge.items.SlotItemHandler;

import java.util.UUID;

public class ProbeLaunchTerminalMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = ProbeLaunchTerminalBlockEntity.SLOT_COUNT;
    private static final int DATA_SLOT_COUNT = 16;
    private final ProbeLaunchTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ProbeLaunchTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(DATA_SLOT_COUNT));
    }

    public ProbeLaunchTerminalMenu(int containerId, Inventory playerInventory, ProbeLaunchTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private ProbeLaunchTerminalMenu(int containerId, Inventory playerInventory, ProbeLaunchTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.PROBE_LAUNCH_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static ProbeLaunchTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ProbeLaunchTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Probe launch terminal block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(blockEntity.items(), ProbeLaunchTerminalBlockEntity.PROBE_SLOT, 50, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof PlanetaryProbeItem;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.items(), ProbeLaunchTerminalBlockEntity.FUEL_SLOT, 82, 58) {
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
            blockEntity.launch(serverPlayer);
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
        } else if (source.getItem() instanceof PlanetaryProbeItem) {
            if (!moveItemStackTo(source, ProbeLaunchTerminalBlockEntity.PROBE_SLOT, ProbeLaunchTerminalBlockEntity.PROBE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (ProbeLaunchTerminalBlockEntity.fuelTicks(source) > 0) {
            if (!moveItemStackTo(source, ProbeLaunchTerminalBlockEntity.FUEL_SLOT, ProbeLaunchTerminalBlockEntity.FUEL_SLOT + 1, false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.PROBE_LAUNCH_TERMINAL.get());
    }

    public int selectedBody() { return data.get(0); }
    public int status() { return data.get(1); }
    public int progress() { return data.get(2); }
    public int signal() { return data.get(3); }
    public int probeBody() { return data.get(4); }
    public int probeStatus() { return data.get(5); }
    public String computeStoredDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(6), data.get(7)); }
    public String computeCapacityDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(8), data.get(9)); }
    public String launchComputeCostDisplay() { return ComputeBroadcastTerminalMenu.formatCompact(data.get(10), data.get(11)); }
    public int launchFuelCost() { return data.get(12); }
    public int fuelHeat() { return data.get(13); }
    public int insertedProbeTier() { return data.get(14); }
    public int minProbeTier() { return data.get(15); }
}
