package com.halfsword.ultratech.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialRoute;
import com.halfsword.ultratech.content.RecipeArchetype;
import com.halfsword.ultratech.content.StageBalanceProfile;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * Emits a stable, data-driven expectation ledger after recipe generation.
 * Runtime and JEI validators consume this file rather than guessing from a
 * single RecipeManager total that also includes vanilla and dependency data.
 */
public final class ModRecipeManifestProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModRecipeManifestProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "progression_audit");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        Path manifestPath = pathProvider.json(UltraTech.id("recipe_manifest"));
        Path generatedRoot = manifestPath.getParent().getParent().resolve("recipes");
        Path authoredRoot = projectRoot(manifestPath)
                .resolve("src").resolve("main").resolve("resources")
                .resolve("data").resolve(UltraTech.MODID).resolve("recipes");
        Map<ResourceLocation, ManifestEntry> entries = new LinkedHashMap<>();
        collect(entries, authoredRoot, "authored");
        collect(entries, generatedRoot, "generated");

        JsonObject root = new JsonObject();
        root.addProperty("schema_version", 2);
        root.addProperty("recipe_count", entries.size());
        JsonObject recipes = new JsonObject();
        entries.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .forEach(entry -> recipes.add(entry.getKey().toString(), entry.getValue().toJson()));
        root.add("recipes", recipes);
        return DataProvider.saveStable(output, root, manifestPath);
    }

    @Override
    public String getName() {
        return "UltraTech recipe manifest";
    }

    private static void collect(Map<ResourceLocation, ManifestEntry> entries, Path root, String origin) {
        if (!Files.isDirectory(root)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .forEach(path -> readEntry(entries, root, path, origin));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to scan UltraTech recipe manifest root: " + root, exception);
        }
    }

    private static Path projectRoot(Path manifestPath) {
        Path cursor = manifestPath.toAbsolutePath();
        while (cursor != null) {
            if (Files.isDirectory(cursor.resolve("src").resolve("main").resolve("resources"))) {
                return cursor;
            }
            cursor = cursor.getParent();
        }
        throw new IllegalStateException("Unable to locate UltraTech project root from " + manifestPath);
    }

    private static void readEntry(Map<ResourceLocation, ManifestEntry> entries, Path root, Path path, String origin) {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            String relative = root.relativize(path).toString().replace('\\', '/');
            String recipePath = relative.substring(0, relative.length() - ".json".length());
            ResourceLocation id = UltraTech.id(recipePath);
            String type = GsonHelper.getAsString(json, "type", "minecraft:crafting_shaped");
            String machine = GsonHelper.getAsString(json, "machine", "");
            String result = primaryResult(json);
            String primaryFluidResult = primaryFluidResult(json);
            List<String> fluidOutputs = fluidOutputIds(json);
            int stage = Math.max(GsonHelper.getAsInt(json, "unlock_stage", 0),
                    StageBalanceProfile.inferRecipeStage(id, machine, result));
            String integrationLink = GsonHelper.getAsString(json, "integration_link", "");
            String integrationRoute = GsonHelper.getAsString(json, "integration_route", "");
            IndustrialRoute explicitRoute = IndustrialRoute.byId(integrationRoute)
                    .or(() -> IndustrialRoute.forIntegrationLink(integrationLink))
                    .orElse(null);
            RecipeArchetype archetype = explicitRoute == null
                    ? RecipeArchetype.classify(id, type, machine, result)
                    : RecipeArchetype.byId(explicitRoute.archetypeId()).orElseThrow();
            IndustrialRoute route = explicitRoute == null
                    ? IndustrialRoute.forRecipe(id, archetype, integrationLink)
                    : explicitRoute;
            int processingTime = GsonHelper.getAsInt(json, "processing_time", 0);
            long energyPerTick = energyPerTick(json, type, processingTime);
            List<String> requiredMods = requiredMods(json);
            boolean expectedRuntime = !json.has("compatibility_mode") || requiredMods.isEmpty();
            entries.put(id, new ManifestEntry(type, machine, result, primaryFluidResult, fluidOutputs,
                    sourceCategory(recipePath), jeiCategory(type), stage,
                    origin, archetype.id(), route.id(), integrationLink, processingTime, energyPerTick,
                    requiredMods, expectedRuntime));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to parse generated recipe " + path, exception);
        }
    }

    private static String sourceCategory(String recipePath) {
        int separator = recipePath.indexOf('/');
        return separator < 0 ? "crafting" : recipePath.substring(0, separator);
    }

    private static String jeiCategory(String serializerId) {
        return switch (serializerId) {
            case "ultratech:industrial_process" -> "industrial_process";
            case "ultratech:industrial_loop" -> "industrial_loop";
            case "ultratech:crushing" -> "crushing";
            case "ultratech:research_unlock" -> "research_unlock";
            case "ultratech:research_shaped" -> "research_shaped";
            case "ultratech:space_compute_station_assembly" -> "space_compute_station_assembly";
            case "ultratech:planetary_probe_assembly" -> "planetary_probe_assembly";
            case "ultratech:relay_signal_station_assembly" -> "relay_signal_station_assembly";
            default -> "vanilla_or_external";
        };
    }

    private static String primaryResult(JsonObject json) {
        if (json.has("result")) {
            return itemId(json.get("result"));
        }
        if (json.has("results") && json.get("results").isJsonArray() && json.getAsJsonArray("results").size() > 0) {
            return itemId(json.getAsJsonArray("results").get(0));
        }
        if (json.has("output") && json.get("output").isJsonObject()) {
            JsonObject output = json.getAsJsonObject("output");
            if (output.has("item")) {
                return GsonHelper.getAsString(output, "item");
            }
            if (output.has("fluid")) {
                return GsonHelper.getAsString(output, "fluid");
            }
        }
        return "";
    }

    private static String primaryFluidResult(JsonObject json) {
        if (json.has("fluid_results") && json.get("fluid_results").isJsonArray()
                && json.getAsJsonArray("fluid_results").size() > 0) {
            JsonElement first = json.getAsJsonArray("fluid_results").get(0);
            if (first.isJsonObject()) {
                return GsonHelper.getAsString(first.getAsJsonObject(), "fluid", "");
            }
        }
        if (json.has("output") && json.get("output").isJsonObject()) {
            return GsonHelper.getAsString(json.getAsJsonObject("output"), "fluid", "");
        }
        return "";
    }

    private static List<String> fluidOutputIds(JsonObject json) {
        if (!json.has("fluid_results") || !json.get("fluid_results").isJsonArray()) {
            return List.of();
        }
        List<String> fluids = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("fluid_results")) {
            if (!element.isJsonObject()) {
                continue;
            }
            String id = GsonHelper.getAsString(element.getAsJsonObject(), "fluid", "");
            if (!id.isBlank() && !fluids.contains(id)) {
                fluids.add(id);
            }
        }
        return List.copyOf(fluids);
    }

    private static long energyPerTick(JsonObject json, String serializer, int processingTime) {
        if ("ultratech:industrial_loop".equals(serializer)) {
            long total = GsonHelper.getAsLong(json, "energy_cost", 0L);
            return processingTime <= 0 ? total : (total + processingTime - 1L) / processingTime;
        }
        return GsonHelper.getAsLong(json, "energy_per_tick", 0L);
    }

    private static List<String> requiredMods(JsonObject json) {
        List<String> mods = new ArrayList<>();
        if (json.has("required_mods") && json.get("required_mods").isJsonArray()) {
            json.getAsJsonArray("required_mods").forEach(entry -> {
                if (entry.isJsonPrimitive()) mods.add(entry.getAsString());
            });
        }
        if (json.has("conditions") && json.get("conditions").isJsonArray()) {
            json.getAsJsonArray("conditions").forEach(entry -> {
                if (!entry.isJsonObject()) return;
                JsonObject condition = entry.getAsJsonObject();
                if ("forge:mod_loaded".equals(GsonHelper.getAsString(condition, "type", ""))) {
                    mods.add(GsonHelper.getAsString(condition, "modid", ""));
                }
            });
        }
        return mods.stream().filter(mod -> !mod.isBlank()).distinct().sorted().toList();
    }

    private static String itemId(JsonElement value) {
        if (value.isJsonPrimitive()) {
            return value.getAsString();
        }
        if (value.isJsonObject()) {
            JsonObject result = value.getAsJsonObject();
            if (result.has("item")) {
                return GsonHelper.getAsString(result, "item");
            }
            if (result.has("id")) {
                return GsonHelper.getAsString(result, "id");
            }
        }
        return "";
    }

    private record ManifestEntry(String serializer, String machine, String primaryResult, String primaryFluidResult,
                                 List<String> fluidOutputs,
                                 String sourceCategory, String jeiCategory, int stage, String origin,
                                 String archetype, String industrialRoute, String integrationLink,
                                 int processingTime, long energyPerTick, List<String> requiredMods,
                                 boolean expectedRuntime) {
        private JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("serializer", serializer);
            json.addProperty("machine", machine);
            json.addProperty("primary_result", primaryResult);
            if (!primaryFluidResult.isBlank()) {
                json.addProperty("primary_fluid_result", primaryFluidResult);
            }
            if (!fluidOutputs.isEmpty()) {
                com.google.gson.JsonArray fluids = new com.google.gson.JsonArray();
                fluidOutputs.forEach(fluids::add);
                json.add("fluid_results", fluids);
            }
            json.addProperty("source_category", sourceCategory);
            json.addProperty("jei_category", jeiCategory);
            json.addProperty("stage", stage);
            json.addProperty("archetype", archetype);
            json.addProperty("industrial_route", industrialRoute);
            if (!integrationLink.isBlank()) {
                json.addProperty("integration_link", integrationLink);
            }
            if (processingTime > 0) {
                json.addProperty("processing_time", processingTime);
            }
            if (energyPerTick > 0L) {
                json.addProperty("energy_per_tick", energyPerTick);
            }
            if (!requiredMods.isEmpty()) {
                JsonObject integration = new JsonObject();
                com.google.gson.JsonArray mods = new com.google.gson.JsonArray();
                requiredMods.forEach(mods::add);
                integration.add("required_mods", mods);
                json.add("integration", integration);
            }
            json.addProperty("expected_runtime", expectedRuntime);
            json.addProperty("origin", origin);
            return json;
        }
    }
}
