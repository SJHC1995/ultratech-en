package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public final class ModAdvancedIndustryStructureProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModAdvancedIndustryStructureProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "multiblock_structures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(
                save(output, "microwave_sintering_furnace", "Microwave Sintering Furnace", "Microwave Sintering Furnace",
                        "elite", 3, 2, false),
                save(output, "quantum_mbe_system", "Quantum MBE System", "Quantum MBE System",
                        "singularity", 4, 2, true),
                save(output, "ceramic_high_temperature_sintering_furnace", "High-Temperature Ceramic Sintering Furnace",
                        "High-Temperature Ceramic Sintering Furnace", "elite", 3, 2, false),
                save(output, "ceramic_hot_isostatic_press", "Ceramic Hot Isostatic Press",
                        "Ceramic Hot Isostatic Press", "elite", 3, 2, true),
                save(output, "heat_pump_system", "Industrial Heat Pump System",
                        "Industrial Heat Pump System", "advanced", 3, 1, false),
                save(output, "circulating_cooling_water_system", "Circulating Cooling Water System",
                        "Circulating Cooling Water System", "advanced", 3, 2, false),
                save(output, "lunar_mining_platform", "Lunar Mining Platform",
                        "Lunar Mining Platform", "ultimate", 3, 2, false),
                save(output, "vacuum_induction_melting_furnace", "Vacuum Induction Melting Furnace",
                        "Vacuum Induction Melting Furnace", "ultimate", 3, 2, true),
                save(output, "superalloy_vacuum_arc_remelting_furnace", "Superalloy Vacuum Arc Remelting Furnace",
                        "Superalloy Vacuum Arc Remelting Furnace", "singularity", 3, 2, true),
                save(output, "electroslag_remelting_furnace", "Electroslag Remelting Furnace",
                        "Electroslag Remelting Furnace", "singularity", 3, 2, false)
        );
    }

    private CompletableFuture<?> save(CachedOutput output, String id, String name, String nameZh, String tier,
                                      int height, int vents, boolean vacuumPump) {
        JsonObject root = new JsonObject();
        root.addProperty("id", UltraTech.id(id).toString());
        root.addProperty("name", name);
        root.addProperty("name_zh", nameZh);
        root.addProperty("tier", tier);
        root.addProperty("requires_vacuum_pump", vacuumPump);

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
                        entry.addProperty("type", "machine_casing");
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
        return "UltraTech Standard, Microwave, and Quantum Structure Definitions";
    }
}
