package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialRoute;
import com.halfsword.ultratech.content.IndustrialRouteContract;
import com.halfsword.ultratech.content.RecipeArchetype;
import com.halfsword.ultratech.content.RouteVariant;
import com.halfsword.ultratech.content.CoreFacilityProfile;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * Emits an original recipe-family catalog and coverage ledger. It only reads
 * UltraTech's own generated/authored recipe data, never third-party packs.
 */
public final class ModRecipeArchetypeProvider implements DataProvider {
    private final PackOutput.PathProvider auditPathProvider;
    private final PackOutput.PathProvider routePathProvider;

    public ModRecipeArchetypeProvider(PackOutput output) {
        auditPathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "progression_audit");
        routePathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "industrial_routes");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        Path coveragePath = auditPathProvider.json(UltraTech.id("recipe_archetype_coverage"));
        Path generatedRoot = coveragePath.getParent().getParent().resolve("recipes");
        Path authoredRoot = projectRoot(coveragePath)
                .resolve("src").resolve("main").resolve("resources")
                .resolve("data").resolve(UltraTech.MODID).resolve("recipes");
        Map<ResourceLocation, RecipeRecord> recipes = new LinkedHashMap<>();
        collect(recipes, authoredRoot);
        collect(recipes, generatedRoot);

        List<CompletableFuture<?>> writes = new ArrayList<>();
        writes.add(DataProvider.saveStable(output, serializeCoverage(recipes), coveragePath));
        for (IndustrialRoute route : IndustrialRoute.ROUTES) {
            writes.add(DataProvider.saveStable(output, serializeRoute(route),
                    routePathProvider.json(UltraTech.id(route.id()))));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "UltraTech recipe archetype coverage";
    }

    private static JsonObject serializeCoverage(Map<ResourceLocation, RecipeRecord> recipes) {
        JsonObject root = new JsonObject();
        root.addProperty("schema_version", 1);
        root.addProperty("recipe_count", recipes.size());

        JsonArray archetypes = new JsonArray();
        for (RecipeArchetype archetype : RecipeArchetype.ARCHETYPES) {
            JsonObject value = new JsonObject();
            value.addProperty("id", archetype.id());
            value.addProperty("first_stage", archetype.firstStage());
            value.addProperty("last_stage", archetype.lastStage());
            value.addProperty("machine_family", archetype.machineFamily());
            value.addProperty("input_state", archetype.inputState());
            value.addProperty("batch_guideline", archetype.batchGuideline());
            value.addProperty("recovery_policy", archetype.recoveryPolicy());
            value.addProperty("jei_category", archetype.jeiCategory());
            value.addProperty("failure_state", archetype.failureState());
            JsonArray legacyComponents = new JsonArray();
            archetype.legacyComponents().forEach(legacyComponents::add);
            value.add("legacy_components", legacyComponents);
            value.addProperty("classified_recipe_count", recipes.values().stream()
                    .filter(recipe -> recipe.archetype().id().equals(archetype.id())).count());
            archetypes.add(value);
        }
        root.add("archetypes", archetypes);

        JsonArray findings = new JsonArray();
        for (RecipeRecord recipe : recipes.values()) {
            recipe.findings().forEach(finding -> {
                JsonObject value = new JsonObject();
                value.addProperty("recipe", recipe.id().toString());
                value.addProperty("severity", "warning");
                value.addProperty("risk", "recipe_archetype_gap");
                value.addProperty("message", finding);
                findings.add(value);
            });
        }
        Set<String> checkedItemRouteTags = new LinkedHashSet<>();
        for (RouteVariant variant : RouteVariant.VARIANTS) {
            int coveredRecipes = coveredVariantRecipes(variant, recipes);
            if (coveredRecipes != variant.representativeRecipeIds().size()) {
                JsonObject value = new JsonObject();
                value.addProperty("recipe", variant.id());
                value.addProperty("severity", "warning");
                value.addProperty("risk", "route_variant_gap");
                value.addProperty("message", "Representative recipe coverage is "
                        + coveredRecipes + "/" + variant.representativeRecipeIds().size() + ".");
                findings.add(value);
            }
            if (variant.outputKind() == RouteVariant.EndpointKind.ITEM
                    && checkedItemRouteTags.add(variant.primaryOutputTag())
                    && itemTagConsumerCount(variant.primaryOutputTag(), recipes) == 0) {
                JsonObject value = new JsonObject();
                value.addProperty("recipe", variant.primaryOutputTag());
                value.addProperty("severity", "warning");
                value.addProperty("risk", "route_variant_gap");
                value.addProperty("message", "Shared item route tag has no consuming recipe.");
                findings.add(value);
            }
        }
        root.add("findings", findings);

        JsonObject routeCounts = new JsonObject();
        for (IndustrialRoute route : IndustrialRoute.ROUTES) {
            long count = recipes.values().stream().filter(recipe -> recipe.route().id().equals(route.id())).count();
            routeCounts.addProperty(route.id(), count);
        }
        root.add("route_recipe_counts", routeCounts);
        JsonArray variants = new JsonArray();
        for (RouteVariant variant : RouteVariant.VARIANTS) {
            JsonObject value = new JsonObject();
            value.addProperty("id", variant.id());
            value.addProperty("route", variant.routeId());
            value.addProperty("kind", variant.kind().name().toLowerCase(java.util.Locale.ROOT));
            value.addProperty("output_tag", variant.primaryOutputTag());
            value.addProperty("output_kind", variant.outputKind().name().toLowerCase(java.util.Locale.ROOT));
            value.addProperty("runtime_substitution", variant.supportsRuntimeSubstitution());
            value.addProperty("recovery_outlet", variant.recoveryOutlet());
            value.addProperty("disposal_outlet", variant.disposalOutlet());
            JsonArray recipeIds = new JsonArray();
            variant.representativeRecipeIds().forEach(recipeIds::add);
            value.add("representative_recipes", recipeIds);
            JsonArray endpoints = new JsonArray();
            variant.producedEndpointIds().forEach(endpoints::add);
            value.add("produced_endpoints", endpoints);
            value.addProperty("covered_recipe_count", coveredVariantRecipes(variant, recipes));
            value.addProperty("mainline_consumer_recipe_count",
                    variant.outputKind() == RouteVariant.EndpointKind.ITEM
                            ? itemTagConsumerCount(variant.primaryOutputTag(), recipes) : 0);
            variants.add(value);
        }
        root.add("route_variants", variants);
        return root;
    }

    private static JsonObject serializeRoute(IndustrialRoute route) {
        RecipeArchetype archetype = RecipeArchetype.byId(route.archetypeId()).orElseThrow();
        JsonObject json = new JsonObject();
        json.addProperty("id", route.id());
        json.addProperty("archetype", route.archetypeId());
        json.addProperty("first_stage", route.firstStage());
        json.addProperty("last_stage", route.lastStage());
        json.addProperty("capability", route.capability());
        json.addProperty("alternative_route", route.alternativeRoute());
        json.addProperty("recovery_route", route.recoveryRoute());
        json.addProperty("jei_category", route.jeiCategory());
        json.addProperty("status_icon", route.statusIcon());
        json.addProperty("batch_guideline", archetype.batchGuideline());
        json.addProperty("failure_state", archetype.failureState());
        IndustrialRouteContract contract = IndustrialRouteContract.forRoute(route.id()).orElseThrow();
        json.addProperty("first_consumer", contract.firstConsumer());
        json.addProperty("energy_logistics_constraint", contract.energyLogisticsConstraint());
        json.addProperty("batch_boundary", contract.batchBoundary());
        json.addProperty("automation_exit", contract.automationExit());
        json.addProperty("recovery_action", contract.recoveryAction());
        json.addProperty("failure_recovery_state", contract.failureState());
        json.addProperty("next_objective", contract.nextObjective());
        JsonArray evidenceTags = new JsonArray();
        contract.evidenceTags().forEach(evidenceTags::add);
        json.add("evidence_tags", evidenceTags);
        CoreFacilityProfile facility = CoreFacilityProfile.forStage(route.lastStage());
        json.addProperty("core_facility", facility.id());
        json.addProperty("core_facility_primary_role", facility.primaryRole().id());
        json.addProperty("core_facility_bottleneck_removed", facility.bottleneckRemoved());
        json.addProperty("core_facility_startup_contract", facility.startupContract());
        json.addProperty("core_facility_operating_constraint", facility.operatingConstraint());
        json.addProperty("core_facility_secondary_benefit", facility.secondaryBenefit());
        json.addProperty("core_facility_recovery_outlet", facility.recoveryOutlet());
        JsonArray variants = new JsonArray();
        for (RouteVariant variant : RouteVariant.forRoute(route.id())) {
            JsonObject value = new JsonObject();
            value.addProperty("id", variant.id());
            value.addProperty("kind", variant.kind().name().toLowerCase(java.util.Locale.ROOT));
            value.addProperty("primary_output_tag", variant.primaryOutputTag());
            value.addProperty("signature_byproduct", variant.signatureByproduct());
            value.addProperty("recovery_outlet", variant.recoveryOutlet());
            value.addProperty("disposal_outlet", variant.disposalOutlet());
            value.addProperty("processing_time_multiplier_permille", variant.processingTimeMultiplierPermille());
            value.addProperty("energy_multiplier_permille", variant.energyMultiplierPermille());
            value.addProperty("complement_bonus_percent", variant.complementBonusPercent());
            variants.add(value);
        }
        json.add("route_variants", variants);
        JsonArray links = new JsonArray();
        route.integrationLinks().forEach(links::add);
        json.add("integration_links", links);
        return json;
    }

    private static void collect(Map<ResourceLocation, RecipeRecord> recipes, Path root) {
        if (!Files.isDirectory(root)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .forEach(path -> readRecipe(recipes, root, path));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to scan recipe archetype data: " + root, exception);
        }
    }

    private static void readRecipe(Map<ResourceLocation, RecipeRecord> recipes, Path root, Path path) {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            String relative = root.relativize(path).toString().replace('\\', '/');
            ResourceLocation id = UltraTech.id(relative.substring(0, relative.length() - 5));
            String serializer = GsonHelper.getAsString(json, "type", "minecraft:crafting_shaped");
            String machine = GsonHelper.getAsString(json, "machine", "");
            String primaryResult = primaryResult(json);
            String integrationLink = GsonHelper.getAsString(json, "integration_link", "");
            String integrationRoute = GsonHelper.getAsString(json, "integration_route", "");
            int stage = Math.max(GsonHelper.getAsInt(json, "unlock_stage", 0),
                    StageBalanceProfile.inferRecipeStage(id, machine, primaryResult));
            IndustrialRoute explicitRoute = IndustrialRoute.byId(integrationRoute)
                    .or(() -> IndustrialRoute.forIntegrationLink(integrationLink))
                    .orElse(null);
            RecipeArchetype archetype = explicitRoute == null
                    ? RecipeArchetype.classify(id, serializer, machine, primaryResult)
                    : RecipeArchetype.byId(explicitRoute.archetypeId()).orElseThrow();
            IndustrialRoute route = explicitRoute == null
                    ? IndustrialRoute.forRecipe(id, archetype, integrationLink)
                    : explicitRoute;
            int processingTime = Math.max(1, GsonHelper.getAsInt(json, "processing_time", 0));
            long energyPerTick = energyPerTick(json, serializer, processingTime);
            recipes.put(id, new RecipeRecord(id, serializer, stage, archetype, route, processingTime, energyPerTick,
                    itemOutputs(json), fluidOutputs(json), itemInputTags(json),
                    validate(id, serializer, stage, archetype, route, energyPerTick)));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to classify UltraTech recipe " + path, exception);
        }
    }

    private static List<String> validate(ResourceLocation id, String serializer, int stage, RecipeArchetype archetype,
                                         IndustrialRoute route, long energyPerTick) {
        List<String> findings = new ArrayList<>();
        if (!isIndustrial(serializer)) {
            return findings;
        }
        if (isIndustrial(serializer) && "general_fabrication".equals(archetype.id())) {
            findings.add("Industrial recipe did not match a specialist recipe archetype.");
        }
        if (stage > 0 && !archetype.supportsStage(stage)) {
            findings.add("Inferred stage " + stage + " is outside archetype range "
                    + archetype.firstStage() + "-" + archetype.lastStage() + ".");
        }
        if (stage > 0 && (stage < route.firstStage() || stage > route.lastStage())) {
            findings.add("Inferred stage " + stage + " is outside assigned route "
                    + route.firstStage() + "-" + route.lastStage() + ".");
        }
        if (stage > 0 && energyPerTick > StageBalanceProfile.forStage(stage).maximumEnergyPerTick()) {
            findings.add("Energy per tick " + energyPerTick + " exceeds the stage energy ceiling.");
        }
        if ("ultratech:industrial_loop".equals(serializer) && !route.recoveryRoute().isBlank()
                && id.getPath().contains("recovery/") && !archetype.id().equals("circular_recovery")) {
            findings.add("Recovery loop is not assigned to the circular recovery archetype.");
        }
        return List.copyOf(findings);
    }

    private static boolean isIndustrial(String serializer) {
        return serializer.equals("ultratech:industrial_process") || serializer.equals("ultratech:industrial_loop")
                || serializer.equals("ultratech:crushing");
    }

    private static long energyPerTick(JsonObject json, String serializer, int processingTime) {
        if ("ultratech:industrial_loop".equals(serializer)) {
            long total = GsonHelper.getAsLong(json, "energy_cost", 0L);
            return processingTime <= 0 ? total : (total + processingTime - 1L) / processingTime;
        }
        return GsonHelper.getAsLong(json, "energy_per_tick", 0L);
    }

    private static String primaryResult(JsonObject json) {
        if (json.has("result")) {
            return itemId(json.get("result"));
        }
        if (json.has("results") && json.getAsJsonArray("results").size() > 0) {
            return itemId(json.getAsJsonArray("results").get(0));
        }
        if (json.has("output") && json.get("output").isJsonObject()) {
            JsonObject output = json.getAsJsonObject("output");
            if (output.has("item") || output.has("fluid")) {
                return GsonHelper.getAsString(output, output.has("item") ? "item" : "fluid");
            }
        }
        return "";
    }

    private static int coveredVariantRecipes(RouteVariant variant, Map<ResourceLocation, RecipeRecord> recipes) {
        int covered = 0;
        for (String recipeId : variant.representativeRecipeIds()) {
            RecipeRecord recipe = recipes.get(UltraTech.id(recipeId));
            if (recipe == null) {
                continue;
            }
            Set<String> actualOutputs = variant.outputKind() == RouteVariant.EndpointKind.ITEM
                    ? recipe.itemOutputs() : recipe.fluidOutputs();
            if (actualOutputs.stream().anyMatch(variant.producedEndpointIds()::contains)) {
                covered++;
            }
        }
        return covered;
    }

    private static int itemTagConsumerCount(String tag, Map<ResourceLocation, RecipeRecord> recipes) {
        return (int) recipes.values().stream()
                .filter(recipe -> recipe.itemInputTags().contains(tag))
                .count();
    }

    private static Set<String> itemInputTags(JsonObject json) {
        Set<String> tags = new LinkedHashSet<>();
        collectIngredientTags(json.get("ingredients"), tags);
        if (json.has("inputs") && json.get("inputs").isJsonObject()) {
            collectIngredientTags(json.getAsJsonObject("inputs").get("items"), tags);
        }
        if (json.has("key") && json.get("key").isJsonObject()) {
            json.getAsJsonObject("key").entrySet()
                    .forEach(entry -> collectIngredientTags(entry.getValue(), tags));
        }
        return Set.copyOf(tags);
    }

    private static void collectIngredientTags(com.google.gson.JsonElement value, Set<String> tags) {
        if (value == null || value.isJsonNull()) {
            return;
        }
        if (value.isJsonArray()) {
            value.getAsJsonArray().forEach(entry -> collectIngredientTags(entry, tags));
            return;
        }
        if (!value.isJsonObject()) {
            return;
        }
        JsonObject object = value.getAsJsonObject();
        if (object.has("tag")) {
            tags.add(GsonHelper.getAsString(object, "tag"));
        }
        if (object.has("ingredient")) {
            collectIngredientTags(object.get("ingredient"), tags);
        }
    }

    private static Set<String> itemOutputs(JsonObject json) {
        Set<String> outputs = new LinkedHashSet<>();
        collectOutputs(json, outputs, new LinkedHashSet<>(), "result");
        collectOutputs(json, outputs, new LinkedHashSet<>(), "results");
        collectOutputs(json, outputs, new LinkedHashSet<>(), "output");
        collectOutputs(json, outputs, new LinkedHashSet<>(), "byproducts");
        return Set.copyOf(outputs);
    }

    private static Set<String> fluidOutputs(JsonObject json) {
        Set<String> outputs = new LinkedHashSet<>();
        collectOutputs(json, new LinkedHashSet<>(), outputs, "fluid_results");
        collectOutputs(json, new LinkedHashSet<>(), outputs, "output");
        collectOutputs(json, new LinkedHashSet<>(), outputs, "byproducts");
        return Set.copyOf(outputs);
    }

    private static void collectOutputs(JsonObject root, Set<String> items, Set<String> fluids, String key) {
        if (!root.has(key)) {
            return;
        }
        com.google.gson.JsonElement value = root.get(key);
        if (value.isJsonArray()) {
            value.getAsJsonArray().forEach(entry -> collectOutput(entry, items, fluids));
        } else {
            collectOutput(value, items, fluids);
        }
    }

    private static void collectOutput(com.google.gson.JsonElement value, Set<String> items, Set<String> fluids) {
        if (value.isJsonPrimitive()) {
            items.add(value.getAsString());
            return;
        }
        if (!value.isJsonObject()) {
            return;
        }
        JsonObject object = value.getAsJsonObject();
        if (object.has("item")) {
            items.add(GsonHelper.getAsString(object, "item"));
        }
        if (object.has("fluid")) {
            fluids.add(GsonHelper.getAsString(object, "fluid"));
        }
    }

    private static String itemId(com.google.gson.JsonElement value) {
        if (value.isJsonPrimitive()) {
            return value.getAsString();
        }
        if (value.isJsonObject()) {
            JsonObject object = value.getAsJsonObject();
            if (object.has("item")) {
                return GsonHelper.getAsString(object, "item");
            }
            if (object.has("id")) {
                return GsonHelper.getAsString(object, "id");
            }
        }
        return "";
    }

    private static Path projectRoot(Path outputPath) {
        Path cursor = outputPath.toAbsolutePath();
        while (cursor != null) {
            if (Files.isDirectory(cursor.resolve("src").resolve("main").resolve("resources"))) {
                return cursor;
            }
            cursor = cursor.getParent();
        }
        throw new IllegalStateException("Unable to locate UltraTech project root from " + outputPath);
    }

    private record RecipeRecord(ResourceLocation id, String serializer, int stage, RecipeArchetype archetype,
                                IndustrialRoute route, int processingTime, long energyPerTick,
                                Set<String> itemOutputs, Set<String> fluidOutputs, Set<String> itemInputTags,
                                List<String> findings) {
    }
}
