package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.ProbeTerminalBlock;
import com.halfsword.ultratech.content.RelayStationTier;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.item.RelaySignalStationItem;
import com.halfsword.ultratech.menu.RelaySignalStationLaunchTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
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

public class RelaySignalStationLaunchTerminalBlockEntity extends BlockEntity implements MenuProvider, ProbeTerminalBlock.ServerPlayerBoundTerminal {
    public static final int RELAY_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int SLOT_COUNT = 2;
    private final ItemStackHandler items = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == RELAY_SLOT) {
                return stack.getItem() instanceof RelaySignalStationItem;
            }
            return slot == FUEL_SLOT && ProbeLaunchTerminalBlockEntity.fuelTicks(stack) > 0;
        }
    };
    private UUID owner;
    private int selectedTarget;
    private int status;

    public RelaySignalStationLaunchTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RelaySignalStationLaunchTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel) || terminal.owner == null) {
            return;
        }
        PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(terminal.owner);
        PlayerProbeSavedData probeData = PlayerProbeSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(terminal.owner);
        if (!isTargetEligible(probe, terminal.selectedTarget)) {
            terminal.selectedTarget = firstEligibleTarget(probe);
            setChanged(level, pos, state);
        }
        research.requestNetworkCompute(PlayerResearchSavedData.machineRequestSource(
                "relay_signal_station_launch_terminal", serverLevel, pos),
                computeCost(terminal.selectedTarget));
        probe.refreshTelemetryLink();
        savedData.setDirty();
        probeData.setDirty();
    }

    public void launch(ServerPlayer player) {
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(player.server);
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        PlayerProbeSavedData probeData = PlayerProbeSavedData.get(player.server);
        PlayerProbeSavedData.ProbeState probeState = probeData.getOrCreate(player.getUUID());
        if (!isTargetEligible(probeState, selectedTarget)) {
            status = 20;
            player.displayClientMessage(Component.translatable("message.ultratech.relay_launch.target_locked").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        ItemStack relay = items.getStackInSlot(RELAY_SLOT);
        ItemStack fuel = items.getStackInSlot(FUEL_SLOT);
        if (!(relay.getItem() instanceof RelaySignalStationItem relayItem)) {
            status = 1;
            player.displayClientMessage(Component.translatable("message.ultratech.relay_launch.need_relay").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        RelayStationTier relayTier = relayItem.tier();
        SpaceBody body = relayTargetBody(selectedTarget);
        if (!body.canUseRelayTier(relayTier.level())) {
            status = 21;
            player.displayClientMessage(Component.translatable("message.ultratech.relay_launch.relay_tier_too_low", body.minRelayTier()).withStyle(ChatFormatting.RED), true);
            return;
        }
        if (fuel.getCount() < ProbeLaunchTerminalBlockEntity.SOLID_ROCKET_FUEL_ITEMS_PER_LAUNCH
                || ProbeLaunchTerminalBlockEntity.fuelTicks(fuel) < fuelCost(selectedTarget)) {
            status = 2;
            player.displayClientMessage(Component.translatable("message.ultratech.relay_launch.need_fuel").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        BigInteger cost = computeCost(selectedTarget);
        if (!player.isCreative() && !research.consumeNetworkCompute(cost)) {
            research.restartNetworkComputeRequest(PlayerResearchSavedData.machineRequestSource(
                    "relay_signal_station_launch_terminal", level, worldPosition),
                    cost.subtract(research.computeStored()).max(BigInteger.ZERO));
            savedData.setDirty();
            status = 3;
            player.displayClientMessage(Component.translatable("message.ultratech.relay_launch.need_compute").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        items.extractItem(RELAY_SLOT, 1, false);
        items.extractItem(FUEL_SLOT, ProbeLaunchTerminalBlockEntity.SOLID_ROCKET_FUEL_ITEMS_PER_LAUNCH, false);
        probeState.addRelayTarget(selectedTarget, relayTier.level());
        status = 4 + selectedTarget;
        savedData.setDirty();
        probeData.setDirty();
        PlayerProbeSavedData.flush(player.server);
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        player.displayClientMessage(Component.translatable("message.ultratech.relay_launch.launched", Component.translatable(targetNameKey(selectedTarget))).withStyle(ChatFormatting.AQUA), true);
    }

    public void cycleTarget(ServerPlayer player) {
        PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(player.server).getOrCreate(player.getUUID());
        int targetCount = SpaceBody.IMPLEMENTED.size() + 1;
        for (int offset = 1; offset <= targetCount; offset++) {
            int next = Math.floorMod(selectedTarget + offset, targetCount);
            if (isTargetEligible(probe, next)) {
                selectedTarget = next;
                status = 0;
                setChanged();
                return;
            }
        }
        selectedTarget = 0;
        status = 20;
        setChanged();
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerProbeSavedData.ProbeState probe = lookupProbe(owner == null ? viewer : owner);
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(owner == null ? viewer : owner);
                BigInteger cost = computeCost(selectedTarget);
                int relayTier = items.getStackInSlot(RELAY_SLOT).getItem() instanceof RelaySignalStationItem relayItem ? relayItem.tier().level() : 0;
                return switch (index) {
                    case 0 -> selectedTarget;
                    case 1 -> status;
                    case 2 -> isTargetEligible(probe, selectedTarget) ? 1 : 0;
                    default -> {
                        int countSlots = SpaceBody.IMPLEMENTED.size() + 1;
                        if (index >= 3 && index < 3 + countSlots) {
                            yield probe.relayTargetCount(index - 3);
                        }
                        int base = 3 + countSlots;
                        yield switch (index - base) {
                            case 0 -> ProbeLaunchTerminalBlockEntity.fuelTicks(items.getStackInSlot(FUEL_SLOT));
                            case 1 -> fuelCost(selectedTarget);
                            case 2 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(cost);
                            case 3 -> ComputeBroadcastTerminalBlockEntity.compactExponent(cost);
                            case 4 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeStored());
                            case 5 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeStored());
                            case 6 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeCapacity());
                            case 7 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeCapacity());
                            case 8 -> relayTier;
                            case 9 -> relayTargetBody(selectedTarget).minRelayTier();
                            default -> 0;
                        };
                    }
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 3 + SpaceBody.IMPLEMENTED.size() + 1 + 10;
            }
        };
    }

    public static boolean isTargetEligible(PlayerProbeSavedData.ProbeState probe, int target) {
        if (target <= 0) {
            return true;
        }
        int body = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, target - 1));
        return probe.completed(body);
    }

    private static int firstEligibleTarget(PlayerProbeSavedData.ProbeState probe) {
        for (int target = 0; target <= SpaceBody.IMPLEMENTED.size(); target++) {
            if (isTargetEligible(probe, target)) {
                return target;
            }
        }
        return 0;
    }

    private PlayerProbeSavedData.ProbeState lookupProbe(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerProbeSavedData.ProbeState();
    }

    private PlayerResearchSavedData.PlayerResearch lookupResearch(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    public ItemStackHandler items() {
        return items;
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int i = 0; i < items.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(i));
        }
    }

    @Override
    public void bindOwner(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    @Override
    public MenuProvider menuProvider() {
        return this;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.relay_signal_station_launch_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new RelaySignalStationLaunchTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", items.serializeNBT());
        tag.putInt("selected_target", selectedTarget);
        tag.putInt("status", status);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("inventory"));
        selectedTarget = tag.getInt("selected_target");
        status = tag.getInt("status");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    public static BigInteger computeCost(int target) {
        if (target <= 0) {
            return BigInteger.valueOf(2_500L);
        }
        return BigInteger.valueOf(Math.max(2_500L, relayTargetBody(target).distanceKm() / 18_000L));
    }

    public static int fuelCost(int target) {
        if (target <= 0) {
            return 500;
        }
        return Math.max(900, Math.min(9_600, (int) (relayTargetBody(target).distanceKm() / 60_000L)));
    }

    public static String targetNameKey(int target) {
        return target <= 0 ? "gui.ultratech.relay_launch.earth_orbit" : relayTargetBody(target).nameKey();
    }

    private static SpaceBody relayTargetBody(int target) {
        return SpaceBody.byIndex(Math.max(0, target - 1));
    }
}
