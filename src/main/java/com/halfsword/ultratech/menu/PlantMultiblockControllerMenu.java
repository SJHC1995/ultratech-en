package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.PlantMultiblockControllerBlockEntity;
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

public class PlantMultiblockControllerMenu extends AbstractContainerMenu {
    private final PlantMultiblockControllerBlockEntity controller;
    private final Level level;
    private final ContainerData data;

    public PlantMultiblockControllerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, controller(playerInventory, extraData), new SimpleContainerData(10));
    }

    public PlantMultiblockControllerMenu(int containerId, Inventory playerInventory,
                                         PlantMultiblockControllerBlockEntity controller) {
        this(containerId, playerInventory, controller, controller.getData());
    }

    private PlantMultiblockControllerMenu(int containerId, Inventory playerInventory,
                                          PlantMultiblockControllerBlockEntity controller, ContainerData data) {
        super(ModMenuTypes.PLANT_MULTIBLOCK_CONTROLLER.get(), containerId);
        this.controller = controller;
        this.level = playerInventory.player.level();
        this.data = data;
        addMachineSlots();
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static PlantMultiblockControllerBlockEntity controller(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof PlantMultiblockControllerBlockEntity controller) {
            return controller;
        }
        throw new IllegalStateException("Plant multiblock controller was missing when opening its menu");
    }

    private void addMachineSlots() {
        for (int slot = 0; slot < PlantMultiblockControllerBlockEntity.INPUT_COUNT; slot++) {
            addSlot(new SlotItemHandler(controller.getInventory(), slot, 25, 26 + slot * 22));
        }
        for (int slot = 0; slot < PlantMultiblockControllerBlockEntity.OUTPUT_COUNT; slot++) {
            int index = PlantMultiblockControllerBlockEntity.OUTPUT_START + slot;
            addSlot(new SlotItemHandler(controller.getInventory(), index, 133, 26 + slot * 22) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 114 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory inventory) {
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 172));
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
        if (index < PlantMultiblockControllerBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(sourceStack, PlantMultiblockControllerBlockEntity.SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(sourceStack, PlantMultiblockControllerBlockEntity.INPUT_START,
                PlantMultiblockControllerBlockEntity.OUTPUT_START, false)) {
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
        return ModBlocks.INDUSTRIAL_PROCESS_MACHINES.values().stream().anyMatch(block ->
                stillValid(ContainerLevelAccess.create(level, controller.getBlockPos()), player, block.get()));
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

    public int inputFluidScaled(int width) {
        return data.get(6) <= 0 ? 0 : data.get(5) * width / data.get(6);
    }

    public int outputFluidScaled(int width) {
        return data.get(8) <= 0 ? 0 : data.get(7) * width / data.get(8);
    }

    public int energy() {
        return data.get(3);
    }

    public int energyCapacity() {
        return data.get(4);
    }

    public int inputFluid() {
        return data.get(5);
    }

    public int inputFluidCapacity() {
        return data.get(6);
    }

    public int outputFluid() {
        return data.get(7);
    }

    public int outputFluidCapacity() {
        return data.get(8);
    }

    public int energyPerTick() {
        return data.get(9);
    }
}
