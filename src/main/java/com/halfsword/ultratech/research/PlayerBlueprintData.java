package com.halfsword.ultratech.research;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerBlueprintData extends SavedData {
    private static final String DATA_NAME = "ultratech_player_blueprints";
    public static final int DATA_VERSION = 2;
    private final Map<UUID, BlueprintProgress> players = new HashMap<>();

    public static PlayerBlueprintData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerBlueprintData::load, PlayerBlueprintData::new, DATA_NAME);
    }

    public static PlayerBlueprintData load(CompoundTag tag) {
        PlayerBlueprintData data = new PlayerBlueprintData();
        int dataVersion = tag.contains("data_version", Tag.TAG_INT) ? tag.getInt("data_version") : 0;
        ListTag players = tag.getList("players", Tag.TAG_COMPOUND);
        for (int index = 0; index < players.size(); index++) {
            CompoundTag entry = players.getCompound(index);
            if (!entry.hasUUID("uuid")) continue;
            BlueprintProgress progress = new BlueprintProgress();
            progress.activeBlueprintId = stringValue(entry, "active_blueprint", "activeBlueprint");
            progress.progress = Math.max(0, Math.min(100, intValue(entry, "progress", "researchProgress")));
            progress.remainingTicks = Math.max(0, intValue(entry, "remaining_ticks", "remainingTicks"));
            progress.cachedItems = stringValue(entry, "cached_items", "cachedItems");
            progress.cachedFluids = stringValue(entry, "cached_fluids", "cachedFluids");
            ListTag completed = entry.contains("completed", Tag.TAG_LIST)
                    ? entry.getList("completed", Tag.TAG_STRING)
                    : entry.getList("completed_blueprints", Tag.TAG_STRING);
            for (int completedIndex = 0; completedIndex < completed.size(); completedIndex++) {
                progress.completed.add(completed.getString(completedIndex));
            }
            migrateLegacyProgress(progress, dataVersion);
            data.players.put(entry.getUUID("uuid"), progress);
        }
        return data;
    }

    public BlueprintProgress getOrCreate(UUID playerId) {
        return players.computeIfAbsent(playerId, ignored -> new BlueprintProgress());
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("data_version", DATA_VERSION);
        ListTag playersTag = new ListTag();
        for (Map.Entry<UUID, BlueprintProgress> entry : players.entrySet()) {
            CompoundTag player = new CompoundTag();
            player.putUUID("uuid", entry.getKey());
            player.putString("active_blueprint", entry.getValue().activeBlueprintId);
            player.putInt("progress", entry.getValue().progress);
            player.putInt("remaining_ticks", entry.getValue().remainingTicks);
            player.putString("cached_items", entry.getValue().cachedItems);
            player.putString("cached_fluids", entry.getValue().cachedFluids);
            ListTag completed = new ListTag();
            entry.getValue().completed.forEach(id -> completed.add(StringTag.valueOf(id)));
            player.put("completed", completed);
            playersTag.add(player);
        }
        tag.put("players", playersTag);
        return tag;
    }

    public static final class BlueprintProgress {
        private final Set<String> completed = new HashSet<>();
        private String activeBlueprintId = "";
        private int progress;
        private int remainingTicks;
        private String cachedItems = "";
        private String cachedFluids = "";

        public boolean completed(String id) { return completed.contains(id); }
        public Set<String> completedBlueprints() { return Set.copyOf(completed); }
        public boolean hasActiveResearch() { return !activeBlueprintId.isBlank(); }
        public String activeBlueprintId() { return activeBlueprintId; }
        public int progress() { return progress; }
        public int remainingTicks() { return remainingTicks; }
        public String cachedItems() { return cachedItems; }
        public String cachedFluids() { return cachedFluids; }

        public void start(String id, int ticks, String items, String fluids) {
            activeBlueprintId = id;
            progress = 0;
            remainingTicks = Math.max(1, ticks);
            cachedItems = items;
            cachedFluids = fluids;
        }

        public void advance(int totalTicks) {
            remainingTicks = Math.max(0, remainingTicks - 1);
            progress = Math.max(0, Math.min(100, (int) ((long) (Math.max(0, totalTicks - remainingTicks)) * 100L / Math.max(1, totalTicks))));
        }

        public void complete() {
            if (!activeBlueprintId.isBlank()) completed.add(activeBlueprintId);
            clearActive();
        }

        public String fail() {
            String failedId = activeBlueprintId;
            clearActive();
            return failedId;
        }

        private void clearActive() {
            activeBlueprintId = "";
            progress = 0;
            remainingTicks = 0;
            cachedItems = "";
            cachedFluids = "";
        }
    }

    private static int intValue(CompoundTag tag, String current, String legacy) {
        if (tag.contains(current, Tag.TAG_INT)) {
            return tag.getInt(current);
        }
        return tag.contains(legacy, Tag.TAG_INT) ? tag.getInt(legacy) : 0;
    }

    private static String stringValue(CompoundTag tag, String current, String legacy) {
        if (tag.contains(current, Tag.TAG_STRING)) {
            return tag.getString(current);
        }
        return tag.contains(legacy, Tag.TAG_STRING) ? tag.getString(legacy) : "";
    }

    private static void migrateLegacyProgress(BlueprintProgress progress, int dataVersion) {
        if (dataVersion >= DATA_VERSION) {
            return;
        }
        if (progress.activeBlueprintId.isBlank()) {
            progress.progress = 0;
            progress.remainingTicks = 0;
            progress.cachedItems = "";
            progress.cachedFluids = "";
        }
    }
}
