package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.AdvancedKineticBufferBlockEntity;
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

public class AdvancedKineticBufferMenu extends AbstractContainerMenu {
    private final AdvancedKineticBufferBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public AdvancedKineticBufferMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(11));
    }

    public AdvancedKineticBufferMenu(int containerId, Inventory playerInventory, AdvancedKineticBufferBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getBufferData());
    }

    private AdvancedKineticBufferMenu(int containerId, Inventory playerInventory, AdvancedKineticBufferBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.ADVANCED_KINETIC_BUFFER.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static AdvancedKineticBufferBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof AdvancedKineticBufferBlockEntity buffer) {
            return buffer;
        }
        throw new IllegalStateException("Advanced kinetic buffer block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 92 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 150));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        blockEntity.handleMenuButton(id);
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
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player,
                ModBlocks.ADVANCED_KINETIC_BUFFER.get());
    }

    public int storedSu() { return data.get(0); }
    public int capacitySu() { return data.get(1); }
    public int inputMilliSu() { return data.get(2); }
    public int outputMilliSu() { return data.get(3); }
    public int sideMode(int ordinal) { return data.get(4 + ordinal); }
    public boolean full() { return data.get(10) != 0; }

    public int storedScaled(int width) {
        return capacitySu() == 0 ? 0 : Math.min(width, storedSu() * width / capacitySu());
    }

    public int rateScaled(int width, int milliSu) {
        return Math.min(width, milliSu * width / 100_000);
    }
}
