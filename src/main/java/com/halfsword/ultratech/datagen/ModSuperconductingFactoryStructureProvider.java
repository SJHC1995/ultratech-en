package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.multiblock.MultiblockDefinition;
import com.halfsword.ultratech.multiblock.MultiblockPatternEntry;
import com.halfsword.ultratech.multiblock.MultiblockRegistry;
import com.halfsword.ultratech.multiblock.MultiblockRequirement;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public final class ModSuperconductingFactoryStructureProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModSuperconductingFactoryStructureProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "multiblock_structures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        CompletableFuture<?>[] futures = new CompletableFuture<?>[SuperconductingFactoryKind.values().length];
        int index = 0;
        for (SuperconductingFactoryKind kind : SuperconductingFactoryKind.values()) {
            futures[index++] = save(output, kind, MultiblockRegistry.superconductingDefinition(kind));
        }
        return CompletableFuture.allOf(futures);
    }

    private CompletableFuture<?> save(CachedOutput output, SuperconductingFactoryKind kind, MultiblockDefinition definition) {
        JsonObject root = new JsonObject();
        root.addProperty("id", definition.id().toString());
        root.addProperty("tier", kind.tier().id());
        root.addProperty("research_stage", kind.researchStage());
        root.addProperty("name", kind.enName());
        root.addProperty("name_zh", kind.zhName());
        JsonObject dimensions = new JsonObject();
        dimensions.addProperty("width", kind.width());
        dimensions.addProperty("depth", kind.depth());
        dimensions.addProperty("height", kind.height());
        root.add("dimensions", dimensions);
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
        return DataProvider.saveStable(output, root, path);
    }

    private static void writeRequirement(JsonObject value, MultiblockRequirement requirement) {
        value.addProperty("type", requirement.kind().name().toLowerCase(java.util.Locale.ROOT));
        if (requirement.tier() != null) value.addProperty("tier", requirement.tier().id());
        if (requirement.portType() != null) value.addProperty("port", requirement.portType().id());
        if (requirement.componentType() != null) value.addProperty("component", requirement.componentType().id());
        if (requirement.allowReinforcedCasing()) value.addProperty("allow_reinforced_casing", true);
    }

    @Override
    public String getName() {
        return "UltraTech Superconducting Factory Structure Definitions";
    }
}
