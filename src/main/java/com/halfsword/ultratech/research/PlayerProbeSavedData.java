package com.halfsword.ultratech.research;

import com.halfsword.ultratech.content.ProbeTier;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.SpaceflightMath;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerProbeSavedData extends SavedData {
    private static final String DATA_NAME = "ultratech_player_probes";
    private final Map<UUID, ProbeState> probes = new HashMap<>();

    public static PlayerProbeSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerProbeSavedData::load, PlayerProbeSavedData::new, DATA_NAME);
    }

    public static void flush(MinecraftServer server) {
        server.overworld().getDataStorage().save();
    }

    public static PlayerProbeSavedData load(CompoundTag tag) {
        PlayerProbeSavedData data = new PlayerProbeSavedData();
        ListTag list = tag.getList("probes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("uuid")) {
                continue;
            }
            ProbeState state = new ProbeState();
            state.active = entry.getBoolean("active");
            state.body = entry.getInt("body");
            state.progress = entry.getInt("progress");
            state.progressRemainderMicro = entry.contains("progress_remainder_micro") ? entry.getLong("progress_remainder_micro") : 0L;
            state.signal = entry.getInt("signal");
            state.x = entry.getInt("x");
            state.y = entry.getInt("y");
            state.z = entry.getInt("z");
            state.reportedProgress = entry.contains("reported_progress") ? entry.getInt("reported_progress") : state.progress;
            state.reportedSignal = entry.contains("reported_signal") ? entry.getInt("reported_signal") : state.signal;
            state.reportedX = entry.contains("reported_x") ? entry.getInt("reported_x") : state.x;
            state.reportedY = entry.contains("reported_y") ? entry.getInt("reported_y") : state.y;
            state.reportedZ = entry.contains("reported_z") ? entry.getInt("reported_z") : state.z;
            state.ticks = entry.getInt("ticks");
            state.reportedTicks = entry.contains("reported_ticks") ? entry.getInt("reported_ticks") : state.ticks;
            state.probeTier = entry.contains("probe_tier") ? entry.getInt("probe_tier") : 1;
            state.originX = entry.getInt("origin_x");
            state.originZ = entry.getInt("origin_z");
            state.completedBodies = entry.getInt("completed_bodies");
            state.earthRelayCount = entry.getInt("earth_relay_count");
            int[] relayCounts = entry.getIntArray("relay_counts");
            for (int relayIndex = 0; relayIndex < Math.min(ProbeState.BODY_COUNT, relayCounts.length); relayIndex++) {
                state.relayCounts[relayIndex] = relayCounts[relayIndex];
            }
            int[] relayPower = entry.getIntArray("relay_power");
            for (int relayIndex = 0; relayIndex < Math.min(ProbeState.BODY_COUNT, relayPower.length); relayIndex++) {
                state.relayPower[relayIndex] = relayPower[relayIndex];
            }
            state.earthRelayPower = entry.contains("earth_relay_power") ? entry.getInt("earth_relay_power") : state.earthRelayCount;
            int[] targetX = entry.getIntArray("target_x");
            int[] targetZ = entry.getIntArray("target_z");
            for (int targetIndex = 0; targetIndex < Math.min(ProbeState.BODY_COUNT, targetX.length); targetIndex++) {
                state.confirmedTargetX[targetIndex] = targetX[targetIndex];
            }
            for (int targetIndex = 0; targetIndex < Math.min(ProbeState.BODY_COUNT, targetZ.length); targetIndex++) {
                state.confirmedTargetZ[targetIndex] = targetZ[targetIndex];
            }
            state.lastEvent = entry.getInt("last_event");
            state.hullDurability = entry.contains("hull") ? entry.getInt("hull") : 1000;
            state.antennaDurability = entry.contains("antenna") ? entry.getInt("antenna") : 1000;
            state.engineDurability = entry.contains("engine") ? entry.getInt("engine") : 1000;
            state.sensorDurability = entry.contains("sensor") ? entry.getInt("sensor") : 1000;
            state.reportedLastEvent = entry.contains("reported_last_event") ? entry.getInt("reported_last_event") : state.lastEvent;
            state.reportedHullDurability = entry.contains("reported_hull") ? entry.getInt("reported_hull") : state.hullDurability;
            state.reportedAntennaDurability = entry.contains("reported_antenna") ? entry.getInt("reported_antenna") : state.antennaDurability;
            state.reportedEngineDurability = entry.contains("reported_engine") ? entry.getInt("reported_engine") : state.engineDurability;
            state.reportedSensorDurability = entry.contains("reported_sensor") ? entry.getInt("reported_sensor") : state.sensorDurability;
            state.loadThreadData(entry);
            data.probes.put(entry.getUUID("uuid"), state);
        }
        return data;
    }

    public ProbeState getOrCreate(UUID uuid) {
        return probes.computeIfAbsent(uuid, ignored -> new ProbeState());
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, ProbeState> entry : probes.entrySet()) {
            CompoundTag probe = new CompoundTag();
            ProbeState state = entry.getValue();
            probe.putUUID("uuid", entry.getKey());
            probe.putBoolean("active", state.active);
            probe.putInt("body", state.body);
            probe.putInt("progress", state.progress);
            probe.putLong("progress_remainder_micro", state.progressRemainderMicro);
            probe.putInt("signal", state.signal);
            probe.putInt("x", state.x);
            probe.putInt("y", state.y);
            probe.putInt("z", state.z);
            probe.putInt("reported_progress", state.reportedProgress);
            probe.putInt("reported_signal", state.reportedSignal);
            probe.putInt("reported_x", state.reportedX);
            probe.putInt("reported_y", state.reportedY);
            probe.putInt("reported_z", state.reportedZ);
            probe.putInt("reported_ticks", state.reportedTicks);
            probe.putInt("ticks", state.ticks);
            probe.putInt("probe_tier", state.probeTier);
            probe.putInt("origin_x", state.originX);
            probe.putInt("origin_z", state.originZ);
            probe.putInt("completed_bodies", state.completedBodies);
            probe.putInt("earth_relay_count", state.earthRelayCount);
            probe.putInt("earth_relay_power", state.earthRelayPower);
            probe.putIntArray("relay_counts", state.relayCounts);
            probe.putIntArray("relay_power", state.relayPower);
            probe.putIntArray("target_x", state.confirmedTargetX);
            probe.putIntArray("target_z", state.confirmedTargetZ);
            probe.putInt("last_event", state.lastEvent);
            probe.putInt("hull", state.hullDurability);
            probe.putInt("antenna", state.antennaDurability);
            probe.putInt("engine", state.engineDurability);
            probe.putInt("sensor", state.sensorDurability);
            probe.putInt("reported_last_event", state.reportedLastEvent);
            probe.putInt("reported_hull", state.reportedHullDurability);
            probe.putInt("reported_antenna", state.reportedAntennaDurability);
            probe.putInt("reported_engine", state.reportedEngineDurability);
            probe.putInt("reported_sensor", state.reportedSensorDurability);
            state.saveThreadData(probe);
            list.add(probe);
        }
        tag.put("probes", list);
        return tag;
    }

    public static class ProbeState {
        private static final int PROGRESS_COMPLETE = 10000;
        private static final long PROGRESS_MICRO_PER_UNIT = 1_000_000L;
        private static final long TOTAL_PROGRESS_MICRO = PROGRESS_COMPLETE * PROGRESS_MICRO_PER_UNIT;
        public static final int BODY_COUNT = 10;
        private static final int BODY_MOON = 0;
        private static final int BODY_MARS = 1;
        private static final int BODY_MERCURY = 2;
        private static final int BODY_VENUS = 3;
        private static final int BODY_CERES = 4;
        private static final int BODY_VESTA = 5;
        private static final int BODY_SATURN = 6;
        private static final int BODY_URANUS = 7;
        private static final int BODY_NEPTUNE = 8;
        private static final int BODY_PLUTO = 9;
        private static final int SPACE_SCALE_BLOCKS = 400;
        private static final int MOON_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS;
        private static final int MARS_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 204;
        private static final int MERCURY_DISTANCE_BLOCKS = MARS_DISTANCE_BLOCKS + SPACE_SCALE_BLOCKS * 443;
        private static final int VENUS_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 270;
        private static final int CERES_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 1050;
        private static final int VESTA_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 1100;
        private static final int SATURN_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 1430;
        private static final int URANUS_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 2875;
        private static final int NEPTUNE_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 4500;
        private static final int PLUTO_DISTANCE_BLOCKS = SPACE_SCALE_BLOCKS * 5250;
        private static final int LEGACY_LANDING_X = SPACE_SCALE_BLOCKS;
        private static final int[] AUTO_SURVEY_ORDER = {BODY_MOON, BODY_MARS, BODY_MERCURY, BODY_VENUS, BODY_CERES, BODY_VESTA,
                BODY_SATURN, BODY_URANUS, BODY_NEPTUNE, BODY_PLUTO};
        private static final int MAX_ACTIVE_THREADS = 4;
        private boolean active;
        private int body;
        private int progress;
        private long progressRemainderMicro;
        private int signal;
        private int x;
        private int y;
        private int z;
        private int reportedProgress;
        private int reportedSignal;
        private int reportedX;
        private int reportedY;
        private int reportedZ;
        private int reportedTicks;
        private int ticks;
        private int probeTier = 1;
        private int originX;
        private int originZ;
        private int completedBodies;
        private int earthRelayCount;
        private int earthRelayPower;
        private final int[] relayCounts = new int[BODY_COUNT];
        private final int[] relayPower = new int[BODY_COUNT];
        private final int[] confirmedTargetX = new int[BODY_COUNT];
        private final int[] confirmedTargetZ = new int[BODY_COUNT];
        private int lastEvent;
        private int hullDurability = 1000;
        private int antennaDurability = 1000;
        private int engineDurability = 1000;
        private int sensorDurability = 1000;
        private int reportedLastEvent;
        private int reportedHullDurability = 1000;
        private int reportedAntennaDurability = 1000;
        private int reportedEngineDurability = 1000;
        private int reportedSensorDurability = 1000;
        private int activeBodyMask;
        private final int[] threadProgress = new int[BODY_COUNT];
        private final long[] threadProgressRemainderMicro = new long[BODY_COUNT];
        private final int[] threadSignal = new int[BODY_COUNT];
        private final int[] threadX = new int[BODY_COUNT];
        private final int[] threadY = new int[BODY_COUNT];
        private final int[] threadZ = new int[BODY_COUNT];
        private final int[] threadReportedProgress = new int[BODY_COUNT];
        private final int[] threadReportedSignal = new int[BODY_COUNT];
        private final int[] threadReportedX = new int[BODY_COUNT];
        private final int[] threadReportedY = new int[BODY_COUNT];
        private final int[] threadReportedZ = new int[BODY_COUNT];
        private final int[] threadReportedTicks = new int[BODY_COUNT];
        private final int[] threadTicks = new int[BODY_COUNT];
        private final int[] threadProbeTier = new int[BODY_COUNT];
        private final int[] threadOriginX = new int[BODY_COUNT];
        private final int[] threadOriginZ = new int[BODY_COUNT];
        private final int[] threadLastEvent = new int[BODY_COUNT];
        private final int[] threadHullDurability = new int[BODY_COUNT];
        private final int[] threadAntennaDurability = new int[BODY_COUNT];
        private final int[] threadEngineDurability = new int[BODY_COUNT];
        private final int[] threadSensorDurability = new int[BODY_COUNT];
        private final int[] threadReportedLastEvent = new int[BODY_COUNT];
        private final int[] threadReportedHullDurability = new int[BODY_COUNT];
        private final int[] threadReportedAntennaDurability = new int[BODY_COUNT];
        private final int[] threadReportedEngineDurability = new int[BODY_COUNT];
        private final int[] threadReportedSensorDurability = new int[BODY_COUNT];

        public ProbeState() {
            Arrays.fill(threadProbeTier, 1);
            Arrays.fill(threadHullDurability, 1000);
            Arrays.fill(threadAntennaDurability, 1000);
            Arrays.fill(threadEngineDurability, 1000);
            Arrays.fill(threadSensorDurability, 1000);
            Arrays.fill(threadReportedHullDurability, 1000);
            Arrays.fill(threadReportedAntennaDurability, 1000);
            Arrays.fill(threadReportedEngineDurability, 1000);
            Arrays.fill(threadReportedSensorDurability, 1000);
        }

        public boolean active() {
            return activeThreadCount() > 0;
        }

        public int body() {
            syncLegacyFromBestThread();
            return body;
        }

        public int progress() {
            syncLegacyFromBestThread();
            return progress;
        }

        public int signal() {
            syncLegacyFromBestThread();
            return signal;
        }

        public int x() {
            syncLegacyFromBestThread();
            return x;
        }

        public int y() {
            syncLegacyFromBestThread();
            return y;
        }

        public int z() {
            syncLegacyFromBestThread();
            return z;
        }

        public int ticks() {
            syncLegacyFromBestThread();
            return ticks;
        }

        public int probeTier() {
            syncLegacyFromBestThread();
            return probeTier;
        }

        public int reportedProgress() {
            syncLegacyFromBestThread();
            return reportedProgress;
        }

        public int reportedSignal() {
            syncLegacyFromBestThread();
            return reportedSignal;
        }

        public int reportedX() {
            syncLegacyFromBestThread();
            return reportedX;
        }

        public int reportedY() {
            syncLegacyFromBestThread();
            return reportedY;
        }

        public int reportedZ() {
            syncLegacyFromBestThread();
            return reportedZ;
        }

        public int reportedTicks() {
            syncLegacyFromBestThread();
            return reportedTicks;
        }

        public int lastEvent() {
            syncLegacyFromBestThread();
            return lastEvent;
        }

        public int hullDurability() {
            syncLegacyFromBestThread();
            return hullDurability;
        }

        public int antennaDurability() {
            syncLegacyFromBestThread();
            return antennaDurability;
        }

        public int engineDurability() {
            syncLegacyFromBestThread();
            return engineDurability;
        }

        public int sensorDurability() {
            syncLegacyFromBestThread();
            return sensorDurability;
        }

        public int reportedLastEvent() {
            syncLegacyFromBestThread();
            return reportedLastEvent;
        }

        public int reportedHullDurability() {
            syncLegacyFromBestThread();
            return reportedHullDurability;
        }

        public int reportedAntennaDurability() {
            syncLegacyFromBestThread();
            return reportedAntennaDurability;
        }

        public int reportedEngineDurability() {
            syncLegacyFromBestThread();
            return reportedEngineDurability;
        }

        public int reportedSensorDurability() {
            syncLegacyFromBestThread();
            return reportedSensorDurability;
        }

        public int earthRelayCount() {
            return earthRelayCount;
        }

        public int relayCount(int body) {
            return relayCounts[Math.max(0, Math.min(BODY_COUNT - 1, body))];
        }

        public int relayPower(int body) {
            return relayPower[Math.max(0, Math.min(BODY_COUNT - 1, body))];
        }

        public int relayTargetCount(int target) {
            if (target <= 0) {
                return earthRelayCount;
            }
            return relayCount(target - 1);
        }

        public int routeOriginRelayCount() {
            return originRelayCountFor(body);
        }

        private int originRelayCountFor(int targetBody) {
            return switch (Math.max(0, Math.min(BODY_COUNT - 1, targetBody))) {
                case BODY_MARS -> relayPower(BODY_MOON);
                case BODY_MERCURY -> relayPower(BODY_MARS);
                case BODY_VENUS -> relayPower(BODY_MERCURY);
                case BODY_CERES -> relayPower(BODY_VENUS);
                case BODY_VESTA -> relayPower(BODY_CERES);
                case BODY_SATURN -> relayPower(BODY_VESTA);
                case BODY_URANUS -> relayPower(BODY_SATURN);
                case BODY_NEPTUNE -> relayPower(BODY_URANUS);
                case BODY_PLUTO -> relayPower(BODY_NEPTUNE);
                default -> earthRelayPower;
            };
        }

        public void addRelayTarget(int target) {
            addRelayTarget(target, 1);
        }

        public void addRelayTarget(int target, int relayTier) {
            int tier = Math.max(1, Math.min(7, relayTier));
            if (target <= 0) {
                earthRelayCount = Math.min(64, earthRelayCount + 1);
                earthRelayPower = Math.min(256, earthRelayPower + tier);
            } else {
                int bodyIndex = Math.max(0, Math.min(BODY_COUNT - 1, target - 1));
                relayCounts[bodyIndex] = Math.min(64, relayCounts[bodyIndex] + 1);
                relayPower[bodyIndex] = Math.min(256, relayPower[bodyIndex] + tier);
            }
            refreshTelemetryLink();
        }

        public int ensureEarthRelay(int relayTier) {
            int changes = 0;
            int tier = Math.max(1, Math.min(7, relayTier));
            if (earthRelayCount <= 0) {
                earthRelayCount = 1;
                changes++;
            }
            int newPower = Math.max(earthRelayPower, tier);
            if (newPower != earthRelayPower) {
                earthRelayPower = newPower;
                changes++;
            }
            refreshTelemetryLink();
            return changes;
        }

        public int clearEarthRelay() {
            int changes = earthRelayCount > 0 || earthRelayPower > 0 ? 1 : 0;
            earthRelayCount = 0;
            earthRelayPower = 0;
            refreshTelemetryLink();
            return changes;
        }

        public int deployInstrumentsForBody(int body, int relayTier) {
            int current = clampBody(body);
            int changes = 0;
            if (!completed(current)) {
                changes++;
            }
            completedBodies |= 1 << current;
            int targetX = targetXFor(current);
            int targetZ = targetZFor(current);
            if (confirmedTargetX[current] != targetX || confirmedTargetZ[current] != targetZ) {
                confirmedTargetX[current] = targetX;
                confirmedTargetZ[current] = targetZ;
                changes++;
            }
            if (activeAt(current)) {
                clearThread(current);
                changes++;
            }
            int tier = Math.max(1, Math.min(7, relayTier));
            if (relayCounts[current] <= 0) {
                relayCounts[current] = 1;
                changes++;
            }
            int newPower = Math.max(relayPower[current], tier);
            if (newPower != relayPower[current]) {
                relayPower[current] = newPower;
                changes++;
            }
            refreshTelemetryLink();
            syncLegacyFromBestThread();
            return changes;
        }

        public int clearInstrumentsForBody(int body) {
            int current = clampBody(body);
            int changes = 0;
            if (completed(current)) {
                completedBodies &= ~(1 << current);
                changes++;
            }
            if (confirmedTargetX[current] != 0 || confirmedTargetZ[current] != 0) {
                confirmedTargetX[current] = 0;
                confirmedTargetZ[current] = 0;
                changes++;
            }
            if (relayCounts[current] != 0 || relayPower[current] != 0) {
                relayCounts[current] = 0;
                relayPower[current] = 0;
                changes++;
            }
            if (activeAt(current)) {
                clearThread(current);
                changes++;
            }
            refreshTelemetryLink();
            syncLegacyFromBestThread();
            return changes;
        }

        public boolean completed(int body) {
            int clamped = Math.max(0, Math.min(BODY_COUNT - 1, body));
            return (completedBodies & (1 << clamped)) != 0;
        }

        public int confirmedTargetX(int body) {
            int clamped = Math.max(0, Math.min(BODY_COUNT - 1, body));
            if (completed(clamped) && confirmedTargetX[clamped] == 0 && confirmedTargetZ[clamped] == 0) {
                return targetXFor(clamped);
            }
            if (completed(clamped) && clamped != BODY_MOON && confirmedTargetX[clamped] == LEGACY_LANDING_X) {
                return targetXFor(clamped);
            }
            return confirmedTargetX[clamped];
        }

        public int confirmedTargetZ(int body) {
            int clamped = Math.max(0, Math.min(BODY_COUNT - 1, body));
            if (completed(clamped) && confirmedTargetX[clamped] == 0 && confirmedTargetZ[clamped] == 0) {
                return targetZFor(clamped);
            }
            return confirmedTargetZ[clamped];
        }

        public void launch(int body, int originX, int originZ) {
            launch(body, originX, originZ, 1);
        }

        public void launch(int body, int originX, int originZ, int probeTier) {
            int targetBody = clampBody(body);
            int tier = Math.max(1, Math.min(7, probeTier));
            if (!canLaunchThread(targetBody)) {
                return;
            }
            int durability = ProbeTier.byLevel(tier).durability();
            beginSurvey(targetBody, originX, originZ, true, tier, durability, durability, durability, durability);
            syncLegacyFromThread(targetBody);
        }

        public void advance(int amount) {
            advanceMicro(Math.max(0L, amount) * PROGRESS_MICRO_PER_UNIT);
        }

        public void advanceMicro(long microAmount) {
            advanceMicroForBody(body, microAmount);
        }

        public void meteorDamage(int part, int amount) {
            meteorDamageForBody(body, part, amount);
        }

        public void meteorDamageForBody(int body, int part, int amount) {
            int current = clampBody(body);
            if (!activeAt(current) || threadProgress[current] >= PROGRESS_COMPLETE) {
                return;
            }
            int damage = Math.max(1, amount);
            switch (Math.max(0, Math.min(3, part))) {
                case 0 -> {
                    threadHullDurability[current] = Math.max(0, threadHullDurability[current] - damage);
                    threadLastEvent[current] = 1;
                }
                case 1 -> {
                    threadAntennaDurability[current] = Math.max(0, threadAntennaDurability[current] - damage);
                    threadSignal[current] = Math.max(0, threadSignal[current] - damage / 20);
                    threadLastEvent[current] = 2;
                }
                case 2 -> {
                    threadEngineDurability[current] = Math.max(0, threadEngineDurability[current] - damage);
                    threadLastEvent[current] = 3;
                }
                default -> {
                    threadSensorDurability[current] = Math.max(0, threadSensorDurability[current] - damage);
                    threadLastEvent[current] = 4;
                }
            }
            if (isCriticalFailure(current)) {
                threadSignal[current] = Math.min(threadSignal[current], 5);
            }
            if (threadSignal[current] > 0) {
                syncTelemetry(current);
            }
            syncLegacyFromThread(current);
        }

        public void weakenSignal() {
            for (int current = 0; current < BODY_COUNT; current++) {
                if (activeAt(current) && threadProgress[current] < PROGRESS_COMPLETE) {
                    threadSignal[current] = Math.max(0, threadSignal[current] - 1);
                    if (threadSignal[current] > 0) {
                        syncTelemetry(current);
                    }
                }
            }
            syncLegacyFromBestThread();
        }

        public void restoreSignal(int amount) {
            for (int current = 0; current < BODY_COUNT; current++) {
                if (activeAt(current) && threadProgress[current] < PROGRESS_COMPLETE && !isCriticalFailure(current)) {
                    threadSignal[current] = Math.min(100, threadSignal[current] + Math.max(1, amount));
                    syncTelemetry(current);
                }
            }
            syncLegacyFromBestThread();
        }

        public int phase() {
            syncLegacyFromBestThread();
            return phaseFor(progress);
        }

        public int reportedPhase() {
            syncLegacyFromBestThread();
            return phaseFor(reportedProgress);
        }

        private int phaseFor(int value) {
            if (!activeAt(body)) {
                return 0;
            }
            if (isCriticalFailure(body)) {
                return 7;
            }
            if (value >= PROGRESS_COMPLETE) {
                return 6;
            }
            if (value < 1500) {
                return 1;
            }
            if (value < 7000) {
            return switch (body) {
                case 1 -> 3;
                case 2 -> 4;
                case 3 -> 9;
                case 4 -> 10;
                case 5 -> 11;
                case 6 -> 12;
                case 7 -> 13;
                case 8 -> 14;
                case 9 -> 15;
                default -> 2;
            };
            }
            if (value < 9000) {
                return 5;
            }
            return 8;
        }

        private boolean isCriticalFailure() {
            syncLegacyFromBestThread();
            return isCriticalFailure(body);
        }

        private boolean isCriticalFailure(int body) {
            int current = clampBody(body);
            return threadHullDurability[current] <= 0 || threadAntennaDurability[current] <= 0
                    || threadEngineDurability[current] <= 0 || threadSensorDurability[current] <= 0;
        }

        public int status() {
            syncLegacyFromBestThread();
            return statusForBody(body);
        }

        public void refreshTelemetryLink() {
            for (int current = 0; current < BODY_COUNT; current++) {
                if (!activeAt(current) || isCriticalFailure(current)) {
                    continue;
                }
                recalculateSignal(current);
                if (threadProgress[current] >= PROGRESS_COMPLETE && threadSignal[current] > 0) {
                    completeBody(current);
                } else if (threadSignal[current] > 0) {
                    syncTelemetry(current);
                }
            }
            syncLegacyFromBestThread();
        }

        private void recalculateSignal() {
            recalculateSignal(body);
            syncLegacyFromThread(body);
        }

        private void recalculateSignal(int body) {
            int current = clampBody(body);
            if (!activeAt(current) || isCriticalFailure(current)) {
                threadSignal[current] = Math.min(threadSignal[current], 5);
                return;
            }
            if (threadProgress[current] >= PROGRESS_COMPLETE && completed(current)) {
                threadSignal[current] = 100;
                syncTelemetry(current);
                return;
            }
            double ratio = progressRatio(current);
            double base = 100.0D - Math.pow(ratio, 1.45D) * 100.0D;
            double originReach = Math.max(0.15D, 1.0D - ratio * 0.58D);
            double targetReach = ratio * ratio * (3.0D - 2.0D * ratio);
            int originRelays = originRelayCountFor(current);
            int targetRelays = relayPower(current);
            double originBonus = Math.min(70.0D, originRelays * 24.0D) * originReach;
            double targetBonus = Math.min(80.0D, targetRelays * 34.0D) * targetReach;
            int maxDurability = ProbeTier.byLevel(threadProbeTier[current]).durability();
            double antennaScale = 0.35D + Math.max(0, Math.min(maxDurability, threadAntennaDurability[current])) / (double) maxDurability * 0.65D;
            int calculated = Math.max(0, Math.min(100, (int) Math.round((base + originBonus + targetBonus) * antennaScale)));
            calculated = Math.max(0, calculated - SpaceBody.byIndex(current).signalInterferencePercent());
            int relayFloor = 0;
            if (originRelays > 0) {
                relayFloor = Math.max(relayFloor, 28);
            }
            if (targetRelays > 0) {
                relayFloor = Math.max(relayFloor, 42);
            }
            threadSignal[current] = Math.max(calculated, (int) Math.round(relayFloor * antennaScale));
        }

        private void completeCurrentBody() {
            completeBody(body);
            syncLegacyFromBestThread();
        }

        private void beginSurvey(int nextBody, int originX, int originZ, boolean resetTicks) {
            beginSurvey(nextBody, originX, originZ, resetTicks, probeTier, hullDurability, antennaDurability, engineDurability, sensorDurability);
        }

        private void beginSurvey(int nextBody, int originX, int originZ, boolean resetTicks, int tier, int hull, int antenna, int engine, int sensor) {
            int current = clampBody(nextBody);
            activeBodyMask |= 1 << current;
            threadProbeTier[current] = Math.max(1, Math.min(7, tier));
            threadProgress[current] = 0;
            threadProgressRemainderMicro[current] = 0L;
            threadSignal[current] = 10;
            threadX[current] = originX;
            threadY[current] = 1000;
            threadZ[current] = originZ;
            threadOriginX[current] = originX;
            threadOriginZ[current] = originZ;
            if (resetTicks) {
                threadTicks[current] = 0;
            }
            threadLastEvent[current] = 0;
            threadHullDurability[current] = Math.max(0, hull);
            threadAntennaDurability[current] = Math.max(0, antenna);
            threadEngineDurability[current] = Math.max(0, engine);
            threadSensorDurability[current] = Math.max(0, sensor);
            threadReportedProgress[current] = 0;
            threadReportedSignal[current] = threadSignal[current];
            threadReportedX[current] = threadX[current];
            threadReportedY[current] = threadY[current];
            threadReportedZ[current] = threadZ[current];
            threadReportedTicks[current] = threadTicks[current];
            syncTelemetry(current);
            syncLegacyFromThread(current);
        }

        private int nextUncompletedBody() {
            return nextUncompletedBody(probeTier);
        }

        private int nextUncompletedBody(int tier) {
            for (int candidate : AUTO_SURVEY_ORDER) {
                if (!completed(candidate) && !activeAt(candidate) && SpaceBody.byIndex(candidate).canUseProbeTier(tier)) {
                    return candidate;
                }
            }
            return -1;
        }

        private void loadThreadData(CompoundTag entry) {
            activeBodyMask = entry.getInt("active_body_mask");
            loadIntArray(entry, "thread_progress", threadProgress);
            loadLongArray(entry, "thread_progress_remainder_micro", threadProgressRemainderMicro);
            loadIntArray(entry, "thread_signal", threadSignal);
            loadIntArray(entry, "thread_x", threadX);
            loadIntArray(entry, "thread_y", threadY);
            loadIntArray(entry, "thread_z", threadZ);
            loadIntArray(entry, "thread_reported_progress", threadReportedProgress);
            loadIntArray(entry, "thread_reported_signal", threadReportedSignal);
            loadIntArray(entry, "thread_reported_x", threadReportedX);
            loadIntArray(entry, "thread_reported_y", threadReportedY);
            loadIntArray(entry, "thread_reported_z", threadReportedZ);
            loadIntArray(entry, "thread_reported_ticks", threadReportedTicks);
            loadIntArray(entry, "thread_ticks", threadTicks);
            loadIntArray(entry, "thread_probe_tier", threadProbeTier);
            loadIntArray(entry, "thread_origin_x", threadOriginX);
            loadIntArray(entry, "thread_origin_z", threadOriginZ);
            loadIntArray(entry, "thread_last_event", threadLastEvent);
            loadIntArray(entry, "thread_hull", threadHullDurability);
            loadIntArray(entry, "thread_antenna", threadAntennaDurability);
            loadIntArray(entry, "thread_engine", threadEngineDurability);
            loadIntArray(entry, "thread_sensor", threadSensorDurability);
            loadIntArray(entry, "thread_reported_last_event", threadReportedLastEvent);
            loadIntArray(entry, "thread_reported_hull", threadReportedHullDurability);
            loadIntArray(entry, "thread_reported_antenna", threadReportedAntennaDurability);
            loadIntArray(entry, "thread_reported_engine", threadReportedEngineDurability);
            loadIntArray(entry, "thread_reported_sensor", threadReportedSensorDurability);
            activeBodyMask &= (1 << BODY_COUNT) - 1;
            if (activeBodyMask == 0 && active) {
                migrateLegacyThread();
            }
            syncLegacyFromBestThread();
        }

        private void saveThreadData(CompoundTag tag) {
            tag.putInt("active_body_mask", activeBodyMask);
            tag.putIntArray("thread_progress", threadProgress);
            tag.putLongArray("thread_progress_remainder_micro", threadProgressRemainderMicro);
            tag.putIntArray("thread_signal", threadSignal);
            tag.putIntArray("thread_x", threadX);
            tag.putIntArray("thread_y", threadY);
            tag.putIntArray("thread_z", threadZ);
            tag.putIntArray("thread_reported_progress", threadReportedProgress);
            tag.putIntArray("thread_reported_signal", threadReportedSignal);
            tag.putIntArray("thread_reported_x", threadReportedX);
            tag.putIntArray("thread_reported_y", threadReportedY);
            tag.putIntArray("thread_reported_z", threadReportedZ);
            tag.putIntArray("thread_reported_ticks", threadReportedTicks);
            tag.putIntArray("thread_ticks", threadTicks);
            tag.putIntArray("thread_probe_tier", threadProbeTier);
            tag.putIntArray("thread_origin_x", threadOriginX);
            tag.putIntArray("thread_origin_z", threadOriginZ);
            tag.putIntArray("thread_last_event", threadLastEvent);
            tag.putIntArray("thread_hull", threadHullDurability);
            tag.putIntArray("thread_antenna", threadAntennaDurability);
            tag.putIntArray("thread_engine", threadEngineDurability);
            tag.putIntArray("thread_sensor", threadSensorDurability);
            tag.putIntArray("thread_reported_last_event", threadReportedLastEvent);
            tag.putIntArray("thread_reported_hull", threadReportedHullDurability);
            tag.putIntArray("thread_reported_antenna", threadReportedAntennaDurability);
            tag.putIntArray("thread_reported_engine", threadReportedEngineDurability);
            tag.putIntArray("thread_reported_sensor", threadReportedSensorDurability);
        }

        private static void loadIntArray(CompoundTag tag, String key, int[] target) {
            int[] values = tag.getIntArray(key);
            for (int i = 0; i < Math.min(target.length, values.length); i++) {
                target[i] = values[i];
            }
        }

        private static void loadLongArray(CompoundTag tag, String key, long[] target) {
            long[] values = tag.getLongArray(key);
            for (int i = 0; i < Math.min(target.length, values.length); i++) {
                target[i] = values[i];
            }
        }

        private void migrateLegacyThread() {
            int current = clampBody(body);
            activeBodyMask |= 1 << current;
            threadProgress[current] = progress;
            threadProgressRemainderMicro[current] = progressRemainderMicro;
            threadSignal[current] = signal;
            threadX[current] = x;
            threadY[current] = y;
            threadZ[current] = z;
            threadReportedProgress[current] = reportedProgress;
            threadReportedSignal[current] = reportedSignal;
            threadReportedX[current] = reportedX;
            threadReportedY[current] = reportedY;
            threadReportedZ[current] = reportedZ;
            threadReportedTicks[current] = reportedTicks;
            threadTicks[current] = ticks;
            threadProbeTier[current] = Math.max(1, Math.min(7, probeTier));
            threadOriginX[current] = originX;
            threadOriginZ[current] = originZ;
            threadLastEvent[current] = lastEvent;
            threadHullDurability[current] = hullDurability;
            threadAntennaDurability[current] = antennaDurability;
            threadEngineDurability[current] = engineDurability;
            threadSensorDurability[current] = sensorDurability;
            threadReportedLastEvent[current] = reportedLastEvent;
            threadReportedHullDurability[current] = reportedHullDurability;
            threadReportedAntennaDurability[current] = reportedAntennaDurability;
            threadReportedEngineDurability[current] = reportedEngineDurability;
            threadReportedSensorDurability[current] = reportedSensorDurability;
        }

        private void clearThread(int current) {
            activeBodyMask &= ~(1 << current);
            threadProgress[current] = 0;
            threadProgressRemainderMicro[current] = 0L;
            threadSignal[current] = 0;
            threadX[current] = 0;
            threadY[current] = 0;
            threadZ[current] = 0;
            threadReportedProgress[current] = 0;
            threadReportedSignal[current] = 0;
            threadReportedX[current] = 0;
            threadReportedY[current] = 0;
            threadReportedZ[current] = 0;
            threadReportedTicks[current] = 0;
            threadTicks[current] = 0;
            threadProbeTier[current] = 1;
            threadOriginX[current] = 0;
            threadOriginZ[current] = 0;
            threadLastEvent[current] = 0;
            threadHullDurability[current] = 1000;
            threadAntennaDurability[current] = 1000;
            threadEngineDurability[current] = 1000;
            threadSensorDurability[current] = 1000;
            threadReportedLastEvent[current] = 0;
            threadReportedHullDurability[current] = 1000;
            threadReportedAntennaDurability[current] = 1000;
            threadReportedEngineDurability[current] = 1000;
            threadReportedSensorDurability[current] = 1000;
        }

        public int activeThreadCount() {
            return Integer.bitCount(activeBodyMask);
        }

        public int activeBodyMask() {
            return activeBodyMask;
        }

        public int maxActiveThreads() {
            return MAX_ACTIVE_THREADS;
        }

        public boolean activeAt(int body) {
            int current = clampBody(body);
            return (activeBodyMask & (1 << current)) != 0;
        }

        public boolean canLaunchThread(int body) {
            int current = clampBody(body);
            return !completed(current) && !activeAt(current) && activeThreadCount() < MAX_ACTIVE_THREADS;
        }

        public boolean hasThreadCapacity() {
            return activeThreadCount() < MAX_ACTIVE_THREADS;
        }

        public int firstActiveBody() {
            for (int current = 0; current < BODY_COUNT; current++) {
                if (activeAt(current)) {
                    return current;
                }
            }
            return body;
        }

        public int statusForBody(int body) {
            int current = clampBody(body);
            if (!activeAt(current)) {
                return 0;
            }
            if (isCriticalFailure(current)) {
                return 4;
            }
            if (threadSignal[current] <= 0) {
                return 2;
            }
            return 1;
        }

        public int reportedProgressForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedProgress[current] : 0;
        }

        public int progressForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadProgress[current] : 0;
        }

        public int probeTierForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadProbeTier[current] : 1;
        }

        public int reportedSignalForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedSignal[current] : 0;
        }

        public int reportedXForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedX[current] : 0;
        }

        public int reportedYForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedY[current] : 0;
        }

        public int reportedZForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedZ[current] : 0;
        }

        public int reportedTicksForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedTicks[current] : 0;
        }

        public int reportedLastEventForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedLastEvent[current] : 0;
        }

        public int reportedHullDurabilityForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedHullDurability[current] : 0;
        }

        public int reportedAntennaDurabilityForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedAntennaDurability[current] : 0;
        }

        public int reportedEngineDurabilityForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedEngineDurability[current] : 0;
        }

        public int reportedSensorDurabilityForBody(int body) {
            int current = clampBody(body);
            return activeAt(current) ? threadReportedSensorDurability[current] : 0;
        }

        public int reportedPhaseForBody(int body) {
            int current = clampBody(body);
            if (!activeAt(current)) {
                return 0;
            }
            return phaseForBody(current, threadReportedProgress[current]);
        }

        public int routeOriginRelayCountForBody(int body) {
            return originRelayCountFor(body);
        }

        public void advanceMicroForBody(int body, long microAmount) {
            int current = clampBody(body);
            if (!activeAt(current) || isCriticalFailure(current)) {
                return;
            }
            threadTicks[current]++;
            long totalMicro = threadProgressRemainderMicro[current] + Math.max(0L, microAmount);
            int wholeProgress = (int) Math.min(Integer.MAX_VALUE, totalMicro / PROGRESS_MICRO_PER_UNIT);
            threadProgressRemainderMicro[current] = totalMicro % PROGRESS_MICRO_PER_UNIT;
            threadProgress[current] = Math.min(PROGRESS_COMPLETE, threadProgress[current] + wholeProgress);
            if (threadProgress[current] >= PROGRESS_COMPLETE) {
                threadProgress[current] = PROGRESS_COMPLETE;
                threadProgressRemainderMicro[current] = 0L;
            }
            int signalRepair = threadAntennaDurability[current] < 350 ? 0 : 1;
            threadSignal[current] = Math.min(100, threadSignal[current] + signalRepair);
            double ratio = progressRatio(current);
            int targetX = targetXFor(current);
            int targetZ = targetZFor(current);
            threadX[current] = threadOriginX[current] + (int) Math.round((targetX - threadOriginX[current]) * ratio);
            threadY[current] = 1000 + (int) Math.round(2400 * Math.sin(ratio * Math.PI));
            threadZ[current] = threadOriginZ[current] + (int) Math.round((targetZ - threadOriginZ[current]) * ratio);
            recalculateSignal(current);
            if (threadProgress[current] >= PROGRESS_COMPLETE) {
                if (threadSignal[current] > 0) {
                    completeBody(current);
                }
            } else if (threadSignal[current] > 0) {
                syncTelemetry(current);
            }
            syncLegacyFromThread(activeAt(current) ? current : firstActiveBody());
        }

        private void completeBody(int body) {
            int current = clampBody(body);
            threadSignal[current] = 100;
            completedBodies |= 1 << current;
            confirmedTargetX[current] = targetXFor(current);
            confirmedTargetZ[current] = targetZFor(current);
            syncTelemetry(current);
            int tier = threadProbeTier[current];
            int hull = threadHullDurability[current];
            int antenna = threadAntennaDurability[current];
            int engine = threadEngineDurability[current];
            int sensor = threadSensorDurability[current];
            activeBodyMask &= ~(1 << current);
            int nextBody = nextUncompletedBody(tier);
            if (nextBody >= 0) {
                beginSurvey(nextBody, confirmedTargetX[current], confirmedTargetZ[current], false, tier, hull, antenna, engine, sensor);
            } else {
                syncLegacyFromBestThread();
            }
        }

        private int phaseForBody(int body, int value) {
            int current = clampBody(body);
            if (!activeAt(current)) {
                return 0;
            }
            if (isCriticalFailure(current)) {
                return 7;
            }
            if (value >= PROGRESS_COMPLETE) {
                return 6;
            }
            if (value < 1500) {
                return 1;
            }
            if (value < 7000) {
                return switch (current) {
                    case BODY_MARS -> 3;
                    case BODY_MERCURY -> 4;
                    case BODY_VENUS -> 9;
                    case BODY_CERES -> 10;
                    case BODY_VESTA -> 11;
                    case BODY_SATURN -> 12;
                    case BODY_URANUS -> 13;
                    case BODY_NEPTUNE -> 14;
                    case BODY_PLUTO -> 15;
                    default -> 2;
                };
            }
            if (value < 9000) {
                return 5;
            }
            return 8;
        }

        private void syncTelemetry(int body) {
            int current = clampBody(body);
            threadReportedProgress[current] = threadProgress[current];
            threadReportedSignal[current] = threadSignal[current];
            threadReportedX[current] = threadX[current];
            threadReportedY[current] = threadY[current];
            threadReportedZ[current] = threadZ[current];
            threadReportedTicks[current] = threadTicks[current];
            threadReportedLastEvent[current] = threadLastEvent[current];
            threadReportedHullDurability[current] = threadHullDurability[current];
            threadReportedAntennaDurability[current] = threadAntennaDurability[current];
            threadReportedEngineDurability[current] = threadEngineDurability[current];
            threadReportedSensorDurability[current] = threadSensorDurability[current];
        }

        private void syncLegacyFromBestThread() {
            syncLegacyFromThread(firstActiveBody());
        }

        private void syncLegacyFromThread(int body) {
            int current = clampBody(body);
            this.active = activeAt(current);
            this.body = current;
            this.progress = active ? threadProgress[current] : 0;
            this.progressRemainderMicro = active ? threadProgressRemainderMicro[current] : 0L;
            this.signal = active ? threadSignal[current] : 0;
            this.x = active ? threadX[current] : 0;
            this.y = active ? threadY[current] : 0;
            this.z = active ? threadZ[current] : 0;
            this.reportedProgress = active ? threadReportedProgress[current] : 0;
            this.reportedSignal = active ? threadReportedSignal[current] : 0;
            this.reportedX = active ? threadReportedX[current] : 0;
            this.reportedY = active ? threadReportedY[current] : 0;
            this.reportedZ = active ? threadReportedZ[current] : 0;
            this.reportedTicks = active ? threadReportedTicks[current] : 0;
            this.ticks = active ? threadTicks[current] : 0;
            this.probeTier = active ? threadProbeTier[current] : 1;
            this.originX = active ? threadOriginX[current] : 0;
            this.originZ = active ? threadOriginZ[current] : 0;
            this.lastEvent = active ? threadLastEvent[current] : 0;
            this.hullDurability = active ? threadHullDurability[current] : 0;
            this.antennaDurability = active ? threadAntennaDurability[current] : 0;
            this.engineDurability = active ? threadEngineDurability[current] : 0;
            this.sensorDurability = active ? threadSensorDurability[current] : 0;
            this.reportedLastEvent = active ? threadReportedLastEvent[current] : 0;
            this.reportedHullDurability = active ? threadReportedHullDurability[current] : 0;
            this.reportedAntennaDurability = active ? threadReportedAntennaDurability[current] : 0;
            this.reportedEngineDurability = active ? threadReportedEngineDurability[current] : 0;
            this.reportedSensorDurability = active ? threadReportedSensorDurability[current] : 0;
        }

        private static int clampBody(int body) {
            return Math.max(0, Math.min(BODY_COUNT - 1, body));
        }

        private static int targetXFor(int body) {
            return switch (Math.max(0, Math.min(BODY_COUNT - 1, body))) {
                case BODY_MARS -> SPACE_SCALE_BLOCKS * 3;
                case BODY_MERCURY -> SPACE_SCALE_BLOCKS * 5;
                case BODY_VENUS -> -SPACE_SCALE_BLOCKS * 4;
                case BODY_CERES -> SPACE_SCALE_BLOCKS * 7;
                case BODY_VESTA -> -SPACE_SCALE_BLOCKS * 8;
                case BODY_SATURN -> SPACE_SCALE_BLOCKS * 10 + SPACE_SCALE_BLOCKS / 2;
                case BODY_URANUS -> -SPACE_SCALE_BLOCKS * 12 - SPACE_SCALE_BLOCKS / 2;
                case BODY_NEPTUNE -> SPACE_SCALE_BLOCKS * 14;
                case BODY_PLUTO -> -SPACE_SCALE_BLOCKS * 16;
                default -> SPACE_SCALE_BLOCKS;
            };
        }

        private static int targetZFor(int body) {
            return switch (Math.max(0, Math.min(BODY_COUNT - 1, body))) {
                case BODY_MARS -> MARS_DISTANCE_BLOCKS;
                case BODY_MERCURY -> MERCURY_DISTANCE_BLOCKS;
                case BODY_VENUS -> VENUS_DISTANCE_BLOCKS;
                case BODY_CERES -> CERES_DISTANCE_BLOCKS;
                case BODY_VESTA -> VESTA_DISTANCE_BLOCKS;
                case BODY_SATURN -> SATURN_DISTANCE_BLOCKS;
                case BODY_URANUS -> URANUS_DISTANCE_BLOCKS;
                case BODY_NEPTUNE -> NEPTUNE_DISTANCE_BLOCKS;
                case BODY_PLUTO -> PLUTO_DISTANCE_BLOCKS;
                default -> MOON_DISTANCE_BLOCKS;
            };
        }

        public static long progressMicroPerTick(int body) {
            return progressMicroPerTick(body, 1);
        }

        public static long progressMicroPerTick(int body, int probeTier) {
            long routeTicks = SpaceflightMath.travelTicks(SpaceBody.byIndex(body).distanceKm(), ProbeTier.byLevel(probeTier).speedKmPerSecond());
            return Math.max(1L, TOTAL_PROGRESS_MICRO / routeTicks);
        }

        private double progressRatio() {
            double microProgress = progress + progressRemainderMicro / (double) PROGRESS_MICRO_PER_UNIT;
            return Math.max(0.0D, Math.min(1.0D, microProgress / PROGRESS_COMPLETE));
        }

        private double progressRatio(int body) {
            int current = clampBody(body);
            double microProgress = threadProgress[current] + threadProgressRemainderMicro[current] / (double) PROGRESS_MICRO_PER_UNIT;
            return Math.max(0.0D, Math.min(1.0D, microProgress / PROGRESS_COMPLETE));
        }

        private void syncTelemetry() {
            reportedProgress = progress;
            reportedSignal = signal;
            reportedX = x;
            reportedY = y;
            reportedZ = z;
            reportedTicks = ticks;
            reportedLastEvent = lastEvent;
            reportedHullDurability = hullDurability;
            reportedAntennaDurability = antennaDurability;
            reportedEngineDurability = engineDurability;
            reportedSensorDurability = sensorDurability;
        }
    }
}
