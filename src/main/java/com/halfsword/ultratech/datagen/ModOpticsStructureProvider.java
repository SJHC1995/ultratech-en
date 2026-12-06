package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public final class ModOpticsStructureProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModOpticsStructureProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "multiblock_structures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(
                save(output, "optical_glass_melting_furnace", "Optical Glass Melting Furnace", "Optical Glass Melting Furnace",
                        "elite", 4, 2, 1500),
                save(output, "optical_fiber_drawing_tower", "Optical Fiber Drawing Tower", "Optical Fiber Drawing Tower",
                        "ultimate", 6, 2, 2000)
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
                        entry.addProperty("type", "refractory_casing");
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
        return "UltraTech Optics Multiblock Structure Definitions";
    }
}
