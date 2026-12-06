package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.OreHost;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public class ModOreWorldGenProvider implements DataProvider {
    private final PackOutput output;

    public ModOreWorldGenProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            saveDimensionSet(futures, cache, metal, "overworld", "#minecraft:is_overworld", metal.overworldCount(), metal.minY(), metal.maxY());
            saveDimensionSet(futures, cache, metal, "nether", "#minecraft:is_nether", metal.netherCount(), 8, 120);
            saveDimensionSet(futures, cache, metal, "end", "#minecraft:is_end", metal.endCount(), 0, 80);
        }
        savePetroleumWorldgen(futures, cache);
        saveRubberTreeWorldgen(futures, cache);
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void saveRubberTreeWorldgen(List<CompletableFuture<?>> futures, CachedOutput cache) {
        futures.add(save(cache, "worldgen/configured_feature", "rubber_tree", rubberTreeConfiguredFeature()));
        futures.add(save(cache, "worldgen/placed_feature", "rubber_tree_swamp", vegetationPlacedFeature("rubber_tree", 4)));
        futures.add(save(cache, "worldgen/placed_feature", "rubber_tree_forest", vegetationPlacedFeature("rubber_tree", 1)));
        futures.add(saveBiomeModifier(cache, "rubber_tree_swamp", "rubber_tree_swamp", "minecraft:swamp", "vegetal_decoration"));
        futures.add(saveBiomeModifier(cache, "rubber_tree_forest", "rubber_tree_forest", "#minecraft:is_forest", "vegetal_decoration"));
    }

    private void savePetroleumWorldgen(List<CompletableFuture<?>> futures, CachedOutput cache) {
        savePetroleumVein(futures, cache, "crude_oil_vein", ModFluids.FLUID_SETS.get("crude_oil").block.get(), 7, 6, 10, 60,
                "#minecraft:is_overworld", "underground_ores");
        savePetroleumVein(futures, cache, "crude_oil_vein_ocean", ModFluids.FLUID_SETS.get("crude_oil").block.get(), 12, 8, 10, 60,
                "#minecraft:is_ocean", "underground_ores");
        savePetroleumVein(futures, cache, "crude_oil_vein_beach", ModFluids.FLUID_SETS.get("crude_oil").block.get(), 10, 7, 10, 60,
                "#minecraft:is_beach", "underground_ores");
        savePetroleumVein(futures, cache, "heavy_oil_vein_ocean", ModFluids.FLUID_SETS.get("heavy_crude_oil").block.get(), 8, 7, 10, 50,
                "#minecraft:is_ocean", "underground_ores");
        savePetroleumVein(futures, cache, "heavy_oil_vein_swamp", ModFluids.FLUID_SETS.get("heavy_crude_oil").block.get(), 8, 7, 10, 50,
                "minecraft:swamp", "underground_ores");
        savePetroleumOre(futures, cache, "oil_sand_ore_badlands", ModBlocks.OIL_SAND_ORE.get(), 10, 9, 10, 80,
                "#minecraft:is_badlands");
        savePetroleumOre(futures, cache, "oil_shale_ore_overworld", ModBlocks.OIL_SHALE_ORE.get(), 6, 8, 10, 80,
                "#minecraft:is_overworld");
        savePetroleumOre(futures, cache, "oil_shale_ore_badlands", ModBlocks.OIL_SHALE_ORE.get(), 9, 9, 10, 80,
                "#minecraft:is_badlands");
        savePetroleumOre(futures, cache, "oil_shale_ore_ocean", ModBlocks.OIL_SHALE_ORE.get(), 9, 9, 10, 80,
                "#minecraft:is_ocean");

        futures.add(save(cache, "worldgen/configured_feature", "crude_oil_lake", lakeFeature(ModFluids.FLUID_SETS.get("crude_oil").block.get())));
        futures.add(save(cache, "worldgen/placed_feature", "crude_oil_lake", lakePlacedFeature("crude_oil_lake", 30)));
        futures.add(saveBiomeModifier(cache, "crude_oil_lake_desert", "crude_oil_lake", "minecraft:desert", "lakes"));
        futures.add(saveBiomeModifier(cache, "crude_oil_lake_ocean", "crude_oil_lake", "#minecraft:is_ocean", "lakes"));
    }

    private void savePetroleumOre(List<CompletableFuture<?>> futures, CachedOutput cache, String name, Block block,
                                  int count, int size, int minY, int maxY, String biome) {
        futures.add(save(cache, "worldgen/configured_feature", name, petroleumOreConfiguredFeature(block, size)));
        futures.add(save(cache, "worldgen/placed_feature", name, placedFeature(name, count, minY, maxY)));
        futures.add(saveBiomeModifier(cache, name, biome));
    }

    private void savePetroleumVein(List<CompletableFuture<?>> futures, CachedOutput cache, String name, Block block,
                                   int count, int size, int minY, int maxY, String biome, String step) {
        futures.add(save(cache, "worldgen/configured_feature", name, petroleumOreConfiguredFeature(block, size)));
        futures.add(save(cache, "worldgen/placed_feature", name, placedFeature(name, count, minY, maxY)));
        futures.add(saveBiomeModifier(cache, name, name, biome, step));
    }

    private void saveDimensionSet(List<CompletableFuture<?>> futures, CachedOutput cache, NativeMetal metal,
                                  String dimension, String biomeTag, int count, int minY, int maxY) {
        String name = "ore_" + metal.id() + "_" + dimension;
        futures.add(save(cache, "worldgen/configured_feature", name, configuredFeature(metal, dimension)));
        futures.add(save(cache, "worldgen/placed_feature", name, placedFeature(name, count, minY, maxY)));
        futures.add(saveBiomeModifier(cache, name, biomeTag));
    }

    private JsonObject configuredFeature(NativeMetal metal, String dimension) {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:ore");
        JsonObject config = new JsonObject();
        config.addProperty("discard_chance_on_air_exposure", 0.0F);
        config.addProperty("size", Math.max(3, dimension.equals("overworld") ? metal.veinSize() : metal.veinSize() - 2));
        JsonArray targets = new JsonArray();

        if (dimension.equals("overworld")) {
            targets.add(tagTarget("minecraft:stone_ore_replaceables", ModBlocks.ORE_BLOCKS.get(metal.id()).get(OreHost.OVERWORLD_STONE).get()));
            targets.add(tagTarget("minecraft:deepslate_ore_replaceables", ModBlocks.ORE_BLOCKS.get(metal.id()).get(OreHost.DEEPSLATE).get()));
        } else if (dimension.equals("nether")) {
            targets.add(blockTarget("minecraft:netherrack", ModBlocks.ORE_BLOCKS.get(metal.id()).get(OreHost.NETHERRACK).get()));
        } else {
            targets.add(blockTarget("minecraft:end_stone", ModBlocks.ORE_BLOCKS.get(metal.id()).get(OreHost.END_STONE).get()));
        }

        config.add("targets", targets);
        root.add("config", config);
        return root;
    }

    private JsonObject petroleumOreConfiguredFeature(Block result, int size) {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:ore");
        JsonObject config = new JsonObject();
        config.addProperty("discard_chance_on_air_exposure", 0.0F);
        config.addProperty("size", Math.max(3, size));
        JsonArray targets = new JsonArray();
        targets.add(tagTarget("minecraft:stone_ore_replaceables", result));
        targets.add(tagTarget("minecraft:deepslate_ore_replaceables", result));
        targets.add(blockTarget("minecraft:granite", result));
        targets.add(blockTarget("minecraft:andesite", result));
        targets.add(blockTarget("minecraft:diorite", result));
        targets.add(blockTarget("minecraft:gravel", result));
        targets.add(blockTarget("minecraft:sand", result));
        targets.add(blockTarget("minecraft:sandstone", result));
        targets.add(blockTarget("minecraft:red_sand", result));
        targets.add(blockTarget("minecraft:red_sandstone", result));
        config.add("targets", targets);
        root.add("config", config);
        return root;
    }

    private JsonObject rubberTreeConfiguredFeature() {
        JsonObject root = new JsonObject();
        root.addProperty("type", UltraTech.id("rubber_tree").toString());
        root.add("config", new JsonObject());
        return root;
    }

    private JsonObject lakeFeature(Block fluidBlock) {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:lake");
        JsonObject config = new JsonObject();
        config.add("fluid", simpleStateProvider(fluidBlock));
        config.add("barrier", simpleStateProvider(net.minecraft.world.level.block.Blocks.STONE));
        root.add("config", config);
        return root;
    }

    private JsonObject simpleStateProvider(Block block) {
        JsonObject provider = new JsonObject();
        provider.addProperty("type", "minecraft:simple_state_provider");
        provider.add("state", blockState(block));
        return provider;
    }

    private JsonObject tagTarget(String tag, Block result) {
        JsonObject target = new JsonObject();
        JsonObject predicate = new JsonObject();
        predicate.addProperty("predicate_type", "minecraft:tag_match");
        predicate.addProperty("tag", tag);
        target.add("target", predicate);
        target.add("state", blockState(result));
        return target;
    }

    private JsonObject blockTarget(String block, Block result) {
        JsonObject target = new JsonObject();
        JsonObject predicate = new JsonObject();
        predicate.addProperty("predicate_type", "minecraft:block_match");
        predicate.addProperty("block", block);
        target.add("target", predicate);
        target.add("state", blockState(result));
        return target;
    }

    private JsonObject blockState(Block block) {
        JsonObject state = new JsonObject();
        state.addProperty("Name", BuiltInRegistries.BLOCK.getKey(block).toString());
        return state;
    }

    private JsonObject placedFeature(String configuredName, int count, int minY, int maxY) {
        JsonObject root = new JsonObject();
        root.addProperty("feature", UltraTech.id(configuredName).toString());
        JsonArray placement = new JsonArray();

        JsonObject countPlacement = new JsonObject();
        countPlacement.addProperty("type", "minecraft:count");
        countPlacement.addProperty("count", Math.max(1, count));
        placement.add(countPlacement);

        JsonObject inSquare = new JsonObject();
        inSquare.addProperty("type", "minecraft:in_square");
        placement.add(inSquare);

        JsonObject heightRange = new JsonObject();
        heightRange.addProperty("type", "minecraft:height_range");
        JsonObject height = new JsonObject();
        height.addProperty("type", "minecraft:uniform");
        height.add("min_inclusive", absoluteY(minY));
        height.add("max_inclusive", absoluteY(maxY));
        heightRange.add("height", height);
        placement.add(heightRange);

        JsonObject biome = new JsonObject();
        biome.addProperty("type", "minecraft:biome");
        placement.add(biome);

        root.add("placement", placement);
        return root;
    }

    private JsonObject absoluteY(int y) {
        JsonObject object = new JsonObject();
        object.addProperty("absolute", y);
        return object;
    }

    private CompletableFuture<?> saveBiomeModifier(CachedOutput cache, String name, String biomeTag) {
        return saveBiomeModifier(cache, name, name, biomeTag, "underground_ores");
    }

    private CompletableFuture<?> saveBiomeModifier(CachedOutput cache, String name, String featureName, String biomeTag, String step) {
        JsonObject modifier = new JsonObject();
        modifier.addProperty("type", "forge:add_features");
        modifier.addProperty("biomes", biomeTag);
        modifier.addProperty("features", UltraTech.id(featureName).toString());
        modifier.addProperty("step", step);
        Path path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(UltraTech.MODID)
                .resolve("forge")
                .resolve("biome_modifier")
                .resolve(name + ".json");
        return DataProvider.saveStable(cache, modifier, path);
    }

    private JsonObject lakePlacedFeature(String configuredName, int rarity) {
        JsonObject root = new JsonObject();
        root.addProperty("feature", UltraTech.id(configuredName).toString());
        JsonArray placement = new JsonArray();

        JsonObject rarityPlacement = new JsonObject();
        rarityPlacement.addProperty("type", "minecraft:rarity_filter");
        rarityPlacement.addProperty("chance", Math.max(1, rarity));
        placement.add(rarityPlacement);

        JsonObject inSquare = new JsonObject();
        inSquare.addProperty("type", "minecraft:in_square");
        placement.add(inSquare);

        JsonObject heightmap = new JsonObject();
        heightmap.addProperty("type", "minecraft:heightmap");
        heightmap.addProperty("heightmap", "WORLD_SURFACE_WG");
        placement.add(heightmap);

        JsonObject biome = new JsonObject();
        biome.addProperty("type", "minecraft:biome");
        placement.add(biome);

        root.add("placement", placement);
        return root;
    }

    private JsonObject vegetationPlacedFeature(String configuredName, int count) {
        JsonObject root = new JsonObject();
        root.addProperty("feature", UltraTech.id(configuredName).toString());
        JsonArray placement = new JsonArray();

        JsonObject countPlacement = new JsonObject();
        countPlacement.addProperty("type", "minecraft:count");
        countPlacement.addProperty("count", count);
        placement.add(countPlacement);

        JsonObject inSquare = new JsonObject();
        inSquare.addProperty("type", "minecraft:in_square");
        placement.add(inSquare);

        JsonObject heightmap = new JsonObject();
        heightmap.addProperty("type", "minecraft:heightmap");
        heightmap.addProperty("heightmap", "MOTION_BLOCKING");
        placement.add(heightmap);

        JsonObject biome = new JsonObject();
        biome.addProperty("type", "minecraft:biome");
        placement.add(biome);

        root.add("placement", placement);
        return root;
    }

    private CompletableFuture<?> save(CachedOutput cache, String folder, String name, JsonObject json) {
        Path path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(UltraTech.MODID)
                .resolve(folder)
                .resolve(name + ".json");
        return DataProvider.saveStable(cache, json, path);
    }

    @Override
    public String getName() {
        return "UltraTech Ore Worldgen";
    }
}
