package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import com.halfsword.ultratech.registry.ModBlocks;
import com.mojang.authlib.GameProfile;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Real catalog recipes and public server/menu entry points; no production reflection. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class IndustrialProcessingGameTests {
    private static final BlockPos POSITION = new BlockPos(1, 1, 1);
    private static final String DEHULLING = "industrial_process/castor/dehulled_seed";

    private IndustrialProcessingGameTests() {
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void emptyFirstOutputSlotDoesNotLoseByproducts(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper, DEHULLING);
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        inputs(machine, recipe);
        ItemStack seeds = recipe.itemResults().get(0);
        ItemStack husk = recipe.itemResults().get(1);
        machine.getItemHandler().setStackInSlot(4, seeds.copyWithCount(60));
        machine.getItemHandler().setStackInSlot(5, husk.copyWithCount(64));
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(count(machine, seeds) == 62, "Dehulling lost or duplicated hulled seeds");
        helper.assertTrue(count(machine, husk) == 65, "An empty first output slot caused the husk byproduct to disappear");
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).isEmpty(), "Successful processing did not consume its input");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void compatibleCatalystStacksRemainUsable(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper,
                "industrial_process/midgame/industrial_catalysis/catalyst_regeneration_furnace");
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        inputs(machine, recipe);
        ItemStack catalyst = recipe.itemResults().get(0);
        catalyst.getOrCreateTag().putInt("UltraTechCatalystQuality", 82);
        catalyst.getOrCreateTag().putInt("UltraTechCatalystCycles", 12);
        for (int slot = 3; slot < 6; slot++) {
            machine.getItemHandler().setStackInSlot(slot, catalyst.copyWithCount(1));
        }
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(count(machine, catalyst) == 4,
                "NBT-compatible catalyst stacks were falsely treated as blocked output");
        for (int slot = 3; slot < 6; slot++) {
            helper.assertTrue(ItemStack.isSameItemSameTags(machine.getItemHandler().getStackInSlot(slot), catalyst),
                    "Catalyst quality or remaining-cycle metadata changed");
        }
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void incompatibleWaterTagsBlockWithoutConsumingInputs(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper,
                "industrial_process/midgame/industrial_water_treatment/water_softener");
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        inputs(machine, recipe);
        IFluidHandler output = fluids(machine, Direction.DOWN);
        int capacity = 0;
        for (int tank = 0; tank < output.getTanks(); tank++) {
            capacity += output.getTankCapacity(tank);
        }
        FluidStack incompatible = new FluidStack(recipe.fluidResults().get(0).fluid(), capacity - 500);
        incompatible.getOrCreateTag().putString("UltraTechWaterQuality", "legacy-unclassified");
        helper.assertTrue(output.fill(incompatible, IFluidHandler.FluidAction.EXECUTE) == capacity - 500,
                "Could not prepare three occupied output tanks with incompatible quality tags");
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).getCount() == 1,
                "An incompatible output tank consumed regeneration brine without producing softened water");
        helper.assertTrue(fluidAmount(fluids(machine, Direction.UP)) == 250,
                "A rejected water batch consumed its input fluid");
        helper.assertTrue(fluidAmount(output) == capacity - 500, "Blocked output fluid changed");
        while (!output.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.EXECUTE).isEmpty()) {
            // The handler may return only the first nonempty tank per call.
        }
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(fluidAmount(output) == 240, "Processing did not recover after incompatible output was removed");
        helper.assertTrue(output.getFluidInTank(0).hasTag(), "Water quality metadata was not retained");
        inputs(machine, recipe);
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(fluidAmount(output) == 480, "A second batch could not merge with compatible tagged water");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void integrationFlagsReachMenuListeners(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper, DEHULLING);
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        inputs(machine, recipe);
        for (int slot = 3; slot < 6; slot++) {
            machine.getItemHandler().setStackInSlot(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        run(machine, 1, false);
        int[] received = new int[15];
        Arrays.fill(received, -1);
        IndustrialProcessMachineMenu menu = new IndustrialProcessMachineMenu(1, player(helper).getInventory(), machine);
        menu.addSlotListener(new ContainerListener() {
            @Override
            public void slotChanged(AbstractContainerMenu container, int slot, ItemStack stack) {
            }

            @Override
            public void dataChanged(AbstractContainerMenu container, int index, int value) {
                received[index] = value;
            }
        });
        helper.assertTrue(received[13] == 1 && received[14] == 1,
                "Ready-input and blocked-output flags never reached the menu listener");
        machine.getItemHandler().setStackInSlot(3, ItemStack.EMPTY);
        machine.getItemHandler().setStackInSlot(4, ItemStack.EMPTY);
        run(machine, 1, false);
        menu.broadcastChanges();
        helper.assertTrue(received[13] == 1 && received[14] == 0, "Unblocked output state was not synchronized");
        machine.getItemHandler().setStackInSlot(0, ItemStack.EMPTY);
        run(machine, 1, false);
        menu.broadcastChanges();
        helper.assertTrue(received[13] == 0 && received[14] == 0, "Missing-input state was not synchronized");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void kilnFuelQuickMoveReportsSuccess(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = machine(helper, "primitive_kiln");
        ServerPlayer player = player(helper);
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 5));
        IndustrialProcessMachineMenu menu = new IndustrialProcessMachineMenu(1, player.getInventory(), machine);
        ItemStack moved = menu.quickMoveStack(player, IndustrialProcessMachineBlockEntity.SLOT_COUNT);
        helper.assertTrue(moved.getCount() == 5, "A successful fuel move incorrectly returned an empty result");
        helper.assertTrue(machine.getItemHandler().getStackInSlot(2).getCount() == 5, "Coal did not enter the fuel slot");
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).isEmpty(), "Fuel leaked into the first material slot");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void kilnFuelOverflowStaysInPlayerInventory(GameTestHelper helper) {
        IndustrialProcessMachineBlockEntity machine = machine(helper, "primitive_kiln");
        machine.getItemHandler().setStackInSlot(2, new ItemStack(Items.COAL, 63));
        ServerPlayer player = player(helper);
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 5));
        IndustrialProcessMachineMenu menu = new IndustrialProcessMachineMenu(1, player.getInventory(), machine);
        menu.quickMoveStack(player, IndustrialProcessMachineBlockEntity.SLOT_COUNT);
        helper.assertTrue(player.getInventory().getItem(9).getCount() == 4,
                "Fuel-slot overflow was redirected into material inputs");
        helper.assertTrue(machine.getItemHandler().getStackInSlot(2).getCount() == 64, "Fuel slot did not fill correctly");
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).isEmpty()
                && machine.getItemHandler().getStackInSlot(1).isEmpty(), "Fuel occupied a material input slot");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void blockedOrUnpoweredProcessingCanRecover(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper, DEHULLING);
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        inputs(machine, recipe);
        run(machine, recipe.processingTime(), false);
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).getCount() == 1, "An unpowered machine consumed input");
        for (int slot = 3; slot < 6; slot++) {
            machine.getItemHandler().setStackInSlot(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(machine.getItemHandler().getStackInSlot(0).getCount() == 1, "Blocked output consumed input");
        machine.getItemHandler().setStackInSlot(3, ItemStack.EMPTY);
        machine.getItemHandler().setStackInSlot(4, ItemStack.EMPTY);
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(count(machine, recipe.itemResults().get(0)) == 2
                && count(machine, recipe.itemResults().get(1)) == 1, "Unblocking and restoring power did not recover processing");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void standardProcessingSurvivesNbtReload(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper, DEHULLING);
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        inputs(machine, recipe);
        run(machine, 5, true);
        CompoundTag saved = machine.saveWithoutMetadata();
        helper.assertTrue(saved.getInt("progress") == 5, "Expected five ticks of real processing before reload");
        machine.load(saved);
        run(machine, recipe.processingTime() - 5, true);
        helper.assertTrue(count(machine, recipe.itemResults().get(0)) == 2
                && count(machine, recipe.itemResults().get(1)) == 1, "Reloading lost progress or duplicated batch outputs");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void taggedRecipeInputIsActuallyConsumed(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper,
                "industrial_process/midgame/industrial_water_treatment/water_softener");
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        inputs(machine, recipe);
        IFluidHandler input = fluids(machine, Direction.UP);
        input.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.EXECUTE);
        FluidStack tagged = new FluidStack(recipe.fluidInputs().get(0).fluid(), 250);
        tagged.getOrCreateTag().putString("UltraTechWaterQuality", "cooling");
        input.fill(tagged, IFluidHandler.FluidAction.EXECUTE);
        run(machine, recipe.processingTime(), true);
        helper.assertTrue(fluidAmount(fluids(machine, Direction.DOWN)) == 240, "Expected one real softened-water batch");
        helper.assertTrue(fluidAmount(input) == 0, "A successful batch did not consume its tagged feed water");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "industrial_processing")
    public static void typedDrainPreservesTagsAndSimulation(GameTestHelper helper) {
        IndustrialProcessRecipe recipe = recipe(helper,
                "industrial_process/midgame/industrial_water_treatment/water_softener");
        IndustrialProcessMachineBlockEntity machine = machine(helper, recipe.machine());
        IFluidHandler output = fluids(machine, Direction.DOWN);
        int capacity = output.getTankCapacity(0);
        FluidStack first = new FluidStack(recipe.fluidResults().get(0).fluid(), capacity);
        first.getOrCreateTag().putString("UltraTechWaterQuality", "grade-a");
        FluidStack second = new FluidStack(recipe.fluidResults().get(0).fluid(), 500);
        second.getOrCreateTag().putString("UltraTechWaterQuality", "grade-b");
        output.fill(first, IFluidHandler.FluidAction.EXECUTE);
        output.fill(second, IFluidHandler.FluidAction.EXECUTE);
        FluidStack requested = new FluidStack(first, capacity + 100);
        FluidStack simulated = output.drain(requested, IFluidHandler.FluidAction.SIMULATE);
        helper.assertTrue(simulated.getAmount() == capacity && simulated.isFluidEqual(first),
                "Typed simulated draining could not read the matching tagged tank");
        helper.assertTrue(fluidAmount(output) == capacity + 500, "Simulation changed stored fluids");
        FluidStack drained = output.drain(requested, IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(drained.getAmount() == capacity && drained.isFluidEqual(first),
                "Typed draining lost quality tags or mixed incompatible grades");
        helper.assertTrue(fluidAmount(output) == 500 && output.getFluidInTank(1).isFluidEqual(second),
                "Draining one grade changed another grade's tank");
        helper.assertTrue(requested.getAmount() == capacity + 100, "Draining mutated the caller's request");
        helper.succeed();
    }

    private static IndustrialProcessRecipe recipe(GameTestHelper helper, String path) {
        return (IndustrialProcessRecipe) helper.getLevel().getRecipeManager().byKey(UltraTech.id(path))
                .orElseThrow(() -> new IllegalStateException("Missing real catalog recipe: " + path));
    }

    private static IndustrialProcessMachineBlockEntity machine(GameTestHelper helper, String id) {
        helper.setBlock(POSITION, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(id).get());
        IndustrialProcessMachineBlockEntity machine = (IndustrialProcessMachineBlockEntity) helper.getBlockEntity(POSITION);
        machine.onLoad();
        return machine;
    }

    private static void inputs(IndustrialProcessMachineBlockEntity machine, IndustrialProcessRecipe recipe) {
        for (int index = 0; index < recipe.countedIngredients().size(); index++) {
            IndustrialProcessRecipe.CountedIngredient input = recipe.countedIngredients().get(index);
            machine.getItemHandler().setStackInSlot(index, input.ingredient().getItems()[0].copyWithCount(input.count()));
        }
        for (IndustrialProcessRecipe.FluidEntry fluid : recipe.fluidInputs()) {
            int filled = fluids(machine, Direction.UP).fill(new FluidStack(fluid.fluid(), fluid.amount()), IFluidHandler.FluidAction.EXECUTE);
            if (filled != fluid.amount()) {
                throw new IllegalStateException("Could not insert recipe input fluid");
            }
        }
    }

    private static void run(IndustrialProcessMachineBlockEntity machine, int ticks, boolean powered) {
        IEnergyStorage energy = machine.getCapability(ForgeCapabilities.ENERGY).orElse(null);
        for (int tick = 0; tick < ticks; tick++) {
            if (powered && energy != null) {
                energy.receiveEnergy(Integer.MAX_VALUE, false);
            }
            IndustrialProcessMachineBlockEntity.serverTick(machine.getLevel(), machine.getBlockPos(), machine.getBlockState(), machine);
        }
    }

    private static IFluidHandler fluids(IndustrialProcessMachineBlockEntity machine, Direction side) {
        return machine.getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElseThrow(IllegalStateException::new);
    }

    private static int fluidAmount(IFluidHandler handler) {
        int amount = 0;
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            amount += handler.getFluidInTank(tank).getAmount();
        }
        return amount;
    }

    private static int count(IndustrialProcessMachineBlockEntity machine, ItemStack target) {
        int count = 0;
        for (int slot = 3; slot < 6; slot++) {
            ItemStack stack = machine.getItemHandler().getStackInSlot(slot);
            if (ItemStack.isSameItemSameTags(stack, target)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "process-safety"));
        player.setGameMode(GameType.SURVIVAL);
        player.getInventory().clearContent();
        return player;
    }
}
