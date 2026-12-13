package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.PlantMultiblockControllerBlockEntity;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe.CountedIngredient;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe.FluidEntry;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Synthetic datapack-like probes; temporary recipes are always restored in finally. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class ProcessInputGameTests {
    private static final BlockPos POSITION = new BlockPos(1, 1, 1);
    private static final Ingredient BROAD = Ingredient.of(Items.OAK_LOG, Items.BIRCH_LOG);
    private static final Ingredient NARROW = Ingredient.of(Items.OAK_LOG);

    private ProcessInputGameTests() {
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void repeatedItemRequirementsCannotReuseStock(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe("castor_dehuller", List.of(
                new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 40),
                new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 40)), List.of(), 1);
        helper.assertFalse(recipe.matches(container(new ItemStack(Items.IRON_INGOT, 64)), helper.getLevel()),
                "Two forty-unit requirements reused the same sixty-four-unit stock");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void scarceAlternativeIsReservedForTheNarrowRequirement(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = overlap();
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        machine.getItemHandler().setStackInSlot(0, new ItemStack(Items.OAK_LOG));
        machine.getItemHandler().setStackInSlot(1, new ItemStack(Items.BIRCH_LOG));
        withRecipe(helper, recipe, () -> tick(machine, true));
        helper.assertTrue(machine.getItemHandler().getStackInSlot(3).is(Items.DIAMOND), "A feasible alternative allocation did not complete");
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).isEmpty()
                && machine.getItemHandler().getStackInSlot(1).isEmpty(), "Greedy consumption left one required log unpaid");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void missingOverlappingUnitDoesNotStartProcessing(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = overlap();
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        machine.getItemHandler().setStackInSlot(0, new ItemStack(Items.OAK_LOG));
        withRecipe(helper, recipe, () -> tick(machine, true));
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).getCount() == 1
                && machine.getItemHandler().getStackInSlot(3).isEmpty(), "An overlapping requirement produced an unpaid output");
        helper.assertTrue(machine.getData().get(2) == 1, "An infeasible input allocation spent FE");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void repeatedFluidRequirementsNeedTheirCombinedAmount(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = fluidRecipe();
        IndustrialProcessMachineBlockEntity machine = preparedFluidMachine(helper, 150);
        withRecipe(helper, recipe, () -> tick(machine, true));
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).getCount() == 1 && storedWater(machine) == 150
                && machine.getItemHandler().getStackInSlot(3).isEmpty(), "Repeated fluid requirements reused the same stock");
        helper.assertTrue(machine.getData().get(2) == 1, "Insufficient combined fluid input spent FE");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void repeatedFluidRequirementsDeductExactlyOnce(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = preparedFluidMachine(helper, 250);
        withRecipe(helper, fluidRecipe(), () -> tick(machine, true));
        helper.assertTrue(storedWater(machine) == 50 && machine.getItemHandler().getStackInSlot(0).isEmpty()
                && machine.getItemHandler().getStackInSlot(3).is(Items.DIAMOND), "A valid batch did not consume exactly 200 mB");
        helper.assertTrue("retained".equals(input(machine).getFluidInTank(0).getTag().getString("Probe")),
                "Remaining fluid lost its original metadata");
        helper.assertTrue(machine.getData().get(2) == 0, "A one-tick batch did not pay its existing FE cost");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void blockedCompletionPreservesResourcesAndCanRecover(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = preparedFluidMachine(helper, 250);
        for (int slot = 3; slot < 6; slot++) machine.getItemHandler().setStackInSlot(slot, new ItemStack(Items.COBBLESTONE, 64));
        withRecipe(helper, fluidRecipe(), () -> {
            tick(machine, true);
            helper.assertTrue(storedWater(machine) == 250 && machine.getItemHandler().getStackInSlot(0).getCount() == 1
                    && machine.getData().get(2) == 1, "A blocked batch changed input or energy resources");
            machine.getItemHandler().setStackInSlot(3, ItemStack.EMPTY);
            tick(machine, false);
        });
        helper.assertTrue(storedWater(machine) == 50 && machine.getItemHandler().getStackInSlot(3).is(Items.DIAMOND),
                "A previously blocked batch did not recover");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void unpoweredCompletionDoesNotConsumeResources(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = preparedFluidMachine(helper, 250);
        withRecipe(helper, fluidRecipe(), () -> tick(machine, false));
        helper.assertTrue(storedWater(machine) == 250 && machine.getItemHandler().getStackInSlot(0).getCount() == 1
                && machine.getItemHandler().getStackInSlot(3).isEmpty(), "An unpowered batch consumed resources");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void catalystCyclesAreSpentOnlyOnSuccessfulCompletion(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe("castor_dehuller",
                List.of(new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 1)), List.of(), 1);
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        machine.getItemHandler().setStackInSlot(0, new ItemStack(Items.IRON_INGOT));
        ItemStack catalyst = new ItemStack(Items.BLAZE_POWDER);
        catalyst.getOrCreateTag().putInt("UltraTechCatalystQuality", 82);
        catalyst.getOrCreateTag().putInt("UltraTechCatalystCycles", 3);
        machine.getItemHandler().setStackInSlot(2, catalyst);
        for (int slot = 3; slot < 6; slot++) machine.getItemHandler().setStackInSlot(slot, new ItemStack(Items.COBBLESTONE, 64));
        withRecipe(helper, recipe, () -> {
            tick(machine, true);
            helper.assertTrue(machine.getItemHandler().getStackInSlot(2).getTag().getInt("UltraTechCatalystCycles") == 3,
                    "A blocked batch spent a reusable catalyst cycle");
            machine.getItemHandler().setStackInSlot(3, ItemStack.EMPTY);
            tick(machine, false);
        });
        helper.assertTrue(machine.getItemHandler().getStackInSlot(2).getTag().getInt("UltraTechCatalystCycles") == 2,
                "A successful batch did not spend exactly one catalyst cycle");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void infuserInterruptionKeepsItsExistingLossRule(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe("botanic_metallurgical_infuser", List.of(
                new CountedIngredient(Ingredient.of(ModItems.INFUSION_SUBSTRATE.get()), 8)), List.of(), 3);
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        machine.getItemHandler().setStackInSlot(0, new ItemStack(ModItems.INFUSION_SUBSTRATE.get(), 8));
        withRecipe(helper, recipe, () -> {
            tick(machine, true);
            tick(machine, false);
            tick(machine, false);
        });
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).getCount() == 7
                && machine.getItemHandler().getStackInSlot(3).is(ModItems.INFUSION_FAILURE_FRAGMENT.get())
                && machine.getItemHandler().getStackInSlot(3).getCount() == 1,
                "An interrupted infuser did not lose exactly one substrate and emit one recovery fragment");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void matchingAgreesWithIndependentCapacityOracle(GameTestHelper helper) {
        for (int oak = 0; oak <= 3; oak++) {
            for (int birch = 0; birch <= 3; birch++) {
                for (int broad = 1; broad <= 3; broad++) {
                    for (int narrow = 1; narrow <= 3; narrow++) {
                        boolean expected = narrow <= oak && broad + narrow <= oak + birch;
                        for (boolean reversed : new boolean[]{false, true}) {
                            CountedIngredient a = new CountedIngredient(BROAD, broad);
                            CountedIngredient b = new CountedIngredient(NARROW, narrow);
                            IndustrialProcessRecipe recipe = recipe("castor_dehuller", reversed ? List.of(b, a) : List.of(a, b), List.of(), 1);
                            helper.assertTrue(recipe.matches(container(new ItemStack(Items.OAK_LOG, oak), new ItemStack(Items.BIRCH_LOG, birch)),
                                    helper.getLevel()) == expected, "Input matching disagreed with the independent 288-case oracle");
                        }
                    }
                }
            }
        }
        helper.succeed();
    }

    private static IndustrialProcessRecipe overlap() {
        return recipe("castor_dehuller", List.of(new CountedIngredient(BROAD, 1), new CountedIngredient(NARROW, 1)), List.of(), 1);
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void inputRemaindersDoNotAliasLiveMetadata(GameTestHelper helper) {
        ItemStack original = new ItemStack(Items.IRON_INGOT, 3);
        original.getOrCreateTag().putString("Probe", "original");
        IndustrialProcessRecipe recipe = recipe("rubber_compound_mixer",
                List.of(new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 1)),
                List.of(new FluidEntry(new ResourceLocation("minecraft", "water"), 100)), 1);
        ItemStack remainder = recipe.planItemInputs(container(original)).orElseThrow().get(0);
        helper.assertTrue(remainder.getCount() == 2, "Incorrect planned item remainder");
        remainder.getOrCreateTag().putString("Probe", "changed-copy");
        FluidStack water = new FluidStack(Fluids.WATER, 250);
        water.getOrCreateTag().putString("Probe", "original");
        FluidStack fluidRemainder = recipe.planFluidInputs(List.of(water)).orElseThrow().get(0);
        helper.assertTrue(fluidRemainder.getAmount() == 150, "Incorrect planned fluid remainder");
        fluidRemainder.getOrCreateTag().putString("Probe", "changed-copy");
        helper.assertTrue(original.getCount() == 3 && "original".equals(original.getTag().getString("Probe"))
                && water.getAmount() == 250 && "original".equals(water.getTag().getString("Probe")),
                "Input preparation leaked changes into live quantities or metadata");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void largeDemandTotalsDoNotOverflow(GameTestHelper helper) {
        CountedIngredient huge = new CountedIngredient(Ingredient.of(Items.IRON_INGOT), Integer.MAX_VALUE);
        IndustrialProcessRecipe recipe = recipe("castor_dehuller", List.of(huge, huge), List.of(), 1);
        helper.assertFalse(recipe.matches(container(new ItemStack(Items.IRON_INGOT, 64)), helper.getLevel()),
                "A repeated demand overflowed its total or expanded into individual units");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void persistedControllerConsumerUsesTheSameItemAllocation(GameTestHelper helper) {
        PlantMultiblockControllerBlockEntity controller = controller(helper);
        IndustrialProcessRecipe recipe = recipe(controller.kind().id(),
                List.of(new CountedIngredient(BROAD, 1), new CountedIngredient(NARROW, 1)), List.of(), 1);
        controller.getInventory().setStackInSlot(0, new ItemStack(Items.OAK_LOG));
        controller.getInventory().setStackInSlot(1, new ItemStack(Items.BIRCH_LOG));
        controller.getPortEnergyStorage().receiveEnergy(1, false);
        withRecipe(helper, recipe, () -> PlantMultiblockControllerBlockEntity.serverTick(
                helper.getLevel(), controller.getBlockPos(), controller.getBlockState(), controller));
        helper.assertTrue(controller.getInventory().getStackInSlot(0).isEmpty()
                && controller.getInventory().getStackInSlot(1).isEmpty()
                && controller.getInventory().getStackInSlot(3).is(Items.DIAMOND),
                "The plant-controller consumer did not use the canonical item allocation");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void persistedControllerConsumerReservesTaggedFluidTotals(GameTestHelper helper) {
        PlantMultiblockControllerBlockEntity controller = controller(helper);
        FluidEntry water = new FluidEntry(new ResourceLocation("minecraft", "water"), 100);
        IndustrialProcessRecipe recipe = recipe(controller.kind().id(),
                List.of(new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 1)), List.of(water, water), 1);
        controller.getInventory().setStackInSlot(0, new ItemStack(Items.IRON_INGOT));
        IFluidHandler input = controller.getPortFluidHandler(MultiblockPortType.FLUID_INPUT);
        FluidStack tagged = new FluidStack(Fluids.WATER, 150);
        tagged.getOrCreateTag().putString("Probe", "retained");
        input.fill(tagged, IFluidHandler.FluidAction.EXECUTE);
        controller.getPortEnergyStorage().receiveEnergy(1, false);
        withRecipe(helper, recipe, () -> {
            PlantMultiblockControllerBlockEntity.serverTick(helper.getLevel(), controller.getBlockPos(), controller.getBlockState(), controller);
            helper.assertTrue(controller.getInventory().getStackInSlot(0).getCount() == 1
                    && input.getFluidInTank(0).getAmount() == 150 && controller.getPortEnergyStorage().getEnergyStored() == 1,
                    "Insufficient combined controller feed changed resources");
            input.fill(new FluidStack(tagged, 100), IFluidHandler.FluidAction.EXECUTE);
            PlantMultiblockControllerBlockEntity.serverTick(helper.getLevel(), controller.getBlockPos(), controller.getBlockState(), controller);
        });
        helper.assertTrue(input.getFluidInTank(0).getAmount() == 50
                && "retained".equals(input.getFluidInTank(0).getTag().getString("Probe"))
                && controller.getInventory().getStackInSlot(3).is(Items.DIAMOND),
                "The controller failed to commit the exact tagged fluid remainder");
        helper.succeed();
    }

    private static PlantMultiblockControllerBlockEntity controller(GameTestHelper helper) {
        helper.setBlock(POSITION, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("lacquer_refining_kettle").get());
        PlantMultiblockControllerBlockEntity controller = (PlantMultiblockControllerBlockEntity) helper.getBlockEntity(POSITION);
        // Isolate the persisted consumer before its periodic structure recheck.
        // This is explicitly not evidence of a valid or accepted physical multiblock.
        CompoundTag saved = controller.saveWithoutMetadata();
        saved.putBoolean("formed", true);
        controller.load(saved);
        return controller;
    }

    @GameTest(template = "inventory_safety", batch = "process_inputs")
    public static void controllerTypedDrainPreservesTagsAndSimulation(GameTestHelper helper) {
        IFluidHandler tanks = controller(helper).getPortFluidHandler(MultiblockPortType.FLUID_INPUT);
        FluidStack first = new FluidStack(Fluids.WATER, 200);
        first.getOrCreateTag().putString("Probe", "first-grade");
        FluidStack second = new FluidStack(Fluids.WATER, 50);
        second.getOrCreateTag().putString("Probe", "second-grade");
        tanks.fill(first, IFluidHandler.FluidAction.EXECUTE);
        tanks.fill(second, IFluidHandler.FluidAction.EXECUTE);
        FluidStack request = new FluidStack(first, 250);
        FluidStack simulated = tanks.drain(request, IFluidHandler.FluidAction.SIMULATE);
        helper.assertTrue(simulated.getAmount() == 200 && simulated.isFluidEqual(first)
                && tanks.getFluidInTank(0).getAmount() == 200, "Controller typed drain lost tags or changed simulated stock");
        FluidStack drained = tanks.drain(request, IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(drained.getAmount() == 200 && drained.isFluidEqual(first)
                && tanks.getFluidInTank(1).getAmount() == 50 && tanks.getFluidInTank(1).isFluidEqual(second)
                && request.getAmount() == 250, "Controller extraction mixed grades or mutated the request");
        helper.succeed();
    }

    private static IndustrialProcessRecipe fluidRecipe() {
        FluidEntry water = new FluidEntry(new ResourceLocation("minecraft", "water"), 100);
        return recipe("rubber_compound_mixer", List.of(new CountedIngredient(Ingredient.of(Items.IRON_INGOT), 1)), List.of(water, water), 1);
    }

    private static IndustrialProcessRecipe recipe(String machine, List<CountedIngredient> items, List<FluidEntry> fluids, int ticks) {
        return new IndustrialProcessRecipe(UltraTech.id("test/process_input_probe"), machine, items, fluids,
                List.of(new ItemStack(Items.DIAMOND)), List.of(), 1, ticks, 1, 0, "", List.of());
    }

    private static void withRecipe(GameTestHelper helper, IndustrialProcessRecipe recipe, Runnable action) {
        RecipeManager manager = helper.getLevel().getRecipeManager();
        List<Recipe<?>> original = new ArrayList<>(manager.getRecipes());
        List<Recipe<?>> temporary = new ArrayList<>(original);
        temporary.add(recipe);
        try {
            manager.replaceRecipes(temporary);
            action.run();
        } finally {
            manager.replaceRecipes(original);
        }
    }

    private static SimpleContainer container(ItemStack... stacks) {
        SimpleContainer container = new SimpleContainer(stacks.length);
        for (int index = 0; index < stacks.length; index++) container.setItem(index, stacks[index]);
        return container;
    }

    private static IndustrialProcessMachineBlockEntity machine(GameTestHelper helper, String id) {
        helper.setBlock(POSITION, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(id).get());
        IndustrialProcessMachineBlockEntity machine = (IndustrialProcessMachineBlockEntity) helper.getBlockEntity(POSITION);
        machine.onLoad();
        return machine;
    }

    private static IndustrialProcessMachineBlockEntity preparedFluidMachine(GameTestHelper helper, int amount) {
        IndustrialProcessMachineBlockEntity machine = machine(helper, "rubber_compound_mixer");
        machine.getItemHandler().setStackInSlot(0, new ItemStack(Items.IRON_INGOT));
        FluidStack water = new FluidStack(Fluids.WATER, amount);
        water.getOrCreateTag().putString("Probe", "retained");
        helper.assertTrue(input(machine).fill(water, IFluidHandler.FluidAction.EXECUTE) == amount, "Could not prepare feed water");
        return machine;
    }

    private static IFluidHandler input(IndustrialProcessMachineBlockEntity machine) {
        return machine.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).orElseThrow(IllegalStateException::new);
    }

    private static int storedWater(IndustrialProcessMachineBlockEntity machine) {
        IFluidHandler input = input(machine);
        int amount = 0;
        for (int index = 0; index < input.getTanks(); index++) amount += input.getFluidInTank(index).getAmount();
        return amount;
    }

    private static void tick(IndustrialProcessMachineBlockEntity machine, boolean addOneFe) {
        if (addOneFe) machine.getCapability(ForgeCapabilities.ENERGY).orElseThrow(IllegalStateException::new).receiveEnergy(1, false);
        IndustrialProcessMachineBlockEntity.serverTick(machine.getLevel(), machine.getBlockPos(), machine.getBlockState(), machine);
    }
}
