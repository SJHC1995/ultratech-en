package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.item.ConduitItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

/** Real item interaction and vanilla loot entry points; not client/render acceptance. */
@net.minecraftforge.gametest.GameTestHolder(UltraTech.MODID)
@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class ConduitInteractionGameTests {
    private static final BlockPos POS = new BlockPos(2, 2, 2);
    private static final ConduitTier COPPER = tier("copper");
    private static final ConduitTier STEEL = tier("steel");

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void sameTierRefusesWithoutConsumptionOrAdjacentPlacement(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, COPPER);
        FakePlayer player = actor(helper, false);
        ItemStack held = stack(ConduitKind.ELECTRIC, COPPER, 5);
        CompoundTag tag = new CompoundTag();
        tag.putString("test_marker", "keep");
        held.setTag(tag);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        CompoundTag before = bundle.saveWithoutMetadata().copy();
        for (int i = 0; i < 3; i++) use(helper, player, POS);
        helper.assertTrue(held.getCount() == 5 && tag.equals(held.getTag()), "Same-tier refusal consumed or changed the held stack");
        helper.assertTrue(before.equals(bundle.saveWithoutMetadata()), "Same-tier refusal mutated bundle state");
        helper.assertTrue(helper.getBlockState(POS.east()).isAir(), "A refused bundle edit fell through to adjacent placement");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void downgradeRefusesWithoutConsumption(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, STEEL);
        FakePlayer player = actor(helper, false);
        ItemStack held = stack(ConduitKind.ELECTRIC, COPPER, 4);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        use(helper, player, POS);
        helper.assertTrue(bundle.tierFor(ConduitKind.ELECTRIC).equals(STEEL), "A lower tier replaced a higher tier");
        helper.assertTrue(held.getCount() == 4, "Downgrade refusal consumed an item");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void upgradeConsumesExactlyOneAndKeepsOtherKindsAndFaces(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, COPPER);
        bundle.addConduit(ConduitKind.ITEM, COPPER);
        bundle.setSideMode(Direction.NORTH, SideModeBlockEntity.MODE_DISABLED);
        bundle.setSideMode(Direction.SOUTH, SideModeBlockEntity.MODE_OUTPUT);
        FakePlayer player = actor(helper, false);
        ItemStack held = stack(ConduitKind.ELECTRIC, STEEL, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        helper.assertTrue(use(helper, player, POS).consumesAction(), "A valid upgrade was not handled");
        helper.assertTrue(held.getCount() == 2, "Upgrade must consume exactly one new conduit");
        helper.assertTrue(bundle.tierFor(ConduitKind.ELECTRIC).equals(STEEL), "Upgrade did not install the new tier");
        helper.assertTrue(bundle.tierFor(ConduitKind.ITEM).equals(COPPER) && bundle.conduitCount() == 2, "Upgrade changed unrelated installed kinds");
        helper.assertTrue(bundle.getSideMode(Direction.NORTH) == SideModeBlockEntity.MODE_DISABLED
                && bundle.getSideMode(Direction.SOUTH) == SideModeBlockEntity.MODE_OUTPUT, "Upgrade erased face configuration");
        use(helper, player, POS);
        helper.assertTrue(held.getCount() == 2, "Repeated upgrade interaction consumed another item");
        helper.assertTrue(player.getInventory().countItem(item(ConduitKind.ELECTRIC, COPPER)) == 0, "Upgrade refunded the old conduit");
        helper.assertTrue(dropped(helper).isEmpty(), "Upgrade spawned an old-tier refund");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void creativeUpgradeKeepsHeldStackButStillRefusesDowngrades(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, COPPER);
        FakePlayer player = actor(helper, true);
        ItemStack held = stack(ConduitKind.ELECTRIC, STEEL, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        use(helper, player, POS);
        helper.assertTrue(held.getCount() == 2 && bundle.tierFor(ConduitKind.ELECTRIC).equals(STEEL), "Creative upgrade consumed the held item or did not upgrade");
        player.setItemInHand(InteractionHand.MAIN_HAND, stack(ConduitKind.ELECTRIC, COPPER, 2));
        use(helper, player, POS);
        helper.assertTrue(bundle.tierFor(ConduitKind.ELECTRIC).equals(STEEL), "Creative mode bypassed upgrade-only ordering");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void fullBundleRejectsNewKindButAllowsExistingKindUpgrade(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        for (ConduitKind kind : List.of(ConduitKind.ELECTRIC, ConduitKind.ITEM, ConduitKind.FLUID, ConduitKind.REDSTONE)) {
            bundle.addConduit(kind, COPPER);
        }
        FakePlayer player = actor(helper, false);
        ItemStack held = stack(ConduitKind.GAS, STEEL, 4);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        use(helper, player, POS);
        helper.assertTrue(held.getCount() == 4 && !bundle.hasConduit(ConduitKind.GAS), "Full bundle consumed or installed a fifth kind");
        helper.assertTrue(helper.getBlockState(POS.east()).isAir(), "Full bundle refusal placed an adjacent bundle");
        ItemStack upgrade = stack(ConduitKind.ELECTRIC, STEEL, 4);
        player.setItemInHand(InteractionHand.MAIN_HAND, upgrade);
        use(helper, player, POS);
        helper.assertTrue(bundle.conduitCount() == 4 && bundle.tierFor(ConduitKind.ELECTRIC).equals(STEEL)
                && upgrade.getCount() == 3, "Full bundle refused a valid upgrade");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void directMutationRejectsSameLowerAndUnsupportedTiers(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        helper.assertTrue(bundle.addConduit(ConduitKind.ELECTRIC, STEEL), "Initial install failed");
        CompoundTag before = bundle.saveWithoutMetadata().copy();
        helper.assertTrue(!bundle.addConduit(ConduitKind.ELECTRIC, STEEL), "Same-tier direct mutation reported a change");
        helper.assertTrue(!bundle.addConduit(ConduitKind.ELECTRIC, COPPER), "Downgrade direct mutation reported a change");
        helper.assertTrue(!bundle.addConduit(ConduitKind.ELECTRIC, tier("wooden")), "Unsupported kind/tier pair was accepted");
        helper.assertTrue(!bundle.addConduit(ConduitKind.ITEM, new ConduitTier("unknown", "Unknown", "Unknown", 1, 1, 0)), "Unknown tier was silently mapped to wooden");
        helper.assertTrue(before.equals(bundle.saveWithoutMetadata()), "Rejected direct mutation changed the saved bundle");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void ordinaryLootReturnsOnePlainItemPerInstalledKind(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        List<ItemStack> expected = new ArrayList<>();
        for (ConduitKind kind : List.of(ConduitKind.ELECTRIC, ConduitKind.ITEM, ConduitKind.FLUID, ConduitKind.REDSTONE)) {
            bundle.addConduit(kind, COPPER);
            expected.add(stack(kind, COPPER, 1));
            bundle.setSideMode(Direction.NORTH, SideModeBlockEntity.MODE_DISABLED);
            List<ItemStack> loot = loot(helper, bundle);
            assertLoot(helper, loot, expected);
            assertLoot(helper, loot(helper, bundle), expected);
        }
        helper.assertTrue(bundle.conduitCount() == 4, "Loot preview destructively cleared the bundle");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void upgradedLootDoesNotRefundConsumedOldTier(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, COPPER);
        bundle.addConduit(ConduitKind.ELECTRIC, STEEL);
        assertLoot(helper, loot(helper, bundle), List.of(stack(ConduitKind.ELECTRIC, STEEL, 1)));
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void saveReloadLootAndRebuildKeepTiersButClearFaceModes(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.GAS, STEEL);
        bundle.addConduit(ConduitKind.FLUID, COPPER);
        bundle.setSideMode(Direction.EAST, SideModeBlockEntity.MODE_DISABLED);
        CompoundTag saved = bundle.saveWithoutMetadata().copy();
        helper.setBlock(POS, net.minecraft.world.level.block.Blocks.AIR);
        bundle = bundle(helper);
        bundle.load(saved);
        List<ItemStack> loot = loot(helper, bundle);
        assertLoot(helper, loot, List.of(stack(ConduitKind.GAS, STEEL, 1), stack(ConduitKind.FLUID, COPPER, 1)));
        helper.setBlock(POS, net.minecraft.world.level.block.Blocks.AIR);
        FakePlayer player = actor(helper, false);
        for (ItemStack drop : loot) {
            player.setItemInHand(InteractionHand.MAIN_HAND, drop);
            helper.assertTrue(use(helper, player, POS).consumesAction(), "Dropped conduit could not rebuild the bundle");
        }
        ConduitBundleBlockEntity rebuilt = (ConduitBundleBlockEntity) helper.getBlockEntity(POS);
        helper.assertTrue(rebuilt.tierFor(ConduitKind.GAS).equals(STEEL)
                && rebuilt.tierFor(ConduitKind.FLUID).equals(COPPER), "Rebuild lost kind/tier identity");
        for (Direction face : Direction.values()) helper.assertTrue(rebuilt.getSideMode(face) == SideModeBlockEntity.MODE_BOTH, "Rebuild retained discarded face modes");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void normalPlayerBreakDropsOnceAndRepeatedBreakDoesNotDuplicate(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, STEEL);
        bundle.addConduit(ConduitKind.ITEM, COPPER);
        FakePlayer player = actor(helper, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        helper.assertTrue(player.gameMode.destroyBlock(bundle.getBlockPos()), "Survival game-mode break was rejected");
        assertLoot(helper, dropped(helper), List.of(stack(ConduitKind.ELECTRIC, STEEL, 1), stack(ConduitKind.ITEM, COPPER, 1)));
        player.gameMode.destroyBlock(helper.absolutePos(POS));
        assertLoot(helper, dropped(helper), List.of(stack(ConduitKind.ELECTRIC, STEEL, 1), stack(ConduitKind.ITEM, COPPER, 1)));
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void emptyBundleLootDoesNotMintARecoverableShell(GameTestHelper helper) {
        assertLoot(helper, loot(helper, bundle(helper)), List.of());
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void catalogTierOrderingAndRegisteredDropsAgree(GameTestHelper helper) {
        int checked = 0;
        for (ConduitKind kind : ConduitKind.values()) {
            for (ConduitTier oldTier : ConduitTier.TIERS) {
                if (!kind.isAvailableFor(oldTier)) continue;
                for (ConduitTier requested : ConduitTier.TIERS) {
                    ConduitBundleBlockEntity bundle = bundle(helper);
                    helper.assertTrue(bundle.addConduit(kind, oldTier), "Valid catalog fixture rejected");
                    boolean allowed = kind.isAvailableFor(requested)
                            && ConduitTier.TIERS.indexOf(requested) > ConduitTier.TIERS.indexOf(oldTier);
                    helper.assertTrue(bundle.addConduit(kind, requested) == allowed, "Incorrect tier ordering: " + kind + "/" + oldTier.id() + "/" + requested.id());
                    ConduitTier installed = allowed ? requested : oldTier;
                    helper.assertTrue(bundle.tierFor(kind).equals(installed), "Tier ordering corrupted installed state");
                    assertLoot(helper, loot(helper, bundle), List.of(stack(kind, installed, 1)));
                    checked++;
                }
            }
        }
        helper.assertTrue(checked > 250, "Catalog matrix did not cover all valid initial tiers");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void invalidLegacyTierCannotCreateAnUnregisteredDrop(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        int[] tiers = new int[ConduitKind.values().length];
        java.util.Arrays.fill(tiers, -1);
        tiers[ConduitKind.ELECTRIC.ordinal()] = 0;
        tiers[ConduitKind.ITEM.ordinal()] = Integer.MAX_VALUE;
        CompoundTag saved = bundle.saveWithoutMetadata();
        saved.putIntArray("conduit_tiers", tiers);
        bundle.load(saved);
        assertLoot(helper, loot(helper, bundle), List.of());
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void missingBlockEntityDoesNotMintAShell(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        List<ItemStack> loot = Block.getDrops(bundle.getBlockState(), helper.getLevel(), bundle.getBlockPos(), null);
        assertLoot(helper, loot, List.of());
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void creativeDeletionDoesNotStartDroppingInstalledConduits(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, STEEL);
        FakePlayer player = actor(helper, true);
        helper.assertTrue(player.gameMode.destroyBlock(bundle.getBlockPos()), "Creative deletion was rejected");
        helper.assertTrue(dropped(helper).isEmpty(), "Creative deletion started returning conduit drops");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void disabledTileDropsRuleRemainsAuthoritative(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, STEEL);
        FakePlayer player = actor(helper, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        var rule = helper.getLevel().getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS);
        boolean old = rule.get();
        try {
            rule.set(false, helper.getLevel().getServer());
            helper.assertTrue(player.gameMode.destroyBlock(bundle.getBlockPos()), "Break with disabled drops was rejected");
            helper.assertTrue(dropped(helper).isEmpty(), "Conduit drops bypassed doTileDrops");
        } finally {
            rule.set(old, helper.getLevel().getServer());
        }
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_interactions")
    public static void explosionLootKeepsTheLegacyShellUntilPolicyIsDecided(GameTestHelper helper) {
        ConduitBundleBlockEntity bundle = bundle(helper);
        bundle.addConduit(ConduitKind.ELECTRIC, STEEL);
        LootParams.Builder params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(bundle.getBlockPos()))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withParameter(LootContextParams.BLOCK_ENTITY, bundle)
                .withParameter(LootContextParams.EXPLOSION_RADIUS, 1.0F);
        assertLoot(helper, bundle.getBlockState().getDrops(params), List.of(new ItemStack(ModBlocks.CONDUIT_BUNDLE.get())));
        helper.succeed();
    }

    private static ConduitTier tier(String id) {
        return ConduitTier.TIERS.stream().filter(t -> t.id().equals(id)).findFirst().orElseThrow();
    }

    private static ConduitItem item(ConduitKind kind, ConduitTier tier) {
        return (ConduitItem) ModItems.CONDUIT_ITEMS.get(tier.id()).get(kind.id()).get();
    }

    private static ItemStack stack(ConduitKind kind, ConduitTier tier, int count) {
        return new ItemStack(item(kind, tier), count);
    }

    private static ConduitBundleBlockEntity bundle(GameTestHelper helper) {
        helper.setBlock(POS, net.minecraft.world.level.block.Blocks.AIR);
        helper.setBlock(POS, ModBlocks.CONDUIT_BUNDLE.get());
        return (ConduitBundleBlockEntity) helper.getBlockEntity(POS);
    }

    private static FakePlayer actor(GameTestHelper helper, boolean creative) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "conduit-actor"));
        player.setGameMode(creative ? GameType.CREATIVE : GameType.SURVIVAL);
        player.getInventory().clearContent();
        Vec3 center = Vec3.atCenterOf(helper.absolutePos(POS));
        player.setPos(center.x, center.y, center.z + 1.5);
        return player;
    }

    private static InteractionResult use(GameTestHelper helper, FakePlayer player, BlockPos relative) {
        BlockPos absolute = helper.absolutePos(relative);
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.EAST, absolute, false));
        return player.getMainHandItem().getItem().useOn(context);
    }

    private static List<ItemStack> loot(GameTestHelper helper, ConduitBundleBlockEntity bundle) {
        return Block.getDrops(bundle.getBlockState(), helper.getLevel(), bundle.getBlockPos(), bundle);
    }

    private static List<ItemStack> dropped(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(0.9))
                .stream().map(ItemEntity::getItem).toList();
    }

    private static void assertLoot(GameTestHelper helper, List<ItemStack> actual, List<ItemStack> expected) {
        helper.assertTrue(actual.size() == expected.size(), "Wrong number of conduit drops: " + actual);
        for (ItemStack wanted : expected) {
            long count = actual.stream().filter(s -> s.is(wanted.getItem()) && s.getCount() == 1 && !s.hasTag()).count();
            helper.assertTrue(count == 1, "Missing, duplicated or stateful conduit drop: " + wanted + " in " + actual);
        }
    }
}
