package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.AlloyMaterial;
import com.halfsword.ultratech.content.CoilForm;
import com.halfsword.ultratech.content.CoilMaterial;
import com.halfsword.ultratech.content.SealMaterial;
import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.FastenerType;
import com.halfsword.ultratech.content.FastenerMaterial;
import com.halfsword.ultratech.content.ConnectorVariant;
import com.halfsword.ultratech.content.MagneticCoreMaterial;
import com.halfsword.ultratech.content.MiningRobotKind;
import com.halfsword.ultratech.content.WindingInsulation;
import com.halfsword.ultratech.item.IdentityCardItem;
import com.halfsword.ultratech.item.AdvancedStarChartItem;
import com.halfsword.ultratech.item.ActivatedBlueprintItem;
import com.halfsword.ultratech.item.ArchaeologicalScannerItem;
import com.halfsword.ultratech.item.AssemblyRobotClusterItem;
import com.halfsword.ultratech.item.BlastFurnaceManualItem;
import com.halfsword.ultratech.item.BlueprintItem;
import com.halfsword.ultratech.item.KiloVision5Item;
import com.halfsword.ultratech.item.KnowledgeBookFragmentItem;
import com.halfsword.ultratech.item.KnowledgeBookItem;
import com.halfsword.ultratech.item.OrbitalAscentDeviceItem;
import com.halfsword.ultratech.item.OxygenTankItem;
import com.halfsword.ultratech.item.PortableChargerItem;
import com.halfsword.ultratech.item.PlanetResetSealItem;
import com.halfsword.ultratech.item.PlanetaryProbeItem;
import com.halfsword.ultratech.item.QuantumEnergyLinkItem;
import com.halfsword.ultratech.content.CircuitComponent;
import com.halfsword.ultratech.content.CircuitTier;
import com.halfsword.ultratech.content.ChemicalForm;
import com.halfsword.ultratech.content.ChemicalIntermediate;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.content.EndgameTechMaterial;
import com.halfsword.ultratech.content.ExtendedAgricultureFusionCatalog;
import com.halfsword.ultratech.content.FusionProductSpec;
import com.halfsword.ultratech.content.GearGroupTier;
import com.halfsword.ultratech.content.CasingFunction;
import com.halfsword.ultratech.content.CasingMaterial;
import com.halfsword.ultratech.content.FluidContainerMaterial;
import com.halfsword.ultratech.content.FluidPipeMaterial;
import com.halfsword.ultratech.content.FluidPumpTier;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.content.IndustrialProcessMaterial;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.content.HydraulicFitting;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.PlanetaryResource;
import com.halfsword.ultratech.content.PowerCoreType;
import com.halfsword.ultratech.content.PowerLevel;
import com.halfsword.ultratech.content.ProbeTier;
import com.halfsword.ultratech.content.RelayStationTier;
import com.halfsword.ultratech.content.SpaceComputeAssemblyComponent;
import com.halfsword.ultratech.content.SpaceSuitTier;
import com.halfsword.ultratech.content.StructureFrameTier;
import com.halfsword.ultratech.content.TechTreeStage;
import com.halfsword.ultratech.content.TechnicalComponent;
import com.halfsword.ultratech.content.TransmissionComponent;
import com.halfsword.ultratech.item.CoilTooltipItem;
import com.halfsword.ultratech.item.SealTooltipItem;
import com.halfsword.ultratech.item.FastenerTooltipItem;
import com.halfsword.ultratech.item.ConnectorTooltipItem;
import com.halfsword.ultratech.item.ComputeProcessorItem;
import com.halfsword.ultratech.item.ComputeStorageItem;
import com.halfsword.ultratech.item.CreativeComputeProcessorItem;
import com.halfsword.ultratech.item.CreativeComputeStorageItem;
import com.halfsword.ultratech.item.CreativeResearchUnlockerItem;
import com.halfsword.ultratech.item.CreativeStarChartItem;
import com.halfsword.ultratech.item.MagneticCoreTooltipItem;
import com.halfsword.ultratech.item.MaterialComponentTooltipItem;
import com.halfsword.ultratech.item.MiningRobotItem;
import com.halfsword.ultratech.item.MultiblockAssemblyWrenchItem;
import com.halfsword.ultratech.item.WindingTooltipItem;
import com.halfsword.ultratech.item.WrenchItem;
import com.halfsword.ultratech.item.CasingTooltipItem;
import com.halfsword.ultratech.item.CircuitTooltipItem;
import com.halfsword.ultratech.item.ChemicalIntermediateItem;
import com.halfsword.ultratech.item.ConduitItem;
import com.halfsword.ultratech.item.EndgameTechMaterialItem;
import com.halfsword.ultratech.item.GearGroupItem;
import com.halfsword.ultratech.item.EndgameArmorItem;
import com.halfsword.ultratech.item.EndgameAxeItem;
import com.halfsword.ultratech.item.EndgameHoeItem;
import com.halfsword.ultratech.item.EndgamePickaxeItem;
import com.halfsword.ultratech.item.EndgameShovelItem;
import com.halfsword.ultratech.item.EndgameSwordItem;
import com.halfsword.ultratech.item.PowerCoreTooltipItem;
import com.halfsword.ultratech.item.StructureFrameTooltipItem;
import com.halfsword.ultratech.item.TechnicalComponentTooltipItem;
import com.halfsword.ultratech.item.TransmissionTooltipItem;
import com.halfsword.ultratech.item.FluidContainerTooltipItem;
import com.halfsword.ultratech.item.EmptyFluidContainerItem;
import com.halfsword.ultratech.item.FluidPipeTooltipItem;
import com.halfsword.ultratech.item.FluidPumpTooltipItem;
import com.halfsword.ultratech.item.GeologicalProspectorItem;
import com.halfsword.ultratech.item.ResearchDataItem;
import com.halfsword.ultratech.item.ResearchPurgeChipItem;
import com.halfsword.ultratech.item.ResearchSourceDataItem;
import com.halfsword.ultratech.item.ResearchShareChipItem;
import com.halfsword.ultratech.item.ResearchTerminalUpgradeModuleItem;
import com.halfsword.ultratech.multiblock.MultiblockPartType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.item.RelaySignalStationItem;
import com.halfsword.ultratech.item.RubberTappingKnifeItem;
import com.halfsword.ultratech.item.RuinsExcavatorItem;
import com.halfsword.ultratech.item.TreeTappingKnifeItem;
import com.halfsword.ultratech.item.EasterEggItem;
import com.halfsword.ultratech.item.SpaceVehicleItem;
import com.halfsword.ultratech.item.SpaceInstrumentControlItem;
import com.halfsword.ultratech.item.SpaceComputeAssemblyComponentItem;
import com.halfsword.ultratech.item.SpaceComputeStationAssemblyPackageItem;
import com.halfsword.ultratech.item.SpaceSuitArmorItem;
import com.halfsword.ultratech.item.SpacecraftNavigationCoreItem;
import com.halfsword.ultratech.item.StageFourItem;
import com.halfsword.ultratech.item.StageFiveItem;
import com.halfsword.ultratech.item.StageOneItem;
import com.halfsword.ultratech.item.StageSixItem;
import com.halfsword.ultratech.item.StageTwoItem;
import com.halfsword.ultratech.item.StarChartItem;
import com.halfsword.ultratech.item.TorqueWrenchItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, UltraTech.MODID);

    /**
     * Isolated from the existing technology- and magic-fusion registries.
     * All 512 entries are registered from the single public catalogue so IDs,
     * language, recipes, research mapping and audit data remain in lock-step.
     */
    public static final Map<String, RegistryObject<Item>> EXTENDED_AGRICULTURE_FUSION_ITEMS =
            registerExtendedAgricultureFusionItems();

    // Independent entertainment-only Easter egg collectibles.
    public static final RegistryObject<Item> OLD_GEAR = ITEMS.register("old_gear",
            () -> new Item(EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> VOID_POTATO = ITEMS.register("void_potato",
            () -> new Item(EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> VOID_NOTE = ITEMS.register("void_note",
            () -> new Item(EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> MINI_BLACK_HOLE_REPLICA = ITEMS.register("mini_black_hole_replica",
            () -> new Item(EasterEggItem.collectibleProperties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> VOID_DELIVERY_RECEIPT = ITEMS.register("void_delivery_receipt",
            () -> new EasterEggItem(EasterEggItem.Kind.VOID_RECEIPT, EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> DISTILLED_CACTUS_JUICE = ITEMS.register("distilled_cactus_juice",
            () -> new EasterEggItem(EasterEggItem.Kind.STEAM_CACTUS_JUICE, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> CHARRED_CACTUS_SLICE = ITEMS.register("charred_cactus_slice",
            () -> new EasterEggItem(EasterEggItem.Kind.CHARRED_CACTUS_SLICE, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> CAT_ORE = ITEMS.register("cat_ore",
            () -> new Item(EasterEggItem.collectibleProperties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> FLUFFY_COIL = ITEMS.register("fluffy_coil",
            () -> new Item(EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> NOT_FOUND_INGOT = ITEMS.register("not_found_ingot",
            () -> new Item(EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> SEGMENTATION_FAULT_INGOT = ITEMS.register("segmentation_fault_ingot",
            () -> new Item(EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> OLD_VERSION_PART = ITEMS.register("old_version_part",
            () -> new Item(EasterEggItem.collectibleProperties()));
    public static final RegistryObject<Item> PERFECT_CALCULATOR = ITEMS.register("perfect_calculator",
            () -> new Item(EasterEggItem.collectibleProperties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SIGNAL_FLARE = ITEMS.register("signal_flare",
            () -> new EasterEggItem(EasterEggItem.Kind.SIGNAL_FLARE, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> MANTLE_COAT = ITEMS.register("mantle_coat",
            () -> new Item(EasterEggItem.collectibleProperties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> MANTLE_LOGISTICS_NOTE = ITEMS.register("mantle_logistics_note",
            () -> new Item(EasterEggItem.collectibleProperties()));

    public static final RegistryObject<Item> BLANK_INDUSTRIAL_BLUEPRINT = ITEMS.register("blank_industrial_blueprint",
            () -> new BlueprintItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ACTIVATED_INDUSTRIAL_BLUEPRINT = ITEMS.register("activated_industrial_blueprint",
            () -> new ActivatedBlueprintItem(new Item.Properties().rarity(Rarity.RARE)));

    // Raw materials
    public static final RegistryObject<Item> RAW_TIN = registerMaterial("raw_tin");
    public static final RegistryObject<Item> RAW_LEAD = registerMaterial("raw_lead");
    public static final RegistryObject<Item> RAW_SILVER = registerMaterial("raw_silver");
    public static final RegistryObject<Item> RAW_NICKEL = registerMaterial("raw_nickel");
    public static final RegistryObject<Item> RAW_URANIUM = registerMaterial("raw_uranium");

    // Ingots
    public static final RegistryObject<Item> TIN_INGOT = registerMaterial("tin_ingot");
    public static final RegistryObject<Item> LEAD_INGOT = registerMaterial("lead_ingot");
    public static final RegistryObject<Item> SILVER_INGOT = registerMaterial("silver_ingot");
    public static final RegistryObject<Item> NICKEL_INGOT = registerMaterial("nickel_ingot");
    public static final RegistryObject<Item> STEEL_INGOT = registerMaterial("steel_ingot");
    public static final RegistryObject<Item> BRONZE_INGOT = registerMaterial("bronze_ingot");
    public static final RegistryObject<Item> URANIUM_INGOT = registerMaterial("uranium_ingot");

    // Nuggets
    public static final RegistryObject<Item> TIN_NUGGET = registerMaterial("tin_nugget");
    public static final RegistryObject<Item> LEAD_NUGGET = registerMaterial("lead_nugget");
    public static final RegistryObject<Item> SILVER_NUGGET = registerMaterial("silver_nugget");
    public static final RegistryObject<Item> NICKEL_NUGGET = registerMaterial("nickel_nugget");
    public static final RegistryObject<Item> STEEL_NUGGET = registerMaterial("steel_nugget");
    public static final RegistryObject<Item> BRONZE_NUGGET = registerMaterial("bronze_nugget");
    public static final RegistryObject<Item> URANIUM_NUGGET = registerMaterial("uranium_nugget");
    public static final RegistryObject<Item> GALLIUM_NUGGET = registerMaterial("gallium_nugget");

    // Dusts
    public static final RegistryObject<Item> IRON_DUST = registerMaterial("iron_dust");
    public static final RegistryObject<Item> GOLD_DUST = registerMaterial("gold_dust");
    public static final RegistryObject<Item> COPPER_DUST = registerMaterial("copper_dust");
    public static final RegistryObject<Item> TIN_DUST = registerMaterial("tin_dust");
    public static final RegistryObject<Item> LEAD_DUST = registerMaterial("lead_dust");
    public static final RegistryObject<Item> SILVER_DUST = registerMaterial("silver_dust");
    public static final RegistryObject<Item> NICKEL_DUST = registerMaterial("nickel_dust");
    public static final RegistryObject<Item> STEEL_DUST = registerMaterial("steel_dust");
    public static final RegistryObject<Item> BRONZE_DUST = registerMaterial("bronze_dust");
    public static final RegistryObject<Item> COAL_DUST = registerMaterial("coal_dust");
    public static final RegistryObject<Item> URANIUM_DUST = registerMaterial("uranium_dust");
    public static final RegistryObject<Item> GALLIUM_DUST = registerMaterial("gallium_dust");

    // Industrial components
    public static final RegistryObject<Item> COPPER_WIRE = registerMaterial("copper_wire");
    public static final RegistryObject<Item> GOLD_WIRE = registerMaterial("gold_wire");
    public static final RegistryObject<Item> STEEL_ROD = registerMaterial("steel_rod");
    public static final RegistryObject<Item> GALLIUM_ROD = registerMaterial("gallium_rod");
    public static final RegistryObject<Item> COPPER_PLATE = registerMaterial("copper_plate");
    public static final RegistryObject<Item> IRON_PLATE = registerMaterial("iron_plate");
    public static final RegistryObject<Item> STEEL_PLATE = registerMaterial("steel_plate");
    public static final RegistryObject<Item> GALLIUM_PLATE = registerMaterial("gallium_plate");
    public static final RegistryObject<Item> GALLIUM_WIRE = registerMaterial("gallium_wire");
    public static final RegistryObject<Item> GALLIUM_FOIL = registerMaterial("gallium_foil");
    public static final RegistryObject<Item> BASIC_GEAR = registerMaterial("basic_gear");
    public static final RegistryObject<Item> ADVANCED_GEAR = registerMaterial("advanced_gear");
    public static final RegistryObject<Item> BASIC_CIRCUIT = registerMaterial("basic_circuit");
    public static final RegistryObject<Item> ADVANCED_CIRCUIT = registerMaterial("advanced_circuit");
    public static final RegistryObject<Item> ANIMAL_FAT = registerMaterial("animal_fat");
    public static final RegistryObject<Item> SILICON_WAFER = registerMaterial("silicon_wafer");
    public static final RegistryObject<Item> PHOTORESIST = registerMaterial("photoresist");
    public static final RegistryObject<Item> ETCHING_SOLUTION = registerMaterial("etching_solution");
    // Integration V keeps Core mode self-contained. Full integration recipes
    // turn the same industrial substrates into these items through mod-loaded
    // conditions, while Core recipes use the local fallback inputs.
    public static final RegistryObject<Item> INDUSTRIAL_NETWORK_CORE = registerMaterial("industrial_network_core");
    public static final RegistryObject<Item> FACTORY_SUBNET_CONTROLLER = registerMaterial("factory_subnet_controller");
    public static final RegistryObject<Item> QUANTUM_BRIDGE_ANCHOR = registerMaterial("quantum_bridge_anchor");
    public static final RegistryObject<Item> INFUSION_SUBSTRATE = registerMaterial("infusion_substrate");
    public static final RegistryObject<Item> BOTANIC_METAL_SUBSTRATE = registerMaterial("botanic_metal_substrate");
    public static final RegistryObject<Item> HEMATIC_POLYMER_SUBSTRATE = registerMaterial("hematic_polymer_substrate");
    public static final RegistryObject<Item> DRACONIC_MINERAL_SUBSTRATE = registerMaterial("draconic_mineral_substrate");
    public static final RegistryObject<Item> TRIPLE_DOMAIN_CIRCUIT = registerMaterial("triple_domain_circuit");
    public static final RegistryObject<Item> MONSTER_ESSENCE_CATALYST = registerMaterial("monster_essence_catalyst");
    public static final RegistryObject<Item> INFUSION_FAILURE_FRAGMENT = registerMaterial("infusion_failure_fragment");
    public static final RegistryObject<Item> CONTROLLED_ENERGY_TRANSFORMER = registerMaterial("controlled_energy_transformer");
    public static final RegistryObject<Item> TERMINAL_PRE_FORM = registerMaterial("terminal_preform");
    public static final RegistryObject<Item> INFINITY_FEEDBACK_MATRIX = registerMaterial("infinity_feedback_matrix");
    public static final RegistryObject<Item> SEALED_MIGRATION_RECOVERY_CRATE = ITEMS.register("sealed_migration_recovery_crate",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> STELLAR_RUIN_DATA = ITEMS.register("stellar_ruin_data",
            () -> new ResearchSourceDataItem(new Item.Properties().rarity(Rarity.RARE), "tooltip.ultratech.stellar_ruin_data.source", 9));
    public static final RegistryObject<Item> INTERSTELLAR_TRADE_DATA = ITEMS.register("interstellar_trade_data",
            () -> new ResearchSourceDataItem(new Item.Properties().rarity(Rarity.EPIC), "tooltip.ultratech.interstellar_trade_data.source", 25));
    public static final RegistryObject<Item> STAR_CHART = ITEMS.register("star_chart",
            () -> new StarChartItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> ADVANCED_STAR_CHART = ITEMS.register("advanced_star_chart",
            () -> new AdvancedStarChartItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> CREATIVE_STAR_CHART = ITEMS.register("creative_star_chart",
            () -> new CreativeStarChartItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPACECRAFT_NAVIGATION_CORE = ITEMS.register("spacecraft_navigation_core",
            () -> new SpacecraftNavigationCoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> OXYGEN_TANK = ITEMS.register("oxygen_tank",
            () -> new OxygenTankItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SPACE_HELMET = ITEMS.register("space_helmet",
            () -> new SpaceSuitArmorItem(ArmorMaterials.IRON, ArmorItem.Type.HELMET, spaceSuitProperties(), SpaceSuitTier.byLevel(1)));
    public static final RegistryObject<Item> SPACE_CHESTPLATE = ITEMS.register("space_chestplate",
            () -> new SpaceSuitArmorItem(ArmorMaterials.IRON, ArmorItem.Type.CHESTPLATE, spaceSuitProperties(), SpaceSuitTier.byLevel(1)));
    public static final RegistryObject<Item> SPACE_LEGGINGS = ITEMS.register("space_leggings",
            () -> new SpaceSuitArmorItem(ArmorMaterials.IRON, ArmorItem.Type.LEGGINGS, spaceSuitProperties(), SpaceSuitTier.byLevel(1)));
    public static final RegistryObject<Item> SPACE_BOOTS = ITEMS.register("space_boots",
            () -> new SpaceSuitArmorItem(ArmorMaterials.IRON, ArmorItem.Type.BOOTS, spaceSuitProperties(), SpaceSuitTier.byLevel(1)));
    public static final RegistryObject<Item> TIER5_INSULATED_SPACE_HELMET = ITEMS.register("tier5_insulated_space_helmet",
            () -> new SpaceSuitArmorItem(ArmorMaterials.NETHERITE, ArmorItem.Type.HELMET, spaceSuitProperties().fireResistant().rarity(Rarity.EPIC), SpaceSuitTier.byLevel(5)));
    public static final RegistryObject<Item> TIER5_INSULATED_SPACE_CHESTPLATE = ITEMS.register("tier5_insulated_space_chestplate",
            () -> new SpaceSuitArmorItem(ArmorMaterials.NETHERITE, ArmorItem.Type.CHESTPLATE, spaceSuitProperties().fireResistant().rarity(Rarity.EPIC), SpaceSuitTier.byLevel(5)));
    public static final RegistryObject<Item> TIER5_INSULATED_SPACE_LEGGINGS = ITEMS.register("tier5_insulated_space_leggings",
            () -> new SpaceSuitArmorItem(ArmorMaterials.NETHERITE, ArmorItem.Type.LEGGINGS, spaceSuitProperties().fireResistant().rarity(Rarity.EPIC), SpaceSuitTier.byLevel(5)));
    public static final RegistryObject<Item> TIER5_INSULATED_SPACE_BOOTS = ITEMS.register("tier5_insulated_space_boots",
            () -> new SpaceSuitArmorItem(ArmorMaterials.NETHERITE, ArmorItem.Type.BOOTS, spaceSuitProperties().fireResistant().rarity(Rarity.EPIC), SpaceSuitTier.byLevel(5)));
    public static final RegistryObject<Item> EMPTY_HELIUM3_CAPSULE = ITEMS.register("empty_helium3_capsule",
            () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> HELIUM3_CAPSULE = ITEMS.register("helium3_capsule",
            () -> new Item(new Item.Properties().stacksTo(64).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> LUNAR_ILMENITE_CONCENTRATE = registerMaterial("lunar_ilmenite_concentrate");
    public static final RegistryObject<Item> LUNAR_REGOLITH_DUST = registerMaterial("lunar_regolith_dust");
    public static final RegistryObject<Item> MOON_ROCK_FRAGMENT = registerMaterial("moon_rock_fragment");
    public static final RegistryObject<Item> IRON_NICKEL_ALLOY_CHUNK = registerMaterial("iron_nickel_alloy_chunk");
    public static final RegistryObject<Item> LUNAR_KREEP_SAMPLE = registerMaterial("lunar_kreep_sample");
    public static final RegistryObject<Item> PLANET_RESET_SEAL = ITEMS.register("planet_reset_seal",
            () -> new PlanetResetSealItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> ORBITAL_ASCENT_DEVICE = ITEMS.register("orbital_ascent_device",
            () -> new OrbitalAscentDeviceItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> CREATIVE_SPACE_INSTRUMENT_DEPLOYER = ITEMS.register("creative_space_instrument_deployer",
            () -> new SpaceInstrumentControlItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC), true));
    public static final RegistryObject<Item> CREATIVE_SPACE_INSTRUMENT_REMOVER = ITEMS.register("creative_space_instrument_remover",
            () -> new SpaceInstrumentControlItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC), false));
    public static final RegistryObject<Item> ULTRATECH_ROCKET = ITEMS.register("ultratech_rocket",
            () -> new SpaceVehicleItem<>(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC),
                    ModEntityTypes.ULTRATECH_ROCKET::get, "tooltip.ultratech.ultratech_rocket"));
    public static final RegistryObject<Item> PLANETARY_ROVER = ITEMS.register("planetary_rover",
            () -> new SpaceVehicleItem<>(new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    ModEntityTypes.PLANETARY_ROVER::get, "tooltip.ultratech.planetary_rover"));
    public static final RegistryObject<Item> PLANETARY_PROBE = ITEMS.register("planetary_probe",
            () -> new PlanetaryProbeItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), ProbeTier.byLevel(1)));
    public static final RegistryObject<Item> SOLID_ROCKET_FUEL = ITEMS.register("solid_rocket_fuel",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> RELAY_SIGNAL_STATION = ITEMS.register("relay_signal_station",
            () -> new RelaySignalStationItem(new Item.Properties().stacksTo(4).rarity(Rarity.RARE), RelayStationTier.byLevel(1)));
    public static final RegistryObject<Item> CERES_ICE_DRILL_BIT = ITEMS.register("ceres_ice_drill_bit",
            () -> new Item(new Item.Properties().stacksTo(1).durability(240).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> RUINS_KEY = ITEMS.register("ruins_key",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> LUNAR_TECH_FRAGMENT = registerMaterial("lunar_tech_fragment");
    public static final RegistryObject<Item> TITANIUM_ALLOY_SCRAP = registerMaterial("titanium_alloy_scrap");
    public static final RegistryObject<Item> RESEARCH_DATA_FRAGMENT = registerMaterial("research_data_fragment");
    public static final RegistryObject<Item> MARTIAN_TECH_CORE = ITEMS.register("martian_tech_core",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> RARE_ALLOY_SCRAP = registerMaterial("rare_alloy_scrap");
    public static final RegistryObject<Item> GEOLOGY_SAMPLE_CONTAINER = registerMaterial("geology_sample_container");
    public static final RegistryObject<Item> HEAT_RESISTANT_ALLOY_COMPONENT = registerMaterial("heat_resistant_alloy_component");
    public static final RegistryObject<Item> SOLAR_ARRAY_FRAGMENT = registerMaterial("solar_array_fragment");
    public static final RegistryObject<Item> RADIATION_SHIELDING_PLATE = registerMaterial("radiation_shielding_plate");
    public static final RegistryObject<Item> ICE_DRILLING_CORE = registerMaterial("ice_drilling_core");
    public static final RegistryObject<Item> WATER_ICE_SAMPLE_CANISTER = registerMaterial("water_ice_sample_canister");
    public static final RegistryObject<Item> CARBONACEOUS_CHONDRITE_FRAGMENT = registerMaterial("carbonaceous_chondrite_fragment");
    public static final RegistryObject<Item> CORROSION_RESISTANT_ALLOY = registerMaterial("corrosion_resistant_alloy");
    public static final RegistryObject<Item> SULFUR_CRYSTAL_SAMPLE = registerMaterial("sulfur_crystal_sample");
    public static final RegistryObject<Item> VOLCANIC_ACTIVITY_RECORDER = registerMaterial("volcanic_activity_recorder");
    public static final RegistryObject<Item> DEEP_SPACE_ARRAY_PART = ITEMS.register("deep_space_array_part",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CRYOGENIC_SAMPLE_CANISTER = registerMaterial("cryogenic_sample_canister");
    public static final RegistryObject<Item> PLUTONIAN_CRYSTAL = ITEMS.register("plutonian_crystal",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> UNANALYSED_ARTIFACT = ITEMS.register("unanalysed_artifact",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> REFINED_ARTIFACT_MATERIAL = registerMaterial("refined_artifact_material");
    public static final RegistryObject<Item> RUINS_EXCAVATOR = ITEMS.register("ruins_excavator",
            () -> new RuinsExcavatorItem(Tiers.IRON, new Item.Properties().durability(2048).rarity(Rarity.RARE)));
    public static final Map<Integer, RegistryObject<Item>> ARCHAEOLOGICAL_SCANNERS = registerArchaeologicalScanners();
    public static final Map<Integer, Map<ArmorItem.Type, RegistryObject<Item>>> SPACE_SUIT_ITEMS = registerSpaceSuitItems();
    public static final Map<Integer, RegistryObject<Item>> PLANETARY_PROBE_ITEMS = registerPlanetaryProbeItems();
    public static final Map<Integer, RegistryObject<Item>> RELAY_SIGNAL_STATION_ITEMS = registerRelaySignalStationItems();
    public static final Map<String, RegistryObject<Item>> MINING_ROBOT_ITEMS = registerMiningRobotItems();
    public static final Map<Integer, RegistryObject<Item>> ASSEMBLY_ROBOT_CLUSTER_ITEMS = registerAssemblyRobotClusterItems();
    public static final Map<String, RegistryObject<Item>> SPACE_COMPUTE_ASSEMBLY_COMPONENT_ITEMS = registerSpaceComputeAssemblyComponentItems();
    public static final Map<Integer, RegistryObject<Item>> SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES = registerSpaceComputeStationAssemblyPackages();
    public static final Map<String, RegistryObject<Item>> PLANETARY_MINERAL_SAMPLES = registerPlanetaryMineralSamples();

    // Stage 1 - Animal Power Era components
    public static final RegistryObject<Item> WOODEN_FRAME = ITEMS.register("wooden_frame",
            () -> new StageOneItem(new Item.Properties(), "tooltip.ultratech.stage1.wooden_frame.role", "tooltip.ultratech.param.hardness", "low", ""));
    public static final RegistryObject<Item> STONE_MILLSTONE = ITEMS.register("stone_millstone",
            () -> new StageOneItem(new Item.Properties(), "tooltip.ultratech.stage1.stone_millstone.role", "tooltip.ultratech.param.durability", 100, ""));
    public static final RegistryObject<Item> BELT_DRIVE_WHEEL = ITEMS.register("belt_drive_wheel",
            () -> new StageOneItem(new Item.Properties(), "tooltip.ultratech.stage1.belt_drive_wheel.role", "tooltip.ultratech.param.loss", 5, "%"));
    public static final RegistryObject<Item> WOODEN_GEAR = ITEMS.register("wooden_gear",
            () -> new StageOneItem(new Item.Properties(), "tooltip.ultratech.stage1.wooden_gear.role", "tooltip.ultratech.param.ratio", "1:1", ""));
    public static final RegistryObject<Item> HAY_FEED = ITEMS.register("hay_feed",
            () -> new StageOneItem(new Item.Properties(), "tooltip.ultratech.stage1.hay_feed.role", "tooltip.ultratech.param.burn_time", 80, "ticks"));
    public static final RegistryObject<Item> FLOUR = ITEMS.register("flour",
            () -> new StageOneItem(new Item.Properties(), "tooltip.ultratech.stage1.flour.role", "tooltip.ultratech.param.category", "food", ""));
    public static final RegistryObject<Item> WRENCH = ITEMS.register("wrench",
            () -> new WrenchItem(new Item.Properties()));
    public static final RegistryObject<Item> MULTIBLOCK_ASSEMBLY_WRENCH = ITEMS.register("multiblock_assembly_wrench",
            () -> new MultiblockAssemblyWrenchItem(new Item.Properties()));
    public static final RegistryObject<Item> BLAST_FURNACE_CONSTRUCTION_MANUAL = ITEMS.register("blast_furnace_construction_manual",
            () -> new BlastFurnaceManualItem(new Item.Properties()));
    public static final Map<String, RegistryObject<Item>> MAINTENANCE_WRENCH_ITEMS = registerMaintenanceWrenches();

    // Stage 2 - Water Wheel Era components
    public static final RegistryObject<Item> WOODEN_WATER_WHEEL_BLADE = ITEMS.register("wooden_water_wheel_blade",
            () -> new StageTwoItem(new Item.Properties(), "tooltip.ultratech.stage2.wooden_water_wheel_blade.role", "tooltip.ultratech.param.water_resistance", "medium", ""));
    public static final RegistryObject<Item> WOODEN_ROTOR = ITEMS.register("wooden_rotor",
            () -> new StageTwoItem(new Item.Properties(), "tooltip.ultratech.stage2.wooden_rotor.role", "tooltip.ultratech.param.transfer", "kinetic", ""));
    public static final RegistryObject<Item> WET_GEAR = ITEMS.register("wet_gear",
            () -> new StageTwoItem(new Item.Properties(), "tooltip.ultratech.stage2.wet_gear.role", "tooltip.ultratech.param.category", "waterproof", ""));

    // Stage 4 - Mechanical Gearbox Era components
    public static final RegistryObject<Item> TRANSMISSION_SHAFT = ITEMS.register("transmission_shaft",
            () -> new StageFourItem(new Item.Properties(), "tooltip.ultratech.stage4.transmission_shaft.role", "tooltip.ultratech.param.transfer", "SU", ""));
    public static final RegistryObject<Item> TORQUE_WRENCH = ITEMS.register("torque_wrench",
            () -> new TorqueWrenchItem(new Item.Properties()));
    public static final Map<String, RegistryObject<Item>> GEAR_GROUP_ITEMS = registerGearGroupItems();

    // Stage 5 - Low Pressure Steam Boiler Era components
    public static final RegistryObject<Item> COPPER_BOILER_SHELL = ITEMS.register("copper_boiler_shell",
            () -> new StageFiveItem(new Item.Properties(), "tooltip.ultratech.stage5.copper_boiler_shell.role", "tooltip.ultratech.param.temperature", 180, " deg C"));
    public static final RegistryObject<Item> COPPER_PIPE = ITEMS.register("copper_pipe",
            () -> new StageFiveItem(new Item.Properties(), "tooltip.ultratech.stage5.copper_pipe.role", "tooltip.ultratech.param.transfer_rate", 200, "mB/t"));
    public static final RegistryObject<Item> SAFETY_VALVE = ITEMS.register("safety_valve",
            () -> new StageFiveItem(new Item.Properties(), "tooltip.ultratech.stage5.safety_valve.role", "tooltip.ultratech.param.pressure", "low", ""));
    public static final RegistryObject<Item> STEAM_PISTON = ITEMS.register("steam_piston",
            () -> new StageFiveItem(new Item.Properties(), "tooltip.ultratech.stage5.steam_piston.role", "tooltip.ultratech.param.power", 8, "SU/t"));

    // Stage 6 - High Pressure Steam Boiler Era components
    public static final RegistryObject<Item> STEEL_PRESSURE_VESSEL = ITEMS.register("steel_pressure_vessel",
            () -> new StageSixItem(new Item.Properties(), "tooltip.ultratech.stage6.steel_pressure_vessel.role", "tooltip.ultratech.param.pressure", "high", ""));
    public static final RegistryObject<Item> HIGH_PRESSURE_PIPE = ITEMS.register("high_pressure_pipe",
            () -> new StageSixItem(new Item.Properties(), "tooltip.ultratech.stage6.high_pressure_pipe.role", "tooltip.ultratech.param.transfer_rate", 400, "mB/t"));
    public static final RegistryObject<Item> PRESSURE_GAUGE = ITEMS.register("pressure_gauge",
            () -> new StageSixItem(new Item.Properties(), "tooltip.ultratech.stage6.pressure_gauge.role", "tooltip.ultratech.param.pressure", "0-100", "%"));
    public static final RegistryObject<Item> REINFORCED_PISTON = ITEMS.register("reinforced_piston",
            () -> new StageSixItem(new Item.Properties(), "tooltip.ultratech.stage6.reinforced_piston.role", "tooltip.ultratech.param.power", 18, "SU/t"));

    // Industrial crops and plant products
    public static final RegistryObject<Item> INDUSTRIAL_HEMP_FIBER = registerMaterial("industrial_hemp_fiber");
    public static final RegistryObject<Item> SORGHUM = registerMaterial("sorghum");
    public static final RegistryObject<Item> BLUEBERRY = registerMaterial("blueberry");
    public static final RegistryObject<Item> CALENDULA = registerMaterial("calendula");
    public static final RegistryObject<Item> RUBBER_TREE_FRUIT = registerMaterial("rubber_tree_fruit");
    public static final RegistryObject<Item> OIL_PALM_FRUIT = registerMaterial("oil_palm_fruit");
    public static final RegistryObject<Item> CASTOR_BEAN = registerMaterial("castor_bean");
    public static final RegistryObject<Item> SISAL_BUNDLE = registerMaterial("sisal_bundle");
    public static final RegistryObject<Item> JOJOBA_BEAN = registerMaterial("jojoba_bean");
    public static final RegistryObject<Item> RUBBER_TAPPING_KNIFE = ITEMS.register("rubber_tapping_knife",
            () -> new RubberTappingKnifeItem(new Item.Properties().durability(96)));
    public static final RegistryObject<Item> PINE_TAPPING_KNIFE = ITEMS.register("pine_tapping_knife",
            () -> new TreeTappingKnifeItem(new Item.Properties().durability(160),
                    "pine_plantation", "pine_resin", null, 100, 200, 120));
    public static final RegistryObject<Item> EUCOMMIA_BARK_KNIFE = ITEMS.register("eucommia_bark_knife",
            () -> new TreeTappingKnifeItem(new Item.Properties().durability(192),
                    "eucommia_plantation", null, "eucommia_bark", 2, 4, 72000));
    public static final RegistryObject<Item> LACQUER_TAPPING_KNIFE = ITEMS.register("lacquer_tapping_knife",
            () -> new TreeTappingKnifeItem(new Item.Properties().durability(144),
                    "lacquer_tree_plantation", "raw_lacquer", null, 50, 100, 120000));
    public static final Map<String, RegistryObject<Item>> PRIMITIVE_INDUSTRY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.PRIMITIVE);
    public static final Map<String, RegistryObject<Item>> SORGHUM_BIOPLASTIC_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.SORGHUM_BIOPLASTIC);
    public static final Map<String, RegistryObject<Item>> RUBBER_TREE_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.RUBBER_TREE);
    public static final Map<String, RegistryObject<Item>> OIL_PALM_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.OIL_PALM);
    public static final Map<String, RegistryObject<Item>> PINE_TREE_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.PINE_TREE);
    public static final Map<String, RegistryObject<Item>> EUCALYPTUS_TREE_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.EUCALYPTUS_TREE);
    public static final Map<String, RegistryObject<Item>> EUCOMMIA_TREE_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.EUCOMMIA_TREE);
    public static final Map<String, RegistryObject<Item>> LACQUER_TREE_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.LACQUER_TREE);
    public static final Map<String, RegistryObject<Item>> CASTOR_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.CASTOR);
    public static final Map<String, RegistryObject<Item>> SISAL_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.SISAL);
    public static final Map<String, RegistryObject<Item>> JOJOBA_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.JOJOBA);
    public static final RegistryObject<Item> GEOLOGICAL_PROSPECTOR = ITEMS.register("geological_prospector",
            () -> new GeologicalProspectorItem(new Item.Properties().durability(256).rarity(Rarity.UNCOMMON)));
    public static final Map<String, RegistryObject<Item>> IRON_METALLURGY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.IRON_METALLURGY);
    public static final Map<String, RegistryObject<Item>> COPPER_METALLURGY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.COPPER_METALLURGY);
    public static final Map<String, RegistryObject<Item>> ALUMINUM_METALLURGY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.ALUMINUM_METALLURGY);
    public static final Map<String, RegistryObject<Item>> CHLOR_ALKALI_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.CHLOR_ALKALI);
    public static final Map<String, RegistryObject<Item>> ELECTROCHEMISTRY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.ELECTROCHEMISTRY);
    public static final Map<String, RegistryObject<Item>> NANOMATERIALS_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.NANOMATERIALS);
    public static final Map<String, RegistryObject<Item>> CRYOGENIC_ENGINEERING_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.CRYOGENIC_ENGINEERING);
    public static final Map<String, RegistryObject<Item>> OPTICS_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.OPTICS);
    public static final Map<String, RegistryObject<Item>> STANDARD_INDUSTRY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.STANDARD_INDUSTRY);
    public static final Map<String, RegistryObject<Item>> MICROWAVE_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.MICROWAVE);
    public static final Map<String, RegistryObject<Item>> QUANTUM_INDUSTRY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.QUANTUM_INDUSTRY);
    public static final Map<String, RegistryObject<Item>> NUCLEAR_FUEL_CYCLE_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.NUCLEAR_FUEL_CYCLE);
    public static final Map<String, RegistryObject<Item>> CERAMICS_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.CERAMICS);
    public static final Map<String, RegistryObject<Item>> TEXTILE_COMPOSITES_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.TEXTILE_COMPOSITES);
    public static final Map<String, RegistryObject<Item>> SURFACE_ENGINEERING_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.SURFACE_ENGINEERING);
    public static final Map<String, RegistryObject<Item>> POWDER_METALLURGY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.POWDER_METALLURGY);
    public static final Map<String, RegistryObject<Item>> PAPER_PACKAGING_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.PAPER_PACKAGING);
    public static final Map<String, RegistryObject<Item>> BIOCHEMISTRY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.BIOCHEMISTRY);
    public static final Map<String, RegistryObject<Item>> REFRIGERATION_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.REFRIGERATION);
    public static final Map<String, RegistryObject<Item>> INDUSTRIAL_GASES_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.INDUSTRIAL_GASES);
    public static final Map<String, RegistryObject<Item>> FUSION_FUEL_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.FUSION_FUEL);
    public static final Map<String, RegistryObject<Item>> HELIUM3_EXTRACTION_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.HELIUM3_EXTRACTION);
    public static final Map<String, RegistryObject<Item>> SUPERALLOY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.SUPERALLOYS);
    public static final Map<String, RegistryObject<Item>> INDUSTRIAL_WATER_TREATMENT_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT);
    public static final Map<String, RegistryObject<Item>> INDUSTRIAL_CATALYSIS_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.INDUSTRIAL_CATALYSIS);
    public static final Map<String, RegistryObject<Item>> PLASTIC_PROCESSING_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.PLASTIC_PROCESSING);
    public static final Map<String, RegistryObject<Item>> RUBBER_PROCESSING_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.RUBBER_PROCESSING);
    public static final Map<String, RegistryObject<Item>> COMPRESSED_AIR_SYSTEM_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.COMPRESSED_AIR_SYSTEM);
    public static final Map<String, RegistryObject<Item>> SILICON_INDUSTRY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.SILICON_INDUSTRY);
    public static final Map<String, RegistryObject<Item>> PRECIOUS_METAL_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.PRECIOUS_METAL);
    public static final Map<String, RegistryObject<Item>> NONFERROUS_METALLURGY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.NONFERROUS_METALLURGY);
    public static final Map<String, RegistryObject<Item>> REFRACTORY_METALLURGY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.REFRACTORY_METALLURGY);
    public static final Map<String, RegistryObject<Item>> RARE_EARTH_METALLURGY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.RARE_EARTH_METALLURGY);
    public static final Map<String, RegistryObject<Item>> DISPERSED_METAL_RECOVERY_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.DISPERSED_METAL_RECOVERY);
    public static final Map<String, RegistryObject<Item>> NONMETALLIC_MINERALS_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.NONMETALLIC_MINERALS);
    public static final Map<String, RegistryObject<Item>> PRECISION_MANUFACTURING_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.PRECISION_MANUFACTURING);
    public static final Map<String, RegistryObject<Item>> PETROLEUM_ITEMS =
            registerIndustrialProcessItems(IndustrialProcessModule.PETROLEUM);

    public static final Map<String, RegistryObject<Item>> RAW_ORES = registerNativeRawOres();
    public static final Map<String, RegistryObject<Item>> NATIVE_INGOTS = registerNativeIngots();
    public static final Map<String, Map<CircuitComponent, RegistryObject<Item>>> CIRCUIT_ITEMS = registerCircuitItems();
    public static final Map<String, Map<PowerLevel, RegistryObject<Item>>> POWER_CORE_ITEMS = registerPowerCoreItems();
    public static final Map<String, RegistryObject<Item>> TRANSMISSION_ITEMS = registerTransmissionItems();
    public static final Map<String, Map<CasingFunction, RegistryObject<Item>>> CASING_ITEMS = registerCasingItems();
    public static final Map<String, RegistryObject<Item>> STRUCTURE_FRAME_ITEMS = registerStructureFrameItems();
    public static final Map<MultiblockTier, Map<MultiblockPartType, RegistryObject<Item>>> MULTIBLOCK_PART_ITEMS =
            registerMultiblockPartItems();
    public static final Map<String, Map<CoilForm, RegistryObject<Item>>> COIL_ITEMS = registerCoilItems();
    public static final Map<Integer, Map<String, RegistryObject<Item>>> WINDING_ITEMS = registerWindingItems();
    public static final Map<String, RegistryObject<Item>> MAGNETIC_CORE_ITEMS = registerMagneticCoreItems();
    public static final Map<String, Map<FastenerType, RegistryObject<Item>>> FASTENER_ITEMS = registerFastenerItems();
    public static final Map<String, Map<PressureLevel, RegistryObject<Item>>> SEAL_ITEMS = registerSealItems();
    public static final Map<String, RegistryObject<Item>> CONNECTOR_ITEMS = registerConnectorItems();
    public static final Map<String, Map<AlloyComponent, RegistryObject<Item>>> MATERIAL_COMPONENT_ITEMS = registerMaterialComponentItems();
    public static final Map<String, RegistryObject<Item>> METAL_WIRE_ITEMS = registerMetalWireItems();
    public static final Map<String, RegistryObject<Item>> TECHNICAL_COMPONENT_ITEMS = registerTechnicalComponentItems();
    public static final Map<String, RegistryObject<Item>> EMPTY_FLUID_CONTAINER_ITEMS = registerEmptyFluidContainerItems();
    public static final Map<String, Map<String, RegistryObject<Item>>> FLUID_CONTAINER_ITEMS = registerFluidContainerItems();
    public static final Map<String, RegistryObject<Item>> FLUID_PIPE_ITEMS = registerFluidPipeItems();
    public static final Map<String, RegistryObject<Item>> FLUID_PUMP_ITEMS = registerFluidPumpItems();
    public static final Map<String, RegistryObject<Item>> HYDRAULIC_FITTING_ITEMS = registerHydraulicFittingItems();
    public static final Map<String, Map<ChemicalForm, RegistryObject<Item>>> CHEMICAL_INTERMEDIATE_ITEMS = registerChemicalIntermediateItems();
    public static final Map<String, RegistryObject<Item>> ENDGAME_TECH_ITEMS = registerEndgameTechItems();
    public static final Map<String, RegistryObject<Item>> SCIFI_MEGASTRUCTURE_ITEMS = registerSciFiMegastructureItems();
    public static final Map<String, RegistryObject<Item>> SCIFI_CONCEPT_MACHINE_ITEMS = registerSciFiConceptMachineItems();
    public static final Map<String, RegistryObject<Item>> COSMIC_MEGAMACHINE_ITEMS = registerCosmicMegamachineItems();
    public static final RegistryObject<Item> NIHILITY_HELMET = ITEMS.register("nihility_helmet",
            () -> new EndgameArmorItem(ArmorItem.Type.HELMET, endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_CHESTPLATE = ITEMS.register("nihility_chestplate",
            () -> new EndgameArmorItem(ArmorItem.Type.CHESTPLATE, endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_LEGGINGS = ITEMS.register("nihility_leggings",
            () -> new EndgameArmorItem(ArmorItem.Type.LEGGINGS, endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_BOOTS = ITEMS.register("nihility_boots",
            () -> new EndgameArmorItem(ArmorItem.Type.BOOTS, endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_SWORD = ITEMS.register("nihility_sword",
            () -> new EndgameSwordItem(endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_PICKAXE = ITEMS.register("nihility_pickaxe",
            () -> new EndgamePickaxeItem(endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_AXE = ITEMS.register("nihility_axe",
            () -> new EndgameAxeItem(endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_SHOVEL = ITEMS.register("nihility_shovel",
            () -> new EndgameShovelItem(endgameEquipmentProperties()));
    public static final RegistryObject<Item> NIHILITY_HOE = ITEMS.register("nihility_hoe",
            () -> new EndgameHoeItem(endgameEquipmentProperties()));
    public static final Map<String, RegistryObject<Item>> COMPUTE_PROCESSOR_ITEMS = registerComputeProcessorItems();
    public static final Map<String, RegistryObject<Item>> COMPUTE_STORAGE_ITEMS = registerComputeStorageItems();
    public static final RegistryObject<Item> CREATIVE_COMPUTE_PROCESSOR = ITEMS.register("creative_compute_processor",
            () -> new CreativeComputeProcessorItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> CREATIVE_COMPUTE_STORAGE = ITEMS.register("creative_compute_storage",
            () -> new CreativeComputeStorageItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> RESEARCH_PURGE_CHIP = ITEMS.register("research_purge_chip",
            () -> new ResearchPurgeChipItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> RESEARCH_SHARE_CHIP = ITEMS.register("research_share_chip",
            () -> new ResearchShareChipItem(new Item.Properties().stacksTo(16).fireResistant().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CREATIVE_RESEARCH_UNLOCKER = ITEMS.register("creative_research_unlocker",
            () -> new CreativeResearchUnlockerItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final Map<String, RegistryObject<Item>> RESEARCH_TERMINAL_UPGRADE_MODULES = registerResearchTerminalUpgradeModules();
    public static final RegistryObject<Item> KILO_VISION5 = ITEMS.register("kilo_vision5",
            () -> new KiloVision5Item(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
    public static final Map<Integer, RegistryObject<Item>> RESEARCH_DATA_ITEMS = registerResearchDataItems();
    public static final Map<Integer, RegistryObject<Item>> KNOWLEDGE_BOOK_FRAGMENT_ITEMS = registerKnowledgeBookFragmentItems();
    public static final Map<Integer, Map<Integer, RegistryObject<Item>>> KNOWLEDGE_BOOK_FRAGMENT_SERIES_ITEMS = registerKnowledgeBookFragmentSeriesItems();
    public static final RegistryObject<Item> BLANK_KNOWLEDGE_BOOK = ITEMS.register("blank_knowledge_book",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> KNOWLEDGE_BOOK = ITEMS.register("knowledge_book",
            () -> new KnowledgeBookItem(new Item.Properties().stacksTo(1)));
    public static final Map<String, Map<String, RegistryObject<Item>>> CONDUIT_ITEMS = registerConduitItems();
    public static final RegistryObject<Item> IDENTITY_CARD = ITEMS.register("identity_card",
            () -> new IdentityCardItem(new Item.Properties()));
    public static final RegistryObject<Item> PORTABLE_CHARGER = ITEMS.register("portable_charger",
            () -> new PortableChargerItem(new Item.Properties()));
    public static final RegistryObject<Item> QUANTUM_ENERGY_LINK = ITEMS.register("quantum_energy_link",
            () -> new QuantumEnergyLinkItem(new Item.Properties()));

    private static RegistryObject<Item> registerMaterial(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static Map<String, RegistryObject<Item>> registerExtendedAgricultureFusionItems() {
        Map<String, RegistryObject<Item>> items = new LinkedHashMap<>();
        for (FusionProductSpec spec : ExtendedAgricultureFusionCatalog.products()) {
            items.put(spec.id(), ITEMS.register(spec.id(),
                    () -> new Item(new Item.Properties().stacksTo(64)
                            .rarity(spec.stage() >= 27 ? Rarity.EPIC
                                    : spec.stage() >= 19 ? Rarity.RARE : Rarity.UNCOMMON))));
        }
        return Collections.unmodifiableMap(items);
    }

    private static Map<Integer, RegistryObject<Item>> registerArchaeologicalScanners() {
        Map<Integer, RegistryObject<Item>> scanners = new LinkedHashMap<>();
        for (int tier = 1; tier <= 5; tier++) {
            int scannerTier = tier;
            scanners.put(scannerTier, ITEMS.register("archaeological_scanner_tier_" + scannerTier,
                    () -> new ArchaeologicalScannerItem(scannerTier, new Item.Properties())));
        }
        return Collections.unmodifiableMap(scanners);
    }

    private static Map<String, RegistryObject<Item>> registerIndustrialProcessItems(IndustrialProcessModule module) {
        Map<String, RegistryObject<Item>> items = new LinkedHashMap<>();
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            if (material.module() == module) {
                items.put(material.id(), ITEMS.register(material.id(), () -> new Item(new Item.Properties())));
            }
        }
        return Collections.unmodifiableMap(items);
    }

    private static Item.Properties spaceSuitProperties() {
        return new Item.Properties().durability(600).rarity(Rarity.RARE);
    }

    private static Map<String, RegistryObject<Item>> registerMaintenanceWrenches() {
        Map<String, RegistryObject<Item>> wrenches = new LinkedHashMap<>();
        registerMaintenanceWrench(wrenches, "copper", 4, 12, 105, 192);
        registerMaintenanceWrench(wrenches, "steel", 9, 18, 120, 384);
        registerMaintenanceWrench(wrenches, "titanium", 17, 28, 145, 768);
        registerMaintenanceWrench(wrenches, "tungsten", 20, 36, 165, 1024);
        registerMaintenanceWrench(wrenches, "shadow_alloy", 25, 50, 210, 1536);
        registerMaintenanceWrench(wrenches, "quantum_alloy", 28, 65, 260, 2048);
        registerMaintenanceWrench(wrenches, "spacetime_alloy", 29, 80, 320, 3072);
        registerMaintenanceWrench(wrenches, "cosmic_alloy", 30, 95, 400, 4096);
        registerMaintenanceWrench(wrenches, "nihility_alloy", 30, 100, 500, 8192);
        return Collections.unmodifiableMap(wrenches);
    }

    private static Map<String, RegistryObject<Item>> registerGearGroupItems() {
        Map<String, RegistryObject<Item>> groups = new LinkedHashMap<>();
        for (GearGroupTier tier : GearGroupTier.TIERS) {
            groups.put(tier.id(), ITEMS.register(tier.itemName(),
                    () -> new GearGroupItem(new Item.Properties().durability(tier.durability()), tier)));
        }
        return Collections.unmodifiableMap(groups);
    }

    private static void registerMaintenanceWrench(Map<String, RegistryObject<Item>> wrenches, String materialId,
                                                  int stage, int repairPercent, int efficiency, int durability) {
        String itemName = materialId + "_wrench";
        wrenches.put(materialId, ITEMS.register(itemName,
                () -> new WrenchItem(new Item.Properties(), stage,
                        "tooltip.ultratech.wrench.material." + materialId,
                        repairPercent, efficiency, durability)));
    }

    private static Item.Properties endgameEquipmentProperties() {
        return new Item.Properties().fireResistant().rarity(Rarity.EPIC);
    }

    public static RegistryObject<Item> ironBolt() {
        Map<FastenerType, RegistryObject<Item>> ironFasteners = FASTENER_ITEMS.get("iron");
        if (ironFasteners == null) {
            throw new IllegalStateException("Iron fastener items are not registered yet");
        }
        return ironFasteners.get(FastenerType.TYPES.stream()
                .filter(type -> type.id().equals("bolt"))
                .findFirst()
                .orElse(FastenerType.TYPES.get(0)));
    }

    private static Map<String, RegistryObject<Item>> registerComputeProcessorItems() {
        Map<String, RegistryObject<Item>> processors = new LinkedHashMap<>();
        for (ComputeTier tier : ComputeTier.TIERS) {
            processors.put(tier.id(), ITEMS.register(tier.processorItemName(),
                    () -> new ComputeProcessorItem(new Item.Properties().durability(tier.maxComponentDurability()), tier)));
        }
        return Collections.unmodifiableMap(processors);
    }

    private static Map<String, RegistryObject<Item>> registerMetalWireItems() {
        Map<String, RegistryObject<Item>> wires = new LinkedHashMap<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            wires.put(metal.id(), switch (metal.id()) {
                case "copper" -> COPPER_WIRE;
                case "gold" -> GOLD_WIRE;
                case "gallium" -> GALLIUM_WIRE;
                default -> registerMaterial(metal.id() + "_wire");
            });
        }
        for (AlloyMaterial alloy : AlloyMaterial.ALLOYS) {
            wires.put(alloy.id(), registerMaterial(alloy.id() + "_wire"));
        }
        return Collections.unmodifiableMap(wires);
    }

    public static ItemLike wire(String materialId) {
        RegistryObject<Item> wire = METAL_WIRE_ITEMS.get(materialId);
        if (wire == null) {
            throw new IllegalArgumentException("Unknown UltraTech metal wire material: " + materialId);
        }
        return wire.get();
    }

    private static Map<String, RegistryObject<Item>> registerComputeStorageItems() {
        Map<String, RegistryObject<Item>> storage = new LinkedHashMap<>();
        for (ComputeTier tier : ComputeTier.TIERS) {
            storage.put(tier.id(), ITEMS.register(tier.storageItemName(),
                    () -> new ComputeStorageItem(new Item.Properties().durability(tier.maxComponentDurability() * 2), tier)));
        }
        return Collections.unmodifiableMap(storage);
    }

    private static Map<String, RegistryObject<Item>> registerResearchTerminalUpgradeModules() {
        Map<String, RegistryObject<Item>> modules = new LinkedHashMap<>();
        for (int index = 1; index < ComputeTier.TIERS.size(); index++) {
            ComputeTier tier = ComputeTier.TIERS.get(index);
            modules.put(tier.id(), ITEMS.register(tier.id() + "_research_terminal_upgrade_module",
                    () -> new ResearchTerminalUpgradeModuleItem(new Item.Properties().stacksTo(1).fireResistant().rarity(tier.stage() >= 25 ? Rarity.EPIC : Rarity.RARE), tier)));
        }
        return Collections.unmodifiableMap(modules);
    }

    private static Map<String, Map<String, RegistryObject<Item>>> registerConduitItems() {
        Map<String, Map<String, RegistryObject<Item>>> conduits = new LinkedHashMap<>();
        for (ConduitTier tier : ConduitTier.TIERS) {
            Map<String, RegistryObject<Item>> tierItems = new LinkedHashMap<>();
            for (ConduitKind kind : ConduitKind.values()) {
                if (!kind.isAvailableFor(tier)) {
                    continue;
                }
                tierItems.put(kind.id(), ITEMS.register(kind.itemName(tier),
                        () -> new ConduitItem(new Item.Properties(), kind, tier)));
            }
            conduits.put(tier.id(), Collections.unmodifiableMap(tierItems));
        }
        return Collections.unmodifiableMap(conduits);
    }

    private static Map<Integer, RegistryObject<Item>> registerResearchDataItems() {
        Map<Integer, RegistryObject<Item>> data = new LinkedHashMap<>();
        for (TechTreeStage stage : TechTreeStage.STAGES) {
            data.put(stage.stage(), ITEMS.register(stage.dataItemName(),
                    () -> new ResearchDataItem(new Item.Properties(), stage)));
        }
        return Collections.unmodifiableMap(data);
    }

    private static Map<Integer, RegistryObject<Item>> registerKnowledgeBookFragmentItems() {
        Map<Integer, RegistryObject<Item>> fragments = new LinkedHashMap<>();
        for (int stage = 1; stage <= 4; stage++) {
            final int targetStage = stage;
            fragments.put(targetStage, ITEMS.register("knowledge_book_fragment_stage_" + targetStage,
                    () -> new KnowledgeBookFragmentItem(new Item.Properties(), targetStage, 1)));
        }
        return Collections.unmodifiableMap(fragments);
    }

    private static Map<String, RegistryObject<Item>> registerPlanetaryMineralSamples() {
        Map<String, RegistryObject<Item>> samples = new LinkedHashMap<>();
        for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
            samples.put(planet.id(), ITEMS.register(planet.sampleItemName(),
                    () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON))));
        }
        return Collections.unmodifiableMap(samples);
    }

    private static Map<Integer, Map<ArmorItem.Type, RegistryObject<Item>>> registerSpaceSuitItems() {
        Map<Integer, Map<ArmorItem.Type, RegistryObject<Item>>> suits = new LinkedHashMap<>();
        for (SpaceSuitTier tier : SpaceSuitTier.TIERS) {
            Map<ArmorItem.Type, RegistryObject<Item>> parts = new LinkedHashMap<>();
            parts.put(ArmorItem.Type.HELMET, tier.level() == 1 ? SPACE_HELMET : tier.level() == 5 ? TIER5_INSULATED_SPACE_HELMET
                    : registerSpaceSuitPart(tier, ArmorItem.Type.HELMET, "helmet"));
            parts.put(ArmorItem.Type.CHESTPLATE, tier.level() == 1 ? SPACE_CHESTPLATE : tier.level() == 5 ? TIER5_INSULATED_SPACE_CHESTPLATE
                    : registerSpaceSuitPart(tier, ArmorItem.Type.CHESTPLATE, "chestplate"));
            parts.put(ArmorItem.Type.LEGGINGS, tier.level() == 1 ? SPACE_LEGGINGS : tier.level() == 5 ? TIER5_INSULATED_SPACE_LEGGINGS
                    : registerSpaceSuitPart(tier, ArmorItem.Type.LEGGINGS, "leggings"));
            parts.put(ArmorItem.Type.BOOTS, tier.level() == 1 ? SPACE_BOOTS : tier.level() == 5 ? TIER5_INSULATED_SPACE_BOOTS
                    : registerSpaceSuitPart(tier, ArmorItem.Type.BOOTS, "boots"));
            suits.put(tier.level(), Collections.unmodifiableMap(parts));
        }
        return Collections.unmodifiableMap(suits);
    }

    private static RegistryObject<Item> registerSpaceSuitPart(SpaceSuitTier tier, ArmorItem.Type type, String part) {
        ArmorMaterials material = tier.level() >= 5 ? ArmorMaterials.NETHERITE : tier.level() >= 3 ? ArmorMaterials.DIAMOND : ArmorMaterials.IRON;
        Item.Properties properties = spaceSuitProperties().rarity(tier.level() >= 5 ? Rarity.EPIC : Rarity.RARE);
        if (tier.level() >= 5) {
            properties = properties.fireResistant();
        }
        Item.Properties finalProperties = properties;
        return ITEMS.register(tier.itemName(part), () -> new SpaceSuitArmorItem(material, type, finalProperties, tier));
    }

    private static Map<Integer, RegistryObject<Item>> registerPlanetaryProbeItems() {
        Map<Integer, RegistryObject<Item>> probes = new LinkedHashMap<>();
        for (ProbeTier tier : ProbeTier.TIERS) {
            probes.put(tier.level(), tier.level() == 1 ? PLANETARY_PROBE
                    : ITEMS.register(tier.itemName(), () -> new PlanetaryProbeItem(new Item.Properties().stacksTo(1).rarity(tier.level() >= 6 ? Rarity.EPIC : Rarity.RARE), tier)));
        }
        return Collections.unmodifiableMap(probes);
    }

    private static Map<Integer, RegistryObject<Item>> registerRelaySignalStationItems() {
        Map<Integer, RegistryObject<Item>> relays = new LinkedHashMap<>();
        for (RelayStationTier tier : RelayStationTier.TIERS) {
            relays.put(tier.level(), tier.level() == 1 ? RELAY_SIGNAL_STATION
                    : ITEMS.register(tier.itemName(), () -> new RelaySignalStationItem(new Item.Properties().stacksTo(4).rarity(tier.level() >= 6 ? Rarity.EPIC : Rarity.RARE), tier)));
        }
        return Collections.unmodifiableMap(relays);
    }

    private static Map<String, RegistryObject<Item>> registerMiningRobotItems() {
        Map<String, RegistryObject<Item>> robots = new LinkedHashMap<>();
        for (MiningRobotKind kind : MiningRobotKind.values()) {
            for (int tier = 1; tier <= 7; tier++) {
                final MiningRobotKind robotKind = kind;
                final int robotTier = tier;
                robots.put(robotKind.id() + "_" + robotTier, ITEMS.register(robotKind.itemName(robotTier),
                        () -> new MiningRobotItem(new Item.Properties().stacksTo(16).rarity(robotTier >= 6 ? Rarity.EPIC : Rarity.RARE), robotKind, robotTier)));
            }
        }
        return Collections.unmodifiableMap(robots);
    }

    private static Map<Integer, RegistryObject<Item>> registerAssemblyRobotClusterItems() {
        Map<Integer, RegistryObject<Item>> clusters = new LinkedHashMap<>();
        for (int tier = 1; tier <= 7; tier++) {
            final int clusterTier = tier;
            clusters.put(clusterTier, ITEMS.register(AssemblyRobotClusterItem.itemName(clusterTier),
                    () -> new AssemblyRobotClusterItem(new Item.Properties().stacksTo(8).rarity(clusterTier >= 6 ? Rarity.EPIC : Rarity.RARE), clusterTier)));
        }
        return Collections.unmodifiableMap(clusters);
    }

    private static Map<String, RegistryObject<Item>> registerSpaceComputeAssemblyComponentItems() {
        Map<String, RegistryObject<Item>> components = new LinkedHashMap<>();
        for (SpaceComputeAssemblyComponent component : SpaceComputeAssemblyComponent.COMPONENTS) {
            components.put(component.id(), ITEMS.register(component.id(),
                    () -> new SpaceComputeAssemblyComponentItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON), component)));
        }
        return Collections.unmodifiableMap(components);
    }

    private static Map<Integer, RegistryObject<Item>> registerSpaceComputeStationAssemblyPackages() {
        Map<Integer, RegistryObject<Item>> packages = new LinkedHashMap<>();
        for (int tier = 1; tier <= 7; tier++) {
            final int packageTier = tier;
            packages.put(packageTier, ITEMS.register(SpaceComputeStationAssemblyPackageItem.itemName(packageTier),
                    () -> new SpaceComputeStationAssemblyPackageItem(new Item.Properties().stacksTo(1).rarity(packageTier >= 6 ? Rarity.EPIC : Rarity.RARE), packageTier)));
        }
        return Collections.unmodifiableMap(packages);
    }

    private static Map<Integer, Map<Integer, RegistryObject<Item>>> registerKnowledgeBookFragmentSeriesItems() {
        Map<Integer, Map<Integer, RegistryObject<Item>>> series = new LinkedHashMap<>();
        for (int stage = 1; stage <= 4; stage++) {
            Map<Integer, RegistryObject<Item>> pieces = new LinkedHashMap<>();
            pieces.put(1, KNOWLEDGE_BOOK_FRAGMENT_ITEMS.get(stage));
            for (int piece = 2; piece <= 8; piece++) {
                final int targetStage = stage;
                final int targetPiece = piece;
                pieces.put(targetPiece, ITEMS.register("knowledge_book_fragment_stage_" + targetStage + "_piece_" + targetPiece,
                        () -> new KnowledgeBookFragmentItem(new Item.Properties(), targetStage, targetPiece)));
            }
            series.put(stage, Collections.unmodifiableMap(pieces));
        }
        return Collections.unmodifiableMap(series);
    }

    public static RegistryObject<Item> knowledgeBookFragment(int stage, int piece) {
        return KNOWLEDGE_BOOK_FRAGMENT_SERIES_ITEMS.get(Math.max(1, Math.min(4, stage))).get(Math.max(1, Math.min(8, piece)));
    }

    private static Map<String, Map<CircuitComponent, RegistryObject<Item>>> registerCircuitItems() {
        Map<String, Map<CircuitComponent, RegistryObject<Item>>> circuits = new LinkedHashMap<>();
        for (CircuitTier tier : CircuitTier.TIERS) {
            Map<CircuitComponent, RegistryObject<Item>> tierItems = new LinkedHashMap<>();
            for (CircuitComponent component : CircuitComponent.values()) {
                tierItems.put(component, ITEMS.register(component.itemName(tier),
                        () -> new CircuitTooltipItem(new Item.Properties(), tier, component)));
            }
            circuits.put(tier.id(), Collections.unmodifiableMap(tierItems));
        }
        return Collections.unmodifiableMap(circuits);
    }

    private static Map<String, Map<PowerLevel, RegistryObject<Item>>> registerPowerCoreItems() {
        Map<String, Map<PowerLevel, RegistryObject<Item>>> powerCores = new LinkedHashMap<>();
        for (PowerCoreType type : PowerCoreType.TYPES) {
            Map<PowerLevel, RegistryObject<Item>> levelItems = new LinkedHashMap<>();
            for (PowerLevel level : PowerLevel.values()) {
                levelItems.put(level, ITEMS.register(type.itemName(level),
                        () -> new PowerCoreTooltipItem(new Item.Properties(), type, level)));
            }
            powerCores.put(type.id(), Collections.unmodifiableMap(levelItems));
        }
        return Collections.unmodifiableMap(powerCores);
    }

    private static Map<String, RegistryObject<Item>> registerTransmissionItems() {
        Map<String, RegistryObject<Item>> transmissions = new LinkedHashMap<>();
        for (TransmissionComponent component : TransmissionComponent.COMPONENTS) {
            transmissions.put(component.id(), ITEMS.register(component.id(),
                    () -> new TransmissionTooltipItem(new Item.Properties(), component)));
        }
        return Collections.unmodifiableMap(transmissions);
    }

    private static Map<String, Map<CasingFunction, RegistryObject<Item>>> registerCasingItems() {
        Map<String, Map<CasingFunction, RegistryObject<Item>>> casings = new LinkedHashMap<>();
        for (CasingMaterial material : CasingMaterial.MATERIALS) {
            Map<CasingFunction, RegistryObject<Item>> materialCasings = new LinkedHashMap<>();
            for (CasingFunction function : CasingFunction.values()) {
                materialCasings.put(function, ITEMS.register(function.itemName(material),
                        () -> new CasingTooltipItem(new Item.Properties(), material, function)));
            }
            casings.put(material.id(), Collections.unmodifiableMap(materialCasings));
        }
        return Collections.unmodifiableMap(casings);
    }

    private static Map<String, RegistryObject<Item>> registerStructureFrameItems() {
        Map<String, RegistryObject<Item>> frames = new LinkedHashMap<>();
        for (StructureFrameTier tier : StructureFrameTier.TIERS) {
            frames.put(tier.id(), ITEMS.register(tier.itemName(),
                    () -> new StructureFrameTooltipItem(new Item.Properties(), tier)));
        }
        return Collections.unmodifiableMap(frames);
    }

    public static RegistryObject<Item> multiblockPart(MultiblockTier tier, MultiblockPartType partType) {
        Map<MultiblockPartType, RegistryObject<Item>> tierParts = MULTIBLOCK_PART_ITEMS.get(tier);
        if (tierParts == null || !tierParts.containsKey(partType)) {
            throw new IllegalArgumentException("No " + partType.id() + " registered for " + tier.id());
        }
        return tierParts.get(partType);
    }

    private static Map<MultiblockTier, Map<MultiblockPartType, RegistryObject<Item>>> registerMultiblockPartItems() {
        Map<MultiblockTier, Map<MultiblockPartType, RegistryObject<Item>>> tiers = new java.util.EnumMap<>(MultiblockTier.class);
        for (MultiblockTier tier : MultiblockTier.values()) {
            Map<MultiblockPartType, RegistryObject<Item>> parts = new java.util.EnumMap<>(MultiblockPartType.class);
            for (MultiblockPartType partType : MultiblockPartType.values()) {
                parts.put(partType, ITEMS.register(tier.partItemName(partType), () -> new Item(new Item.Properties())));
            }
            tiers.put(tier, Collections.unmodifiableMap(parts));
        }
        return Collections.unmodifiableMap(tiers);
    }

    private static Map<String, Map<CoilForm, RegistryObject<Item>>> registerCoilItems() {
        Map<String, Map<CoilForm, RegistryObject<Item>>> coils = new LinkedHashMap<>();
        for (CoilMaterial material : CoilMaterial.MATERIALS) {
            Map<CoilForm, RegistryObject<Item>> formItems = new LinkedHashMap<>();
            for (CoilForm form : CoilForm.FORMS) {
                formItems.put(form, ITEMS.register(material.itemName(form),
                        () -> new CoilTooltipItem(new Item.Properties(), material, form)));
            }
            coils.put(material.id(), Collections.unmodifiableMap(formItems));
        }
        return Collections.unmodifiableMap(coils);
    }

    private static Map<Integer, Map<String, RegistryObject<Item>>> registerWindingItems() {
        Map<Integer, Map<String, RegistryObject<Item>>> windings = new LinkedHashMap<>();
        for (int layer = WindingInsulation.MIN_LAYERS; layer <= WindingInsulation.MAX_LAYERS; layer++) {
            Map<String, RegistryObject<Item>> insulationItems = new LinkedHashMap<>();
            final int layers = layer;
            for (WindingInsulation insulation : WindingInsulation.INSULATIONS) {
                insulationItems.put(insulation.id(), ITEMS.register(insulation.itemName(layers),
                        () -> new WindingTooltipItem(new Item.Properties(), layers, insulation)));
            }
            windings.put(layer, Collections.unmodifiableMap(insulationItems));
        }
        return Collections.unmodifiableMap(windings);
    }

    private static Map<String, RegistryObject<Item>> registerMagneticCoreItems() {
        Map<String, RegistryObject<Item>> cores = new LinkedHashMap<>();
        for (MagneticCoreMaterial material : MagneticCoreMaterial.MATERIALS) {
            cores.put(material.id(), ITEMS.register(material.itemName(),
                    () -> new MagneticCoreTooltipItem(new Item.Properties(), material)));
        }
        return Collections.unmodifiableMap(cores);
    }

    private static Map<String, Map<FastenerType, RegistryObject<Item>>> registerFastenerItems() {
        Map<String, Map<FastenerType, RegistryObject<Item>>> fasteners = new LinkedHashMap<>();
        for (FastenerMaterial material : FastenerMaterial.MATERIALS) {
            Map<FastenerType, RegistryObject<Item>> typeItems = new LinkedHashMap<>();
            for (FastenerType type : FastenerType.TYPES) {
                typeItems.put(type, ITEMS.register(material.itemName(type),
                        () -> new FastenerTooltipItem(new Item.Properties(), material, type)));
            }
            fasteners.put(material.id(), Collections.unmodifiableMap(typeItems));
        }
        return Collections.unmodifiableMap(fasteners);
    }

    private static Map<String, Map<PressureLevel, RegistryObject<Item>>> registerSealItems() {
        Map<String, Map<PressureLevel, RegistryObject<Item>>> seals = new LinkedHashMap<>();
        for (SealMaterial material : SealMaterial.MATERIALS) {
            Map<PressureLevel, RegistryObject<Item>> pressureItems = new LinkedHashMap<>();
            for (PressureLevel pressureLevel : PressureLevel.LEVELS) {
                pressureItems.put(pressureLevel, ITEMS.register(material.itemName(pressureLevel),
                        () -> new SealTooltipItem(new Item.Properties(), material, pressureLevel)));
            }
            seals.put(material.id(), Collections.unmodifiableMap(pressureItems));
        }
        return Collections.unmodifiableMap(seals);
    }

    private static Map<String, RegistryObject<Item>> registerConnectorItems() {
        Map<String, RegistryObject<Item>> connectors = new LinkedHashMap<>();
        for (ConnectorVariant variant : ConnectorVariant.VARIANTS) {
            connectors.put(variant.itemName(), ITEMS.register(variant.itemName(),
                    () -> new ConnectorTooltipItem(new Item.Properties(), variant)));
        }
        return Collections.unmodifiableMap(connectors);
    }

    private static Map<String, RegistryObject<Item>> registerTechnicalComponentItems() {
        Map<String, RegistryObject<Item>> components = new LinkedHashMap<>();
        for (TechnicalComponent component : TechnicalComponent.COMPONENTS) {
            components.put(component.id(), ITEMS.register(component.id(),
                    () -> new TechnicalComponentTooltipItem(new Item.Properties(), component)));
        }
        return Collections.unmodifiableMap(components);
    }

    private static Map<String, Map<String, RegistryObject<Item>>> registerFluidContainerItems() {
        Map<String, Map<String, RegistryObject<Item>>> containers = new LinkedHashMap<>();
        for (FluidContainerMaterial material : FluidContainerMaterial.MATERIALS) {
            Map<String, RegistryObject<Item>> materialContainers = new LinkedHashMap<>();
            for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
                materialContainers.put(fluid.id(), ITEMS.register(material.itemName(fluid),
                        () -> new FluidContainerTooltipItem(new Item.Properties().stacksTo(1), fluid, material)));
            }
            containers.put(material.id(), Collections.unmodifiableMap(materialContainers));
        }
        return Collections.unmodifiableMap(containers);
    }

    private static Map<String, RegistryObject<Item>> registerEmptyFluidContainerItems() {
        Map<String, RegistryObject<Item>> containers = new LinkedHashMap<>();
        for (FluidContainerMaterial material : FluidContainerMaterial.MATERIALS) {
            containers.put(material.id(), ITEMS.register(material.emptyItemName(),
                    () -> new EmptyFluidContainerItem(new Item.Properties().stacksTo(16), material)));
        }
        return Collections.unmodifiableMap(containers);
    }

    private static Map<String, RegistryObject<Item>> registerFluidPipeItems() {
        Map<String, RegistryObject<Item>> pipes = new LinkedHashMap<>();
        for (FluidPipeMaterial material : FluidPipeMaterial.MATERIALS) {
            pipes.put(material.id(), ITEMS.register(material.itemName(),
                    () -> new FluidPipeTooltipItem(new Item.Properties(), material)));
        }
        return Collections.unmodifiableMap(pipes);
    }

    private static Map<String, RegistryObject<Item>> registerFluidPumpItems() {
        Map<String, RegistryObject<Item>> pumps = new LinkedHashMap<>();
        for (FluidPumpTier tier : FluidPumpTier.TIERS) {
            pumps.put(tier.id(), ITEMS.register(tier.itemName(),
                    () -> new FluidPumpTooltipItem(new Item.Properties(), tier)));
        }
        return Collections.unmodifiableMap(pumps);
    }

    private static Map<String, RegistryObject<Item>> registerHydraulicFittingItems() {
        Map<String, RegistryObject<Item>> fittings = new LinkedHashMap<>();
        for (HydraulicFitting fitting : HydraulicFitting.FITTINGS) {
            fittings.put(fitting.id(), ITEMS.register(fitting.id(), () -> new Item(new Item.Properties())));
        }
        return Collections.unmodifiableMap(fittings);
    }

    private static Map<String, Map<ChemicalForm, RegistryObject<Item>>> registerChemicalIntermediateItems() {
        Map<String, Map<ChemicalForm, RegistryObject<Item>>> chemicals = new LinkedHashMap<>();
        for (ChemicalIntermediate chemical : ChemicalIntermediate.CHEMICALS) {
            Map<ChemicalForm, RegistryObject<Item>> formItems = new LinkedHashMap<>();
            for (ChemicalForm form : ChemicalForm.values()) {
                formItems.put(form, ITEMS.register(form.itemName(chemical),
                        () -> new ChemicalIntermediateItem(new Item.Properties(), chemical, form)));
            }
            chemicals.put(chemical.id(), Collections.unmodifiableMap(formItems));
        }
        return Collections.unmodifiableMap(chemicals);
    }


    private static Map<String, RegistryObject<Item>> registerEndgameTechItems() {
        Map<String, RegistryObject<Item>> endgameItems = new LinkedHashMap<>();
        for (EndgameTechMaterial material : EndgameTechMaterial.MATERIALS) {
            endgameItems.put(material.id(), ITEMS.register(material.id(),
                    () -> new EndgameTechMaterialItem(new Item.Properties().fireResistant(), material)));
        }
        return Collections.unmodifiableMap(endgameItems);
    }

    private static Map<String, RegistryObject<Item>> registerSciFiMegastructureItems() {
        Map<String, RegistryObject<Item>> items = new LinkedHashMap<>();
        String[] ids = {
                "compressed_iron_block",
                "compressed_alloy_block",
                "quantum_densified_matter",
                "strange_matter_precursor",
                "spacetime_anchor",
                "rift_stabilization_crystal",
                "spatial_distortion_lens",
                "reconstructed_matter",
                "waste_particle",
                "dimensional_crystal",
                "higher_dimensional_particle",
                "stargate_coordinate_data",
                "graviton_beam",
                "gravity_direction_matrix",
                "heavy_element_nucleus",
                "casimir_crystal",
                "time_crystal_ingot",
                "time_shift_field",
                "strange_matter_droplet",
                "anomalous_particle",
                "micro_singularity_core",
                "vacuum_shard",
                "cosmic_string_fragment",
                "magnetic_monopole",
                "ultimate_topological_composite",
                "causal_loop",
                "folded_membrane_fragment",
                "pure_state_matter",
                "parallel_universe_data",
                "closed_loop_space_node",
                "space_topology_crystal",
                "negative_mass_particle"
        };
        for (String id : ids) {
            items.put(id, ITEMS.register(id, () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC))));
        }
        return Collections.unmodifiableMap(items);
    }

    private static Map<String, RegistryObject<Item>> registerSciFiConceptMachineItems() {
        Map<String, RegistryObject<Item>> items = new LinkedHashMap<>();
        String[] ids = {
                "bose_einstein_condensate",
                "high_purity_single_crystal",
                "time_displaced_material",
                "shadow_matter_ingot",
                "bosonized_material",
                "magnetic_confinement_bottle",
                "superconducting_magnet",
                "superconducting_cable"
        };
        for (String id : ids) {
            items.put(id, ITEMS.register(id, () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC))));
        }
        return Collections.unmodifiableMap(items);
    }

    private static Map<String, RegistryObject<Item>> registerCosmicMegamachineItems() {
        Map<String, RegistryObject<Item>> items = new LinkedHashMap<>();
        String[] ids = {
                "entanglement_link",
                "timelike_particle",
                "cosmic_string_wire",
                "black_hole_matter",
                "dimensional_stripping",
                "dimensional_fragment",
                "temporal_completion_capsule",
                "stable_wormhole",
                "warp_drive_core",
                "dimension_barrier_projector",
                "universe_reset_device"
        };
        for (String id : ids) {
            items.put(id, ITEMS.register(id, () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC))));
        }
        return Collections.unmodifiableMap(items);
    }

    private static Map<String, Map<AlloyComponent, RegistryObject<Item>>> registerMaterialComponentItems() {
        Map<String, Map<AlloyComponent, RegistryObject<Item>>> materials = new LinkedHashMap<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            materials.put(metal.id(), registerComponentSet(metal.id(), metal.zhName(), "1-8", metal.hardness(), nativeConductivity(metal.id())));
        }
        for (AlloyMaterial alloy : AlloyMaterial.ALLOYS) {
            materials.put(alloy.id(), registerComponentSet(alloy.id(), alloy.zhName(), alloy.stageRange(), alloy.hardness(), alloy.conductivity()));
        }
        return Collections.unmodifiableMap(materials);
    }

    private static Map<AlloyComponent, RegistryObject<Item>> registerComponentSet(String id, String zhName, String stageRange,
                                                                                  float hardness, int conductivity) {
        Map<AlloyComponent, RegistryObject<Item>> components = new LinkedHashMap<>();
        for (AlloyComponent component : AlloyComponent.values()) {
            if (component == AlloyComponent.BLOCK) {
                continue;
            }
            RegistryObject<Item> existing = existingComponent(id, component);
            if (existing != null) {
                components.put(component, existing);
            } else {
                components.put(component, ITEMS.register(component.itemName(id),
                        () -> new MaterialComponentTooltipItem(new Item.Properties(), zhName, component, stageRange, hardness, conductivity)));
            }
        }
        return Collections.unmodifiableMap(components);
    }

    private static RegistryObject<Item> existingComponent(String id, AlloyComponent component) {
        if (component == AlloyComponent.INGOT) {
            return switch (id) {
                case "tin" -> TIN_INGOT;
                case "lead" -> LEAD_INGOT;
                case "silver" -> SILVER_INGOT;
                case "nickel" -> NICKEL_INGOT;
                case "steel" -> STEEL_INGOT;
                case "bronze" -> BRONZE_INGOT;
                case "uranium" -> URANIUM_INGOT;
                default -> NATIVE_INGOTS.get(id);
            };
        }
        if (component == AlloyComponent.PLATE) {
            return switch (id) {
                case "copper" -> COPPER_PLATE;
                case "iron" -> IRON_PLATE;
                case "steel" -> STEEL_PLATE;
                case "gallium" -> GALLIUM_PLATE;
                default -> null;
            };
        }
        if (component == AlloyComponent.ROD) {
            return switch (id) {
                case "steel" -> STEEL_ROD;
                case "gallium" -> GALLIUM_ROD;
                default -> null;
            };
        }
        if (component == AlloyComponent.SCREW) {
            Map<FastenerType, RegistryObject<Item>> fasteners = FASTENER_ITEMS.get(id);
            if (fasteners != null) {
                return fasteners.get(FastenerType.TYPES.stream().filter(type -> type.id().equals("screw")).findFirst().orElse(FastenerType.TYPES.get(0)));
            }
        }
        if (component == AlloyComponent.CASING) {
            Map<CasingFunction, RegistryObject<Item>> casings = CASING_ITEMS.get(id);
            if (casings != null) {
                return casings.get(CasingFunction.NORMAL);
            }
        }
        return null;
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

    private static Map<String, RegistryObject<Item>> registerNativeRawOres() {
        Map<String, RegistryObject<Item>> rawOres = new LinkedHashMap<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            rawOres.put(metal.id(), switch (metal.id()) {
                case "tin" -> RAW_TIN;
                case "lead" -> RAW_LEAD;
                case "silver" -> RAW_SILVER;
                case "nickel" -> RAW_NICKEL;
                case "uranium" -> RAW_URANIUM;
                default -> registerMaterial("raw_" + metal.id());
            });
        }
        return Collections.unmodifiableMap(rawOres);
    }

    private static Map<String, RegistryObject<Item>> registerNativeIngots() {
        Map<String, RegistryObject<Item>> ingots = new LinkedHashMap<>();
        for (NativeMetal metal : NativeMetal.METALS) {
            if (!metal.usesVanillaIngot()) {
                ingots.put(metal.id(), switch (metal.id()) {
                    case "tin" -> TIN_INGOT;
                    case "lead" -> LEAD_INGOT;
                    case "silver" -> SILVER_INGOT;
                    case "nickel" -> NICKEL_INGOT;
                    case "uranium" -> URANIUM_INGOT;
                    default -> registerMaterial(metal.id() + "_ingot");
                });
            }
        }
        return Collections.unmodifiableMap(ingots);
    }

    public static ItemLike getRawOre(String metal) {
        RegistryObject<Item> item = RAW_ORES.get(metal);
        if (item == null) {
            throw new IllegalArgumentException("Unknown native metal raw ore: " + metal);
        }
        return item.get();
    }

    public static ItemLike getIngotItemLike(String metal) {
        return switch (metal) {
            case "copper" -> Items.COPPER_INGOT;
            case "iron" -> Items.IRON_INGOT;
            case "gold" -> Items.GOLD_INGOT;
            default -> {
                RegistryObject<Item> item = NATIVE_INGOTS.get(metal);
                if (item == null) {
                    throw new IllegalArgumentException("Unknown native metal ingot: " + metal);
                }
                yield item.get();
            }
        };
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
