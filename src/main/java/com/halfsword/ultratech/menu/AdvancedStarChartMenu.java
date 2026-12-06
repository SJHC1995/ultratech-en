package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.world.UltraTechDimensions;
import com.halfsword.ultratech.item.AdvancedStarChartItem;
import com.halfsword.ultratech.item.CreativeStarChartItem;
import com.halfsword.ultratech.item.StarChartItem;
import com.halfsword.ultratech.registry.ModMenuTypes;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.content.SpaceBody;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Collections;

public class AdvancedStarChartMenu extends AbstractContainerMenu {
    private static final int DATA_COUNT = 3;
    public static final int DIRECT_TELEPORT_OFFSET = 1000;
    public static final int CHART_EARTH = 4;
    public static final int CHART_CERES = 10;
    public static final int CHART_VESTA = 11;
    private final InteractionHand hand;
    private final ContainerData data;

    public AdvancedStarChartMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, readHand(extraData), new SimpleContainerData(DATA_COUNT));
    }

    public AdvancedStarChartMenu(int containerId, Inventory playerInventory, InteractionHand hand) {
        this(containerId, playerInventory, hand, createServerData(playerInventory.player, hand));
    }

    private AdvancedStarChartMenu(int containerId, Inventory playerInventory, InteractionHand hand, ContainerData data) {
        super(ModMenuTypes.ADVANCED_STAR_CHART.get(), containerId);
        this.hand = hand;
        this.data = data;
        addDataSlots(data);
    }

    private static InteractionHand readHand(FriendlyByteBuf buffer) {
        int ordinal = buffer.readInt();
        InteractionHand[] hands = InteractionHand.values();
        return hands[Math.max(0, Math.min(hands.length - 1, ordinal))];
    }

    private static ContainerData createServerData(Player player, InteractionHand hand) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                if (!(player instanceof ServerPlayer serverPlayer)) {
                    return 0;
                }
                PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(serverPlayer.server).getOrCreate(player.getUUID());
                return switch (index) {
                    case 0 -> completedBits(probe);
                    case 1 -> selectedBodyIndex(player.getItemInHand(hand));
                    case 2 -> player.getItemInHand(hand).getItem() instanceof CreativeStarChartItem ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };
    }

    private static int completedBits(PlayerProbeSavedData.ProbeState probe) {
        int bits = 0;
        for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
            if (probe.completed(body)) {
                bits |= 1 << body;
            }
        }
        return bits;
    }

    private static int selectedBodyIndex(ItemStack stack) {
        if (!(stack.getItem() instanceof StarChartItem) || !StarChartItem.hasTarget(stack)) {
            return -1;
        }
        return switch (StarChartItem.targetBody(stack)) {
            case StarChartItem.BODY_MARS -> 1;
            case StarChartItem.BODY_MERCURY -> 2;
            case StarChartItem.BODY_VENUS -> 3;
            case StarChartItem.BODY_CERES -> CHART_CERES;
            case StarChartItem.BODY_VESTA -> CHART_VESTA;
            case StarChartItem.BODY_SATURN -> 6;
            case StarChartItem.BODY_URANUS -> 7;
            case StarChartItem.BODY_NEPTUNE -> 8;
            case StarChartItem.BODY_PLUTO -> 9;
            default -> 0;
        };
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player.level().isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return true;
        }
        ItemStack chart = player.getItemInHand(hand);
        boolean creativeChart = chart.getItem() instanceof CreativeStarChartItem;
        if (!(chart.getItem() instanceof AdvancedStarChartItem)) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.need_held").withStyle(ChatFormatting.YELLOW), true);
            return true;
        }
        boolean directTeleport = id >= DIRECT_TELEPORT_OFFSET;
        int body = Math.max(0, directTeleport ? id - DIRECT_TELEPORT_OFFSET : id);
        if (directTeleport) {
            if (!creativeChart) {
                serverPlayer.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.need_creative_direct").withStyle(ChatFormatting.YELLOW), true);
                return true;
            }
            directTeleport(serverPlayer, chart, body);
            return true;
        }
        if (body == CHART_EARTH) {
            BlockPos returnAnchor = creativeChart ? overworldSpawn(player) : player.blockPosition();
            StarChartItem.bindEarthReturn(chart, returnAnchor.getX(), returnAnchor.getZ());
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.earth_locked",
                    returnAnchor.getX(), returnAnchor.getZ()).withStyle(ChatFormatting.AQUA), true);
            return true;
        }
        int probeBody = chartBodyToProbeBody(body);
        if (probeBody < 0) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.future_body",
                    Component.translatable(bodyNameKey(body))).withStyle(ChatFormatting.YELLOW), true);
            return true;
        }
        if (SpaceBody.byIndex(probeBody).isOrbitalOnly()) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.saturn_forbidden").withStyle(ChatFormatting.GOLD), true);
            return true;
        }
        PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(serverPlayer.server).getOrCreate(player.getUUID());
        if (!creativeChart && !probe.completed(probeBody)) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.need_probe_completed",
                    Component.translatable(bodyNameKey(body))).withStyle(ChatFormatting.YELLOW), true);
            return true;
        }

        int targetX = creativeChart ? SpaceBody.byIndex(probeBody).targetX() : probe.confirmedTargetX(probeBody);
        int targetZ = creativeChart ? SpaceBody.byIndex(probeBody).targetZ() : probe.confirmedTargetZ(probeBody);
        if (creativeChart && !StarChartItem.hasEarthReturn(chart)) {
            BlockPos spawn = overworldSpawn(player);
            StarChartItem.bindEarthReturn(chart, spawn.getX(), spawn.getZ());
        }
        StarChartItem.bindPlanetTargetPreservingEarthReturn(chart, targetBody(probeBody), targetX, targetZ);
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.locked",
                Component.translatable(bodyNameKey(body)), targetX, targetZ).withStyle(ChatFormatting.AQUA), true);
        return true;
    }

    private static void directTeleport(ServerPlayer player, ItemStack chart, int chartBody) {
        if (chartBody == CHART_EARTH) {
            ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
            if (overworld == null) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_transition.overworld_missing").withStyle(ChatFormatting.RED), true);
                return;
            }
            BlockPos spawn = overworldSpawn(player);
            int x = spawn.getX();
            int z = spawn.getZ();
            StarChartItem.bindEarthReturn(chart, x, z);
            int y = Math.max(320, overworld.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 32);
            finishDirectTeleport(player, overworld, new BlockPos(x, y, z), ChatFormatting.GREEN,
                    "message.ultratech.space_transition.arrived_overworld");
            return;
        }

        int probeBody = chartBodyToProbeBody(chartBody);
        if (probeBody < 0) {
            player.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.future_body",
                    Component.translatable(bodyNameKey(chartBody))).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        if (SpaceBody.byIndex(probeBody).isOrbitalOnly()) {
            player.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.saturn_forbidden").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        SpaceBody body = SpaceBody.byIndex(probeBody);
        ServerLevel targetLevel = levelForBody(player, body.chartBody());
        if (targetLevel == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.dimension_missing",
                    Component.translatable(bodyNameKey(chartBody))).withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!StarChartItem.hasEarthReturn(chart)) {
            BlockPos spawn = overworldSpawn(player);
            StarChartItem.bindEarthReturn(chart, spawn.getX(), spawn.getZ());
        }
        StarChartItem.bindPlanetTargetPreservingEarthReturn(chart, body.chartBody(), body.targetX(), body.targetZ());
        finishDirectTeleport(player, targetLevel, new BlockPos(body.targetX(), body.landingY(), body.targetZ()), ChatFormatting.LIGHT_PURPLE,
                "message.ultratech.advanced_star_chart.direct_arrived");
    }

    private static ServerLevel levelForBody(ServerPlayer player, String body) {
        if (StarChartItem.BODY_MOON.equals(body)) {
            ServerLevel lunar = player.server.getLevel(UltraTechDimensions.LUNAR);
            return lunar == null ? player.server.getLevel(UltraTechDimensions.MOON) : lunar;
        }
        if (StarChartItem.BODY_MARS.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.MARTIAN);
        }
        if (StarChartItem.BODY_MERCURY.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.MERCURIAN);
        }
        if (StarChartItem.BODY_VENUS.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.VENUSIAN);
        }
        if (StarChartItem.BODY_CERES.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.CERES);
        }
        if (StarChartItem.BODY_VESTA.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.VESTA);
        }
        if (StarChartItem.BODY_SATURN.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.SATURNIAN);
        }
        if (StarChartItem.BODY_URANUS.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.URANIAN);
        }
        if (StarChartItem.BODY_NEPTUNE.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.NEPTUNIAN);
        }
        if (StarChartItem.BODY_PLUTO.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.PLUTONIAN);
        }
        if (StarChartItem.BODY_IO.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.IONIAN);
        }
        return null;
    }

    private static BlockPos overworldSpawn(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            ServerLevel overworld = serverPlayer.server.getLevel(Level.OVERWORLD);
            if (overworld != null) {
                return overworld.getSharedSpawnPos();
            }
        }
        return player.level().getSharedSpawnPos();
    }

    private static void finishDirectTeleport(ServerPlayer player, ServerLevel level, BlockPos pos, ChatFormatting color, String messageKey) {
        CompoundTag data = player.getPersistentData();
        data.remove("ultratech_space_transition_ticks");
        data.remove("ultratech_space_transition_mode");
        data.remove(SpaceTravelTags.ACTIVE);
        data.remove(SpaceTravelTags.RETURN);
        data.remove(SpaceTravelTags.BODY);
        data.remove(SpaceTravelTags.TICKS);
        data.remove(SpaceTravelTags.DURATION);
        data.remove("ultratech_space_preload_active");
        player.closeContainer();
        level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        player.teleportTo(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false, false));
        player.resetFallDistance();
        player.displayClientMessage(Component.translatable(messageKey, pos.getX(), pos.getZ()).withStyle(color), true);
    }

    private static final class SpaceTravelTags {
        private static final String ACTIVE = "ultratech_space_travel_active";
        private static final String RETURN = "ultratech_space_travel_return";
        private static final String BODY = "ultratech_space_travel_body";
        private static final String TICKS = "ultratech_space_travel_ticks";
        private static final String DURATION = "ultratech_space_travel_duration";
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= 0 && index < slots.size()) {
            Slot slot = slots.get(index);
            return slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive() && player.getItemInHand(hand).getItem() instanceof AdvancedStarChartItem;
    }

    public boolean completed(int body) {
        if (creativeMode() && bodyImplemented(body)) {
            return true;
        }
        if (body == CHART_EARTH) {
            return true;
        }
        int probeBody = chartBodyToProbeBody(body);
        if (probeBody < 0) {
            return false;
        }
        return (data.get(0) & (1 << probeBody)) != 0;
    }

    public int selectedBody() {
        return data.get(1);
    }

    public boolean creativeMode() {
        return data.get(2) > 0;
    }

    public static String bodyNameKey(int body) {
        return switch (body) {
            case 0 -> "gui.ultratech.advanced_star_chart.moon";
            case 1 -> "gui.ultratech.advanced_star_chart.mars";
            case 2 -> "gui.ultratech.advanced_star_chart.mercury";
            case 3 -> "gui.ultratech.advanced_star_chart.venus";
            case 4 -> "gui.ultratech.advanced_star_chart.earth";
            case 5 -> "gui.ultratech.advanced_star_chart.jupiter";
            case 6 -> "gui.ultratech.advanced_star_chart.saturn";
            case 7 -> "gui.ultratech.advanced_star_chart.uranus";
            case 8 -> "gui.ultratech.advanced_star_chart.neptune";
            case 9 -> "gui.ultratech.advanced_star_chart.pluto";
            case CHART_CERES -> "gui.ultratech.advanced_star_chart.ceres";
            case CHART_VESTA -> "gui.ultratech.advanced_star_chart.vesta";
            default -> "gui.ultratech.advanced_star_chart.unknown";
        };
    }

    private static int chartBodyToProbeBody(int chartBody) {
        if (chartBody >= 0 && chartBody <= 3) {
            return chartBody;
        }
        if (chartBody == CHART_CERES) {
            return 4;
        }
        if (chartBody == CHART_VESTA) {
            return 5;
        }
        if (chartBody >= 6 && chartBody <= 9) {
            return chartBody;
        }
        return -1;
    }

    public static boolean bodyImplemented(int chartBody) {
        return chartBody == CHART_EARTH || chartBodyToProbeBody(chartBody) >= 0;
    }

    private static String targetBody(int probeBody) {
        return switch (probeBody) {
            case 1 -> StarChartItem.BODY_MARS;
            case 2 -> StarChartItem.BODY_MERCURY;
            case 3 -> StarChartItem.BODY_VENUS;
            case 4 -> StarChartItem.BODY_CERES;
            case 5 -> StarChartItem.BODY_VESTA;
            case 6 -> StarChartItem.BODY_SATURN;
            case 7 -> StarChartItem.BODY_URANUS;
            case 8 -> StarChartItem.BODY_NEPTUNE;
            case 9 -> StarChartItem.BODY_PLUTO;
            default -> StarChartItem.BODY_MOON;
        };
    }
}
