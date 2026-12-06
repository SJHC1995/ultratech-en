package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.CeresIceDrillBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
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

public class CeresIceDrillMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = CeresIceDrillBlockEntity.SLOT_COUNT;
    private static final int DATA_COUNT = 5;
    private final CeresIceDrillBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public CeresIceDrillMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(DATA_COUNT));
    }

    public CeresIceDrillMenu(int containerId, Inventory playerInventory, CeresIceDrillBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.data());
    }

    private CeresIceDrillMenu(int containerId, Inventory playerInventory, CeresIceDrillBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.CERES_ICE_DRILL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static CeresIceDrillBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof CeresIceDrillBlockEntity drill) {
            return drill;
        }
        throw new IllegalStateException("Ceres ice drill block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(blockEntity.items(), CeresIceDrillBlockEntity.BIT_SLOT, 45, 42) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.CERES_ICE_DRILL_BIT.get());
            }
        });
        addSlot(new SlotItemHandler(blockEntity.items(), CeresIceDrillBlockEntity.OUTPUT_SLOT, 116, 42) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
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
        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(source, MACHINE_SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (source.is(ModItems.CERES_ICE_DRILL_BIT.get())) {
            if (!moveItemStackTo(source, CeresIceDrillBlockEntity.BIT_SLOT, CeresIceDrillBlockEntity.BIT_SLOT + 1, false)) {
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, ModBlocks.CERES_ICE_DRILL.get());
    }

    public int progress() {
        return data.get(0);
    }

    public int maxProgress() {
        return data.get(1);
    }

    public int energy() {
        return data.get(2);
    }

    public int maxEnergy() {
        return data.get(3);
    }

    public int status() {
        return data.get(4);
    }

    public int progressScaled(int width) {
        return maxProgress() <= 0 ? 0 : Math.min(width, progress() * width / maxProgress());
    }

    public int energyScaled(int width) {
        return maxEnergy() <= 0 ? 0 : Math.min(width, energy() * width / maxEnergy());
    }
}
