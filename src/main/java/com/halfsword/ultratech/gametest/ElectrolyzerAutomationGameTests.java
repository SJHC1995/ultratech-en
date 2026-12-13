package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.InstrumentedProcessMachineBlock;
import com.halfsword.ultratech.block.CentrifugeBlock;
import com.halfsword.ultratech.blockentity.RadiologicalProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.CreativeEnergyCoreBlockEntity;
import com.halfsword.ultratech.blockentity.ElectroplatingTankBlockEntity;
import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.ProcessPorts;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import com.halfsword.ultratech.registry.ModBlocks;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Real registered machines, tanks, conduits and recipe; synchronous server entry points. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class ElectrolyzerAutomationGameTests {
    private static final BlockPos M = new BlockPos(2, 2, 2);
    private static final IFluidHandler.FluidAction EXEC = IFluidHandler.FluidAction.EXECUTE;
    private static final IFluidHandler.FluidAction SIM = IFluidHandler.FluidAction.SIMULATE;

    private ElectrolyzerAutomationGameTests() {}

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerDirectionalPorts(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        var input = fluids(m, Direction.UP);
        var output = fluids(m, Direction.DOWN);
        check(h, input.fill(water(500), SIM) == 500 && amount(input) == 0, "SIMULATE changed feed water");
        check(h, input.fill(water(500), EXEC) == 500, "Could not fill the feed port");
        for (Direction side : Direction.values()) {
            var port = fluids(m, side);
            if (side == Direction.DOWN) {
                check(h, !port.isFluidValid(0, water(1)) && port.fill(water(500), SIM) == 0
                        && port.fill(water(500), EXEC) == 0, "Output accepted a reverse fill");
            } else {
                check(h, port.drain(500, SIM).isEmpty() && port.drain(500, EXEC).isEmpty()
                        && port.drain(water(500), EXEC).isEmpty(), "Input allowed reverse extraction: " + side);
            }
        }
        var snapshot = input.getFluidInTank(0);
        snapshot.setAmount(1);
        check(h, amount(input) == 500 && amount(output) == 0, "Port leaked a mutable live stack");
        check(h, energy(m).receiveEnergy(150, true) == 150 && energy(m).getEnergyStored() == 0,
                "Energy simulation mutated storage");
        // Existing unsided maintenance access is deliberately preserved.
        check(h, fluids(m, null).drain(500, EXEC).getAmount() == 500, "Unsided maintenance was removed");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerConduitOneBatchLedger(GameTestHelper h) {
        Rig r = new Rig(h, 500, false);
        for (int tick = 0; tick < 205; tick++) r.step(true, true, true);
        check(h, amount(fluids(r.feed, null)) == 0 && amount(fluids(r.m, Direction.UP)) == 0,
                "500 mB feed was lost or duplicated");
        check(h, amount(fluids(r.m, Direction.DOWN)) == 0, "Gas remained despite available destinations");
        check(h, amount(fluids(r.hydrogen, null)) == 331 && amount(fluids(r.oxygen, null)) == 166,
                "Expected exactly 330 H2 and 165 O2, excluding the 1 mB destination identity seeds");
        check(h, r.importedEnergy == energy(r.m).getEnergyStored() + 30_000,
                "Conduit FE ledger does not equal stored FE plus one 30000 FE recipe");
        int stored = energy(r.m).getEnergyStored();
        for (int tick = 0; tick < 210; tick++) r.step(false, false, true);
        check(h, energy(r.m).getEnergyStored() == stored && r.m.getData().get(0) == 0,
                "Missing feed consumed FE or retained progress");
        check(h, amount(fluids(r.hydrogen, null)) == 331 && amount(fluids(r.oxygen, null)) == 166,
                "An exhausted feed produced a second batch");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerIndependentGasBackpressure(GameTestHelper h) {
        Rig r = new Rig(h, 500, true);
        for (int tick = 0; tick < 205; tick++) r.step(true, true, false);
        var out = fluids(r.m, Direction.DOWN);
        check(h, amount(out) == 495, "The real electrolysis batch did not complete");
        tick(r.gas);
        check(h, fluidAmount(out, r.h2(1)) == 330 && fluidAmount(out, r.o2(1)) == 0,
                "A full H2 destination starved O2 or discarded H2");
        check(h, amount(fluids(r.oxygen, null)) == 166 && amount(fluids(r.hydrogen, null)) == 16_000,
                "Backpressure changed the destination ledger");
        check(h, fluids(r.hydrogen, null).drain(r.h2(330), EXEC).getAmount() == 330,
                "Could not free exact H2 destination capacity");
        tick(r.gas);
        check(h, amount(out) == 0 && amount(fluids(r.hydrogen, null)) == 16_000,
                "H2 did not recover after freeing destination capacity");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerBlockedBatchIsAtomic(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        var recipe = recipe(h);
        fluids(m, Direction.UP).fill(water(500), EXEC);
        seedOutputs(m, stack(recipe, 0, 1320), stack(recipe, 1, 4000), stack(recipe, 1, 4000));
        charge(m, 60_000);
        for (int i = 0; i < 210; i++) tick(m);
        check(h, !running(m), "Output blockage must extinguish the process indicator");
        check(h, amount(fluids(m, Direction.UP)) == 500 && amount(fluids(m, Direction.DOWN)) == 9320,
                "Blocked recipe partially consumed or produced fluid");
        check(h, energy(m).getEnergyStored() == 60_000 && m.getData().get(14) == 1,
                "Blocked recipe consumed FE or failed to expose its aggregate flag");
        var out = fluids(m, Direction.DOWN);
        check(h, out.drain(stack(recipe, 1, 4000), EXEC).getAmount() == 4000, "Could not release output pressure");
        for (int i = 0; i < 200; i++) tick(m);
        check(h, running(m), "Recovered batch lost its final active tick");
        check(h, amount(fluids(m, Direction.UP)) == 0 && energy(m).getEnergyStored() == 30_000,
                "Recovered batch did not consume exactly 500 mB and 30000 FE");
        check(h, fluidAmount(out, stack(recipe, 0, 1)) == 1650
                && fluidAmount(out, stack(recipe, 1, 1)) == 4165, "Recovered batch lost or duplicated either product");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerPowerCutAndRestart(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        fluids(m, Direction.UP).fill(water(500), EXEC);
        paidTicks(m, 100);
        check(h, running(m), "Active batch did not light the indicator");
        check(h, m.getData().get(0) == 100 && energy(m).getEnergyStored() == 0, "Power-cut fixture is not mid-cycle");
        for (int i = 0; i < 210; i++) tick(m);
        check(h, !running(m), "Indicator retained a stale running state after power loss");
        check(h, m.getData().get(0) == 0 && amount(fluids(m, Direction.UP)) == 500
                && amount(fluids(m, Direction.DOWN)) == 0, "Power cut consumed materials or retained stale progress");
        // Preserve the established reset-on-interruption behavior, not a new pause policy.
        paidTicks(m, 199);
        check(h, amount(fluids(m, Direction.DOWN)) == 0, "Restart reused discarded progress");
        paidTicks(m, 1);
        check(h, amount(fluids(m, Direction.UP)) == 0 && amount(fluids(m, Direction.DOWN)) == 495,
                "Power restoration lost or duplicated the restarted batch");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerIndicatorFollowsWork(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        var idle = m.getBlockState();
        var inlet = m.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP);
        check(h, !running(m), "New machine is running");
        charge(m, 60_000);
        fluids(m, Direction.UP).fill(water(499), EXEC);
        tick(m);
        check(h, !running(m), "Stored FE and insufficient water lit the panel");
        fluids(m, Direction.UP).fill(water(501), EXEC);
        tick(m);
        check(h, running(m), "First paid tick did not light the panel");
        var active = m.getBlockState();
        for (int i = 1; i < 400; i++) {
            tick(m);
            check(h, m.getBlockState() == active, "Indicator flickered across consecutive batches");
        }
        tick(m);
        check(h, m.getBlockState() == idle && h.getBlockEntity(M) == m && inlet.isPresent(),
                "Stopping the indicator changed orientation, replaced the BE or invalidated a port");
        check(h, amount(fluids(m, Direction.DOWN)) == 990 && energy(m).getEnergyStored() == 0,
                "Indicator changed the two-batch ledger");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrodialyzerMembraneBatch(GameTestHelper h) {
        var m = machine(h, "electrodialyzer");
        var recipe = (IndustrialProcessRecipe) h.getLevel().getRecipeManager().byKey(
                UltraTech.id("industrial_process/electrochemistry/electrodialysis")).orElseThrow();
        charge(m, 26_400);
        tick(m);
        check(h, !running(m), "Empty membrane press lit up");
        var salt = recipe.fluidInputs().get(0).fluid();
        check(h, fluids(m, Direction.UP).fill(new FluidStack(salt, 500), EXEC) == 500, "Salt feed rejected");
        for (int i = 0; i < 220; i++) {
            tick(m);
            check(h, running(m), "Membrane batch lost its activity signal");
        }
        tick(m);
        var out = fluids(m, Direction.DOWN);
        check(h, !running(m) && energy(m).getEnergyStored() == 0 && amount(fluids(m, Direction.UP)) == 0,
                "Membrane press did not stop cleanly");
        check(h, fluidAmount(out, stack(recipe, 0, 1)) == 300 && fluidAmount(out, stack(recipe, 1, 1)) == 200,
                "Membrane separation changed its water or brine yield");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void platingLevelsAndOutputs(GameTestHelper h) {
        var m = machine(h, InstrumentedProcessMachineBlock.PLATING_TANK);
        var input = fluids(m, Direction.UP);
        check(h, m instanceof ElectroplatingTankBlockEntity && input.getTanks() == 3, "Bath placement mismatch");
        String[] metals = {"copper", "nickel", "gold"};
        for (int i = 0; i < metals.length; i++) {
            var recipe = (IndustrialProcessRecipe) h.getLevel().getRecipeManager().byKey(
                    UltraTech.id("industrial_process/electrochemistry/plating/" + metals[i])).orElseThrow();
            int amount = 4000 >> i;
            check(h, input.fill(new FluidStack(recipe.fluidInputs().get(0).fluid(), amount), EXEC) == amount,
                    "Electrolyte fill failed");
        }
        charge(m, 18000);
        tick(m);
        var tag = m.getUpdateTag();
        check(h, !running(m) && tag.getInt("level0") == 16 && tag.getInt("level1") == 8
                && tag.getInt("level2") == 4 && !tag.contains("inventory"), "Wrong idle levels or packet payload");
        var replica = IndustrialProcessMachineBlockEntity.create(M, m.getBlockState());
        replica.handleUpdateTag(tag);
        var baths = replica.getModelData().get(ElectroplatingTankBlockEntity.BATHS);
        check(h, baths != null && baths.get(1).step() == 8 && baths.get(2).fluid() == input.getFluidInTank(2).getFluid(),
                "Client bath projection lost a fluid or level");
        var blank = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(UltraTech.id("precision_metal_blank"));
        m.getItemHandler().setStackInSlot(0, new net.minecraft.world.item.ItemStack(blank));
        for (int i = 0; i < 180; i++) tick(m);
        check(h, running(m) && amount(input) == 6750 && energy(m).getEnergyStored() == 0
                && !m.getItemHandler().getStackInSlot(IndustrialProcessMachineBlockEntity.OUTPUT_START).isEmpty(),
                "Incorrect plating batch ledger");
        var after = m.getUpdateTag();
        check(h, after.getInt("level0") + after.getInt("level1") + after.getInt("level2") == 27,
                "One batch must consume exactly one visible step");
        for (int i = 0; i < 3; i++) input.drain(input.getFluidInTank(i).copy(), EXEC);
        tick(m);
        replica.handleUpdateTag(m.getUpdateTag());
        check(h, !running(m) && replica.getModelData().get(ElectroplatingTankBlockEntity.BATHS).stream()
                .allMatch(b -> b.step() == 0), "Drained bath retained a liquid surface");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void centrifugeRotorFollowsPaidTicks(GameTestHelper h) {
        var m = (RadiologicalProcessMachineBlockEntity) machine(h, CentrifugeBlock.ID);
        var recipe = (IndustrialProcessRecipe) h.getLevel().getRecipeManager().byKey(
                UltraTech.id("industrial_process/midgame/nuclear_fuel_cycle/" + CentrifugeBlock.ID)).orElseThrow();
        var feed = new FluidStack(recipe.fluidInputs().get(0).fluid(), recipe.fluidInputs().get(0).amount());
        int cost = recipe.energyPerTick();
        charge(m, cost);
        drive(m);
        check(h, !running(m) && m.rotorAngle(.75F) == 0, "Power alone spun the rotor");
        check(h, m.getBlockState().getValue(CentrifugeBlock.PAUSE) == CentrifugeBlock.Pause.WAITING, "Missing idle pilot");
        var in = fluids(m, Direction.UP);
        in.fill(feed.copy(), EXEC);
        drive(m);
        check(h, running(m) && m.rotorAngle(.75F) > m.rotorAngle(.25F), "Rotor did not interpolate");
        drive(m);
        float parked = m.rotorAngle(0);
        check(h, !running(m) && parked > 0 && parked == m.rotorAngle(.75F), "Rotor jumped home or coasted");
        check(h, m.getBlockState().getValue(CentrifugeBlock.PAUSE) == CentrifugeBlock.Pause.NO_POWER, "Incorrect power pilot");
        charge(m, cost);
        var out = fluids(m, Direction.DOWN);
        seedOutputs(m, stack(recipe, 0, 4000), stack(recipe, 0, 4000), stack(recipe, 0, 4000));
        drive(m);
        check(h, !running(m) && parked == m.rotorAngle(.5F), "Blocked output moved rotor");
        check(h, m.getBlockState().getValue(CentrifugeBlock.PAUSE) == CentrifugeBlock.Pause.BLOCKED, "Missing output warning");
        out.drain(stack(recipe, 0, 4000), EXEC);
        for (int batch = 0; batch < 2; batch++) {
            if (batch > 0) in.fill(feed.copy(), EXEC);
            for (int i = 0; i < recipe.processingTime(); i++) {
                if (i != 0 || batch != 0) charge(m, cost);
                drive(m);
                check(h, running(m), "Rotor stopped between paid ticks");
                if (batch == 0 && i == 0) check(h, m.rotorAngle(0) == parked, "Resume changed the angle");
            }
        }
        drive(m);
        check(h, !running(m) && amount(in) == 0 && h.getBlockEntity(M) == m, "Batch completion or BE changed");
        check(h, m.getBlockState().getValue(CentrifugeBlock.PAUSE) == CentrifugeBlock.Pause.WAITING, "Stale warning after completion");
        h.succeed();
    }

    private static void drive(RadiologicalProcessMachineBlockEntity m) {
        RadiologicalProcessMachineBlockEntity.serverTick(m.getLevel(), m.getBlockPos(), m.getBlockState(), m);
        m.tickRotor(m.getBlockState());
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void centrifugeClearanceAndRemoval(GameTestHelper h) {
        var block = (CentrifugeBlock) ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(CentrifugeBlock.ID).get();
        var pos = h.absolutePos(M);
        var level = h.getLevel();
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
                Direction.UP, pos, false);
        var placement = new net.minecraft.world.item.context.BlockPlaceContext(h.makeMockSurvivalPlayer(),
                net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(block), hit);
        h.setBlock(M.above(), net.minecraft.world.level.block.Blocks.STONE);
        check(h, block.getStateForPlacement(placement) == null, "Machine would overwrite a ceiling");
        level.removeBlock(pos.above(), false);
        check(h, block.getStateForPlacement(placement) != null, "Clear placement rejected");
        h.setBlock(M, block);
        check(h, level.getBlockState(pos.above()).is(ModBlocks.CENTRIFUGE_HEAD.get())
                && level.getBlockEntity(pos.above()) == null, "Head missing or owns a duplicate BE");
        level.removeBlock(pos, false);
        check(h, level.isEmptyBlock(pos.above()), "Orphan head");
        h.setBlock(M, block);
        level.removeBlock(pos.above(), false);
        check(h, level.isEmptyBlock(pos), "Orphan base");
        h.succeed();
    }

    private static boolean running(IndustrialProcessMachineBlockEntity machine) {
        return machine.getBlockState().getValue(InstrumentedProcessMachineBlock.RUNNING);
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerPartialFeedRecovers(GameTestHelper h) {
        Rig r = new Rig(h, 499, false);
        for (int i = 0; i < 205; i++) r.step(true, true, true);
        check(h, amount(fluids(r.m, Direction.UP)) == 499 && amount(fluids(r.hydrogen, null)) == 1
                && amount(fluids(r.oxygen, null)) == 1 && r.m.getData().get(0) == 0,
                "An incomplete feed started a batch");
        check(h, r.importedEnergy == energy(r.m).getEnergyStored(), "An incomplete feed consumed FE");
        fluids(r.feed, null).fill(water(1), EXEC);
        for (int i = 0; i < 205; i++) r.step(true, true, true);
        check(h, amount(fluids(r.hydrogen, null)) == 331 && amount(fluids(r.oxygen, null)) == 166,
                "Supplying the missing 1 mB did not recover exactly one batch");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerReloadAndTypedDrain(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        var recipe = recipe(h);
        fluids(m, Direction.UP).fill(water(500), EXEC);
        paidTicks(m, 50);
        CompoundTag saved = m.saveWithoutMetadata();
        check(h, saved.getInt("progress") == 50, "Expected real partial progress");
        m.load(saved);
        paidTicks(m, 150);
        var out = fluids(m, Direction.DOWN);
        check(h, amount(fluids(m, Direction.UP)) == 0 && amount(out) == 495, "NBT reload lost progress or duplicated output");
        check(h, out.drain(stack(recipe, 0, 100), SIM).getAmount() == 100 && amount(out) == 495,
                "Drain simulation mutated output");
        check(h, out.drain(stack(recipe, 1, 100), EXEC).getAmount() == 100
                && fluidAmount(out, stack(recipe, 0, 1)) == 330, "Typed O2 drain extracted H2");
        m.load(m.saveWithoutMetadata());
        for (int i = 0; i < 210; i++) tick(m);
        check(h, amount(out) == 395, "Reload replayed a completed batch or lost remaining output");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerTaggedRoutingIsolation(GameTestHelper h) {
        Rig r = new Rig(h, 0, false);
        var a = r.h2(330);
        a.getOrCreateTag().putString("audit_grade", "A");
        var b = r.h2(165);
        b.getOrCreateTag().putString("audit_grade", "B");
        seedOutputs(r.m, a, b, FluidStack.EMPTY);
        var destination = fluids(r.hydrogen, null);
        destination.drain(Integer.MAX_VALUE, EXEC);
        destination.fill(new FluidStack(b, 1), EXEC);
        for (Direction side : Direction.values()) r.oxygen.setSideMode(side, SideModeBlockEntity.MODE_DISABLED);
        tick(r.gas);
        var out = fluids(r.m, Direction.DOWN);
        check(h, out.getFluidInTank(0).isFluidEqual(a) && out.getFluidInTank(0).getAmount() == 330,
                "Routing drained or relabeled the incompatible grade A");
        check(h, amount(out) == 330 && destination.getFluidInTank(0).isFluidEqual(b)
                && amount(destination) == 166, "Routing starved grade B or merged incompatible tags");
        check(h, out.drain(r.h2(1), EXEC).isEmpty(), "Untagged drain matched tagged output");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerSharedGasRateBudget(GameTestHelper h) {
        Rig r = new Rig(h, 0, false);
        seedOutputs(r.m, r.h2(3000), r.o2(3000), FluidStack.EMPTY);
        tick(r.gas);
        int delivered = amount(fluids(r.hydrogen, null)) + amount(fluids(r.oxygen, null)) - 2;
        check(h, delivered == 1280 && amount(fluids(r.m, Direction.DOWN)) == 6000 - delivered,
                "Each fluid received a separate rate budget or the transfer ledger changed");
        for (int i = 0; i < 4; i++) tick(r.gas);
        check(h, amount(fluids(r.m, Direction.DOWN)) == 0
                && amount(fluids(r.hydrogen, null)) == 3001 && amount(fluids(r.oxygen, null)) == 3001,
                "Multi-tick gas routing lost or duplicated either fluid");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void electrolyzerCapsAndOtherMachines(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        var input = m.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP);
        var output = m.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.DOWN);
        check(h, input.isPresent() && output.isPresent(), "Pilot capabilities are missing");
        m.invalidateCaps();
        check(h, !input.isPresent() && !output.isPresent(), "Removed pilot retained live capability optionals");
        m.onLoad();
        check(h, fluids(m, Direction.UP).fill(water(1), EXEC) == 1, "Pilot capability did not recover on load");
        var other = machine(h, "water_softener");
        check(h, !other.getBlockState().hasProperty(InstrumentedProcessMachineBlock.RUNNING),
                "The pilot changed unrelated machine state definitions");
        check(h, fluids(other, Direction.DOWN).fill(water(1), EXEC) == 1,
                "Pilot operation limits leaked into another process-machine output");
        fluids(other, Direction.UP).fill(water(1), EXEC);
        check(h, fluids(other, Direction.UP).drain(1, EXEC).getAmount() == 1,
                "Pilot operation limits leaked into another process-machine input");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void processPortIsolation(GameTestHelper h) {
        var m = machine(h, "electroplating_tank");
        int item = Direction.EAST.ordinal(), fluid = ProcessPorts.FLUIDS + item;
        var ref = m.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.EAST);
        var held = ref.orElseThrow(IllegalStateException::new);
        var bath = fluids(m, Direction.EAST);
        check(h, m.configurePort(item) && !ref.isPresent(), "Old item lease was not invalidated");
        var stack = new ItemStack(Items.IRON_INGOT);
        check(h, held.insertItem(0, stack, false).isEmpty() && held.extractItem(0, 1, false).isEmpty(), "Reverse input");
        m.configurePort(item);
        m.getItemHandler().setStackInSlot(3, stack.copy());
        check(h, held.extractItem(0, 1, false).isEmpty() && !held.extractItem(3, 1, false).isEmpty()
                && !held.insertItem(1, stack, true).isEmpty(), "Output stole feed or accepted insertion");
        m.configurePort(item);
        check(h, !m.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.EAST).isPresent()
                && held.extractItem(0, 1, false).isEmpty(), "Closed face still exported");
        m.configurePort(fluid);
        check(h, bath.fill(water(10), EXEC) == 10 && bath.drain(10, EXEC).isEmpty(), "Fluid direction failed");
        m.configurePort(fluid);
        check(h, bath.fill(water(1), EXEC) == 0 && !m.configurePort(ProcessPorts.PUSH_FLUID)
                && !m.configurePort(-1) && !m.configurePort(ProcessPorts.PAUSED), "Invalid setting accepted");
        var saved = m.saveWithoutMetadata();
        m.configurePort(item);
        m.load(saved);
        check(h, m.portData().get(item) == ProcessPorts.CLOSED && m.portData().get(fluid) == ProcessPorts.CLOSED,
                "Reload lost port modes");
        saved.remove("process_ports");
        m.load(saved);
        check(h, m.portData().get(item) == ProcessPorts.DEFAULT && bath.drain(10, EXEC).getAmount() == 10,
                "Legacy save did not regain default access");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void processSignalPauseResume(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        fluids(m, Direction.UP).fill(water(1000), EXEC);
        charge(m, 900);
        tick(m);
        m.configurePort(ProcessPorts.SIGNAL);
        tick(m);
        check(h, m.getData().get(0) == 1 && energy(m).getEnergyStored() == 750 && m.getData().get(8) == 0
                && !m.getBlockState().getValue(InstrumentedProcessMachineBlock.RUNNING), "High mode spent FE while paused");
        h.setBlock(M.above(), Blocks.REDSTONE_BLOCK);
        tick(m);
        check(h, m.getData().get(0) == 2 && energy(m).getEnergyStored() == 600, "High did not resume");
        m.configurePort(ProcessPorts.SIGNAL);
        tick(m);
        check(h, m.getData().get(0) == 2 && m.portData().get(ProcessPorts.PAUSED) == 1, "Low ran while powered");
        h.setBlock(M.above(), Blocks.AIR);
        tick(m);
        check(h, m.getData().get(0) == 3 && energy(m).getEnergyStored() == 450, "Low did not resume");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void processAutoItems(GameTestHelper h) {
        var m = machine(h, "electroplating_tank");
        h.setBlock(M.west(), Blocks.BARREL);
        h.setBlock(M.east(), Blocks.BARREL);
        var src = (BarrelBlockEntity) h.getBlockEntity(M.west());
        var dst = (BarrelBlockEntity) h.getBlockEntity(M.east());
        var blank = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(UltraTech.id("precision_metal_blank"));
        src.setItem(0, new ItemStack(Items.DIRT));
        src.setItem(1, new ItemStack(blank));
        m.getItemHandler().setStackInSlot(3, new ItemStack(Items.COPPER_INGOT));
        m.configurePort(Direction.WEST.ordinal());
        m.configurePort(Direction.EAST.ordinal());
        m.configurePort(Direction.EAST.ordinal());
        m.configurePort(ProcessPorts.PULL_ITEMS);
        m.configurePort(ProcessPorts.PUSH_ITEMS);
        h.runAfterDelay(23, () -> {
            check(h, src.getItem(0).is(Items.DIRT) && src.getItem(1).isEmpty()
                    && m.getItemHandler().getStackInSlot(0).is(blank), "Pull failed recipe filtering");
            check(h, dst.getItem(0).is(Items.COPPER_INGOT) && m.getItemHandler().getStackInSlot(3).isEmpty(),
                    "Product was lost or duplicated");
            h.succeed();
        });
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_automation")
    public static void processAutoFluids(GameTestHelper h) {
        var m = machine(h, "water_electrolyzer");
        h.setBlock(M.west(), ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("water_electrolyzer").get());
        h.setBlock(M.east(), ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("water_electrolyzer").get());
        var src = (IndustrialProcessMachineBlockEntity) h.getBlockEntity(M.west());
        var dst = (IndustrialProcessMachineBlockEntity) h.getBlockEntity(M.east());
        src.onLoad();
        dst.onLoad();
        seedOutputs(src, water(50));
        seedOutputs(m, stack(recipe(h), 0, 50));
        int west = ProcessPorts.FLUIDS + Direction.WEST.ordinal(), east = ProcessPorts.FLUIDS + Direction.EAST.ordinal();
        src.configurePort(east);
        src.configurePort(east);
        m.configurePort(west);
        m.configurePort(east);
        m.configurePort(east);
        m.configurePort(ProcessPorts.PULL_FLUID);
        m.configurePort(ProcessPorts.PUSH_FLUID);
        h.runAfterDelay(23, () -> {
            check(h, amount(fluids(src, Direction.DOWN)) == 0 && amount(fluids(m, Direction.UP)) == 50,
                    "Fluid pull did not conserve volume");
            check(h, amount(fluids(m, Direction.DOWN)) == 0 && amount(fluids(dst, Direction.UP)) == 50,
                    "Fluid push did not conserve volume");
            h.succeed();
        });
    }

    private static IndustrialProcessRecipe recipe(GameTestHelper h) {
        return (IndustrialProcessRecipe) h.getLevel().getRecipeManager().byKey(
                UltraTech.id("industrial_process/electrochemistry/water_electrolysis")).orElseThrow();
    }
    private static IndustrialProcessMachineBlockEntity machine(GameTestHelper h, String id) {
        h.setBlock(M, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(id).get());
        var m = (IndustrialProcessMachineBlockEntity) h.getBlockEntity(M);
        m.onLoad();
        return m;
    }
    private static IFluidHandler fluids(BlockEntity be, Direction side) {
        return be.getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElseThrow(IllegalStateException::new);
    }
    private static IEnergyStorage energy(BlockEntity be) {
        return be.getCapability(ForgeCapabilities.ENERGY).orElseThrow(IllegalStateException::new);
    }
    private static int amount(IFluidHandler handler) {
        int total = 0;
        for (int i = 0; i < handler.getTanks(); i++) total += handler.getFluidInTank(i).getAmount();
        return total;
    }
    private static int fluidAmount(IFluidHandler handler, FluidStack type) {
        int total = 0;
        for (int i = 0; i < handler.getTanks(); i++) {
            var stack = handler.getFluidInTank(i);
            if (stack.isFluidEqual(type)) total += stack.getAmount();
        }
        return total;
    }
    private static FluidStack water(int amount) { return new FluidStack(Fluids.WATER, amount); }
    private static FluidStack stack(IndustrialProcessRecipe recipe, int index, int amount) {
        return new FluidStack(recipe.fluidResults().get(index).fluid(), amount);
    }
    private static void seedOutputs(IndustrialProcessMachineBlockEntity m, FluidStack... contents) {
        CompoundTag tag = m.saveWithoutMetadata();
        ListTag tanks = new ListTag();
        Arrays.stream(contents).forEach(s -> tanks.add(s.writeToNBT(new CompoundTag())));
        tag.put("output_fluids", tanks);
        m.load(tag);
    }
    private static void charge(IndustrialProcessMachineBlockEntity m, int amount) {
        while (amount > 0) {
            int accepted = energy(m).receiveEnergy(amount, false);
            if (accepted <= 0) throw new IllegalStateException("Could not charge machine");
            amount -= accepted;
        }
    }
    private static void paidTicks(IndustrialProcessMachineBlockEntity m, int count) {
        for (int i = 0; i < count; i++) { charge(m, 150); tick(m); }
    }
    private static void tick(IndustrialProcessMachineBlockEntity m) {
        IndustrialProcessMachineBlockEntity.serverTick(m.getLevel(), m.getBlockPos(), m.getBlockState(), m);
    }
    private static void tick(ConduitBundleBlockEntity b) {
        ConduitBundleBlockEntity.serverTick(b.getLevel(), b.getBlockPos(), b.getBlockState(), b);
    }
    private static void check(GameTestHelper h, boolean condition, String reason) { h.assertTrue(condition, reason); }

    private static final class Rig {
        final IndustrialProcessMachineBlockEntity m;
        final FluidTankBlockEntity feed, hydrogen, oxygen;
        final ConduitBundleBlockEntity water, power, gas;
        final IndustrialProcessRecipe recipe;
        int importedEnergy;

        Rig(GameTestHelper h, int feedAmount, boolean fullHydrogen) {
            recipe = recipe(h);
            check(h, recipe.processingTime() == 200 && recipe.energyPerTick() == 150,
                    "Ledger fixture no longer matches the real recipe budget");
            m = machine(h, "water_electrolyzer");
            feed = tank(h, new BlockPos(0, 2, 2), Direction.EAST, SideModeBlockEntity.MODE_OUTPUT);
            if (feedAmount > 0) fluids(feed, null).fill(water(feedAmount), EXEC);
            hydrogen = tank(h, new BlockPos(1, 1, 2), Direction.EAST, SideModeBlockEntity.MODE_INPUT);
            oxygen = tank(h, new BlockPos(3, 1, 2), Direction.WEST, SideModeBlockEntity.MODE_INPUT);
            fluids(hydrogen, null).fill(h2(fullHydrogen ? 16_000 : 1), EXEC);
            fluids(oxygen, null).fill(o2(1), EXEC);
            water = conduit(h, new BlockPos(1, 2, 2), ConduitKind.FLUID, "copper");
            water.setSideMode(Direction.WEST, SideModeBlockEntity.MODE_INPUT);
            water.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_OUTPUT);
            power = conduit(h, new BlockPos(3, 2, 2), ConduitKind.ELECTRIC, "copper");
            power.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_INPUT);
            power.setSideMode(Direction.WEST, SideModeBlockEntity.MODE_OUTPUT);
            gas = conduit(h, new BlockPos(2, 1, 2), ConduitKind.GAS, "steel");
            gas.setSideMode(Direction.UP, SideModeBlockEntity.MODE_INPUT);
            gas.setSideMode(Direction.WEST, SideModeBlockEntity.MODE_OUTPUT);
            gas.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_OUTPUT);
            h.setBlock(new BlockPos(4, 2, 2), ModBlocks.CREATIVE_ENERGY_CORE.get());
            ((CreativeEnergyCoreBlockEntity) h.getBlockEntity(new BlockPos(4, 2, 2))).onLoad();
        }
        FluidStack h2(int n) { return stack(recipe, 0, n); }
        FluidStack o2(int n) { return stack(recipe, 1, n); }
        void step(boolean feedEnabled, boolean powerEnabled, boolean exhaustEnabled) {
            if (feedEnabled) tick(water);
            if (powerEnabled) {
                int before = energy(m).getEnergyStored();
                tick(power);
                importedEnergy += energy(m).getEnergyStored() - before;
            }
            tick(m);
            if (exhaustEnabled) tick(gas);
        }
    }

    private static FluidTankBlockEntity tank(GameTestHelper h, BlockPos p, Direction face, int mode) {
        h.setBlock(p, ModBlocks.FLUID_TANK_BLOCKS.get("basic").get());
        var tank = (FluidTankBlockEntity) h.getBlockEntity(p);
        tank.onLoad();
        for (Direction side : Direction.values()) tank.setSideMode(side, SideModeBlockEntity.MODE_DISABLED);
        tank.setSideMode(face, mode);
        return tank;
    }
    private static ConduitBundleBlockEntity conduit(GameTestHelper h, BlockPos p, ConduitKind kind, String tier) {
        h.setBlock(p, ModBlocks.CONDUIT_BUNDLE.get());
        var conduit = (ConduitBundleBlockEntity) h.getBlockEntity(p);
        conduit.onLoad();
        if (!conduit.addConduit(kind, ConduitTier.TIERS.stream().filter(t -> t.id().equals(tier)).findFirst().orElseThrow()))
            throw new IllegalStateException("Could not install conduit");
        for (Direction side : Direction.values()) conduit.setSideMode(side, SideModeBlockEntity.MODE_DISABLED);
        return conduit;
    }
}
