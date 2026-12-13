package com.halfsword.ultratech.util;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Shared packing for internal machine output slots, which reject external input.
 * This is not a transaction over arbitrary capabilities, input items or fluids.
 */
public final class ItemOutputInventory {
    private ItemOutputInventory() {
    }

    public static boolean canFit(ItemStackHandler inventory, int firstSlot, int slotCount, List<ItemStack> outputs) {
        return pack(inventory, firstSlot, slotCount, outputs) != null;
    }

    /** Applies the whole output batch, or changes nothing if it cannot fit. */
    public static boolean insertAll(ItemStackHandler inventory, int firstSlot, int slotCount, List<ItemStack> outputs) {
        ItemStack[] packed = pack(inventory, firstSlot, slotCount, outputs);
        if (packed == null) {
            return false;
        }
        // Only internal handlers with non-mutating change notifications belong here.
        // Output validity predicates intentionally do not apply to machine production.
        for (int index = 0; index < slotCount; index++) {
            ItemStack before = inventory.getStackInSlot(firstSlot + index);
            ItemStack after = packed[index];
            if (before.getCount() != after.getCount() || !ItemStack.isSameItemSameTags(before, after)) {
                inventory.setStackInSlot(firstSlot + index, after);
            }
        }
        return true;
    }

    private static ItemStack[] pack(ItemStackHandler inventory, int firstSlot, int slotCount, List<ItemStack> outputs) {
        if (firstSlot < 0 || slotCount < 0 || firstSlot > inventory.getSlots()
                || slotCount > inventory.getSlots() - firstSlot) {
            throw new IllegalArgumentException("Output range is outside the internal inventory");
        }
        ItemStack[] packed = new ItemStack[slotCount];
        for (int index = 0; index < slotCount; index++) {
            packed[index] = inventory.getStackInSlot(firstSlot + index).copy();
        }
        for (ItemStack output : outputs) {
            ItemStack remaining = output.copy();
            for (int index = 0; index < slotCount && !remaining.isEmpty(); index++) {
                ItemStack stack = packed[index];
                if (!stack.isEmpty() && ItemStack.isSameItemSameTags(stack, remaining)) {
                    int limit = Math.min(stack.getMaxStackSize(), inventory.getSlotLimit(firstSlot + index));
                    int moved = Math.min(remaining.getCount(), Math.max(0, limit - stack.getCount()));
                    stack.grow(moved);
                    remaining.shrink(moved);
                }
            }
            for (int index = 0; index < slotCount && !remaining.isEmpty(); index++) {
                if (packed[index].isEmpty()) {
                    int limit = Math.max(0, Math.min(remaining.getMaxStackSize(), inventory.getSlotLimit(firstSlot + index)));
                    int moved = Math.min(remaining.getCount(), limit);
                    packed[index] = remaining.copyWithCount(moved);
                    remaining.shrink(moved);
                }
            }
            if (!remaining.isEmpty()) {
                return null;
            }
        }
        return packed;
    }
}
