package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.WaterWheelBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WaterWheelMenu extends AbstractContainerMenu {
    private final WaterWheelBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public WaterWheelMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(13));
    }

    public WaterWheelMenu(int containerId, Inventory playerInventory, WaterWheelBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private WaterWheelMenu(int containerId, Inventory playerInventory, WaterWheelBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.WATER_WHEEL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static WaterWheelBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof WaterWheelBlockEntity wheel) {
            return wheel;
        }
        throw new IllegalStateException("Water wheel block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 86 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 144));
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
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.STAGE_MACHINES.get("water_wheel").get());
    }

    public int speedLevel() { return data.get(0); }
    public int immersionDepth() { return data.get(1); }
    public int outputSu() { return data.get(2) / 1000; }
    public int outputMilliSu() { return data.get(2); }
    public int deliveredMilliSu() { return data.get(3); }
    public int realtimeEnergy() { return data.get(3) / 1000; }
    public boolean working() { return data.get(4) != 0; }
    public int energyScaled(int width) {
        int max = data.get(5);
        return max == 0 ? 0 : Math.min(width, data.get(2) * width / max);
    }
    public int maintenancePercent() { return data.get(6); }
    public boolean connected() { return data.get(7) != 0; }
    public boolean idling() { return data.get(8) != 0; }
    public int targetType() { return data.get(9); }
    public int flowScore() { return data.get(10); }
    public int auxiliaryKindOrdinal() { return data.get(11); }
    public int auxiliaryMultiplierBps() { return data.get(12); }
    public String flowDirectionKey() {
        if (flowScore() > 0) {
            return "state.ultratech.water_wheel.forward";
        }
        if (flowScore() < 0) {
            return "state.ultratech.water_wheel.reverse";
        }
        if (immersionDepth() > 0) {
            return "state.ultratech.water_wheel.opposed";
        }
        return "state.ultratech.water_wheel.none";
    }
}
