package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.AlloyMaterial;
import com.halfsword.ultratech.content.CasingFunction;
import com.halfsword.ultratech.content.CasingMaterial;
import com.halfsword.ultratech.content.WindingInsulation;
import com.halfsword.ultratech.content.MagneticCoreMaterial;
import com.halfsword.ultratech.content.CoilMaterial;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.content.SealMaterial;
import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.FastenerType;
import com.halfsword.ultratech.content.FastenerMaterial;
import com.halfsword.ultratech.content.ConnectorVariant;
import com.halfsword.ultratech.content.CoilForm;
import com.halfsword.ultratech.content.CircuitComponent;
import com.halfsword.ultratech.content.CircuitTier;
import com.halfsword.ultratech.content.ChemicalForm;
import com.halfsword.ultratech.content.ChemicalIntermediate;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.content.EndgameTechMaterial;
import com.halfsword.ultratech.content.ExtendedAgricultureFusionCatalog;
import com.halfsword.ultratech.content.FluidContainerMaterial;
import com.halfsword.ultratech.content.FluidPipeMaterial;
import com.halfsword.ultratech.content.FluidPumpTier;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.content.MiningRobotKind;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.OreHost;
import com.halfsword.ultratech.content.PlanetaryResource;
import com.halfsword.ultratech.content.PowerCoreType;
import com.halfsword.ultratech.content.PowerLevel;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.StorageBoxTier;
import com.halfsword.ultratech.content.TechTreeStage;
import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.content.StructureFrameTier;
import com.halfsword.ultratech.content.TransmissionComponent;
import com.halfsword.ultratech.content.TechnicalComponent;
import com.halfsword.ultratech.item.KnowledgeBookItem;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockPartType;
import com.halfsword.ultratech.research.EarlyKnowledgeCatalog;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UltraTech.MODID);

    public static final RegistryObject<CreativeModeTab> ULTRATECH_MATERIALS =
            CREATIVE_MODE_TABS.register("ultratech_materials", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.materials"))
                    .icon(() -> ModItems.STEEL_PLATE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        acceptFoundationMaterials(output);
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_EXTENDED_AGRICULTURE_FUSION =
            CREATIVE_MODE_TABS.register("ultratech_extended_agriculture_fusion", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.extended_agriculture_fusion"))
                    .icon(() -> ModItems.EXTENDED_AGRICULTURE_FUSION_ITEMS.values().iterator().next().get()
                            .getDefaultInstance())
                    .displayItems((parameters, output) -> ExtendedAgricultureFusionCatalog.products().forEach(spec ->
                            output.accept(ModItems.EXTENDED_AGRICULTURE_FUSION_ITEMS.get(spec.id()).get())))
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_BIO_INDUSTRY =
            CREATIVE_MODE_TABS.register("ultratech_bio_industry", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.bio_industry"))
                    .icon(() -> ModItems.SORGHUM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> acceptBioIndustryMaterials(output))
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_PROCESS_MATERIALS =
            CREATIVE_MODE_TABS.register("ultratech_process_materials", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.process_materials"))
                    .icon(() -> ModItems.IRON_METALLURGY_ITEMS.get("pig_iron").get().getDefaultInstance())
                    .displayItems((parameters, output) -> acceptIndustrialProcessMaterials(output))
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_ORES =
            CREATIVE_MODE_TABS.register("ultratech_ores", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.ores"))
                    .icon(() -> ModItems.RAW_ORES.get("tin").get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        NativeMetal.METALS.forEach(metal -> output.accept(ModItems.RAW_ORES.get(metal.id()).get()));
                        NativeMetal.METALS.stream()
                                .filter(metal -> !metal.usesVanillaIngot())
                                .forEach(metal -> output.accept(ModItems.NATIVE_INGOTS.get(metal.id()).get()));

                        output.accept(ModItems.TIN_NUGGET.get());
                        output.accept(ModItems.LEAD_NUGGET.get());
                        output.accept(ModItems.SILVER_NUGGET.get());
                        output.accept(ModItems.NICKEL_NUGGET.get());
                        output.accept(ModItems.STEEL_NUGGET.get());
                        output.accept(ModItems.BRONZE_NUGGET.get());
                        output.accept(ModItems.URANIUM_NUGGET.get());
                        output.accept(ModItems.GALLIUM_NUGGET.get());

                        output.accept(ModItems.IRON_DUST.get());
                        output.accept(ModItems.GOLD_DUST.get());
                        output.accept(ModItems.COPPER_DUST.get());
                        output.accept(ModItems.TIN_DUST.get());
                        output.accept(ModItems.LEAD_DUST.get());
                        output.accept(ModItems.SILVER_DUST.get());
                        output.accept(ModItems.NICKEL_DUST.get());
                        output.accept(ModItems.STEEL_DUST.get());
                        output.accept(ModItems.BRONZE_DUST.get());
                        output.accept(ModItems.COAL_DUST.get());
                        output.accept(ModItems.URANIUM_DUST.get());
                        output.accept(ModItems.GALLIUM_DUST.get());

                        NativeMetal.METALS.forEach(metal -> output.accept(ModBlocks.RAW_BLOCKS.get(metal.id()).get()));
                        NativeMetal.METALS.forEach(metal -> {
                            for (OreHost host : OreHost.values()) {
                                output.accept(ModBlocks.ORE_BLOCKS.get(metal.id()).get(host).get());
                            }
                        });
                        output.accept(ModBlocks.OIL_SAND_ORE.get());
                        output.accept(ModBlocks.OIL_SHALE_ORE.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_CIRCUITS =
            CREATIVE_MODE_TABS.register("ultratech_circuits", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.circuits"))
                    .icon(() -> ModItems.CIRCUIT_ITEMS.get("basic").get(CircuitComponent.CPU).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.BASIC_CIRCUIT.get());
                        output.accept(ModItems.ADVANCED_CIRCUIT.get());
                        output.accept(ModItems.SILICON_WAFER.get());
                        output.accept(ModItems.PHOTORESIST.get());
                        output.accept(ModItems.ETCHING_SOLUTION.get());
                        for (CircuitTier tier : CircuitTier.TIERS) {
                            for (CircuitComponent component : CircuitComponent.values()) {
                                output.accept(ModItems.CIRCUIT_ITEMS.get(tier.id()).get(component).get());
                            }
                        }
                    })
                    .build());


    public static final RegistryObject<CreativeModeTab> ULTRATECH_COMPUTE_RESEARCH =
            CREATIVE_MODE_TABS.register("ultratech_compute_research", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.compute_research"))
                    .icon(() -> ModBlocks.RESEARCH_TERMINAL.get().asItem().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.RESEARCH_WOODEN_TABLE.get());
                        output.accept(ModBlocks.BLUEPRINT_RESEARCH_TERMINAL.get());
                        output.accept(ModItems.BLANK_INDUSTRIAL_BLUEPRINT.get());
                        output.accept(ModItems.ACTIVATED_INDUSTRIAL_BLUEPRINT.get());
                        output.accept(ModBlocks.AUTOMATION_FACILITY.get());
                        output.accept(ModBlocks.SCANNER_TERMINAL.get());
                        output.accept(ModBlocks.COMPUTE_BROADCAST_TERMINAL.get());
                        output.accept(ModBlocks.INFERENCE_COMPUTE_TERMINAL.get());
                        output.accept(ModItems.BLANK_KNOWLEDGE_BOOK.get());
                        for (int stage = 1; stage <= 4; stage++) {
                            EarlyKnowledgeCatalog.entriesForStage(stage)
                                    .forEach(entry -> output.accept(KnowledgeBookItem.create(entry)));
                        }
                        output.accept(ModItems.STELLAR_RUIN_DATA.get());
                        output.accept(ModItems.INTERSTELLAR_TRADE_DATA.get());
                        ModItems.KNOWLEDGE_BOOK_FRAGMENT_SERIES_ITEMS.values()
                                .forEach(pieces -> pieces.values().forEach(fragment -> output.accept(fragment.get())));
                        ModBlocks.RESEARCH_TERMINAL_BLOCKS.values().forEach(block -> output.accept(block.get()));
                        for (ComputeTier tier : ComputeTier.TIERS) {
                            output.accept(ModItems.COMPUTE_PROCESSOR_ITEMS.get(tier.id()).get());
                            output.accept(ModItems.COMPUTE_STORAGE_ITEMS.get(tier.id()).get());
                        }
                        output.accept(ModItems.CREATIVE_COMPUTE_PROCESSOR.get());
                        output.accept(ModItems.CREATIVE_COMPUTE_STORAGE.get());
                        output.accept(ModItems.CREATIVE_RESEARCH_UNLOCKER.get());
                        ModItems.RESEARCH_TERMINAL_UPGRADE_MODULES.values().forEach(module -> output.accept(module.get()));
                        output.accept(ModItems.RESEARCH_SHARE_CHIP.get());
                        output.accept(ModItems.RESEARCH_PURGE_CHIP.get());
                        output.accept(ModItems.KILO_VISION5.get());
                        for (TechTreeStage stage : TechTreeStage.STAGES) {
                            output.accept(ModItems.RESEARCH_DATA_ITEMS.get(stage.stage()).get());
                        }
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_WIRELESS_POWER =
            CREATIVE_MODE_TABS.register("ultratech_wireless_power", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.wireless_power"))
                    .icon(() -> ModItems.IDENTITY_CARD.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.IDENTITY_CARD.get());
                        output.accept(ModItems.PORTABLE_CHARGER.get());
                        output.accept(ModItems.QUANTUM_ENERGY_LINK.get());
                        for (WirelessPowerComponent component : WirelessPowerComponent.values()) {
                            output.accept(ModBlocks.WIRELESS_POWER_BLOCKS.get(component.id()).get());
                        }
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_POWER_CORES =
            CREATIVE_MODE_TABS.register("ultratech_power_cores", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.power_cores"))
                    .icon(() -> ModItems.POWER_CORE_ITEMS.get("direct_current_motor").get(PowerLevel.MICRO).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (PowerCoreType type : PowerCoreType.TYPES) {
                            for (PowerLevel level : PowerLevel.values()) {
                                output.accept(ModItems.POWER_CORE_ITEMS.get(type.id()).get(level).get());
                            }
                        }
                        output.accept(ModBlocks.CREATIVE_ENERGY_CORE.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_TRANSMISSION =
            CREATIVE_MODE_TABS.register("ultratech_transmission", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.transmission"))
                    .icon(() -> ModItems.TRANSMISSION_ITEMS.get("steel_shaft").get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (TransmissionComponent component : TransmissionComponent.COMPONENTS) {
                            output.accept(ModItems.TRANSMISSION_ITEMS.get(component.id()).get());
                        }
                        ModItems.GEAR_GROUP_ITEMS.values().forEach(group -> output.accept(group.get()));
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_SPACE =
            CREATIVE_MODE_TABS.register("ultratech_space", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.space"))
                    .icon(() -> ModItems.STAR_CHART.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.STAR_CHART.get());
                        output.accept(ModItems.ADVANCED_STAR_CHART.get());
                        output.accept(ModItems.CREATIVE_STAR_CHART.get());
                        output.accept(ModItems.ORBITAL_ASCENT_DEVICE.get());
                        output.accept(ModItems.PLANET_RESET_SEAL.get());
                        output.accept(ModItems.CREATIVE_SPACE_INSTRUMENT_DEPLOYER.get());
                        output.accept(ModItems.CREATIVE_SPACE_INSTRUMENT_REMOVER.get());
                        output.accept(ModItems.ULTRATECH_ROCKET.get());
                        output.accept(ModItems.PLANETARY_ROVER.get());
                        output.accept(ModItems.SOLID_ROCKET_FUEL.get());
                        output.accept(ModItems.SPACECRAFT_NAVIGATION_CORE.get());
                        output.accept(ModBlocks.STAR_CHART_MARKER_TERMINAL.get());
                        output.accept(ModBlocks.PROBE_LAUNCH_TERMINAL.get());
                        output.accept(ModBlocks.PROBE_MONITOR_TERMINAL.get());
                        output.accept(ModBlocks.PROBE_TRANSCEIVER_TERMINAL.get());
                        output.accept(ModBlocks.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get());
                        output.accept(ModBlocks.MINING_ROBOT_COLLECTION_TERMINAL.get());
                        output.accept(ModBlocks.SPACE_COMPUTE_STATION_LAUNCH_TERMINAL.get());
                        output.accept(ModBlocks.SPACE_COMPUTE_STATION_MONITOR_TERMINAL.get());
                        output.accept(ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get());
                        output.accept(ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get());
                        output.accept(ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get());
                        output.accept(ModBlocks.PLANET_GROUND_TRANSFER_STATION_DEPLOY_TERMINAL.get());
                        output.accept(ModBlocks.PLANET_GROUND_TRANSFER_STATION_MONITOR_TERMINAL.get());
                        output.accept(ModBlocks.PLANET_ORBIT_TRANSFER_STATION_DEPLOY_TERMINAL.get());
                        output.accept(ModBlocks.PLANET_ORBIT_TRANSFER_STATION_MONITOR_TERMINAL.get());
                        output.accept(ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_DEPLOYMENT_TERMINAL.get());
                        output.accept(ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_MONITOR_TERMINAL.get());
                        output.accept(ModBlocks.VIRTUAL_RESOURCE_CONVERTER.get());
                        output.accept(ModItems.OXYGEN_TANK.get());
                        output.accept(ModItems.EMPTY_HELIUM3_CAPSULE.get());
                        output.accept(ModItems.HELIUM3_CAPSULE.get());
                        output.accept(ModBlocks.SPACECRAFT_NAVIGATION_CONSOLE.get());
                        output.accept(ModBlocks.HELIUM3_COLLECTOR.get());
                        output.accept(ModBlocks.OXYGEN_GENERATOR.get());
                        output.accept(ModBlocks.ATMOSPHERIC_EXTRACTOR.get());
                        output.accept(ModBlocks.LUNAR_HEATER.get());
                        output.accept(ModBlocks.LUNAR_COOLER.get());
                        output.accept(ModBlocks.SEALED_LUNAR_BASE_BLOCK.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_SPACE_EQUIPMENT =
            CREATIVE_MODE_TABS.register("ultratech_space_equipment", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.space_equipment"))
                    .icon(() -> ModItems.MINING_ROBOT_ITEMS.get("solid_1").get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        ModItems.PLANETARY_PROBE_ITEMS.values().forEach(item -> output.accept(item.get()));
                        ModItems.RELAY_SIGNAL_STATION_ITEMS.values().forEach(item -> output.accept(item.get()));
                        for (MiningRobotKind kind : MiningRobotKind.values()) {
                            for (int tier = 1; tier <= 7; tier++) {
                                output.accept(ModItems.MINING_ROBOT_ITEMS.get(kind.id() + "_" + tier).get());
                            }
                        }
                        ModItems.ASSEMBLY_ROBOT_CLUSTER_ITEMS.values().forEach(item -> output.accept(item.get()));
                        ModItems.SPACE_COMPUTE_ASSEMBLY_COMPONENT_ITEMS.values().forEach(item -> output.accept(item.get()));
                        ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.values().forEach(item -> output.accept(item.get()));
                        ModItems.SPACE_SUIT_ITEMS.values().forEach(parts -> parts.values().forEach(item -> output.accept(item.get())));
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_SPACE_RESOURCES =
            CREATIVE_MODE_TABS.register("ultratech_space_resources", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.space_resources"))
                    .icon(() -> ModBlocks.MOON_REGOLITH.get().asItem().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.LUNAR_ILMENITE_CONCENTRATE.get());
                        output.accept(ModItems.LUNAR_REGOLITH_DUST.get());
                        output.accept(ModItems.MOON_ROCK_FRAGMENT.get());
                        output.accept(ModItems.IRON_NICKEL_ALLOY_CHUNK.get());
                        output.accept(ModItems.LUNAR_KREEP_SAMPLE.get());
                        output.accept(ModBlocks.MOON_DUST.get());
                        output.accept(ModBlocks.MOON_REGOLITH.get());
                        output.accept(ModBlocks.LIGHT_REGOLITH.get());
                        output.accept(ModBlocks.FRACTURED_LUNAR_REGOLITH.get());
                        output.accept(ModBlocks.SOLAR_WIND_ENRICHED_REGOLITH.get());
                        output.accept(ModBlocks.LUNAR_BASALT.get());
                        output.accept(ModBlocks.ANORTHOSITE.get());
                        output.accept(ModBlocks.GABBRO.get());
                        output.accept(ModBlocks.PERIDOTITE.get());
                        output.accept(ModBlocks.PYROXENITE.get());
                        output.accept(ModBlocks.MOLTEN_IRON_NICKEL.get());
                        output.accept(ModBlocks.SOLID_IRON_NICKEL_CORE.get());
                        output.accept(ModBlocks.CRYSTALLINE_IGNEOUS_MOON_ROCK.get());
                        output.accept(ModBlocks.LUNAR_BRECCIA.get());
                        output.accept(ModBlocks.KREEP_NORITE.get());
                        output.accept(ModBlocks.KREEP_ROCK.get());
                        output.accept(ModBlocks.IMPACT_MELT_ROCK.get());
                        output.accept(ModBlocks.LUNAR_ILMENITE_ORE.get());
                        output.accept(ModBlocks.LUNAR_TITANIUM_ORE.get());
                        output.accept(ModBlocks.LUNAR_IRON_ORE.get());
                        output.accept(ModBlocks.LUNAR_COBALT_ORE.get());
                        output.accept(ModBlocks.LUNAR_NICKEL_ORE.get());
                        output.accept(ModBlocks.LUNAR_ALUMINUM_ORE.get());
                        output.accept(ModBlocks.LUNAR_SILICON_ORE.get());
                        output.accept(ModBlocks.LUNAR_MAGNESIUM_ORE.get());
                        output.accept(ModBlocks.LUNAR_COPPER_ORE.get());
                        output.accept(ModBlocks.OLIVINE_ORE.get());
                        output.accept(ModBlocks.PYROXENE_ORE.get());
                        output.accept(ModBlocks.WATER_ICE.get());
                        output.accept(ModBlocks.IRON_NICKEL_ALLOY_ORE.get());
                        output.accept(ModBlocks.MARTIAN_REGOLITH.get());
                        output.accept(ModBlocks.MARTIAN_SOIL.get());
                        output.accept(ModBlocks.MARTIAN_SEDIMENTARY_ROCK.get());
                        output.accept(ModBlocks.MARTIAN_BASALT.get());
                        output.accept(ModBlocks.MARTIAN_VOLCANIC_GLASS.get());
                        output.accept(ModBlocks.MARTIAN_PUMICE.get());
                        output.accept(ModBlocks.MARTIAN_HEMATITE_ORE.get());
                        output.accept(ModBlocks.MARTIAN_GYPSUM.get());
                        output.accept(ModBlocks.MARTIAN_HYDRATED_MINERALS.get());
                        output.accept(ModBlocks.MARTIAN_DRY_ICE.get());
                        output.accept(ModBlocks.MARTIAN_SULFIDE_ORE.get());
                        output.accept(ModBlocks.MARTIAN_IRON_NICKEL_CORE_ORE.get());
                        output.accept(ModBlocks.MERCURIAN_REGOLITH.get());
                        output.accept(ModBlocks.MERCURIAN_BASALT.get());
                        output.accept(ModBlocks.MERCURIAN_ANORTHOSITE.get());
                        output.accept(ModBlocks.MERCURIAN_IMPACT_BRECCIA.get());
                        output.accept(ModBlocks.MERCURIAN_IMPACT_MELT.get());
                        output.accept(ModBlocks.MERCURIAN_GLASSY_MINERALS.get());
                        output.accept(ModBlocks.MERCURIAN_SULFIDE_ORE.get());
                        output.accept(ModBlocks.MERCURIAN_CHROMITE_ORE.get());
                        output.accept(ModBlocks.MERCURIAN_HYDROTHERMAL_MINERALS.get());
                        output.accept(ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get());
                        output.accept(ModBlocks.VENUSIAN_WEATHERED_CRUST.get());
                        output.accept(ModBlocks.VENUSIAN_SEDIMENTARY_ROCK.get());
                        output.accept(ModBlocks.VENUSIAN_VOLCANIC_ROCK.get());
                        output.accept(ModBlocks.VENUSIAN_BASALT.get());
                        output.accept(ModBlocks.VENUSIAN_SOLIDIFIED_LAVA.get());
                        output.accept(ModBlocks.VENUSIAN_SULFUR_DEPOSIT.get());
                        output.accept(ModBlocks.VENUSIAN_IRON_OXIDE_ORE.get());
                        output.accept(ModBlocks.VENUSIAN_HEAT_RESISTANT_ALLOY_ORE.get());
                        output.accept(ModBlocks.VENUSIAN_SULFIDE_ORE.get());
                        output.accept(ModBlocks.VENUSIAN_COPPER_TIN_ORE.get());
                        output.accept(ModBlocks.VENUSIAN_NICKEL_ORE.get());
                        output.accept(ModBlocks.VENUSIAN_PLATINUM_GROUP_ORE.get());
                        output.accept(ModBlocks.VENUSIAN_IRON_NICKEL_CORE_ORE.get());
                        for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
                            output.accept(ModItems.PLANETARY_MINERAL_SAMPLES.get(planet.id()).get());
                            output.accept(ModBlocks.PLANETARY_SURFACE_BLOCKS.get(planet.id()).get());
                            output.accept(ModBlocks.PLANETARY_RESOURCE_ORES.get(planet.id()).get());
                        }
                        output.accept(ModBlocks.IONIAN_SULFUR_BLOCK.get());
                        output.accept(ModBlocks.IONIAN_VOLCANIC_ROCK.get());
                        output.accept(ModBlocks.IONIAN_SULFIDE_ORE.get());
                        output.accept(ModBlocks.IONIAN_VOLCANIC_GLASS.get());
                        output.accept(ModItems.STELLAR_RUIN_DATA.get());
                        output.accept(ModItems.INTERSTELLAR_TRADE_DATA.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_CASINGS =
            CREATIVE_MODE_TABS.register("ultratech_casings", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.casings"))
                    .icon(() -> ModItems.CASING_ITEMS.get("steel").get(CasingFunction.REINFORCED).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (CasingMaterial material : CasingMaterial.MATERIALS) {
                            for (CasingFunction function : CasingFunction.values()) {
                                output.accept(ModItems.CASING_ITEMS.get(material.id()).get(function).get());
                            }
                        }
                        for (StructureFrameTier tier : StructureFrameTier.TIERS) {
                            output.accept(ModItems.STRUCTURE_FRAME_ITEMS.get(tier.id()).get());
                        }
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_ELECTROMAGNETICS =
            CREATIVE_MODE_TABS.register("ultratech_electromagnetics", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.electromagnetics"))
                    .icon(() -> ModItems.COIL_ITEMS.get("copper").get(CoilForm.FORMS.get(0)).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (CoilMaterial material : CoilMaterial.MATERIALS) {
                            for (CoilForm form : CoilForm.FORMS) {
                                output.accept(ModItems.COIL_ITEMS.get(material.id()).get(form).get());
                            }
                        }
                        for (int layer = WindingInsulation.MIN_LAYERS; layer <= WindingInsulation.MAX_LAYERS; layer++) {
                            for (WindingInsulation insulation : WindingInsulation.INSULATIONS) {
                                output.accept(ModItems.WINDING_ITEMS.get(layer).get(insulation.id()).get());
                            }
                        }
                        for (MagneticCoreMaterial material : MagneticCoreMaterial.MATERIALS) {
                            output.accept(ModItems.MAGNETIC_CORE_ITEMS.get(material.id()).get());
                        }
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_MECHANICAL_PARTS =
            CREATIVE_MODE_TABS.register("ultratech_mechanical_parts", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.mechanical_parts"))
                    .icon(() -> ModItems.FASTENER_ITEMS.get("steel").get(FastenerType.TYPES.get(0)).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.BASIC_GEAR.get());
                        output.accept(ModItems.ADVANCED_GEAR.get());
                        output.accept(ModItems.TRANSMISSION_SHAFT.get());
                        output.accept(ModItems.TORQUE_WRENCH.get());
                        output.accept(ModItems.MULTIBLOCK_ASSEMBLY_WRENCH.get());
                        output.accept(ModItems.ironBolt().get());
                        output.accept(ModItems.WRENCH.get());
                        output.accept(ModItems.RUBBER_TAPPING_KNIFE.get());
                        output.accept(ModItems.PINE_TAPPING_KNIFE.get());
                        output.accept(ModItems.EUCOMMIA_BARK_KNIFE.get());
                        output.accept(ModItems.LACQUER_TAPPING_KNIFE.get());
                        output.accept(ModItems.GEOLOGICAL_PROSPECTOR.get());
                        ModItems.MAINTENANCE_WRENCH_ITEMS.values().forEach(wrench -> output.accept(wrench.get()));
                        ModItems.GEAR_GROUP_ITEMS.values().forEach(group -> output.accept(group.get()));
                        for (FastenerMaterial material : FastenerMaterial.MATERIALS) {
                            for (FastenerType type : FastenerType.TYPES) {
                                output.accept(ModItems.FASTENER_ITEMS.get(material.id()).get(type).get());
                            }
                        }
                        for (SealMaterial material : SealMaterial.MATERIALS) {
                            for (PressureLevel pressureLevel : PressureLevel.LEVELS) {
                                output.accept(ModItems.SEAL_ITEMS.get(material.id()).get(pressureLevel).get());
                            }
                        }
                        for (ConnectorVariant variant : ConnectorVariant.VARIANTS) {
                            output.accept(ModItems.CONNECTOR_ITEMS.get(variant.itemName()).get());
                        }
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_MATERIAL_COMPONENTS =
            CREATIVE_MODE_TABS.register("ultratech_material_components", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.material_components"))
                    .icon(() -> ModItems.MATERIAL_COMPONENT_ITEMS.get("bronze").get(AlloyComponent.GEAR).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        acceptMaterialComponents(output);
                        acceptMetalWires(output);
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_TECHNICAL_COMPONENTS =
            CREATIVE_MODE_TABS.register("ultratech_technical_components", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.technical_components"))
                    .icon(() -> ModItems.TECHNICAL_COMPONENT_ITEMS.get("basic_temperature_sensor").get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (TechnicalComponent component : TechnicalComponent.COMPONENTS) {
                            output.accept(ModItems.TECHNICAL_COMPONENT_ITEMS.get(component.id()).get());
                        }
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_FLUID_SYSTEMS =
            CREATIVE_MODE_TABS.register("ultratech_fluid_systems", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.fluid_systems"))
                    .icon(() -> ModFluids.FLUID_SETS.get("distilled_water").bucket.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
                            output.accept(ModFluids.FLUID_SETS.get(fluid.id()).bucket.get());
                        }
                        for (FluidContainerMaterial material : FluidContainerMaterial.MATERIALS) {
                            output.accept(ModItems.EMPTY_FLUID_CONTAINER_ITEMS.get(material.id()).get());
                            for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
                                output.accept(ModItems.FLUID_CONTAINER_ITEMS.get(material.id()).get(fluid.id()).get());
                            }
                        }
                        for (FluidPipeMaterial material : FluidPipeMaterial.MATERIALS) {
                            output.accept(ModItems.FLUID_PIPE_ITEMS.get(material.id()).get());
                        }
                        for (FluidPumpTier tier : FluidPumpTier.TIERS) {
                            output.accept(ModItems.FLUID_PUMP_ITEMS.get(tier.id()).get());
                        }
                        for (FluidTankTier tier : FluidTankTier.TIERS) {
                            output.accept(ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get());
                        }
                        acceptCreativeInfiniteFluidTanks(output);
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_CONDUITS_STORAGE =
            CREATIVE_MODE_TABS.register("ultratech_conduits_storage", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.conduits_storage"))
                    .icon(() -> ModItems.CONDUIT_ITEMS.get("copper").get(ConduitKind.ITEM.id()).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.CONDUIT_BUNDLE.get());
                        for (ConduitTier tier : ConduitTier.TIERS) {
                            for (ConduitKind kind : ConduitKind.values()) {
                                if (kind.isAvailableFor(tier) && ModItems.CONDUIT_ITEMS.get(tier.id()).containsKey(kind.id())) {
                                    output.accept(ModItems.CONDUIT_ITEMS.get(tier.id()).get(kind.id()).get());
                                }
                            }
                        }
                        acceptMetalWires(output);
                        for (StorageBoxTier tier : StorageBoxTier.TIERS) {
                            output.accept(ModBlocks.STORAGE_BOX_BLOCKS.get(tier.id()).get());
                        }
                        for (FluidTankTier tier : FluidTankTier.TIERS) {
                            output.accept(ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get());
                        }
                        acceptCreativeInfiniteFluidTanks(output);
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_CHEMICAL_INTERMEDIATES =
            CREATIVE_MODE_TABS.register("ultratech_chemical_intermediates", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.chemical_intermediates"))
                    .icon(() -> ModItems.CHEMICAL_INTERMEDIATE_ITEMS.get("sulfur").get(ChemicalForm.POWDER).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (ChemicalIntermediate chemical : ChemicalIntermediate.CHEMICALS) {
                            for (ChemicalForm form : ChemicalForm.values()) {
                                output.accept(ModItems.CHEMICAL_INTERMEDIATE_ITEMS.get(chemical.id()).get(form).get());
                            }
                        }
                    })
                    .build());


    public static final RegistryObject<CreativeModeTab> ULTRATECH_ENDGAME_TECH =
            CREATIVE_MODE_TABS.register("ultratech_endgame_tech", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.endgame_tech"))
                    .icon(() -> ModItems.ENDGAME_TECH_ITEMS.get("endgame_quantum_alloy").get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        for (EndgameTechMaterial material : EndgameTechMaterial.MATERIALS) {
                            output.accept(ModItems.ENDGAME_TECH_ITEMS.get(material.id()).get());
                        }
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> ULTRATECH_ENDGAME_EQUIPMENT =
            CREATIVE_MODE_TABS.register("ultratech_endgame_equipment", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.endgame_equipment"))
                    .icon(() -> ModItems.NIHILITY_CHESTPLATE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.NIHILITY_HELMET.get());
                        output.accept(ModItems.NIHILITY_CHESTPLATE.get());
                        output.accept(ModItems.NIHILITY_LEGGINGS.get());
                        output.accept(ModItems.NIHILITY_BOOTS.get());
                        output.accept(ModItems.NIHILITY_SWORD.get());
                        output.accept(ModItems.NIHILITY_PICKAXE.get());
                        output.accept(ModItems.NIHILITY_AXE.get());
                        output.accept(ModItems.NIHILITY_SHOVEL.get());
                        output.accept(ModItems.NIHILITY_HOE.get());
                    })
                    .build());



    public static final RegistryObject<CreativeModeTab> ULTRATECH_MACHINES =
            CREATIVE_MODE_TABS.register("ultratech_machines", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.ultratech.machines"))
                    .icon(() -> ModBlocks.BASIC_CRUSHER.get().asItem().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.BASIC_CRUSHER.get());
                        output.accept(ModBlocks.HAND_CRANK.get());
                        output.accept(ModBlocks.WATER_FLOW_SENSOR.get());
                        output.accept(ModBlocks.WOODEN_AQUEDUCT.get());
                        output.accept(ModBlocks.BASIC_KINETIC_BUFFER.get());
                        output.accept(ModBlocks.KINETIC_OUTPUT_SHAFT.get());
                        output.accept(ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get());
                        output.accept(ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get());
                        output.accept(ModBlocks.WATER_POWERED_CONVEYOR.get());
                        output.accept(ModBlocks.POWER_MONITOR.get());
                        output.accept(ModBlocks.ADVANCED_KINETIC_BUFFER.get());
                        ModBlocks.INDUSTRIAL_PROCESS_MACHINES.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.SCIFI_MEGASTRUCTURE_CONTROLLERS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.HYDRAULIC_PIPE_BLOCKS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.HYDRAULIC_DEVICE_BLOCKS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.PNEUMATIC_PIPE_BLOCKS.values().forEach(block -> output.accept(block.get()));
                        ModItems.HYDRAULIC_FITTING_ITEMS.values().forEach(item -> output.accept(item.get()));
                        for (FluidTankTier tier : FluidTankTier.TIERS) {
                            output.accept(ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get());
                        }
                        output.accept(ModItems.BLAST_FURNACE_CONSTRUCTION_MANUAL.get());
                        output.accept(ModBlocks.MULTIBLOCK_BLAST_FURNACE_CONTROLLER.get());
                        for (MultiblockTier tier : MultiblockTier.values()) {
                            for (MultiblockComponentType componentType : MultiblockComponentType.values()) {
                                output.accept(ModBlocks.multiblockComponent(tier, componentType).get());
                            }
                            ModBlocks.MULTIBLOCK_PORTS.get(tier).values().forEach(port -> output.accept(port.get()));
                            for (MultiblockPartType partType : MultiblockPartType.values()) {
                                output.accept(ModItems.multiblockPart(tier, partType).get());
                            }
                        }
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_STAIRS.get());
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_SLAB.get());
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_FENCE.get());
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_FENCE_GATE.get());
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_BUTTON.get());
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_PRESSURE_PLATE.get());
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_TRAPDOOR.get());
                        output.accept(ModBlocks.INDUSTRIAL_STEEL_DOOR.get());
                        for (StageMachine machine : StageMachine.MACHINES) {
                            output.accept(ModBlocks.STAGE_MACHINES.get(machine.id()).get());
                        }
                    })
                    .build());

    private static void acceptMaterialComponents(CreativeModeTab.Output output) {
        for (NativeMetal metal : NativeMetal.METALS) {
            acceptMaterialComponentSet(output, metal.id());
        }
        for (AlloyMaterial alloy : AlloyMaterial.ALLOYS) {
            acceptMaterialComponentSet(output, alloy.id());
        }
    }

    private static void acceptFoundationMaterials(CreativeModeTab.Output output) {
        output.accept(ModItems.ANIMAL_FAT.get());
        output.accept(ModItems.WOODEN_FRAME.get());
        output.accept(ModItems.STONE_MILLSTONE.get());
        output.accept(ModItems.BELT_DRIVE_WHEEL.get());
        output.accept(ModItems.WOODEN_GEAR.get());
        output.accept(ModItems.HAY_FEED.get());
        output.accept(ModItems.FLOUR.get());
        output.accept(ModItems.WOODEN_WATER_WHEEL_BLADE.get());
        output.accept(ModItems.WOODEN_ROTOR.get());
        output.accept(ModItems.WET_GEAR.get());
        output.accept(ModItems.COPPER_BOILER_SHELL.get());
        output.accept(ModItems.COPPER_PIPE.get());
        output.accept(ModItems.SAFETY_VALVE.get());
        output.accept(ModItems.STEAM_PISTON.get());
        output.accept(ModItems.STEEL_PRESSURE_VESSEL.get());
        output.accept(ModItems.HIGH_PRESSURE_PIPE.get());
        output.accept(ModItems.PRESSURE_GAUGE.get());
        output.accept(ModItems.REINFORCED_PISTON.get());
        ModItems.PRIMITIVE_INDUSTRY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.SCIFI_MEGASTRUCTURE_ITEMS.values().forEach(item -> output.accept(item.get()));
    }

    private static void acceptBioIndustryMaterials(CreativeModeTab.Output output) {
        output.accept(ModItems.INDUSTRIAL_HEMP_FIBER.get());
        output.accept(ModItems.SORGHUM.get());
        output.accept(ModItems.BLUEBERRY.get());
        output.accept(ModItems.CALENDULA.get());
        output.accept(ModItems.RUBBER_TREE_FRUIT.get());
        output.accept(ModBlocks.RUBBER_LOG.get());
        output.accept(ModBlocks.RUBBER_LEAVES.get());
        output.accept(ModItems.OIL_PALM_FRUIT.get());
        output.accept(ModItems.CASTOR_BEAN.get());
        output.accept(ModItems.SISAL_BUNDLE.get());
        output.accept(ModItems.JOJOBA_BEAN.get());
        output.accept(ModBlocks.INDUSTRIAL_HEMP_SEEDS.get());
        output.accept(ModBlocks.SORGHUM_SEEDS.get());
        output.accept(ModBlocks.BLUEBERRY_SEEDS.get());
        output.accept(ModBlocks.CALENDULA_SEEDS.get());
        output.accept(ModBlocks.RUBBER_TREE_SEEDS.get());
        output.accept(ModBlocks.OIL_PALM_SEEDS.get());
        output.accept(ModBlocks.CASTOR_SEEDS.get());
        output.accept(ModBlocks.SISAL_SEEDS.get());
        output.accept(ModBlocks.JOJOBA_SEEDS.get());
        ModItems.SORGHUM_BIOPLASTIC_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.RUBBER_TREE_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.OIL_PALM_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.PINE_TREE_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.EUCALYPTUS_TREE_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.EUCOMMIA_TREE_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.LACQUER_TREE_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.CASTOR_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.SISAL_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.JOJOBA_ITEMS.values().forEach(item -> output.accept(item.get()));
    }

    private static void acceptIndustrialProcessMaterials(CreativeModeTab.Output output) {
        ModItems.IRON_METALLURGY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.COPPER_METALLURGY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.ALUMINUM_METALLURGY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.CHLOR_ALKALI_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.SILICON_INDUSTRY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.PRECIOUS_METAL_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.NONFERROUS_METALLURGY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.REFRACTORY_METALLURGY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.RARE_EARTH_METALLURGY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.DISPERSED_METAL_RECOVERY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.NONMETALLIC_MINERALS_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.PETROLEUM_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.PRECISION_MANUFACTURING_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.OPTICS_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.STANDARD_INDUSTRY_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.MICROWAVE_ITEMS.values().forEach(item -> output.accept(item.get()));
        ModItems.QUANTUM_INDUSTRY_ITEMS.values().forEach(item -> output.accept(item.get()));
    }

    private static void acceptMetalWires(CreativeModeTab.Output output) {
        ModItems.METAL_WIRE_ITEMS.values().forEach(wire -> output.accept(wire.get()));
    }

    private static void acceptCreativeInfiniteFluidTanks(CreativeModeTab.Output output) {
        ModBlocks.CREATIVE_INFINITE_FLUID_TANK_BLOCKS.values().forEach(block -> output.accept(block.get()));
    }

    private static void acceptMaterialComponentSet(CreativeModeTab.Output output, String materialId) {
        for (AlloyComponent component : AlloyComponent.values()) {
            if (component == AlloyComponent.BLOCK) {
                output.accept(ModBlocks.MATERIAL_BLOCKS.get(materialId).get());
            } else {
                output.accept(ModItems.MATERIAL_COMPONENT_ITEMS.get(materialId).get(component).get());
            }
        }
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
