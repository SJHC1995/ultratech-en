package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.content.IndustrialRoute;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/**
 * Exports the shared cross-system contracts for the handbook, recipe viewers
 * and external documentation tooling.
 */
public final class ModIndustrialIntegrationProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModIndustrialIntegrationProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "industrial_links");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        CompletableFuture<?>[] writes = IndustrialIntegrationLink.LINKS.stream()
                .map(link -> DataProvider.saveStable(output, serialize(link), pathProvider.json(UltraTech.id(link.id()))))
                .toArray(CompletableFuture[]::new);
        return CompletableFuture.allOf(writes);
    }

    @Override
    public String getName() {
        return "UltraTech industrial integration links";
    }

    private static JsonObject serialize(IndustrialIntegrationLink.Link link) {
        JsonObject json = new JsonObject();
        json.addProperty("id", link.id());
        json.addProperty("unlock_stage", link.unlockStage());
        json.addProperty("source_stage", link.sourceStage());
        json.addProperty("destination_stage", link.destinationStage());
        json.addProperty("research_cost", link.researchCost());
        json.addProperty("processing_time", link.processingTime());
        json.addProperty("energy_per_tick", link.energyPerTick());
        json.addProperty("byproduct_percent", link.byproductPercent());
        json.addProperty("source_system", link.sourceSystem());
        json.addProperty("destination_system", link.destinationSystem());

        JsonArray machines = new JsonArray();
        link.machineIds().forEach(machines::add);
        json.add("machines", machines);
        json.add("inputs", endpoints(link.inputs()));
        json.add("outputs", endpoints(link.outputs()));
        JsonObject spiral = new JsonObject();
        JsonArray legacyComponents = new JsonArray();
        link.spiral().legacyComponents().forEach(legacyComponents::add);
        spiral.add("legacy_components", legacyComponents);
        spiral.addProperty("bottleneck", link.spiral().bottleneckKey());
        spiral.addProperty("breakthrough", link.spiral().breakthroughKey());
        spiral.addProperty("auxiliary_module", link.spiral().auxiliaryKind().id());
        spiral.addProperty("crossing_reward", link.spiral().crossingRewardKey());
        spiral.addProperty("terminal_feedback", link.spiral().terminalFeedback());
        spiral.addProperty("output_multiplier_bps", link.spiral().auxiliaryKind().outputMultiplierBps());
        json.add("spiral_progression", spiral);
        IndustrialRoute.forIntegrationLink(link.id()).ifPresent(route -> {
            json.addProperty("manual_fallback", route.alternativeRoute());
            json.addProperty("recovery_route", route.recoveryRoute());
        });
        IndustrialIntegrationLink.recoveryRouteFor(link)
                .ifPresent(recoveryRoute -> json.addProperty("byproduct_recovery_route", recoveryRoute));
        json.add("missing_endpoints", missingEndpoints(link));
        return json;
    }

    private static JsonArray endpoints(java.util.List<IndustrialIntegrationLink.Endpoint> endpoints) {
        JsonArray values = new JsonArray();
        for (IndustrialIntegrationLink.Endpoint endpoint : endpoints) {
            JsonObject entry = new JsonObject();
            entry.addProperty(endpoint.fluid() ? "fluid" : "item", endpoint.id().toString());
            entry.addProperty("amount", endpoint.amount());
            values.add(entry);
        }
        return values;
    }

    private static JsonArray missingEndpoints(IndustrialIntegrationLink.Link link) {
        JsonArray missing = new JsonArray();
        java.util.stream.Stream.concat(link.inputs().stream(), link.outputs().stream())
                .filter(endpoint -> !isRegistered(endpoint))
                .forEach(endpoint -> {
                    JsonObject value = new JsonObject();
                    value.addProperty(endpoint.fluid() ? "required_fluid" : "required_item", endpoint.id().toString());
                    value.addProperty("registration_advice", endpoint.fluid()
                            ? "Register source, flowing, liquid block, bucket and Forge fluid capability support."
                            : "Register a stackable item with default stack size 64 and Forge item capability support.");
                    missing.add(value);
                });
        return missing;
    }

    private static boolean isRegistered(IndustrialIntegrationLink.Endpoint endpoint) {
        if (endpoint.fluid()) {
            return ForgeRegistries.FLUIDS.containsKey(endpoint.id());
        }
        return ForgeRegistries.ITEMS.containsKey(endpoint.id());
    }
}
