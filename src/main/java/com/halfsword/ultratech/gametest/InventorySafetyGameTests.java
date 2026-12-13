package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.ResearchWoodenTableBlockEntity;
import com.halfsword.ultratech.item.KnowledgeBookItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModItems;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Real server-side regressions, excluded from the distributable mod jar. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class InventorySafetyGameTests {
    private static final BlockPos POSITION = new BlockPos(1, 1, 1);

    private InventorySafetyGameTests() {
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void stackedBlankBooksAreNotLost(GameTestHelper helper) {
        assemble(helper, ModItems.BLANK_KNOWLEDGE_BOOK.get(), 64, false);
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void stackedVanillaBooksKeepTags(GameTestHelper helper) {
        assemble(helper, Items.BOOK, 64, true);
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void singleBookAssemblyPreservesRecipeCost(GameTestHelper helper) {
        assemble(helper, ModItems.BLANK_KNOWLEDGE_BOOK.get(), 1, false);
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void fullInventoryDropsOnlyBookRemainder(GameTestHelper helper) {
        ResearchWoodenTableBlockEntity table = table(helper);
        ServerPlayer player = player(helper);
        for (int slot = 0; slot < player.getInventory().items.size(); slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        Item blank = ModItems.BLANK_KNOWLEDGE_BOOK.get();
        table.items().setStackInSlot(ResearchWoodenTableBlockEntity.BOOK_SLOT, new ItemStack(blank, 64));
        helper.assertTrue(table.assembleRandomKnowledge(player), "A full inventory must not discard the input remainder");
        int dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new AABB(player.blockPosition()).inflate(3), entity -> entity.getItem().is(blank))
                .stream().mapToInt(entity -> entity.getItem().getCount()).sum();
        helper.assertTrue(dropped == 63, "Expected 63 returned books on the ground, got " + dropped);
        assertCompletedBook(helper, table);
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void incompleteFragmentsDoNotConsumeBooks(GameTestHelper helper) {
        ResearchWoodenTableBlockEntity table = table(helper);
        table.items().setStackInSlot(0, ItemStack.EMPTY);
        Item blank = ModItems.BLANK_KNOWLEDGE_BOOK.get();
        table.items().setStackInSlot(ResearchWoodenTableBlockEntity.BOOK_SLOT, new ItemStack(blank, 64));
        helper.assertFalse(table.assembleRandomKnowledge(player(helper)), "Incomplete fragments must reject assembly");
        helper.assertTrue(table.items().getStackInSlot(ResearchWoodenTableBlockEntity.BOOK_SLOT).getCount() == 64,
                "Rejected assembly changed the blank-book stack");
        for (int slot = 1; slot < ResearchWoodenTableBlockEntity.FRAGMENT_COUNT; slot++) {
            helper.assertTrue(table.items().getStackInSlot(slot).getCount() == 1,
                    "Rejected assembly consumed fragment slot " + slot);
        }
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void blockedTapDoesNotDepositFluid(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = pine(helper);
        IFluidHandler output = output(machine);
        Fluid resin = resin();
        int capacity = capacity(output);
        helper.assertTrue(output.fill(new FluidStack(resin, capacity - 100), IFluidHandler.FluidAction.EXECUTE)
                == capacity - 100, "Could not prepare the nearly full output tanks");
        helper.assertFalse(machine.harvestTreeResource("pine_plantation", resin, ItemStack.EMPTY, 200, 120, null),
                "A 200 mB harvest must fail with only 100 mB free");
        helper.assertTrue(amount(output) == capacity - 100, "Failed tapping deposited a partial fluid harvest");
        helper.assertTrue(machine.saveWithoutMetadata().getInt("tree_recovery_ticks") == 0,
                "Rejected tapping changed recovery state");
        output.drain(new FluidStack(resin, 200), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(machine.harvestTreeResource("pine_plantation", resin, ItemStack.EMPTY, 200, 120, null),
                "Tapping did not recover after output space was freed");
        helper.assertTrue(amount(output) == capacity - 100, "Recovered tapping deposited the wrong amount");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void successfulTapStartsRecoveryAndSurvivesReload(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = pine(helper);
        helper.assertTrue(machine.harvestTreeResource("pine_plantation", resin(), ItemStack.EMPTY, 150, 120, null),
                "A valid harvest with free space should succeed");
        CompoundTag saved = machine.saveWithoutMetadata();
        helper.assertTrue(saved.getInt("tree_recovery_ticks") == 120, "Successful tapping did not start recovery");
        machine.load(saved);
        helper.assertFalse(machine.harvestTreeResource("pine_plantation", resin(), ItemStack.EMPTY, 150, 120, null),
                "Reloading bypassed tree recovery");
        helper.assertTrue(amount(output(machine)) == 150, "Rejected repeat tapping changed stored resin");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "inventory_safety")
    public static void zeroYieldTapDoesNotStartRecovery(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = pine(helper);
        helper.assertFalse(machine.harvestTreeResource("pine_plantation", resin(), ItemStack.EMPTY, 0, 120, null),
                "A zero-yield harvest must not count as success");
        helper.assertTrue(amount(output(machine)) == 0, "A zero-yield request changed stored resin");
        helper.assertTrue(machine.saveWithoutMetadata().getInt("tree_recovery_ticks") == 0,
                "A zero-yield request changed recovery state");
        helper.succeed();
    }

    private static void assemble(GameTestHelper helper, Item item, int count, boolean tagged) {
        ResearchWoodenTableBlockEntity table = table(helper);
        ServerPlayer player = player(helper);
        ItemStack books = new ItemStack(item, count);
        if (tagged) {
            books.getOrCreateTag().putString("InventorySafetyMarker", "keep-me");
        }
        table.items().setStackInSlot(ResearchWoodenTableBlockEntity.BOOK_SLOT, books);
        helper.assertTrue(table.assembleRandomKnowledge(player), "Complete fragments and a book should assemble");
        assertCompletedBook(helper, table);
        int expected = count - 1;
        helper.assertTrue(player.getInventory().countItem(item) == expected,
                "Expected " + expected + " remaining input books in inventory, got " + player.getInventory().countItem(item));
        if (tagged) {
            helper.assertTrue(player.getInventory().items.stream().filter(stack -> stack.is(item))
                            .allMatch(stack -> stack.hasTag() && "keep-me".equals(stack.getTag().getString("InventorySafetyMarker"))),
                    "Returned input books lost their original NBT");
        }
    }

    private static ResearchWoodenTableBlockEntity table(GameTestHelper helper) {
        helper.setBlock(POSITION, ModBlocks.RESEARCH_WOODEN_TABLE.get());
        ResearchWoodenTableBlockEntity table = (ResearchWoodenTableBlockEntity) helper.getBlockEntity(POSITION);
        for (int piece = 1; piece <= ResearchWoodenTableBlockEntity.FRAGMENT_COUNT; piece++) {
            table.items().setStackInSlot(piece - 1,
                    new ItemStack(ModItems.KNOWLEDGE_BOOK_FRAGMENT_SERIES_ITEMS.get(1).get(piece).get()));
        }
        return table;
    }

    private static ServerPlayer player(GameTestHelper helper) {
        // Forge's fake connection safely accepts game-mode and inventory sync packets.
        ServerPlayer player = new FakePlayer(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "inventory-safety"));
        player.setGameMode(GameType.SURVIVAL);
        player.getAbilities().instabuild = false;
        player.getInventory().clearContent();
        BlockPos position = helper.absolutePos(POSITION);
        player.setPos(position.getX() + 0.5, position.getY() + 1, position.getZ() + 0.5);
        return player;
    }

    private static void assertCompletedBook(GameTestHelper helper, ResearchWoodenTableBlockEntity table) {
        ItemStack result = table.items().getStackInSlot(ResearchWoodenTableBlockEntity.BOOK_SLOT);
        helper.assertTrue(result.getCount() == 1 && KnowledgeBookItem.entry(result).isPresent(),
                "Expected exactly one valid knowledge book in the existing output position");
        for (int slot = 0; slot < ResearchWoodenTableBlockEntity.FRAGMENT_COUNT; slot++) {
            helper.assertTrue(table.items().getStackInSlot(slot).isEmpty(), "Assembly did not consume exactly one fragment per slot");
        }
    }

    private static IndustrialProcessMachineBlockEntity pine(GameTestHelper helper) {
        BlockPos position = helper.absolutePos(POSITION);
        int lowY = Math.max(helper.getLevel().getMinBuildHeight(), position.getY() - 8);
        int highY = Math.min(helper.getLevel().getMaxBuildHeight() - 1, position.getY() + 8);
        String command = "fillbiome " + (position.getX() - 8) + " " + lowY + " " + (position.getZ() - 8)
                + " " + (position.getX() + 8) + " " + highY + " " + (position.getZ() + 8) + " minecraft:taiga";
        helper.getLevel().getServer().getCommands().performPrefixedCommand(
                helper.getLevel().getServer().createCommandSourceStack().withLevel(helper.getLevel()).withSuppressedOutput(), command);
        helper.setBlock(POSITION, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("pine_plantation").get());
        IndustrialProcessMachineBlockEntity machine = (IndustrialProcessMachineBlockEntity) helper.getBlockEntity(POSITION);
        CompoundTag saved = machine.saveWithoutMetadata();
        saved.putBoolean("tree_mature", true);
        machine.load(saved);
        machine.onLoad();
        return machine;
    }

    private static IFluidHandler output(IndustrialProcessMachineBlockEntity machine) {
        return machine.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.DOWN)
                .orElseThrow(() -> new IllegalStateException("Plantation output fluid capability missing"));
    }

    private static Fluid resin() {
        return ModFluids.FLUID_SETS.get("pine_resin").source.get();
    }

    private static int capacity(IFluidHandler handler) {
        int result = 0;
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            result += handler.getTankCapacity(tank);
        }
        return result;
    }

    private static int amount(IFluidHandler handler) {
        int result = 0;
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            result += handler.getFluidInTank(tank).getAmount();
        }
        return result;
    }
}
