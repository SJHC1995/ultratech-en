package com.halfsword.ultratech;

import com.halfsword.ultratech.command.UltraTechCdkCommand;
import com.halfsword.ultratech.command.UltraTechAuditCommand;
import com.halfsword.ultratech.command.UltraTechPlanetResetCommand;
import com.halfsword.ultratech.command.UltraTechResearchCommand;
import com.halfsword.ultratech.command.UltraTechSpaceCommand;
import com.halfsword.ultratech.compat.top.TheOneProbeCompat;
import com.halfsword.ultratech.api.energy.CapabilityBigEnergy;
import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.client.renderer.AnimalMillRenderer;
import com.halfsword.ultratech.client.renderer.LunarDimensionEffects;
import com.halfsword.ultratech.client.renderer.SaturnianDimensionEffects;
import com.halfsword.ultratech.client.renderer.UltraTechRocketRenderer;
import com.halfsword.ultratech.client.renderer.UltraTechRoverRenderer;
import com.halfsword.ultratech.client.renderer.WaterWheelRenderer;
import com.halfsword.ultratech.client.renderer.WindmillTowerRenderer;
import com.halfsword.ultratech.client.renderer.EasterEggCreatureRenderer;
import com.halfsword.ultratech.entity.EasterEggCreatureEntity;
import com.halfsword.ultratech.client.overlay.SpaceTransitionOverlay;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.ProgressionAudit;
import com.halfsword.ultratech.deployment.PlanExecutorService;
import com.halfsword.ultratech.integration.IntegrationDependencyVerifier;
import com.halfsword.ultratech.integration.ProductionContractService;
import com.halfsword.ultratech.registry.ModCreativeModeTabs;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModEntityTypes;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModFeatures;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModLootModifiers;
import com.halfsword.ultratech.registry.ModMenuTypes;
import com.halfsword.ultratech.registry.ModRecipes;
import com.halfsword.ultratech.registry.ModSoundEvents;
import com.halfsword.ultratech.registry.ModWorldGen;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.research.PlayerMiningRobotSavedData;
import com.halfsword.ultratech.screen.AdvancedKineticBufferScreen;
import com.halfsword.ultratech.screen.ArtifactAnalysisTerminalScreen;
import com.halfsword.ultratech.screen.AdvancedStarChartScreen;
import com.halfsword.ultratech.screen.AnimalMillScreen;
import com.halfsword.ultratech.screen.AtmosphericExtractorScreen;
import com.halfsword.ultratech.screen.BasicCrusherScreen;
import com.halfsword.ultratech.screen.BlueprintResearchTerminalScreen;
import com.halfsword.ultratech.screen.CeresIceDrillScreen;
import com.halfsword.ultratech.screen.CeresMiningOutpostScreen;
import com.halfsword.ultratech.screen.ComputeBroadcastTerminalScreen;
import com.halfsword.ultratech.screen.CreativeInfiniteFluidTankScreen;
import com.halfsword.ultratech.screen.FluidTankScreen;
import com.halfsword.ultratech.screen.FusionAssemblyWorkbenchScreen;
import com.halfsword.ultratech.screen.Helium3CollectorScreen;
import com.halfsword.ultratech.screen.InferenceComputeTerminalScreen;
import com.halfsword.ultratech.screen.IndustrialProcessMachineScreen;
import com.halfsword.ultratech.screen.WaterElectrolyzerScreen;
import com.halfsword.ultratech.screen.CentrifugeScreen;
import com.halfsword.ultratech.screen.ElectroplatingScreen;
import com.halfsword.ultratech.screen.MechanicalGearboxScreen;
import com.halfsword.ultratech.screen.MiningRobotCollectionTerminalScreen;
import com.halfsword.ultratech.screen.MultiblockControllerScreen;
import com.halfsword.ultratech.screen.PlantMultiblockControllerScreen;
import com.halfsword.ultratech.screen.LowPressureSteamBoilerScreen;
import com.halfsword.ultratech.screen.HighPressureSteamBoilerScreen;
import com.halfsword.ultratech.screen.OxygenGeneratorScreen;
import com.halfsword.ultratech.screen.ProbeLaunchTerminalScreen;
import com.halfsword.ultratech.screen.ProbeMonitorTerminalScreen;
import com.halfsword.ultratech.screen.ProbeTransceiverTerminalScreen;
import com.halfsword.ultratech.screen.RelaySignalStationLaunchTerminalScreen;
import com.halfsword.ultratech.screen.ResearchTerminalScreen;
import com.halfsword.ultratech.screen.ResearchWoodenTableScreen;
import com.halfsword.ultratech.screen.ScannerTerminalScreen;
import com.halfsword.ultratech.screen.SpacecraftNavigationConsoleScreen;
import com.halfsword.ultratech.screen.SpaceIndustryTerminalScreen;
import com.halfsword.ultratech.screen.StageMachineScreen;
import com.halfsword.ultratech.screen.StarChartMarkerTerminalScreen;
import com.halfsword.ultratech.screen.SteamTurbineScreen;
import com.halfsword.ultratech.screen.StorageBoxScreen;
import com.halfsword.ultratech.screen.SuperconductingFactoryControllerScreen;
import com.halfsword.ultratech.screen.SciFiMegastructureControllerScreen;
import com.halfsword.ultratech.screen.ConceptMachineScreen;
import com.halfsword.ultratech.screen.CosmicMegamachineScreen;
import com.halfsword.ultratech.screen.WaterWheelScreen;
import com.halfsword.ultratech.screen.WirelessPowerScreen;
import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import software.bernie.geckolib.GeckoLib;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(UltraTech.MODID)
public class UltraTech
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "ultratech";

    private static final Logger LOGGER = LogUtils.getLogger();

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public UltraTech(FMLJavaModLoadingContext context)
    {
        GeckoLib.initialize();
        IEventBus modEventBus = context.getModEventBus();
        context.registerConfig(ModConfig.Type.COMMON, UltraTechConfig.COMMON_SPEC, "ultratech-common.toml");
        ModFluids.register(modEventBus);
        ModEntityTypes.register(modEventBus);
        ModSoundEvents.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);

        modEventBus.addListener(ModWorldGen::register);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(CapabilityStrainEnergy::register);
        modEventBus.addListener(CapabilityBigEnergy::register);


        MinecraftForge.EVENT_BUS.register(this);


        modEventBus.addListener(this::addCreative);



    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(ModNetwork::register);
        if (ModList.get().isLoaded("theoneprobe")) {
            event.enqueueWork(TheOneProbeCompat::register);
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {

    }


    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        IntegrationDependencyVerifier.log(LOGGER);
        ProgressionAudit.run(event.getServer()).log(LOGGER);
        PlanExecutorService.start(event.getServer());

    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        PlanExecutorService.shutdown();
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        UltraTechAuditCommand.register(event.getDispatcher());
        UltraTechCdkCommand.register(event.getDispatcher());
        UltraTechResearchCommand.register(event.getDispatcher());
        UltraTechPlanetResetCommand.register(event.getDispatcher());
        UltraTechSpaceCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            PlayerMiningRobotSavedData.get(event.getServer()).advanceAll(event.getServer());
            ProductionContractService.tick(event.getServer());
        }
    }

    @SubscribeEvent
    public void onWandererTrades(WandererTradesEvent event) {
        event.getRareTrades().add((trader, random) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 48),
                new ItemStack(Items.ENDER_PEARL, 4),
                new ItemStack(ModItems.INTERSTELLAR_TRADE_DATA.get()),
                1,
                12,
                0.2F));
    }


    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            event.enqueueWork(() -> {
                MenuScreens.register(ModMenuTypes.ANIMAL_MILL.get(), AnimalMillScreen::new);
                MenuScreens.register(ModMenuTypes.WATER_WHEEL.get(), WaterWheelScreen::new);
                MenuScreens.register(ModMenuTypes.BASIC_CRUSHER.get(), BasicCrusherScreen::new);
                MenuScreens.register(ModMenuTypes.STAGE_MACHINE.get(), StageMachineScreen::new);
                MenuScreens.register(ModMenuTypes.MECHANICAL_GEARBOX.get(), MechanicalGearboxScreen::new);
                MenuScreens.register(ModMenuTypes.LOW_PRESSURE_STEAM_BOILER.get(), LowPressureSteamBoilerScreen::new);
                MenuScreens.register(ModMenuTypes.HIGH_PRESSURE_STEAM_BOILER.get(), HighPressureSteamBoilerScreen::new);
                MenuScreens.register(ModMenuTypes.STEAM_TURBINE.get(), SteamTurbineScreen::new);
                MenuScreens.register(ModMenuTypes.ADVANCED_KINETIC_BUFFER.get(), AdvancedKineticBufferScreen::new);
                MenuScreens.register(ModMenuTypes.FLUID_TANK.get(), com.halfsword.ultratech.screen.InstrumentedFluidTankScreen::create);
                MenuScreens.register(ModMenuTypes.STORAGE_BOX.get(), StorageBoxScreen::new);
                MenuScreens.register(ModMenuTypes.CREATIVE_INFINITE_FLUID_TANK.get(), CreativeInfiniteFluidTankScreen::new);
                MenuScreens.register(ModMenuTypes.RESEARCH_TERMINAL.get(), ResearchTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.BLUEPRINT_RESEARCH_TERMINAL.get(), BlueprintResearchTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.RESEARCH_WOODEN_TABLE.get(), ResearchWoodenTableScreen::new);
                MenuScreens.register(ModMenuTypes.FUSION_ASSEMBLY_WORKBENCH.get(), FusionAssemblyWorkbenchScreen::new);
                MenuScreens.register(ModMenuTypes.SCANNER_TERMINAL.get(), ScannerTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.ARTIFACT_ANALYSIS_TERMINAL.get(), ArtifactAnalysisTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.COMPUTE_BROADCAST_TERMINAL.get(), ComputeBroadcastTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.INFERENCE_COMPUTE_TERMINAL.get(), InferenceComputeTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.SPACECRAFT_NAVIGATION_CONSOLE.get(), SpacecraftNavigationConsoleScreen::new);
                MenuScreens.register(ModMenuTypes.ADVANCED_STAR_CHART.get(), AdvancedStarChartScreen::new);
                MenuScreens.register(ModMenuTypes.STAR_CHART_MARKER_TERMINAL.get(), StarChartMarkerTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.PROBE_LAUNCH_TERMINAL.get(), ProbeLaunchTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.PROBE_MONITOR_TERMINAL.get(), ProbeMonitorTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.PROBE_TRANSCEIVER_TERMINAL.get(), ProbeTransceiverTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get(), RelaySignalStationLaunchTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.MINING_ROBOT_COLLECTION_TERMINAL.get(), MiningRobotCollectionTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.SPACE_INDUSTRY_TERMINAL.get(), SpaceIndustryTerminalScreen::new);
                MenuScreens.register(ModMenuTypes.HELIUM3_COLLECTOR.get(), Helium3CollectorScreen::new);
                MenuScreens.register(ModMenuTypes.OXYGEN_GENERATOR.get(), OxygenGeneratorScreen::new);
                MenuScreens.register(ModMenuTypes.ATMOSPHERIC_EXTRACTOR.get(), AtmosphericExtractorScreen::new);
                MenuScreens.register(ModMenuTypes.CERES_MINING_OUTPOST.get(), CeresMiningOutpostScreen::new);
                MenuScreens.register(ModMenuTypes.CERES_ICE_DRILL.get(), CeresIceDrillScreen::new);
                MenuScreens.register(ModMenuTypes.WIRELESS_POWER.get(), WirelessPowerScreen::new);
                MenuScreens.<com.halfsword.ultratech.menu.IndustrialProcessMachineMenu,
                        net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<com.halfsword.ultratech.menu.IndustrialProcessMachineMenu>>register(
                        ModMenuTypes.INDUSTRIAL_PROCESS_MACHINE.get(), (menu, inventory, title) ->
                        menu.isWaterElectrolyzer() ? new WaterElectrolyzerScreen(menu, inventory, title)
                                : menu.isCentrifuge() ? new CentrifugeScreen(menu, inventory, title)
                                : menu.isPlatingTank() ? new ElectroplatingScreen(menu, inventory, title)
                                : new IndustrialProcessMachineScreen(menu, inventory, title));
                MenuScreens.register(ModMenuTypes.MULTIBLOCK_CONTROLLER.get(), MultiblockControllerScreen::new);
                MenuScreens.register(ModMenuTypes.PLANT_MULTIBLOCK_CONTROLLER.get(), PlantMultiblockControllerScreen::new);
                MenuScreens.register(ModMenuTypes.SUPERCONDUCTING_FACTORY_CONTROLLER.get(), SuperconductingFactoryControllerScreen::new);
                MenuScreens.register(ModMenuTypes.SCIFI_MEGASTRUCTURE_CONTROLLER.get(), SciFiMegastructureControllerScreen::new);
                MenuScreens.register(ModMenuTypes.CONCEPT_MACHINE.get(), ConceptMachineScreen::new);
                MenuScreens.register(ModMenuTypes.COSMIC_MEGAMACHINE.get(), CosmicMegamachineScreen::new);
                BlockEntityRenderers.register(ModBlockEntities.ANIMAL_MILL.get(), AnimalMillRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.WATER_WHEEL.get(), WaterWheelRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.RADIOLOGICAL_PROCESS_MACHINE.get(),
                        com.halfsword.ultratech.client.renderer.CentrifugeRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.WINDMILL_TOWER.get(), WindmillTowerRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.CREATIVE_ENERGY_CORE.get(),
                        com.halfsword.ultratech.client.renderer.CreativeEnergyCoreRenderer::new);
                BlockEntityRenderers.register(ModBlockEntities.FLUID_TANK.get(),
                        com.halfsword.ultratech.client.renderer.FluidTankRenderer::new);
            });

        }

        @SubscribeEvent
        public static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntityTypes.ULTRATECH_ROCKET.get(), UltraTechRocketRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.PLANETARY_ROVER.get(), UltraTechRoverRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.GEAR_MOUSE.get(), EasterEggCreatureRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.INDUSTRIAL_CAT.get(), EasterEggCreatureRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.PIPE_GHOST.get(), EasterEggCreatureRenderer::new);
        }

        @SubscribeEvent
        public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("space_transition", SpaceTransitionOverlay::render);
        }

        @SubscribeEvent
        public static void onRegisterDimensionSpecialEffects(RegisterDimensionSpecialEffectsEvent event) {
            event.register(UltraTech.id("lunar"), new LunarDimensionEffects());
            event.register(UltraTech.id("saturnian_orbit"), new SaturnianDimensionEffects());
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class CommonModEvents {
        @SubscribeEvent
        public static void onEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntityTypes.GEAR_MOUSE.get(), EasterEggCreatureEntity.createAttributes().build());
            event.put(ModEntityTypes.INDUSTRIAL_CAT.get(), EasterEggCreatureEntity.createAttributes().build());
            event.put(ModEntityTypes.PIPE_GHOST.get(), EasterEggCreatureEntity.createAttributes().build());
        }
    }
}
