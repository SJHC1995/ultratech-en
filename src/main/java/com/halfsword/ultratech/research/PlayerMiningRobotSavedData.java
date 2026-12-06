package com.halfsword.ultratech.research;

import com.halfsword.ultratech.content.MiningRobotKind;
import com.halfsword.ultratech.content.SpaceBody;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerMiningRobotSavedData extends SavedData {
    private static final String DATA_NAME = "ultratech_player_mining_robots";
    private final Map<UUID, MiningState> states = new HashMap<>();

    public static PlayerMiningRobotSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerMiningRobotSavedData::load, PlayerMiningRobotSavedData::new, DATA_NAME);
    }

    public static PlayerMiningRobotSavedData load(CompoundTag tag) {
        PlayerMiningRobotSavedData data = new PlayerMiningRobotSavedData();
        ListTag list = tag.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("uuid")) {
                continue;
            }
            MiningState state = new MiningState();
            state.load(entry);
            data.states.put(entry.getUUID("uuid"), state);
        }
        return data;
    }

    public MiningState getOrCreate(UUID uuid) {
        return states.computeIfAbsent(uuid, ignored -> new MiningState());
    }

    public void advanceAll(MinecraftServer server) {
        if (states.isEmpty()) {
            return;
        }
        PlayerProbeSavedData probeData = PlayerProbeSavedData.get(server);
        PlayerResearchSavedData researchData = PlayerResearchSavedData.get(server);
        boolean changed = false;
        for (Map.Entry<UUID, MiningState> entry : states.entrySet()) {
            PlayerProbeSavedData.ProbeState probes = probeData.getOrCreate(entry.getKey());
            PlayerResearchSavedData.PlayerResearch research = researchData.getOrCreate(entry.getKey());
            changed |= entry.getValue().advance(probes, research);
        }
        if (changed) {
            setDirty();
            researchData.setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, MiningState> entry : states.entrySet()) {
            CompoundTag player = new CompoundTag();
            player.putUUID("uuid", entry.getKey());
            entry.getValue().save(player);
            list.add(player);
        }
        tag.put("players", list);
        return tag;
    }

    public static class MiningState {
        private static final int BODY_COUNT = 10;
        private static final int KIND_COUNT = 3;
        private static final int MAX_ROBOTS_PER_BODY = 64;
        private final int[] robots = new int[BODY_COUNT];
        private final int[][] robotsByKind = new int[BODY_COUNT][KIND_COUNT];
        private final int[][] robotTierSum = new int[BODY_COUNT][KIND_COUNT];
        private final int[] oreBuffer = new int[BODY_COUNT];
        private final int[] transitBuffer = new int[BODY_COUNT];
        private final int[][] virtualBuffer = new int[BODY_COUNT][KIND_COUNT];
        private final int[][] virtualTransit = new int[BODY_COUNT][KIND_COUNT];
        private final int[] tickCounter = new int[BODY_COUNT];
        private final int[] quality = new int[BODY_COUNT];
        private final int[] groundStationLevel = new int[BODY_COUNT];
        private final int[] orbitStationLevel = new int[BODY_COUNT];
        private int spaceComputeStationLevel;
        private int earthTransferScale;

        public MiningState() {
            Arrays.fill(quality, 100);
        }

        public boolean advance(PlayerProbeSavedData.ProbeState probes, PlayerResearchSavedData.PlayerResearch research) {
            int computeCost = totalComputeCost();
            if (computeCost > 0) {
                research.requestNetworkCompute("mining_robot_network", BigInteger.valueOf(computeCost));
                if (!research.consumeNetworkCompute(BigInteger.valueOf(computeCost))) {
                    return true;
                }
            }
            boolean changed = false;
            for (int body = 0; body < BODY_COUNT; body++) {
                int count = robots[body];
                if (count <= 0 || !probes.completed(body)) {
                    continue;
                }
                int relay = body == 0 ? probes.earthRelayCount() : probes.relayCount(body);
                int relayBoost = Math.min(4, Math.max(0, relay));
                int stationBoost = Math.max(0, groundStationLevel[body]) + Math.max(0, orbitStationLevel[body]);
                if (stationBoost <= 0) {
                    continue;
                }
                tickCounter[body]++;
                int produced = count * (1 + relayBoost + Math.min(6, stationBoost));
                oreBuffer[body] = Math.min(1_000_000, oreBuffer[body] + produced);
                for (MiningRobotKind kind : MiningRobotKind.values()) {
                    int kindCount = robotsByKind[body][kind.index()];
                    if (kindCount <= 0) {
                        continue;
                    }
                    int tierAverage = Math.max(1, robotTierSum[body][kind.index()] / Math.max(1, kindCount));
                    int kindProduced = kindCount * tierAverage * (1 + Math.min(4, relayBoost));
                    virtualBuffer[body][kind.index()] = Math.min(1_000_000_000, virtualBuffer[body][kind.index()] + kindProduced);
                }
                changed = produced > 0 || changed;
                if (tickCounter[body] % 20 == 0) {
                    int throughput = transferThroughput(body, relayBoost);
                    int moved = Math.min(oreBuffer[body], Math.max(1, Math.min(throughput, count * (4 + relayBoost + stationBoost))));
                    oreBuffer[body] -= moved;
                    transitBuffer[body] = Math.min(1_000_000, transitBuffer[body] + moved);
                    changed = moved > 0 || changed;
                    for (MiningRobotKind kind : MiningRobotKind.values()) {
                        int kindMoved = Math.min(virtualBuffer[body][kind.index()], throughputForKind(body, kind, throughput));
                        virtualBuffer[body][kind.index()] -= kindMoved;
                        virtualTransit[body][kind.index()] = Math.min(1_000_000_000, virtualTransit[body][kind.index()] + kindMoved);
                        changed = kindMoved > 0 || changed;
                    }
                }
                if (tickCounter[body] % 1200 == 0 && quality[body] > 20) {
                    quality[body]--;
                    changed = true;
                }
            }
            return changed || computeCost > 0;
        }

        public int deploy(int body, int count) {
            return deploy(body, MiningRobotKind.SOLID, 1, count);
        }

        public int deploy(int body, MiningRobotKind kind, int tier, int count) {
            int clamped = clampBody(body);
            int robotTier = Math.max(1, Math.min(7, tier));
            if (robotTier < SpaceBody.byIndex(clamped).minProbeTier()) {
                return 0;
            }
            int inserted = Math.max(0, Math.min(count, MAX_ROBOTS_PER_BODY - robots[clamped]));
            robots[clamped] += inserted;
            robotsByKind[clamped][kind.index()] += inserted;
            robotTierSum[clamped][kind.index()] += inserted * robotTier;
            return inserted;
        }

        public int deployToLimit(int body) {
            return deploy(body, MAX_ROBOTS_PER_BODY);
        }

        public int deployAllDiscovered(PlayerProbeSavedData.ProbeState probes, int countPerBody) {
            int total = 0;
            for (int body = 0; body < BODY_COUNT; body++) {
                if (probes.completed(body)) {
                    total += deploy(body, countPerBody);
                }
            }
            return total;
        }

        public int clearBody(int body) {
            int clamped = clampBody(body);
            int removed = robots[clamped];
            robots[clamped] = 0;
            Arrays.fill(robotsByKind[clamped], 0);
            Arrays.fill(robotTierSum[clamped], 0);
            oreBuffer[clamped] = 0;
            transitBuffer[clamped] = 0;
            Arrays.fill(virtualBuffer[clamped], 0);
            Arrays.fill(virtualTransit[clamped], 0);
            tickCounter[clamped] = 0;
            quality[clamped] = 100;
            groundStationLevel[clamped] = 0;
            orbitStationLevel[clamped] = 0;
            return removed;
        }

        public int clearAll() {
            int removed = 0;
            for (int body = 0; body < BODY_COUNT; body++) {
                removed += clearBody(body);
            }
            spaceComputeStationLevel = 0;
            earthTransferScale = 0;
            return removed;
        }

        public int robots(int body) {
            return robots[clampBody(body)];
        }

        public int robots(int body, MiningRobotKind kind) {
            return robotsByKind[clampBody(body)][kind.index()];
        }

        public int totalRobots() {
            int total = 0;
            for (int value : robots) {
                total += value;
            }
            return total;
        }

        public int oreBuffer(int body) {
            return oreBuffer[clampBody(body)];
        }

        public int totalOreBuffer() {
            int total = 0;
            for (int value : oreBuffer) {
                total += value;
            }
            return total;
        }

        public int transitBuffer(int body) {
            return transitBuffer[clampBody(body)];
        }

        public int virtualBuffer(int body, MiningRobotKind kind) {
            return virtualBuffer[clampBody(body)][kind.index()];
        }

        public int virtualTransit(int body, MiningRobotKind kind) {
            return virtualTransit[clampBody(body)][kind.index()];
        }

        public int totalVirtualTransit(MiningRobotKind kind) {
            int total = 0;
            for (int body = 0; body < BODY_COUNT; body++) {
                total = Math.min(1_000_000_000, total + virtualTransit[body][kind.index()]);
            }
            return total;
        }

        public int extractVirtual(MiningRobotKind kind, int amount) {
            int remaining = Math.max(0, amount);
            int extracted = 0;
            for (int body = 0; body < BODY_COUNT && remaining > 0; body++) {
                int moved = Math.min(remaining, virtualTransit[body][kind.index()]);
                virtualTransit[body][kind.index()] -= moved;
                remaining -= moved;
                extracted += moved;
            }
            return extracted;
        }

        public int totalTransitBuffer() {
            int total = 0;
            for (int value : transitBuffer) {
                total += value;
            }
            return total;
        }

        public int quality(int body) {
            return quality[clampBody(body)];
        }

        public int totalComputeCost() {
            return Math.max(0, totalRobots() * 42 + totalTransitBuffer() / 100
                    + spaceComputeStationLevel * 120 + earthTransferScale * 80
                    + stationLevelTotal() * 40);
        }

        public int solarYieldPerTick(PlayerProbeSavedData.ProbeState probes) {
            int total = 0;
            for (int body = 0; body < BODY_COUNT; body++) {
                int relay = body == 0 ? probes.earthRelayCount() : probes.relayCount(body);
                total += robots[body] * (1 + Math.min(4, Math.max(0, relay)) + groundStationLevel[body] + orbitStationLevel[body]);
            }
            return total;
        }

        public int deployGroundStation(int body, int tier) {
            int clamped = clampBody(body);
            if (!SpaceBody.byIndex(clamped).canLand()) {
                return 0;
            }
            int next = Math.max(1, Math.min(7, tier));
            if (next <= groundStationLevel[clamped]) {
                return 0;
            }
            groundStationLevel[clamped] = next;
            return 1;
        }

        public int deployOrbitStation(int body, int tier) {
            int clamped = clampBody(body);
            int next = Math.max(1, Math.min(7, tier));
            if (next <= orbitStationLevel[clamped]) {
                return 0;
            }
            orbitStationLevel[clamped] = next;
            return 1;
        }

        public int deploySpaceComputeStation(int tier) {
            int next = Math.max(1, Math.min(7, tier));
            if (next <= spaceComputeStationLevel) {
                return 0;
            }
            spaceComputeStationLevel = next;
            return 1;
        }

        public int deployEarthTransferStation(int tier) {
            int next = Math.max(1, Math.min(7, tier));
            if (next <= earthTransferScale) {
                return 0;
            }
            earthTransferScale = next;
            return 1;
        }

        public int groundStationLevel(int body) {
            return groundStationLevel[clampBody(body)];
        }

        public int orbitStationLevel(int body) {
            return orbitStationLevel[clampBody(body)];
        }

        public int spaceComputeStationLevel() {
            return spaceComputeStationLevel;
        }

        public int earthTransferScale() {
            return earthTransferScale;
        }

        public int transferThroughput(int body) {
            return transferThroughput(clampBody(body), 0);
        }

        public String resourceKey(int body) {
            return switch (clampBody(body)) {
                case 1 -> "gui.ultratech.mining_robot_collection.resource.mars";
                case 2 -> "gui.ultratech.mining_robot_collection.resource.mercury";
                case 3 -> "gui.ultratech.mining_robot_collection.resource.venus";
                case 4 -> "gui.ultratech.mining_robot_collection.resource.ceres";
                case 5 -> "gui.ultratech.mining_robot_collection.resource.vesta";
                case 6 -> "gui.ultratech.mining_robot_collection.resource.saturn";
                case 7 -> "gui.ultratech.mining_robot_collection.resource.uranus";
                case 8 -> "gui.ultratech.mining_robot_collection.resource.neptune";
                case 9 -> "gui.ultratech.mining_robot_collection.resource.pluto";
                default -> "gui.ultratech.mining_robot_collection.resource.moon";
            };
        }

        private void save(CompoundTag tag) {
            tag.putIntArray("robots", robots);
            saveMatrix(tag, "robots_by_kind", robotsByKind);
            saveMatrix(tag, "robot_tier_sum", robotTierSum);
            tag.putIntArray("ore_buffer", oreBuffer);
            tag.putIntArray("transit_buffer", transitBuffer);
            saveMatrix(tag, "virtual_buffer", virtualBuffer);
            saveMatrix(tag, "virtual_transit", virtualTransit);
            tag.putIntArray("tick_counter", tickCounter);
            tag.putIntArray("quality", quality);
            tag.putIntArray("ground_station_level", groundStationLevel);
            tag.putIntArray("orbit_station_level", orbitStationLevel);
            tag.putInt("space_compute_station_level", spaceComputeStationLevel);
            tag.putInt("earth_transfer_scale", earthTransferScale);
        }

        private void load(CompoundTag tag) {
            copy(tag.getIntArray("robots"), robots);
            loadMatrix(tag, "robots_by_kind", robotsByKind);
            loadMatrix(tag, "robot_tier_sum", robotTierSum);
            if (!tag.contains("robots_by_kind")) {
                for (int body = 0; body < BODY_COUNT; body++) {
                    robotsByKind[body][MiningRobotKind.SOLID.index()] = robots[body];
                    robotTierSum[body][MiningRobotKind.SOLID.index()] = robots[body];
                }
            }
            copy(tag.getIntArray("ore_buffer"), oreBuffer);
            copy(tag.getIntArray("transit_buffer"), transitBuffer);
            loadMatrix(tag, "virtual_buffer", virtualBuffer);
            loadMatrix(tag, "virtual_transit", virtualTransit);
            copy(tag.getIntArray("tick_counter"), tickCounter);
            int[] savedQuality = tag.getIntArray("quality");
            if (savedQuality.length > 0) {
                copy(savedQuality, quality);
            }
            copy(tag.getIntArray("ground_station_level"), groundStationLevel);
            copy(tag.getIntArray("orbit_station_level"), orbitStationLevel);
            spaceComputeStationLevel = tag.getInt("space_compute_station_level");
            earthTransferScale = tag.getInt("earth_transfer_scale");
            syncRobotTotals();
        }

        private static void copy(int[] source, int[] target) {
            for (int i = 0; i < Math.min(source.length, target.length); i++) {
                target[i] = source[i];
            }
        }

        private static int clampBody(int body) {
            return Math.max(0, Math.min(Math.min(BODY_COUNT, SpaceBody.IMPLEMENTED.size()) - 1, body));
        }

        private int transferThroughput(int body, int relayBoost) {
            int clamped = clampBody(body);
            int route = Math.max(1, groundStationLevel[clamped]) * Math.max(1, orbitStationLevel[clamped]) * 64;
            int earth = Math.max(1, earthTransferScale) * 96;
            int compute = Math.max(1, spaceComputeStationLevel) * 32;
            return Math.max(1, Math.min(route + compute + relayBoost * 24, earth + compute));
        }

        private int throughputForKind(int body, MiningRobotKind kind, int baseThroughput) {
            return switch (kind) {
                case SOLID -> baseThroughput;
                case LIQUID -> Math.max(1, baseThroughput * 3 / 4);
                case GAS -> Math.max(1, baseThroughput / 2);
            };
        }

        private int stationLevelTotal() {
            int total = 0;
            for (int value : groundStationLevel) {
                total += value;
            }
            for (int value : orbitStationLevel) {
                total += value;
            }
            return total;
        }

        private void syncRobotTotals() {
            for (int body = 0; body < BODY_COUNT; body++) {
                int total = 0;
                for (int kind = 0; kind < KIND_COUNT; kind++) {
                    total += robotsByKind[body][kind];
                }
                robots[body] = total;
            }
        }

        private static void saveMatrix(CompoundTag tag, String prefix, int[][] matrix) {
            for (int row = 0; row < matrix.length; row++) {
                tag.putIntArray(prefix + "_" + row, matrix[row]);
            }
        }

        private static void loadMatrix(CompoundTag tag, String prefix, int[][] matrix) {
            for (int row = 0; row < matrix.length; row++) {
                copy(tag.getIntArray(prefix + "_" + row), matrix[row]);
            }
        }
    }
}
