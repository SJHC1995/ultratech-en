package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.MiningRobotKind;
import com.halfsword.ultratech.menu.MiningRobotCollectionTerminalMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.research.PlayerMiningRobotSavedData;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class MiningRobotCollectionTerminalBlockEntity extends BlockEntity implements MenuProvider {
    private UUID owner;
    private int selectedBody = -1;

    public MiningRobotCollectionTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MINING_ROBOT_COLLECTION_TERMINAL.get(), pos, state);
    }

    public static void serverTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, MiningRobotCollectionTerminalBlockEntity terminal) {
        if (!(level instanceof ServerLevel serverLevel) || terminal.owner == null) {
            return;
        }
        PlayerProbeSavedData.ProbeState probes = PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(terminal.owner);
        PlayerMiningRobotSavedData miningData = PlayerMiningRobotSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData researchData = PlayerResearchSavedData.get(serverLevel.getServer());
        miningData.getOrCreate(terminal.owner).advance(probes, researchData.getOrCreate(terminal.owner));
        miningData.setDirty();
        researchData.setDirty();
    }

    public void bindOwner(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    public void selectBody(int bodyButton) {
        selectedBody = bodyButton <= 0 ? -1 : Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, bodyButton - 1));
        setChanged();
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                UUID target = owner == null ? viewer : owner;
                PlayerProbeSavedData.ProbeState probes = lookupProbe(target);
                PlayerMiningRobotSavedData.MiningState mining = lookupMining(target);
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(target);
                int body = selectedBody < 0 ? 0 : selectedBody;
                int completed = completedCount(probes);
                int relayTotal = relayTotal(probes);
                int robotTotal = mining.totalRobots();
                int bodyRobots = mining.robots(body);
                int resourcePercent = probes.completed(body) ? 100 : probes.reportedProgressForBody(body) / 100;
                return switch (index) {
                    case 0 -> selectedBody;
                    case 1 -> robotTotal;
                    case 2 -> bodyRobots;
                    case 3 -> resourcePercent;
                    case 4 -> probes.activeThreadCount();
                    case 5 -> relayTotal;
                    case 6 -> probes.earthRelayCount();
                    case 7 -> probes.relayCount(body);
                    case 8 -> selectedBody < 0 ? mining.totalTransitBuffer() : mining.transitBuffer(body);
                    case 9 -> mining.totalComputeCost();
                    case 10 -> research.unlockedStage();
                    case 11 -> completed;
                    case 12 -> selectedBody < 0 ? mining.totalOreBuffer() : mining.oreBuffer(body);
                    case 13 -> selectedBody < 0 ? mining.solarYieldPerTick(probes) : bodyRobots * (1 + Math.min(4, Math.max(0, probes.relayCount(body))));
                    case 14 -> selectedBody < 0 ? 100 : mining.quality(body);
                    case 15 -> selectedBody < 0 ? mining.totalVirtualTransit(MiningRobotKind.SOLID) : mining.virtualTransit(body, MiningRobotKind.SOLID);
                    case 16 -> selectedBody < 0 ? mining.totalVirtualTransit(MiningRobotKind.LIQUID) : mining.virtualTransit(body, MiningRobotKind.LIQUID);
                    case 17 -> selectedBody < 0 ? mining.totalVirtualTransit(MiningRobotKind.GAS) : mining.virtualTransit(body, MiningRobotKind.GAS);
                    case 18 -> mining.groundStationLevel(body);
                    case 19 -> mining.orbitStationLevel(body);
                    case 20 -> mining.transferThroughput(body);
                    case 21 -> selectedBody < 0 ? robotTotalByKind(mining, MiningRobotKind.SOLID) : mining.robots(body, MiningRobotKind.SOLID);
                    case 22 -> selectedBody < 0 ? robotTotalByKind(mining, MiningRobotKind.LIQUID) : mining.robots(body, MiningRobotKind.LIQUID);
                    case 23 -> selectedBody < 0 ? robotTotalByKind(mining, MiningRobotKind.GAS) : mining.robots(body, MiningRobotKind.GAS);
                    case 24 -> activityBits(mining);
                    case 25 -> mining.spaceComputeStationLevel();
                    case 26 -> mining.earthTransferScale();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 27;
            }
        };
    }

    private static int robotTotalByKind(PlayerMiningRobotSavedData.MiningState mining, MiningRobotKind kind) {
        int total = 0;
        for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
            total += mining.robots(body, kind);
        }
        return total;
    }

    private static int activityBits(PlayerMiningRobotSavedData.MiningState mining) {
        int bits = 0;
        for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
            boolean active = mining.robots(body) > 0
                    || mining.oreBuffer(body) > 0
                    || mining.transitBuffer(body) > 0
                    || mining.groundStationLevel(body) > 0
                    || mining.orbitStationLevel(body) > 0
                    || mining.virtualTransit(body, MiningRobotKind.SOLID) > 0
                    || mining.virtualTransit(body, MiningRobotKind.LIQUID) > 0
                    || mining.virtualTransit(body, MiningRobotKind.GAS) > 0;
            if (active) {
                bits |= 1 << body;
            }
        }
        return bits;
    }

    private static int completedCount(PlayerProbeSavedData.ProbeState probes) {
        int count = 0;
        for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
            if (probes.completed(body)) {
                count++;
            }
        }
        return count;
    }

    private static int relayTotal(PlayerProbeSavedData.ProbeState probes) {
        int count = probes.earthRelayCount();
        for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
            count += probes.relayCount(body);
        }
        return count;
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

    private PlayerMiningRobotSavedData.MiningState lookupMining(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerMiningRobotSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerMiningRobotSavedData.MiningState();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.mining_robot_collection_terminal");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            bindOwner(serverPlayer);
        }
        return new MiningRobotCollectionTerminalMenu(containerId, playerInventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("selected_body", selectedBody);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        selectedBody = tag.contains("selected_body") ? tag.getInt("selected_body") : -1;
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }
}
