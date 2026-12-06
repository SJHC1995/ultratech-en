package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.ProbeTerminalBlock;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.menu.ProbeMonitorTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.UUID;

public class ProbeMonitorTerminalBlockEntity extends BlockEntity implements MenuProvider, ProbeTerminalBlock.ServerPlayerBoundTerminal {
    private static final BigInteger COMPUTE_PER_TICK = BigInteger.valueOf(2L);
    private UUID owner;
    private int linkStatus;
    private int selectedBody = -1;

    public ProbeMonitorTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROBE_MONITOR_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ProbeMonitorTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel) || terminal.owner == null) {
            terminal.linkStatus = 0;
            return;
        }
        PlayerProbeSavedData probeData = PlayerProbeSavedData.get(serverLevel.getServer());
        PlayerProbeSavedData.ProbeState probe = probeData.getOrCreate(terminal.owner);
        if (terminal.selectedBody < 0) {
            terminal.linkStatus = probe.activeThreadCount() > 0 ? 1 : 0;
            setChanged(level, pos, state);
            return;
        }
        terminal.selectedBody = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, terminal.selectedBody));
        boolean selectedHasRelay = probe.relayCount(terminal.selectedBody) > 0;
        boolean selectedIsActiveProbe = probe.activeAt(terminal.selectedBody);
        if (!selectedHasRelay) {
            terminal.linkStatus = 5;
            terminal.selectedBody = -1;
            setChanged(level, pos, state);
            return;
        }
        int selectedStatus = probe.statusForBody(terminal.selectedBody);
        if (!selectedIsActiveProbe || probe.progressForBody(terminal.selectedBody) >= 10000 || selectedStatus == 4) {
            terminal.linkStatus = selectedIsActiveProbe && selectedStatus == 4 ? 4 : 1;
            return;
        }
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(terminal.owner);
        research.requestNetworkCompute(PlayerResearchSavedData.machineRequestSource(
                "probe_monitor_terminal", serverLevel, pos), COMPUTE_PER_TICK);
        if (research.consumeNetworkCompute(COMPUTE_PER_TICK)) {
            probe.refreshTelemetryLink();
            terminal.linkStatus = 1;
            PlayerResearchSavedData.get(serverLevel.getServer()).setDirty();
            probeData.setDirty();
        } else {
            terminal.linkStatus = 2;
        }
        setChanged(level, pos, state);
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                PlayerProbeSavedData.ProbeState probe = lookup(owner == null ? viewer : owner);
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(owner == null ? viewer : owner);
                int requestedBody = selectedBody < 0 ? probe.firstActiveBody() : Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, selectedBody));
                boolean overview = selectedBody < 0 || probe.relayCount(requestedBody) <= 0;
                int body = overview ? probe.firstActiveBody() : requestedBody;
                boolean selectedHasRelay = probe.relayCount(body) > 0;
                boolean selectedIsActiveProbe = overview ? probe.activeAt(body) : probe.activeAt(body);
                return switch (index) {
                    case 0 -> body;
                    case 1 -> displayStatus(probe, body, selectedHasRelay, selectedIsActiveProbe);
                    case 2 -> displayProgress(probe, body, selectedHasRelay, selectedIsActiveProbe);
                    case 3 -> displaySignal(probe, body, selectedHasRelay, selectedIsActiveProbe);
                    case 4 -> displayX(probe, body, selectedHasRelay, selectedIsActiveProbe);
                    case 5 -> displayY(body, selectedHasRelay, selectedIsActiveProbe, probe);
                    case 6 -> displayZ(probe, body, selectedHasRelay, selectedIsActiveProbe);
                    case 7 -> selectedIsActiveProbe ? probe.reportedTicksForBody(body) : 0;
                    case 8 -> displayPhase(probe, body, selectedHasRelay, selectedIsActiveProbe);
                    case 9 -> selectedIsActiveProbe ? probe.reportedLastEventForBody(body) : 0;
                    case 10 -> selectedIsActiveProbe ? probe.reportedHullDurabilityForBody(body) / 10 : 0;
                    case 11 -> selectedIsActiveProbe ? probe.reportedAntennaDurabilityForBody(body) / 10 : 0;
                    case 12 -> selectedIsActiveProbe ? probe.reportedEngineDurabilityForBody(body) / 10 : 0;
                    case 13 -> selectedIsActiveProbe ? probe.reportedSensorDurabilityForBody(body) / 10 : 0;
                    case 14 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeStored());
                    case 15 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeStored());
                    case 16 -> ComputeBroadcastTerminalBlockEntity.compactMantissa(research.computeCapacity());
                    case 17 -> ComputeBroadcastTerminalBlockEntity.compactExponent(research.computeCapacity());
                    case 18 -> linkStatus;
                    case 19 -> selectedHasRelay ? probe.routeOriginRelayCountForBody(body) : 0;
                    case 20 -> probe.relayCount(body);
                    case 21 -> overview ? -1 : body;
                    default -> {
                        int relayBase = 22;
                        int threadBase = relayBase + SpaceBody.IMPLEMENTED.size();
                        if (index >= relayBase && index < threadBase) {
                            yield probe.relayCount(index - relayBase);
                        }
                        yield switch (index - threadBase) {
                            case 0 -> probe.body();
                            case 1 -> selectedIsActiveProbe ? 1 : 0;
                            case 2 -> probe.activeThreadCount();
                            case 3 -> probe.maxActiveThreads();
                            case 4 -> probe.activeBodyMask();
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
                return 22 + SpaceBody.IMPLEMENTED.size() + 5;
            }
        };
    }

    private static int displayStatus(PlayerProbeSavedData.ProbeState probe, int body, boolean hasRelay, boolean activeBody) {
        if (activeBody) {
            return probe.statusForBody(body);
        }
        return hasRelay && probe.completed(body) ? 3 : 0;
    }

    private static int displayProgress(PlayerProbeSavedData.ProbeState probe, int body, boolean hasRelay, boolean activeBody) {
        if (activeBody) {
            return probe.reportedProgressForBody(body);
        }
        return hasRelay && probe.completed(body) ? 10000 : 0;
    }

    private static int displaySignal(PlayerProbeSavedData.ProbeState probe, int body, boolean hasRelay, boolean activeBody) {
        if (activeBody) {
            return probe.reportedSignalForBody(body);
        }
        return hasRelay && probe.completed(body) ? 100 : 0;
    }

    private static int displayX(PlayerProbeSavedData.ProbeState probe, int body, boolean hasRelay, boolean activeBody) {
        if (activeBody) {
            return probe.reportedXForBody(body);
        }
        return hasRelay && probe.completed(body) ? probe.confirmedTargetX(body) : 0;
    }

    private static int displayY(int body, boolean hasRelay, boolean activeBody, PlayerProbeSavedData.ProbeState probe) {
        if (activeBody) {
            return probe.reportedYForBody(body);
        }
        return hasRelay ? SpaceBody.byIndex(body).landingY() : 0;
    }

    private static int displayZ(PlayerProbeSavedData.ProbeState probe, int body, boolean hasRelay, boolean activeBody) {
        if (activeBody) {
            return probe.reportedZForBody(body);
        }
        return hasRelay && probe.completed(body) ? probe.confirmedTargetZ(body) : 0;
    }

    private static int displayPhase(PlayerProbeSavedData.ProbeState probe, int body, boolean hasRelay, boolean activeBody) {
        if (activeBody) {
            return probe.reportedPhaseForBody(body);
        }
        return hasRelay && probe.completed(body) ? 6 : 0;
    }

    public void selectBody(ServerPlayer player, int bodyButton) {
        if (bodyButton <= 0) {
            selectedBody = -1;
            linkStatus = 1;
            setChanged();
            return;
        }
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, bodyButton - 1));
        PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(player.server).getOrCreate(player.getUUID());
        if (probe.relayCount(clamped) <= 0) {
            linkStatus = 5;
            player.displayClientMessage(Component.translatable("message.ultratech.probe_monitor.need_relay",
                    Component.translatable(SpaceBody.byIndex(clamped).nameKey())).withStyle(ChatFormatting.YELLOW), true);
            setChanged();
            return;
        }
        selectedBody = clamped;
        linkStatus = 1;
        setChanged();
    }

    private PlayerProbeSavedData.ProbeState lookup(UUID uuid) {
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
        return Component.translatable("container.ultratech.probe_monitor_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ProbeMonitorTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("link_status", linkStatus);
        tag.putInt("selected_body", selectedBody);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        linkStatus = tag.getInt("link_status");
        selectedBody = tag.contains("selected_body") ? tag.getInt("selected_body") : -1;
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    public static BigInteger computePerTick() {
        return COMPUTE_PER_TICK;
    }
}
