package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.util.ItemOutputInventory;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.ItemStackHandler;

/** Internal packing contracts, separate from formed-multiblock acceptance. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class ItemOutputInventoryGameTests {
    private ItemOutputInventoryGameTests() {
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void outputHolesPreserveEveryProduct(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(3);
        inventory.setStackInSlot(1, new ItemStack(Items.COBBLESTONE, 60));
        inventory.setStackInSlot(2, new ItemStack(Items.IRON_INGOT, 64));
        List<ItemStack> outputs = List.of(new ItemStack(Items.COBBLESTONE, 2), new ItemStack(Items.IRON_INGOT));
        helper.assertTrue(ItemOutputInventory.canFit(inventory, 0, 3, outputs), "Expected a merge-first layout to fit");
        helper.assertTrue(inventory.getStackInSlot(0).isEmpty() && inventory.getStackInSlot(1).getCount() == 60,
                "Preflight changed the real inventory");
        helper.assertTrue(ItemOutputInventory.insertAll(inventory, 0, 3, outputs), "Preflight and commit disagreed");
        helper.assertTrue(inventory.getStackInSlot(0).is(Items.IRON_INGOT)
                && inventory.getStackInSlot(0).getCount() == 1 && inventory.getStackInSlot(1).getCount() == 62,
                "The first product stole the slot reserved for a byproduct");
        helper.assertTrue(outputs.get(0).getCount() == 2 && outputs.get(1).getCount() == 1,
                "Packing mutated caller-owned output stacks");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void blockedBatchDoesNotPartiallyCommit(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(2);
        inventory.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 63));
        inventory.setStackInSlot(1, new ItemStack(Items.DIAMOND, 64));
        List<ItemStack> outputs = List.of(new ItemStack(Items.COBBLESTONE), new ItemStack(Items.IRON_INGOT));
        helper.assertFalse(ItemOutputInventory.canFit(inventory, 0, 2, outputs), "A blocked second product was ignored");
        helper.assertFalse(ItemOutputInventory.insertAll(inventory, 0, 2, outputs), "A blocked batch reported success");
        helper.assertTrue(inventory.getStackInSlot(0).getCount() == 63 && inventory.getStackInSlot(1).getCount() == 64,
                "A failed batch partially committed its first product");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void distinctTagsNeverMerge(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(3);
        ItemStack first = new ItemStack(Items.IRON_INGOT);
        first.getOrCreateTag().putInt("Quality", 82);
        ItemStack second = first.copy();
        second.getOrCreateTag().putInt("Quality", 95);
        inventory.setStackInSlot(0, first.copy());
        helper.assertTrue(ItemOutputInventory.insertAll(inventory, 0, 3, List.of(second, first.copyWithCount(2))),
                "Tagged outputs did not fit");
        helper.assertTrue(inventory.getStackInSlot(0).getCount() == 3
                && ItemStack.isSameItemSameTags(inventory.getStackInSlot(0), first), "Compatible tags were lost");
        helper.assertTrue(inventory.getStackInSlot(1).getCount() == 1
                && ItemStack.isSameItemSameTags(inventory.getStackInSlot(1), second), "Different quality grades merged");
        helper.assertTrue(first.getCount() == 1 && second.getCount() == 1, "Packing changed caller-owned tagged stacks");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void handlerSlotLimitsAreRespected(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(3) {
            @Override
            public int getSlotLimit(int slot) {
                return 4;
            }
        };
        helper.assertTrue(ItemOutputInventory.insertAll(inventory, 0, 3, List.of(new ItemStack(Items.COBBLESTONE, 9))),
                "A nine-item batch should fit into three four-item slots");
        helper.assertTrue(inventory.getStackInSlot(0).getCount() == 4 && inventory.getStackInSlot(1).getCount() == 4
                && inventory.getStackInSlot(2).getCount() == 1, "The handler's slot limit was exceeded");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void unstackableOutputsUseSeparateSlots(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(2);
        helper.assertTrue(ItemOutputInventory.insertAll(inventory, 0, 2, List.of(new ItemStack(Items.WOODEN_PICKAXE, 2))),
                "Two unstackable outputs should fit into two slots");
        helper.assertTrue(inventory.getStackInSlot(0).getCount() == 1 && inventory.getStackInSlot(1).getCount() == 1,
                "Unstackable items were overstacked");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void outputRangeNeverTouchesInputs(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(6);
        inventory.setStackInSlot(0, new ItemStack(Items.DIAMOND, 64));
        inventory.setStackInSlot(3, new ItemStack(Items.COBBLESTONE, 64));
        inventory.setStackInSlot(4, new ItemStack(Items.COBBLESTONE, 64));
        List<ItemStack> outputs = List.of(new ItemStack(Items.COBBLESTONE));
        helper.assertFalse(ItemOutputInventory.insertAll(inventory, 3, 2, outputs), "Packing escaped its declared range");
        helper.assertTrue(ItemOutputInventory.insertAll(inventory, 3, 3, outputs), "An additional declared slot was ignored");
        helper.assertTrue(inventory.getStackInSlot(0).is(Items.DIAMOND) && inventory.getStackInSlot(0).getCount() == 64
                && inventory.getStackInSlot(1).isEmpty() && inventory.getStackInSlot(2).isEmpty(), "An input slot changed");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void packingAgreesWithIndependentCapacityModel(GameTestHelper helper) {
        ItemStack[] states = {ItemStack.EMPTY, new ItemStack(Items.COBBLESTONE), new ItemStack(Items.COBBLESTONE, 63),
                new ItemStack(Items.IRON_INGOT, 63), new ItemStack(Items.IRON_INGOT, 64)};
        for (ItemStack first : states) {
            for (ItemStack second : states) {
                for (ItemStack third : states) {
                    for (int cobble : new int[]{1, 2, 65}) {
                        for (int iron : new int[]{1, 2}) {
                            ItemStackHandler inventory = new ItemStackHandler(3);
                            ItemStack[] before = {first, second, third};
                            int empty = 0;
                            int cobbleRoom = 0;
                            int ironRoom = 0;
                            for (int index = 0; index < 3; index++) {
                                ItemStack stack = before[index];
                                inventory.setStackInSlot(index, stack.copy());
                                if (stack.isEmpty()) {
                                    empty++;
                                } else if (stack.is(Items.COBBLESTONE)) {
                                    cobbleRoom += 64 - stack.getCount();
                                } else {
                                    ironRoom += 64 - stack.getCount();
                                }
                            }
                            int requiredEmpty = (Math.max(0, cobble - cobbleRoom) + 63) / 64
                                    + (Math.max(0, iron - ironRoom) + 63) / 64;
                            boolean expected = requiredEmpty <= empty;
                            List<ItemStack> outputs = List.of(new ItemStack(Items.COBBLESTONE, cobble), new ItemStack(Items.IRON_INGOT, iron));
                            helper.assertTrue(ItemOutputInventory.canFit(inventory, 0, 3, outputs) == expected,
                                    "Preflight disagreed with the independent capacity model");
                            helper.assertTrue(ItemOutputInventory.insertAll(inventory, 0, 3, outputs) == expected,
                                    "Commit disagreed with the independent capacity model");
                            int actualCobble = 0;
                            int actualIron = 0;
                            int oldCobble = 0;
                            int oldIron = 0;
                            for (int index = 0; index < 3; index++) {
                                ItemStack stack = inventory.getStackInSlot(index);
                                helper.assertTrue(stack.getCount() <= stack.getMaxStackSize(), "Packing created an oversized stack");
                                if (stack.is(Items.COBBLESTONE)) actualCobble += stack.getCount();
                                if (stack.is(Items.IRON_INGOT)) actualIron += stack.getCount();
                                if (before[index].is(Items.COBBLESTONE)) oldCobble += before[index].getCount();
                                if (before[index].is(Items.IRON_INGOT)) oldIron += before[index].getCount();
                                if (!expected) {
                                    helper.assertTrue(stack.getCount() == before[index].getCount()
                                            && ItemStack.isSameItemSameTags(stack, before[index]), "A rejected layout changed a slot");
                                }
                            }
                            helper.assertTrue(actualCobble == oldCobble + (expected ? cobble : 0)
                                    && actualIron == oldIron + (expected ? iron : 0), "Packing violated item conservation");
                        }
                    }
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "output_packing")
    public static void invalidRangesFailBeforeAnyMutation(GameTestHelper helper) {
        ItemStackHandler inventory = new ItemStackHandler(2);
        inventory.setStackInSlot(0, new ItemStack(Items.DIAMOND));
        for (int[] range : new int[][]{{-1, 1}, {0, -1}, {1, 2}, {Integer.MAX_VALUE, 1}}) {
            boolean rejected = false;
            try {
                ItemOutputInventory.insertAll(inventory, range[0], range[1], List.of(new ItemStack(Items.COBBLESTONE)));
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            helper.assertTrue(rejected, "An invalid output range was accepted");
        }
        helper.assertTrue(inventory.getStackInSlot(0).is(Items.DIAMOND) && inventory.getStackInSlot(1).isEmpty(),
                "Invalid arguments changed inventory contents");
        helper.succeed();
    }
}
