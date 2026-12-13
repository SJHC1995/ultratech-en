package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.ConnectedPipeBlock;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.CreativeEnergyCoreBlockEntity;
import com.halfsword.ultratech.blockentity.ManagedEnergyStorage;
import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.registry.ModBlocks;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Synchronous server entry-point probes, not client rendering or chunk-load acceptance. */
@net.minecraftforge.gametest.GameTestHolder(UltraTech.MODID)
@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class ConduitConnectionGameTests {
    private static final BlockPos A = new BlockPos(1, 2, 2);
    private static final BlockPos B = new BlockPos(2, 2, 2);
    private static final BlockPos C = new BlockPos(3, 2, 2);
    private static final ConduitTier COPPER = tier("copper");
    private static final ConduitTier STEEL = tier("steel");

    private ConduitConnectionGameTests() {
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void disabledOppositeFaceRemovesBothVisualArms(GameTestHelper helper) {
        for (Direction direction : Direction.values()) {
            clear(helper);
            BlockPos firstPos = new BlockPos(2, 2, 2);
            BlockPos secondPos = firstPos.relative(direction);
            bundle(helper, firstPos, ConduitKind.ELECTRIC, COPPER);
            ConduitBundleBlockEntity second = bundle(helper, secondPos, ConduitKind.ELECTRIC, COPPER);
            second.setSideMode(direction.getOpposite(), SideModeBlockEntity.MODE_DISABLED);
            helper.assertTrue(!arm(helper, firstPos, direction) && !arm(helper, secondPos, direction.getOpposite()),
                    "Disabling the opposite face left a false visual arm: " + direction);
        }
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void allFaceModePairsAgreeWithActualEnergyRouting(GameTestHelper helper) {
        int checked = 0;
        for (Direction direction : Direction.values()) {
            clear(helper);
            BlockPos firstPos = new BlockPos(2, 2, 2);
            BlockPos secondPos = firstPos.relative(direction);
            ConduitBundleBlockEntity first = bundle(helper, firstPos, ConduitKind.ELECTRIC, COPPER);
            ConduitBundleBlockEntity second = bundle(helper, secondPos, ConduitKind.ELECTRIC, COPPER);
            Probe source = energyProbe(helper, firstPos.relative(direction.getOpposite()), true, 100_000);
            Probe sink = energyProbe(helper, secondPos.relative(direction), false, 100_000);
            for (int firstMode = 0; firstMode <= 3; firstMode++) {
                for (int secondMode = 0; secondMode <= 3; secondMode++) {
                    first.setSideMode(direction, firstMode);
                    second.setSideMode(direction.getOpposite(), secondMode);
                    boolean expected = firstMode != 0 && secondMode != 0;
                    String fixture = direction + ": " + firstMode + "/" + secondMode;
                    helper.assertTrue(arm(helper, firstPos, direction) == expected,
                            "First visual arm disagrees with the two-face rule: " + fixture);
                    helper.assertTrue(arm(helper, secondPos, direction.getOpposite()) == expected,
                            "Opposite visual arm disagrees with the two-face rule: " + fixture);
                    source.energy.setEnergy(100_000);
                    sink.energy.setEnergy(0);
                    tick(first, second);
                    int expectedEnergy = expected ? ConduitKind.ELECTRIC.rate(COPPER) : 0;
                    helper.assertTrue(sink.energy.getEnergyStored() == expectedEnergy,
                            "Network discovery disagrees with visual connectivity: " + fixture);
                    helper.assertTrue(source.energy.getEnergyStored() + sink.energy.getEnergyStored() == 100_000,
                            "Compliant energy handlers lost or duplicated FE: " + fixture);
                    checked++;
                }
            }
        }
        helper.assertTrue(checked == 96, "The six-direction face matrix was incomplete");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void disabledInternalFaceSplitsAndRejoinsTheNetwork(GameTestHelper helper) {
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity middle = bundle(helper, B, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity last = bundle(helper, C, ConduitKind.ELECTRIC, COPPER);
        Probe source = energyProbe(helper, A.west(), true, 100_000);
        Probe sink = energyProbe(helper, C.east(), false, 100_000);
        middle.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_DISABLED);
        tick(first, middle, last);
        helper.assertTrue(sink.energy.getEnergyStored() == 0, "A disabled internal face still conducts invisibly");
        helper.assertTrue(source.energy.getEnergyStored() == 100_000, "A split network extracted FE without a sink");
        middle.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_INPUT);
        last.setSideMode(Direction.WEST, SideModeBlockEntity.MODE_INPUT);
        tick(first, middle, last);
        int rate = ConduitKind.ELECTRIC.rate(COPPER);
        helper.assertTrue(sink.energy.getEnergyStored() == rate, "Re-enabling the face did not merge the network");
        helper.assertTrue(source.energy.getEnergyStored() == 100_000 - rate,
                "The merged network transferred more than one controller budget");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void closedShortcutDoesNotHideAnOpenLoopRoute(GameTestHelper helper) {
        BlockPos northWest = new BlockPos(2, 2, 2);
        BlockPos northEast = northWest.east();
        BlockPos southWest = northWest.south();
        BlockPos southEast = southWest.east();
        ConduitBundleBlockEntity nw = bundle(helper, northWest, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity ne = bundle(helper, northEast, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity sw = bundle(helper, southWest, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity se = bundle(helper, southEast, ConduitKind.ELECTRIC, COPPER);
        energyProbe(helper, northWest.west(), true, 100_000);
        Probe sink = energyProbe(helper, southWest.west(), false, 100_000);
        nw.setSideMode(Direction.SOUTH, SideModeBlockEntity.MODE_DISABLED);
        tick(nw, ne, sw, se);
        helper.assertTrue(sink.energy.getEnergyStored() == ConduitKind.ELECTRIC.rate(COPPER),
                "A rejected edge marked a node visited before its valid alternate route was explored");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void kindMismatchDoesNotJoinItemAndElectricComponents(GameTestHelper helper) {
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.ELECTRIC, COPPER);
        first.addConduit(ConduitKind.ITEM, COPPER);
        ConduitBundleBlockEntity middle = bundle(helper, B, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity last = bundle(helper, C, ConduitKind.ITEM, COPPER);
        helper.assertTrue(arm(helper, A, Direction.EAST), "A shared electric kind did not draw a bundle arm");
        helper.assertTrue(!arm(helper, B, Direction.EAST) && !arm(helper, C, Direction.WEST),
                "Different conduit kinds drew a false connection");
        Probe source = itemProbe(helper, A.west());
        Probe sink = itemProbe(helper, C.east());
        source.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 64));
        for (int i = 0; i < 20; i++) tick(first, middle, last);
        helper.assertTrue(sink.items.getStackInSlot(0).isEmpty(), "Item routing crossed an electric-only bundle");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void sameKindAcrossClosedRedstoneEdgeIsNotAnExternalEndpoint(GameTestHelper helper) {
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.REDSTONE, COPPER);
        ConduitBundleBlockEntity second = bundle(helper, B, ConduitKind.REDSTONE, COPPER);
        first.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_DISABLED);
        CompoundTag saved = first.saveWithoutMetadata().copy();
        saved.putInt("last_redstone_signal", 15);
        first.load(saved);
        tick(second);
        helper.assertTrue(second.lastRedstoneSignal() == 0,
                "A closed same-kind neighbor was treated as an external redstone source");
        helper.assertTrue(first.lastRedstoneSignal() == 15, "The isolated component was ticked by another controller");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void weakestTierAndSingleComponentBudgetRemainUnchanged(GameTestHelper helper) {
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.ELECTRIC, STEEL);
        ConduitBundleBlockEntity middle = bundle(helper, B, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity last = bundle(helper, C, ConduitKind.ELECTRIC, STEEL);
        Probe source = energyProbe(helper, A.west(), true, 100_000);
        Probe sink = energyProbe(helper, C.east(), false, 100_000);
        tick(last, middle, first);
        int rate = ConduitKind.ELECTRIC.rate(COPPER);
        helper.assertTrue(sink.energy.getEnergyStored() == rate, "Member count or endpoint tier changed the network budget");
        helper.assertTrue(source.energy.getEnergyStored() == 100_000 - rate, "Multiple members performed transfers");
        helper.assertTrue(first.lastTransfer(ConduitKind.ELECTRIC) == rate
                        && middle.lastTransfer(ConduitKind.ELECTRIC) == rate
                        && last.lastTransfer(ConduitKind.ELECTRIC) == rate,
                "The weakest-tier budget was not reported to all component members");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void removingTheControllerUsesTheNextMinimumWithoutDuplicateTransfer(GameTestHelper helper) {
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity middle = bundle(helper, B, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity last = bundle(helper, C, ConduitKind.ELECTRIC, COPPER);
        Probe source = energyProbe(helper, B.above(), true, 100_000);
        Probe sink = energyProbe(helper, C.east(), false, 100_000);
        tick(first, middle, last);
        helper.setBlock(A, Blocks.AIR);
        sink.energy.setEnergy(0);
        source.energy.setEnergy(100_000);
        tick(last, middle);
        int rate = ConduitKind.ELECTRIC.rate(COPPER);
        helper.assertTrue(sink.energy.getEnergyStored() == rate && source.energy.getEnergyStored() == 100_000 - rate,
                "Controller removal lost or duplicated the next transfer budget");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void fullAndPartiallyAcceptingSinksPreserveExistingEnergyAccounting(GameTestHelper helper) {
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity middle = bundle(helper, B, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity last = bundle(helper, C, ConduitKind.ELECTRIC, COPPER);
        Probe source = energyProbe(helper, A.west(), true, 100_000);
        Probe sink = energyProbe(helper, C.east(), false, 100_000);
        sink.energy.setEnergy(100_000);
        tick(first, middle, last);
        helper.assertTrue(source.energy.getEnergyStored() == 100_000, "A full sink caused extraction");
        sink.energy.setEnergy(99_983);
        tick(first, middle, last);
        helper.assertTrue(sink.energy.getEnergyStored() == 100_000 && source.energy.getEnergyStored() == 99_983,
                "Consistent partial acceptance lost FE or changed the offered amount");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void itemRemainderStaysWithTheExistingMinimumController(GameTestHelper helper) {
        ConduitTier wooden = tier("wooden");
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.ITEM, wooden);
        ConduitBundleBlockEntity middle = bundle(helper, B, ConduitKind.ITEM, wooden);
        ConduitBundleBlockEntity last = bundle(helper, C, ConduitKind.ITEM, wooden);
        first.setSideMode(Direction.WEST, SideModeBlockEntity.MODE_INPUT);
        last.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_OUTPUT);
        Probe source = itemProbe(helper, A.west());
        Probe sink = itemProbe(helper, C.east());
        source.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 64));
        for (int i = 0; i < 19; i++) tick(last, middle, first);
        helper.assertTrue(sink.items.getStackInSlot(0).isEmpty(), "Items moved before the 1/s remainder reached 20");
        helper.assertTrue(first.saveWithoutMetadata().getIntArray("item_remainders")[ConduitKind.ITEM.ordinal()] == 19,
                "The minimum-position controller did not own the remainder");
        helper.assertTrue(middle.saveWithoutMetadata().getIntArray("item_remainders")[ConduitKind.ITEM.ordinal()] == 0,
                "A non-controller accumulated a second item budget");
        tick(last, middle, first);
        helper.assertTrue(sink.items.getStackInSlot(0).getCount() == 1 && source.items.getStackInSlot(0).getCount() == 63,
                "The twentieth tick did not move exactly one item");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_connections")
    public static void savedFaceModesRetainTheExistingSchemaAndLegacyLinks(GameTestHelper helper) {
        ConduitBundleBlockEntity first = bundle(helper, A, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity middle = bundle(helper, B, ConduitKind.ELECTRIC, COPPER);
        ConduitBundleBlockEntity last = bundle(helper, C, ConduitKind.ELECTRIC, COPPER);
        first.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_INPUT);
        middle.setSideMode(Direction.WEST, SideModeBlockEntity.MODE_OUTPUT);
        middle.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_DISABLED);
        CompoundTag saved = middle.saveWithoutMetadata().copy();
        helper.assertTrue(saved.getAllKeys().equals(Set.of("conduit_tiers", "side_modes", "item_remainders",
                        "last_transfer", "last_redstone_signal")), "The conduit persistence schema changed");
        middle.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_BOTH);
        middle.load(saved);
        ConnectedPipeBlock block = (ConnectedPipeBlock) middle.getBlockState().getBlock();
        block.refreshConnections(helper.getLevel(), middle.getBlockPos());
        ConnectedPipeBlock.refreshAdjacentPipes(helper.getLevel(), middle.getBlockPos());
        helper.assertTrue(Arrays.equals(saved.getIntArray("side_modes"), middle.saveWithoutMetadata().getIntArray("side_modes")),
                "NBT loading changed configured face modes");
        helper.assertTrue(arm(helper, A, Direction.EAST) && arm(helper, B, Direction.WEST),
                "Legacy INPUT/OUTPUT faces became directed internal edges");
        energyProbe(helper, A.west(), true, 100_000);
        Probe sink = energyProbe(helper, C.east(), false, 100_000);
        tick(first, middle, last);
        helper.assertTrue(sink.energy.getEnergyStored() == 0, "A loaded DISABLED face did not isolate the saved network");
        helper.succeed();
    }

    private static ConduitTier tier(String id) {
        return ConduitTier.TIERS.stream().filter(value -> value.id().equals(id)).findFirst().orElseThrow();
    }

    private static ConduitBundleBlockEntity bundle(GameTestHelper helper, BlockPos pos, ConduitKind kind, ConduitTier tier) {
        helper.setBlock(pos, ModBlocks.CONDUIT_BUNDLE.get());
        ConduitBundleBlockEntity bundle = (ConduitBundleBlockEntity) helper.getBlockEntity(pos);
        helper.assertTrue(bundle.addConduit(kind, tier), "Could not prepare a real registered conduit bundle");
        return bundle;
    }

    private static boolean arm(GameTestHelper helper, BlockPos pos, Direction direction) {
        return helper.getLevel().getBlockState(helper.absolutePos(pos)).getValue(ConnectedPipeBlock.propertyFor(direction));
    }

    private static void tick(ConduitBundleBlockEntity... bundles) {
        for (ConduitBundleBlockEntity bundle : bundles) {
            ConduitBundleBlockEntity.serverTick(bundle.getLevel(), bundle.getBlockPos(), bundle.getBlockState(), bundle);
        }
    }

    private static Probe energyProbe(GameTestHelper helper, BlockPos pos, boolean source, int capacity) {
        return probe(helper, pos, new ManagedEnergyStorage(capacity, source ? 0 : capacity, source ? capacity : 0), null, source);
    }

    private static Probe itemProbe(GameTestHelper helper, BlockPos pos) {
        return probe(helper, pos, null, new ItemStackHandler(1), false);
    }

    private static Probe probe(GameTestHelper helper, BlockPos pos, ManagedEnergyStorage energy, ItemStackHandler items, boolean source) {
        helper.setBlock(pos, ModBlocks.CREATIVE_ENERGY_CORE.get());
        Probe probe = new Probe(helper.absolutePos(pos), energy, items);
        if (source) energy.setEnergy(energy.getMaxEnergyStored());
        helper.getLevel().setBlockEntity(probe);
        return probe;
    }

    private static void clear(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {
                for (int z = 0; z < 5; z++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
            }
        }
    }

    /** Real registered host block, with controlled compliant external capability handlers. */
    private static final class Probe extends CreativeEnergyCoreBlockEntity {
        private final ManagedEnergyStorage energy;
        private final ItemStackHandler items;
        private final LazyOptional<ManagedEnergyStorage> energyCapability;
        private final LazyOptional<ItemStackHandler> itemCapability;

        private Probe(BlockPos pos, ManagedEnergyStorage energy, ItemStackHandler items) {
            super(pos, ModBlocks.CREATIVE_ENERGY_CORE.get().defaultBlockState());
            this.energy = energy;
            this.items = items;
            energyCapability = energy == null ? LazyOptional.empty() : LazyOptional.of(() -> energy);
            itemCapability = items == null ? LazyOptional.empty() : LazyOptional.of(() -> items);
        }

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
            if (capability == ForgeCapabilities.ENERGY) return energyCapability.cast();
            if (capability == ForgeCapabilities.ITEM_HANDLER) return itemCapability.cast();
            return super.getCapability(capability, side);
        }

        @Override
        public void invalidateCaps() {
            super.invalidateCaps();
            energyCapability.invalidate();
            itemCapability.invalidate();
        }
    }
}
