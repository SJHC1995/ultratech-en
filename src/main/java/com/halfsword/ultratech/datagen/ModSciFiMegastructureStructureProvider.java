package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.multiblock.MultiblockDefinition;
import com.halfsword.ultratech.multiblock.MultiblockPatternEntry;
import com.halfsword.ultratech.multiblock.MultiblockRegistry;
import com.halfsword.ultratech.multiblock.MultiblockRequirement;
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public final class ModSciFiMegastructureStructureProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModSciFiMegastructureStructureProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "multiblock_structures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        CompletableFuture<?>[] futures = new CompletableFuture<?>[SciFiMegastructureKind.values().length];
        int index = 0;
        for (SciFiMegastructureKind kind : SciFiMegastructureKind.values()) {
            futures[index++] = save(output, kind, MultiblockRegistry.scifiMegastructureDefinition(kind));
        }
        return CompletableFuture.allOf(futures);
    }

    private CompletableFuture<?> save(CachedOutput output, SciFiMegastructureKind kind, MultiblockDefinition definition) {
        JsonObject root = new JsonObject();
        root.addProperty("id", definition.id().toString());
        root.addProperty("name", kind.enName());
        root.addProperty("name_zh", kind.zhName());
        root.addProperty("tier", kind.tier().id());
        root.addProperty("research_stage", kind.researchStage());
        root.addProperty("minimum_physical_volume", kind.width() * kind.depth() * kind.height());
        if (kind.requiredKnowledge() != null) root.addProperty("requires_completion", kind.requiredKnowledge());
        JsonObject dimensions = new JsonObject();
        dimensions.addProperty("width", kind.width());
        dimensions.addProperty("depth", kind.depth());
        dimensions.addProperty("height", kind.height());
        root.add("dimensions", dimensions);
        JsonObject operation = new JsonObject();
        operation.addProperty("fe_per_tick", kind.fePerTick());
        operation.addProperty("liquid_helium_mb_per_tick", kind.coolantPerTick());
        operation.addProperty("process_ticks", kind.processTicks());
        operation.addProperty("output_fe_per_tick", kind.outputFePerTick());
        root.add("operation", operation);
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
        return "UltraTech Sci-Fi Megastructure Definitions";
    }
}
