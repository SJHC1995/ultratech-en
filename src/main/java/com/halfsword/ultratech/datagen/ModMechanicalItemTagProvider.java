package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.content.CasingMaterial;
import com.halfsword.ultratech.content.FastenerMaterial;
import com.halfsword.ultratech.content.FastenerType;
import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.SealMaterial;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public class ModMechanicalItemTagProvider implements DataProvider {
    private final PackOutput output;

    public ModMechanicalItemTagProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        for (FastenerMaterial material : FastenerMaterial.MATERIALS) {
            futures.add(saveTag(cache, "future/screws/" + material.id(), List.of(itemId(ModItems.FASTENER_ITEMS.get(material.id()).get(findFastenerType("screw")).get()))));
            futures.add(saveTag(cache, "future/fasteners/" + material.id(), fastenerValues(material)));
        }

        for (CasingMaterial material : CasingMaterial.MATERIALS) {
            FastenerMaterial fastenerMaterial = closestFastenerMaterial(material.id());
            SealMaterial sealMaterial = sealForCasing(material.id());
            futures.add(saveTag(cache, "future/screws/" + material.id(), List.of(itemId(ModItems.FASTENER_ITEMS.get(fastenerMaterial.id()).get(findFastenerType("screw")).get()))));
            futures.add(saveTag(cache, "future/sealing_rings/" + material.id(), List.of(itemId(ModItems.SEAL_ITEMS.get(sealMaterial.id()).get(PressureLevel.LEVELS.get(1)).get()))));
        }

        for (PressureLevel pressureLevel : PressureLevel.LEVELS) {
            List<String> seals = new ArrayList<>();
            for (SealMaterial material : SealMaterial.MATERIALS) {
                seals.add(itemId(ModItems.SEAL_ITEMS.get(material.id()).get(pressureLevel).get()));
            }
            futures.add(saveTag(cache, "future/seals/" + pressureLevel.id(), seals));
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private List<String> fastenerValues(FastenerMaterial material) {
        List<String> values = new ArrayList<>();
        for (FastenerType type : FastenerType.TYPES) {
            values.add(itemId(ModItems.FASTENER_ITEMS.get(material.id()).get(type).get()));
        }
        return values;
    }

    private FastenerType findFastenerType(String id) {
        return FastenerType.TYPES.stream()
                .filter(type -> type.id().equals(id))
                .findFirst()
                .orElse(FastenerType.TYPES.get(0));
    }

    private FastenerMaterial closestFastenerMaterial(String id) {
        String mapped = switch (id) {
            case "wood", "stone" -> "iron";
            case "aluminum", "beryllium", "carbon_fiber" -> "titanium";
            default -> id;
        };
        return FastenerMaterial.MATERIALS.stream()
                .filter(material -> material.id().equals(mapped))
                .findFirst()
                .orElse(FastenerMaterial.MATERIALS.get(2));
    }

    private SealMaterial sealForCasing(String id) {
        String mapped = switch (id) {
            case "wood", "stone", "copper", "iron" -> "rubber";
            case "steel", "aluminum" -> "silicone";
            case "titanium", "tungsten" -> "metal_graphite";
            case "beryllium", "carbon_fiber" -> "carbon_fiber";
            case "shadow", "quantum" -> "boron_nitride";
            case "spacetime", "cosmic" -> "silicon_carbide";
            case "nihility" -> "diamond";
            default -> "ptfe";
        };
        return SealMaterial.MATERIALS.stream()
                .filter(material -> material.id().equals(mapped))
                .findFirst()
                .orElse(SealMaterial.MATERIALS.get(0));
    }

    private String itemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private CompletableFuture<?> saveTag(CachedOutput cache, String tagPath, List<String> values) {
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        tag.add("values", array);

        Path path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve("ultratech")
                .resolve("tags")
                .resolve("items")
                .resolve(tagPath + ".json");
        return DataProvider.saveStable(cache, tag, path);
    }

    @Override
    public String getName() {
        return "UltraTech Mechanical Item Tags";
    }
}
