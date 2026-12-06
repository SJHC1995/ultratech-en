package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.ExtendedAgricultureFusionCatalog;
import com.halfsword.ultratech.content.FusionProductCategory;
import com.halfsword.ultratech.content.FusionProductSpec;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Generates all conditional recipes plus a machine-readable catalogue.  The
 * catalogue is also the contract consumed by audit scripts and blog export;
 * it contains no copied third-party recipe text or numeric recipes.
 */
public final class ModExtendedAgricultureFusionProvider implements DataProvider {
    private final PackOutput.PathProvider recipePaths;
    private final PackOutput.PathProvider auditPaths;

    public ModExtendedAgricultureFusionProvider(PackOutput output) {
        recipePaths = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipes/fusion/extended_agriculture");
        auditPaths = output.createPathProvider(PackOutput.Target.DATA_PACK, "fusion_audit");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        List<CompletableFuture<?>> writes = new java.util.ArrayList<>();
        for (FusionProductSpec spec : ExtendedAgricultureFusionCatalog.products()) {
            writes.add(DataProvider.saveStable(output, recipe(spec), recipePaths.json(UltraTech.id(spec.id()))));
        }
        writes.add(DataProvider.saveStable(output, catalogue(),
                auditPaths.json(UltraTech.id("extended_agriculture_fusion_catalog"))));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private static JsonObject recipe(FusionProductSpec spec) {
        JsonObject root = new JsonObject();
        root.add("conditions", modConditions(spec.requiredMods()));
        root.addProperty("type", UltraTech.id("fusion_assembly").toString());
        root.addProperty("facility", spec.facility().id());
        root.addProperty("unlock_stage", spec.stage());
        root.addProperty("research", spec.researchId());
        JsonArray mods = new JsonArray();
        spec.requiredMods().forEach(mods::add);
        root.add("required_mods", mods);
        JsonArray ingredients = new JsonArray();
        for (String ingredientId : spec.ingredients()) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", ingredientId);
            ingredient.addProperty("count", 1);
            ingredients.add(ingredient);
        }
        root.add("ingredients", ingredients);
        JsonObject result = new JsonObject();
        result.addProperty("item", UltraTech.id(spec.id()).toString());
        root.add("result", result);
        return root;
    }

    private static JsonArray modConditions(List<String> modIds) {
        JsonArray conditions = new JsonArray();
        for (String modId : modIds) {
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "forge:mod_loaded");
            condition.addProperty("modid", modId);
            conditions.add(condition);
        }
        return conditions;
    }

    private static JsonObject catalogue() {
        JsonObject root = new JsonObject();
        root.addProperty("family", "extended_agriculture_fusion");
        root.addProperty("total_products", ExtendedAgricultureFusionCatalog.TOTAL_PRODUCTS);
        root.addProperty("isolation_contract",
                "No input or output may reference the pre-existing magic_fusion or tech_fusion product families.");
        JsonObject expected = new JsonObject();
        expected.addProperty(FusionProductCategory.ESSENCE_CROP.id(), 140);
        expected.addProperty(FusionProductCategory.SINGULARITY_TERMINAL.id(), 110);
        expected.addProperty(FusionProductCategory.WORKTABLE_COMPONENT.id(), 100);
        expected.addProperty(FusionProductCategory.CROSS_MOD_PROCESS.id(), 80);
        expected.addProperty(FusionProductCategory.MACHINE_DEVICE.id(), 50);
        expected.addProperty(FusionProductCategory.CONSUMABLE_CATALYST.id(), 32);
        root.add("expected_category_counts", expected);
        JsonArray products = new JsonArray();
        for (FusionProductSpec spec : ExtendedAgricultureFusionCatalog.products()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("id", spec.id());
            entry.addProperty("item", UltraTech.id(spec.id()).toString());
            entry.addProperty("category", spec.category().id());
            entry.addProperty("facility", spec.facility().id());
            entry.addProperty("stage", spec.stage());
            entry.addProperty("research", spec.researchId());
            entry.addProperty("name_en", spec.englishName());
            entry.addProperty("name_zh", spec.chineseName());
            entry.addProperty("industrial_use", spec.purpose());
            JsonArray mods = new JsonArray();
            spec.requiredMods().forEach(mods::add);
            entry.add("required_mods", mods);
            JsonArray ingredients = new JsonArray();
            spec.ingredients().forEach(ingredients::add);
            entry.add("inputs", ingredients);
            products.add(entry);
        }
        root.add("products", products);
        return root;
    }

    @Override
    public String getName() {
        return "UltraTech Extended Crafting / Mystical Agriculture fusion catalogue";
    }
}
