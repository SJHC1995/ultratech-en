package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.WirelessPowerBlock;
import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.item.IdentityCardItem;
import com.halfsword.ultratech.menu.WirelessPowerMenu;
import com.halfsword.ultratech.network.ServerboundWirelessEnergyReceiverPacket;
import com.halfsword.ultratech.network.ServerboundWirelessEnergyRequestPacket;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Real server objects and packet codecs; no live Netty/login or client acceptance. */
@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class WirelessAccessGameTests {
    private static final BlockPos POSITION = new BlockPos(2, 2, 2);

    private WirelessAccessGameTests() {
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void placementOwnerCannotBeReplacedByOpeningTheMenu(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor stranger = actor(helper, false);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        UUID expected = owner.getUUID();
        helper.assertTrue(expected.equals(ownerOf(device)), "Placement did not assign the placer");
        helper.assertTrue(device.createMenu(1, stranger.getInventory(), stranger) == null,
                "A different player obtained an interactive configuration menu");
        helper.assertTrue(expected.equals(ownerOf(device)), "Opening a menu replaced the placement owner");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void ownerCanAdjustRequestsWithoutChangingIdentity(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        open(owner, device);
        device.setTargetRequestFe(10_000);
        request(owner, device.getBlockPos(), 2_000);
        helper.assertTrue(device.targetRequestFe() == 12_000, "A legitimate owner's request was rejected");
        helper.assertTrue(owner.getUUID().equals(ownerOf(device)), "Owner configuration changed identity");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void creativeStrangerCannotConfigureOrClaimTheDevice(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor stranger = actor(helper, false);
        stranger.setGameMode(GameType.CREATIVE);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        device.setTargetRequestFe(10_000);
        stranger.containerMenu = new WirelessPowerMenu(1, stranger.getInventory(), device);
        request(stranger, device.getBlockPos(), 2_000);
        helper.assertTrue(device.targetRequestFe() == 10_000 && owner.getUUID().equals(ownerOf(device)),
                "A creative non-admin changed configuration or stole ownership");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void ownerPacketsRequireAnOpenMatchingMenu(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        device.setTargetRequestFe(10_000);
        owner.containerMenu = owner.inventoryMenu;
        request(owner, device.getBlockPos(), 2_000);
        helper.assertTrue(device.targetRequestFe() == 10_000, "A closed-menu request mutated the device");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void anotherDeviceMenuDoesNotAuthorizeTheRequestedPosition(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity first = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        BlockPos secondPos = POSITION.east();
        helper.setBlock(secondPos, ModBlocks.WIRELESS_POWER_BLOCKS.get(WirelessPowerComponent.ENERGY_REQUEST_TERMINAL.id()).get());
        WirelessPowerBlockEntity second = (WirelessPowerBlockEntity) helper.getBlockEntity(secondPos);
        second.setOwner(owner);
        open(owner, second);
        first.setTargetRequestFe(10_000);
        request(owner, first.getBlockPos(), 2_000);
        helper.assertTrue(first.targetRequestFe() == 10_000, "A different device menu authorized a remote edit");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void distantAndUnloadedTargetsAreRejected(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        open(owner, device);
        device.setTargetRequestFe(10_000);
        owner.setPos(device.getBlockPos().getX() + 20, device.getBlockPos().getY(), device.getBlockPos().getZ());
        request(owner, device.getBlockPos(), 2_000);
        helper.assertTrue(device.targetRequestFe() == 10_000, "A distant player changed a setting");
        BlockPos unloaded = new BlockPos(20_000_000, 80, 20_000_000);
        helper.assertTrue(!helper.getLevel().isLoaded(unloaded), "The unloaded-target fixture is already loaded");
        request(owner, unloaded, 2_000);
        helper.assertTrue(!helper.getLevel().isLoaded(unloaded), "Rejected target handling loaded a remote chunk");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void adminConfigurationNeverReassignsTheOwner(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor admin = actor(helper, true);
        helper.assertTrue(admin.hasPermissions(2), "Admin permission fixture is invalid");
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        open(admin, device);
        helper.assertTrue(owner.getUUID().equals(ownerOf(device)), "Admin menu creation reassigned ownership");
        device.setTargetRequestFe(10_000);
        request(admin, device.getBlockPos(), 2_000);
        helper.assertTrue(device.targetRequestFe() == 12_000 && owner.getUUID().equals(ownerOf(device)),
                "Admin configuration did not preserve the actual owner");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void extremeRequestDeltasSaturateBeforeAdditionOverflows(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        open(owner, device);
        device.setTargetRequestFe(1_000_000);
        request(owner, device.getBlockPos(), Long.MAX_VALUE);
        helper.assertTrue(device.targetRequestFe() == 2_000_000_000L, "Positive delta overflow reset the request");
        request(owner, device.getBlockPos(), Long.MIN_VALUE);
        helper.assertTrue(device.targetRequestFe() == 0, "Negative extreme did not clamp to zero");
        request(owner, device.getBlockPos(), 500);
        request(owner, device.getBlockPos(), -100);
        helper.assertTrue(device.targetRequestFe() == 400, "Ordinary signed adjustments changed behavior");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void ownerReceiverActionsWorkWithoutIdentityMutation(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_RECEIVER_L1, owner);
        open(owner, device);
        int initial = device.saveWithoutMetadata().getInt("receiver_priority");
        receiver(owner, device.getBlockPos(), ServerboundWirelessEnergyReceiverPacket.CYCLE_PRIORITY);
        helper.assertTrue(device.saveWithoutMetadata().getInt("receiver_priority") == (initial + 1) % 3,
                "Valid receiver priority action was rejected");
        receiver(owner, device.getBlockPos(), ServerboundWirelessEnergyReceiverPacket.TOGGLE_STANDBY);
        helper.assertTrue(device.saveWithoutMetadata().getBoolean("receiver_standby"), "Valid standby action failed");
        helper.assertTrue(owner.getUUID().equals(ownerOf(device)), "Receiver actions changed owner");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void unknownReceiverActionsDoNotClaimOrMutateTheDevice(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor admin = actor(helper, true);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_RECEIVER_L1, owner);
        admin.containerMenu = new WirelessPowerMenu(1, admin.getInventory(), device);
        for (int action : new int[] {-1, 2, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
            CompoundTag before = device.saveWithoutMetadata().copy();
            receiver(admin, device.getBlockPos(), action);
            helper.assertTrue(before.equals(device.saveWithoutMetadata()), "An unsupported receiver action mutated state");
        }
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void staleMenuCannotReclaimAfterOwnerChanges(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor nextOwner = actor(helper, false);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        open(owner, device);
        device.setOwner(nextOwner); // Controlled server-side state change, not a new transfer feature.
        device.setTargetRequestFe(10_000);
        request(owner, device.getBlockPos(), 2_000);
        helper.assertTrue(device.targetRequestFe() == 10_000 && nextOwner.getUUID().equals(ownerOf(device)),
                "A stale menu reclaimed ownership or continued editing");
        helper.assertTrue(!owner.containerMenu.stillValid(owner), "Revoked menu remained valid");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void replacingTheSameBlockInvalidatesItsOldMenu(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity old = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        open(owner, old);
        helper.setBlock(POSITION, Blocks.AIR);
        WirelessPowerBlockEntity replacement = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        replacement.setTargetRequestFe(10_000);
        request(owner, replacement.getBlockPos(), 2_000);
        helper.assertTrue(replacement.targetRequestFe() == 10_000, "An old menu edited a replacement block entity");
        helper.assertTrue(!owner.containerMenu.stillValid(owner), "Replaced entity left its old menu valid");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void unownedLegacyDevicesAreNotClaimedByPassiveViewing(GameTestHelper helper) {
        Actor viewer = actor(helper, false);
        helper.setBlock(POSITION, ModBlocks.WIRELESS_POWER_BLOCKS.get(WirelessPowerComponent.ENERGY_REQUEST_TERMINAL.id()).get());
        WirelessPowerBlockEntity device = (WirelessPowerBlockEntity) helper.getBlockEntity(POSITION);
        helper.assertTrue(device.createMenu(1, viewer.getInventory(), viewer) == null, "Viewing claimed an unowned device");
        helper.assertTrue(!device.saveWithoutMetadata().hasUUID("owner"), "An owner UUID was synthesized from a viewer");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void unauthorizedHubCardBindingLeavesAllStateUntouched(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor other = actor(helper, false);
        WirelessPowerBlockEntity hub = placed(helper, WirelessPowerComponent.HUB, owner);
        ItemStack card = card(other);
        other.setItemInHand(InteractionHand.MAIN_HAND, card);
        WirelessPowerBlock block = (WirelessPowerBlock) hub.getBlockState().getBlock();
        block.use(hub.getBlockState(), helper.getLevel(), hub.getBlockPos(), other, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(hub.getBlockPos()), Direction.NORTH, hub.getBlockPos(), false));
        helper.assertTrue(hub.saveWithoutMetadata().getList("bound_players", Tag.TAG_COMPOUND).isEmpty(),
                "An unauthorized block interaction added a charging recipient");
        helper.assertTrue(owner.getUUID().equals(ownerOf(hub)) && card.getCount() == 1, "Denied binding changed owner or card");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void unauthorizedNormalCardClickCannotExtractItsContents(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor other = actor(helper, false);
        WirelessPowerBlockEntity reader = placed(helper, WirelessPowerComponent.CARD_READER, owner);
        reader.getItemHandler().setStackInSlot(0, card(owner));
        WirelessPowerMenu menu = new WirelessPowerMenu(1, other.getInventory(), reader);
        other.containerMenu = menu;
        menu.clicked(0, 0, ClickType.PICKUP, other);
        helper.assertTrue(reader.getItemHandler().getStackInSlot(0).getCount() == 1 && menu.getCarried().isEmpty(),
                "A forced unauthorized menu extracted a bound identity card");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void unauthorizedQuickMoveCannotExtractItsContents(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor other = actor(helper, false);
        WirelessPowerBlockEntity reader = placed(helper, WirelessPowerComponent.CARD_READER, owner);
        reader.getItemHandler().setStackInSlot(0, card(owner));
        WirelessPowerMenu menu = new WirelessPowerMenu(1, other.getInventory(), reader);
        other.containerMenu = menu;
        helper.assertTrue(menu.quickMoveStack(other, 0).isEmpty(), "Unauthorized quick-move returned a card");
        helper.assertTrue(reader.getItemHandler().getStackInSlot(0).getCount() == 1, "Unauthorized quick-move removed a card");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void reloadAndAdminViewingPreserveSavedIdentityAndResources(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor admin = actor(helper, true);
        WirelessPowerBlockEntity device = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        device.setTargetRequestFe(12_345);
        CompoundTag saved = device.saveWithoutMetadata().copy();
        device.load(saved.copy());
        open(admin, device);
        helper.assertTrue(saved.equals(device.saveWithoutMetadata()), "Reload/admin viewing mutated saved identity or stock");
        helper.assertTrue(owner.getUUID().equals(ownerOf(device)), "Stored owner was not retained");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void nullSenderAndWrongComponentProduceNoChanges(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity receiver = placed(helper, WirelessPowerComponent.ENERGY_RECEIVER_L1, owner);
        open(owner, receiver);
        CompoundTag before = receiver.saveWithoutMetadata().copy();
        request(owner, receiver.getBlockPos(), 1_000);
        request(null, receiver.getBlockPos(), 1_000);
        receiver(null, receiver.getBlockPos(), ServerboundWirelessEnergyReceiverPacket.CYCLE_PRIORITY);
        helper.assertTrue(before.equals(receiver.saveWithoutMetadata()), "Null sender or wrong component changed state");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void ownerAndAdminCanBindCardsWithoutReassigningTheHub(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        Actor admin = actor(helper, true);
        WirelessPowerBlockEntity hub = placed(helper, WirelessPowerComponent.HUB, owner);
        WirelessPowerBlock block = (WirelessPowerBlock) hub.getBlockState().getBlock();
        for (Actor actor : new Actor[] {owner, admin}) {
            actor.setItemInHand(InteractionHand.MAIN_HAND, card(actor));
            block.use(hub.getBlockState(), helper.getLevel(), hub.getBlockPos(), actor, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(hub.getBlockPos()), Direction.NORTH, hub.getBlockPos(), false));
        }
        helper.assertTrue(hub.saveWithoutMetadata().getList("bound_players", Tag.TAG_COMPOUND).size() == 2,
                "Authorized hub binding was blocked");
        helper.assertTrue(owner.getUUID().equals(ownerOf(hub)), "Admin card binding reassigned the hub");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void ownerCardClicksAndQuickMoveStillWork(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity reader = placed(helper, WirelessPowerComponent.CARD_READER, owner);
        reader.getItemHandler().setStackInSlot(0, card(owner));
        open(owner, reader);
        WirelessPowerMenu menu = (WirelessPowerMenu) owner.containerMenu;
        menu.clicked(0, 0, ClickType.PICKUP, owner);
        helper.assertTrue(menu.getCarried().getCount() == 1 && reader.getItemHandler().getStackInSlot(0).isEmpty(),
                "The owner could not pick up the card");
        menu.clicked(0, 0, ClickType.PICKUP, owner);
        helper.assertTrue(menu.getCarried().isEmpty() && reader.getItemHandler().getStackInSlot(0).getCount() == 1,
                "The owner could not put the card back");
        helper.assertTrue(menu.quickMoveStack(owner, 0).getCount() == 1, "The owner's quick-move was blocked");
        int count = owner.getInventory().items.stream().filter(stack -> stack.is(ModItems.IDENTITY_CARD.get()))
                .mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(count == 1 && reader.getItemHandler().getStackInSlot(0).isEmpty(),
                "Authorized quick-move duplicated or lost the card");
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "wireless_access")
    public static void terminalMenusRejectInvalidQuickMoveIndices(GameTestHelper helper) {
        Actor owner = actor(helper, false);
        WirelessPowerBlockEntity terminal = placed(helper, WirelessPowerComponent.ENERGY_REQUEST_TERMINAL, owner);
        open(owner, terminal);
        for (int index : new int[] {-1, 0, Integer.MAX_VALUE}) {
            helper.assertTrue(owner.containerMenu.quickMoveStack(owner, index).isEmpty(),
                    "A slotless terminal accepted an invalid quick-move index");
        }
        helper.succeed();
    }

    private static WirelessPowerBlockEntity placed(GameTestHelper helper, WirelessPowerComponent component, Actor owner) {
        helper.setBlock(POSITION, ModBlocks.WIRELESS_POWER_BLOCKS.get(component.id()).get());
        WirelessPowerBlockEntity device = (WirelessPowerBlockEntity) helper.getBlockEntity(POSITION);
        ((WirelessPowerBlock) device.getBlockState().getBlock()).setPlacedBy(helper.getLevel(), device.getBlockPos(),
                device.getBlockState(), owner, ItemStack.EMPTY);
        return device;
    }

    private static UUID ownerOf(WirelessPowerBlockEntity device) {
        return device.saveWithoutMetadata().getUUID("owner");
    }

    private static void open(Actor player, WirelessPowerBlockEntity device) {
        player.containerMenu = device.createMenu(1, player.getInventory(), player);
        if (player.containerMenu == null) throw new IllegalStateException("Authorized menu was rejected");
    }

    private static ItemStack card(Actor owner) {
        ItemStack card = new ItemStack(ModItems.IDENTITY_CARD.get());
        IdentityCardItem.bind(card, owner);
        return card;
    }

    private static Actor actor(GameTestHelper helper, boolean admin) {
        Actor actor = new Actor(helper, admin);
        actor.setGameMode(GameType.SURVIVAL);
        actor.getInventory().clearContent();
        BlockPos pos = helper.absolutePos(POSITION);
        actor.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        return actor;
    }

    private static void request(ServerPlayer player, BlockPos pos, long delta) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ServerboundWirelessEnergyRequestPacket.encode(new ServerboundWirelessEnergyRequestPacket(pos, delta), buffer);
            ServerboundWirelessEnergyRequestPacket.handleOnServer(player, ServerboundWirelessEnergyRequestPacket.decode(buffer));
        } finally {
            buffer.release();
        }
    }

    private static void receiver(ServerPlayer player, BlockPos pos, int action) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ServerboundWirelessEnergyReceiverPacket.encode(new ServerboundWirelessEnergyReceiverPacket(pos, action), buffer);
            ServerboundWirelessEnergyReceiverPacket.handleOnServer(player, ServerboundWirelessEnergyReceiverPacket.decode(buffer));
        } finally {
            buffer.release();
        }
    }

    /** Simulated permission levels avoid changing the disposable server's operator list. */
    private static final class Actor extends FakePlayer {
        private final boolean admin;

        private Actor(GameTestHelper helper, boolean admin) {
            super(helper.getLevel(), new GameProfile(UUID.randomUUID(), "wireless-actor"));
            this.admin = admin;
        }

        @Override
        protected int getPermissionLevel() {
            return admin ? 2 : 0;
        }
    }
}
