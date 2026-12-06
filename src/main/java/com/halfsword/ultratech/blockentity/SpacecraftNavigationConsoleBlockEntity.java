package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.ProbeTier;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.SpaceflightMath;
import com.halfsword.ultratech.item.StarChartItem;
import com.halfsword.ultratech.menu.SpacecraftNavigationConsoleMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.ruins.RuinExplorationSavedData;
import com.halfsword.ultratech.ruins.RuinPlanet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.UUID;

public class SpacecraftNavigationConsoleBlockEntity extends BlockEntity implements MenuProvider {
    public static final int STAR_CHART_SLOT = 0;
    public static final int SLOT_COUNT = 1;
    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == STAR_CHART_SLOT && stack.getItem() instanceof StarChartItem;
        }
    };
    private UUID owner;
    private int status;
    private int selectedBody;

    public SpacecraftNavigationConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPACECRAFT_NAVIGATION_CONSOLE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SpacecraftNavigationConsoleBlockEntity console) {
        if (!(level instanceof ServerLevel serverLevel) || console.owner == null) {
            return;
        }
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(console.owner);
        research.requestNetworkCompute(PlayerResearchSavedData.machineRequestSource(
                "spacecraft_navigation_console", serverLevel, pos), computeCost(console.selectedBody));
        savedData.setDirty();
    }

    public void locate(ServerPlayer player, int body) {
        body = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        selectedBody = body;
        ItemStack chart = items.getStackInSlot(STAR_CHART_SLOT);
        if (!(chart.getItem() instanceof StarChartItem)) {
            status = 1;
            player.displayClientMessage(Component.translatable("message.ultratech.spacecraft_console.need_star_chart").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        if (!player.getInventory().contains(ModItems.SPACECRAFT_NAVIGATION_CORE.get().getDefaultInstance())) {
            status = 2;
            player.displayClientMessage(Component.translatable("message.ultratech.spacecraft_console.need_core").withStyle(ChatFormatting.RED), true);
            return;
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        SpaceBody targetBody = SpaceBody.byIndex(body);
        BigInteger cost = computeCost(body);
        if (!targetBody.unlockedBy(research.unlockedStage()) && !player.isCreative()) {
            status = 3;
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", targetBody.researchStage()).withStyle(ChatFormatting.RED), true);
            return;
        }
        PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(player.server).getOrCreate(player.getUUID());
        if (!probe.completed(body)) {
            status = 4;
            player.displayClientMessage(Component.translatable("message.ultratech.spacecraft_console.need_probe_completed",
                    Component.translatable(bodyNameKey(body))).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        if (!player.isCreative() && !research.consumeNetworkCompute(cost)) {
            research.restartNetworkComputeRequest(PlayerResearchSavedData.machineRequestSource(
                    "spacecraft_navigation_console", level, worldPosition),
                    cost.subtract(research.computeStored()).max(BigInteger.ZERO));
            savedData.setDirty();
            status = 5;
            player.displayClientMessage(Component.translatable("message.ultratech.spacecraft_console.need_compute").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        savedData.setDirty();

        int targetX = probe.confirmedTargetX(body);
        int targetZ = probe.confirmedTargetZ(body);
        StarChartItem.bindPlanetTargetFromSpacecraft(chart, targetBody.chartBody(), targetX, targetZ, worldPosition.getX(), worldPosition.getZ());
        status = 6 + body;
        setChanged();
        player.displayClientMessage(Component.translatable("message.ultratech.spacecraft_console.calibrated_body",
                Component.translatable(targetBody.nameKey()), targetX, targetZ).withStyle(ChatFormatting.AQUA), true);
    }

    private static String bodyNameKey(int body) {
        return SpaceBody.byIndex(body).nameKey();
    }

    public ItemStackHandler items() {
        return items;
    }

    public ContainerData createDataFor(java.util.UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(viewer);
                BigInteger cost = computeCost(selectedBody);
                return switch (index) {
                    case 0 -> status;
                    case 1 -> selectedBody;
                    case 2 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeStored());
                    case 3 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeStored());
                    case 4 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeCapacity());
                    case 5 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeCapacity());
                    case 6 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(cost);
                    case 7 -> ComputeBroadcastTerminalBlockEntity.compactExponent(cost);
                    case 8 -> (int) Math.min(Integer.MAX_VALUE, SpaceBody.byIndex(selectedBody).distanceKm());
                    case 9 -> SpaceBody.byIndex(selectedBody).minProbeTier();
                    case 10 -> SpaceBody.byIndex(selectedBody).minRelayTier();
                    case 11 -> SpaceBody.byIndex(selectedBody).signalInterferencePercent();
                    case 12 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(estimateTravelTicks(selectedBody));
                    case 13 -> ComputeBroadcastTerminalBlockEntity.compactExponent(estimateTravelTicks(selectedBody));
                    default -> index >= 14 && index < 14 + SpaceBody.IMPLEMENTED.size()
                            ? probeCompleted(viewer, index - 14) ? 1 : 0
                            : ruinData(viewer, index);
                };
            }

            @Override
            public void set(int index, int value) {
                if (index == 1) {
                    selectedBody = value;
                }
            }

            @Override
            public int getCount() {
                return 14 + SpaceBody.IMPLEMENTED.size() * 5;
            }
        };
    }

    private int ruinData(UUID viewer, int index) {
        int base = 14 + SpaceBody.IMPLEMENTED.size();
        int body = index - base;
        if (body >= 0 && body < SpaceBody.IMPLEMENTED.size()) {
            return ruinCount(viewer, body, false);
        }
        body -= SpaceBody.IMPLEMENTED.size();
        if (body >= 0 && body < SpaceBody.IMPLEMENTED.size()) {
            return ruinCount(viewer, body, true);
        }
        body -= SpaceBody.IMPLEMENTED.size();
        if (body >= 0 && body < SpaceBody.IMPLEMENTED.size()) {
            return ruinCoordinate(viewer, body, true);
        }
        body -= SpaceBody.IMPLEMENTED.size();
        if (body >= 0 && body < SpaceBody.IMPLEMENTED.size()) {
            return ruinCoordinate(viewer, body, false);
        }
        return 0;
    }

    private int ruinCount(UUID viewer, int bodyIndex, boolean explored) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        RuinPlanet planet = RuinPlanet.bySpaceBody(SpaceBody.byIndex(bodyIndex));
        if (planet == null) {
            return 0;
        }
        RuinExplorationSavedData data = RuinExplorationSavedData.get(serverLevel.getServer());
        return explored ? data.explored(viewer, planet) : data.discovered(viewer, planet);
    }

    private int ruinCoordinate(UUID viewer, int bodyIndex, boolean xCoordinate) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        RuinPlanet planet = RuinPlanet.bySpaceBody(SpaceBody.byIndex(bodyIndex));
        if (planet == null) {
            return 0;
        }
        return RuinExplorationSavedData.get(serverLevel.getServer()).firstDiscovered(serverLevel, viewer, planet)
                .map(site -> xCoordinate ? site.x() : site.z())
                .orElse(0);
    }

    private PlayerResearchSavedData.PlayerResearch lookupResearch(java.util.UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    private boolean probeCompleted(java.util.UUID uuid, int body) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(uuid).completed(body);
        }
        return false;
    }

    private static BigInteger computeCost(int body) {
        SpaceBody target = SpaceBody.byIndex(body);
        return BigInteger.valueOf(Math.max(500L, target.distanceKm() / 4_000L));
    }

    private static BigInteger estimateTravelTicks(int body) {
        SpaceBody target = SpaceBody.byIndex(body);
        return BigInteger.valueOf(SpaceflightMath.travelTicks(target.distanceKm(), ProbeTier.byLevel(target.minProbeTier()).speedKmPerSecond()));
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < items.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.spacecraft_navigation_console");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        owner = player.getUUID();
        return new SpacecraftNavigationConsoleMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", items.serializeNBT());
        tag.putInt("status", status);
        tag.putInt("selected_body", selectedBody);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("inventory"));
        status = tag.getInt("status");
        selectedBody = tag.getInt("selected_body");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }
}
