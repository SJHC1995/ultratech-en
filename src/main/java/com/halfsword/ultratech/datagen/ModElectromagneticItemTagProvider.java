package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.content.CircuitTier;
import com.halfsword.ultratech.content.CoilForm;
import com.halfsword.ultratech.content.CoilMaterial;
import com.halfsword.ultratech.content.MagneticCoreMaterial;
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

public class ModElectromagneticItemTagProvider implements DataProvider {
    private final PackOutput output;

    public ModElectromagneticItemTagProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (CircuitTier tier : CircuitTier.TIERS) {
            List<String> coils = new ArrayList<>();
            for (CoilMaterial material : CoilMaterial.MATERIALS) {
                if (material.stage() <= tier.stage()) {
                    for (CoilForm form : CoilForm.FORMS) {
                        addItem(ModItems.COIL_ITEMS.get(material.id()).get(form).get(), coils);
                    }
                }
            }
            futures.add(saveTag(cache, "future/coils/" + tier.id(), coils));

            List<String> cores = new ArrayList<>();
            for (MagneticCoreMaterial material : MagneticCoreMaterial.MATERIALS) {
                if (material.stage() <= tier.stage()) {
                    addItem(ModItems.MAGNETIC_CORE_ITEMS.get(material.id()).get(), cores);
                }
            }
            futures.add(saveTag(cache, "future/magnetic_cores/" + tier.id(), cores));
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void addItem(Item item, List<String> values) {
        values.add(BuiltInRegistries.ITEM.getKey(item).toString());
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
        return "UltraTech Electromagnetic Item Tags";
    }
}
