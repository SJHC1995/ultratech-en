package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.OreHost;
import com.halfsword.ultratech.content.PlanetaryResource;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public class ModOreBlockTagProvider implements DataProvider {
    private final PackOutput output;

    public ModOreBlockTagProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<String> pickaxeBlocks = new ArrayList<>();
        Map<NativeMetal.MiningTier, List<String>> tierBlocks = new EnumMap<>(NativeMetal.MiningTier.class);
        for (NativeMetal.MiningTier tier : NativeMetal.MiningTier.values()) {
            tierBlocks.put(tier, new ArrayList<>());
        }

        for (NativeMetal metal : NativeMetal.METALS) {
            addBlock(ModBlocks.RAW_BLOCKS.get(metal.id()).get(), pickaxeBlocks, tierBlocks.get(metal.miningTier()));
            for (OreHost host : OreHost.values()) {
                addBlock(ModBlocks.ORE_BLOCKS.get(metal.id()).get(host).get(), pickaxeBlocks, tierBlocks.get(metal.miningTier()));
            }
        }
        ModBlocks.MATERIAL_BLOCKS.values().forEach(block -> addBlock(block.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE)));
        // The bundle already requires a correct tool; without this tag no pickaxe can harvest it.
        pickaxeBlocks.add(BuiltInRegistries.BLOCK.getKey(ModBlocks.CONDUIT_BUNDLE.get()).toString());
        pickaxeBlocks.add(BuiltInRegistries.BLOCK.getKey(ModBlocks.CENTRIFUGE_HEAD.get()).toString());
        pickaxeBlocks.add(BuiltInRegistries.BLOCK.getKey(ModBlocks.INDUSTRIAL_PROCESS_MACHINES
                .get("uranium_gas_centrifuge").get()).toString());
        for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
            addBlock(ModBlocks.PLANETARY_SURFACE_BLOCKS.get(planet.id()).get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
            addBlock(ModBlocks.PLANETARY_RESOURCE_ORES.get(planet.id()).get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        }
        addBlock(ModBlocks.VENUSIAN_SEDIMENTARY_ROCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VENUSIAN_VOLCANIC_ROCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VENUSIAN_BASALT.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VENUSIAN_SOLIDIFIED_LAVA.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VENUSIAN_SULFUR_DEPOSIT.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VENUSIAN_IRON_OXIDE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VENUSIAN_HEAT_RESISTANT_ALLOY_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.VENUSIAN_SULFIDE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VENUSIAN_COPPER_TIN_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VENUSIAN_NICKEL_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VENUSIAN_PLATINUM_GROUP_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.VENUSIAN_IRON_NICKEL_CORE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.CERES_ICE_ROCK_MIX.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_HYDRATED_SILICATE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_CARBONATE_ROCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_SILICATE_ROCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_DENSE_SILICATE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.CERES_IRON_NICKEL_SULFIDE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.CERES_CARBONACEOUS_CHONDRITE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.CERES_AMMONIA_ICE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_CARBONATE_MINERAL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_ORGANIC_DEPOSIT.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_BRIGHT_SALT_DEPOSIT.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.CERES_MINING_OUTPOST.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.CERES_ICE_DRILL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VESTA_REGOLITH.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VESTA_BRECCIA.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VESTA_BASALT.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.VESTA_PYROXENITE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VESTA_PERIDOTITE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VESTA_DENSE_ROCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VESTA_IRON_NICKEL_ALLOY_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VESTA_CHROMIUM_COBALT_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.VESTA_TUNGSTEN_RHENIUM_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.VESTA_IRON_NICKEL_CORE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.SATURNIAN_ICE_CRUST.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.SATURNIAN_AMMONIA_ICE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.SATURNIAN_AMMONIA_ICE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.SATURNIAN_METHANE_ICE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.SATURNIAN_ILMENITE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.SATURNIAN_NICKEL_COBALT_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.URANIAN_WATER_ICE_CRUST.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.URANIAN_METHANE_ICE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.URANIAN_METHANE_ICE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.URANIAN_HELIUM3_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.URANIAN_RARE_EARTH_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.URANIAN_IRON_NICKEL_CORE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.NEPTUNIAN_NITROGEN_ICE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.NEPTUNIAN_METHANE_ICE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.NEPTUNIAN_NITROGEN_ICE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.NEPTUNIAN_METHANE_ICE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.NEPTUNIAN_PLATINUM_GROUP_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.NEPTUNIAN_IRIDIUM_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.PLUTONIAN_NITROGEN_ICE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.PLUTONIAN_METHANE_ICE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.PLUTONIAN_WATER_ICE_ROCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.PLUTONIAN_CARBONACEOUS_CHONDRITE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.PLUTONIAN_PLUTO_STONE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.PLUTONIAN_IRON_NICKEL_SULFIDE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.DIAMOND));
        addBlock(ModBlocks.IONIAN_SULFUR_BLOCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.IONIAN_VOLCANIC_ROCK.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.IONIAN_SULFIDE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.IONIAN_VOLCANIC_GLASS.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.OIL_SAND_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.OIL_SHALE_ORE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.STONE));
        addBlock(ModBlocks.ATMOSPHERIC_EXTRACTOR.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.MINING_ROBOT_COLLECTION_TERMINAL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_DEPLOYMENT_TERMINAL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_MONITOR_TERMINAL.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));
        addBlock(ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get(), pickaxeBlocks, tierBlocks.get(NativeMetal.MiningTier.IRON));

        List<CompletableFuture<?>> futures = new ArrayList<>();
        futures.add(saveTag(cache, "mineable/pickaxe", pickaxeBlocks));
        futures.add(saveTag(cache, "needs_stone_tool", tierBlocks.get(NativeMetal.MiningTier.STONE)));
        futures.add(saveTag(cache, "needs_iron_tool", tierBlocks.get(NativeMetal.MiningTier.IRON)));
        futures.add(saveTag(cache, "needs_diamond_tool", tierBlocks.get(NativeMetal.MiningTier.DIAMOND)));
        futures.add(saveTag(cache, "mineable/axe", List.of(
                BuiltInRegistries.BLOCK.getKey(ModBlocks.RUBBER_LOG.get()).toString(),
                BuiltInRegistries.BLOCK.getKey(ModBlocks.RUBBER_LEAVES.get()).toString()
        )));
        futures.add(saveTag(cache, "logs", List.of(BuiltInRegistries.BLOCK.getKey(ModBlocks.RUBBER_LOG.get()).toString())));
        futures.add(saveTag(cache, "leaves", List.of(BuiltInRegistries.BLOCK.getKey(ModBlocks.RUBBER_LEAVES.get()).toString())));
        futures.add(saveTag(cache, "saplings", List.of(BuiltInRegistries.BLOCK.getKey(ModBlocks.RUBBER_TREE_SAPLING.get()).toString())));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void addBlock(Block block, List<String> pickaxeBlocks, List<String> tierBlocks) {
        String id = BuiltInRegistries.BLOCK.getKey(block).toString();
        pickaxeBlocks.add(id);
        tierBlocks.add(id);
    }

    private CompletableFuture<?> saveTag(CachedOutput cache, String tagPath, List<String> values) {
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        tag.add("values", array);

        Path path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve("minecraft")
                .resolve("tags")
                .resolve("blocks")
                .resolve(tagPath + ".json");
        return DataProvider.saveStable(cache, tag, path);
    }

    @Override
    public String getName() {
        return "UltraTech Ore Block Tags";
    }
}
