package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/**
 * Publishes the insulated 3x3x3 molten-salt electrolytic furnace pattern for
 * the handbook, wiki, and external building planners.
 */
public final class ModElectrochemistryStructureProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModElectrochemistryStructureProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "multiblock_structures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        JsonObject root = new JsonObject();
        root.addProperty("id", "ultratech:molten_salt_electrolytic_cell");
        root.addProperty("name", "Molten Salt Electrolytic Furnace");
        root.addProperty("name_zh", "Melting salt electric furnaces");
        root.addProperty("tier", "elite");
        root.addProperty("temperature_requirement_c", 800);

        JsonObject dimensions = new JsonObject();
        dimensions.addProperty("width", 3);
        dimensions.addProperty("depth", 3);
        dimensions.addProperty("height", 3);
        root.add("dimensions", dimensions);

        JsonArray blocks = new JsonArray();
        for (int y = 0; y < 3; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = 0; z < 3; z++) {
                    JsonObject entry = new JsonObject();
                    entry.addProperty("x", x);
                    entry.addProperty("y", y);
                    entry.addProperty("z", z);
                    if (x == 0 && y == 0 && z == 0) {
                        entry.addProperty("type", "controller");
                    } else if (x == -1 && y == 2 && z == 1) {
                        entry.addProperty("type", "component");
                        entry.addProperty("component", "machine_vent");
                    } else if (x == 1 && y == 2 && z == 1) {
                        entry.addProperty("type", "component");
                        entry.addProperty("component", "machine_circuitry");
                    } else {
                        entry.addProperty("type", "insulated_casing");
                        entry.addProperty("allow_reinforced_casing", true);
                    }
                    blocks.add(entry);
                }
            }
        }
        root.add("blocks", blocks);

        Path path = pathProvider.json(UltraTech.id("molten_salt_electrolytic_cell"));
        return DataProvider.saveStable(output, root, path);
    }

    @Override
    public String getName() {
        return "UltraTech Electrochemistry Structure Definitions";
    }
}
