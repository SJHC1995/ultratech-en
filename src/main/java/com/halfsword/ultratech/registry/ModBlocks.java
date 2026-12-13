package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.AdvancedKineticBufferBlock;
import com.halfsword.ultratech.block.AutomationFacilityBlock;
import com.halfsword.ultratech.block.AtmosphericExtractorBlock;
import com.halfsword.ultratech.block.AncientLockedDoorBlock;
import com.halfsword.ultratech.block.ArtifactAnalysisTerminalBlock;
import com.halfsword.ultratech.block.BasicCrusherBlock;
import com.halfsword.ultratech.block.BlueprintResearchTerminalBlock;
import com.halfsword.ultratech.block.CeresMachineBlock;
import com.halfsword.ultratech.block.ComputeBroadcastTerminalBlock;
import com.halfsword.ultratech.block.WoodenItemPipeBlock;
import com.halfsword.ultratech.block.HandCrankBlock;
import com.halfsword.ultratech.block.AnimalMillBlock;
import com.halfsword.ultratech.block.ConduitBundleBlock;
import com.halfsword.ultratech.block.CreativeEnergyCoreBlock;
import com.halfsword.ultratech.block.CreativeInfiniteFluidTankBlock;
import com.halfsword.ultratech.block.CryogenicMultiblockMachineBlock;
import com.halfsword.ultratech.block.OpticalMultiblockMachineBlock;
import com.halfsword.ultratech.block.FluidTankBlock;
import com.halfsword.ultratech.block.FusionAssemblyWorkbenchBlock;
import com.halfsword.ultratech.block.Helium3CollectorBlock;
import com.halfsword.ultratech.block.HydraulicDeviceBlock;
import com.halfsword.ultratech.block.HydraulicPipeBlock;
import com.halfsword.ultratech.block.PneumaticPipeBlock;
import com.halfsword.ultratech.block.HighPressureSteamBoilerBlock;
import com.halfsword.ultratech.block.IndustrialCropBlock;
import com.halfsword.ultratech.block.InferenceComputeTerminalBlock;
import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.block.InstrumentedProcessMachineBlock;
import com.halfsword.ultratech.block.KineticOutputShaftBlock;
import com.halfsword.ultratech.block.LunarFacilityBlock;
import com.halfsword.ultratech.block.LowPressureSteamBoilerBlock;
import com.halfsword.ultratech.block.MechanicalGearboxBlock;
import com.halfsword.ultratech.block.MoltenSaltElectrolyticFurnaceBlock;
import com.halfsword.ultratech.block.MicrowaveProcessMachineBlock;
import com.halfsword.ultratech.block.RadiologicalProcessMachineBlock;
import com.halfsword.ultratech.block.CentrifugeBlock;
import com.halfsword.ultratech.block.CentrifugeHeadBlock;
import com.halfsword.ultratech.block.MiningRobotCollectionTerminalBlock;
import com.halfsword.ultratech.block.MultiblockControllerBlock;
import com.halfsword.ultratech.block.MultiblockPortBlock;
import com.halfsword.ultratech.block.PlantMultiblockControllerBlock;
import com.halfsword.ultratech.block.OxygenGeneratorBlock;
import com.halfsword.ultratech.block.PowerMonitorBlock;
import com.halfsword.ultratech.block.ProbeTerminalBlock;
import com.halfsword.ultratech.block.ResearchWoodenTableBlock;
import com.halfsword.ultratech.block.ResearchTerminalBlock;
import com.halfsword.ultratech.block.ScannerTerminalBlock;
import com.halfsword.ultratech.block.RubberLogBlock;
import com.halfsword.ultratech.block.RuinProtectedBlock;
import com.halfsword.ultratech.block.RuinsDetectorBlock;
import com.halfsword.ultratech.block.RubberSaplingBlock;
import com.halfsword.ultratech.block.SpacecraftNavigationConsoleBlock;
import com.halfsword.ultratech.block.SpaceIndustryTerminalBlock;
import com.halfsword.ultratech.block.StageMachineBlock;
import com.halfsword.ultratech.block.StarChartMarkerTerminalBlock;
import com.halfsword.ultratech.block.SteamTurbineBlock;
import com.halfsword.ultratech.block.StorageBoxBlock;
import com.halfsword.ultratech.block.StrainEnergyPipeBlock;
import com.halfsword.ultratech.block.SuperconductingFactoryControllerBlock;
import com.halfsword.ultratech.block.SciFiMegastructureControllerBlock;
import com.halfsword.ultratech.block.ConceptMachineBlock;
import com.halfsword.ultratech.block.CosmicMegamachineBlock;
import com.halfsword.ultratech.block.SuperconductingLinkBlock;
import com.halfsword.ultratech.block.TallIndustrialCropBlock;
import com.halfsword.ultratech.block.WaterWheelBlock;
import com.halfsword.ultratech.block.WaterWheelPlaceholderBlock;
import com.halfsword.ultratech.block.WaterFlowSensorBlock;
import com.halfsword.ultratech.block.WoodenAqueductBlock;
import com.halfsword.ultratech.block.BasicKineticBufferBlock;
import com.halfsword.ultratech.block.WoodenFluidPipeBlock;
import com.halfsword.ultratech.block.EasterEggBlock;
import com.halfsword.ultratech.block.SpiralAuxiliaryBlock;
import com.halfsword.ultratech.block.WaterPoweredConveyorBlock;
import com.halfsword.ultratech.block.WirelessPowerBlock;
import com.halfsword.ultratech.block.WindmillTowerBlock;
import com.halfsword.ultratech.block.WindmillTowerPlaceholderBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.AlloyMaterial;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.content.FusionFacility;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.content.HydraulicDeviceSpec;
import com.halfsword.ultratech.content.HydraulicPipeSpec;
import com.halfsword.ultratech.content.PneumaticPipeSpec;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.OreHost;
import com.halfsword.ultratech.content.PlanetaryResource;
import com.halfsword.ultratech.content.SpaceIndustryTerminalKind;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import com.halfsword.ultratech.content.SteamTurbineTier;
import com.halfsword.ultratech.content.StorageBoxTier;
import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.multiblock.PlantMultiblockKind;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
import com.halfsword.ultratech.scifi.ConceptMachineKind;
import com.halfsword.ultratech.scifi.CosmicMegamachineKind;
import com.halfsword.ultratech.superconducting.SuperconductingLinkKind;
import com.halfsword.ultratech.item.FluidTankBlockItem;
import com.halfsword.ultratech.item.CreativeEnergyCoreBlockItem;
import com.halfsword.ultratech.item.MaterialComponentBlockItem;
import com.halfsword.ultratech.item.StorageBoxBlockItem;
import com.halfsword.ultratech.item.StageFourBlockItem;
import com.halfsword.ultratech.item.StageMachineBlockItem;
import com.halfsword.ultratech.item.StageOneBlockItem;
import com.halfsword.ultratech.item.StageSixBlockItem;
import com.halfsword.ultratech.item.StageTwoBlockItem;
import com.halfsword.ultratech.item.TooltipBlockItem;
import com.halfsword.ultratech.item.WirelessPowerBlockItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, UltraTech.MODID);

    public static final RegistryObject<Block> STEAM_CACTUS = registerBlock("steam_cactus",
            () -> new EasterEggBlock(EasterEggBlock.Kind.STEAM_CACTUS, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT).strength(0.4F).sound(SoundType.WOOL).noCollission()));
    public static final RegistryObject<Block> CHARRED_CACTUS = registerBlock("charred_cactus",
            () -> new EasterEggBlock(EasterEggBlock.Kind.CHARRED_CACTUS, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK).strength(0.6F).sound(SoundType.STONE).lightLevel(state -> 4)));
    public static final RegistryObject<Block> BUGGED_MACHINE = registerBlock("bugged_machine",
            () -> new EasterEggBlock(EasterEggBlock.Kind.BUGGED_MACHINE, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW).strength(3.0F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> LEGACY_TECH_WRECK = registerBlock("legacy_tech_wreck",
            () -> new EasterEggBlock(EasterEggBlock.Kind.LEGACY_WRECK, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY).strength(2.0F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> WILD_CALCULATOR = registerBlock("wild_calculator",
            () -> new EasterEggBlock(EasterEggBlock.Kind.WILD_CALCULATOR, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK).strength(1.5F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> CAT_ORE_BLOCK = registerBlock("cat_ore_block",
            () -> new EasterEggBlock(EasterEggBlock.Kind.CAT_ORE, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE).strength(2.0F).sound(SoundType.AMETHYST).lightLevel(state -> 7)));
    public static final RegistryObject<Block> CAT_PAW_PRINT = registerBlock("cat_paw_print",
            () -> new EasterEggBlock(EasterEggBlock.Kind.CAT_PAW_PRINT, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY).strength(0.2F).sound(SoundType.WOOL).noCollission()));
    public static final RegistryObject<Block> MANTLE_CARGO_CRATE = registerBlock("mantle_cargo_crate",
            () -> new EasterEggBlock(EasterEggBlock.Kind.MANTLE_CARGO_CRATE, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.5F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> INDUSTRIAL_RUIN_CONSOLE = registerBlock("industrial_ruin_console",
            () -> new EasterEggBlock(EasterEggBlock.Kind.DAMAGED_CONSOLE, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY).strength(2.5F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> RUSTY_SAFE = registerBlock("rusty_safe",
            () -> new EasterEggBlock(EasterEggBlock.Kind.RUSTY_SAFE, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN).strength(3.0F).sound(SoundType.METAL)));
    public static final RegistryObject<Block> ABANDONED_MINING_ROBOT = registerBlock("abandoned_mining_robot",
            () -> new EasterEggBlock(EasterEggBlock.Kind.MINING_ROBOT, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY).strength(2.0F).sound(SoundType.METAL)));

    public static final RegistryObject<Block> BASIC_CRUSHER = registerBlock("basic_crusher",
            () -> new BasicCrusherBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> RESEARCH_TERMINAL = registerBlock("research_terminal",
            () -> new ResearchTerminalBlock(researchTerminalProperties(ComputeTier.TIERS.get(0)), ComputeTier.TIERS.get(0)));

    public static final RegistryObject<Block> BLUEPRINT_RESEARCH_TERMINAL = registerBlock("blueprint_research_terminal",
            () -> new BlueprintResearchTerminalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(5.5F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> AUTOMATION_FACILITY = registerBlock("automation_facility",
            () -> new AutomationFacilityBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(8.0F, 18.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)
                    .lightLevel(state -> 8).noOcclusion()));

    public static final RegistryObject<Block> RESEARCH_WOODEN_TABLE = registerBlock("research_wooden_table",
            () -> new ResearchWoodenTableBlock(stageOneWoodProperties()));
    public static final Map<FusionFacility, RegistryObject<Block>> FUSION_ASSEMBLY_WORKBENCHES =
            registerFusionAssemblyWorkbenches();

    public static final RegistryObject<Block> SCANNER_TERMINAL = registerBlock("scanner_terminal",
            () -> new ScannerTerminalBlock(stageFourMachineProperties()));
    public static final RegistryObject<Block> ARTIFACT_ANALYSIS_TERMINAL = registerBlock("artifact_analysis_terminal",
            () -> new ArtifactAnalysisTerminalBlock(stageFourMachineProperties()));
    public static final RegistryObject<Block> RUINS_DETECTOR = registerBlock("ruins_detector",
            () -> new RuinsDetectorBlock(stageFourMachineProperties()));
    public static final Map<String, RegistryObject<Block>> SUPERCONDUCTING_FACTORY_CONTROLLERS =
            registerSuperconductingFactoryControllers();
    public static final Map<String, RegistryObject<Block>> SCIFI_MEGASTRUCTURE_CONTROLLERS =
            registerSciFiMegastructureControllers();
    public static final Map<String, RegistryObject<Block>> SCIFI_CONCEPT_MACHINES =
            registerSciFiConceptMachines();
    public static final Map<String, RegistryObject<Block>> COSMIC_MEGAMACHINES =
            registerCosmicMegamachines();
    public static final Map<SuperconductingLinkKind, RegistryObject<Block>> SUPERCONDUCTING_LINKS =
            registerSuperconductingLinks();
    public static final Map<SpiralAuxiliaryKind, RegistryObject<Block>> SPIRAL_AUXILIARIES =
            registerSpiralAuxiliaries();

    public static final RegistryObject<Block> WEATHERED_METAL_BLOCK = registerBlock("weathered_metal_block",
            () -> new RuinProtectedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> WEATHERED_GLASS = registerBlock("weathered_glass",
            () -> new RuinProtectedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(1.0F, 2.0F).requiresCorrectToolForDrops().sound(SoundType.GLASS).noOcclusion()));
    public static final RegistryObject<Block> ANCIENT_STEEL = registerBlock("ancient_steel",
            () -> new RuinProtectedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .strength(6.0F, 16.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> ANCIENT_CIRCUITRY = registerBlock("ancient_circuitry",
            () -> new RuinProtectedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
                    .strength(2.0F, 4.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> ANCIENT_CORE = registerBlock("ancient_core",
            () -> new RuinProtectedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                    .strength(10.0F, 32.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)
                    .lightLevel(state -> 10).noLootTable()));
    public static final RegistryObject<Block> ANCIENT_LOCKED_DOOR = registerBlock("ancient_locked_door",
            () -> new AncientLockedDoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));

    public static final RegistryObject<Block> COMPUTE_BROADCAST_TERMINAL = registerBlock("compute_broadcast_terminal",
            () -> new ComputeBroadcastTerminalBlock(stageFourMachineProperties()));

    public static final RegistryObject<Block> INFERENCE_COMPUTE_TERMINAL = registerBlock("inference_compute_terminal",
            () -> new InferenceComputeTerminalBlock(stageFourMachineProperties()));

    public static final RegistryObject<Block> SPACECRAFT_NAVIGATION_CONSOLE = registerBlock("spacecraft_navigation_console",
            () -> new SpacecraftNavigationConsoleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> STAR_CHART_MARKER_TERMINAL = registerBlock("star_chart_marker_terminal",
            () -> new StarChartMarkerTerminalBlock(stageFourMachineProperties()));

    public static final RegistryObject<Block> PROBE_LAUNCH_TERMINAL = registerBlock("probe_launch_terminal",
            () -> new ProbeTerminalBlock(stageFourMachineProperties(), ProbeTerminalBlock.Kind.LAUNCH));

    public static final RegistryObject<Block> PROBE_MONITOR_TERMINAL = registerBlock("probe_monitor_terminal",
            () -> new ProbeTerminalBlock(stageFourMachineProperties(), ProbeTerminalBlock.Kind.MONITOR));

    public static final RegistryObject<Block> PROBE_TRANSCEIVER_TERMINAL = registerBlock("probe_transceiver_terminal",
            () -> new ProbeTerminalBlock(stageFourMachineProperties(), ProbeTerminalBlock.Kind.TRANSCEIVER));

    public static final RegistryObject<Block> RELAY_SIGNAL_STATION_LAUNCH_TERMINAL = registerBlock("relay_signal_station_launch_terminal",
            () -> new ProbeTerminalBlock(stageFourMachineProperties(), ProbeTerminalBlock.Kind.RELAY_LAUNCH));

    public static final RegistryObject<Block> MINING_ROBOT_COLLECTION_TERMINAL = registerBlock("mining_robot_collection_terminal",
            () -> new MiningRobotCollectionTerminalBlock(stageFourMachineProperties()));
    public static final RegistryObject<Block> SPACE_COMPUTE_STATION_LAUNCH_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.SPACE_COMPUTE_LAUNCH);
    public static final RegistryObject<Block> SPACE_COMPUTE_STATION_MONITOR_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.SPACE_COMPUTE_MONITOR);
    public static final RegistryObject<Block> PLANET_GROUND_TRANSFER_STATION_DEPLOY_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.GROUND_TRANSFER_DEPLOY);
    public static final RegistryObject<Block> PLANET_GROUND_TRANSFER_STATION_MONITOR_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.GROUND_TRANSFER_MONITOR);
    public static final RegistryObject<Block> PLANET_ORBIT_TRANSFER_STATION_DEPLOY_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.ORBIT_TRANSFER_DEPLOY);
    public static final RegistryObject<Block> PLANET_ORBIT_TRANSFER_STATION_MONITOR_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.ORBIT_TRANSFER_MONITOR);
    public static final RegistryObject<Block> SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.SPACE_COMPUTE_ASSEMBLY);
    public static final RegistryObject<Block> PLANETARY_PROBE_ASSEMBLY_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.PROBE_ASSEMBLY);
    public static final RegistryObject<Block> RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.RELAY_ASSEMBLY);
    public static final RegistryObject<Block> MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_DEPLOYMENT_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_DEPLOYMENT);
    public static final RegistryObject<Block> MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_MONITOR_TERMINAL = spaceIndustryTerminal(SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR);
    public static final RegistryObject<Block> VIRTUAL_RESOURCE_CONVERTER = spaceIndustryTerminal(SpaceIndustryTerminalKind.VIRTUAL_RESOURCE_CONVERTER);

    public static final RegistryObject<Block> MOON_REGOLITH = registerBlock("moon_regolith",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.6F, 0.6F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> MOON_DUST = registerBlock("moon_dust",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(0.35F, 0.4F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> LIGHT_REGOLITH = registerBlock("light_regolith",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.45F, 0.5F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> FRACTURED_LUNAR_REGOLITH = registerBlock("fractured_lunar_regolith",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.9F, 1.0F).sound(SoundType.GRAVEL)));
    public static final RegistryObject<Block> LUNAR_BASALT = registerBlock("lunar_basalt",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.8F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> ANORTHOSITE = registerBlock("anorthosite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2.4F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> GABBRO = registerBlock("gabbro",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.7F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> PERIDOTITE = registerBlock("peridotite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(3.0F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> PYROXENITE = registerBlock("pyroxenite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.2F, 7.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MOLTEN_IRON_NICKEL = registerBlock("molten_iron_nickel",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).requiresCorrectToolForDrops().lightLevel(state -> 7).sound(SoundType.METAL)));
    public static final RegistryObject<Block> SOLID_IRON_NICKEL_CORE = registerBlock("solid_iron_nickel_core",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(7.0F, 14.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> CRYSTALLINE_IGNEOUS_MOON_ROCK = registerBlock("crystalline_igneous_moon_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.4F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_BRECCIA = registerBlock("lunar_breccia",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.0F, 5.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> KREEP_NORITE = registerBlock("kreep_norite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.8F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> IMPACT_MELT_ROCK = registerBlock("impact_melt_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.6F, 6.5F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> LUNAR_ILMENITE_ORE = registerBlock("lunar_ilmenite_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.2F, 8.0F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_TITANIUM_ORE = registerBlock("lunar_titanium_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 7.0F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_IRON_ORE = registerBlock("lunar_iron_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.8F, 6.0F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_ALUMINUM_ORE = registerBlock("lunar_aluminum_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(2.6F, 6.0F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_SILICON_ORE = registerBlock("lunar_silicon_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.4F, 5.0F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_MAGNESIUM_ORE = registerBlock("lunar_magnesium_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.5F, 5.5F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_COPPER_ORE = registerBlock("lunar_copper_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.8F, 6.0F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_COBALT_ORE = registerBlock("lunar_cobalt_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(3.0F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> LUNAR_NICKEL_ORE = registerBlock("lunar_nickel_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(3.0F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> KREEP_ROCK = registerBlock("kreep_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PURPLE).strength(2.9F, 6.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> OLIVINE_ORE = registerBlock("olivine_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(3.0F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> PYROXENE_ORE = registerBlock("pyroxene_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.2F, 7.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> WATER_ICE = registerBlock("water_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.8F, 1.0F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> IRON_NICKEL_ALLOY_ORE = registerBlock("iron_nickel_alloy_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.5F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> SOLAR_WIND_ENRICHED_REGOLITH = registerBlock("solar_wind_enriched_regolith",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.7F, 0.7F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> MARTIAN_REGOLITH = registerBlock("martian_regolith",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.55F, 0.6F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> MARTIAN_SOIL = registerBlock("martian_soil",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.75F, 0.8F).sound(SoundType.GRAVEL)));
    public static final RegistryObject<Block> MARTIAN_SEDIMENTARY_ROCK = registerBlock("martian_sedimentary_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(2.1F, 5.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MARTIAN_BASALT = registerBlock("martian_basalt",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(2.8F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> MARTIAN_VOLCANIC_GLASS = registerBlock("martian_volcanic_glass",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.4F, 3.5F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> MARTIAN_PUMICE = registerBlock("martian_pumice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(1.2F, 2.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MARTIAN_HEMATITE_ORE = registerBlock("martian_hematite_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.8F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MARTIAN_GYPSUM = registerBlock("martian_gypsum",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.8F, 3.5F).requiresCorrectToolForDrops().sound(SoundType.CALCITE)));
    public static final RegistryObject<Block> MARTIAN_HYDRATED_MINERALS = registerBlock("martian_hydrated_minerals",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.2F, 5.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MARTIAN_DRY_ICE = registerBlock("martian_dry_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.7F, 0.8F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> MARTIAN_SULFIDE_ORE = registerBlock("martian_sulfide_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(3.1F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MARTIAN_IRON_NICKEL_CORE_ORE = registerBlock("martian_iron_nickel_core_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.5F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> MERCURIAN_REGOLITH = registerBlock("mercurian_regolith",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(0.7F, 0.8F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> MERCURIAN_BASALT = registerBlock("mercurian_basalt",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(3.0F, 7.5F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> MERCURIAN_ANORTHOSITE = registerBlock("mercurian_anorthosite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.5F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MERCURIAN_IMPACT_BRECCIA = registerBlock("mercurian_impact_breccia",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.6F, 6.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MERCURIAN_IMPACT_MELT = registerBlock("mercurian_impact_melt",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.2F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> MERCURIAN_GLASSY_MINERALS = registerBlock("mercurian_glassy_minerals",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.8F, 4.0F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> MERCURIAN_SULFIDE_ORE = registerBlock("mercurian_sulfide_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(3.2F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MERCURIAN_CHROMITE_ORE = registerBlock("mercurian_chromite_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.4F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MERCURIAN_HYDROTHERMAL_MINERALS = registerBlock("mercurian_hydrothermal_minerals",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.8F, 6.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> MERCURIAN_IRON_NICKEL_CORE_ORE = registerBlock("mercurian_iron_nickel_core_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.8F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> VENUSIAN_WEATHERED_CRUST = registerBlock("venusian_weathered_crust",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(1.0F, 1.2F).sound(SoundType.GRAVEL)));
    public static final RegistryObject<Block> VENUSIAN_SEDIMENTARY_ROCK = registerBlock("venusian_sedimentary_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(2.4F, 5.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VENUSIAN_VOLCANIC_ROCK = registerBlock("venusian_volcanic_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(2.9F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> VENUSIAN_BASALT = registerBlock("venusian_basalt",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(3.1F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> VENUSIAN_SOLIDIFIED_LAVA = registerBlock("venusian_solidified_lava",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.4F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> VENUSIAN_SULFUR_DEPOSIT = registerBlock("venusian_sulfur_deposit",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.6F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.CALCITE)));
    public static final RegistryObject<Block> VENUSIAN_IRON_OXIDE_ORE = registerBlock("venusian_iron_oxide_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.0F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VENUSIAN_HEAT_RESISTANT_ALLOY_ORE = registerBlock("venusian_heat_resistant_alloy_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.8F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VENUSIAN_SULFIDE_ORE = registerBlock("venusian_sulfide_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(3.3F, 7.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VENUSIAN_COPPER_TIN_ORE = registerBlock("venusian_copper_tin_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.2F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VENUSIAN_NICKEL_ORE = registerBlock("venusian_nickel_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(3.5F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VENUSIAN_PLATINUM_GROUP_ORE = registerBlock("venusian_platinum_group_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.2F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VENUSIAN_IRON_NICKEL_CORE_ORE = registerBlock("venusian_iron_nickel_core_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.8F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> CERES_SURFACE_ICE = registerBlock("ceres_surface_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.8F, 1.2F).friction(0.98F).lightLevel(state -> 2).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> CERES_ICE_ROCK_MIX = registerBlock("ceres_ice_rock_mix",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(1.5F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> CERES_HYDRATED_SILICATE = registerBlock("ceres_hydrated_silicate",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).strength(2.5F, 5.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> CERES_CARBONATE_ROCK = registerBlock("ceres_carbonate_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.8F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.CALCITE)));
    public static final RegistryObject<Block> CERES_SILICATE_ROCK = registerBlock("ceres_silicate_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> CERES_DENSE_SILICATE = registerBlock("ceres_dense_silicate",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.4F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> CERES_IRON_NICKEL_SULFIDE_ORE = registerBlock("ceres_iron_nickel_sulfide_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.4F, 11.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> CERES_CARBONACEOUS_CHONDRITE_ORE = registerBlock("ceres_carbonaceous_chondrite_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.6F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> CERES_AMMONIA_ICE = registerBlock("ceres_ammonia_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.7F, 1.0F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> CERES_CARBONATE_MINERAL = registerBlock("ceres_carbonate_mineral",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.2F, 4.5F).requiresCorrectToolForDrops().sound(SoundType.CALCITE)));
    public static final RegistryObject<Block> CERES_ORGANIC_DEPOSIT = registerBlock("ceres_organic_deposit",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(1.8F, 3.5F).requiresCorrectToolForDrops().sound(SoundType.GRAVEL)));
    public static final RegistryObject<Block> CERES_BRIGHT_SALT_DEPOSIT = registerBlock("ceres_bright_salt_deposit",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.6F, 3.2F).requiresCorrectToolForDrops().lightLevel(state -> 4).sound(SoundType.CALCITE)));
    public static final RegistryObject<Block> VESTA_REGOLITH = registerBlock("vesta_regolith",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(1.0F, 1.4F).sound(SoundType.GRAVEL)));
    public static final RegistryObject<Block> VESTA_BRECCIA = registerBlock("vesta_breccia",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.6F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VESTA_BASALT = registerBlock("vesta_basalt",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.1F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> VESTA_PYROXENITE = registerBlock("vesta_pyroxenite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(3.4F, 8.5F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> VESTA_PERIDOTITE = registerBlock("vesta_peridotite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GREEN).strength(3.5F, 8.5F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> VESTA_DENSE_ROCK = registerBlock("vesta_dense_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.0F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> VESTA_IRON_NICKEL_ALLOY_ORE = registerBlock("vesta_iron_nickel_alloy_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.2F, 9.5F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> VESTA_CHROMIUM_COBALT_ORE = registerBlock("vesta_chromium_cobalt_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.7F, 8.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> VESTA_TUNGSTEN_RHENIUM_ORE = registerBlock("vesta_tungsten_rhenium_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> VESTA_IRON_NICKEL_CORE_ORE = registerBlock("vesta_iron_nickel_core_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.8F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> SATURNIAN_ICE_CRUST = registerBlock("saturnian_ice_crust",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.0F, 1.4F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> SATURNIAN_AMMONIA_ICE = registerBlock("saturnian_ammonia_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.8F, 1.1F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> SATURNIAN_AMMONIA_ICE_ORE = registerBlock("saturnian_ammonia_ice_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.2F, 2.0F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> SATURNIAN_METHANE_ICE_ORE = registerBlock("saturnian_methane_ice_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.2F, 2.0F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> SATURNIAN_ILMENITE_ORE = registerBlock("saturnian_ilmenite_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.4F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> SATURNIAN_NICKEL_COBALT_ORE = registerBlock("saturnian_nickel_cobalt_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.4F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> URANIAN_WATER_ICE_CRUST = registerBlock("uranian_water_ice_crust",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.0F, 1.4F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> URANIAN_METHANE_ICE = registerBlock("uranian_methane_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.9F, 1.3F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> URANIAN_METHANE_ICE_ORE = registerBlock("uranian_methane_ice_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.3F, 2.2F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> URANIAN_HELIUM3_ORE = registerBlock("uranian_helium3_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.4F, 5.0F).requiresCorrectToolForDrops().lightLevel(state -> 3).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> URANIAN_RARE_EARTH_ORE = registerBlock("uranian_rare_earth_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.6F, 8.5F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> URANIAN_IRON_NICKEL_CORE_ORE = registerBlock("uranian_iron_nickel_core_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.6F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> NEPTUNIAN_NITROGEN_ICE = registerBlock("neptunian_nitrogen_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.9F, 1.2F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> NEPTUNIAN_METHANE_ICE = registerBlock("neptunian_methane_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(0.9F, 1.3F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> NEPTUNIAN_NITROGEN_ICE_ORE = registerBlock("neptunian_nitrogen_ice_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.3F, 2.0F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> NEPTUNIAN_METHANE_ICE_ORE = registerBlock("neptunian_methane_ice_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(1.4F, 2.2F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> NEPTUNIAN_PLATINUM_GROUP_ORE = registerBlock("neptunian_platinum_group_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.6F, 11.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> NEPTUNIAN_IRIDIUM_ORE = registerBlock("neptunian_iridium_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.8F, 11.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> PLUTONIAN_NITROGEN_ICE = registerBlock("plutonian_nitrogen_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.9F, 1.2F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> PLUTONIAN_METHANE_ICE = registerBlock("plutonian_methane_ice",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_BLUE).strength(0.9F, 1.2F).friction(0.98F).sound(SoundType.GLASS)));
    public static final RegistryObject<Block> PLUTONIAN_WATER_ICE_ROCK = registerBlock("plutonian_water_ice_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2.2F, 5.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> PLUTONIAN_CARBONACEOUS_CHONDRITE = registerBlock("plutonian_carbonaceous_chondrite",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.4F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> PLUTONIAN_PLUTO_STONE_ORE = registerBlock("plutonian_pluto_stone_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PURPLE).strength(4.2F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> PLUTONIAN_IRON_NICKEL_SULFIDE_ORE = registerBlock("plutonian_iron_nickel_sulfide_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.6F, 12.0F).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final RegistryObject<Block> IONIAN_SULFUR_BLOCK = registerBlock("ionian_sulfur_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.2F, 2.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final RegistryObject<Block> IONIAN_VOLCANIC_ROCK = registerBlock("ionian_volcanic_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.2F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.BASALT)));
    public static final RegistryObject<Block> IONIAN_SULFIDE_ORE = registerBlock("ionian_sulfide_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.8F, 9.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> IONIAN_VOLCANIC_GLASS = registerBlock("ionian_volcanic_glass",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> OIL_SAND_ORE = registerBlock("oil_sand_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2.0F, 4.5F).requiresCorrectToolForDrops().sound(SoundType.SAND)));
    public static final RegistryObject<Block> OIL_SHALE_ORE = registerBlock("oil_shale_ore",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));
    public static final Map<String, RegistryObject<Block>> PLANETARY_SURFACE_BLOCKS = registerPlanetarySurfaceBlocks();
    public static final Map<String, RegistryObject<Block>> PLANETARY_RESOURCE_ORES = registerPlanetaryResourceOres();
    public static final RegistryObject<Block> HELIUM3_COLLECTOR = registerBlock("helium3_collector",
            () -> new Helium3CollectorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));
    public static final RegistryObject<Block> OXYGEN_GENERATOR = registerBlock("oxygen_generator",
            () -> new OxygenGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));
    public static final RegistryObject<Block> ATMOSPHERIC_EXTRACTOR = registerBlock("atmospheric_extractor",
            () -> new AtmosphericExtractorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.2F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    public static final RegistryObject<Block> CERES_MINING_OUTPOST = registerBlock("ceres_mining_outpost",
            () -> new CeresMachineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.8F, 9.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion(), CeresMachineBlock.Kind.MINING_OUTPOST));
    public static final RegistryObject<Block> CERES_ICE_DRILL = registerBlock("ceres_ice_drill",
            () -> new CeresMachineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion(), CeresMachineBlock.Kind.ICE_DRILL));
    public static final RegistryObject<Block> LUNAR_HEATER = registerBlock("lunar_heater",
            () -> new LunarFacilityBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 7.0F).requiresCorrectToolForDrops().lightLevel(state -> 10).sound(SoundType.METAL), LunarFacilityBlock.Type.HEATER));
    public static final RegistryObject<Block> LUNAR_COOLER = registerBlock("lunar_cooler",
            () -> new LunarFacilityBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 7.0F).requiresCorrectToolForDrops().sound(SoundType.METAL), LunarFacilityBlock.Type.COOLER));
    public static final RegistryObject<Block> SEALED_LUNAR_BASE_BLOCK = registerBlock("sealed_lunar_base_block",
            () -> new LunarFacilityBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL), LunarFacilityBlock.Type.SEALED_BASE));

    public static final Map<String, RegistryObject<Block>> RESEARCH_TERMINAL_BLOCKS = registerResearchTerminalBlocks();

    public static final RegistryObject<Block> INDUSTRIAL_STEEL_BLOCK = registerBlock("industrial_steel_block",
            () -> new Block(industrialSteelProperties()));
    public static final RegistryObject<Block> MULTIBLOCK_BLAST_FURNACE_CONTROLLER = registerBlock("multiblock_blast_furnace_controller",
            () -> new MultiblockControllerBlock(industrialSteelProperties().lightLevel(state -> 5)));
    public static final RegistryObject<Block> MULTIBLOCK_ITEM_INPUT_PORT = registerBlock("multiblock_item_input_port",
            () -> new MultiblockPortBlock(industrialSteelProperties(), MultiblockTier.REINFORCED, MultiblockPortType.ITEM_INPUT));
    public static final RegistryObject<Block> MULTIBLOCK_ITEM_OUTPUT_PORT = registerBlock("multiblock_item_output_port",
            () -> new MultiblockPortBlock(industrialSteelProperties(), MultiblockTier.REINFORCED, MultiblockPortType.ITEM_OUTPUT));
    public static final RegistryObject<Block> MULTIBLOCK_ENERGY_PORT = registerBlock("multiblock_energy_port",
            () -> new MultiblockPortBlock(industrialSteelProperties().lightLevel(state -> 3), MultiblockTier.REINFORCED, MultiblockPortType.ENERGY_INPUT));
    public static final RegistryObject<Block> MULTIBLOCK_FLUID_PORT = registerBlock("multiblock_fluid_port",
            () -> new MultiblockPortBlock(industrialSteelProperties(), MultiblockTier.REINFORCED, MultiblockPortType.FLUID_INPUT));
    public static final RegistryObject<Block> MULTIBLOCK_FLUID_OUTPUT_PORT = registerBlock("multiblock_fluid_output_port",
            () -> new MultiblockPortBlock(industrialSteelProperties().lightLevel(state -> 2), MultiblockTier.REINFORCED, MultiblockPortType.FLUID_OUTPUT));
    public static final Map<MultiblockTier, Map<MultiblockComponentType, RegistryObject<Block>>> MULTIBLOCK_COMPONENT_BLOCKS =
            registerMultiblockComponentBlocks();
    public static final Map<MultiblockTier, RegistryObject<Block>> MULTIBLOCK_CASINGS = collectMachineCasings();
    public static final Map<MultiblockTier, Map<MultiblockPortType, RegistryObject<Block>>> MULTIBLOCK_PORTS = registerMultiblockPorts();
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_STAIRS = registerBlock("industrial_steel_stairs",
            () -> new StairBlock(() -> INDUSTRIAL_STEEL_BLOCK.get().defaultBlockState(), industrialSteelProperties()));
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_SLAB = registerBlock("industrial_steel_slab",
            () -> new SlabBlock(industrialSteelProperties()));
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_FENCE = registerBlock("industrial_steel_fence",
            () -> new FenceBlock(industrialSteelProperties().noOcclusion()));
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_FENCE_GATE = registerBlock("industrial_steel_fence_gate",
            () -> new FenceGateBlock(industrialSteelProperties().noOcclusion(), SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_DOOR_CLOSE));
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_BUTTON = registerBlock("industrial_steel_button",
            () -> new ButtonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(0.5F)
                    .noCollission()
                    .sound(SoundType.METAL), BlockSetType.IRON, 20, false));
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_PRESSURE_PLATE = registerBlock("industrial_steel_pressure_plate",
            () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.MOBS,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(0.5F)
                            .noCollission()
                            .sound(SoundType.METAL), BlockSetType.IRON));
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_TRAPDOOR = registerBlock("industrial_steel_trapdoor",
            () -> new TrapDoorBlock(industrialSteelProperties().noOcclusion(), BlockSetType.IRON));
    public static final RegistryObject<Block> INDUSTRIAL_STEEL_DOOR = registerDoorBlock("industrial_steel_door",
            () -> new DoorBlock(industrialSteelProperties().noOcclusion(), BlockSetType.IRON));

    public static final Map<String, RegistryObject<Block>> RAW_BLOCKS = registerRawBlocks();
    public static final Map<String, Map<OreHost, RegistryObject<Block>>> ORE_BLOCKS = registerOreBlocks();
    public static final Map<String, RegistryObject<Block>> MATERIAL_BLOCKS = registerMaterialBlocks();
    public static final Map<String, RegistryObject<Block>> STAGE_MACHINES = registerStageMachines();
    public static final RegistryObject<Block> WATER_WHEEL_PLACEHOLDER = registerBlockWithoutItem("water_wheel_placeholder",
            () -> new WaterWheelPlaceholderBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.8F, 4.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .noLootTable()));
    public static final RegistryObject<Block> WINDMILL_TOWER_PLACEHOLDER = registerBlockWithoutItem("windmill_tower_placeholder",
            () -> new WindmillTowerPlaceholderBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.8F, 4.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .noLootTable()));
    public static final Map<String, RegistryObject<Block>> WIRELESS_POWER_BLOCKS = registerWirelessPowerBlocks();
    public static final RegistryObject<Block> WOODEN_ITEM_PIPE = registerStageOneBlock("wooden_item_pipe",
            () -> new WoodenItemPipeBlock(stageOneWoodProperties()), "tooltip.ultratech.stage1.wooden_item_pipe.role", "tooltip.ultratech.param.transfer_rate", "1", "i/s");
    public static final RegistryObject<Block> HAND_CRANK = registerStageOneBlock("hand_crank",
            () -> new HandCrankBlock(stageOneWoodProperties()), "tooltip.ultratech.stage1.hand_crank.role", "tooltip.ultratech.param.power", "2", "FE/t");

    public static final RegistryObject<Block> WATER_FLOW_SENSOR = registerStageTwoBlock("water_flow_sensor",
            () -> new WaterFlowSensorBlock(stageTwoMachineProperties()), "tooltip.ultratech.stage2.water_flow_sensor.role", "tooltip.ultratech.param.redstone", "1-15", "");
    public static final RegistryObject<Block> WOODEN_AQUEDUCT = registerStageTwoBlock("wooden_aqueduct",
            () -> new WoodenAqueductBlock(stageTwoWoodProperties()), "tooltip.ultratech.stage2.wooden_aqueduct.role", "tooltip.ultratech.param.flow_path", "extended", "");
    public static final RegistryObject<Block> BASIC_KINETIC_BUFFER = registerStageTwoBlock("basic_kinetic_buffer",
            () -> new BasicKineticBufferBlock(stageTwoMachineProperties()), "tooltip.ultratech.stage2.basic_kinetic_buffer.role", "tooltip.ultratech.param.capacity", "50000", "FE");
    public static final RegistryObject<Block> KINETIC_OUTPUT_SHAFT = registerStageTwoBlock("kinetic_output_shaft",
            () -> new KineticOutputShaftBlock(stageTwoMachineProperties()), "tooltip.ultratech.stage2.kinetic_output_shaft.role", "tooltip.ultratech.param.transfer_rate", "128", "SU/t");
    public static final RegistryObject<Block> LOW_PRESSURE_STEAM_TURBINE = registerBlock("low_pressure_steam_turbine",
            () -> new SteamTurbineBlock(stageFourMachineProperties(), SteamTurbineTier.LOW_PRESSURE));
    public static final RegistryObject<Block> HIGH_PRESSURE_STEAM_TURBINE = registerBlock("high_pressure_steam_turbine",
            () -> new SteamTurbineBlock(stageSixMachineProperties(), SteamTurbineTier.HIGH_PRESSURE));
    public static final RegistryObject<Block> WOODEN_FLUID_PIPE = registerStageTwoBlock("wooden_fluid_pipe",
            () -> new WoodenFluidPipeBlock(stageTwoWoodProperties()), "tooltip.ultratech.stage2.wooden_fluid_pipe.role", "tooltip.ultratech.param.transfer_rate", "50", "mB/t");
    public static final RegistryObject<Block> WATER_POWERED_CONVEYOR = registerStageTwoBlock("water_powered_conveyor",
            () -> new WaterPoweredConveyorBlock(stageTwoWoodProperties()), "tooltip.ultratech.stage2.water_powered_conveyor.role", "tooltip.ultratech.param.transfer_rate", "1", "i/s");
    public static final RegistryObject<Block> POWER_MONITOR = registerStageFourBlock("power_monitor",
            () -> new PowerMonitorBlock(stageFourMachineProperties()), "tooltip.ultratech.stage4.power_monitor.role", "tooltip.ultratech.param.redstone", "0-15", "");
    public static final RegistryObject<Block> STRAIN_ENERGY_PIPE = registerStageFourBlock("strain_energy_pipe",
            () -> new StrainEnergyPipeBlock(stageFourMachineProperties(), () -> UltraTechConfig.STRAIN_PIPE_TRANSFER_MILLI_SU.get()),
            "tooltip.ultratech.stage4.strain_energy_pipe.role", "tooltip.ultratech.param.transfer_rate", "128", "SU/t");
    public static final RegistryObject<Block> REINFORCED_STRAIN_ENERGY_PIPE = registerStageFourBlock("reinforced_strain_energy_pipe",
            () -> new StrainEnergyPipeBlock(stageFourMachineProperties(), () -> UltraTechConfig.REINFORCED_STRAIN_PIPE_TRANSFER_MILLI_SU.get()),
            "tooltip.ultratech.stage4.reinforced_strain_energy_pipe.role", "tooltip.ultratech.param.transfer_rate", "512", "SU/t");
    public static final RegistryObject<Block> RESONANT_STRAIN_ENERGY_PIPE = registerStageFourBlock("resonant_strain_energy_pipe",
            () -> new StrainEnergyPipeBlock(stageFourMachineProperties(), () -> UltraTechConfig.RESONANT_STRAIN_PIPE_TRANSFER_MILLI_SU.get()),
            "tooltip.ultratech.stage4.resonant_strain_energy_pipe.role", "tooltip.ultratech.param.transfer_rate", "2048", "SU/t");

    public static final RegistryObject<Block> ADVANCED_KINETIC_BUFFER = registerStageSixBlock("advanced_kinetic_buffer",
            () -> new AdvancedKineticBufferBlock(stageSixMachineProperties()), "tooltip.ultratech.stage6.advanced_kinetic_buffer.role", "tooltip.ultratech.param.capacity", "500000", "SU");

    public static final RegistryObject<Block> CONDUIT_BUNDLE = registerBlock("conduit_bundle",
            () -> new ConduitBundleBlock(stageFourMachineProperties()));
    public static final RegistryObject<Block> CREATIVE_ENERGY_CORE = registerCreativeEnergyCoreBlock();
    public static final Map<String, RegistryObject<Block>> STORAGE_BOX_BLOCKS = registerStorageBoxBlocks();
    public static final Map<String, RegistryObject<Block>> FLUID_TANK_BLOCKS = registerFluidTankBlocks();
    public static final Map<String, RegistryObject<Block>> CREATIVE_INFINITE_FLUID_TANK_BLOCKS = registerCreativeInfiniteFluidTankBlocks();

    public static final RegistryObject<Block> INDUSTRIAL_HEMP_CROP = registerBlockWithoutItem("industrial_hemp_crop",
            () -> new TallIndustrialCropBlock(cropProperties(), ModBlocks::industrialHempSeeds));
    public static final RegistryObject<Block> SORGHUM_CROP = registerBlockWithoutItem("sorghum_crop",
            () -> new TallIndustrialCropBlock(cropProperties(), ModBlocks::sorghumSeeds));
    public static final RegistryObject<Block> BLUEBERRY_CROP = registerBlockWithoutItem("blueberry_crop",
            () -> new IndustrialCropBlock(cropProperties(), ModBlocks::blueberrySeeds));
    public static final RegistryObject<Block> CALENDULA_CROP = registerBlockWithoutItem("calendula_crop",
            () -> new IndustrialCropBlock(cropProperties(), ModBlocks::calendulaSeeds));
    public static final RegistryObject<Block> RUBBER_TREE_CROP = registerBlockWithoutItem("rubber_tree_crop",
            () -> new TallIndustrialCropBlock(cropProperties(), ModBlocks::rubberTreeSeeds));
    public static final RegistryObject<Block> RUBBER_LOG = registerBlock("rubber_log",
            () -> new RubberLogBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .randomTicks()));
    public static final RegistryObject<Block> RUBBER_LEAVES = registerBlock("rubber_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .sound(SoundType.GRASS)
                    .noOcclusion()));
    public static final RegistryObject<Block> RUBBER_TREE_SAPLING = registerBlockWithoutItem("rubber_tree_sapling",
            () -> new RubberSaplingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .noCollission()));
    public static final RegistryObject<Block> OIL_PALM_CROP = registerBlockWithoutItem("oil_palm_crop",
            () -> new TallIndustrialCropBlock(cropProperties(), ModBlocks::oilPalmSeeds));
    public static final RegistryObject<Block> CASTOR_CROP = registerBlockWithoutItem("castor_crop",
            () -> new IndustrialCropBlock(cropProperties(), ModBlocks::castorSeeds));
    public static final RegistryObject<Block> SISAL_CROP = registerBlockWithoutItem("sisal_crop",
            () -> new TallIndustrialCropBlock(cropProperties(), ModBlocks::sisalSeeds));
    public static final RegistryObject<Block> JOJOBA_CROP = registerBlockWithoutItem("jojoba_crop",
            () -> new IndustrialCropBlock(cropProperties(), ModBlocks::jojobaSeeds));
    public static final RegistryObject<CentrifugeHeadBlock> CENTRIFUGE_HEAD = registerBlockWithoutItem(
            CentrifugeHeadBlock.ID, () -> new CentrifugeHeadBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(4.4F, 8F).sound(SoundType.METAL)
                    .requiresCorrectToolForDrops().noLootTable().noOcclusion()));
    public static final Map<String, RegistryObject<Block>> INDUSTRIAL_PROCESS_MACHINES = registerIndustrialProcessMachines();
    public static final Map<String, RegistryObject<Block>> HYDRAULIC_PIPE_BLOCKS = registerHydraulicPipes();
    public static final Map<String, RegistryObject<Block>> HYDRAULIC_DEVICE_BLOCKS = registerHydraulicDevices();
    public static final Map<String, RegistryObject<Block>> PNEUMATIC_PIPE_BLOCKS = registerPneumaticPipes();

    public static final RegistryObject<Item> INDUSTRIAL_HEMP_SEEDS = ModItems.ITEMS.register("industrial_hemp_seeds",
            () -> new ItemNameBlockItem(industrialHempCrop(), new Item.Properties()));
    public static final RegistryObject<Item> SORGHUM_SEEDS = ModItems.ITEMS.register("sorghum_seeds",
            () -> new ItemNameBlockItem(sorghumCrop(), new Item.Properties()));
    public static final RegistryObject<Item> BLUEBERRY_SEEDS = ModItems.ITEMS.register("blueberry_seeds",
            () -> new ItemNameBlockItem(blueberryCrop(), new Item.Properties()));
    public static final RegistryObject<Item> CALENDULA_SEEDS = ModItems.ITEMS.register("calendula_seeds",
            () -> new ItemNameBlockItem(calendulaCrop(), new Item.Properties()));
    public static final RegistryObject<Item> RUBBER_TREE_SEEDS = ModItems.ITEMS.register("rubber_tree_seeds",
            () -> new BlockItem(RUBBER_TREE_SAPLING.get(), new Item.Properties()));
    public static final RegistryObject<Item> OIL_PALM_SEEDS = ModItems.ITEMS.register("oil_palm_seeds",
            () -> new ItemNameBlockItem(oilPalmCrop(), new Item.Properties()));
    public static final RegistryObject<Item> CASTOR_SEEDS = ModItems.ITEMS.register("castor_seeds",
            () -> new ItemNameBlockItem(castorCrop(), new Item.Properties()));
    public static final RegistryObject<Item> SISAL_SEEDS = ModItems.ITEMS.register("sisal_seeds",
            () -> new ItemNameBlockItem(sisalCrop(), new Item.Properties()));
    public static final RegistryObject<Item> JOJOBA_SEEDS = ModItems.ITEMS.register("jojoba_seeds",
            () -> new ItemNameBlockItem(jojobaCrop(), new Item.Properties()));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new BlockItem(registeredBlock.get(), new Item.Properties()));
        return registeredBlock;
    }

    public static RegistryObject<Block> multiblockCasing(MultiblockTier tier) {
        return multiblockComponent(tier, MultiblockComponentType.MACHINE_CASING);
    }

    public static RegistryObject<Block> multiblockComponent(MultiblockTier tier, MultiblockComponentType componentType) {
        Map<MultiblockComponentType, RegistryObject<Block>> components = MULTIBLOCK_COMPONENT_BLOCKS.get(tier);
        if (components == null || !components.containsKey(componentType)) {
            throw new IllegalArgumentException("No " + componentType.id() + " registered for " + tier.id());
        }
        return components.get(componentType);
    }

    public static RegistryObject<Block> multiblockPort(MultiblockTier tier, MultiblockPortType portType) {
        Map<MultiblockPortType, RegistryObject<Block>> ports = MULTIBLOCK_PORTS.get(tier);
        if (ports == null || !ports.containsKey(portType)) {
            throw new IllegalArgumentException("No " + portType.id() + " hatch registered for " + tier.id());
        }
        return ports.get(portType);
    }

    private static Map<MultiblockTier, Map<MultiblockComponentType, RegistryObject<Block>>> registerMultiblockComponentBlocks() {
        Map<MultiblockTier, Map<MultiblockComponentType, RegistryObject<Block>>> tiers = new EnumMap<>(MultiblockTier.class);
        for (MultiblockTier tier : MultiblockTier.values()) {
            Map<MultiblockComponentType, RegistryObject<Block>> components = new EnumMap<>(MultiblockComponentType.class);
            for (MultiblockComponentType componentType : MultiblockComponentType.values()) {
                components.put(componentType, registerBlock(tier.componentBlockName(componentType),
                        () -> new Block(multiblockProperties(tier, componentType))));
            }
            tiers.put(tier, Collections.unmodifiableMap(components));
        }
        return Collections.unmodifiableMap(tiers);
    }

    private static Map<MultiblockTier, RegistryObject<Block>> collectMachineCasings() {
        Map<MultiblockTier, RegistryObject<Block>> casings = new EnumMap<>(MultiblockTier.class);
        for (MultiblockTier tier : MultiblockTier.values()) {
            casings.put(tier, multiblockComponent(tier, MultiblockComponentType.MACHINE_CASING));
        }
        return Collections.unmodifiableMap(casings);
    }

    private static Map<MultiblockTier, Map<MultiblockPortType, RegistryObject<Block>>> registerMultiblockPorts() {
        Map<MultiblockTier, Map<MultiblockPortType, RegistryObject<Block>>> tiers = new EnumMap<>(MultiblockTier.class);
        for (MultiblockTier tier : MultiblockTier.values()) {
            Map<MultiblockPortType, RegistryObject<Block>> ports = new EnumMap<>(MultiblockPortType.class);
            for (MultiblockPortType portType : MultiblockPortType.values()) {
                ports.put(portType, registerBlock(tier.hatchBlockName(portType),
                        () -> new MultiblockPortBlock(multiblockProperties(tier, MultiblockComponentType.MACHINE_CASING), tier, portType)));
            }
            tiers.put(tier, Collections.unmodifiableMap(ports));
        }
        return Collections.unmodifiableMap(tiers);
    }

    private static BlockBehaviour.Properties multiblockProperties(MultiblockTier tier, MultiblockComponentType componentType) {
        int index = MultiblockTier.valuesList().indexOf(tier);
        float reinforcement = componentType == MultiblockComponentType.REINFORCED_MACHINE_CASING ? 1.4F : 1.0F;
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength((3.4F + index * 0.9F) * reinforcement, (7.0F + index * 2.1F) * reinforcement)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static Map<String, RegistryObject<Block>> registerIndustrialProcessMachines() {
        Map<String, RegistryObject<Block>> machines = new LinkedHashMap<>();
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            machines.put(machine.id(), registerBlock(machine.id(),
                    () -> PlantMultiblockKind.isControllerId(machine.id())
                            ? new PlantMultiblockControllerBlock(processMachineProperties(machine),
                            PlantMultiblockKind.byId(machine.id()))
                            : machine.id().equals("molten_salt_electrolytic_cell")
                            ? new MoltenSaltElectrolyticFurnaceBlock(processMachineProperties(machine), machine)
                            : CentrifugeBlock.ID.equals(machine.id())
                            ? new CentrifugeBlock(processMachineProperties(machine), machine)
                            : isRadiologicalMachine(machine.id())
                            ? new RadiologicalProcessMachineBlock(processMachineProperties(machine), machine)
                            : isCryogenicMultiblockMachine(machine.id())
                            ? new CryogenicMultiblockMachineBlock(processMachineProperties(machine), machine)
                            : isOpticalMultiblockMachine(machine.id())
                            ? new OpticalMultiblockMachineBlock(processMachineProperties(machine), machine)
                            : isMicrowaveMachine(machine.id())
                            ? new MicrowaveProcessMachineBlock(processMachineProperties(machine), machine)
                            : InstrumentedProcessMachineBlock.supports(machine.id())
                            ? new InstrumentedProcessMachineBlock(processMachineProperties(machine), machine)
                            : new IndustrialProcessMachineBlock(processMachineProperties(machine), machine)));
        }
        return Collections.unmodifiableMap(machines);
    }

    private static boolean isCryogenicMultiblockMachine(String id) {
        return id.equals("air_fractionation_column")
                || id.equals("cryogenic_storage_tank")
                || id.equals("dilution_refrigerator");
    }

    private static boolean isRadiologicalMachine(String id) {
        return IndustrialProcessMachine.byId(id).module() == IndustrialProcessModule.NUCLEAR_FUEL_CYCLE;
    }

    private static boolean isOpticalMultiblockMachine(String id) {
        return id.equals("optical_glass_melting_furnace")
                || id.equals("optical_fiber_drawing_tower")
                || id.equals("quantum_mbe_system")
                || id.equals("ceramic_high_temperature_sintering_furnace")
                || id.equals("ceramic_hot_isostatic_press")
                || id.equals("heat_pump_system")
                || id.equals("circulating_cooling_water_system")
                || id.equals("lunar_mining_platform")
                || id.equals("vacuum_induction_melting_furnace")
                || id.equals("superalloy_vacuum_arc_remelting_furnace")
                || id.equals("electroslag_remelting_furnace");
    }

    private static boolean isMicrowaveMachine(String id) {
        return IndustrialProcessMachine.byId(id).module() == IndustrialProcessModule.MICROWAVE;
    }

    private static Map<String, RegistryObject<Block>> registerHydraulicPipes() {
        Map<String, RegistryObject<Block>> pipes = new LinkedHashMap<>();
        for (HydraulicPipeSpec spec : HydraulicPipeSpec.SPECS) {
            pipes.put(spec.id(), registerBlock(spec.id(), () -> new HydraulicPipeBlock(hydraulicProperties(), spec)));
        }
        return Collections.unmodifiableMap(pipes);
    }

    private static Map<String, RegistryObject<Block>> registerHydraulicDevices() {
        Map<String, RegistryObject<Block>> devices = new LinkedHashMap<>();
        for (HydraulicDeviceSpec spec : HydraulicDeviceSpec.SPECS) {
            devices.put(spec.id(), registerBlock(spec.id(), () -> new HydraulicDeviceBlock(hydraulicProperties(), spec)));
        }
        return Collections.unmodifiableMap(devices);
    }

    private static Map<String, RegistryObject<Block>> registerPneumaticPipes() {
        Map<String, RegistryObject<Block>> pipes = new LinkedHashMap<>();
        for (PneumaticPipeSpec spec : PneumaticPipeSpec.SPECS) {
            pipes.put(spec.id(), registerBlock(spec.id(), () -> new PneumaticPipeBlock(hydraulicProperties(), spec)));
        }
        return Collections.unmodifiableMap(pipes);
    }

    private static RegistryObject<Block> spaceIndustryTerminal(SpaceIndustryTerminalKind kind) {
        return registerBlock(kind.id(), () -> new SpaceIndustryTerminalBlock(stageFourMachineProperties(), kind));
    }


    private static <T extends Block> RegistryObject<T> registerStageOneBlock(String name, Supplier<T> block, String roleKey, String statKey, Object statValue, String statUnit) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new StageOneBlockItem(registeredBlock.get(), new Item.Properties(), roleKey, statKey, statValue, statUnit));
        return registeredBlock;
    }

    private static <T extends Block> RegistryObject<T> registerStageTwoBlock(String name, Supplier<T> block, String roleKey, String statKey, Object statValue, String statUnit) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new StageTwoBlockItem(registeredBlock.get(), new Item.Properties(), roleKey, statKey, statValue, statUnit));
        return registeredBlock;
    }

    private static <T extends Block> RegistryObject<T> registerStageFourBlock(String name, Supplier<T> block, String roleKey, String statKey, Object statValue, String statUnit) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new StageFourBlockItem(registeredBlock.get(), new Item.Properties(), roleKey, statKey, statValue, statUnit));
        return registeredBlock;
    }

    private static <T extends Block> RegistryObject<T> registerStageSixBlock(String name, Supplier<T> block, String roleKey, String statKey, Object statValue, String statUnit) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new StageSixBlockItem(registeredBlock.get(), new Item.Properties(), roleKey, statKey, statValue, statUnit));
        return registeredBlock;
    }

    private static <T extends Block> RegistryObject<T> registerBlockWithTooltip(String name, Supplier<T> block,
                                                                                NativeMetal.MiningTier miningTier,
                                                                                float hardness) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new TooltipBlockItem(registeredBlock.get(), new Item.Properties(), miningTier, hardness));
        return registeredBlock;
    }

    private static <T extends Block> RegistryObject<T> registerMaterialBlock(String name, Supplier<T> block,
                                                                            String materialName, String stageRange,
                                                                            float hardness, int conductivity) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new MaterialComponentBlockItem(registeredBlock.get(), new Item.Properties(),
                materialName, stageRange, hardness, conductivity));
        return registeredBlock;
    }

    private static <T extends Block> RegistryObject<T> registerDoorBlock(String name, Supplier<T> block) {
        RegistryObject<T> registeredBlock = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new DoubleHighBlockItem(registeredBlock.get(), new Item.Properties()));
        return registeredBlock;
    }

    private static <T extends Block> RegistryObject<T> registerBlockWithoutItem(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    private static BlockBehaviour.Properties industrialSteelProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 9.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static Map<String, RegistryObject<Block>> registerResearchTerminalBlocks() {
        Map<String, RegistryObject<Block>> terminals = new LinkedHashMap<>();
        terminals.put(ComputeTier.TIERS.get(0).id(), RESEARCH_TERMINAL);
        for (int index = 1; index < ComputeTier.TIERS.size(); index++) {
            ComputeTier tier = ComputeTier.TIERS.get(index);
            String name = tier.id() + "_research_terminal";
            terminals.put(tier.id(), registerBlock(name,
                    () -> new ResearchTerminalBlock(researchTerminalProperties(tier), tier)));
        }
        return Collections.unmodifiableMap(terminals);
    }

    private static Map<FusionFacility, RegistryObject<Block>> registerFusionAssemblyWorkbenches() {
        Map<FusionFacility, RegistryObject<Block>> workbenches = new EnumMap<>(FusionFacility.class);
        for (FusionFacility facility : List.of(FusionFacility.L2_4X4, FusionFacility.L3_5X5,
                FusionFacility.L4_6X6, FusionFacility.L5_7X7, FusionFacility.L6_8X8,
                FusionFacility.L7_9X9, FusionFacility.L8_10X10,
                FusionFacility.PRECISION_ASSEMBLY_LINE, FusionFacility.INDUSTRIAL_ASSEMBLER)) {
            workbenches.put(facility, registerBlock("fusion_assembly_" + facility.id(),
                    () -> new FusionAssemblyWorkbenchBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE).strength(8.0F, 24.0F)
                            .requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 5),
                            facility)));
        }
        return Collections.unmodifiableMap(workbenches);
    }

    private static Map<String, RegistryObject<Block>> registerSuperconductingFactoryControllers() {
        Map<String, RegistryObject<Block>> controllers = new LinkedHashMap<>();
        for (SuperconductingFactoryKind kind : SuperconductingFactoryKind.values()) {
            controllers.put(kind.id(), registerBlock(kind.id(), () -> new SuperconductingFactoryControllerBlock(
                    stageSixMachineProperties().lightLevel(state -> 5), kind)));
        }
        return Collections.unmodifiableMap(controllers);
    }

    private static Map<String, RegistryObject<Block>> registerSciFiMegastructureControllers() {
        Map<String, RegistryObject<Block>> controllers = new LinkedHashMap<>();
        for (SciFiMegastructureKind kind : SciFiMegastructureKind.values()) {
            controllers.put(kind.id(), registerBlock(kind.id(), () -> new SciFiMegastructureControllerBlock(
                    stageSixMachineProperties().strength(20.0F, 1_200.0F).lightLevel(state -> 7), kind)));
        }
        return Collections.unmodifiableMap(controllers);
    }

    private static Map<String, RegistryObject<Block>> registerSciFiConceptMachines() {
        Map<String, RegistryObject<Block>> machines = new LinkedHashMap<>();
        for (ConceptMachineKind kind : ConceptMachineKind.values()) {
            machines.put(kind.id(), registerBlock(kind.id(), () -> new ConceptMachineBlock(
                    stageSixMachineProperties().strength(18.0F, 1_200.0F).lightLevel(state -> 6), kind)));
        }
        return Collections.unmodifiableMap(machines);
    }

    private static Map<String, RegistryObject<Block>> registerCosmicMegamachines() {
        Map<String, RegistryObject<Block>> machines = new LinkedHashMap<>();
        for (CosmicMegamachineKind kind : CosmicMegamachineKind.values()) {
            machines.put(kind.id(), registerBlock(kind.id(), () -> new CosmicMegamachineBlock(
                    stageSixMachineProperties().strength(25.0F, 1_800.0F).lightLevel(state -> 8), kind)));
        }
        return Collections.unmodifiableMap(machines);
    }

    private static Map<SuperconductingLinkKind, RegistryObject<Block>> registerSuperconductingLinks() {
        Map<SuperconductingLinkKind, RegistryObject<Block>> links = new EnumMap<>(SuperconductingLinkKind.class);
        for (SuperconductingLinkKind kind : SuperconductingLinkKind.values()) {
            links.put(kind, registerBlock(kind.id(), () -> new SuperconductingLinkBlock(
                    stageSixMachineProperties().lightLevel(state ->
                            kind == SuperconductingLinkKind.MAGNETIC_FIELD_CONDUCTOR ? 6 : 2), kind)));
        }
        return Collections.unmodifiableMap(links);
    }

    private static Map<SpiralAuxiliaryKind, RegistryObject<Block>> registerSpiralAuxiliaries() {
        Map<SpiralAuxiliaryKind, RegistryObject<Block>> modules = new EnumMap<>(SpiralAuxiliaryKind.class);
        for (SpiralAuxiliaryKind kind : SpiralAuxiliaryKind.values()) {
            modules.put(kind, registerBlock(kind.id(), () -> new SpiralAuxiliaryBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.5F, 12.0F)
                            .requiresCorrectToolForDrops().sound(SoundType.METAL),
                    kind)));
        }
        return Collections.unmodifiableMap(modules);
    }

    private static BlockBehaviour.Properties researchTerminalProperties(ComputeTier tier) {
        return BlockBehaviour.Properties.of()
                .mapColor(tier.stage() >= 25 ? MapColor.COLOR_PURPLE : MapColor.METAL)
                .strength(5.0F + ComputeTier.indexOf(tier) * 0.75F, 10.0F + ComputeTier.indexOf(tier) * 2.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion();
    }




    private static BlockBehaviour.Properties stageOneWoodProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties stageTwoWoodProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.4F, 3.4F)
                .sound(SoundType.WOOD)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties stageTwoMachineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.8F, 4.0F)
                .sound(SoundType.WOOD)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties stageFourMachineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(4.2F, 7.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties stageSixMachineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.2F, 9.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private static Map<String, RegistryObject<Block>> registerFluidTankBlocks() {
        Map<String, RegistryObject<Block>> tanks = new LinkedHashMap<>();
        for (FluidTankTier tier : FluidTankTier.TIERS) {
            RegistryObject<Block> registeredBlock = BLOCKS.register(tier.blockName(),
                    () -> new FluidTankBlock(fluidTankProperties(tier), tier));
            ModItems.ITEMS.register(tier.blockName(),
                    () -> new FluidTankBlockItem(registeredBlock.get(), new Item.Properties(), tier));
            tanks.put(tier.id(), registeredBlock);
        }
        return Collections.unmodifiableMap(tanks);
    }

    private static Map<String, RegistryObject<Block>> registerStorageBoxBlocks() {
        Map<String, RegistryObject<Block>> boxes = new LinkedHashMap<>();
        for (StorageBoxTier tier : StorageBoxTier.TIERS) {
            RegistryObject<Block> registeredBlock = BLOCKS.register(tier.blockName(),
                    () -> new StorageBoxBlock(fluidTankProperties(FluidTankTier.TIERS.get(Math.min(FluidTankTier.TIERS.size() - 1, StorageBoxTier.TIERS.indexOf(tier)))), tier));
            ModItems.ITEMS.register(tier.blockName(),
                    () -> new StorageBoxBlockItem(registeredBlock.get(), new Item.Properties(), tier));
            boxes.put(tier.id(), registeredBlock);
        }
        return Collections.unmodifiableMap(boxes);
    }

    private static Map<String, RegistryObject<Block>> registerCreativeInfiniteFluidTankBlocks() {
        Map<String, RegistryObject<Block>> tanks = new LinkedHashMap<>();
        tanks.put("water", registerCreativeInfiniteFluidTankBlock("water", () -> Fluids.WATER, MapColor.WATER));
        tanks.put("lava", registerCreativeInfiniteFluidTankBlock("lava", () -> Fluids.LAVA, MapColor.COLOR_ORANGE));
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            tanks.put(fluid.id(), registerCreativeInfiniteFluidTankBlock(fluid.id(), () -> ModFluids.FLUID_SETS.get(fluid.id()).source.get(), MapColor.COLOR_PURPLE));
        }
        return Collections.unmodifiableMap(tanks);
    }

    private static Map<String, RegistryObject<Block>> registerPlanetarySurfaceBlocks() {
        Map<String, RegistryObject<Block>> blocks = new LinkedHashMap<>();
        for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
            blocks.put(planet.id(), registerBlock(planet.surfaceBlockName(),
                    () -> new Block(BlockBehaviour.Properties.of()
                            .mapColor(planet.mapColor())
                            .strength(2.6F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE))));
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static Map<String, RegistryObject<Block>> registerPlanetaryResourceOres() {
        Map<String, RegistryObject<Block>> blocks = new LinkedHashMap<>();
        for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
            blocks.put(planet.id(), registerBlock(planet.oreBlockName(),
                    () -> new Block(BlockBehaviour.Properties.of()
                            .mapColor(planet.mapColor())
                            .strength(3.6F, 8.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE))));
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static RegistryObject<Block> registerCreativeInfiniteFluidTankBlock(String fluidId, Supplier<? extends Fluid> fluidSupplier, MapColor mapColor) {
        String name = "creative_infinite_" + fluidId + "_tank";
        RegistryObject<Block> registeredBlock = BLOCKS.register(name,
                () -> new CreativeInfiniteFluidTankBlock(BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .strength(-1.0F, 3600000.0F)
                        .noLootTable()
                        .sound(SoundType.METAL)
                        .noOcclusion(), fluidId, fluidSupplier));
        ModItems.ITEMS.register(name, () -> new BlockItem(registeredBlock.get(), new Item.Properties().fireResistant()));
        return registeredBlock;
    }

    private static RegistryObject<Block> registerCreativeEnergyCoreBlock() {
        RegistryObject<Block> registeredBlock = BLOCKS.register("creative_energy_core",
                () -> new CreativeEnergyCoreBlock(BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_PURPLE)
                        .strength(-1.0F, 3600000.0F)
                        .noLootTable()
                        .lightLevel(state -> 15)
                        .sound(SoundType.METAL)
                        .noOcclusion()));
        ModItems.ITEMS.register("creative_energy_core",
                () -> new CreativeEnergyCoreBlockItem(registeredBlock.get(), new Item.Properties().fireResistant()));
        return registeredBlock;
    }

    private static BlockBehaviour.Properties fluidTankProperties(FluidTankTier tier) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(Math.max(3.0F, 2.0F + tier.stage() * 0.22F), Math.max(6.0F, 4.0F + tier.stage() * 0.55F))
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private static Map<String, RegistryObject<Block>> registerWirelessPowerBlocks() {
        Map<String, RegistryObject<Block>> blocks = new LinkedHashMap<>();
        for (WirelessPowerComponent component : WirelessPowerComponent.values()) {
            RegistryObject<Block> registeredBlock = BLOCKS.register(component.blockName(),
                    () -> new WirelessPowerBlock(machineProperties(component), component));
            ModItems.ITEMS.register(component.blockName(),
                    () -> new WirelessPowerBlockItem(registeredBlock.get(), new Item.Properties(), component));
            blocks.put(component.id(), registeredBlock);
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static BlockBehaviour.Properties machineProperties(WirelessPowerComponent component) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(Math.max(4.0F, 2.0F + component.stage() * 0.35F), Math.max(8.0F, 5.0F + component.stage() * 0.7F))
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private static Map<String, RegistryObject<Block>> registerStageMachines() {
        Map<String, RegistryObject<Block>> machines = new LinkedHashMap<>();
        for (StageMachine machine : StageMachine.MACHINES) {
            RegistryObject<Block> registeredBlock = BLOCKS.register(machine.blockName(), () -> {
                if (machine.id().equals("animal_power_millstone")) {
                    return new AnimalMillBlock(machineProperties(machine), machine);
                }
                if (machine.id().equals("water_wheel")) {
                    return new WaterWheelBlock(machineProperties(machine), machine);
                }
                if (machine.id().equals("windmill_tower")) {
                    return new WindmillTowerBlock(machineProperties(machine), machine);
                }
                if (machine.id().equals("mechanical_gearbox")) {
                    return new MechanicalGearboxBlock(machineProperties(machine), machine);
                }
                if (machine.id().equals("low_pressure_boiler")) {
                    return new LowPressureSteamBoilerBlock(machineProperties(machine), machine);
                }
                if (machine.id().equals("high_pressure_boiler")) {
                    return new HighPressureSteamBoilerBlock(machineProperties(machine), machine);
                }
                return new StageMachineBlock(machineProperties(machine), machine);
            });
            ModItems.ITEMS.register(machine.blockName(), () -> new StageMachineBlockItem(registeredBlock.get(), new Item.Properties().fireResistant(), machine));
            machines.put(machine.id(), registeredBlock);
        }
        return Collections.unmodifiableMap(machines);
    }

    private static BlockBehaviour.Properties machineProperties(StageMachine machine) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(Math.max(3.0F, 2.0F + machine.stage() * 0.45F), Math.max(6.0F, 5.0F + machine.stage() * 0.8F))
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties processMachineProperties(IndustrialProcessMachine machine) {
        boolean primitive = machine.module().id().equals("primitive");
        return BlockBehaviour.Properties.of()
                .mapColor(primitive ? MapColor.TERRACOTTA_BROWN : MapColor.METAL)
                .strength(primitive ? 2.4F : 4.4F, primitive ? 4.0F : 8.0F)
                .sound(primitive ? SoundType.STONE : SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }

    private static Map<String, RegistryObject<Block>> registerMaterialBlocks() {
        Map<String, RegistryObject<Block>> blocks = new LinkedHashMap<>();
        Set<String> registered = new HashSet<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            registered.add(metal.id());
            blocks.put(metal.id(), registerMaterialBlock(metal.id() + "_block",
                    () -> new Block(materialBlockProperties(metal.hardness())),
                    metal.zhName(), "1-8", metal.hardness(), nativeConductivity(metal.id())));
        }
        for (AlloyMaterial alloy : AlloyMaterial.ALLOYS) {
            if (registered.add(alloy.id())) {
                blocks.put(alloy.id(), registerMaterialBlock(alloy.id() + "_block",
                        () -> new Block(materialBlockProperties(alloy.hardness())),
                        alloy.zhName(), alloy.stageRange(), alloy.hardness(), alloy.conductivity()));
            }
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static BlockBehaviour.Properties materialBlockProperties(float hardness) {
        return BlockBehaviour.Properties.of()
                .strength(Math.max(2.0F, hardness * 1.6F), Math.max(6.0F, hardness * 3.0F))
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static BlockBehaviour.Properties hydraulicProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.5F, 8.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static int nativeConductivity(String id) {
        return switch (id) {
            case "silver" -> 100;
            case "copper" -> 96;
            case "gold" -> 76;
            case "aluminum" -> 61;
            case "tungsten" -> 31;
            case "nickel" -> 22;
            case "iron" -> 17;
            case "tin" -> 15;
            case "lead" -> 7;
            case "silicon" -> 2;
            default -> 12;
        };
    }

    private static Map<String, RegistryObject<Block>> registerRawBlocks() {
        Map<String, RegistryObject<Block>> blocks = new LinkedHashMap<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            float hardness = Math.max(4.0F, metal.hardness() + 1.8F);
            blocks.put(metal.id(), registerBlockWithTooltip("raw_" + metal.id() + "_block",
                    () -> new Block(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(hardness, 8.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)),
                    metal.miningTier(),
                    hardness));
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static Map<String, Map<OreHost, RegistryObject<Block>>> registerOreBlocks() {
        Map<String, Map<OreHost, RegistryObject<Block>>> allOres = new LinkedHashMap<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            Map<OreHost, RegistryObject<Block>> variants = new LinkedHashMap<>();
            for (OreHost host : OreHost.values()) {
                float hardness = Math.max(1.0F, metal.hardness() * host.hardnessMultiplier());
                variants.put(host, registerBlockWithTooltip(host.blockName(metal),
                        () -> new Block(oreProperties(host, hardness)),
                        metal.miningTier(),
                        hardness));
            }
            allOres.put(metal.id(), Collections.unmodifiableMap(variants));
        }
        return Collections.unmodifiableMap(allOres);
    }

    private static BlockBehaviour.Properties oreProperties(OreHost host, float hardness) {
        return BlockBehaviour.Properties.of()
                .mapColor(host.mapColor())
                .strength(hardness, Math.max(3.0F, hardness * 3.0F))
                .requiresCorrectToolForDrops()
                .sound(switch (host) {
                    case DEEPSLATE -> SoundType.DEEPSLATE;
                    case NETHERRACK -> SoundType.NETHERRACK;
                    default -> SoundType.STONE;
                });
    }

    private static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP);
    }

    private static Item industrialHempSeeds() {
        return INDUSTRIAL_HEMP_SEEDS.get();
    }

    private static Item sorghumSeeds() {
        return SORGHUM_SEEDS.get();
    }

    private static Item blueberrySeeds() {
        return BLUEBERRY_SEEDS.get();
    }

    private static Item calendulaSeeds() {
        return CALENDULA_SEEDS.get();
    }

    private static Item rubberTreeSeeds() {
        return RUBBER_TREE_SEEDS.get();
    }

    private static Item oilPalmSeeds() {
        return OIL_PALM_SEEDS.get();
    }

    private static Item castorSeeds() {
        return CASTOR_SEEDS.get();
    }

    private static Item sisalSeeds() {
        return SISAL_SEEDS.get();
    }

    private static Item jojobaSeeds() {
        return JOJOBA_SEEDS.get();
    }

    private static Block industrialHempCrop() {
        return INDUSTRIAL_HEMP_CROP.get();
    }

    private static Block sorghumCrop() {
        return SORGHUM_CROP.get();
    }

    private static Block blueberryCrop() {
        return BLUEBERRY_CROP.get();
    }

    private static Block calendulaCrop() {
        return CALENDULA_CROP.get();
    }

    private static Block rubberTreeCrop() {
        return RUBBER_TREE_CROP.get();
    }

    private static Block oilPalmCrop() {
        return OIL_PALM_CROP.get();
    }

    private static Block castorCrop() {
        return CASTOR_CROP.get();
    }

    private static Block sisalCrop() {
        return SISAL_CROP.get();
    }

    private static Block jojobaCrop() {
        return JOJOBA_CROP.get();
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
