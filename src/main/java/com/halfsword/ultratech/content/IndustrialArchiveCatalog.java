package com.halfsword.ultratech.content;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.halfsword.ultratech.UltraTech;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Client-side view of the archive exported by the Pages wiki build.
 *
 * The Pages build owns the editorial copy. The game only consumes its compact
 * export, so every release can ship the same titles and stories offline.
 */
@OnlyIn(Dist.CLIENT)
public final class IndustrialArchiveCatalog {
    private static final ResourceLocation RESOURCE = UltraTech.id("industrial_archive.json");

    private static ResourceManager loadedFrom;
    private static List<Entry> entries = List.of();
    private static Map<String, Entry> entriesById = Map.of();

    private IndustrialArchiveCatalog() {
    }

    public static List<Entry> entries() {
        ensureLoaded();
        return entries;
    }

    public static Optional<Entry> forItem(ResourceLocation itemId) {
        ensureLoaded();
        return Optional.ofNullable(entriesById.get(itemId.getPath()));
    }

    private static void ensureLoaded() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            return;
        }
        ResourceManager resourceManager = minecraft.getResourceManager();
        if (resourceManager == loadedFrom) {
            return;
        }

        loadedFrom = resourceManager;
        Map<String, Entry> discovered = new LinkedHashMap<>();
        try {
            Optional<Resource> resource = resourceManager.getResource(RESOURCE);
            if (resource.isEmpty()) {
                entries = List.of();
                entriesById = Map.of();
                return;
            }
            try (InputStreamReader reader = new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                JsonArray rawEntries = root.has("entries") ? root.getAsJsonArray("entries") : new JsonArray();
                for (JsonElement rawEntry : rawEntries) {
                    if (!rawEntry.isJsonObject()) {
                        continue;
                    }
                    Entry entry = parseEntry(rawEntry.getAsJsonObject());
                    if (!entry.id().isBlank()) {
                        discovered.put(entry.id(), entry);
                    }
                }
            }
        } catch (Exception ignored) {
            // Archive prose must never prevent a player from opening a menu.
            discovered.clear();
        }

        entriesById = Map.copyOf(discovered);
        entries = discovered.values().stream()
                .sorted(Comparator.comparing(Entry::title).thenComparing(Entry::id))
                .toList();
    }

    private static Entry parseEntry(JsonObject json) {
        JsonObject dossier = json.has("dossier") && json.get("dossier").isJsonObject()
                ? json.getAsJsonObject("dossier") : new JsonObject();
        return new Entry(
                string(json, "id"),
                string(json, "title"),
                string(json, "titleEn"),
                integer(json, "stage"),
                string(json, "kind"),
                string(json, "summary"),
                string(dossier, "label"),
                string(dossier, "title"),
                string(dossier, "scale"),
                string(dossier, "story"),
                string(json, "module"),
                integer(json, "processTicks"),
                integer(json, "energyPerTick"),
                integer(json, "inputTankCapacity"),
                integer(json, "outputTankCapacity"));
    }

    private static String string(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsString() : "";
    }

    private static int integer(JsonObject json, String key) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsInt() : 0;
    }

    public record Entry(String id, String title, String titleEn, int stage, String kind, String summary,
                        String dossierLabel, String dossierTitle, String scale, String story, String module,
                        int processTicks, int energyPerTick, int inputTankCapacity, int outputTankCapacity) {
        public boolean hasDossier() {
            return !dossierTitle.isBlank() || !story.isBlank();
        }

        public String headline() {
            return dossierTitle.isBlank() ? title : dossierTitle;
        }

        public String body() {
            return story.isBlank() ? summary : story;
        }
    }
}
