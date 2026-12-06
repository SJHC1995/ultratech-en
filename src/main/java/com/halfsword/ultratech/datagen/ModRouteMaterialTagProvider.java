package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.content.RouteVariant;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Emits the physical item/fluid tags that make route outputs substitutable.
 * Recipe consumers may opt into these tags without depending on a particular
 * capital or resource route.
 */
public final class ModRouteMaterialTagProvider implements DataProvider {
    private final PackOutput output;

    public ModRouteMaterialTagProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Map<String, List<RouteVariant>> variantsByTag = RouteVariant.VARIANTS.stream()
                .collect(Collectors.groupingBy(RouteVariant::primaryOutputTag));
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (Map.Entry<String, List<RouteVariant>> entry : variantsByTag.entrySet()) {
            RouteVariant.EndpointKind kind = entry.getValue().get(0).outputKind();
            LinkedHashSet<String> endpoints = new LinkedHashSet<>();
            entry.getValue().forEach(variant -> endpoints.addAll(variant.producedEndpointIds()));
            writes.add(save(cache, entry.getKey(), kind, List.copyOf(endpoints)));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "UltraTech Route Material Tags";
    }

    private CompletableFuture<?> save(CachedOutput cache, String qualifiedTag, RouteVariant.EndpointKind kind,
                                      List<String> values) {
        int separator = qualifiedTag.indexOf(':');
        String namespace = separator < 0 ? "ultratech" : qualifiedTag.substring(0, separator);
        String path = separator < 0 ? qualifiedTag : qualifiedTag.substring(separator + 1);
        JsonObject json = new JsonObject();
        json.addProperty("replace", false);
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        json.add("values", array);

        String registryFolder = kind == RouteVariant.EndpointKind.ITEM ? "items" : "fluids";
        Path outputPath = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(namespace).resolve("tags").resolve(registryFolder).resolve(path + ".json");
        return DataProvider.saveStable(cache, json, outputPath);
    }
}
