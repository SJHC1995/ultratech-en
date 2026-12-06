package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Full-mode alternatives. The mod-loaded conditions make these recipes vanish
 * cleanly in Core compatibility mode; the ordinary ModRecipeProvider keeps a
 * complete local fallback route available in every installation.
 */
public final class ModIntegrationVProvider implements DataProvider {
    private final PackOutput.PathProvider recipes;

    public ModIntegrationVProvider(PackOutput output) {
        recipes = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipes");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.allOf(
                save(output, "integration_v/full/botanic_metal_infusion", "botanic_metallurgical_infuser", 16,
                        8_000, 320, List.of("botania"),
                        inputs(item("botania:mana_powder", 2), item("ultratech:infusion_substrate", 8),
                                item("ultratech:monster_essence_catalyst", 1)),
                        outputItem(ModItems.BOTANIC_METAL_SUBSTRATE.get(), 4)),
                save(output, "integration_v/full/hematic_polymer_infusion", "hematic_polymer_infuser", 17,
                        10_000, 360, List.of("bloodmagic"),
                        inputs(item("bloodmagic:weakbloodorb", 1), item("ultratech:infusion_substrate", 8),
                                item("ultratech:monster_essence_catalyst", 1)),
                        outputItem(ModItems.HEMATIC_POLYMER_SUBSTRATE.get(), 4)),
                save(output, "integration_v/full/draconic_mineral_infusion", "draconic_mineralizer", 19,
                        16_000, 400, List.of("draconicevolution", "brandonscore"),
                        inputs(item("draconicevolution:draconium_ingot", 1), item("ultratech:infusion_substrate", 8),
                                item("ultratech:monster_essence_catalyst", 1)),
                        outputItem(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 4)),
                save(output, "integration_v/full/terminal_compression", "avaritia_preform_foundry", 26,
                        600_000, 1_200, List.of("avaritia"),
                        inputs(item("avaritia:infinity_ingot", 1), tag("ultratech:route_materials/terminal_feed", 1),
                                item("ultratech:triple_domain_circuit", 2)),
                        outputItem(ModItems.INFINITY_FEEDBACK_MATRIX.get()))
        );
    }

    private CompletableFuture<?> save(CachedOutput output, String id, String machine, int stage, int fePerTick,
                                      int ticks, List<String> requiredMods, JsonArray ingredients, JsonObject result) {
        JsonObject json = new JsonObject();
        JsonArray conditions = new JsonArray();
        for (String modId : requiredMods) {
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "forge:mod_loaded");
            condition.addProperty("modid", modId);
            conditions.add(condition);
        }
        json.add("conditions", conditions);
        json.addProperty("type", UltraTech.id("industrial_process").toString());
        json.addProperty("machine", machine);
        json.add("ingredients", ingredients);
        JsonArray results = new JsonArray();
        results.add(result);
        json.add("results", results);
        json.addProperty("energy_per_tick", fePerTick);
        json.addProperty("processing_time", ticks);
        json.addProperty("unlock_stage", stage);
        json.addProperty("minimum_flops", com.halfsword.ultratech.content.StageBalanceProfile.forStage(stage)
                .minimumFloPsFor(stage));
        json.addProperty("integration_route", stage >= 26 ? "terminal_compression" : "three_domain_infusion");
        JsonArray mods = new JsonArray();
        requiredMods.forEach(mods::add);
        json.add("required_mods", mods);
        json.addProperty("compatibility_mode", "full_only");
        return DataProvider.saveStable(output, json, recipes.json(UltraTech.id(id)));
    }

    private static JsonArray inputs(JsonObject... inputs) {
        JsonArray array = new JsonArray();
        for (JsonObject input : inputs) array.add(input);
        return array;
    }

    private static JsonObject item(String id, int count) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", id);
        JsonObject entry = new JsonObject();
        entry.add("ingredient", ingredient);
        entry.addProperty("count", Math.max(1, count));
        return entry;
    }

    private static JsonObject tag(String id, int count) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("tag", id);
        JsonObject entry = new JsonObject();
        entry.add("ingredient", ingredient);
        entry.addProperty("count", Math.max(1, count));
        return entry;
    }

    private static JsonObject outputItem(ItemLike item) {
        return outputItem(item, 1);
    }

    private static JsonObject outputItem(ItemLike item, int count) {
        JsonObject result = new JsonObject();
        result.addProperty("item", BuiltInRegistries.ITEM.getKey(item.asItem()).toString());
        if (count != 1) result.addProperty("count", count);
        return result;
    }

    @Override
    public String getName() {
        return "UltraTech Integration V full-mode recipes";
    }
}
