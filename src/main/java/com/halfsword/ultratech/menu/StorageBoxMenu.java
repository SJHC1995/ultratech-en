package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.StorageBoxBlockEntity;
import com.halfsword.ultratech.content.StorageBoxTier;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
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
import net.minecraftforge.items.ItemStackHandler;

public class StorageBoxMenu extends AbstractContainerMenu {
    private final StorageBoxBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public StorageBoxMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(2));
    }

    public StorageBoxMenu(int containerId, Inventory playerInventory, StorageBoxBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, new ContainerData() {
            @Override public int get(int index) { return index == 0 ? blockEntity.page() : blockEntity.tier().pages(); }
            @Override public void set(int index, int value) { if (index == 0) blockEntity.setPage(value); }
            @Override public int getCount() { return 2; }
        });
    }

    private StorageBoxMenu(int containerId, Inventory playerInventory, StorageBoxBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.STORAGE_BOX.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new PageSlot(blockEntity.items(), row * 9 + col, 8 + col * 18, 18 + row * 18));
            }
        }
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static StorageBoxBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity be = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (be instanceof StorageBoxBlockEntity box) return box;
        throw new IllegalStateException("Storage box block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory inv) {
        for (int row = 0; row < 3; ++row) for (int col = 0; col < 9; ++col) addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
    }

    private void addPlayerHotbar(Inventory inv) {
        for (int col = 0; col < 9; ++col) addSlot(new Slot(inv, col, 8 + col * 18, 198));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) blockEntity.previousPage();
        if (id == 1) blockEntity.nextPage();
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
        int boxEnd = StorageBoxTier.SLOTS_PER_PAGE;
        int inventoryEnd = boxEnd + 27;
        if (index < boxEnd) {
            if (!moveItemStackTo(source, boxEnd, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, boxEnd, false)) {
            if (index < inventoryEnd) {
                if (!moveItemStackTo(source, inventoryEnd, slots.size(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(source, boxEnd, inventoryEnd, false)) {
                return ItemStack.EMPTY;
            }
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.STORAGE_BOX_BLOCKS.get(blockEntity.tier().id()).get());
    }

    public int page() { return data.get(0); }
    public int pages() { return Math.max(1, data.get(1)); }

    private int absoluteSlot(int pageSlot) {
        return page() * StorageBoxTier.SLOTS_PER_PAGE + pageSlot;
    }

    private class PageSlot extends Slot {
        private final ItemStackHandler handler;
        private final int pageSlot;
        PageSlot(ItemStackHandler handler, int pageSlot, int x, int y) {
            super(new SimpleContainer(0), pageSlot, x, y);
            this.handler = handler;
            this.pageSlot = pageSlot;
        }
        private int real() { return absoluteSlot(pageSlot); }
        @Override public ItemStack getItem() { return handler.getStackInSlot(real()); }
        @Override public void set(ItemStack stack) { handler.setStackInSlot(real(), stack); setChanged(); }
        @Override public ItemStack remove(int amount) { return handler.extractItem(real(), amount, false); }
        @Override public boolean mayPlace(ItemStack stack) { return handler.isItemValid(real(), stack); }
        @Override public int getMaxStackSize() { return 64; }
        @Override public void setChanged() { blockEntity.setChanged(); }
    }
}
