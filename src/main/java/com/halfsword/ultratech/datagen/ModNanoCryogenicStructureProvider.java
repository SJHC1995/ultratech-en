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
 * Human-readable build plans for the three low-temperature multiblocks.
 */
public final class ModNanoCryogenicStructureProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModNanoCryogenicStructureProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "multiblock_structures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(
                save(output, "air_fractionation_column", "Air Fractionation Column", "Air Fractionation Column", "advanced", 6, 2, -196),
                save(output, "cryogenic_storage_tank", "Cryogenic Insulated Storage Tank", "Cryogenic Insulated Storage Tank", "elite", 4, 2, -269),
                save(output, "dilution_refrigerator", "Dilution Refrigerator", "Dilution Refrigerator", "ultimate", 5, 2, 0)
        );
    }

    private CompletableFuture<?> save(CachedOutput output, String id, String name, String nameZh, String tier,
                                      int height, int vents, int temperatureC) {
        JsonObject root = new JsonObject();
        root.addProperty("id", UltraTech.id(id).toString());
        root.addProperty("name", name);
        root.addProperty("name_zh", nameZh);
        root.addProperty("tier", tier);
        root.addProperty("temperature_requirement_c", temperatureC);
        JsonObject dimensions = new JsonObject();
        dimensions.addProperty("width", 3);
        dimensions.addProperty("depth", 3);
        dimensions.addProperty("height", height);
        root.add("dimensions", dimensions);

        JsonArray blocks = new JsonArray();
        for (int y = 0; y < height; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = 0; z < 3; z++) {
                    JsonObject entry = new JsonObject();
                    entry.addProperty("x", x);
                    entry.addProperty("y", y);
                    entry.addProperty("z", z);
                    if (x == 0 && y == 0 && z == 0) {
                        entry.addProperty("type", "controller");
                    } else if (y == height - 1 && z == 1 && (x == -1 || x == 1)) {
                        entry.addProperty("type", "component");
                        entry.addProperty("component", "machine_vent");
                    } else if (x == 0 && y == height - 1 && z == 2) {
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
        root.addProperty("required_vents", vents);
        root.add("blocks", blocks);
        Path path = pathProvider.json(UltraTech.id(id));
        return DataProvider.saveStable(output, root, path);
    }

    @Override
    public String getName() {
        return "UltraTech Nanomaterials and Cryogenic Structure Definitions";
    }
}
