package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.MultiblockControllerBlockEntity;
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

public class MultiblockControllerMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = 4;
    private final MultiblockControllerBlockEntity controller;
    private final Level level;
    private final ContainerData data;

    public MultiblockControllerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getController(playerInventory, extraData), new SimpleContainerData(9));
    }

    public MultiblockControllerMenu(int containerId, Inventory playerInventory, MultiblockControllerBlockEntity controller) {
        this(containerId, playerInventory, controller, controller.getData());
    }

    private MultiblockControllerMenu(int containerId, Inventory playerInventory, MultiblockControllerBlockEntity controller,
                                     ContainerData data) {
        super(ModMenuTypes.MULTIBLOCK_CONTROLLER.get(), containerId);
        this.controller = controller;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static MultiblockControllerBlockEntity getController(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof MultiblockControllerBlockEntity controller) {
            return controller;
        }
        throw new IllegalStateException("Multiblock controller block entity was missing when opening its menu");
    }

    private void addMachineSlots() {
        addSlot(new SlotItemHandler(controller.getInventory(), MultiblockControllerBlockEntity.INPUT_SINTER_SLOT, 28, 31));
        addSlot(new SlotItemHandler(controller.getInventory(), MultiblockControllerBlockEntity.INPUT_COKE_SLOT, 28, 57));
        addSlot(new SlotItemHandler(controller.getInventory(), MultiblockControllerBlockEntity.OUTPUT_PIG_IRON_SLOT, 128, 31) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(controller.getInventory(), MultiblockControllerBlockEntity.OUTPUT_SLAG_SLOT, 128, 57) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 112 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory inventory) {
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 170));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (!source.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack sourceStack = source.getItem();
        ItemStack copy = sourceStack.copy();
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(sourceStack, MACHINE_SLOTS, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(sourceStack, 0, 2, false)) {
            return ItemStack.EMPTY;
        }
        if (sourceStack.isEmpty()) {
            source.set(ItemStack.EMPTY);
        } else {
            source.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, controller.getBlockPos()), player,
                ModBlocks.MULTIBLOCK_BLAST_FURNACE_CONTROLLER.get());
    }

    public boolean formed() {
        return data.get(0) != 0;
    }

    public int progressScaled(int width) {
        return data.get(2) <= 0 ? 0 : data.get(1) * width / data.get(2);
    }

    public int progressPercent() {
        return data.get(2) <= 0 ? 0 : data.get(1) * 100 / data.get(2);
    }

    public int energyScaled(int width) {
        return data.get(4) <= 0 ? 0 : data.get(3) * width / data.get(4);
    }

    public int airScaled(int width) {
        return data.get(6) <= 0 ? 0 : data.get(5) * width / data.get(6);
    }

    public int energy() {
        return data.get(3);
    }

    public int energyCapacity() {
        return data.get(4);
    }

    public int compressedAir() {
        return data.get(5);
    }

    public int compressedAirCapacity() {
        return data.get(6);
    }

    public int blastFurnaceGas() {
        return data.get(7);
    }

    public int blastFurnaceGasCapacity() {
        return data.get(8);
    }
}
