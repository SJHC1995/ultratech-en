package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.multiblock.MultiblockDefinition;
import com.halfsword.ultratech.multiblock.MultiblockPatternEntry;
import com.halfsword.ultratech.multiblock.MultiblockRegistry;
import com.halfsword.ultratech.multiblock.MultiblockRequirement;
import com.halfsword.ultratech.multiblock.PlantMultiblockKind;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/**
 * Generated, human-readable structure blueprints. Runtime validation stays in
 * Java so these files are safe documentation for guides, the wiki, and tools.
 */
public final class ModPlantMultiblockStructureProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModPlantMultiblockStructureProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "multiblock_structures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        CompletableFuture<?>[] futures = new CompletableFuture<?>[PlantMultiblockKind.values().length];
        int index = 0;
        for (PlantMultiblockKind kind : PlantMultiblockKind.values()) {
            futures[index++] = save(cachedOutput, kind, MultiblockRegistry.plantDefinition(kind));
        }
        return CompletableFuture.allOf(futures);
    }

    private CompletableFuture<?> save(CachedOutput cachedOutput, PlantMultiblockKind kind, MultiblockDefinition definition) {
        JsonObject root = new JsonObject();
        root.addProperty("id", definition.id().toString());
        root.addProperty("tier", kind.tier().id());
        root.addProperty("name", kind.enName());
        root.addProperty("name_zh", kind.zhName());
        JsonArray blocks = new JsonArray();
        for (MultiblockPatternEntry entry : definition.entries()) {
            JsonObject value = new JsonObject();
            value.addProperty("x", entry.localPos().getX());
            value.addProperty("y", entry.localPos().getY());
            value.addProperty("z", entry.localPos().getZ());
            writeRequirement(value, entry.requirement());
            blocks.add(value);
        }
        root.add("blocks", blocks);
        Path path = pathProvider.json(definition.id());
        return DataProvider.saveStable(cachedOutput, root, path);
    }

    private static void writeRequirement(JsonObject json, MultiblockRequirement requirement) {
        json.addProperty("type", requirement.kind().name().toLowerCase(java.util.Locale.ROOT));
        if (requirement.tier() != null) {
            json.addProperty("tier", requirement.tier().id());
        }
        if (requirement.portType() != null) {
            json.addProperty("port", requirement.portType().id());
        }
        if (requirement.componentType() != null) {
            json.addProperty("component", requirement.componentType().id());
        }
        if (requirement.allowReinforcedCasing()) {
            json.addProperty("allow_reinforced_casing", true);
        }
    }

    @Override
    public String getName() {
        return "UltraTech Plant Multiblock Structure Definitions";
    }
}
