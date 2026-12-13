package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.AdvancedKineticBufferBlockEntity;
import com.halfsword.ultratech.blockentity.AutomationFacilityBlockEntity;
import com.halfsword.ultratech.blockentity.AcSubstationTowerBlockEntity;
import com.halfsword.ultratech.blockentity.AntimatterCollectorBlockEntity;
import com.halfsword.ultratech.blockentity.AtmosphericExtractorBlockEntity;
import com.halfsword.ultratech.blockentity.ArtifactAnalysisTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.BasicCrusherBlockEntity;
import com.halfsword.ultratech.blockentity.BlueprintResearchTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.BreederReactorBlockEntity;
import com.halfsword.ultratech.blockentity.CeresIceDrillBlockEntity;
import com.halfsword.ultratech.blockentity.CeresMiningOutpostBlockEntity;
import com.halfsword.ultratech.blockentity.CasimirExtractorBlockEntity;
import com.halfsword.ultratech.blockentity.CryogenicMultiblockMachineBlockEntity;
import com.halfsword.ultratech.blockentity.OpticalMultiblockMachineBlockEntity;
import com.halfsword.ultratech.blockentity.ComputeBroadcastTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.CosmicGateBlockEntity;
import com.halfsword.ultratech.blockentity.DegenerateMatterGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.WoodenItemPipeBlockEntity;
import com.halfsword.ultratech.blockentity.HandCrankBlockEntity;
import com.halfsword.ultratech.blockentity.AnimalMillBlockEntity;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.CreativeEnergyCoreBlockEntity;
import com.halfsword.ultratech.blockentity.CreativeInfiniteFluidTankBlockEntity;
import com.halfsword.ultratech.blockentity.DcConverterStationBlockEntity;
import com.halfsword.ultratech.blockentity.DeuteriumFusionReactorBlockEntity;
import com.halfsword.ultratech.blockentity.FissionReactorBlockEntity;
import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.blockentity.FusionAssemblyWorkbenchBlockEntity;
import com.halfsword.ultratech.blockentity.GasTurbineBlockEntity;
import com.halfsword.ultratech.blockentity.GenesisCoreBlockEntity;
import com.halfsword.ultratech.blockentity.HeliumFusionReactorBlockEntity;
import com.halfsword.ultratech.blockentity.Helium3CollectorBlockEntity;
import com.halfsword.ultratech.blockentity.HydraulicDeviceBlockEntity;
import com.halfsword.ultratech.blockentity.HydraulicPipeBlockEntity;
import com.halfsword.ultratech.blockentity.PneumaticPipeBlockEntity;
import com.halfsword.ultratech.blockentity.InferenceComputeTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.MicrowaveProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.RadiologicalProcessMachineBlockEntity;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.blockentity.KineticOutputShaftBlockEntity;
import com.halfsword.ultratech.blockentity.LunarFacilityBlockEntity;
import com.halfsword.ultratech.blockentity.MiningRobotCollectionTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.MultiblockControllerBlockEntity;
import com.halfsword.ultratech.blockentity.MultiblockPortBlockEntity;
import com.halfsword.ultratech.blockentity.PlantMultiblockControllerBlockEntity;
import com.halfsword.ultratech.blockentity.OxygenGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.ProbeLaunchTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.ProbeMonitorTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.ProbeTransceiverTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.RelaySignalStationLaunchTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.ResearchTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.RuinsDetectorBlockEntity;
import com.halfsword.ultratech.blockentity.ResearchWoodenTableBlockEntity;
import com.halfsword.ultratech.blockentity.ScannerTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.SpacecraftNavigationConsoleBlockEntity;
import com.halfsword.ultratech.blockentity.SpaceIndustryTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.StageMachineBlockEntity;
import com.halfsword.ultratech.blockentity.SteamTurbineBlockEntity;
import com.halfsword.ultratech.blockentity.WaterWheelBlockEntity;
import com.halfsword.ultratech.blockentity.WaterFlowSensorBlockEntity;
import com.halfsword.ultratech.blockentity.WoodenAqueductBlockEntity;
import com.halfsword.ultratech.blockentity.BasicKineticBufferBlockEntity;
import com.halfsword.ultratech.blockentity.WoodenFluidPipeBlockEntity;
import com.halfsword.ultratech.blockentity.WaterPoweredConveyorBlockEntity;
import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import com.halfsword.ultratech.blockentity.WindmillTowerBlockEntity;
import com.halfsword.ultratech.blockentity.MechanicalGearboxBlockEntity;
import com.halfsword.ultratech.blockentity.MuonGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.LaserFusionChamberBlockEntity;
import com.halfsword.ultratech.blockentity.MoltenSaltReactorBlockEntity;
import com.halfsword.ultratech.blockentity.MoltenSaltElectrolyticFurnaceBlockEntity;
import com.halfsword.ultratech.blockentity.NihilityEngineBlockEntity;
import com.halfsword.ultratech.blockentity.PowerMonitorBlockEntity;
import com.halfsword.ultratech.blockentity.PhotovoltaicMatrixBlockEntity;
import com.halfsword.ultratech.blockentity.PistonCombustionEngineBlockEntity;
import com.halfsword.ultratech.blockentity.ProtonAcceleratorBlockEntity;
import com.halfsword.ultratech.blockentity.LowPressureSteamBoilerBlockEntity;
import com.halfsword.ultratech.blockentity.HighPressureSteamBoilerBlockEntity;
import com.halfsword.ultratech.blockentity.StrainEnergyPipeBlockEntity;
import com.halfsword.ultratech.blockentity.SuperconductingFactoryControllerBlockEntity;
import com.halfsword.ultratech.blockentity.SciFiMegastructureControllerBlockEntity;
import com.halfsword.ultratech.blockentity.ConceptMachineBlockEntity;
import com.halfsword.ultratech.blockentity.CosmicMegamachineBlockEntity;
import com.halfsword.ultratech.blockentity.SuperconductingLinkBlockEntity;
import com.halfsword.ultratech.blockentity.StorageBoxBlockEntity;
import com.halfsword.ultratech.blockentity.StirlingEngineBlockEntity;
import com.halfsword.ultratech.blockentity.ThermoelectricGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.TokamakRingBlockEntity;
import com.halfsword.ultratech.blockentity.TurboCombustionEngineBlockEntity;
import com.halfsword.ultratech.blockentity.SolarThermalCollectorBlockEntity;
import com.halfsword.ultratech.blockentity.SingularityGeneratorBlockEntity;
import com.halfsword.ultratech.blockentity.StrangeMatterCompressorBlockEntity;
import com.halfsword.ultratech.blockentity.VoidEnergySiphonBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;
import java.util.stream.Stream;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, UltraTech.MODID);

    public static final RegistryObject<BlockEntityType<BasicCrusherBlockEntity>> BASIC_CRUSHER =
            BLOCK_ENTITIES.register("basic_crusher", () ->
                    BlockEntityType.Builder.of(BasicCrusherBlockEntity::new, ModBlocks.BASIC_CRUSHER.get()).build(null));

    public static final RegistryObject<BlockEntityType<ResearchTerminalBlockEntity>> RESEARCH_TERMINAL =
            BLOCK_ENTITIES.register("research_terminal", () ->
                    BlockEntityType.Builder.of(ResearchTerminalBlockEntity::new,
                            ModBlocks.RESEARCH_TERMINAL_BLOCKS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<BlueprintResearchTerminalBlockEntity>> BLUEPRINT_RESEARCH_TERMINAL =
            BLOCK_ENTITIES.register("blueprint_research_terminal", () ->
                    BlockEntityType.Builder.of(BlueprintResearchTerminalBlockEntity::new,
                            ModBlocks.BLUEPRINT_RESEARCH_TERMINAL.get()).build(null));
    public static final RegistryObject<BlockEntityType<AutomationFacilityBlockEntity>> AUTOMATION_FACILITY =
            BLOCK_ENTITIES.register("automation_facility", () ->
                    BlockEntityType.Builder.of(AutomationFacilityBlockEntity::new,
                            ModBlocks.AUTOMATION_FACILITY.get()).build(null));

    public static final RegistryObject<BlockEntityType<ResearchWoodenTableBlockEntity>> RESEARCH_WOODEN_TABLE =
            BLOCK_ENTITIES.register("research_wooden_table", () ->
                    BlockEntityType.Builder.of(ResearchWoodenTableBlockEntity::new, ModBlocks.RESEARCH_WOODEN_TABLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<FusionAssemblyWorkbenchBlockEntity>> FUSION_ASSEMBLY_WORKBENCH =
            BLOCK_ENTITIES.register("fusion_assembly_workbench", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.FusionAssemblyWorkbenchBlock workbench) {
                                    return new FusionAssemblyWorkbenchBlockEntity(pos, state, workbench.facility());
                                }
                                throw new IllegalStateException("Fusion assembly workbench type received " + state.getBlock());
                            }, ModBlocks.FUSION_ASSEMBLY_WORKBENCHES.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<ScannerTerminalBlockEntity>> SCANNER_TERMINAL =
            BLOCK_ENTITIES.register("scanner_terminal", () ->
                    BlockEntityType.Builder.of(ScannerTerminalBlockEntity::new, ModBlocks.SCANNER_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<ArtifactAnalysisTerminalBlockEntity>> ARTIFACT_ANALYSIS_TERMINAL =
            BLOCK_ENTITIES.register("artifact_analysis_terminal", () ->
                    BlockEntityType.Builder.of(ArtifactAnalysisTerminalBlockEntity::new,
                            ModBlocks.ARTIFACT_ANALYSIS_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<SuperconductingFactoryControllerBlockEntity>> SUPERCONDUCTING_FACTORY_CONTROLLER =
            BLOCK_ENTITIES.register("superconducting_factory_controller", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.SuperconductingFactoryControllerBlock controller) {
                                    return new SuperconductingFactoryControllerBlockEntity(pos, state, controller.kind());
                                }
                                throw new IllegalStateException("Superconducting controller type received " + state.getBlock());
                            }, ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<SciFiMegastructureControllerBlockEntity>> SCIFI_MEGASTRUCTURE_CONTROLLER =
            BLOCK_ENTITIES.register("scifi_megastructure_controller", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.SciFiMegastructureControllerBlock controller) {
                                    return new SciFiMegastructureControllerBlockEntity(pos, state, controller.kind());
                                }
                                throw new IllegalStateException("Sci-fi megastructure controller type received " + state.getBlock());
                            }, ModBlocks.SCIFI_MEGASTRUCTURE_CONTROLLERS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<ConceptMachineBlockEntity>> CONCEPT_MACHINE =
            BLOCK_ENTITIES.register("concept_machine", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.ConceptMachineBlock machine) {
                                    return new ConceptMachineBlockEntity(pos, state, machine.kind());
                                }
                                throw new IllegalStateException("Concept machine type received " + state.getBlock());
                            }, ModBlocks.SCIFI_CONCEPT_MACHINES.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<CosmicMegamachineBlockEntity>> COSMIC_MEGAMACHINE =
            BLOCK_ENTITIES.register("cosmic_megamachine", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.CosmicMegamachineBlock machine) {
                                    return new CosmicMegamachineBlockEntity(pos, state, machine.kind());
                                }
                                throw new IllegalStateException("Cosmic megamachine type received " + state.getBlock());
                            }, ModBlocks.COSMIC_MEGAMACHINES.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<SuperconductingLinkBlockEntity>> SUPERCONDUCTING_LINK =
            BLOCK_ENTITIES.register("superconducting_link", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.SuperconductingLinkBlock link) {
                                    return new SuperconductingLinkBlockEntity(pos, state, link.kind());
                                }
                                throw new IllegalStateException("Superconducting link type received " + state.getBlock());
                            }, ModBlocks.SUPERCONDUCTING_LINKS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<RuinsDetectorBlockEntity>> RUINS_DETECTOR =
            BLOCK_ENTITIES.register("ruins_detector", () ->
                    BlockEntityType.Builder.of(RuinsDetectorBlockEntity::new, ModBlocks.RUINS_DETECTOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<ComputeBroadcastTerminalBlockEntity>> COMPUTE_BROADCAST_TERMINAL =
            BLOCK_ENTITIES.register("compute_broadcast_terminal", () ->
                    BlockEntityType.Builder.of(ComputeBroadcastTerminalBlockEntity::new, ModBlocks.COMPUTE_BROADCAST_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<InferenceComputeTerminalBlockEntity>> INFERENCE_COMPUTE_TERMINAL =
            BLOCK_ENTITIES.register("inference_compute_terminal", () ->
                    BlockEntityType.Builder.of(InferenceComputeTerminalBlockEntity::new, ModBlocks.INFERENCE_COMPUTE_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<SpacecraftNavigationConsoleBlockEntity>> SPACECRAFT_NAVIGATION_CONSOLE =
            BLOCK_ENTITIES.register("spacecraft_navigation_console", () ->
                    BlockEntityType.Builder.of(SpacecraftNavigationConsoleBlockEntity::new, ModBlocks.SPACECRAFT_NAVIGATION_CONSOLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<ProbeLaunchTerminalBlockEntity>> PROBE_LAUNCH_TERMINAL =
            BLOCK_ENTITIES.register("probe_launch_terminal", () ->
                    BlockEntityType.Builder.of(ProbeLaunchTerminalBlockEntity::new, ModBlocks.PROBE_LAUNCH_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<ProbeMonitorTerminalBlockEntity>> PROBE_MONITOR_TERMINAL =
            BLOCK_ENTITIES.register("probe_monitor_terminal", () ->
                    BlockEntityType.Builder.of(ProbeMonitorTerminalBlockEntity::new, ModBlocks.PROBE_MONITOR_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<ProbeTransceiverTerminalBlockEntity>> PROBE_TRANSCEIVER_TERMINAL =
            BLOCK_ENTITIES.register("probe_transceiver_terminal", () ->
                    BlockEntityType.Builder.of(ProbeTransceiverTerminalBlockEntity::new, ModBlocks.PROBE_TRANSCEIVER_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<RelaySignalStationLaunchTerminalBlockEntity>> RELAY_SIGNAL_STATION_LAUNCH_TERMINAL =
            BLOCK_ENTITIES.register("relay_signal_station_launch_terminal", () ->
                    BlockEntityType.Builder.of(RelaySignalStationLaunchTerminalBlockEntity::new, ModBlocks.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<MiningRobotCollectionTerminalBlockEntity>> MINING_ROBOT_COLLECTION_TERMINAL =
            BLOCK_ENTITIES.register("mining_robot_collection_terminal", () ->
                    BlockEntityType.Builder.of(MiningRobotCollectionTerminalBlockEntity::new, ModBlocks.MINING_ROBOT_COLLECTION_TERMINAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<SpaceIndustryTerminalBlockEntity>> SPACE_INDUSTRY_TERMINAL =
            BLOCK_ENTITIES.register("space_industry_terminal", () ->
                    BlockEntityType.Builder.of(SpaceIndustryTerminalBlockEntity::new,
                            ModBlocks.SPACE_COMPUTE_STATION_LAUNCH_TERMINAL.get(),
                            ModBlocks.SPACE_COMPUTE_STATION_MONITOR_TERMINAL.get(),
                            ModBlocks.PLANET_GROUND_TRANSFER_STATION_DEPLOY_TERMINAL.get(),
                            ModBlocks.PLANET_GROUND_TRANSFER_STATION_MONITOR_TERMINAL.get(),
                            ModBlocks.PLANET_ORBIT_TRANSFER_STATION_DEPLOY_TERMINAL.get(),
                            ModBlocks.PLANET_ORBIT_TRANSFER_STATION_MONITOR_TERMINAL.get(),
                            ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get(),
                            ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get(),
                            ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get(),
                            ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_DEPLOYMENT_TERMINAL.get(),
                            ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_MONITOR_TERMINAL.get(),
                            ModBlocks.VIRTUAL_RESOURCE_CONVERTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<Helium3CollectorBlockEntity>> HELIUM3_COLLECTOR =
            BLOCK_ENTITIES.register("helium3_collector", () ->
                    BlockEntityType.Builder.of(Helium3CollectorBlockEntity::new, ModBlocks.HELIUM3_COLLECTOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<OxygenGeneratorBlockEntity>> OXYGEN_GENERATOR =
            BLOCK_ENTITIES.register("oxygen_generator", () ->
                    BlockEntityType.Builder.of(OxygenGeneratorBlockEntity::new, ModBlocks.OXYGEN_GENERATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<AtmosphericExtractorBlockEntity>> ATMOSPHERIC_EXTRACTOR =
            BLOCK_ENTITIES.register("atmospheric_extractor", () ->
                    BlockEntityType.Builder.of(AtmosphericExtractorBlockEntity::new, ModBlocks.ATMOSPHERIC_EXTRACTOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<CeresMiningOutpostBlockEntity>> CERES_MINING_OUTPOST =
            BLOCK_ENTITIES.register("ceres_mining_outpost", () ->
                    BlockEntityType.Builder.of(CeresMiningOutpostBlockEntity::new, ModBlocks.CERES_MINING_OUTPOST.get()).build(null));

    public static final RegistryObject<BlockEntityType<CeresIceDrillBlockEntity>> CERES_ICE_DRILL =
            BLOCK_ENTITIES.register("ceres_ice_drill", () ->
                    BlockEntityType.Builder.of(CeresIceDrillBlockEntity::new, ModBlocks.CERES_ICE_DRILL.get()).build(null));

    public static final RegistryObject<BlockEntityType<LunarFacilityBlockEntity>> LUNAR_FACILITY =
            BLOCK_ENTITIES.register("lunar_facility", () ->
                    BlockEntityType.Builder.of(LunarFacilityBlockEntity::new,
                            ModBlocks.LUNAR_HEATER.get(),
                            ModBlocks.LUNAR_COOLER.get(),
                            ModBlocks.SEALED_LUNAR_BASE_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<AnimalMillBlockEntity>> ANIMAL_MILL =
            BLOCK_ENTITIES.register("animal_mill", () ->
                    BlockEntityType.Builder.of(AnimalMillBlockEntity::new, ModBlocks.STAGE_MACHINES.get("animal_power_millstone").get()).build(null));

    public static final RegistryObject<BlockEntityType<WaterWheelBlockEntity>> WATER_WHEEL =
            BLOCK_ENTITIES.register("water_wheel", () ->
                    BlockEntityType.Builder.of(WaterWheelBlockEntity::new, ModBlocks.STAGE_MACHINES.get("water_wheel").get()).build(null));

    public static final RegistryObject<BlockEntityType<WindmillTowerBlockEntity>> WINDMILL_TOWER =
            BLOCK_ENTITIES.register("windmill_tower", () ->
                    BlockEntityType.Builder.of(WindmillTowerBlockEntity::new, ModBlocks.STAGE_MACHINES.get("windmill_tower").get()).build(null));

    public static final RegistryObject<BlockEntityType<StageMachineBlockEntity>> STAGE_MACHINE =
            BLOCK_ENTITIES.register("stage_machine", () ->
                    BlockEntityType.Builder.of(StageMachineBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.entrySet().stream()
                                    .filter(entry -> !isDedicatedMachine(entry.getKey()))
                                    .map(entry -> entry.getValue().get())
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<StirlingEngineBlockEntity>> STIRLING_ENGINE =
            BLOCK_ENTITIES.register("stirling_engine", () ->
                    BlockEntityType.Builder.of(StirlingEngineBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("stirling_engine").get()).build(null));

    public static final RegistryObject<BlockEntityType<PistonCombustionEngineBlockEntity>> PISTON_COMBUSTION_ENGINE =
            BLOCK_ENTITIES.register("piston_combustion_engine", () ->
                    BlockEntityType.Builder.of(PistonCombustionEngineBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("piston_combustion_engine").get()).build(null));

    public static final RegistryObject<BlockEntityType<TurboCombustionEngineBlockEntity>> TURBO_COMBUSTION_ENGINE =
            BLOCK_ENTITIES.register("turbo_combustion_engine", () ->
                    BlockEntityType.Builder.of(TurboCombustionEngineBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("turbo_combustion_engine").get()).build(null));

    public static final RegistryObject<BlockEntityType<GasTurbineBlockEntity>> GAS_TURBINE =
            BLOCK_ENTITIES.register("gas_turbine", () ->
                    BlockEntityType.Builder.of(GasTurbineBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("gas_turbine").get()).build(null));

    public static final RegistryObject<BlockEntityType<ThermoelectricGeneratorBlockEntity>> THERMOELECTRIC_GENERATOR =
            BLOCK_ENTITIES.register("thermoelectric_generator", () ->
                    BlockEntityType.Builder.of(ThermoelectricGeneratorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("thermoelectric_generator").get()).build(null));

    public static final RegistryObject<BlockEntityType<DcConverterStationBlockEntity>> DC_CONVERTER_STATION =
            BLOCK_ENTITIES.register("dc_converter_station", () ->
                    BlockEntityType.Builder.of(DcConverterStationBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("dc_converter_station").get()).build(null));

    public static final RegistryObject<BlockEntityType<AcSubstationTowerBlockEntity>> AC_SUBSTATION_TOWER =
            BLOCK_ENTITIES.register("ac_substation_tower", () ->
                    BlockEntityType.Builder.of(AcSubstationTowerBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("ac_substation_tower").get()).build(null));

    public static final RegistryObject<BlockEntityType<PhotovoltaicMatrixBlockEntity>> PHOTOVOLTAIC_MATRIX =
            BLOCK_ENTITIES.register("photovoltaic_matrix", () ->
                    BlockEntityType.Builder.of(PhotovoltaicMatrixBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("photovoltaic_matrix").get()).build(null));

    public static final RegistryObject<BlockEntityType<SolarThermalCollectorBlockEntity>> SOLAR_THERMAL_COLLECTOR =
            BLOCK_ENTITIES.register("solar_thermal_collector", () ->
                    BlockEntityType.Builder.of(SolarThermalCollectorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("solar_thermal_collector").get()).build(null));

    public static final RegistryObject<BlockEntityType<FissionReactorBlockEntity>> FISSION_REACTOR =
            BLOCK_ENTITIES.register("fission_reactor", () ->
                    BlockEntityType.Builder.of(FissionReactorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("fission_reactor").get()).build(null));

    public static final RegistryObject<BlockEntityType<BreederReactorBlockEntity>> BREEDER_REACTOR =
            BLOCK_ENTITIES.register("breeder_reactor", () ->
                    BlockEntityType.Builder.of(BreederReactorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("breeder_reactor").get()).build(null));

    public static final RegistryObject<BlockEntityType<MoltenSaltReactorBlockEntity>> MOLTEN_SALT_REACTOR =
            BLOCK_ENTITIES.register("molten_salt_reactor", () ->
                    BlockEntityType.Builder.of(MoltenSaltReactorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("molten_salt_reactor").get()).build(null));

    public static final RegistryObject<BlockEntityType<DeuteriumFusionReactorBlockEntity>> DEUTERIUM_FUSION_REACTOR =
            BLOCK_ENTITIES.register("deuterium_fusion_reactor", () ->
                    BlockEntityType.Builder.of(DeuteriumFusionReactorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("deuterium_fusion_reactor").get()).build(null));

    public static final RegistryObject<BlockEntityType<HeliumFusionReactorBlockEntity>> HELIUM_FUSION_REACTOR =
            BLOCK_ENTITIES.register("helium_fusion_reactor", () ->
                    BlockEntityType.Builder.of(HeliumFusionReactorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("helium_fusion_reactor").get()).build(null));

    public static final RegistryObject<BlockEntityType<ProtonAcceleratorBlockEntity>> PROTON_ACCELERATOR =
            BLOCK_ENTITIES.register("proton_accelerator", () ->
                    BlockEntityType.Builder.of(ProtonAcceleratorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("proton_accelerator").get()).build(null));

    public static final RegistryObject<BlockEntityType<TokamakRingBlockEntity>> TOKAMAK_RING =
            BLOCK_ENTITIES.register("tokamak_ring", () ->
                    BlockEntityType.Builder.of(TokamakRingBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("tokamak_ring").get()).build(null));

    public static final RegistryObject<BlockEntityType<LaserFusionChamberBlockEntity>> LASER_FUSION_CHAMBER =
            BLOCK_ENTITIES.register("laser_fusion_chamber", () ->
                    BlockEntityType.Builder.of(LaserFusionChamberBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("laser_fusion_chamber").get()).build(null));

    public static final RegistryObject<BlockEntityType<MuonGeneratorBlockEntity>> MUON_GENERATOR =
            BLOCK_ENTITIES.register("muon_generator", () ->
                    BlockEntityType.Builder.of(MuonGeneratorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("muon_generator").get()).build(null));

    public static final RegistryObject<BlockEntityType<StrangeMatterCompressorBlockEntity>> STRANGE_MATTER_COMPRESSOR =
            BLOCK_ENTITIES.register("strange_matter_compressor", () ->
                    BlockEntityType.Builder.of(StrangeMatterCompressorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("strange_matter_compressor").get()).build(null));

    public static final RegistryObject<BlockEntityType<DegenerateMatterGeneratorBlockEntity>> DEGENERATE_MATTER_GENERATOR =
            BLOCK_ENTITIES.register("degenerate_matter_generator", () ->
                    BlockEntityType.Builder.of(DegenerateMatterGeneratorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("degenerate_matter_generator").get()).build(null));

    public static final RegistryObject<BlockEntityType<AntimatterCollectorBlockEntity>> ANTIMATTER_COLLECTOR =
            BLOCK_ENTITIES.register("antimatter_collector", () ->
                    BlockEntityType.Builder.of(AntimatterCollectorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("antimatter_collector").get()).build(null));

    public static final RegistryObject<BlockEntityType<CasimirExtractorBlockEntity>> CASIMIR_EXTRACTOR =
            BLOCK_ENTITIES.register("casimir_extractor", () ->
                    BlockEntityType.Builder.of(CasimirExtractorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("casimir_extractor").get()).build(null));

    public static final RegistryObject<BlockEntityType<SingularityGeneratorBlockEntity>> SINGULARITY_GENERATOR =
            BLOCK_ENTITIES.register("singularity_generator", () ->
                    BlockEntityType.Builder.of(SingularityGeneratorBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("singularity_generator").get()).build(null));

    public static final RegistryObject<BlockEntityType<VoidEnergySiphonBlockEntity>> VOID_ENERGY_SIPHON =
            BLOCK_ENTITIES.register("void_energy_siphon", () ->
                    BlockEntityType.Builder.of(VoidEnergySiphonBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("void_energy_siphon").get()).build(null));

    public static final RegistryObject<BlockEntityType<CosmicGateBlockEntity>> COSMIC_GATE =
            BLOCK_ENTITIES.register("cosmic_gate", () ->
                    BlockEntityType.Builder.of(CosmicGateBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("cosmic_gate").get()).build(null));

    public static final RegistryObject<BlockEntityType<NihilityEngineBlockEntity>> NIHILITY_ENGINE =
            BLOCK_ENTITIES.register("nihility_engine", () ->
                    BlockEntityType.Builder.of(NihilityEngineBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("nihility_engine").get()).build(null));

    public static final RegistryObject<BlockEntityType<GenesisCoreBlockEntity>> GENESIS_CORE =
            BLOCK_ENTITIES.register("genesis_core", () ->
                    BlockEntityType.Builder.of(GenesisCoreBlockEntity::new,
                            ModBlocks.STAGE_MACHINES.get("genesis_core").get()).build(null));

    public static final RegistryObject<BlockEntityType<MechanicalGearboxBlockEntity>> MECHANICAL_GEARBOX =
            BLOCK_ENTITIES.register("mechanical_gearbox", () ->
                    BlockEntityType.Builder.of((pos, state) -> new MechanicalGearboxBlockEntity(pos, state, com.halfsword.ultratech.content.StageMachine.MACHINES.stream()
                            .filter(machine -> machine.id().equals("mechanical_gearbox"))
                            .findFirst()
                            .orElse(com.halfsword.ultratech.content.StageMachine.MACHINES.get(0))), ModBlocks.STAGE_MACHINES.get("mechanical_gearbox").get()).build(null));

    public static final RegistryObject<BlockEntityType<PowerMonitorBlockEntity>> POWER_MONITOR =
            BLOCK_ENTITIES.register("power_monitor", () ->
                    BlockEntityType.Builder.of(PowerMonitorBlockEntity::new, ModBlocks.POWER_MONITOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<LowPressureSteamBoilerBlockEntity>> LOW_PRESSURE_STEAM_BOILER =
            BLOCK_ENTITIES.register("low_pressure_steam_boiler", () ->
                    BlockEntityType.Builder.of((pos, state) -> new LowPressureSteamBoilerBlockEntity(pos, state, com.halfsword.ultratech.content.StageMachine.MACHINES.stream()
                            .filter(machine -> machine.id().equals("low_pressure_boiler"))
                            .findFirst()
                            .orElse(com.halfsword.ultratech.content.StageMachine.MACHINES.get(0))), ModBlocks.STAGE_MACHINES.get("low_pressure_boiler").get()).build(null));

    public static final RegistryObject<BlockEntityType<HighPressureSteamBoilerBlockEntity>> HIGH_PRESSURE_STEAM_BOILER =
            BLOCK_ENTITIES.register("high_pressure_steam_boiler", () ->
                    BlockEntityType.Builder.of((pos, state) -> new HighPressureSteamBoilerBlockEntity(pos, state, com.halfsword.ultratech.content.StageMachine.MACHINES.stream()
                            .filter(machine -> machine.id().equals("high_pressure_boiler"))
                            .findFirst()
                            .orElse(com.halfsword.ultratech.content.StageMachine.MACHINES.get(0))), ModBlocks.STAGE_MACHINES.get("high_pressure_boiler").get()).build(null));

    public static final RegistryObject<BlockEntityType<AdvancedKineticBufferBlockEntity>> ADVANCED_KINETIC_BUFFER =
            BLOCK_ENTITIES.register("advanced_kinetic_buffer", () ->
                    BlockEntityType.Builder.of(AdvancedKineticBufferBlockEntity::new, ModBlocks.ADVANCED_KINETIC_BUFFER.get()).build(null));

    public static final RegistryObject<BlockEntityType<StrainEnergyPipeBlockEntity>> STRAIN_ENERGY_PIPE =
            BLOCK_ENTITIES.register("strain_energy_pipe", () ->
                    BlockEntityType.Builder.of(StrainEnergyPipeBlockEntity::new,
                            ModBlocks.STRAIN_ENERGY_PIPE.get(),
                            ModBlocks.REINFORCED_STRAIN_ENERGY_PIPE.get(),
                            ModBlocks.RESONANT_STRAIN_ENERGY_PIPE.get()).build(null));

    public static final RegistryObject<BlockEntityType<FluidTankBlockEntity>> FLUID_TANK =
            BLOCK_ENTITIES.register("fluid_tank", () ->
                    BlockEntityType.Builder.of(FluidTankBlockEntity::new,
                            ModBlocks.FLUID_TANK_BLOCKS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<ConduitBundleBlockEntity>> CONDUIT_BUNDLE =
            BLOCK_ENTITIES.register("conduit_bundle", () ->
                    BlockEntityType.Builder.of(ConduitBundleBlockEntity::new, ModBlocks.CONDUIT_BUNDLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<StorageBoxBlockEntity>> STORAGE_BOX =
            BLOCK_ENTITIES.register("storage_box", () ->
                    BlockEntityType.Builder.of(StorageBoxBlockEntity::new,
                            ModBlocks.STORAGE_BOX_BLOCKS.values().stream().map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<CreativeInfiniteFluidTankBlockEntity>> CREATIVE_INFINITE_FLUID_TANK =
            BLOCK_ENTITIES.register("creative_infinite_fluid_tank", () ->
                    BlockEntityType.Builder.of(CreativeInfiniteFluidTankBlockEntity::new,
                            ModBlocks.CREATIVE_INFINITE_FLUID_TANK_BLOCKS.values().stream().map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<CreativeEnergyCoreBlockEntity>> CREATIVE_ENERGY_CORE =
            BLOCK_ENTITIES.register("creative_energy_core", () ->
                    BlockEntityType.Builder.of(CreativeEnergyCoreBlockEntity::new, ModBlocks.CREATIVE_ENERGY_CORE.get()).build(null));

    public static final RegistryObject<BlockEntityType<WoodenItemPipeBlockEntity>> WOODEN_ITEM_PIPE =
            BLOCK_ENTITIES.register("wooden_item_pipe", () ->
                    BlockEntityType.Builder.of(WoodenItemPipeBlockEntity::new, ModBlocks.WOODEN_ITEM_PIPE.get()).build(null));

    public static final RegistryObject<BlockEntityType<HandCrankBlockEntity>> HAND_CRANK =
            BLOCK_ENTITIES.register("hand_crank", () ->
                    BlockEntityType.Builder.of(HandCrankBlockEntity::new, ModBlocks.HAND_CRANK.get()).build(null));

    public static final RegistryObject<BlockEntityType<WaterFlowSensorBlockEntity>> WATER_FLOW_SENSOR =
            BLOCK_ENTITIES.register("water_flow_sensor", () ->
                    BlockEntityType.Builder.of(WaterFlowSensorBlockEntity::new, ModBlocks.WATER_FLOW_SENSOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<WoodenAqueductBlockEntity>> WOODEN_AQUEDUCT =
            BLOCK_ENTITIES.register("wooden_aqueduct", () ->
                    BlockEntityType.Builder.of(WoodenAqueductBlockEntity::new, ModBlocks.WOODEN_AQUEDUCT.get()).build(null));

    public static final RegistryObject<BlockEntityType<BasicKineticBufferBlockEntity>> BASIC_KINETIC_BUFFER =
            BLOCK_ENTITIES.register("basic_kinetic_buffer", () ->
                    BlockEntityType.Builder.of(BasicKineticBufferBlockEntity::new, ModBlocks.BASIC_KINETIC_BUFFER.get()).build(null));

    public static final RegistryObject<BlockEntityType<KineticOutputShaftBlockEntity>> KINETIC_OUTPUT_SHAFT =
            BLOCK_ENTITIES.register("kinetic_output_shaft", () ->
                    BlockEntityType.Builder.of(KineticOutputShaftBlockEntity::new, ModBlocks.KINETIC_OUTPUT_SHAFT.get()).build(null));

    public static final RegistryObject<BlockEntityType<SteamTurbineBlockEntity>> STEAM_TURBINE =
            BLOCK_ENTITIES.register("steam_turbine_block_entity", () ->
                    BlockEntityType.Builder.of((pos, state) -> new SteamTurbineBlockEntity(pos, state,
                                    state.getBlock() == ModBlocks.STAGE_MACHINES.get("steam_turbine").get()
                                            ? com.halfsword.ultratech.content.SteamTurbineTier.STAGE_L3
                                            : state.getBlock() == ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get()
                                                    ? com.halfsword.ultratech.content.SteamTurbineTier.HIGH_PRESSURE
                                                    : com.halfsword.ultratech.content.SteamTurbineTier.LOW_PRESSURE),
                            ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get(),
                            ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get(),
                            ModBlocks.STAGE_MACHINES.get("steam_turbine").get()).build(null));

    private static boolean isDedicatedMachine(String id) {
        return id.equals("animal_power_millstone")
                || id.equals("water_wheel")
                || id.equals("windmill_tower")
                || id.equals("mechanical_gearbox")
                || id.equals("low_pressure_boiler")
                || id.equals("high_pressure_boiler")
                || id.equals("steam_turbine")
                || id.equals("stirling_engine")
                || id.equals("piston_combustion_engine")
                || id.equals("turbo_combustion_engine")
                || id.equals("gas_turbine")
                || id.equals("thermoelectric_generator")
                || id.equals("dc_converter_station")
                || id.equals("ac_substation_tower")
                || id.equals("photovoltaic_matrix")
                || id.equals("solar_thermal_collector")
                || id.equals("fission_reactor")
                || id.equals("breeder_reactor")
                || id.equals("molten_salt_reactor")
                || id.equals("deuterium_fusion_reactor")
                || id.equals("helium_fusion_reactor")
                || id.equals("proton_accelerator")
                || id.equals("tokamak_ring")
                || id.equals("laser_fusion_chamber")
                || id.equals("muon_generator")
                || id.equals("strange_matter_compressor")
                || id.equals("degenerate_matter_generator")
                || id.equals("antimatter_collector")
                || id.equals("casimir_extractor")
                || id.equals("singularity_generator")
                || id.equals("void_energy_siphon")
                || id.equals("cosmic_gate")
                || id.equals("nihility_engine")
                || id.equals("genesis_core");
    }

    public static final RegistryObject<BlockEntityType<WoodenFluidPipeBlockEntity>> WOODEN_FLUID_PIPE =
            BLOCK_ENTITIES.register("wooden_fluid_pipe", () ->
                    BlockEntityType.Builder.of(WoodenFluidPipeBlockEntity::new, ModBlocks.WOODEN_FLUID_PIPE.get()).build(null));

    public static final RegistryObject<BlockEntityType<WaterPoweredConveyorBlockEntity>> WATER_POWERED_CONVEYOR =
            BLOCK_ENTITIES.register("water_powered_conveyor", () ->
                    BlockEntityType.Builder.of(WaterPoweredConveyorBlockEntity::new, ModBlocks.WATER_POWERED_CONVEYOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<WirelessPowerBlockEntity>> WIRELESS_POWER =
            BLOCK_ENTITIES.register("wireless_power", () ->
                    BlockEntityType.Builder.of(WirelessPowerBlockEntity::new,
                            ModBlocks.WIRELESS_POWER_BLOCKS.values().stream().map(RegistryObject::get).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<IndustrialProcessMachineBlockEntity>> INDUSTRIAL_PROCESS_MACHINE =
            BLOCK_ENTITIES.register("industrial_process_machine", () ->
                    BlockEntityType.Builder.of(IndustrialProcessMachineBlockEntity::create,
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.entrySet().stream()
                                    .filter(entry -> !entry.getKey().equals("molten_salt_electrolytic_cell"))
                                    .filter(entry -> !entry.getKey().equals("air_fractionation_column"))
                                    .filter(entry -> !entry.getKey().equals("cryogenic_storage_tank"))
                                    .filter(entry -> !entry.getKey().equals("dilution_refrigerator"))
                                    .filter(entry -> !entry.getKey().equals("optical_glass_melting_furnace"))
                                    .filter(entry -> !entry.getKey().equals("optical_fiber_drawing_tower"))
                                    .filter(entry -> !entry.getKey().equals("quantum_mbe_system"))
                                    .filter(entry -> !isAdvancedMultiblockMachine(entry.getKey()))
                                    .filter(entry -> IndustrialProcessMachine.byId(entry.getKey()).module()
                                            != IndustrialProcessModule.MICROWAVE)
                                    .filter(entry -> IndustrialProcessMachine.byId(entry.getKey()).module()
                                            != IndustrialProcessModule.NUCLEAR_FUEL_CYCLE)
                                    .map(Map.Entry::getValue)
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<HydraulicPipeBlockEntity>> HYDRAULIC_PIPE =
            BLOCK_ENTITIES.register("hydraulic_pipe", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.HydraulicPipeBlock pipe) {
                                    return new HydraulicPipeBlockEntity(pos, state, pipe.spec());
                                }
                                throw new IllegalStateException("Hydraulic pipe type received " + state.getBlock());
                            }, ModBlocks.HYDRAULIC_PIPE_BLOCKS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<HydraulicDeviceBlockEntity>> HYDRAULIC_DEVICE =
            BLOCK_ENTITIES.register("hydraulic_device", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.HydraulicDeviceBlock device) {
                                    return new HydraulicDeviceBlockEntity(pos, state, device.spec());
                                }
                                throw new IllegalStateException("Hydraulic device type received " + state.getBlock());
                            }, ModBlocks.HYDRAULIC_DEVICE_BLOCKS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<PneumaticPipeBlockEntity>> PNEUMATIC_PIPE =
            BLOCK_ENTITIES.register("pneumatic_pipe", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.PneumaticPipeBlock pipe) {
                                    return new PneumaticPipeBlockEntity(pos, state, pipe.spec());
                                }
                                throw new IllegalStateException("Pneumatic pipe type received " + state.getBlock());
                            }, ModBlocks.PNEUMATIC_PIPE_BLOCKS.values().stream()
                                    .map(RegistryObject::get)
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<OpticalMultiblockMachineBlockEntity>> OPTICAL_MULTIBLOCK_MACHINE =
            BLOCK_ENTITIES.register("optical_multiblock_machine", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.OpticalMultiblockMachineBlock block) {
                                    return new OpticalMultiblockMachineBlockEntity(pos, state, block.machine());
                                }
                                throw new IllegalStateException("Optical multiblock type received " + state.getBlock());
                            },
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.entrySet().stream()
                                    .filter(entry -> entry.getKey().equals("optical_glass_melting_furnace")
                                            || entry.getKey().equals("optical_fiber_drawing_tower")
                                            || entry.getKey().equals("quantum_mbe_system")
                                            || isAdvancedMultiblockMachine(entry.getKey()))
                                    .map(entry -> entry.getValue().get())
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<RadiologicalProcessMachineBlockEntity>> RADIOLOGICAL_PROCESS_MACHINE =
            BLOCK_ENTITIES.register("radiological_process_machine", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.RadiologicalProcessMachineBlock block) {
                                    return new RadiologicalProcessMachineBlockEntity(pos, state, block.machine());
                                }
                                throw new IllegalStateException("Radiological process type received " + state.getBlock());
                            },
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.entrySet().stream()
                                    .filter(entry -> IndustrialProcessMachine.byId(entry.getKey()).module()
                                            == IndustrialProcessModule.NUCLEAR_FUEL_CYCLE)
                                    .map(entry -> entry.getValue().get())
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<MicrowaveProcessMachineBlockEntity>> MICROWAVE_PROCESS_MACHINE =
            BLOCK_ENTITIES.register("microwave_process_machine", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.MicrowaveProcessMachineBlock block) {
                                    return new MicrowaveProcessMachineBlockEntity(pos, state, block.machine());
                                }
                                throw new IllegalStateException("Microwave process type received " + state.getBlock());
                            },
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.entrySet().stream()
                                    .filter(entry -> IndustrialProcessMachine.byId(entry.getKey()).module()
                                            == IndustrialProcessModule.MICROWAVE)
                                    .map(entry -> entry.getValue().get())
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<MoltenSaltElectrolyticFurnaceBlockEntity>> MOLTEN_SALT_ELECTROLYTIC_FURNACE =
            BLOCK_ENTITIES.register("molten_salt_electrolytic_furnace", () ->
                    BlockEntityType.Builder.of((pos, state) -> new MoltenSaltElectrolyticFurnaceBlockEntity(pos, state,
                                    com.halfsword.ultratech.content.IndustrialProcessMachine.byId("molten_salt_electrolytic_cell")),
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("molten_salt_electrolytic_cell").get()).build(null));

    public static final RegistryObject<BlockEntityType<CryogenicMultiblockMachineBlockEntity>> CRYOGENIC_MULTIBLOCK_MACHINE =
            BLOCK_ENTITIES.register("cryogenic_multiblock_machine", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.CryogenicMultiblockMachineBlock block) {
                                    return new CryogenicMultiblockMachineBlockEntity(pos, state, block.machine());
                                }
                                throw new IllegalStateException("Cryogenic multiblock type received " + state.getBlock());
                            },
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.entrySet().stream()
                                    .filter(entry -> entry.getKey().equals("air_fractionation_column")
                                            || entry.getKey().equals("cryogenic_storage_tank")
                                            || entry.getKey().equals("dilution_refrigerator"))
                                    .map(entry -> entry.getValue().get())
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<MultiblockControllerBlockEntity>> MULTIBLOCK_CONTROLLER =
            BLOCK_ENTITIES.register("multiblock_controller", () ->
                    BlockEntityType.Builder.of(MultiblockControllerBlockEntity::new,
                            ModBlocks.MULTIBLOCK_BLAST_FURNACE_CONTROLLER.get()).build(null));

    public static final RegistryObject<BlockEntityType<PlantMultiblockControllerBlockEntity>> PLANT_MULTIBLOCK_CONTROLLER =
            BLOCK_ENTITIES.register("plant_multiblock_controller", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.PlantMultiblockControllerBlock controller) {
                                    return new PlantMultiblockControllerBlockEntity(pos, state, controller.kind());
                                }
                                throw new IllegalStateException("Plant multiblock controller type received " + state.getBlock());
                            },
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.entrySet().stream()
                                    .filter(entry -> com.halfsword.ultratech.multiblock.PlantMultiblockKind.isControllerId(entry.getKey()))
                                    .map(entry -> entry.getValue().get())
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<MultiblockPortBlockEntity>> MULTIBLOCK_PORT =
            BLOCK_ENTITIES.register("multiblock_port", () ->
                    BlockEntityType.Builder.of((pos, state) -> {
                                if (state.getBlock() instanceof com.halfsword.ultratech.block.MultiblockPortBlock port) {
                                    return new MultiblockPortBlockEntity(pos, state, port.tier(), port.portType());
                                }
                                return new MultiblockPortBlockEntity(pos, state,
                                        com.halfsword.ultratech.multiblock.MultiblockTier.REINFORCED,
                                        com.halfsword.ultratech.multiblock.MultiblockPortType.ITEM_INPUT);
                            },
                            Stream.concat(
                                            Stream.of(
                                                    ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get(),
                                                    ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get(),
                                                    ModBlocks.MULTIBLOCK_ENERGY_PORT.get(),
                                                    ModBlocks.MULTIBLOCK_FLUID_PORT.get(),
                                                    ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get()),
                                            ModBlocks.MULTIBLOCK_PORTS.values().stream()
                                                    .flatMap(ports -> ports.values().stream())
                                                    .map(RegistryObject::get))
                                    .distinct()
                                    .toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

    private static boolean isAdvancedMultiblockMachine(String id) {
        return switch (id) {
            case "ceramic_high_temperature_sintering_furnace", "ceramic_hot_isostatic_press",
                    "heat_pump_system", "circulating_cooling_water_system", "lunar_mining_platform", "vacuum_induction_melting_furnace",
                    "superalloy_vacuum_arc_remelting_furnace", "electroslag_remelting_furnace" -> true;
            default -> false;
        };
    }
}
