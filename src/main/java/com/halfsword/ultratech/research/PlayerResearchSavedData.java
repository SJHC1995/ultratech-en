package com.halfsword.ultratech.research;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.Level;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PlayerResearchSavedData extends SavedData {
    private static final String DATA_NAME = "ultratech_player_research";
    public static final int DATA_VERSION = 6;
    private final Map<UUID, PlayerResearch> players = new HashMap<>();

    public static PlayerResearchSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerResearchSavedData::load, PlayerResearchSavedData::new, DATA_NAME);
    }

    public static String machineRequestSource(String machineId, Level level, BlockPos pos) {
        String dimensionId = level == null ? "unbound" : level.dimension().location().toString();
        long position = pos == null ? 0L : pos.asLong();
        return machineId + ":" + dimensionId + ":" + position;
    }

    public static PlayerResearchSavedData load(CompoundTag tag) {
        PlayerResearchSavedData data = new PlayerResearchSavedData();
        int dataVersion = tag.contains("data_version", Tag.TAG_INT) ? tag.getInt("data_version") : 0;
        ListTag list = tag.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("uuid")) {
                continue;
            }
            UUID uuid = entry.getUUID("uuid");
            PlayerResearch research = new PlayerResearch();
            research.unlockedStage = Math.max(0, Math.min(30, intValue(entry, "unlocked_stage", "unlockedStage")));
            research.spaceSuitTier = clampTier(intValue(entry, "space_suit_tier", "spaceSuitTier", 1), 9);
            research.computeStored = parseBigInteger(stringValue(entry, "compute_stored", "computeStored"));
            research.computeCapacity = parseBigInteger(stringValue(entry, "compute_capacity", "computeCapacity"));
            research.pendingComputeRequest = parseBigInteger(stringValue(entry, "pending_compute_request", "pendingComputeRequest"));
            research.lastComputeDemand = parseBigInteger(stringValue(entry, "last_compute_demand", "lastComputeDemand"));
            research.broadcastComputeRequest = parseBigInteger(stringValue(entry, "broadcast_compute_request", "broadcastComputeRequest"));
            research.lastComputeProvided = parseBigInteger(stringValue(entry, "last_compute_provided", "lastComputeProvided"));
            research.minimumComputeRequirement = parseBigInteger(stringValue(entry,
                    "minimum_compute_requirement", "minimumComputeRequirement"));
            if (dataVersion >= 5) {
                research.activeResearchRequestUuid = stringValue(entry,
                        "active_research_request_uuid", "activeResearchRequestUuid");
                research.activeResearchRequestSourceId = stringValue(entry,
                        "active_research_request_source_id", "activeResearchRequestSourceId");
                research.activeResearchComputeRequest = parseBigInteger(stringValue(entry,
                        "active_research_compute_request", "activeResearchComputeRequest"));
                ListTag blacklistedResearchList = listValue(entry,
                        "blacklisted_research_request_uuids", "blacklistedResearchRequestUuids");
                for (int blacklistedIndex = 0; blacklistedIndex < blacklistedResearchList.size(); blacklistedIndex++) {
                    research.blacklistedResearchRequestUuids.add(blacklistedResearchList.getString(blacklistedIndex));
                }
            }
            if (dataVersion >= DATA_VERSION) {
                ListTag machineRequestList = entry.getList("machine_compute_requests", Tag.TAG_COMPOUND);
                for (int requestIndex = 0; requestIndex < machineRequestList.size(); requestIndex++) {
                    CompoundTag requestTag = machineRequestList.getCompound(requestIndex);
                    String sourceId = stringValue(requestTag, "source_id", "sourceId");
                    String requestUuid = stringValue(requestTag, "request_uuid", "requestUuid");
                    if (sourceId.isBlank() || requestUuid.isBlank()) {
                        continue;
                    }
                    research.machineComputeRequests.put(sourceId,
                            new PlayerResearch.MachineComputeRequest(requestUuid,
                                    parseBigInteger(stringValue(requestTag, "amount", "computeAmount"))));
                }
                ListTag blacklistedMachineList = listValue(entry,
                        "blacklisted_compute_request_uuids", "blacklistedComputeRequestUuids");
                for (int blacklistedIndex = 0; blacklistedIndex < blacklistedMachineList.size(); blacklistedIndex++) {
                    research.blacklistedComputeRequestUuids.add(blacklistedMachineList.getString(blacklistedIndex));
                }
            }
            research.computeRequestWindowTicks = Math.max(0, Math.min(PlayerResearch.COMPUTE_REQUEST_WINDOW_TICKS,
                    intValue(entry, "compute_request_window_ticks", "computeRequestWindowTicks")));
            research.lastComputeRequestWindowGameTime = longValue(entry,
                    "last_compute_request_window_game_time", "lastComputeRequestWindowGameTime");
            if (research.computeCapacity.signum() <= 0) {
                research.computeCapacity = PlayerResearch.DEFAULT_COMPUTE_CAPACITY;
            }
            ListTag knowledgeList = listValue(entry, "known_knowledge", "knowledge");
            for (int knowledgeIndex = 0; knowledgeIndex < knowledgeList.size(); knowledgeIndex++) {
                research.knownKnowledge.add(knowledgeList.getString(knowledgeIndex));
            }
            ListTag blueprintList = listValue(entry, "researched_blueprints", "blueprints");
            for (int blueprintIndex = 0; blueprintIndex < blueprintList.size(); blueprintIndex++) {
                research.researchedBlueprints.add(blueprintList.getString(blueprintIndex));
            }
            migrateLegacyResearch(research, dataVersion);
            data.players.put(uuid, research);
        }
        return data;
    }

    public PlayerResearch getOrCreate(UUID uuid) {
        return players.computeIfAbsent(uuid, ignored -> new PlayerResearch());
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("data_version", DATA_VERSION);
        ListTag list = new ListTag();
        for (Map.Entry<UUID, PlayerResearch> entry : players.entrySet()) {
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID("uuid", entry.getKey());
            playerTag.putInt("unlocked_stage", entry.getValue().unlockedStage);
            playerTag.putInt("space_suit_tier", entry.getValue().spaceSuitTier);
            playerTag.putString("compute_stored", entry.getValue().computeStored.toString());
            playerTag.putString("compute_capacity", entry.getValue().computeCapacity.toString());
            playerTag.putString("pending_compute_request", entry.getValue().pendingComputeRequest.toString());
            playerTag.putString("last_compute_demand", entry.getValue().lastComputeDemand.toString());
            playerTag.putString("broadcast_compute_request", entry.getValue().broadcastComputeRequest.toString());
            playerTag.putString("last_compute_provided", entry.getValue().lastComputeProvided.toString());
            playerTag.putString("minimum_compute_requirement", entry.getValue().minimumComputeRequirement.toString());
            playerTag.putString("active_research_request_uuid", entry.getValue().activeResearchRequestUuid);
            playerTag.putString("active_research_request_source_id", entry.getValue().activeResearchRequestSourceId);
            playerTag.putString("active_research_compute_request", entry.getValue().activeResearchComputeRequest.toString());
            playerTag.putInt("compute_request_window_ticks", entry.getValue().computeRequestWindowTicks);
            playerTag.putLong("last_compute_request_window_game_time", entry.getValue().lastComputeRequestWindowGameTime);
            ListTag knowledgeList = new ListTag();
            for (String knowledge : entry.getValue().knownKnowledge) {
                knowledgeList.add(net.minecraft.nbt.StringTag.valueOf(knowledge));
            }
            playerTag.put("known_knowledge", knowledgeList);
            ListTag blueprintList = new ListTag();
            for (String blueprint : entry.getValue().researchedBlueprints) {
                blueprintList.add(net.minecraft.nbt.StringTag.valueOf(blueprint));
            }
            playerTag.put("researched_blueprints", blueprintList);
            ListTag blacklistedResearchList = new ListTag();
            for (String requestUuid : entry.getValue().blacklistedResearchRequestUuids) {
                blacklistedResearchList.add(net.minecraft.nbt.StringTag.valueOf(requestUuid));
            }
            playerTag.put("blacklisted_research_request_uuids", blacklistedResearchList);
            ListTag machineRequestList = new ListTag();
            for (Map.Entry<String, PlayerResearch.MachineComputeRequest> requestEntry : entry.getValue().machineComputeRequests.entrySet()) {
                CompoundTag requestTag = new CompoundTag();
                requestTag.putString("source_id", requestEntry.getKey());
                requestTag.putString("request_uuid", requestEntry.getValue().requestUuid);
                requestTag.putString("amount", requestEntry.getValue().amount.toString());
                machineRequestList.add(requestTag);
            }
            playerTag.put("machine_compute_requests", machineRequestList);
            ListTag blacklistedMachineList = new ListTag();
            for (String requestUuid : entry.getValue().blacklistedComputeRequestUuids) {
                blacklistedMachineList.add(net.minecraft.nbt.StringTag.valueOf(requestUuid));
            }
            playerTag.put("blacklisted_compute_request_uuids", blacklistedMachineList);
            list.add(playerTag);
        }
        tag.put("players", list);
        return tag;
    }

    private static BigInteger parseBigInteger(String value) {
        try {
            return new BigInteger(value == null || value.isBlank() ? "0" : value);
        } catch (NumberFormatException ignored) {
            return BigInteger.ZERO;
        }
    }

    private static int intValue(CompoundTag tag, String current, String legacy) {
        return intValue(tag, current, legacy, 0);
    }

    private static int intValue(CompoundTag tag, String current, String legacy, int fallback) {
        if (tag.contains(current, Tag.TAG_INT)) {
            return tag.getInt(current);
        }
        return tag.contains(legacy, Tag.TAG_INT) ? tag.getInt(legacy) : fallback;
    }

    private static long longValue(CompoundTag tag, String current, String legacy) {
        if (tag.contains(current, Tag.TAG_LONG)) {
            return tag.getLong(current);
        }
        return tag.contains(legacy, Tag.TAG_LONG) ? tag.getLong(legacy) : Long.MIN_VALUE;
    }

    private static String stringValue(CompoundTag tag, String current, String legacy) {
        if (tag.contains(current, Tag.TAG_STRING)) {
            return tag.getString(current);
        }
        return tag.contains(legacy, Tag.TAG_STRING) ? tag.getString(legacy) : "0";
    }

    private static ListTag listValue(CompoundTag tag, String current, String legacy) {
        if (tag.contains(current, Tag.TAG_LIST)) {
            return tag.getList(current, Tag.TAG_STRING);
        }
        return tag.getList(legacy, Tag.TAG_STRING);
    }

    private static void migrateLegacyResearch(PlayerResearch research, int dataVersion) {
        if (dataVersion >= DATA_VERSION) {
            return;
        }
        if (dataVersion < 6) {
            // Pre-v6 machine demand was one anonymous aggregate. It has no
            // request UUID or owning machine, so retaining it would create a
            // permanent ghost demand after the per-request migration.
            research.pendingComputeRequest = BigInteger.ZERO;
            research.lastComputeDemand = BigInteger.ZERO;
            research.broadcastComputeRequest = BigInteger.ZERO;
        }
        if (research.computeCapacity.signum() <= 0) {
            research.computeCapacity = PlayerResearch.DEFAULT_COMPUTE_CAPACITY;
        }
        research.computeStored = research.computeStored.min(research.computeCapacity).max(BigInteger.ZERO);
    }

    private static int clampTier(int tier, int max) {
        return Math.max(1, Math.min(max, tier));
    }

    public static class PlayerResearch {
        private static final BigInteger DEFAULT_COMPUTE_CAPACITY = BigInteger.valueOf(1_000L);
        public static final int COMPUTE_REQUEST_WINDOW_TICKS = 10;
        private int unlockedStage;
        private int spaceSuitTier = 1;
        private BigInteger computeStored = BigInteger.ZERO;
        private BigInteger computeCapacity = DEFAULT_COMPUTE_CAPACITY;
        private BigInteger pendingComputeRequest = BigInteger.ZERO;
        private BigInteger lastComputeDemand = BigInteger.ZERO;
        private BigInteger broadcastComputeRequest = BigInteger.ZERO;
        private BigInteger lastComputeProvided = BigInteger.ZERO;
        private BigInteger minimumComputeRequirement = BigInteger.ZERO;
        private String activeResearchRequestUuid = "";
        private String activeResearchRequestSourceId = "";
        private BigInteger activeResearchComputeRequest = BigInteger.ZERO;
        private int computeRequestWindowTicks;
        private long lastComputeRequestWindowGameTime = Long.MIN_VALUE;
        private final Set<String> knownKnowledge = new HashSet<>();
        private final Set<String> researchedBlueprints = new HashSet<>();
        private final Set<String> blacklistedResearchRequestUuids = new HashSet<>();
        private final Map<String, MachineComputeRequest> machineComputeRequests = new HashMap<>();
        private final Set<String> blacklistedComputeRequestUuids = new HashSet<>();

        public int unlockedStage() {
            return unlockedStage;
        }

        public void setUnlockedStage(int unlockedStage) {
            this.unlockedStage = Math.max(0, Math.min(30, unlockedStage));
        }

        public int spaceSuitTier() {
            return spaceSuitTier;
        }

        public void setSpaceSuitTier(int tier) {
            spaceSuitTier = clampTier(tier, 9);
        }

        public BigInteger spaceSuitUpgradeCost() {
            return upgradeCost(spaceSuitTier, BigInteger.valueOf(8_000L));
        }

        public boolean upgradeSpaceSuitTier() {
            if (spaceSuitTier >= 9 || !consumeNetworkCompute(spaceSuitUpgradeCost())) {
                return false;
            }
            spaceSuitTier++;
            return true;
        }

        private static BigInteger upgradeCost(int currentTier, BigInteger base) {
            int next = Math.max(2, currentTier + 1);
            return base.multiply(BigInteger.valueOf(next)).multiply(BigInteger.valueOf(next)).multiply(BigInteger.valueOf(next));
        }

        public BigInteger computeStored() {
            return computeStored;
        }

        public void setComputeStored(BigInteger computeStored) {
            BigInteger value = computeStored == null || computeStored.signum() < 0 ? BigInteger.ZERO : computeStored;
            this.computeStored = value.min(computeCapacity);
        }

        public BigInteger computeCapacity() {
            return computeCapacity;
        }

        public void setComputeCapacity(BigInteger computeCapacity) {
            this.computeCapacity = computeCapacity == null || computeCapacity.signum() <= 0 ? DEFAULT_COMPUTE_CAPACITY : computeCapacity;
            if (computeStored.compareTo(this.computeCapacity) > 0) {
                computeStored = this.computeCapacity;
            }
        }

        public BigInteger addNetworkCompute(BigInteger amount) {
            if (amount == null || amount.signum() <= 0) {
                return BigInteger.ZERO;
            }
            BigInteger accepted = amount.min(computeCapacity.subtract(computeStored).max(BigInteger.ZERO));
            computeStored = computeStored.add(accepted);
            return accepted;
        }

        public BigInteger writeNetworkCompute(BigInteger amount) {
            if (amount == null || amount.signum() <= 0) {
                return BigInteger.ZERO;
            }
            BigInteger accepted = amount.min(computeCapacity.subtract(computeStored).max(BigInteger.ZERO));
            computeStored = computeStored.add(accepted);
            return accepted;
        }

        public boolean consumeNetworkCompute(BigInteger amount) {
            if (amount == null || amount.signum() <= 0) {
                return true;
            }
            if (computeStored.compareTo(amount) < 0) {
                return false;
            }
            computeStored = computeStored.subtract(amount);
            return true;
        }

        public BigInteger consumeNetworkComputeUpTo(BigInteger amount) {
            if (amount == null || amount.signum() <= 0 || computeStored.signum() <= 0) {
                return BigInteger.ZERO;
            }
            BigInteger consumed = amount.min(computeStored);
            computeStored = computeStored.subtract(consumed);
            return consumed;
        }

        /**
         * Queues one machine-owned demand contribution. The source keeps its
         * UUID until the broadcast accepts it, the owner explicitly restarts
         * it, or the request is cleared. A blacklisted UUID cannot re-enter
         * the broadcast merely because the same machine ticks again.
         */
        public void requestNetworkCompute(String sourceId, BigInteger amount) {
            if (sourceId == null || sourceId.isBlank() || amount == null || amount.signum() <= 0) {
                return;
            }
            MachineComputeRequest request = machineComputeRequests.get(sourceId);
            if (request == null || request.requestUuid.isBlank()) {
                machineComputeRequests.put(sourceId, new MachineComputeRequest(newRequestUuid(), amount));
                return;
            }
            if (!blacklistedComputeRequestUuids.contains(request.requestUuid)) {
                request.amount = request.amount.add(amount);
            }
        }

        /**
         * Replaces a machine-owned request with its current missing amount
         * while retaining its UUID. Callers that validate every tick or while
         * drawing a menu must use this instead of accumulating a new demand
         * contribution on each validation pass.
         */
        public void refreshNetworkComputeRequest(String sourceId, BigInteger amount) {
            if (sourceId == null || sourceId.isBlank()) {
                return;
            }
            if (amount == null || amount.signum() <= 0) {
                clearNetworkComputeRequest(sourceId);
                return;
            }
            MachineComputeRequest request = machineComputeRequests.get(sourceId);
            if (request == null || request.requestUuid.isBlank()) {
                machineComputeRequests.put(sourceId, new MachineComputeRequest(newRequestUuid(), amount));
                return;
            }
            if (!blacklistedComputeRequestUuids.contains(request.requestUuid)) {
                request.amount = amount;
            }
        }

        /**
         * Starts a new logical machine request. Use this only for an explicit
         * player retry or a fresh job; it intentionally does not pardon the
         * previous UUID from the blacklist.
         */
        public void restartNetworkComputeRequest(String sourceId, BigInteger amount) {
            if (sourceId == null || sourceId.isBlank()) {
                return;
            }
            machineComputeRequests.put(sourceId,
                    new MachineComputeRequest(newRequestUuid(), normalizePositive(amount)));
        }

        public void clearNetworkComputeRequest(String sourceId) {
            if (sourceId != null && !sourceId.isBlank()) {
                machineComputeRequests.remove(sourceId);
            }
        }

        public boolean isNetworkComputeRequestBlacklisted(String sourceId) {
            MachineComputeRequest request = sourceId == null ? null : machineComputeRequests.get(sourceId);
            return request != null && blacklistedComputeRequestUuids.contains(request.requestUuid);
        }

        public BigInteger pendingComputeRequest() {
            return pendingComputeRequest;
        }

        public BigInteger lastComputeDemand() {
            return lastComputeDemand;
        }

        public BigInteger broadcastComputeRequest() {
            return broadcastComputeRequest;
        }

        public BigInteger visibleComputeDemand() {
            return lastComputeDemand;
        }

        public BigInteger visibleBroadcastComputeRequest() {
            // The executable broadcast includes 20% processor redundancy.
            // The UI must show the player's original request, not that
            // internal reservation, and keep it visible after one write.
            return lastComputeDemand;
        }

        public BigInteger activeComputeRequest() {
            return broadcastComputeRequest;
        }

        public BigInteger lastComputeProvided() {
            return lastComputeProvided;
        }

        public BigInteger minimumComputeRequirement() {
            return minimumComputeRequirement;
        }

        public void setMinimumComputeRequirement(BigInteger amount) {
            minimumComputeRequirement = amount == null || amount.signum() <= 0
                    ? BigInteger.ZERO : amount;
        }

        public void startResearchComputeRequest(String researchId, BigInteger amount) {
            if (researchId == null || researchId.isBlank()) {
                return;
            }
            activeResearchRequestUuid = newRequestUuid();
            activeResearchRequestSourceId = researchId;
            activeResearchComputeRequest = normalizePositive(amount);
        }

        public void refreshResearchComputeRequest(String researchId, BigInteger amount) {
            if (researchId == null || researchId.isBlank()) {
                return;
            }
            if (!researchId.equals(activeResearchRequestSourceId) || activeResearchRequestUuid.isBlank()) {
                startResearchComputeRequest(researchId, amount);
                return;
            }
            if (!isResearchRequestBlacklisted(researchId)) {
                activeResearchComputeRequest = normalizePositive(amount);
            }
        }

        public void clearResearchComputeRequest(String researchId) {
            if (researchId == null || researchId.isBlank() || researchId.equals(activeResearchRequestSourceId)) {
                activeResearchRequestUuid = "";
                activeResearchRequestSourceId = "";
                activeResearchComputeRequest = BigInteger.ZERO;
            }
        }

        public boolean isResearchRequestBlacklisted(String researchId) {
            return researchId != null && !researchId.isBlank()
                    && researchId.equals(activeResearchRequestSourceId)
                    && !activeResearchRequestUuid.isBlank()
                    && blacklistedResearchRequestUuids.contains(activeResearchRequestUuid);
        }

        public boolean rejectActiveResearchRequest() {
            return !activeResearchRequestUuid.isBlank()
                    && activeResearchComputeRequest.signum() > 0
                    && blacklistedResearchRequestUuids.add(activeResearchRequestUuid);
        }

        public void broadcastPendingComputeRequests(long gameTime, BigInteger processorQuota) {
            if (pendingComputeRequest.signum() <= 0
                    && activeResearchComputeRequest.signum() <= 0
                    && machineComputeRequests.isEmpty()) {
                computeRequestWindowTicks = 0;
                lastComputeDemand = BigInteger.ZERO;
                broadcastComputeRequest = BigInteger.ZERO;
                lastComputeProvided = BigInteger.ZERO;
                return;
            }
            if (lastComputeRequestWindowGameTime == gameTime) {
                return;
            }
            lastComputeRequestWindowGameTime = gameTime;
            computeRequestWindowTicks++;
            if (computeRequestWindowTicks >= COMPUTE_REQUEST_WINDOW_TICKS) {
                publishPendingComputeRequests(normalizePositive(processorQuota));
            }
        }

        private void publishPendingComputeRequests(BigInteger processorQuota) {
            boolean researchBlacklisted = isResearchRequestBlacklisted(activeResearchRequestSourceId);
            BigInteger acceptedDemand = pendingComputeRequest;
            if (!researchBlacklisted && activeResearchComputeRequest.signum() > 0
                    && fitsWithinProcessorQuota(acceptedDemand.add(activeResearchComputeRequest), processorQuota)) {
                acceptedDemand = acceptedDemand.add(activeResearchComputeRequest);
            } else if (!researchBlacklisted && activeResearchComputeRequest.signum() > 0
                    && processorQuota.signum() > 0) {
                rejectActiveResearchRequest();
            }

            Set<String> acceptedMachineSources = new HashSet<>();
            for (String sourceId : machineComputeRequests.keySet().stream().sorted().toList()) {
                MachineComputeRequest request = machineComputeRequests.get(sourceId);
                if (request == null || request.amount.signum() <= 0
                        || blacklistedComputeRequestUuids.contains(request.requestUuid)) {
                    continue;
                }
                BigInteger candidateDemand = acceptedDemand.add(request.amount);
                if (fitsWithinProcessorQuota(candidateDemand, processorQuota)) {
                    acceptedDemand = candidateDemand;
                    acceptedMachineSources.add(sourceId);
                } else if (processorQuota.signum() > 0) {
                    blacklistedComputeRequestUuids.add(request.requestUuid);
                }
            }

            lastComputeDemand = acceptedDemand;
            BigInteger amplifiedDemand = withComputeRedundancy(acceptedDemand);
            broadcastComputeRequest = processorQuota.signum() > 0
                    && amplifiedDemand.compareTo(processorQuota) <= 0 ? amplifiedDemand : BigInteger.ZERO;
            if (broadcastComputeRequest.signum() > 0) {
                pendingComputeRequest = BigInteger.ZERO;
                acceptedMachineSources.forEach(machineComputeRequests::remove);
            }
            computeRequestWindowTicks = 0;
        }

        public void completeActiveComputeRequest() {
            broadcastComputeRequest = BigInteger.ZERO;
        }

        public void reportComputeProvided(BigInteger amount) {
            lastComputeProvided = amount == null || amount.signum() < 0 ? BigInteger.ZERO : amount;
        }

        public void clearComputeRequests() {
            pendingComputeRequest = BigInteger.ZERO;
            lastComputeDemand = BigInteger.ZERO;
            broadcastComputeRequest = BigInteger.ZERO;
            lastComputeProvided = BigInteger.ZERO;
            minimumComputeRequirement = BigInteger.ZERO;
            activeResearchRequestUuid = "";
            activeResearchRequestSourceId = "";
            activeResearchComputeRequest = BigInteger.ZERO;
            blacklistedResearchRequestUuids.clear();
            machineComputeRequests.clear();
            blacklistedComputeRequestUuids.clear();
            computeRequestWindowTicks = 0;
            lastComputeRequestWindowGameTime = Long.MIN_VALUE;
        }

        private static BigInteger normalizePositive(BigInteger value) {
            return value == null || value.signum() <= 0 ? BigInteger.ZERO : value;
        }

        private static String newRequestUuid() {
            return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        }

        private static boolean fitsWithinProcessorQuota(BigInteger demand, BigInteger processorQuota) {
            return processorQuota.signum() > 0
                    && withComputeRedundancy(demand).compareTo(processorQuota) <= 0;
        }

        public static BigInteger withComputeRedundancy(BigInteger demand) {
            if (demand == null || demand.signum() <= 0) {
                return BigInteger.ZERO;
            }
            return demand.multiply(BigInteger.valueOf(120L)).add(BigInteger.valueOf(99L)).divide(BigInteger.valueOf(100L));
        }

        public boolean knows(String knowledgeId) {
            return knownKnowledge.contains(knowledgeId);
        }

        public boolean unlockKnowledge(String knowledgeId) {
            return knownKnowledge.add(knowledgeId);
        }

        public int knownKnowledgeCountForStage(int stage) {
            String prefix = "stage_" + stage + ":";
            int count = 0;
            for (String knowledge : knownKnowledge) {
                if (knowledge.startsWith(prefix)) {
                    count++;
                }
            }
            return count;
        }

        public int knownKnowledgeCount() {
            return knownKnowledge.size();
        }

        public void clearKnowledge() {
            knownKnowledge.clear();
        }

        private static final class MachineComputeRequest {
            private final String requestUuid;
            private BigInteger amount;

            private MachineComputeRequest(String requestUuid, BigInteger amount) {
                this.requestUuid = requestUuid;
                this.amount = normalizePositive(amount);
            }
        }

        public boolean hasResearchedBlueprint(String researchId) {
            return researchedBlueprints.contains(researchId);
        }

        public boolean unlockBlueprint(String researchId) {
            return researchId != null && !researchId.isBlank() && researchedBlueprints.add(researchId);
        }

        public Set<String> researchedBlueprints() {
            return Set.copyOf(researchedBlueprints);
        }

        public void clearResearchedBlueprints() {
            researchedBlueprints.clear();
        }

        public void unlockAllBlueprints(Iterable<String> researchIds) {
            for (String researchId : researchIds) {
                unlockBlueprint(researchId);
            }
        }
    }
}
