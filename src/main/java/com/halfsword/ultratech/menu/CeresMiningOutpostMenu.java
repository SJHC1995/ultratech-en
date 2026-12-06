package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.CeresMiningOutpostBlockEntity;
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

public class CeresMiningOutpostMenu extends AbstractContainerMenu {
    private static final int DATA_COUNT = 3;
    private final CeresMiningOutpostBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public CeresMiningOutpostMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(DATA_COUNT));
    }

    public CeresMiningOutpostMenu(int containerId, Inventory playerInventory, CeresMiningOutpostBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.data());
    }

    private CeresMiningOutpostMenu(int containerId, Inventory playerInventory, CeresMiningOutpostBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.CERES_MINING_OUTPOST.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static CeresMiningOutpostBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof CeresMiningOutpostBlockEntity outpost) {
            return outpost;
        }
        throw new IllegalStateException("Ceres mining outpost block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 96 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 154));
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.CERES_MINING_OUTPOST.get());
    }

    public int amount() {
        return data.get(0);
    }

    public int capacity() {
        return data.get(1);
    }

    public int status() {
        return data.get(2);
    }

    public int tankScaled(int height) {
        return capacity() <= 0 ? 0 : Math.min(height, (int) ((long) amount() * height / capacity()));
    }
}
