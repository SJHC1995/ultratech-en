package com.halfsword.ultratech.content;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.ModList;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Compares the data-generated recipe manifest to the active RecipeManager.
 * This is intentionally server-side: the server resource reload is the source
 * of truth that is later synchronized to clients and JEI.
 */
public final class RuntimeRecipeVerifier {
    private static final ResourceLocation MANIFEST_ID = UltraTech.id("progression_audit/recipe_manifest.json");

    private RuntimeRecipeVerifier() {
    }

    public static Verification verify(MinecraftServer server) {
        Map<ResourceLocation, ExpectedRecipe> expected = loadManifest(server);
        if (expected.isEmpty()) {
            return new Verification(0, 0, List.of(
                    new ProgressionAudit.Finding(ProgressionAudit.Severity.ERROR,
                            ProgressionAudit.RiskTag.RUNTIME_RECIPE_MISSING,
                            "recipe_manifest",
                            "Runtime recipe manifest is missing or empty: " + MANIFEST_ID,
                            "Run DataGen and ensure the generated resources are on the active server data-pack path.")
            ));
        }

        List<ProgressionAudit.Finding> findings = new ArrayList<>();
        for (Map.Entry<ResourceLocation, ExpectedRecipe> entry : expected.entrySet()) {
            ResourceLocation id = entry.getKey();
            ExpectedRecipe expectedRecipe = entry.getValue();
            var recipe = server.getRecipeManager().byKey(id).orElse(null);
            if (recipe == null) {
                findings.add(error(id, "Expected recipe is absent from the active RecipeManager.",
                        "Check resource loading, serializer registration and the recipe JSON."));
                continue;
            }
            ResourceLocation serializerId = ForgeRegistries.RECIPE_SERIALIZERS.getKey(recipe.getSerializer());
            if (serializerId == null || !expectedRecipe.serializer().equals(serializerId.toString())) {
                findings.add(new ProgressionAudit.Finding(ProgressionAudit.Severity.ERROR,
                        ProgressionAudit.RiskTag.RUNTIME_RECIPE_MISSING, "recipe:" + id,
                        "Recipe serializer mismatch. Manifest=" + expectedRecipe.serializer()
                                + ", runtime=" + (serializerId == null ? "<unregistered>" : serializerId),
                        "Keep the JSON type and DeferredRegister serializer registration aligned."));
            }
        }

        Set<ResourceLocation> expectedIds = expected.keySet();
        List<ResourceLocation> unexpected = server.getRecipeManager().getRecipeIds()
                .filter(id -> id.getNamespace().equals(UltraTech.MODID))
                .filter(id -> !expectedIds.contains(id))
                .sorted(Comparator.comparing(ResourceLocation::toString))
                .toList();
        for (ResourceLocation id : unexpected) {
            findings.add(new ProgressionAudit.Finding(ProgressionAudit.Severity.WARNING,
                    ProgressionAudit.RiskTag.RUNTIME_RECIPE_MISSING, "recipe:" + id,
                    "Runtime recipe is not represented in recipe_manifest.json.",
                    "Generate or register a manifest entry for every UltraTech recipe source."));
        }
        return new Verification(expected.size(), (int) server.getRecipeManager().getRecipeIds()
                .filter(id -> id.getNamespace().equals(UltraTech.MODID)).count(), List.copyOf(findings));
    }

    private static ProgressionAudit.Finding error(ResourceLocation id, String message, String remediation) {
        return new ProgressionAudit.Finding(ProgressionAudit.Severity.ERROR,
                ProgressionAudit.RiskTag.RUNTIME_RECIPE_MISSING, "recipe:" + id, message, remediation);
    }

    private static Map<ResourceLocation, ExpectedRecipe> loadManifest(MinecraftServer server) {
        Optional<Resource> resource = server.getResourceManager().getResource(MANIFEST_ID);
        if (resource.isEmpty()) {
            return Map.of();
        }
        try (BufferedReader reader = resource.get().openAsReader()) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject recipes = root.getAsJsonObject("recipes");
            if (recipes == null) {
                return Map.of();
            }
            Map<ResourceLocation, ExpectedRecipe> result = new LinkedHashMap<>();
            for (Map.Entry<String, com.google.gson.JsonElement> entry : recipes.entrySet()) {
                if (!entry.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject value = entry.getValue().getAsJsonObject();
                boolean expectedRuntime = !value.has("expected_runtime") || value.get("expected_runtime").getAsBoolean();
                List<String> requiredMods = new ArrayList<>();
                if (value.has("integration") && value.get("integration").isJsonObject()) {
                    JsonObject integration = value.getAsJsonObject("integration");
                    if (integration.has("required_mods") && integration.get("required_mods").isJsonArray()) {
                        integration.getAsJsonArray("required_mods").forEach(mod -> requiredMods.add(mod.getAsString()));
                    }
                }
                if (!expectedAtRuntime(expectedRuntime, requiredMods, mod -> ModList.get().isLoaded(mod))) {
                    continue;
                }
                result.put(ResourceLocation.parse(entry.getKey()), new ExpectedRecipe(
                        value.has("serializer") ? value.get("serializer").getAsString() : "",
                        value.has("jei_category") ? value.get("jei_category").getAsString() : ""));
            }
            return result;
        } catch (IOException | IllegalStateException exception) {
            return Map.of();
        }
    }

    static boolean expectedAtRuntime(boolean expectedRuntime, List<String> requiredMods, Predicate<String> modLoaded) {
        // A default runtime expectation never overrides Forge's dependency conditions.
        // Compatibility-only entries with no declared dependencies remain excluded.
        return (expectedRuntime || !requiredMods.isEmpty()) && requiredMods.stream().allMatch(modLoaded);
    }

    public record Verification(int expectedRecipeCount, int activeUltraTechRecipeCount,
                               List<ProgressionAudit.Finding> findings) {
        public boolean clean() {
            return findings.isEmpty();
        }

        public String summary() {
            Map<String, Long> bySeverity = findings.stream()
                    .collect(Collectors.groupingBy(finding -> finding.severity().name(), LinkedHashMap::new,
                            Collectors.counting()));
            return "expected=" + expectedRecipeCount + ", active=" + activeUltraTechRecipeCount
                    + ", findings=" + bySeverity;
        }
    }

    private record ExpectedRecipe(String serializer, String jeiCategory) {
    }
}
