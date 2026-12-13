package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.ConduitBundleBlock;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.OreHost;
import com.halfsword.ultratech.content.PlanetaryResource;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.content.StorageBoxTier;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public class ModLootProvider implements DataProvider {
    private final PackOutput.PathProvider blockLootPathProvider;

    public ModLootProvider(PackOutput output) {
        this.blockLootPathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "loot_tables/blocks");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        easterEggLoot(futures, output);
        dropSelf(futures, output, ModBlocks.BASIC_CRUSHER.get());
        dropSelf(futures, output, ModBlocks.ARTIFACT_ANALYSIS_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.RUINS_DETECTOR.get());
        ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.SCIFI_MEGASTRUCTURE_CONTROLLERS.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.SCIFI_CONCEPT_MACHINES.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.COSMIC_MEGAMACHINES.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.SUPERCONDUCTING_LINKS.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.SPIRAL_AUXILIARIES.values().forEach(block -> dropSelf(futures, output, block.get()));
        dropSelf(futures, output, ModBlocks.WEATHERED_METAL_BLOCK.get());
        dropSelf(futures, output, ModBlocks.WEATHERED_GLASS.get());
        dropSelf(futures, output, ModBlocks.ANCIENT_STEEL.get());
        dropSelf(futures, output, ModBlocks.ANCIENT_CIRCUITRY.get());
        dropSelf(futures, output, ModBlocks.ANCIENT_CORE.get());
        dropSelf(futures, output, ModBlocks.ANCIENT_LOCKED_DOOR.get());
        dropSelf(futures, output, ModBlocks.COMPUTE_BROADCAST_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.INFERENCE_COMPUTE_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PROBE_LAUNCH_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PROBE_MONITOR_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PROBE_TRANSCEIVER_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.MINING_ROBOT_COLLECTION_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.SPACE_COMPUTE_STATION_LAUNCH_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.SPACE_COMPUTE_STATION_MONITOR_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PLANET_GROUND_TRANSFER_STATION_DEPLOY_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PLANET_GROUND_TRANSFER_STATION_MONITOR_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PLANET_ORBIT_TRANSFER_STATION_DEPLOY_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.PLANET_ORBIT_TRANSFER_STATION_MONITOR_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_DEPLOYMENT_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_MONITOR_TERMINAL.get());
        dropSelf(futures, output, ModBlocks.VIRTUAL_RESOURCE_CONVERTER.get());
        ModBlocks.RESEARCH_TERMINAL_BLOCKS.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.FUSION_ASSEMBLY_WORKBENCHES.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.INDUSTRIAL_PROCESS_MACHINES.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.HYDRAULIC_PIPE_BLOCKS.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.HYDRAULIC_DEVICE_BLOCKS.values().forEach(block -> dropSelf(futures, output, block.get()));
        ModBlocks.PNEUMATIC_PIPE_BLOCKS.values().forEach(block -> dropSelf(futures, output, block.get()));
        dropSelf(futures, output, ModBlocks.MULTIBLOCK_BLAST_FURNACE_CONTROLLER.get());
        dropSelf(futures, output, ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get());
        dropSelf(futures, output, ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get());
        dropSelf(futures, output, ModBlocks.MULTIBLOCK_ENERGY_PORT.get());
        dropSelf(futures, output, ModBlocks.MULTIBLOCK_FLUID_PORT.get());
        dropSelf(futures, output, ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get());
        for (MultiblockTier tier : MultiblockTier.valuesList()) {
            for (MultiblockComponentType componentType : MultiblockComponentType.values()) {
                dropSelf(futures, output, ModBlocks.multiblockComponent(tier, componentType).get());
            }
            for (MultiblockPortType portType : MultiblockPortType.values()) {
                dropSelf(futures, output, ModBlocks.multiblockPort(tier, portType).get());
            }
        }
        dropSelf(futures, output, ModBlocks.POWER_MONITOR.get());
        dropSelf(futures, output, ModBlocks.KINETIC_OUTPUT_SHAFT.get());
        dropSelf(futures, output, ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get());
        dropSelf(futures, output, ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get());
        dropSelf(futures, output, ModBlocks.STRAIN_ENERGY_PIPE.get());
        dropSelf(futures, output, ModBlocks.REINFORCED_STRAIN_ENERGY_PIPE.get());
        dropSelf(futures, output, ModBlocks.RESONANT_STRAIN_ENERGY_PIPE.get());
        dropSelf(futures, output, ModBlocks.ADVANCED_KINETIC_BUFFER.get());
        for (FluidTankTier tier : FluidTankTier.TIERS) {
            dropSelf(futures, output, ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get());
        }
        conduitBundleLoot(futures, output);
        for (StorageBoxTier tier : StorageBoxTier.TIERS) {
            dropSelf(futures, output, ModBlocks.STORAGE_BOX_BLOCKS.get(tier.id()).get());
        }
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_BLOCK.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_STAIRS.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_SLAB.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_FENCE.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_FENCE_GATE.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_BUTTON.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_PRESSURE_PLATE.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_TRAPDOOR.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_STEEL_DOOR.get(), "half", "lower");

        nativeOreLoot(futures, output);
        lunarLoot(futures, output);
        martianLoot(futures, output);
        mercurianLoot(futures, output);
        venusianLoot(futures, output);
        ceresLoot(futures, output);
        vestaLoot(futures, output);
        outerPlanetLoot(futures, output);
        petroleumLoot(futures, output);
        planetaryResourceLoot(futures, output);
        materialBlockLoot(futures, output);
        stageMachineLoot(futures, output);

        crop(futures, output, ModBlocks.INDUSTRIAL_HEMP_CROP.get(), ModBlocks.INDUSTRIAL_HEMP_SEEDS.get(), ModItems.INDUSTRIAL_HEMP_FIBER.get(), true);
        crop(futures, output, ModBlocks.SORGHUM_CROP.get(), ModBlocks.SORGHUM_SEEDS.get(), ModItems.SORGHUM.get(), true);
        crop(futures, output, ModBlocks.BLUEBERRY_CROP.get(), ModBlocks.BLUEBERRY_SEEDS.get(), ModItems.BLUEBERRY.get(), false);
        crop(futures, output, ModBlocks.CALENDULA_CROP.get(), ModBlocks.CALENDULA_SEEDS.get(), ModItems.CALENDULA.get(), false);
        crop(futures, output, ModBlocks.RUBBER_TREE_CROP.get(), ModBlocks.RUBBER_TREE_SEEDS.get(), ModItems.RUBBER_TREE_FRUIT.get(), true);
        rubberTreeLoot(futures, output);
        crop(futures, output, ModBlocks.OIL_PALM_CROP.get(), ModBlocks.OIL_PALM_SEEDS.get(), ModItems.OIL_PALM_FRUIT.get(), true);
        crop(futures, output, ModBlocks.CASTOR_CROP.get(), ModBlocks.CASTOR_SEEDS.get(), ModItems.CASTOR_BEAN.get(), false);
        crop(futures, output, ModBlocks.SISAL_CROP.get(), ModBlocks.SISAL_SEEDS.get(), ModItems.SISAL_BUNDLE.get(), true);
        crop(futures, output, ModBlocks.JOJOBA_CROP.get(), ModBlocks.JOJOBA_SEEDS.get(), ModItems.JOJOBA_BEAN.get(), false);

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void easterEggLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.STEAM_CACTUS.get());
        dropSelf(futures, output, ModBlocks.CHARRED_CACTUS.get());
        twoItemDrops(futures, output, ModBlocks.BUGGED_MACHINE.get(), ModItems.NOT_FOUND_INGOT.get(), ModItems.SEGMENTATION_FAULT_INGOT.get());
        save(futures, output, ModBlocks.LEGACY_TECH_WRECK.get(), singlePool(itemName(ModItems.OLD_VERSION_PART.get())));
        dropSelf(futures, output, ModBlocks.WILD_CALCULATOR.get());
        dropSelf(futures, output, ModBlocks.CAT_ORE_BLOCK.get());
        dropSelf(futures, output, ModBlocks.CAT_PAW_PRINT.get());
        dropSelf(futures, output, ModBlocks.MANTLE_CARGO_CRATE.get());
        dropSelf(futures, output, ModBlocks.INDUSTRIAL_RUIN_CONSOLE.get());
        dropSelf(futures, output, ModBlocks.RUSTY_SAFE.get());
        dropSelf(futures, output, ModBlocks.ABANDONED_MINING_ROBOT.get());
    }

    private void rubberTreeLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.RUBBER_LOG.get());
        save(futures, output, ModBlocks.RUBBER_TREE_SAPLING.get(), singlePool(itemName(ModBlocks.RUBBER_TREE_SEEDS.get())));

        JsonObject leaves = new JsonObject();
        leaves.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        pools.add(pool(itemName(ModBlocks.RUBBER_TREE_SEEDS.get()), randomChanceCondition(0.06F)));
        leaves.add("pools", pools);
        save(futures, output, ModBlocks.RUBBER_LEAVES.get(), leaves);
    }

    private void dropSelf(List<CompletableFuture<?>> futures, CachedOutput output, Block block) {
        save(futures, output, block, singlePool(itemName(block)));
    }

    private void dropSelf(List<CompletableFuture<?>> futures, CachedOutput output, Block block, String property, String value) {
        JsonObject table = singlePool(itemName(block));
        JsonObject condition = blockStateCondition(block, property, value);
        table.getAsJsonArray("pools").get(0).getAsJsonObject().getAsJsonArray("conditions").add(condition);
        save(futures, output, block, table);
    }

    private void twoItemDrops(List<CompletableFuture<?>> futures, CachedOutput output, Block block, ItemLike first, ItemLike second) {
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        pools.add(pool(itemName(first.asItem())));
        pools.add(pool(itemName(second.asItem())));
        table.add("pools", pools);
        save(futures, output, block, table);
    }


    private void stageMachineLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        ModBlocks.STAGE_MACHINES.values().forEach(block -> dropSelf(futures, output, block.get()));
    }

    private void materialBlockLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        ModBlocks.MATERIAL_BLOCKS.values().forEach(block -> dropSelf(futures, output, block.get()));
    }

    private void nativeOreLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        for (NativeMetal metal : NativeMetal.METALS) {
            dropSelf(futures, output, ModBlocks.RAW_BLOCKS.get(metal.id()).get());
            String rawOreName = itemName(ModItems.RAW_ORES.get(metal.id()).get());
            for (OreHost host : OreHost.values()) {
                save(futures, output, ModBlocks.ORE_BLOCKS.get(metal.id()).get(host).get(), singlePool(rawOreName));
            }
        }
    }

    private void lunarLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.LIGHT_REGOLITH.get());
        save(futures, output, ModBlocks.FRACTURED_LUNAR_REGOLITH.get(), singlePool(itemName(ModItems.MOON_ROCK_FRAGMENT.get())));
        dropSelf(futures, output, ModBlocks.LUNAR_BASALT.get());
        dropSelf(futures, output, ModBlocks.ANORTHOSITE.get());
        dropSelf(futures, output, ModBlocks.GABBRO.get());
        dropSelf(futures, output, ModBlocks.PERIDOTITE.get());
        dropSelf(futures, output, ModBlocks.PYROXENITE.get());
        dropSelf(futures, output, ModBlocks.MOLTEN_IRON_NICKEL.get());
        dropSelf(futures, output, ModBlocks.SOLID_IRON_NICKEL_CORE.get());
        save(futures, output, ModBlocks.KREEP_ROCK.get(), singlePool(itemName(ModItems.LUNAR_KREEP_SAMPLE.get())));
        dropSelf(futures, output, ModBlocks.LUNAR_COBALT_ORE.get());
        dropSelf(futures, output, ModBlocks.LUNAR_NICKEL_ORE.get());
        dropSelf(futures, output, ModBlocks.OLIVINE_ORE.get());
        dropSelf(futures, output, ModBlocks.PYROXENE_ORE.get());
        dropSelf(futures, output, ModBlocks.WATER_ICE.get());
        save(futures, output, ModBlocks.IRON_NICKEL_ALLOY_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
        dropSelf(futures, output, ModBlocks.OXYGEN_GENERATOR.get());
        dropSelf(futures, output, ModBlocks.ATMOSPHERIC_EXTRACTOR.get());
        dropSelf(futures, output, ModBlocks.LUNAR_HEATER.get());
        dropSelf(futures, output, ModBlocks.LUNAR_COOLER.get());
        dropSelf(futures, output, ModBlocks.SEALED_LUNAR_BASE_BLOCK.get());
    }

    private void martianLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.MARTIAN_REGOLITH.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_SOIL.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_SEDIMENTARY_ROCK.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_BASALT.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_VOLCANIC_GLASS.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_PUMICE.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_HEMATITE_ORE.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_GYPSUM.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_HYDRATED_MINERALS.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_DRY_ICE.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_SULFIDE_ORE.get());
        dropSelf(futures, output, ModBlocks.MARTIAN_IRON_NICKEL_CORE_ORE.get());
    }

    private void mercurianLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.MERCURIAN_REGOLITH.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_BASALT.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_ANORTHOSITE.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_IMPACT_BRECCIA.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_IMPACT_MELT.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_GLASSY_MINERALS.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_SULFIDE_ORE.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_CHROMITE_ORE.get());
        dropSelf(futures, output, ModBlocks.MERCURIAN_HYDROTHERMAL_MINERALS.get());
        save(futures, output, ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
    }

    private void venusianLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.VENUSIAN_WEATHERED_CRUST.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_SEDIMENTARY_ROCK.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_VOLCANIC_ROCK.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_BASALT.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_SOLIDIFIED_LAVA.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_SULFUR_DEPOSIT.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_IRON_OXIDE_ORE.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_HEAT_RESISTANT_ALLOY_ORE.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_SULFIDE_ORE.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_COPPER_TIN_ORE.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_NICKEL_ORE.get());
        dropSelf(futures, output, ModBlocks.VENUSIAN_PLATINUM_GROUP_ORE.get());
        save(futures, output, ModBlocks.VENUSIAN_IRON_NICKEL_CORE_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
    }

    private void ceresLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.CERES_SURFACE_ICE.get());
        dropSelf(futures, output, ModBlocks.CERES_ICE_ROCK_MIX.get());
        dropSelf(futures, output, ModBlocks.CERES_HYDRATED_SILICATE.get());
        dropSelf(futures, output, ModBlocks.CERES_CARBONATE_ROCK.get());
        dropSelf(futures, output, ModBlocks.CERES_SILICATE_ROCK.get());
        dropSelf(futures, output, ModBlocks.CERES_DENSE_SILICATE.get());
        save(futures, output, ModBlocks.CERES_IRON_NICKEL_SULFIDE_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
        dropSelf(futures, output, ModBlocks.CERES_CARBONACEOUS_CHONDRITE_ORE.get());
        dropSelf(futures, output, ModBlocks.CERES_AMMONIA_ICE.get());
        dropSelf(futures, output, ModBlocks.CERES_CARBONATE_MINERAL.get());
        dropSelf(futures, output, ModBlocks.CERES_ORGANIC_DEPOSIT.get());
        dropSelf(futures, output, ModBlocks.CERES_BRIGHT_SALT_DEPOSIT.get());
        dropSelf(futures, output, ModBlocks.CERES_MINING_OUTPOST.get());
        dropSelf(futures, output, ModBlocks.CERES_ICE_DRILL.get());
    }

    private void vestaLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.VESTA_REGOLITH.get());
        dropSelf(futures, output, ModBlocks.VESTA_BRECCIA.get());
        dropSelf(futures, output, ModBlocks.VESTA_BASALT.get());
        dropSelf(futures, output, ModBlocks.VESTA_PYROXENITE.get());
        dropSelf(futures, output, ModBlocks.VESTA_PERIDOTITE.get());
        dropSelf(futures, output, ModBlocks.VESTA_DENSE_ROCK.get());
        save(futures, output, ModBlocks.VESTA_IRON_NICKEL_ALLOY_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
        dropSelf(futures, output, ModBlocks.VESTA_CHROMIUM_COBALT_ORE.get());
        dropSelf(futures, output, ModBlocks.VESTA_TUNGSTEN_RHENIUM_ORE.get());
        save(futures, output, ModBlocks.VESTA_IRON_NICKEL_CORE_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
    }

    private void outerPlanetLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        dropSelf(futures, output, ModBlocks.SATURNIAN_ICE_CRUST.get());
        dropSelf(futures, output, ModBlocks.SATURNIAN_AMMONIA_ICE.get());
        dropSelf(futures, output, ModBlocks.SATURNIAN_AMMONIA_ICE_ORE.get());
        dropSelf(futures, output, ModBlocks.SATURNIAN_METHANE_ICE_ORE.get());
        dropSelf(futures, output, ModBlocks.SATURNIAN_ILMENITE_ORE.get());
        dropSelf(futures, output, ModBlocks.SATURNIAN_NICKEL_COBALT_ORE.get());
        dropSelf(futures, output, ModBlocks.URANIAN_WATER_ICE_CRUST.get());
        dropSelf(futures, output, ModBlocks.URANIAN_METHANE_ICE.get());
        dropSelf(futures, output, ModBlocks.URANIAN_METHANE_ICE_ORE.get());
        dropSelf(futures, output, ModBlocks.URANIAN_HELIUM3_ORE.get());
        dropSelf(futures, output, ModBlocks.URANIAN_RARE_EARTH_ORE.get());
        save(futures, output, ModBlocks.URANIAN_IRON_NICKEL_CORE_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
        dropSelf(futures, output, ModBlocks.NEPTUNIAN_NITROGEN_ICE.get());
        dropSelf(futures, output, ModBlocks.NEPTUNIAN_METHANE_ICE.get());
        dropSelf(futures, output, ModBlocks.NEPTUNIAN_NITROGEN_ICE_ORE.get());
        dropSelf(futures, output, ModBlocks.NEPTUNIAN_METHANE_ICE_ORE.get());
        dropSelf(futures, output, ModBlocks.NEPTUNIAN_PLATINUM_GROUP_ORE.get());
        dropSelf(futures, output, ModBlocks.NEPTUNIAN_IRIDIUM_ORE.get());
        dropSelf(futures, output, ModBlocks.PLUTONIAN_NITROGEN_ICE.get());
        dropSelf(futures, output, ModBlocks.PLUTONIAN_METHANE_ICE.get());
        dropSelf(futures, output, ModBlocks.PLUTONIAN_WATER_ICE_ROCK.get());
        dropSelf(futures, output, ModBlocks.PLUTONIAN_CARBONACEOUS_CHONDRITE.get());
        dropSelf(futures, output, ModBlocks.PLUTONIAN_PLUTO_STONE_ORE.get());
        save(futures, output, ModBlocks.PLUTONIAN_IRON_NICKEL_SULFIDE_ORE.get(), singlePool(itemName(ModItems.IRON_NICKEL_ALLOY_CHUNK.get())));
        dropSelf(futures, output, ModBlocks.IONIAN_SULFUR_BLOCK.get());
        dropSelf(futures, output, ModBlocks.IONIAN_VOLCANIC_ROCK.get());
        dropSelf(futures, output, ModBlocks.IONIAN_SULFIDE_ORE.get());
        dropSelf(futures, output, ModBlocks.IONIAN_VOLCANIC_GLASS.get());
    }

    private void petroleumLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        save(futures, output, ModBlocks.OIL_SAND_ORE.get(),
                singlePool(itemName(ModItems.PETROLEUM_ITEMS.get("oil_sand_clump").get())));
        save(futures, output, ModBlocks.OIL_SHALE_ORE.get(),
                singlePool(itemName(ModItems.PETROLEUM_ITEMS.get("oil_shale_chunk").get())));
    }

    private void planetaryResourceLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
            dropSelf(futures, output, ModBlocks.PLANETARY_SURFACE_BLOCKS.get(planet.id()).get());
            save(futures, output, ModBlocks.PLANETARY_RESOURCE_ORES.get(planet.id()).get(),
                    singlePool(itemName(ModItems.PLANETARY_MINERAL_SAMPLES.get(planet.id()).get())));
        }
    }

    private void crop(List<CompletableFuture<?>> futures, CachedOutput output, Block crop, ItemLike seeds, ItemLike produce, boolean tallCrop) {
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        if (tallCrop) {
            pools.add(pool(itemName(seeds.asItem()), blockStateCondition(crop, "half", "lower")));
            pools.add(pool(itemName(produce.asItem()), blockStateCondition(crop, "half", "lower"), blockStateCondition(crop, "age", "7")));
        } else {
            pools.add(pool(itemName(seeds.asItem())));
            pools.add(pool(itemName(produce.asItem()), blockStateCondition(crop, "age", "7")));
        }
        table.add("pools", pools);
        save(futures, output, crop, table);
    }

    private void conduitBundleLoot(List<CompletableFuture<?>> futures, CachedOutput output) {
        JsonObject table = singlePool(itemName(ModBlocks.CONDUIT_BUNDLE.get()));
        JsonObject entry = table.getAsJsonArray("pools").get(0).getAsJsonObject()
                .getAsJsonArray("entries").get(0).getAsJsonObject();
        entry.addProperty("type", "minecraft:dynamic");
        entry.addProperty("name", ConduitBundleBlock.INSTALLED_CONDUITS.toString());
        save(futures, output, ModBlocks.CONDUIT_BUNDLE.get(), table);
    }

    private JsonObject singlePool(String itemName) {
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        pools.add(pool(itemName));
        table.add("pools", pools);
        return table;
    }

    private JsonObject pool(String itemName, JsonObject... extraConditions) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0F);

        JsonArray conditions = new JsonArray();
        conditions.add(survivesExplosionCondition());
        for (JsonObject condition : extraConditions) {
            conditions.add(condition);
        }
        pool.add("conditions", conditions);

        JsonArray entries = new JsonArray();
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", itemName);
        entries.add(entry);
        pool.add("entries", entries);
        return pool;
    }

    private JsonObject survivesExplosionCondition() {
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:survives_explosion");
        return condition;
    }

    private JsonObject blockStateCondition(Block block, String property, String value) {
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:block_state_property");
        condition.addProperty("block", blockName(block));
        JsonObject properties = new JsonObject();
        properties.addProperty(property, value);
        condition.add("properties", properties);
        return condition;
    }

    private JsonObject randomChanceCondition(float chance) {
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:random_chance");
        condition.addProperty("chance", chance);
        return condition;
    }

    private void save(List<CompletableFuture<?>> futures, CachedOutput output, Block block, JsonObject table) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        Path path = blockLootPathProvider.json(id);
        futures.add(DataProvider.saveStable(output, table, path));
    }

    private String blockName(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    private String itemName(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private String itemName(Block block) {
        return BuiltInRegistries.ITEM.getKey(block.asItem()).toString();
    }

    @Override
    public String getName() {
        return "UltraTech Loot Tables";
    }
}
