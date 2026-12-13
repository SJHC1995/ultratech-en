package com.halfsword.ultratech.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Shared menu plumbing for machine inventories. The first four synchronized
 * data slots are reserved for progress, max progress, stored FE, and FE capacity.
 */
public abstract class BaseMachineContainer extends AbstractContainerMenu {
    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_ENERGY = 2;
    public static final int DATA_MAX_ENERGY = 3;
    public static final int INPUT_X = 26;
    public static final int OUTPUT_X = 134;
    public static final int GRID_Y = 28;

    private final ContainerData data;

    protected BaseMachineContainer(@Nullable MenuType<?> type, int containerId, ContainerData data) {
        super(type, containerId);
        this.data = data;
        addDataSlots(data);
    }

    protected final void addStandardPlayerInventory(Inventory inventory) {
        addStandardPlayerInventory(inventory, 84);
    }

    protected final void addStandardPlayerInventory(Inventory inventory, int top) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, top + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, top + 58));
        }
    }

    protected final void addInputGrid(IItemHandler handler, int firstSlot, int count) {
        addMachineGrid(handler, firstSlot, count, INPUT_X, GRID_Y, true);
    }

    protected final void addOutputGrid(IItemHandler handler, int firstSlot, int count) {
        addMachineGrid(handler, firstSlot, count, OUTPUT_X, GRID_Y, false);
    }

    protected final void addMachineGrid(IItemHandler handler, int firstSlot, int count, int x, int y, boolean input) {
        for (int index = 0; index < count; index++) {
            int slot = firstSlot + index;
            int slotX = x + (index % 3) * 18;
            int slotY = y + (index / 3) * 18;
            addSlot(new SlotItemHandler(handler, slot, slotX, slotY) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return input && super.mayPlace(stack);
                }
            });
        }
    }

    protected final int dataValue(int index) {
        return index >= 0 && index < data.getCount() ? data.get(index) : 0;
    }

    public int progressScaled(int width) {
        int maximum = dataValue(DATA_MAX_PROGRESS);
        return maximum <= 0 ? 0 : Math.max(0, Math.min(width, dataValue(DATA_PROGRESS) * width / maximum));
    }

    public int energyScaled(int width) {
        int maximum = dataValue(DATA_MAX_ENERGY);
        return maximum <= 0 ? 0 : Math.max(0, Math.min(width, dataValue(DATA_ENERGY) * width / maximum));
    }

    public int progressPercent() {
        int maximum = dataValue(DATA_MAX_PROGRESS);
        return maximum <= 0 ? 0 : Math.max(0, Math.min(100, dataValue(DATA_PROGRESS) * 100 / maximum));
    }

    public int storedEnergy() {
        return dataValue(DATA_ENERGY);
    }

    public int energyCapacity() {
        return dataValue(DATA_MAX_ENERGY);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
