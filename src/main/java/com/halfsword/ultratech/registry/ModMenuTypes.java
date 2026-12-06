package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.menu.AdvancedKineticBufferMenu;
import com.halfsword.ultratech.menu.ArtifactAnalysisTerminalMenu;
import com.halfsword.ultratech.menu.AdvancedStarChartMenu;
import com.halfsword.ultratech.menu.AnimalMillMenu;
import com.halfsword.ultratech.menu.AtmosphericExtractorMenu;
import com.halfsword.ultratech.menu.BasicCrusherMenu;
import com.halfsword.ultratech.menu.BlueprintResearchTerminalMenu;
import com.halfsword.ultratech.menu.CeresIceDrillMenu;
import com.halfsword.ultratech.menu.CeresMiningOutpostMenu;
import com.halfsword.ultratech.menu.ComputeBroadcastTerminalMenu;
import com.halfsword.ultratech.menu.CreativeInfiniteFluidTankMenu;
import com.halfsword.ultratech.menu.FluidTankMenu;
import com.halfsword.ultratech.menu.FusionAssemblyWorkbenchMenu;
import com.halfsword.ultratech.menu.Helium3CollectorMenu;
import com.halfsword.ultratech.menu.InferenceComputeTerminalMenu;
import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import com.halfsword.ultratech.menu.MechanicalGearboxMenu;
import com.halfsword.ultratech.menu.MiningRobotCollectionTerminalMenu;
import com.halfsword.ultratech.menu.MultiblockControllerMenu;
import com.halfsword.ultratech.menu.PlantMultiblockControllerMenu;
import com.halfsword.ultratech.menu.LowPressureSteamBoilerMenu;
import com.halfsword.ultratech.menu.HighPressureSteamBoilerMenu;
import com.halfsword.ultratech.menu.OxygenGeneratorMenu;
import com.halfsword.ultratech.menu.ProbeLaunchTerminalMenu;
import com.halfsword.ultratech.menu.ProbeMonitorTerminalMenu;
import com.halfsword.ultratech.menu.ProbeTransceiverTerminalMenu;
import com.halfsword.ultratech.menu.RelaySignalStationLaunchTerminalMenu;
import com.halfsword.ultratech.menu.ResearchTerminalMenu;
import com.halfsword.ultratech.menu.ResearchWoodenTableMenu;
import com.halfsword.ultratech.menu.ScannerTerminalMenu;
import com.halfsword.ultratech.menu.SpacecraftNavigationConsoleMenu;
import com.halfsword.ultratech.menu.SpaceIndustryTerminalMenu;
import com.halfsword.ultratech.menu.StageMachineMenu;
import com.halfsword.ultratech.menu.StarChartMarkerTerminalMenu;
import com.halfsword.ultratech.menu.SteamTurbineMenu;
import com.halfsword.ultratech.menu.StorageBoxMenu;
import com.halfsword.ultratech.menu.SuperconductingFactoryControllerMenu;
import com.halfsword.ultratech.menu.SciFiMegastructureControllerMenu;
import com.halfsword.ultratech.menu.ConceptMachineMenu;
import com.halfsword.ultratech.menu.CosmicMegamachineMenu;
import com.halfsword.ultratech.menu.WaterWheelMenu;
import com.halfsword.ultratech.menu.WirelessPowerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, UltraTech.MODID);

    public static final RegistryObject<MenuType<AnimalMillMenu>> ANIMAL_MILL =
            MENUS.register("animal_mill", () -> IForgeMenuType.create(AnimalMillMenu::new));

    public static final RegistryObject<MenuType<WaterWheelMenu>> WATER_WHEEL =
            MENUS.register("water_wheel", () -> IForgeMenuType.create(WaterWheelMenu::new));

    public static final RegistryObject<MenuType<BasicCrusherMenu>> BASIC_CRUSHER =
            MENUS.register("basic_crusher", () -> IForgeMenuType.create(BasicCrusherMenu::new));

    public static final RegistryObject<MenuType<StageMachineMenu>> STAGE_MACHINE =
            MENUS.register("stage_machine", () -> IForgeMenuType.create(StageMachineMenu::new));

    public static final RegistryObject<MenuType<MechanicalGearboxMenu>> MECHANICAL_GEARBOX =
            MENUS.register("mechanical_gearbox", () -> IForgeMenuType.create(MechanicalGearboxMenu::new));

    public static final RegistryObject<MenuType<LowPressureSteamBoilerMenu>> LOW_PRESSURE_STEAM_BOILER =
            MENUS.register("low_pressure_steam_boiler", () -> IForgeMenuType.create(LowPressureSteamBoilerMenu::new));

    public static final RegistryObject<MenuType<HighPressureSteamBoilerMenu>> HIGH_PRESSURE_STEAM_BOILER =
            MENUS.register("high_pressure_steam_boiler", () -> IForgeMenuType.create(HighPressureSteamBoilerMenu::new));

    public static final RegistryObject<MenuType<SteamTurbineMenu>> STEAM_TURBINE =
            MENUS.register("steam_turbine", () -> IForgeMenuType.create(SteamTurbineMenu::new));

    public static final RegistryObject<MenuType<AdvancedKineticBufferMenu>> ADVANCED_KINETIC_BUFFER =
            MENUS.register("advanced_kinetic_buffer", () -> IForgeMenuType.create(AdvancedKineticBufferMenu::new));

    public static final RegistryObject<MenuType<FluidTankMenu>> FLUID_TANK =
            MENUS.register("fluid_tank", () -> IForgeMenuType.create(FluidTankMenu::new));

    public static final RegistryObject<MenuType<StorageBoxMenu>> STORAGE_BOX =
            MENUS.register("storage_box", () -> IForgeMenuType.create(StorageBoxMenu::new));

    public static final RegistryObject<MenuType<CreativeInfiniteFluidTankMenu>> CREATIVE_INFINITE_FLUID_TANK =
            MENUS.register("creative_infinite_fluid_tank", () -> IForgeMenuType.create(CreativeInfiniteFluidTankMenu::new));

    public static final RegistryObject<MenuType<ResearchTerminalMenu>> RESEARCH_TERMINAL =
            MENUS.register("research_terminal", () -> IForgeMenuType.create(ResearchTerminalMenu::new));
    public static final RegistryObject<MenuType<BlueprintResearchTerminalMenu>> BLUEPRINT_RESEARCH_TERMINAL =
            MENUS.register("blueprint_research_terminal", () -> IForgeMenuType.create(BlueprintResearchTerminalMenu::new));

    public static final RegistryObject<MenuType<ResearchWoodenTableMenu>> RESEARCH_WOODEN_TABLE =
            MENUS.register("research_wooden_table", () -> IForgeMenuType.create(ResearchWoodenTableMenu::new));
    public static final RegistryObject<MenuType<FusionAssemblyWorkbenchMenu>> FUSION_ASSEMBLY_WORKBENCH =
            MENUS.register("fusion_assembly_workbench", () -> IForgeMenuType.create(FusionAssemblyWorkbenchMenu::new));

    public static final RegistryObject<MenuType<ScannerTerminalMenu>> SCANNER_TERMINAL =
            MENUS.register("scanner_terminal", () -> IForgeMenuType.create(ScannerTerminalMenu::new));

    public static final RegistryObject<MenuType<ArtifactAnalysisTerminalMenu>> ARTIFACT_ANALYSIS_TERMINAL =
            MENUS.register("artifact_analysis_terminal", () -> IForgeMenuType.create(ArtifactAnalysisTerminalMenu::new));

    public static final RegistryObject<MenuType<ComputeBroadcastTerminalMenu>> COMPUTE_BROADCAST_TERMINAL =
            MENUS.register("compute_broadcast_terminal", () -> IForgeMenuType.create(ComputeBroadcastTerminalMenu::new));

    public static final RegistryObject<MenuType<InferenceComputeTerminalMenu>> INFERENCE_COMPUTE_TERMINAL =
            MENUS.register("inference_compute_terminal", () -> IForgeMenuType.create(InferenceComputeTerminalMenu::new));

    public static final RegistryObject<MenuType<SpacecraftNavigationConsoleMenu>> SPACECRAFT_NAVIGATION_CONSOLE =
            MENUS.register("spacecraft_navigation_console", () -> IForgeMenuType.create(SpacecraftNavigationConsoleMenu::new));

    public static final RegistryObject<MenuType<AdvancedStarChartMenu>> ADVANCED_STAR_CHART =
            MENUS.register("advanced_star_chart", () -> IForgeMenuType.create(AdvancedStarChartMenu::new));

    public static final RegistryObject<MenuType<StarChartMarkerTerminalMenu>> STAR_CHART_MARKER_TERMINAL =
            MENUS.register("star_chart_marker_terminal", () -> IForgeMenuType.create(StarChartMarkerTerminalMenu::new));

    public static final RegistryObject<MenuType<ProbeLaunchTerminalMenu>> PROBE_LAUNCH_TERMINAL =
            MENUS.register("probe_launch_terminal", () -> IForgeMenuType.create(ProbeLaunchTerminalMenu::new));

    public static final RegistryObject<MenuType<ProbeMonitorTerminalMenu>> PROBE_MONITOR_TERMINAL =
            MENUS.register("probe_monitor_terminal", () -> IForgeMenuType.create(ProbeMonitorTerminalMenu::new));

    public static final RegistryObject<MenuType<ProbeTransceiverTerminalMenu>> PROBE_TRANSCEIVER_TERMINAL =
            MENUS.register("probe_transceiver_terminal", () -> IForgeMenuType.create(ProbeTransceiverTerminalMenu::new));

    public static final RegistryObject<MenuType<RelaySignalStationLaunchTerminalMenu>> RELAY_SIGNAL_STATION_LAUNCH_TERMINAL =
            MENUS.register("relay_signal_station_launch_terminal", () -> IForgeMenuType.create(RelaySignalStationLaunchTerminalMenu::new));

    public static final RegistryObject<MenuType<MiningRobotCollectionTerminalMenu>> MINING_ROBOT_COLLECTION_TERMINAL =
            MENUS.register("mining_robot_collection_terminal", () -> IForgeMenuType.create(MiningRobotCollectionTerminalMenu::new));

    public static final RegistryObject<MenuType<SpaceIndustryTerminalMenu>> SPACE_INDUSTRY_TERMINAL =
            MENUS.register("space_industry_terminal", () -> IForgeMenuType.create(SpaceIndustryTerminalMenu::new));

    public static final RegistryObject<MenuType<Helium3CollectorMenu>> HELIUM3_COLLECTOR =
            MENUS.register("helium3_collector", () -> IForgeMenuType.create(Helium3CollectorMenu::new));

    public static final RegistryObject<MenuType<OxygenGeneratorMenu>> OXYGEN_GENERATOR =
            MENUS.register("oxygen_generator", () -> IForgeMenuType.create(OxygenGeneratorMenu::new));

    public static final RegistryObject<MenuType<AtmosphericExtractorMenu>> ATMOSPHERIC_EXTRACTOR =
            MENUS.register("atmospheric_extractor", () -> IForgeMenuType.create(AtmosphericExtractorMenu::new));

    public static final RegistryObject<MenuType<CeresMiningOutpostMenu>> CERES_MINING_OUTPOST =
            MENUS.register("ceres_mining_outpost", () -> IForgeMenuType.create(CeresMiningOutpostMenu::new));

    public static final RegistryObject<MenuType<CeresIceDrillMenu>> CERES_ICE_DRILL =
            MENUS.register("ceres_ice_drill", () -> IForgeMenuType.create(CeresIceDrillMenu::new));

    public static final RegistryObject<MenuType<WirelessPowerMenu>> WIRELESS_POWER =
            MENUS.register("wireless_power", () -> IForgeMenuType.create(WirelessPowerMenu::new));

    public static final RegistryObject<MenuType<IndustrialProcessMachineMenu>> INDUSTRIAL_PROCESS_MACHINE =
            MENUS.register("industrial_process_machine", () -> IForgeMenuType.create(IndustrialProcessMachineMenu::new));

    public static final RegistryObject<MenuType<MultiblockControllerMenu>> MULTIBLOCK_CONTROLLER =
            MENUS.register("multiblock_controller", () -> IForgeMenuType.create(MultiblockControllerMenu::new));

    public static final RegistryObject<MenuType<PlantMultiblockControllerMenu>> PLANT_MULTIBLOCK_CONTROLLER =
            MENUS.register("plant_multiblock_controller", () -> IForgeMenuType.create(PlantMultiblockControllerMenu::new));

    public static final RegistryObject<MenuType<SuperconductingFactoryControllerMenu>> SUPERCONDUCTING_FACTORY_CONTROLLER =
            MENUS.register("superconducting_factory_controller", () -> IForgeMenuType.create(SuperconductingFactoryControllerMenu::new));
    public static final RegistryObject<MenuType<SciFiMegastructureControllerMenu>> SCIFI_MEGASTRUCTURE_CONTROLLER =
            MENUS.register("scifi_megastructure_controller", () -> IForgeMenuType.create(SciFiMegastructureControllerMenu::new));
    public static final RegistryObject<MenuType<ConceptMachineMenu>> CONCEPT_MACHINE =
            MENUS.register("concept_machine", () -> IForgeMenuType.create(ConceptMachineMenu::new));
    public static final RegistryObject<MenuType<CosmicMegamachineMenu>> COSMIC_MEGAMACHINE =
            MENUS.register("cosmic_megamachine", () -> IForgeMenuType.create(CosmicMegamachineMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
