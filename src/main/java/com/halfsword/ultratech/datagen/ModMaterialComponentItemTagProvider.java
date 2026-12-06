package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.AlloyMaterial;
import com.halfsword.ultratech.content.CasingMaterial;
import com.halfsword.ultratech.content.FastenerMaterial;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public class ModMaterialComponentItemTagProvider implements DataProvider {
    private final PackOutput output;

    public ModMaterialComponentItemTagProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        Set<String> materialIds = new HashSet<>();
        NativeMetal.METALS.forEach(metal -> materialIds.add(metal.id()));
        AlloyMaterial.ALLOYS.forEach(alloy -> materialIds.add(alloy.id()));

        Set<String> existingScrewTags = new HashSet<>();
        FastenerMaterial.MATERIALS.forEach(material -> existingScrewTags.add(material.id()));
        CasingMaterial.MATERIALS.forEach(material -> existingScrewTags.add(material.id()));

        for (String id : materialIds) {
            saveComponentTag(futures, cache, "ingots", id, AlloyComponent.INGOT);
            saveComponentTag(futures, cache, "plates", id, AlloyComponent.PLATE);
            saveComponentTag(futures, cache, "rods", id, AlloyComponent.ROD);
            saveComponentTag(futures, cache, "gears", id, AlloyComponent.GEAR);
            saveComponentTag(futures, cache, "rings", id, AlloyComponent.RING);
            saveComponentTag(futures, cache, "casings", id, AlloyComponent.CASING);
            saveComponentTag(futures, cache, "cables", id, AlloyComponent.CABLE);
            futures.add(saveTag(cache, "future/blocks/" + id, List.of(itemId(ModBlocks.MATERIAL_BLOCKS.get(id).get()))));
            if (!existingScrewTags.contains(id)) {
                saveComponentTag(futures, cache, "screws", id, AlloyComponent.SCREW);
            }
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void saveComponentTag(List<CompletableFuture<?>> futures, CachedOutput cache, String family,
                                  String materialId, AlloyComponent component) {
        ItemLike item = ModItems.MATERIAL_COMPONENT_ITEMS.get(materialId).get(component).get();
        futures.add(saveTag(cache, "future/" + family + "/" + materialId, List.of(itemId(item))));
    }

    private String itemId(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).toString();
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
        return "UltraTech Material Component Item Tags";
    }
}
