package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.AlloyMaterial;
import com.halfsword.ultratech.content.CasingFunction;
import com.halfsword.ultratech.content.CasingMaterial;
import com.halfsword.ultratech.content.CircuitComponent;
import com.halfsword.ultratech.content.CircuitTier;
import com.halfsword.ultratech.content.ChemicalForm;
import com.halfsword.ultratech.content.WindingInsulation;
import com.halfsword.ultratech.content.MagneticCoreMaterial;
import com.halfsword.ultratech.content.CoilMaterial;
import com.halfsword.ultratech.content.SealMaterial;
import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.FastenerType;
import com.halfsword.ultratech.content.FastenerMaterial;
import com.halfsword.ultratech.content.ConnectorVariant;
import com.halfsword.ultratech.content.ConnectorFamily;
import com.halfsword.ultratech.content.CoilForm;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.content.HydraulicDeviceSpec;
import com.halfsword.ultratech.content.HydraulicPipeSpec;
import com.halfsword.ultratech.content.HydraulicFitting;
import com.halfsword.ultratech.content.PneumaticPipeSpec;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.content.GearGroupTier;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.PowerCoreType;
import com.halfsword.ultratech.content.SpaceComputeAssemblyComponent;
import com.halfsword.ultratech.content.PowerLevel;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.StageBalanceProfile;
import com.halfsword.ultratech.content.StructureFrameTier;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockPartType;
import com.halfsword.ultratech.multiblock.PlantMultiblockKind;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import com.halfsword.ultratech.superconducting.SuperconductingLinkKind;
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
import com.halfsword.ultratech.scifi.ConceptMachineKind;
import com.halfsword.ultratech.scifi.CosmicMegamachineKind;
import com.halfsword.ultratech.content.TechTreeStage;
import com.halfsword.ultratech.content.TechnicalComponent;
import com.halfsword.ultratech.recipe.BasicCrusherRecipe;
import com.halfsword.ultratech.recipe.SpaceComputeStationAssemblyRecipe;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import com.halfsword.ultratech.registry.ModBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Consumer;

@SuppressWarnings({"deprecation", "removal"})

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
        easterEggRecipes(consumer);
        stageOneRecipes(consumer);
        stageTwoRecipes(consumer);
        stageFourRecipes(consumer);
        stageFiveRecipes(consumer);
        stageSixRecipes(consumer);
        fluidTankRecipes(consumer);
        maintenanceWrenchRecipes(consumer);
        industrialSteelRecipes(consumer);
        multiblockRecipes(consumer);
        industrialCropRecipes(consumer);
        industrialProcessMachineCraftingRecipes(consumer);
        electrochemistryBootstrapRecipes(consumer);
        nanoCryogenicBootstrapRecipes(consumer);
        opticsBootstrapRecipes(consumer);
        standardMicrowaveQuantumBootstrapRecipes(consumer);
        precisionManufacturingBootstrapRecipes(consumer);
        infrastructureBootstrapRecipes(consumer);
        materialProcessingBootstrapRecipes(consumer);
        industrialProcessProcessingRecipes(consumer);
        electrochemistryProcessingRecipes(consumer);
        nanoCryogenicProcessingRecipes(consumer);
        opticsProcessingRecipes(consumer);
        standardMicrowaveQuantumProcessingRecipes(consumer);
        midgameIndustryProcessingRecipes(consumer);
        infrastructureIndustryProcessingRecipes(consumer);
        materialProcessingRecipes(consumer);
        nativeMetalRecipes(consumer);
        circuitRecipes(consumer);
        powerCoreRecipes(consumer);
        galliumMaterialRecipes(consumer);
        casingRecipes(consumer);
        electromagneticRecipes(consumer);
        mechanicalPartRecipes(consumer);
        materialComponentRecipes(consumer);
        metalWireRecipes(consumer);
        conduitItemRecipes(consumer);
        fluidDynamicsRecipes(consumer);
        technicalComponentRecipes(consumer);
        endgameEquipmentRecipes(consumer);
        computeResearchRecipes(consumer);
        venusRecipes(consumer);
        stageSevenToTwelveRecipes(consumer);
        stageThirteenToEighteenRecipes(consumer);
        stageNineteenToTwentyFourRecipes(consumer);
        stageTwentyFiveToThirtyRecipes(consumer);
        stageMachineRecipes(consumer);
        spaceComputeStationAssemblyRecipes(consumer);
        planetaryProbeAssemblyRecipes(consumer);
        relaySignalStationAssemblyRecipes(consumer);
        basicCrusherRecipes(consumer);
        industrialLoopRecipes(consumer);
        ruinsRecipes(consumer);
        superconductingFactoryRecipes(consumer);
        sciFiMegastructureRecipes(consumer);
        conceptMachineRecipes(consumer);
        cosmicMegamachineRecipes(consumer);
        industrialIntegrationRecipes(consumer);
        spiralAuxiliaryRecipes(consumer);
        integrationVCoreRecipes(consumer);
    }

    private static void easterEggRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SIGNAL_FLARE.get())
                .requires(Items.IRON_INGOT)
                .requires(Items.REDSTONE)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(consumer);
    }

    private static void industrialLoopRecipes(Consumer<FinishedRecipe> consumer) {
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/biomass/pyrolysis")
                .input(sorghum("lignin"), 2)
                .output(sorghum("biochar"), 2)
                .fluidByproduct("ultratech:pyrolysis_gas", 500)
                .energyCost(7_920)
                .processingTime(220)
                .loopCondition("recipe.ultratech.industrial_loop.biomass.pyrolysis.condition")
                .save();
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/biomass/activation")
                .input(sorghum("biochar"), 2)
                .fluidInput("ultratech:high_pressure_steam", 250)
                .output(sorghum("activated_carbon"))
                .energyCost(4_320)
                .processingTime(180)
                .loopCondition("recipe.ultratech.industrial_loop.biomass.activation.condition")
                .save();

        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/metal_recovery/titanium_scrap_reclaim")
                .input(ModItems.TITANIUM_ALLOY_SCRAP.get(), 2)
                .output(ModItems.NATIVE_INGOTS.get("titanium").get())
                .byproduct(iron("blast_furnace_slag"))
                .energyCost(12_800)
                .processingTime(320)
                .loopCondition("recipe.ultratech.industrial_loop.metal_recovery.titanium_scrap_reclaim.condition")
                .save();
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/metal_recovery/slag_recovery")
                .input(iron("blast_furnace_slag"), 2)
                .output(ModItems.IRON_DUST.get(), 3)
                .fluidByproduct("ultratech:iron_blast_furnace_gas", 180)
                .energyCost(5_400)
                .processingTime(180)
                .loopCondition("recipe.ultratech.industrial_loop.metal_recovery.slag_recovery.condition")
                .save();
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/metal_recovery/iron_remelt")
                .input(ModItems.IRON_DUST.get(), 3)
                .catalyst(Items.COAL, true)
                .output(Items.IRON_INGOT, 2)
                .byproduct(iron("steelmaking_slag"))
                .energyCost(8_100)
                .processingTime(240)
                .loopCondition("recipe.ultratech.industrial_loop.metal_recovery.iron_remelt.condition")
                .save();

        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/petrochemistry/crude_fractionation")
                .fluidInput("ultratech:crude_oil", 1_000)
                .fluidOutput("ultratech:petroleum_naphtha", 420)
                .fluidByproduct("ultratech:petroleum_heavy_oil", 480)
                .unlockedBy(petroleum("drill_bit"))
                .energyCost(11_040)
                .processingTime(240)
                .loopCondition("recipe.ultratech.industrial_loop.petrochemistry.crude_fractionation.condition")
                .save();
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/petrochemistry/naphtha_cracking")
                .fluidInput("ultratech:petroleum_naphtha", 800)
                .catalyst(petroleum("petrochemical_catalyst"), false)
                .fluidOutput("ultratech:petroleum_ethylene", 320)
                .fluidByproduct("ultratech:petroleum_cracked_gas", 260)
                .energyCost(17_920)
                .processingTime(280)
                .loopCondition("recipe.ultratech.industrial_loop.petrochemistry.naphtha_cracking.condition")
                .save();
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/petrochemistry/heavy_oil_coking")
                .fluidInput("ultratech:petroleum_heavy_oil", 800)
                .output(petroleum("petroleum_coke"), 2)
                .fluidByproduct("ultratech:petroleum_asphalt", 300)
                .unlockedBy(petroleum("drill_bit"))
                .energyCost(13_000)
                .processingTime(260)
                .loopCondition("recipe.ultratech.industrial_loop.petrochemistry.heavy_oil_coking.condition")
                .save();

        // Every cross-system byproduct has a recoverable outlet. Recovery is
        // intentionally less efficient than the primary route.
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/recovery/black_liquor_reclaim")
                .fluidInput("ultratech:black_liquor", 500)
                .fluidOutput("ultratech:distilled_water", 300)
                .byproduct(sorghum("biochar"))
                .unlockedBy(paper("raw_pulp"))
                .energyCost(5_200)
                .processingTime(300)
                .loopCondition("recipe.ultratech.industrial_loop.recovery.black_liquor_reclaim.condition")
                .save();
        IndustrialLoopRecipeBuilder.loop(consumer, "industrial_loops/recovery/endgame_matter_reclaim")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("waste_particle").get(), 4)
                .input(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("dimensional_fragment").get(), 2)
                .output(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("high_purity_single_crystal").get())
                .unlockedBy(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("dimensional_fragment").get())
                .energyCost(80_000_000)
                .processingTime(1_200)
                .loopCondition("recipe.ultratech.industrial_loop.recovery.endgame_matter_reclaim.condition")
                .save();
    }

    /**
     * Cross-system contracts intentionally live in one place. Each recipe only
     * consumes registered outputs from an existing industrial family.
     */
    private static void industrialIntegrationRecipes(Consumer<FinishedRecipe> consumer) {
        Item superconductingCoil = ModItems.COIL_ITEMS.get("superconducting").get(CoilForm.FORMS.get(3)).get();
        Item ferriteCore = ModItems.MAGNETIC_CORE_ITEMS.get("ferrite").get();
        Item quantumMagneticCore = ModItems.MAGNETIC_CORE_ITEMS.get("neodymium_nitrogen").get();

        // P0: agricultural and forestry residues become shared paper and biochemical feed.
        process(consumer, "integration/biomass/palm_residue_to_pulp", "pulp_digester")
                .input(oilPalm("empty_palm_bunch"), 2).fluidInput("minecraft:water", 250)
                .output(biochemistry("biomass_pulp"), 2).fluidOutput("ultratech:biomass_slurry", 250)
                .energy(90).time(180).integration(integration("biomass_pulp")).save();
        process(consumer, "integration/biomass/pine_residue_to_pulp", "pulp_digester")
                .input(pine("pine_wood_chip"), 2).fluidInput("minecraft:water", 250)
                .output(biochemistry("biomass_pulp"), 2).fluidOutput("ultratech:biomass_slurry", 250)
                .energy(90).time(180).integration(integration("biomass_pulp")).save();
        process(consumer, "integration/biomass/eucalyptus_residue_to_pulp", "pulp_digester")
                .input(eucalyptus("eucalyptus_chip"), 2).fluidInput("minecraft:water", 250)
                .output(biochemistry("biomass_pulp"), 2).fluidOutput("ultratech:biomass_slurry", 250)
                .energy(90).time(180).integration(integration("biomass_pulp")).save();
        process(consumer, "integration/biomass/sisal_residue_to_pulp", "pulp_digester")
                .input(sisal("sisal_residue"), 2).fluidInput("minecraft:water", 250)
                .output(biochemistry("biomass_pulp"), 2).fluidOutput("ultratech:biomass_slurry", 250)
                .energy(90).time(180).integration(integration("biomass_pulp")).save();
        process(consumer, "integration/biomass/pulp_to_paper", "paper_headbox")
                .input(biochemistry("biomass_pulp"), 2).output(paper("wet_paper_web"), 2)
                .energy(40).time(120).integration(integration("biomass_pulp")).save();
        process(consumer, "integration/biomass/pulp_to_biochemistry", "biomass_pretreatment_reactor")
                .input(biochemistry("biomass_pulp"), 2).fluidInput("ultratech:biomass_slurry", 250)
                .output(biochemistry("pretreated_biomass"), 2).energy(110).time(200).integration(integration("biomass_pulp")).save();

        // P0: fuel, chlor-alkali and tree-extract bridges.
        midgameVariant(consumer, "fusion_fuel_mixer", "dt_fuel")
                .fluidInput("ultratech:fusion_deuterium_gas", 100)
                .fluidInput("ultratech:fusion_tritium_gas", 100)
                .fluidOutput("ultratech:dt_fuel", 200).integration(integration("fusion_fuel")).save();
        midgameVariant(consumer, "fusion_fuel_injector", "dt_fuel_target")
                .fluidInput("ultratech:dt_fuel", 200).output(fusion("fusion_fuel_target"), 2).integration(integration("fusion_fuel")).save();
        midgameVariant(consumer, "helium3_liquefier", "deuterium_fuel_blend")
                .fluidInput("ultratech:liquid_helium3", 100)
                .fluidInput("ultratech:fusion_deuterium_gas", 100)
                .fluidOutput("ultratech:helium3_deuterium_fuel", 200).integration(integration("helium3_fusion")).save();
        midgameVariant(consumer, "water_coagulation_reactor", "tannin_coagulant")
                .input(eucalyptus("tannin_powder")).fluidInput("ultratech:lifted_water", 250)
                .fluidOutput("ultratech:coagulated_water", 250).integration(integration("tannin_water_treatment")).save();
        midgameVariant(consumer, "pulp_digester", "caustic_pulp")
                .input(pine("pine_wood_chip"), 2).fluidInput("ultratech:chlor_alkali_sodium_hydroxide", 250)
                .output(paper("raw_pulp"), 2).fluidOutput("ultratech:black_liquor", 150).integration(integration("caustic_pulp_alumina")).save();
        midgameVariant(consumer, "aluminum_digestion_reactor", "chlor_alkali_caustic")
                .input(aluminum("milled_bauxite")).fluidInput("ultratech:chlor_alkali_sodium_hydroxide", 500)
                .output(aluminum("sodium_aluminate_liquor")).output(aluminum("red_mud")).integration(integration("caustic_pulp_alumina")).save();
        process(consumer, "integration/chlor_alkali/ethylene_vinyl_chloride", "chlor_alkali_chlorination_reactor")
                .fluidInput("ultratech:ethylene", 300).fluidInput("ultratech:chlor_alkali_chlorine", 300)
                .fluidOutput("ultratech:chlor_alkali_vinyl_chloride", 500).energy(36).time(220).integration(integration("chlorine_pvc")).save();
        midgameVariant(consumer, "seal_vulcanizer", "natural_rubber_pressure_seal")
                .input(rubberProcessing("compounded_rubber")).output(standard("vulcanized_seal"), 2).integration(integration("rubber_pressure_seal")).save();

        // P1: gases, ceramic electronics, nano composites, semiconductor, optics and surface links.
        midgameVariant(consumer, "industrial_gas_purifier", "ammonia_synthesis")
                .fluidInput("ultratech:high_purity_nitrogen", 150)
                .fluidInput("ultratech:high_purity_hydrogen", 450)
                .fluidOutput("ultratech:ammonia", 300).integration(integration("gas_catalyst")).save();
        midgameVariant(consumer, "carrier_calcination_furnace", "argon_calcination")
                .input(catalyst("dried_catalyst_carrier")).fluidInput("ultratech:high_purity_argon", 100)
                .output(catalyst("finished_catalyst_carrier")).integration(integration("gas_catalyst")).save();
        midgameVariant(consumer, "active_component_impregnation_machine", "ammonia_metal_salt")
                .input(catalyst("finished_catalyst_carrier")).input(precision("metal_salt"))
                .fluidInput("ultratech:ammonia", 100).fluidOutput("ultratech:catalyst_impregnation_liquor", 250)
                .output(catalyst("impregnated_catalyst")).integration(integration("gas_catalyst")).save();
        midgameVariant(consumer, "catalyst_regeneration_furnace", "carbon_dioxide_regeneration")
                .input(catalyst("spent_catalyst")).fluidInput("ultratech:high_purity_carbon_dioxide", 100)
                .output(catalyst("regenerated_catalyst")).integration(integration("gas_catalyst")).save();
        midgameVariant(consumer, "ceramic_high_temperature_sintering_furnace", "electronic_substrate")
                .input(ceramic("high_density_ceramic_part")).input(nano("nano_alumina_powder"))
                .output(ceramic("electronic_ceramic_substrate")).integration(integration("ceramic_electronics")).save();
        midgameVariant(consumer, "ceramic_high_temperature_sintering_furnace", "ferrite_core")
                .input(ModItems.IRON_DUST.get()).input(nonferrous("zinc_ingot_cast"))
                .input(ModItems.NICKEL_INGOT.get()).output(ferriteCore).integration(integration("ceramic_electronics")).save();
        midgameVariant(consumer, "magnetron", "ceramic_ferrite_magnetron")
                .input(ceramic("electronic_ceramic_substrate")).input(ferriteCore).input(ModItems.COPPER_WIRE.get(), 2)
                .output(microwave("magnetron_module")).integration(integration("ceramic_electronics")).save();
        midgameVariant(consumer, "catalyst_carrier_forming_machine", "nano_carrier")
                .input(nano("nano_silica_powder")).input(nano("nano_alumina_powder"))
                .output(catalyst("carrier_green_body")).integration(integration("nano_specialty_materials")).save();
        midgameVariant(consumer, "prepreg_preparation_machine", "nanotube_reinforced")
                .input(textile("heat_set_fabric")).input(nano("carbon_nanotube_film"))
                .fluidInput("ultratech:composite_resin_matrix", 250)
                .output(textile("carbon_fiber_composite")).integration(integration("nano_specialty_materials")).save();
        midgameVariant(consumer, "quantum_dot_self_assembly_reactor", "nano_quantum_dot_bridge")
                .input(nano("cadmium_selenide_quantum_dots")).input(nano("indium_phosphide_quantum_dots"))
                .output(quantum("quantum_dot_colloid_capsule")).integration(integration("nano_specialty_materials")).save();
        midgameVariant(consumer, "quantum_electron_beam_lithography_system", "silicon_control_substrate")
                .input(silicon("deposited_silicon_wafer")).input(precision("electron_resist"))
                .output(quantum("quantum_nanopatterned_substrate")).integration(integration("silicon_quantum")).save();
        midgameVariant(consumer, "quantum_sensor_packager", "silicon_control_chip")
                .input(quantum("topological_quantum_crystal")).input(quantum("quantum_readout_circuit"))
                .input(silicon("independent_packaged_chip")).output(quantum("quantum_sensor")).integration(integration("silicon_quantum")).save();
        midgameVariant(consumer, "quantum_communication_module_assembler", "silicon_control_chip")
                .input(quantum("quantum_dot_laser")).input(optics("optical_cable"))
                .input(silicon("independent_packaged_chip")).output(quantum("quantum_communication_module")).integration(integration("silicon_quantum")).save();
        midgameVariant(consumer, "laser_cladding_machine", "laser_crystal_processing")
                .input(precision("precision_metal_blank")).input(optics("laser_crystal"))
                .output(surface("laser_clad_component")).integration(integration("optics_precision")).save();
        midgameVariant(consumer, "microwave_radar_station", "coated_optics_navigation")
                .input(optics("ar_coated_optics")).input(optics("optical_lens"))
                .output(microwave("microwave_radar_data")).integration(integration("optics_precision")).save();
        midgameVariant(consumer, "fusion_fuel_injector", "first_wall_target")
                .input(superalloy("fusion_first_wall_material")).fluidInput("ultratech:dt_fuel", 200)
                .output(fusion("fusion_fuel_target"), 2).integration(integration("fusion_first_wall")).save();
        midgameVariant(consumer, "parts_packaging_machine", "powder_gear_standard")
                .input(powder("powder_metallurgy_gear")).input(standard("machined_gear_blank"))
                .output(standard("precision_gear")).integration(integration("powder_precision_parts")).save();
        midgameVariant(consumer, "parts_packaging_machine", "powder_bearing_standard")
                .input(powder("powder_metallurgy_bearing")).input(standard("bearing_cage"))
                .output(standard("bearing_assembly")).integration(integration("powder_precision_parts")).save();

        // P2: superconducting containment plus megastructure-to-cosmic-machine contracts.
        process(consumer, "integration/superconducting/magnetic_confinement_bottle", "superconductivity_test_platform")
                .input(superconductingCoil, 4).input(quantumMagneticCore).fluidInput("ultratech:liquid_helium", 250)
                .output(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("magnetic_confinement_bottle").get())
                .energy(600).time(300).integration(integration("superconducting_containment")).save();
        process(consumer, "integration/superconducting/superconducting_magnet", "superconductivity_test_platform")
                .input(superconductingCoil, 8).input(quantumMagneticCore).fluidInput("ultratech:liquid_helium", 500)
                .output(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("superconducting_magnet").get())
                .energy(800).time(360).integration(integration("superconducting_containment")).save();
        process(consumer, "integration/superconducting/superconducting_cable", "superconductivity_test_platform")
                .input(superconductingCoil, 2).input(nano("carbon_nanotube_film"))
                .output(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("superconducting_cable").get(), 2)
                .energy(400).time(240).integration(integration("superconducting_containment")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/scifi/boson_condensate")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("quantum_densified_matter").get())
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("time_crystal_ingot").get())
                .fluidInput("ultratech:liquid_helium", 200)
                .output(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("bose_einstein_condensate").get())
                .energyCost(30_000_000).processingTime(600).integration(integration("scifi_cosmic_machine")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/scifi/pascal_vacuum_feed")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("casimir_crystal").get())
                .fluidInput("ultratech:vacuum_energy_liquid", 250)
                .fluidOutput("ultratech:vacuum_energy_liquid", 500)
                .energyCost(4_000_000).processingTime(300).integration(integration("scifi_cosmic_machine")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/scifi/cosmic_string_wire")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get(), 4)
                .output(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("cosmic_string_wire").get())
                .energyCost(48_000_000).processingTime(800).integration(integration("scifi_cosmic_machine")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/scifi/temporal_translocation_feed")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("dimensional_crystal").get(), 4)
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("higher_dimensional_particle").get(), 4)
                .output(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("temporal_completion_capsule").get())
                .energyCost(60_000_000).processingTime(900).integration(integration("scifi_cosmic_machine")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/scifi/observer_negative_energy")
                .fluidInput("ultratech:negative_energy_beam", 250)
                .output(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("bose_einstein_condensate").get())
                .unlockedBy(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("space_topology_crystal").get())
                .energyCost(24_000_000).processingTime(400).integration(integration("scifi_cosmic_machine")).save();

        // Final-project contracts are recipes consumed by the existing Cosmic Gate terminal.
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/final/stable_wormhole")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("closed_loop_space_node").get(), 4)
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("space_topology_crystal").get(), 8)
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("pure_state_matter").get(), 16)
                .fluidInput("ultratech:negative_energy_beam", 1_000)
                .output(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("stable_wormhole").get())
                .energyCost(500_000_000).processingTime(1_200).integration(integration("final_cosmic_projects")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/final/warp_drive_core")
                .input(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("cosmic_string_wire").get(), 32)
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("space_topology_crystal").get(), 16)
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("pure_state_matter").get(), 32)
                .fluidInput("ultratech:negative_energy_beam", 4_000)
                .output(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("warp_drive_core").get())
                .energyCost(1_000_000_000).processingTime(1_800).integration(integration("final_cosmic_projects")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/final/dimension_barrier")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("closed_loop_space_node").get(), 8)
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("pure_state_matter").get(), 64)
                .fluidInput("ultratech:negative_energy_beam", 16_000)
                .output(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("dimension_barrier_projector").get())
                .energyCost(1_500_000_000).processingTime(2_400).integration(integration("final_cosmic_projects")).save();
        IndustrialLoopRecipeBuilder.loop(consumer, "integration/final/universe_reset")
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("causal_loop").get(), 64)
                .input(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("space_topology_crystal").get(), 64)
                .input(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("cosmic_string_wire").get(), 64)
                .input(ModItems.RESEARCH_DATA_ITEMS.get(30).get(), 64)
                .fluidInput("ultratech:negative_energy_beam", 64_000)
                .output(ModItems.COSMIC_MEGAMACHINE_ITEMS.get("universe_reset_device").get())
                .energyCost(2_000_000_000).processingTime(3_600).integration(integration("final_cosmic_projects")).save();
    }

    /**
     * Always-present Core route. Full integration adds alternate recipes with
     * Forge mod_loaded conditions in ModIntegrationVProvider; it never removes
     * these recipes, so dependency removal cannot soft-lock an existing world.
     */
    private static void integrationVCoreRecipes(Consumer<FinishedRecipe> consumer) {
        process(consumer, "integration_v/core/network_core", "industrial_contract_interface")
                .input(ModItems.ADVANCED_CIRCUIT.get(), 2).input(ModItems.STEEL_PLATE.get(), 4)
                .input(ModItems.COPPER_WIRE.get(), 4).output(ModItems.INDUSTRIAL_NETWORK_CORE.get())
                .energy(4_000).time(240).stage(15).route("ae2_factory_fabric").save();
        // Controlled decommissioning recovers the lower-tier core but intentionally loses the subnet's
        // added circuits and casing material, so it is a recovery outlet rather than a duplication loop.
        process(consumer, "route_variants/network/subnet_core_reclamation", "industrial_contract_interface")
                .input(ModItems.FACTORY_SUBNET_CONTROLLER.get()).output(ModItems.INDUSTRIAL_NETWORK_CORE.get())
                .energy(3_000).time(520).stage(16).route("ae2_factory_fabric").save();
        process(consumer, "integration_v/core/subnet_controller", "industrial_contract_interface")
                .input(ModItems.INDUSTRIAL_NETWORK_CORE.get()).input(ModItems.ADVANCED_CIRCUIT.get(), 2)
                .input(ModItems.STEEL_PLATE.get(), 2).output(ModItems.FACTORY_SUBNET_CONTROLLER.get())
                .energy(6_000).time(280).stage(15).route("ae2_factory_fabric").save();
        // Higher-grade material binding shortens controller provisioning, but only after both
        // early domain substrates exist and at a substantially higher grid draw.
        process(consumer, "route_variants/network/precision_subnet_controller", "industrial_contract_interface")
                .input(ModItems.INDUSTRIAL_NETWORK_CORE.get()).input(ModItems.ADVANCED_CIRCUIT.get())
                .input(ModItems.BOTANIC_METAL_SUBSTRATE.get()).input(ModItems.HEMATIC_POLYMER_SUBSTRATE.get())
                .output(ModItems.FACTORY_SUBNET_CONTROLLER.get()).energy(18_000).time(180)
                .stage(18).route("ae2_factory_fabric").save();
        process(consumer, "integration_v/core/botanic_metal_infusion", "botanic_metallurgical_infuser")
                .input(ModItems.INFUSION_SUBSTRATE.get(), 8).input(Items.MOSS_BLOCK, 2)
                .input(ModItems.MONSTER_ESSENCE_CATALYST.get()).output(ModItems.BOTANIC_METAL_SUBSTRATE.get(), 4)
                .energy(8_000).time(320).stage(16).route("three_domain_infusion").save();
        // Recovery line: four interruption fragments replace four lost locked substrates.
        // It is deliberately slower and more energy-intensive than the clean first-pass infusion.
        process(consumer, "route_variants/infusion/botanic_fragment_recovery", "botanic_metallurgical_infuser")
                .input(ModItems.INFUSION_SUBSTRATE.get(), 4).input(ModItems.INFUSION_FAILURE_FRAGMENT.get(), 4)
                .input(Items.MOSS_BLOCK, 2).input(ModItems.MONSTER_ESSENCE_CATALYST.get())
                .output(ModItems.BOTANIC_METAL_SUBSTRATE.get(), 4).energy(9_200).time(520)
                .stage(18).route("three_domain_infusion").save();
        process(consumer, "integration_v/core/hematic_polymer_infusion", "hematic_polymer_infuser")
                .input(ModItems.INFUSION_SUBSTRATE.get(), 8).input(Items.ROTTEN_FLESH, 4)
                .input(ModItems.MONSTER_ESSENCE_CATALYST.get()).output(ModItems.HEMATIC_POLYMER_SUBSTRATE.get(), 4)
                .energy(10_000).time(360).stage(17).route("three_domain_infusion").save();
        process(consumer, "route_variants/infusion/hematic_fragment_recovery", "hematic_polymer_infuser")
                .input(ModItems.INFUSION_SUBSTRATE.get(), 4).input(ModItems.INFUSION_FAILURE_FRAGMENT.get(), 4)
                .input(Items.ROTTEN_FLESH, 8).input(ModItems.MONSTER_ESSENCE_CATALYST.get())
                .output(ModItems.HEMATIC_POLYMER_SUBSTRATE.get(), 4).energy(12_000).time(600)
                .stage(18).route("three_domain_infusion").save();
        process(consumer, "integration_v/core/draconic_mineral_infusion", "draconic_mineralizer")
                .input(ModItems.INFUSION_SUBSTRATE.get(), 8).input(Items.DRAGON_BREATH)
                .input(ModItems.MONSTER_ESSENCE_CATALYST.get()).output(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 4)
                .energy(16_000).time(400).stage(19).route("three_domain_infusion").save();
        process(consumer, "route_variants/infusion/draconic_fragment_recovery", "draconic_mineralizer")
                .input(ModItems.INFUSION_SUBSTRATE.get(), 4).input(ModItems.INFUSION_FAILURE_FRAGMENT.get(), 4)
                .input(Items.DRAGON_BREATH, 2).input(ModItems.MONSTER_ESSENCE_CATALYST.get())
                .output(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 4).energy(20_000).time(640)
                .stage(19).route("three_domain_infusion").save();
        process(consumer, "integration_v/core/triple_domain_circuit", "industrial_contract_interface")
                .input(ModItems.BOTANIC_METAL_SUBSTRATE.get()).input(ModItems.HEMATIC_POLYMER_SUBSTRATE.get())
                .input(ModItems.DRACONIC_MINERAL_SUBSTRATE.get()).output(ModItems.TRIPLE_DOMAIN_CIRCUIT.get())
                .energy(18_000).time(400).stage(18).route("three_domain_infusion").save();
        process(consumer, "integration_v/core/failure_fragment_recovery", "hematic_rendering_tower")
                .input(ModItems.INFUSION_FAILURE_FRAGMENT.get(), 5).output(ModItems.INFUSION_SUBSTRATE.get(), 4)
                .energy(24_000).time(360).stage(18).route("three_domain_infusion").save();
        // Reduced-demand fallback for a constrained grid: it spends more fragments and wall time,
        // but keeps interrupted lines recoverable without requiring the higher per-tick draw.
        process(consumer, "route_variants/infusion/low_power_fragment_recovery", "hematic_rendering_tower")
                .input(ModItems.INFUSION_FAILURE_FRAGMENT.get(), 8).output(ModItems.INFUSION_SUBSTRATE.get(), 4)
                .energy(18_000).time(600).stage(18).route("three_domain_infusion").save();
        process(consumer, "integration_v/core/monster_essence", "ecological_simulator")
                .input(Items.ROTTEN_FLESH, 4).input(Items.BONE, 2).input(Items.SPIDER_EYE, 2)
                .output(ModItems.MONSTER_ESSENCE_CATALYST.get()).energy(200_000).time(800)
                .stage(26).route("three_domain_infusion").save();
        process(consumer, "integration_v/core/controlled_energy_transformer", "controlled_draconic_converter")
                .input(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 2).input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get())
                .output(ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).energy(48_000).time(480)
                .stage(23).route("ae2_factory_fabric").save();
        // A failed bridge installation can be deliberately dismantled into one transformer.
        // The extra circuit makes this a costly restart path and preserves the normal crafting hierarchy.
        process(consumer, "route_variants/network/bridge_transformer_reclamation", "controlled_draconic_converter")
                .input(ModItems.QUANTUM_BRIDGE_ANCHOR.get()).input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get())
                .output(ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).energy(36_000).time(900)
                .stage(23).route("ae2_factory_fabric").save();
        process(consumer, "integration_v/core/draconic_substrate_reconstitution", "draconic_replication_furnace")
                .input(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 2).input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get())
                .input(ModItems.INFUSION_FAILURE_FRAGMENT.get(), 2)
                .output(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 3).energy(96_000).time(800)
                .stage(19).route("three_domain_infusion").save();
        // Restart line: preserves the same net recovery while allowing a single intact substrate
        // to seed a slower, more fragment- and circuit-intensive recovery batch.
        process(consumer, "route_variants/infusion/draconic_restart_recovery", "draconic_replication_furnace")
                .input(ModItems.DRACONIC_MINERAL_SUBSTRATE.get()).input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get(), 2)
                .input(ModItems.INFUSION_FAILURE_FRAGMENT.get(), 4)
                .output(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 2).energy(72_000).time(1_200)
                .stage(20).route("three_domain_infusion").save();
        process(consumer, "integration_v/core/quantum_bridge_anchor", "controlled_draconic_converter")
                .input(ModItems.FACTORY_SUBNET_CONTROLLER.get()).input(ModItems.CONTROLLED_ENERGY_TRANSFORMER.get())
                .input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get(), 2).output(ModItems.QUANTUM_BRIDGE_ANCHOR.get())
                .energy(96_000).time(600).stage(23).route("ae2_factory_fabric").save();
        process(consumer, "route_variants/network/high_density_bridge_anchor", "controlled_draconic_converter")
                .input(ModItems.FACTORY_SUBNET_CONTROLLER.get()).input(ModItems.CONTROLLED_ENERGY_TRANSFORMER.get())
                .input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get(), 2).input(ModItems.DRACONIC_MINERAL_SUBSTRATE.get())
                .output(ModItems.QUANTUM_BRIDGE_ANCHOR.get()).energy(144_000).time(360)
                .stage(23).route("ae2_factory_fabric").save();
        process(consumer, "integration_v/core/ritual_terminal_preform", "ritual_industrialization_array")
                .input(ModItems.BOTANIC_METAL_SUBSTRATE.get(), 2).input(ModItems.HEMATIC_POLYMER_SUBSTRATE.get(), 2)
                .input(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 2).input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get(), 2)
                .output(ModItems.TERMINAL_PRE_FORM.get()).energy(96_000).time(1_800)
                .stage(26).route("terminal_compression").save();
        process(consumer, "integration_v/core/terminal_preform", "avaritia_preform_foundry")
                .input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get(), 4).input(ModItems.DRACONIC_MINERAL_SUBSTRATE.get(), 2)
                .input(ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).output(ModItems.TERMINAL_PRE_FORM.get())
                .energy(600_000).time(1_200).stage(26).route("terminal_compression").save();
        process(consumer, "route_variants/terminal/reclaimed_preform", "avaritia_preform_foundry")
                .input(ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("high_purity_single_crystal").get(), 4)
                .input(ModItems.TRIPLE_DOMAIN_CIRCUIT.get(), 2).input(ModItems.CONTROLLED_ENERGY_TRANSFORMER.get())
                .output(ModItems.TERMINAL_PRE_FORM.get()).energy(480_000).time(1_800)
                .stage(26).route("cosmic_materials").save();
        process(consumer, "integration_v/core/infinity_feedback", "avaritia_preform_foundry")
                .input(routeMaterialTag("terminal_feed"), 2).input(ModItems.QUANTUM_BRIDGE_ANCHOR.get())
                .output(ModItems.INFINITY_FEEDBACK_MATRIX.get()).energy(900_000).time(1_600)
                .stage(26).route("terminal_compression").save();
    }

    /**
     * Stage-crossing upgrades deliberately retain two older parts per module:
     * the upgrade is a retrofit, not a replacement factory.
     */
    private static void spiralAuxiliaryRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                        ModBlocks.SPIRAL_AUXILIARIES.get(com.halfsword.ultratech.content.SpiralAuxiliaryKind.MECHANICAL_ASSIST_MODULE).get())
                .pattern("WGW").pattern("FIF").pattern("WGW")
                .define('W', ModItems.WOODEN_GEAR.get()).define('G', ModItems.WOODEN_FRAME.get())
                .define('F', ModItems.IRON_PLATE.get()).define('I', ModItems.STEEL_INGOT.get())
                .unlockedBy("has_wooden_gear", has(ModItems.WOODEN_GEAR.get()))
                .save(consumer, UltraTech.id("spiral/mechanical_assist_module"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                        ModBlocks.SPIRAL_AUXILIARIES.get(com.halfsword.ultratech.content.SpiralAuxiliaryKind.THERMAL_PREHEATER_MODULE).get())
                .pattern("CVC").pattern("PHP").pattern("CVC")
                .define('C', ModItems.COPPER_PIPE.get()).define('V', ModItems.SAFETY_VALVE.get())
                .define('P', ModItems.STEEL_PRESSURE_VESSEL.get()).define('H', ModItems.IRON_PLATE.get())
                .unlockedBy("has_safety_valve", has(ModItems.SAFETY_VALVE.get()))
                .save(consumer, UltraTech.id("spiral/thermal_preheater_module"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                        ModBlocks.SPIRAL_AUXILIARIES.get(com.halfsword.ultratech.content.SpiralAuxiliaryKind.COMBUSTION_STABILIZER_MODULE).get())
                .pattern("GPG").pattern("SCS").pattern("GPG")
                .define('G', ModItems.PRESSURE_GAUGE.get()).define('P', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('S', ModItems.STEEL_PLATE.get()).define('C', ModItems.BASIC_CIRCUIT.get())
                .unlockedBy("has_pressure_gauge", has(ModItems.PRESSURE_GAUGE.get()))
                .save(consumer, UltraTech.id("spiral/combustion_stabilizer_module"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                        ModBlocks.SPIRAL_AUXILIARIES.get(com.halfsword.ultratech.content.SpiralAuxiliaryKind.GRID_REGULATOR_MODULE).get())
                .pattern("WCW").pattern("CBC").pattern("WSW")
                .define('W', ModItems.COPPER_WIRE.get()).define('C', ModItems.BASIC_CIRCUIT.get())
                .define('B', ModItems.COPPER_PIPE.get()).define('S', ModItems.STEEL_PLATE.get())
                .unlockedBy("has_basic_circuit", has(ModItems.BASIC_CIRCUIT.get()))
                .save(consumer, UltraTech.id("spiral/grid_regulator_module"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                        ModBlocks.SPIRAL_AUXILIARIES.get(com.halfsword.ultratech.content.SpiralAuxiliaryKind.CRYOGENIC_RECIRCULATION_MODULE).get())
                .pattern("SCS").pattern("PLP").pattern("SCS")
                .define('S', ModItems.STEEL_PRESSURE_VESSEL.get()).define('C', ModItems.COPPER_PIPE.get())
                .define('P', ModItems.PRESSURE_GAUGE.get()).define('L', ModItems.SAFETY_VALVE.get())
                .unlockedBy("has_pressure_gauge", has(ModItems.PRESSURE_GAUGE.get()))
                .save(consumer, UltraTech.id("spiral/cryogenic_recirculation_module"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                        ModBlocks.SPIRAL_AUXILIARIES.get(com.halfsword.ultratech.content.SpiralAuxiliaryKind.SINGULARITY_RETROFIT_MODULE).get())
                .pattern("WCW").pattern("GMG").pattern("WFW")
                .define('W', ModItems.WOODEN_GEAR.get()).define('C', ModItems.COPPER_PIPE.get())
                .define('G', ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get())
                .define('M', ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("micro_singularity_core").get())
                .define('F', ModItems.WOODEN_FRAME.get())
                .unlockedBy("has_micro_singularity_core",
                        has(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("micro_singularity_core").get()))
                .save(consumer, UltraTech.id("spiral/singularity_retrofit_module"));
    }

    private static void superconductingFactoryRecipes(Consumer<FinishedRecipe> consumer) {
        Item superconductingCoil = ModItems.COIL_ITEMS.get("superconducting").get(CoilForm.FORMS.get(3)).get();
        Item advancedFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.ADVANCED)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item eliteFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.ELITE)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item ultimateFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.ULTIMATE)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item singularityFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SINGULARITY)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item spacetimeFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SPACETIME)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.SUPERCONDUCTING_LINKS.get(SuperconductingLinkKind.CRYOGENIC_PIPE).get(), 4)
                .pattern("PCP").pattern("PTP").pattern("PCP")
                .define('P', ModItems.NATIVE_INGOTS.get("titanium").get())
                .define('C', superconductingCoil)
                .define('T', Items.COPPER_INGOT)
                .unlockedBy("has_superconducting_coil", has(superconductingCoil))
                .save(consumer, UltraTech.id("cryogenic_pipe"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.SUPERCONDUCTING_LINKS.get(SuperconductingLinkKind.MAGNETIC_FIELD_CONDUCTOR).get(), 2)
                .pattern("CSC").pattern("SFS").pattern("CSC")
                .define('C', superconductingCoil)
                .define('S', ModItems.MAGNETIC_CORE_ITEMS.get("neodymium_nitrogen").get())
                .define('F', singularityFrame)
                .unlockedBy("has_singularity_frame", has(singularityFrame))
                .save(consumer, UltraTech.id("magnetic_field_conductor"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.SUPERCONDUCTING_LINKS.get(SuperconductingLinkKind.SUPERCONDUCTING_BUSBAR).get(), 4)
                .pattern("CCC").pattern("FTF").pattern("CCC")
                .define('C', superconductingCoil)
                .define('F', spacetimeFrame)
                .define('T', ModItems.NATIVE_INGOTS.get("titanium").get())
                .unlockedBy("has_spacetime_frame", has(spacetimeFrame))
                .save(consumer, UltraTech.id("superconducting_busbar"));

        for (SuperconductingFactoryKind kind : SuperconductingFactoryKind.values()) {
            Item frame = switch (kind.tier()) {
                case ADVANCED -> advancedFrame;
                case ELITE -> eliteFrame;
                case ULTIMATE -> ultimateFrame;
                case SINGULARITY -> singularityFrame;
                default -> spacetimeFrame;
            };
            if (kind == SuperconductingFactoryKind.ELECTROCHEMICAL_GRID_ARRAY) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.get(kind.id()).get())
                        .pattern("FHF").pattern("TCT").pattern("FHF")
                        .define('F', frame)
                        .define('H', ModBlocks.STAGE_MACHINES.get("high_pressure_boiler").get())
                        .define('T', ModBlocks.STAGE_MACHINES.get("turbo_combustion_engine").get())
                        .define('C', ModItems.ADVANCED_CIRCUIT.get())
                        .unlockedBy("has_turbo_combustion_engine",
                                has(ModBlocks.STAGE_MACHINES.get("turbo_combustion_engine").get()))
                        .save(consumer, UltraTech.id(kind.id()));
                continue;
            }
            if (kind == SuperconductingFactoryKind.PRECISION_SOLAR_ARRAY) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.get(kind.id()).get())
                        .pattern("FGF").pattern("TCT").pattern("FGF")
                        .define('F', frame)
                        .define('G', ModBlocks.STAGE_MACHINES.get("gas_turbine").get())
                        .define('T', ModBlocks.STAGE_MACHINES.get("thermoelectric_generator").get())
                        .define('C', ModItems.ADVANCED_CIRCUIT.get())
                        .unlockedBy("has_thermoelectric_generator",
                                has(ModBlocks.STAGE_MACHINES.get("thermoelectric_generator").get()))
                        .save(consumer, UltraTech.id(kind.id()));
                continue;
            }
            if (kind == SuperconductingFactoryKind.SOLAR_THERMAL_POWER_FIELD) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.get(kind.id()).get())
                        .pattern("FSF").pattern("TCA").pattern("FSF")
                        .define('F', frame)
                        .define('S', ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS
                                .get(SuperconductingFactoryKind.PRECISION_SOLAR_ARRAY.id()).get())
                        .define('T', ModBlocks.STAGE_MACHINES.get("solar_thermal_collector").get())
                        .define('C', ModItems.ADVANCED_CIRCUIT.get())
                        .define('A', ModBlocks.STAGE_MACHINES.get("ac_substation_tower").get())
                        .unlockedBy("has_solar_thermal_collector",
                                has(ModBlocks.STAGE_MACHINES.get("solar_thermal_collector").get()))
                        .save(consumer, UltraTech.id(kind.id()));
                continue;
            }
            if (kind == SuperconductingFactoryKind.NUCLEAR_SALT_POWER_COMPLEX) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.get(kind.id()).get())
                        .pattern("FSF").pattern("RCA").pattern("FMF")
                        .define('F', frame)
                        .define('S', ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS
                                .get(SuperconductingFactoryKind.SOLAR_THERMAL_POWER_FIELD.id()).get())
                        .define('R', ModBlocks.STAGE_MACHINES.get("molten_salt_reactor").get())
                        .define('C', ModItems.ADVANCED_CIRCUIT.get())
                        .define('A', ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS
                                .get(SuperconductingFactoryKind.PRECISION_SOLAR_ARRAY.id()).get())
                        .define('M', ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("mox_fuel_assembly").get())
                        .unlockedBy("has_mox_fuel_assembly",
                                has(ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get("mox_fuel_assembly").get()))
                        .save(consumer, UltraTech.id(kind.id()));
                continue;
            }
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.get(kind.id()).get())
                    .pattern("FCF").pattern("SXS").pattern("FCF")
                    .define('F', frame)
                    .define('C', superconductingCoil)
                    .define('S', ModItems.MULTIBLOCK_PART_ITEMS.get(kind.tier()).get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get())
                    .define('X', kind == SuperconductingFactoryKind.MAGNETIC_FIELD_RING
                            ? ModItems.MAGNETIC_CORE_ITEMS.get("neodymium_nitrogen").get()
                            : ModItems.PRECISION_MANUFACTURING_ITEMS.get("superconducting_target").get())
                    .unlockedBy("has_superconducting_coil", has(superconductingCoil))
                    .save(consumer, UltraTech.id(kind.id()));
        }
    }

    private static void sciFiMegastructureRecipes(Consumer<FinishedRecipe> consumer) {
        Item spacetimeFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SPACETIME)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item nihilityFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.NIHILITY)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item spacetimeCircuit = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SPACETIME)
                .get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
        Item nihilityCircuit = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.NIHILITY)
                .get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
        Item superconductingCoil = ModItems.COIL_ITEMS.get("superconducting").get(CoilForm.FORMS.get(3)).get();

        for (SciFiMegastructureKind kind : SciFiMegastructureKind.values()) {
            Item frame = kind.tier() == MultiblockTier.SPACETIME ? spacetimeFrame : nihilityFrame;
            Item circuit = kind.tier() == MultiblockTier.SPACETIME ? spacetimeCircuit : nihilityCircuit;
            Item catalyst = switch (kind) {
                case QUANTUM_COMPRESSION_WORKSHOP -> ModItems.ENDGAME_TECH_ITEMS.get("endgame_quantum_circuit_board").get();
                case SPACETIME_RIFT_STABILIZER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("quantum_densified_matter").get();
                case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("spacetime_anchor").get();
                case HYPERDIMENSIONAL_ENERGY_WELL -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("rift_stabilization_crystal").get();
                case STARGATE_ARRAY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("dimensional_crystal").get();
                case GRAVITY_WELL_ANCHOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("stargate_coordinate_data").get();
                case CASIMIR_INDUSTRIAL_ARRAY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("graviton_beam").get();
                case TIME_CRYSTAL_STABILIZER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("casimir_crystal").get();
                case STRANGE_MATTER_CULTIVATION_RING -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("time_crystal_ingot").get();
                case ARTIFICIAL_SINGULARITY_FABRICATOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("strange_matter_droplet").get();
                case VACUUM_DECAY_TRIGGER_ARRAY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("micro_singularity_core").get();
                case TOPOLOGICAL_DEFECT_MINE -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("vacuum_shard").get();
                case CAUSALITY_RESETTER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("ultimate_topological_composite").get();
                case DIMENSIONAL_FOLDING_ENGINE -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("causal_loop").get();
                case INFORMATION_MATERIALIZATION_REACTOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("folded_membrane_fragment").get();
                case PARALLEL_UNIVERSE_BRIDGEHEAD -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("pure_state_matter").get();
                case SPACETIME_WEAVING_LOOM -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("parallel_universe_data").get();
                case NEGATIVE_ENERGY_FACTORY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("space_topology_crystal").get();
            };
            Item stabilizer = switch (kind) {
                case QUANTUM_COMPRESSION_WORKSHOP -> ModItems.ENDGAME_TECH_ITEMS.get("endgame_spacetime_casing").get();
                case SPACETIME_RIFT_STABILIZER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("compressed_alloy_block").get();
                case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("rift_stabilization_crystal").get();
                case HYPERDIMENSIONAL_ENERGY_WELL -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("spacetime_anchor").get();
                case STARGATE_ARRAY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("higher_dimensional_particle").get();
                case GRAVITY_WELL_ANCHOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("gravity_direction_matrix").get();
                case CASIMIR_INDUSTRIAL_ARRAY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("compressed_alloy_block").get();
                case TIME_CRYSTAL_STABILIZER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("gravity_direction_matrix").get();
                case STRANGE_MATTER_CULTIVATION_RING -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("casimir_crystal").get();
                case ARTIFICIAL_SINGULARITY_FABRICATOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("time_crystal_ingot").get();
                case VACUUM_DECAY_TRIGGER_ARRAY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("strange_matter_droplet").get();
                case TOPOLOGICAL_DEFECT_MINE -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("micro_singularity_core").get();
                case CAUSALITY_RESETTER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get();
                case DIMENSIONAL_FOLDING_ENGINE -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("casimir_crystal").get();
                case INFORMATION_MATERIALIZATION_REACTOR -> ModItems.RESEARCH_DATA_ITEMS.get(30).get();
                case PARALLEL_UNIVERSE_BRIDGEHEAD -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("folded_membrane_fragment").get();
                case SPACETIME_WEAVING_LOOM -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("folded_membrane_fragment").get();
                case NEGATIVE_ENERGY_FACTORY -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("time_crystal_ingot").get();
            };
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SCIFI_MEGASTRUCTURE_CONTROLLERS.get(kind.id()).get())
                    .pattern("FCF").pattern("XYX").pattern("FCF")
                    .define('F', frame)
                    .define('C', kind == SciFiMegastructureKind.QUANTUM_COMPRESSION_WORKSHOP
                            ? superconductingCoil : circuit)
                    .define('X', catalyst)
                    .define('Y', stabilizer)
                    .unlockedBy("has_previous_megastructure_material", has(catalyst))
                    .save(consumer, UltraTech.id(kind.id()));
        }
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("heavy_element_nucleus").get())
                .pattern("ULU").pattern("LCL").pattern("ULU")
                .define('U', ModItems.URANIUM_INGOT.get())
                .define('L', ModItems.LEAD_INGOT.get())
                .define('C', superconductingCoil)
                .unlockedBy("has_uranium_ingot", has(ModItems.URANIUM_INGOT.get()))
                .save(consumer, UltraTech.id("heavy_element_nucleus"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,
                        ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("ultimate_topological_composite").get())
                .requires(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get(), 2)
                .requires(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("magnetic_monopole").get())
                .unlockedBy("has_cosmic_string_fragment",
                        has(ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get()))
                .save(consumer, UltraTech.id("ultimate_topological_composite"));
    }

    private static void conceptMachineRecipes(Consumer<FinishedRecipe> consumer) {
        Item ultimateFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.ULTIMATE)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item spacetimeFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SPACETIME)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item nihilityFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.NIHILITY)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item ultimateCircuit = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.ULTIMATE)
                .get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
        Item spacetimeCircuit = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SPACETIME)
                .get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
        Item nihilityCircuit = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.NIHILITY)
                .get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
        Item superconductingCoil = ModItems.COIL_ITEMS.get("superconducting").get(CoilForm.FORMS.get(3)).get();

        for (ConceptMachineKind kind : ConceptMachineKind.values()) {
            Item frame = kind.stage() <= 28 ? ultimateFrame
                    : kind.stage() == 29 ? spacetimeFrame : nihilityFrame;
            Item circuit = kind.stage() <= 28 ? ultimateCircuit
                    : kind.stage() == 29 ? spacetimeCircuit : nihilityCircuit;
            Item catalyst = switch (kind) {
                case PASCAL_ENGINE -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("vacuum_shard").get();
                case BOSON_CONDENSER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("time_crystal_ingot").get();
                case ENTROPY_REDUCER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get();
                case AXION_CONVERTER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("casimir_crystal").get();
                case LAMINAR_SPACETIME_COMPRESSOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("folded_membrane_fragment").get();
                case DELAYED_CHOICE_SELECTOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("causal_loop").get();
                case FOUR_DIMENSIONAL_CUTTER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("time_crystal_ingot").get();
                case SHADOW_MATTER_SYNTHESIZER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("negative_mass_particle").get();
                case FERMION_RECOMBINER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("pure_state_matter").get();
                case OBSERVER_CORE -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("parallel_universe_data").get();
                case COSMIC_BENCHMARK_RESETTER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("magnetic_monopole").get();
            };
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.SCIFI_CONCEPT_MACHINES.get(kind.id()).get())
                    .pattern("FCF").pattern("XSX").pattern("FCF")
                    .define('F', frame)
                    .define('C', circuit)
                    .define('S', superconductingCoil)
                    .define('X', catalyst)
                    .unlockedBy("has_concept_catalyst", has(catalyst))
                    .save(consumer, UltraTech.id(kind.id()));
        }
    }

    private static void cosmicMegamachineRecipes(Consumer<FinishedRecipe> consumer) {
        Item spacetimeFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SPACETIME)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item nihilityFrame = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.NIHILITY)
                .get(MultiblockPartType.MECHANICAL_FRAME).get();
        Item spacetimeCircuit = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.SPACETIME)
                .get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
        Item nihilityCircuit = ModItems.MULTIBLOCK_PART_ITEMS.get(MultiblockTier.NIHILITY)
                .get(MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
        Item superconductingCoil = ModItems.COIL_ITEMS.get("superconducting").get(CoilForm.FORMS.get(3)).get();

        for (CosmicMegamachineKind kind : CosmicMegamachineKind.values()) {
            Item frame = kind.stage() == 29 ? spacetimeFrame : nihilityFrame;
            Item circuit = kind.stage() == 29 ? spacetimeCircuit : nihilityCircuit;
            Item catalyst = switch (kind) {
                case QUANTUM_ENTANGLEMENT_NETWORK_CORE -> ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("bose_einstein_condensate").get();
                case FASTER_THAN_LIGHT_PARTICLE_ACCELERATOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("negative_mass_particle").get();
                case COSMIC_STRING_FORGE -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get();
                case BLACK_HOLE_FARM -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("micro_singularity_core").get();
                case DIMENSIONAL_ERODER -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("folded_membrane_fragment").get();
                case TEMPORAL_TRANSLOCATOR -> ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("time_shift_field").get();
            };
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.COSMIC_MEGAMACHINES.get(kind.id()).get())
                    .pattern("FCF").pattern("XSX").pattern("FCF")
                    .define('F', frame)
                    .define('C', circuit)
                    .define('S', superconductingCoil)
                    .define('X', catalyst)
                    .unlockedBy("has_cosmic_catalyst", has(catalyst))
                    .save(consumer, UltraTech.id(kind.id()));
        }
    }

    private static void ruinsRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.RUINS_EXCAVATOR.get())
                .pattern("SCS")
                .pattern(" B ")
                .pattern(" B ")
                .define('S', ModItems.STEEL_INGOT.get())
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .define('B', ModItems.ironBolt().get())
                .unlockedBy("has_basic_circuit", has(ModItems.BASIC_CIRCUIT.get()))
                .save(consumer, UltraTech.id("ruins_excavator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RUINS_DETECTOR.get())
                .pattern("RCR")
                .pattern("IPI")
                .pattern("SBS")
                .define('R', Items.REDSTONE)
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .define('I', ModItems.IRON_PLATE.get())
                .define('P', Items.COMPASS)
                .define('S', ModItems.STEEL_INGOT.get())
                .define('B', ModItems.ironBolt().get())
                .unlockedBy("has_compass", has(Items.COMPASS))
                .save(consumer, UltraTech.id("ruins_detector"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ARTIFACT_ANALYSIS_TERMINAL.get())
                .pattern("ACA")
                .pattern("TPT")
                .pattern("SBS")
                .define('A', ModItems.ADVANCED_CIRCUIT.get())
                .define('C', ModItems.COPPER_PLATE.get())
                .define('T', ModItems.NATIVE_INGOTS.get("titanium").get())
                .define('P', ModItems.IRON_PLATE.get())
                .define('S', ModItems.STEEL_INGOT.get())
                .define('B', ModItems.ironBolt().get())
                .unlockedBy("has_advanced_circuit", has(ModItems.ADVANCED_CIRCUIT.get()))
                .save(consumer, UltraTech.id("artifact_analysis_terminal"));

        for (int tier = 1; tier <= 5; tier++) {
            Item previous = tier == 1 ? Items.COMPASS : ModItems.ARCHAEOLOGICAL_SCANNERS.get(tier - 1).get();
            ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.ARCHAEOLOGICAL_SCANNERS.get(tier).get())
                    .pattern("ACA")
                    .pattern("IPI")
                    .pattern("SBS")
                    .define('A', tier <= 2 ? ModItems.BASIC_CIRCUIT.get() : ModItems.ADVANCED_CIRCUIT.get())
                    .define('C', Items.ENDER_EYE)
                    .define('I', previous)
                    .define('P', ModItems.IRON_PLATE.get())
                    .define('S', ModItems.STEEL_INGOT.get())
                    .define('B', ModItems.ironBolt().get())
                    .unlockedBy("has_navigation_core", has(ModItems.SPACECRAFT_NAVIGATION_CORE.get()))
                    .save(consumer, UltraTech.id("archaeological_scanner_tier_" + tier));
        }
    }


    private static void stageOneRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLANK_KNOWLEDGE_BOOK.get())
                .requires(Items.BOOK)
                .requires(Items.PAPER)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(consumer, UltraTech.id("blank_knowledge_book"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RESEARCH_WOODEN_TABLE.get())
                .pattern("PBP")
                .pattern("FTF")
                .pattern("F F")
                .define('P', ItemTags.PLANKS)
                .define('B', Items.BOOK)
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('T', Items.CRAFTING_TABLE)
                .unlockedBy("has_wooden_frame", has(ModItems.WOODEN_FRAME.get()))
                .save(consumer, UltraTech.id("research_wooden_table"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WOODEN_FRAME.get())
                .pattern("P P")
                .pattern("SSS")
                .pattern(" P ")
                .define('P', ItemTags.PLANKS)
                .define('S', Items.STICK)
                .unlockedBy("has_planks", has(ItemTags.PLANKS))
                .save(consumer, UltraTech.id("wooden_frame"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STONE_MILLSTONE.get())
                .pattern("CCC")
                .pattern(" S ")
                .pattern(" S ")
                .define('C', Items.COBBLESTONE)
                .define('S', Items.STICK)
                .unlockedBy("has_cobblestone", has(Items.COBBLESTONE))
                .save(consumer, UltraTech.id("stone_millstone"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BELT_DRIVE_WHEEL.get())
                .pattern("LLL")
                .pattern(" S ")
                .pattern("SIS")
                .define('L', Items.LEATHER)
                .define('S', Items.STICK)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_leather", has(Items.LEATHER))
                .save(consumer, UltraTech.id("belt_drive_wheel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WOODEN_GEAR.get())
                .pattern("S S")
                .pattern("P P")
                .pattern("S S")
                .define('S', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_stick", has(Items.STICK))
                .save(consumer, UltraTech.id("wooden_gear"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ironBolt().get(), 2)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(consumer, UltraTech.id("iron_bolt_from_smithing_fallback"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.HAY_FEED.get())
                .requires(Items.WHEAT, 3)
                .unlockedBy("has_wheat", has(Items.WHEAT))
                .save(consumer, UltraTech.id("hay_feed"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.WRENCH.get())
                .pattern("B B")
                .pattern(" F ")
                .pattern(" B ")
                .define('B', ModItems.ironBolt().get())
                .define('F', ModItems.WOODEN_FRAME.get())
                .unlockedBy("has_iron_bolt", has(ModItems.ironBolt().get()))
                .save(consumer, UltraTech.id("wrench"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("animal_power_millstone").get())
                .pattern("FGF")
                .pattern("RSR")
                .pattern("FBF")
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('G', ModItems.WOODEN_GEAR.get())
                .define('S', ModItems.STONE_MILLSTONE.get())
                .define('B', ModItems.ironBolt().get())
                .define('R', researchData(1))
                .unlockedBy("has_research_stage_1", has(researchData(1)))
                .save(consumer, UltraTech.id("animal_power_millstone"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WOODEN_ITEM_PIPE.get(), 4)
                .pattern("GGG")
                .pattern("F F")
                .pattern(" F ")
                .define('G', Items.GLASS)
                .define('F', ModItems.WOODEN_FRAME.get())
                .unlockedBy("has_wooden_frame", has(ModItems.WOODEN_FRAME.get()))
                .save(consumer, UltraTech.id("wooden_item_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.HAND_CRANK.get())
                .pattern("G")
                .pattern("B")
                .pattern("F")
                .define('G', ModItems.WOODEN_GEAR.get())
                .define('B', ModItems.ironBolt().get())
                .define('F', ModItems.WOODEN_FRAME.get())
                .unlockedBy("has_wooden_gear", has(ModItems.WOODEN_GEAR.get()))
                .save(consumer, UltraTech.id("hand_crank"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, Items.BREAD)
                .requires(ModItems.FLOUR.get(), 3)
                .unlockedBy("has_flour", has(ModItems.FLOUR.get()))
                .save(consumer, UltraTech.id("bread_from_flour"));
    }


    private static void stageTwoRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WOODEN_WATER_WHEEL_BLADE.get())
                .pattern("PP ")
                .pattern("PS ")
                .pattern("  S")
                .define('P', ItemTags.PLANKS)
                .define('S', Items.STICK)
                .unlockedBy("has_planks", has(ItemTags.PLANKS))
                .save(consumer, UltraTech.id("wooden_water_wheel_blade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WOODEN_ROTOR.get())
                .pattern("SIS")
                .pattern(" I ")
                .pattern("SIS")
                .define('S', Items.STICK)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(consumer, UltraTech.id("wooden_rotor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("water_wheel").get())
                .pattern("BFB")
                .pattern("LMR")
                .pattern("BDB")
                .define('B', ModItems.ironBolt().get())
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('L', ModItems.WOODEN_WATER_WHEEL_BLADE.get())
                .define('R', ModItems.WOODEN_ROTOR.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("animal_power_millstone").get())
                .define('D', researchData(2))
                .unlockedBy("has_research_stage_2", has(researchData(2)))
                .save(consumer, UltraTech.id("water_wheel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("windmill_tower").get())
                .pattern("FRF")
                .pattern("GMW")
                .pattern("RDB")
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('R', ModItems.WOODEN_ROTOR.get())
                .define('G', ModItems.WOODEN_GEAR.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("water_wheel").get())
                .define('W', ModItems.BELT_DRIVE_WHEEL.get())
                .define('D', researchData(3))
                .define('B', ModItems.ironBolt().get())
                .unlockedBy("has_research_stage_3", has(researchData(3)))
                .save(consumer, UltraTech.id("windmill_tower"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WATER_FLOW_SENSOR.get())
                .pattern("B B")
                .pattern(" R ")
                .pattern(" F ")
                .define('B', ModItems.ironBolt().get())
                .define('R', Items.REDSTONE)
                .define('F', ModItems.WOODEN_FRAME.get())
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(consumer, UltraTech.id("water_flow_sensor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WOODEN_AQUEDUCT.get(), 4)
                .pattern("F F")
                .pattern(" G ")
                .pattern(" F ")
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('G', ModItems.WOODEN_GEAR.get())
                .unlockedBy("has_wooden_frame", has(ModItems.WOODEN_FRAME.get()))
                .save(consumer, UltraTech.id("wooden_aqueduct"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WET_GEAR.get())
                .pattern(" O ")
                .pattern(" G ")
                .pattern(" B ")
                .define('O', ModFluids.FLUID_SETS.get("lubricant_oil").bucket.get())
                .define('G', ModItems.WOODEN_GEAR.get())
                .define('B', ModItems.ironBolt().get())
                .unlockedBy("has_wooden_gear", has(ModItems.WOODEN_GEAR.get()))
                .save(consumer, UltraTech.id("wet_gear"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BASIC_KINETIC_BUFFER.get())
                .pattern("FBF")
                .pattern("BGB")
                .pattern("FBF")
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('B', ModItems.ironBolt().get())
                .define('G', ModItems.WET_GEAR.get())
                .unlockedBy("has_wet_gear", has(ModItems.WET_GEAR.get()))
                .save(consumer, UltraTech.id("basic_kinetic_buffer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.KINETIC_OUTPUT_SHAFT.get())
                .pattern(" B ")
                .pattern("FGF")
                .pattern(" B ")
                .define('B', ModItems.ironBolt().get())
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('G', ModItems.WET_GEAR.get())
                .unlockedBy("has_water_wheel", has(ModBlocks.STAGE_MACHINES.get("water_wheel").get()))
                .save(consumer, UltraTech.id("kinetic_output_shaft"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WOODEN_FLUID_PIPE.get(), 4)
                .pattern("GGG")
                .pattern("F F")
                .pattern(" F ")
                .define('G', Items.GLASS)
                .define('F', ModItems.WOODEN_FRAME.get())
                .unlockedBy("has_wooden_frame", has(ModItems.WOODEN_FRAME.get()))
                .save(consumer, UltraTech.id("wooden_fluid_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WATER_POWERED_CONVEYOR.get(), 2)
                .pattern(" F ")
                .pattern("BGB")
                .pattern(" F ")
                .define('F', ModItems.WOODEN_FRAME.get())
                .define('B', ModItems.BELT_DRIVE_WHEEL.get())
                .define('G', ModItems.WET_GEAR.get())
                .unlockedBy("has_wet_gear", has(ModItems.WET_GEAR.get()))
                .save(consumer, UltraTech.id("water_powered_conveyor"));
    }

    private static void stageFourRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike steelRod = ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.ROD).get();
        ItemLike bronzeGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("bronze").get(AlloyComponent.GEAR).get();
        gearGroupRecipes(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TRANSMISSION_SHAFT.get())
                .pattern(" R ")
                .pattern(" G ")
                .pattern(" R ")
                .define('R', steelRod)
                .define('G', bronzeGear)
                .unlockedBy("has_steel_rod", has(steelRod))
                .save(consumer, UltraTech.id("transmission_shaft"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.TORQUE_WRENCH.get())
                .pattern("B B")
                .pattern(" R ")
                .pattern(" B ")
                .define('B', ModItems.ironBolt().get())
                .define('R', steelRod)
                .unlockedBy("has_steel_rod", has(steelRod))
                .save(consumer, UltraTech.id("torque_wrench"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.POWER_MONITOR.get())
                .pattern(" R ")
                .pattern("BCB")
                .pattern(" R ")
                .define('R', Items.REDSTONE)
                .define('B', ModItems.ironBolt().get())
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .unlockedBy("has_basic_circuit", has(ModItems.BASIC_CIRCUIT.get()))
                .save(consumer, UltraTech.id("power_monitor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("mechanical_gearbox").get())
                .pattern("BGB")
                .pattern("RMR")
                .pattern("DCB")
                .define('B', ModItems.ironBolt().get())
                .define('G', bronzeGear)
                .define('R', steelRod)
                .define('M', ModBlocks.STAGE_MACHINES.get("windmill_tower").get())
                .define('D', researchData(4))
                .define('C', ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.CASING).get())
                .unlockedBy("has_research_stage_4", has(researchData(4)))
                .save(consumer, UltraTech.id("mechanical_gearbox"));
    }

    private static void gearGroupRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GEAR_GROUP_ITEMS.get("wooden").get())
                .pattern("GSG")
                .pattern("SRS")
                .pattern("GSG")
                .define('G', ModItems.WOODEN_GEAR.get())
                .define('S', Items.STICK)
                .define('R', Items.OAK_PLANKS)
                .unlockedBy("has_wooden_gear", has(ModItems.WOODEN_GEAR.get()))
                .save(consumer, UltraTech.id("wooden_gear_group"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GEAR_GROUP_ITEMS.get("wet").get())
                .pattern("GWG")
                .pattern("WRW")
                .pattern("GWG")
                .define('G', ModItems.WET_GEAR.get())
                .define('W', ModItems.wire("copper"))
                .define('R', ModItems.WOODEN_ROTOR.get())
                .unlockedBy("has_wet_gear", has(ModItems.WET_GEAR.get()))
                .save(consumer, UltraTech.id("wet_gear_group"));

        gearGroupRecipe(consumer, "bronze", "bronze");
        gearGroupRecipe(consumer, "steel", "steel");
        gearGroupRecipe(consumer, "titanium", "titanium");
        gearGroupRecipe(consumer, "tungsten", "tungsten");
        gearGroupRecipe(consumer, "shadow", "shadow_alloy");
        gearGroupRecipe(consumer, "quantum", "quantum_alloy");
        gearGroupRecipe(consumer, "nihility", "nihility_alloy");
    }

    private static void gearGroupRecipe(Consumer<FinishedRecipe> consumer, String tierId, String materialId) {
        ItemLike gear = ModItems.MATERIAL_COMPONENT_ITEMS.get(materialId).get(AlloyComponent.GEAR).get();
        ItemLike rod = ModItems.MATERIAL_COMPONENT_ITEMS.get(materialId).get(AlloyComponent.ROD).get();
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GEAR_GROUP_ITEMS.get(tierId).get())
                .pattern(" G ")
                .pattern("GRG")
                .pattern(" G ")
                .define('G', gear)
                .define('R', rod)
                .unlockedBy("has_" + materialId + "_gear", has(gear))
                .save(consumer, UltraTech.id(tierId + "_gear_group"));
    }

    private static void stageFiveRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike copperPlate = ModItems.COPPER_PLATE.get();
        ItemLike copperBolt = fastener("copper", "bolt");
        ItemLike ironBolt = ModItems.ironBolt().get();
        ItemLike steelRod = ModItems.STEEL_ROD.get();
        ItemLike steelPlate = ModItems.STEEL_PLATE.get();
        ItemLike bronzeGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("bronze").get(AlloyComponent.GEAR).get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COPPER_BOILER_SHELL.get())
                .pattern("PPP")
                .pattern("B B")
                .pattern("PPP")
                .define('P', copperPlate)
                .define('B', copperBolt)
                .unlockedBy("has_copper_plate", has(copperPlate))
                .save(consumer, UltraTech.id("copper_boiler_shell"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COPPER_PIPE.get(), 3)
                .pattern("PPP")
                .define('P', copperPlate)
                .unlockedBy("has_copper_plate", has(copperPlate))
                .save(consumer, UltraTech.id("copper_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SAFETY_VALVE.get())
                .pattern(" R ")
                .pattern("BCB")
                .pattern(" B ")
                .define('R', Items.REDSTONE)
                .define('B', ironBolt)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(consumer, UltraTech.id("safety_valve"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STEAM_PISTON.get())
                .pattern("B B")
                .pattern("PRP")
                .pattern("B B")
                .define('B', ironBolt)
                .define('P', copperPlate)
                .define('R', steelRod)
                .unlockedBy("has_steel_rod", has(steelRod))
                .save(consumer, UltraTech.id("steam_piston"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get())
                .pattern("PGP")
                .pattern("CWC")
                .pattern("BSB")
                .define('P', ModItems.COPPER_PIPE.get())
                .define('G', bronzeGear)
                .define('C', copperPlate)
                .define('W', ModItems.STEAM_PISTON.get())
                .define('B', ironBolt)
                .define('S', ModBlocks.KINETIC_OUTPUT_SHAFT.get())
                .unlockedBy("has_low_pressure_boiler", has(ModBlocks.STAGE_MACHINES.get("low_pressure_boiler").get()))
                .save(consumer, UltraTech.id("low_pressure_steam_turbine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STRAIN_ENERGY_PIPE.get(), 4)
                .pattern("WGW")
                .pattern("WWW")
                .pattern("WGW")
                .define('W', ModItems.wire("copper"))
                .define('G', bronzeGear)
                .unlockedBy("has_copper_wire", has(ModItems.wire("copper")))
                .save(consumer, UltraTech.id("strain_energy_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.REINFORCED_STRAIN_ENERGY_PIPE.get(), 4)
                .pattern("SGS")
                .pattern("SPS")
                .pattern("SGS")
                .define('S', ModItems.wire("steel"))
                .define('G', bronzeGear)
                .define('P', ModBlocks.STRAIN_ENERGY_PIPE.get())
                .unlockedBy("has_strain_energy_pipe", has(ModBlocks.STRAIN_ENERGY_PIPE.get()))
                .save(consumer, UltraTech.id("reinforced_strain_energy_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RESONANT_STRAIN_ENERGY_PIPE.get(), 4)
                .pattern("QGQ")
                .pattern("QPQ")
                .pattern("QGQ")
                .define('Q', ModItems.wire("quantum_alloy"))
                .define('G', bronzeGear)
                .define('P', ModBlocks.REINFORCED_STRAIN_ENERGY_PIPE.get())
                .unlockedBy("has_reinforced_strain_energy_pipe", has(ModBlocks.REINFORCED_STRAIN_ENERGY_PIPE.get()))
                .save(consumer, UltraTech.id("resonant_strain_energy_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("low_pressure_boiler").get())
                .pattern("PVP")
                .pattern("SMW")
                .pattern("DBF")
                .define('P', ModItems.COPPER_PIPE.get())
                .define('V', ModItems.SAFETY_VALVE.get())
                .define('S', ModItems.COPPER_BOILER_SHELL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("mechanical_gearbox").get())
                .define('W', ModItems.STEAM_PISTON.get())
                .define('D', researchData(5))
                .define('B', ironBolt)
                .define('F', ModItems.WOODEN_FRAME.get())
                .unlockedBy("has_research_stage_5", has(researchData(5)))
                .save(consumer, UltraTech.id("low_pressure_boiler"));
    }

    private static void stageSixRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike steelPlate = ModItems.STEEL_PLATE.get();
        ItemLike steelBolt = fastener("steel", "bolt");
        ItemLike ironBolt = ModItems.ironBolt().get();
        ItemLike steelRod = ModItems.STEEL_ROD.get();
        ItemLike bronzeGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("bronze").get(AlloyComponent.GEAR).get();
        ItemLike steelCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.CASING).get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STEEL_PRESSURE_VESSEL.get())
                .pattern("PPP")
                .pattern("B B")
                .pattern("PPP")
                .define('P', steelPlate)
                .define('B', steelBolt)
                .unlockedBy("has_steel_plate", has(steelPlate))
                .save(consumer, UltraTech.id("steel_pressure_vessel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HIGH_PRESSURE_PIPE.get(), 2)
                .pattern("BPB")
                .pattern(" P ")
                .pattern("BPB")
                .define('P', steelPlate)
                .define('B', steelBolt)
                .unlockedBy("has_steel_plate", has(steelPlate))
                .save(consumer, UltraTech.id("high_pressure_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRESSURE_GAUGE.get())
                .pattern("GCG")
                .pattern(" R ")
                .define('G', Items.GLASS)
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(consumer, UltraTech.id("pressure_gauge"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REINFORCED_PISTON.get())
                .pattern("BBB")
                .pattern("PRP")
                .pattern("BBB")
                .define('B', ironBolt)
                .define('P', steelPlate)
                .define('R', steelRod)
                .unlockedBy("has_steel_plate", has(steelPlate))
                .save(consumer, UltraTech.id("reinforced_piston"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get())
                .pattern("PGP")
                .pattern("CWC")
                .pattern("BTB")
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('G', ModItems.PRESSURE_GAUGE.get())
                .define('C', steelCasing)
                .define('W', ModItems.REINFORCED_PISTON.get())
                .define('B', ironBolt)
                .define('T', ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get())
                .unlockedBy("has_high_pressure_boiler", has(ModBlocks.STAGE_MACHINES.get("high_pressure_boiler").get()))
                .save(consumer, UltraTech.id("high_pressure_steam_turbine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("high_pressure_boiler").get())
                .pattern("PVP")
                .pattern("HMW")
                .pattern("DBG")
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('V', ModItems.SAFETY_VALVE.get())
                .define('H', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("low_pressure_boiler").get())
                .define('W', ModItems.REINFORCED_PISTON.get())
                .define('D', researchData(6))
                .define('B', ironBolt)
                .define('G', ModItems.PRESSURE_GAUGE.get())
                .unlockedBy("has_research_stage_6", has(researchData(6)))
                .save(consumer, UltraTech.id("high_pressure_boiler"));
        consumer.accept(ResearchShapedFinishedRecipe.advancedKineticBuffer());
    }

    private static void stageSevenToTwelveRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike ironBolt = ModItems.ironBolt().get();
        ItemLike steelRod = ModItems.STEEL_ROD.get();
        ItemLike steelGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.GEAR).get();
        ItemLike steelCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.CASING).get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("steam_turbine").get())
                .pattern("PGP")
                .pattern("HMW")
                .pattern("RDB")
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('G', ModItems.PRESSURE_GAUGE.get())
                .define('H', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("high_pressure_boiler").get())
                .define('W', ModItems.REINFORCED_PISTON.get())
                .define('R', researchData(7))
                .define('D', ModItems.STEAM_PISTON.get())
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_7", has(researchData(7)))
                .save(consumer, UltraTech.id("steam_turbine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("stirling_engine").get())
                .pattern("PVP")
                .pattern("HMW")
                .pattern("RDB")
                .define('P', ModItems.COPPER_PIPE.get())
                .define('V', ModItems.SAFETY_VALVE.get())
                .define('H', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("steam_turbine").get())
                .define('W', ModItems.STEAM_PISTON.get())
                .define('R', researchData(8))
                .define('D', steelRod)
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_8", has(researchData(8)))
                .save(consumer, UltraTech.id("stirling_engine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("piston_combustion_engine").get())
                .pattern("RCR")
                .pattern("PMB")
                .pattern("SGD")
                .define('R', steelRod)
                .define('C', steelCasing)
                .define('P', ModItems.REINFORCED_PISTON.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("stirling_engine").get())
                .define('B', ironBolt)
                .define('S', steelGear)
                .define('G', ModItems.PRESSURE_GAUGE.get())
                .define('D', researchData(9))
                .unlockedBy("has_research_stage_9", has(researchData(9)))
                .save(consumer, UltraTech.id("piston_combustion_engine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("turbo_combustion_engine").get())
                .pattern("HGH")
                .pattern("PMB")
                .pattern("RDC")
                .define('H', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('G', ModItems.PRESSURE_GAUGE.get())
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("piston_combustion_engine").get())
                .define('B', ironBolt)
                .define('R', steelRod)
                .define('D', researchData(10))
                .define('C', steelCasing)
                .unlockedBy("has_research_stage_10", has(researchData(10)))
                .save(consumer, UltraTech.id("turbo_combustion_engine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("gas_turbine").get())
                .pattern("CGC")
                .pattern("PMH")
                .pattern("RDB")
                .define('C', steelCasing)
                .define('G', steelGear)
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("turbo_combustion_engine").get())
                .define('H', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('R', steelRod)
                .define('D', researchData(11))
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_11", has(researchData(11)))
                .save(consumer, UltraTech.id("gas_turbine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("thermoelectric_generator").get())
                .pattern("PCP")
                .pattern("HMG")
                .pattern("RDB")
                .define('P', ModItems.COPPER_PIPE.get())
                .define('C', steelCasing)
                .define('H', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("gas_turbine").get())
                .define('G', ModItems.PRESSURE_GAUGE.get())
                .define('R', steelRod)
                .define('D', researchData(12))
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_12", has(researchData(12)))
                .save(consumer, UltraTech.id("thermoelectric_generator"));
    }

    private static void stageThirteenToEighteenRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike ironBolt = ModItems.ironBolt().get();
        ItemLike steelCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.CASING).get();
        ItemLike steelGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.GEAR).get();
        ItemLike stainlessCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("stainless_steel").get(AlloyComponent.CASING).get();
        ItemLike stainlessGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("stainless_steel").get(AlloyComponent.GEAR).get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("dc_converter_station").get())
                .pattern("WCW")
                .pattern("GMH")
                .pattern("RDB")
                .define('W', ModItems.COPPER_WIRE.get())
                .define('C', steelCasing)
                .define('G', steelGear)
                .define('M', ModBlocks.STAGE_MACHINES.get("thermoelectric_generator").get())
                .define('H', ModItems.BASIC_CIRCUIT.get())
                .define('R', researchData(13))
                .define('D', ModItems.PRESSURE_GAUGE.get())
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_13", has(researchData(13)))
                .save(consumer, UltraTech.id("dc_converter_station"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("ac_substation_tower").get())
                .pattern("WCW")
                .pattern("GMH")
                .pattern("RDB")
                .define('W', ModItems.COPPER_WIRE.get())
                .define('C', steelCasing)
                .define('G', steelGear)
                .define('M', ModBlocks.STAGE_MACHINES.get("dc_converter_station").get())
                .define('H', ModItems.ADVANCED_CIRCUIT.get())
                .define('R', researchData(14))
                .define('D', ModItems.PRESSURE_GAUGE.get())
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_14", has(researchData(14)))
                .save(consumer, UltraTech.id("ac_substation_tower"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("photovoltaic_matrix").get())
                .pattern("SWS")
                .pattern("CMC")
                .pattern("RDB")
                .define('S', ModItems.SILICON_WAFER.get())
                .define('W', ModItems.COPPER_WIRE.get())
                .define('C', steelCasing)
                .define('M', ModBlocks.STAGE_MACHINES.get("ac_substation_tower").get())
                .define('R', researchData(15))
                .define('D', ModItems.ADVANCED_CIRCUIT.get())
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_15", has(researchData(15)))
                .save(consumer, UltraTech.id("photovoltaic_matrix"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("solar_thermal_collector").get())
                .pattern("PCP")
                .pattern("HMW")
                .pattern("RDB")
                .define('P', ModItems.COPPER_PIPE.get())
                .define('C', ModItems.COPPER_WIRE.get())
                .define('H', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("photovoltaic_matrix").get())
                .define('W', ModItems.SILICON_WAFER.get())
                .define('R', researchData(16))
                .define('D', ModItems.ADVANCED_CIRCUIT.get())
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_16", has(researchData(16)))
                .save(consumer, UltraTech.id("solar_thermal_collector"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("fission_reactor").get())
                .pattern("UCU")
                .pattern("PMH")
                .pattern("RDB")
                .define('U', ModItems.URANIUM_INGOT.get())
                .define('C', stainlessCasing)
                .define('P', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("solar_thermal_collector").get())
                .define('H', ModItems.ADVANCED_CIRCUIT.get())
                .define('R', researchData(17))
                .define('D', ModItems.PRESSURE_GAUGE.get())
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_17", has(researchData(17)))
                .save(consumer, UltraTech.id("fission_reactor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("breeder_reactor").get())
                .pattern("UGU")
                .pattern("CMH")
                .pattern("RDB")
                .define('U', ModItems.URANIUM_INGOT.get())
                .define('G', stainlessGear)
                .define('C', stainlessCasing)
                .define('M', ModBlocks.STAGE_MACHINES.get("fission_reactor").get())
                .define('H', ModItems.ADVANCED_CIRCUIT.get())
                .define('R', researchData(18))
                .define('D', ModItems.PRESSURE_GAUGE.get())
                .define('B', ironBolt)
                .unlockedBy("has_research_stage_18", has(researchData(18)))
                .save(consumer, UltraTech.id("breeder_reactor"));
    }

    private static void stageNineteenToTwentyFourRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike ironBolt = ModItems.ironBolt().get();
        ItemLike stainlessCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("stainless_steel").get(AlloyComponent.CASING).get();
        ItemLike stainlessGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("stainless_steel").get(AlloyComponent.GEAR).get();
        ItemLike titaniumCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("titanium_alloy").get(AlloyComponent.CASING).get();
        ItemLike titaniumGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("titanium_alloy").get(AlloyComponent.GEAR).get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("molten_salt_reactor").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', stainlessCasing).define('G', stainlessGear)
                .define('P', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("breeder_reactor").get())
                .define('H', ModItems.ADVANCED_CIRCUIT.get()).define('R', researchData(19))
                .define('D', ModItems.PRESSURE_GAUGE.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_19", has(researchData(19)))
                .save(consumer, UltraTech.id("molten_salt_reactor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("deuterium_fusion_reactor").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', stainlessCasing).define('G', stainlessGear)
                .define('P', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("molten_salt_reactor").get())
                .define('H', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('R', researchData(20))
                .define('D', ModItems.PRESSURE_GAUGE.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_20", has(researchData(20)))
                .save(consumer, UltraTech.id("deuterium_fusion_reactor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("helium_fusion_reactor").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', titaniumCasing).define('G', titaniumGear)
                .define('P', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("deuterium_fusion_reactor").get())
                .define('H', ModItems.HELIUM3_CAPSULE.get()).define('R', researchData(21))
                .define('D', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_21", has(researchData(21)))
                .save(consumer, UltraTech.id("helium_fusion_reactor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("proton_accelerator").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', titaniumCasing).define('G', titaniumGear)
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("helium_fusion_reactor").get())
                .define('H', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('R', researchData(22))
                .define('D', ModItems.ADVANCED_CIRCUIT.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_22", has(researchData(22)))
                .save(consumer, UltraTech.id("proton_accelerator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("tokamak_ring").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', titaniumCasing).define('G', titaniumGear)
                .define('P', ModItems.STEEL_PRESSURE_VESSEL.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("proton_accelerator").get())
                .define('H', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('R', researchData(23))
                .define('D', ModItems.HELIUM3_CAPSULE.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_23", has(researchData(23)))
                .save(consumer, UltraTech.id("tokamak_ring"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("laser_fusion_chamber").get())
                .pattern("SCS").pattern("PMH").pattern("RDB")
                .define('S', ModItems.SILICON_WAFER.get()).define('C', titaniumCasing)
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("tokamak_ring").get())
                .define('H', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('R', researchData(24))
                .define('D', ModItems.ADVANCED_CIRCUIT.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_24", has(researchData(24)))
                .save(consumer, UltraTech.id("laser_fusion_chamber"));
    }

    private static void stageTwentyFiveToThirtyRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike ironBolt = ModItems.ironBolt().get();
        ItemLike titaniumCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("titanium_alloy").get(AlloyComponent.CASING).get();
        ItemLike quantumCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("quantum_alloy").get(AlloyComponent.CASING).get();
        ItemLike quantumGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("quantum_alloy").get(AlloyComponent.GEAR).get();
        ItemLike spacetimeCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("spacetime_alloy").get(AlloyComponent.CASING).get();
        ItemLike spacetimeGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("spacetime_alloy").get(AlloyComponent.GEAR).get();
        ItemLike cosmicCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("cosmic_alloy").get(AlloyComponent.CASING).get();
        ItemLike cosmicGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("cosmic_alloy").get(AlloyComponent.GEAR).get();
        ItemLike nihilityCasing = ModItems.MATERIAL_COMPONENT_ITEMS.get("nihility_alloy").get(AlloyComponent.CASING).get();
        ItemLike nihilityGear = ModItems.MATERIAL_COMPONENT_ITEMS.get("nihility_alloy").get(AlloyComponent.GEAR).get();
        ItemLike superconductingCoil = ModItems.COIL_ITEMS.get("superconducting").get(CoilForm.FORMS.get(3)).get();
        ItemLike strangeMatterPrecursor = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("strange_matter_precursor").get();
        ItemLike spacetimeAnchor = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("spacetime_anchor").get();
        ItemLike casimirCrystal = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("casimir_crystal").get();
        ItemLike microSingularityCore = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("micro_singularity_core").get();
        ItemLike cosmicStringFragment = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("cosmic_string_fragment").get();
        ItemLike ultimateTopologicalComposite = ModItems.SCIFI_MEGASTRUCTURE_ITEMS.get("ultimate_topological_composite").get();
        ItemLike magneticConfinementBottle = ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("magnetic_confinement_bottle").get();
        ItemLike superconductingMagnet = ModItems.SCIFI_CONCEPT_MACHINE_ITEMS.get("superconducting_magnet").get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("muon_generator").get())
                .pattern("TCT").pattern("PMH").pattern("RDB")
                .define('T', titaniumCasing).define('C', superconductingCoil)
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("laser_fusion_chamber").get())
                .define('H', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('R', researchData(25))
                .define('D', ModItems.ADVANCED_CIRCUIT.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_25", has(researchData(25)))
                .save(consumer, UltraTech.id("muon_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("strange_matter_compressor").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', quantumCasing).define('G', quantumGear)
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("muon_generator").get())
                .define('H', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('R', researchData(26))
                .define('D', strangeMatterPrecursor).define('B', ironBolt)
                .unlockedBy("has_research_stage_26", has(researchData(26)))
                .save(consumer, UltraTech.id("strange_matter_compressor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("degenerate_matter_generator").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', quantumCasing).define('G', quantumGear)
                .define('P', ModItems.HIGH_PRESSURE_PIPE.get())
                .define('M', ModBlocks.STAGE_MACHINES.get("strange_matter_compressor").get())
                .define('H', superconductingMagnet).define('R', researchData(27))
                .define('D', strangeMatterPrecursor).define('B', ironBolt)
                .unlockedBy("has_research_stage_27", has(researchData(27)))
                .save(consumer, UltraTech.id("degenerate_matter_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("antimatter_collector").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', quantumCasing).define('G', quantumGear)
                .define('P', spacetimeAnchor)
                .define('M', ModBlocks.STAGE_MACHINES.get("degenerate_matter_generator").get())
                .define('H', magneticConfinementBottle).define('R', researchData(28))
                .define('D', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_28", has(researchData(28)))
                .save(consumer, UltraTech.id("antimatter_collector"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("casimir_extractor").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', quantumCasing).define('G', quantumGear)
                .define('P', spacetimeAnchor)
                .define('M', ModBlocks.STAGE_MACHINES.get("antimatter_collector").get())
                .define('H', casimirCrystal).define('R', researchData(28))
                .define('D', ModItems.ADVANCED_CIRCUIT.get()).define('B', ironBolt)
                .unlockedBy("has_research_stage_28", has(researchData(28)))
                .save(consumer, UltraTech.id("casimir_extractor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("singularity_generator").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', spacetimeCasing).define('G', spacetimeGear)
                .define('P', casimirCrystal)
                .define('M', ModBlocks.STAGE_MACHINES.get("casimir_extractor").get())
                .define('H', superconductingMagnet).define('R', researchData(29))
                .define('D', microSingularityCore).define('B', ironBolt)
                .unlockedBy("has_research_stage_29", has(researchData(29)))
                .save(consumer, UltraTech.id("singularity_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("void_energy_siphon").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', spacetimeCasing).define('G', spacetimeGear)
                .define('P', spacetimeAnchor)
                .define('M', ModBlocks.STAGE_MACHINES.get("singularity_generator").get())
                .define('H', microSingularityCore).define('R', researchData(29))
                .define('D', casimirCrystal).define('B', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get())
                .unlockedBy("has_research_stage_29", has(researchData(29)))
                .save(consumer, UltraTech.id("void_energy_siphon"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("cosmic_gate").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', cosmicCasing).define('G', cosmicGear)
                .define('P', cosmicStringFragment)
                .define('M', ModBlocks.STAGE_MACHINES.get("void_energy_siphon").get())
                .define('H', spacetimeAnchor).define('R', researchData(30))
                .define('D', casimirCrystal).define('B', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get())
                .unlockedBy("has_research_stage_30", has(researchData(30)))
                .save(consumer, UltraTech.id("cosmic_gate"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("nihility_engine").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', cosmicCasing).define('G', cosmicGear)
                .define('P', cosmicStringFragment)
                .define('M', ModBlocks.STAGE_MACHINES.get("cosmic_gate").get())
                .define('H', microSingularityCore).define('R', researchData(30))
                .define('D', ultimateTopologicalComposite).define('B', ModItems.CONTROLLED_ENERGY_TRANSFORMER.get())
                .unlockedBy("has_research_stage_30", has(researchData(30)))
                .save(consumer, UltraTech.id("nihility_engine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get("genesis_core").get())
                .pattern("CGC").pattern("PMH").pattern("RDB")
                .define('C', nihilityCasing).define('G', nihilityGear)
                .define('P', cosmicStringFragment)
                .define('M', ModBlocks.STAGE_MACHINES.get("nihility_engine").get())
                .define('H', ModBlocks.STAGE_MACHINES.get("cosmic_gate").get()).define('R', researchData(30))
                .define('D', microSingularityCore).define('B', ultimateTopologicalComposite)
                .unlockedBy("has_research_stage_30", has(researchData(30)))
                .save(consumer, UltraTech.id("genesis_core"));
    }

    private static void fluidTankRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FLUID_TANK_BLOCKS.get("basic").get())
                .pattern("GPG")
                .pattern("PBP")
                .pattern("GPG")
                .define('G', Items.GLASS)
                .define('P', ModItems.COPPER_PLATE.get())
                .define('B', Items.BUCKET)
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(consumer, UltraTech.id("basic_fluid_tank"));

        for (int i = 1; i < FluidTankTier.TIERS.size(); i++) {
            FluidTankTier tier = FluidTankTier.TIERS.get(i);
            FluidTankTier previous = FluidTankTier.TIERS.get(i - 1);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get())
                    .pattern("PGP")
                    .pattern("GTG")
                    .pattern("PGP")
                    .define('P', upgradePlateForTankTier(tier))
                    .define('G', Items.GLASS)
                    .define('T', ModBlocks.FLUID_TANK_BLOCKS.get(previous.id()).get())
                    .unlockedBy("has_previous_tank", has(ModBlocks.FLUID_TANK_BLOCKS.get(previous.id()).get()))
                    .save(consumer, UltraTech.id(tier.blockName()));
        }
    }

    private static void venusRecipes(Consumer<FinishedRecipe> consumer) {
        TagKey<Item> heatPlate = futureComponentTag("plates", "nickel_superalloy");
        TagKey<Item> heatCasing = futureComponentTag("casings", "nickel_superalloy");
        TagKey<Item> acidSeal = futureComponentTag("seals", "high");
        TagKey<Item> highPressurePipe = futureComponentTag("pipes", "high");
        TagKey<Item> sensor = futureComponentTag("sensors", "sensor");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ATMOSPHERIC_EXTRACTOR.get())
                .pattern("PHP")
                .pattern("SCS")
                .pattern("PBP")
                .define('P', heatPlate)
                .define('H', highPressurePipe)
                .define('S', acidSeal)
                .define('C', heatCasing)
                .define('B', ModItems.BASIC_CIRCUIT.get())
                .unlockedBy("has_stage_28_research_data", has(researchData(28)))
                .save(consumer, UltraTech.id("atmospheric_extractor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.TIER5_INSULATED_SPACE_HELMET.get())
                .pattern("PPP")
                .pattern("PGP")
                .pattern("S S")
                .define('P', heatPlate)
                .define('G', Items.GLASS)
                .define('S', acidSeal)
                .unlockedBy("has_stage_28_research_data", has(researchData(28)))
                .save(consumer, UltraTech.id("tier5_insulated_space_helmet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.TIER5_INSULATED_SPACE_CHESTPLATE.get())
                .pattern("P P")
                .pattern("PSP")
                .pattern("PCP")
                .define('P', heatPlate)
                .define('S', sensor)
                .define('C', heatCasing)
                .unlockedBy("has_stage_28_research_data", has(researchData(28)))
                .save(consumer, UltraTech.id("tier5_insulated_space_chestplate"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.TIER5_INSULATED_SPACE_LEGGINGS.get())
                .pattern("PCP")
                .pattern("P P")
                .pattern("S S")
                .define('P', heatPlate)
                .define('C', heatCasing)
                .define('S', acidSeal)
                .unlockedBy("has_stage_28_research_data", has(researchData(28)))
                .save(consumer, UltraTech.id("tier5_insulated_space_leggings"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.TIER5_INSULATED_SPACE_BOOTS.get())
                .pattern("S S")
                .pattern("P P")
                .pattern("P P")
                .define('P', heatPlate)
                .define('S', acidSeal)
                .unlockedBy("has_stage_28_research_data", has(researchData(28)))
                .save(consumer, UltraTech.id("tier5_insulated_space_boots"));
    }

    private static ItemLike upgradePlateForTankTier(FluidTankTier tier) {
        return switch (tier.id()) {
            case "advanced" -> ModItems.STEEL_PLATE.get();
            case "elite", "ultimate" -> ModItems.MATERIAL_COMPONENT_ITEMS.get("titanium").get(AlloyComponent.PLATE).get();
            case "singularity", "spacetime" -> ModItems.MATERIAL_COMPONENT_ITEMS.get("quantum_alloy").get(AlloyComponent.PLATE).get();
            case "cosmic" -> ModItems.MATERIAL_COMPONENT_ITEMS.get("cosmic_alloy").get(AlloyComponent.PLATE).get();
            case "nihility" -> ModItems.MATERIAL_COMPONENT_ITEMS.get("nihility_alloy").get(AlloyComponent.PLATE).get();
            default -> ModItems.COPPER_PLATE.get();
        };
    }

    private static void industrialSteelRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.INDUSTRIAL_STEEL_BLOCK.get())
                .pattern("SS")
                .pattern("SS")
                .define('S', ModItems.STEEL_INGOT.get())
                .unlockedBy("has_steel_ingot", has(ModItems.STEEL_INGOT.get()))
                .save(consumer);

        stairBuilder(ModBlocks.INDUSTRIAL_STEEL_STAIRS.get(), Ingredient.of(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);
        slab(consumer, RecipeCategory.BUILDING_BLOCKS, ModBlocks.INDUSTRIAL_STEEL_SLAB.get(), ModBlocks.INDUSTRIAL_STEEL_BLOCK.get());
        fenceBuilder(ModBlocks.INDUSTRIAL_STEEL_FENCE.get(), Ingredient.of(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);
        fenceGateBuilder(ModBlocks.INDUSTRIAL_STEEL_FENCE_GATE.get(), Ingredient.of(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);
        buttonBuilder(ModBlocks.INDUSTRIAL_STEEL_BUTTON.get(), Ingredient.of(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);
        pressurePlate(consumer, ModBlocks.INDUSTRIAL_STEEL_PRESSURE_PLATE.get(), ModBlocks.INDUSTRIAL_STEEL_BLOCK.get());
        trapdoorBuilder(ModBlocks.INDUSTRIAL_STEEL_TRAPDOOR.get(), Ingredient.of(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);
        doorBuilder(ModBlocks.INDUSTRIAL_STEEL_DOOR.get(), Ingredient.of(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);
    }

    private static void multiblockRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLAST_FURNACE_CONSTRUCTION_MANUAL.get())
                .requires(Items.BOOK)
                .requires(ModItems.STEEL_PLATE.get())
                .unlockedBy("has_steel_plate", has(ModItems.STEEL_PLATE.get()))
                .save(consumer);

        tieredMultiblockComponentRecipes(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MULTIBLOCK_ASSEMBLY_WRENCH.get())
                .pattern(" RS")
                .pattern(" BR")
                .pattern("B  ")
                .define('R', ModItems.STEEL_ROD.get())
                .define('S', ModItems.STEEL_INGOT.get())
                .define('B', ModItems.ironBolt().get())
                .unlockedBy("has_steel_rod", has(ModItems.STEEL_ROD.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MULTIBLOCK_BLAST_FURNACE_CONTROLLER.get())
                .pattern("SPS")
                .pattern("ICI")
                .pattern("SBS")
                .define('S', ModBlocks.INDUSTRIAL_STEEL_BLOCK.get())
                .define('P', ModItems.STEEL_PLATE.get())
                .define('I', Items.IRON_INGOT)
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .define('B', ModItems.ironBolt().get())
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get())
                .pattern("S S")
                .pattern("SIS")
                .pattern("SSS")
                .define('S', ModBlocks.INDUSTRIAL_STEEL_BLOCK.get())
                .define('I', Items.HOPPER)
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get())
                .pattern("SSS")
                .pattern("SIS")
                .pattern("S S")
                .define('S', ModBlocks.INDUSTRIAL_STEEL_BLOCK.get())
                .define('I', Items.HOPPER)
                .unlockedBy("has_industrial_steel_block", has(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MULTIBLOCK_ENERGY_PORT.get())
                .pattern("SRS")
                .pattern("RCR")
                .pattern("SRS")
                .define('S', ModBlocks.INDUSTRIAL_STEEL_BLOCK.get())
                .define('R', Items.REDSTONE)
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .unlockedBy("has_basic_circuit", has(ModItems.BASIC_CIRCUIT.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MULTIBLOCK_FLUID_PORT.get())
                .pattern("SBS")
                .pattern("BPB")
                .pattern("SBS")
                .define('S', ModBlocks.INDUSTRIAL_STEEL_BLOCK.get())
                .define('B', Items.BUCKET)
                .define('P', ModItems.COPPER_PIPE.get())
                .unlockedBy("has_copper_pipe", has(ModItems.COPPER_PIPE.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get())
                .pattern("SRS")
                .pattern("RPR")
                .pattern("SBS")
                .define('S', ModBlocks.INDUSTRIAL_STEEL_BLOCK.get())
                .define('R', Items.REDSTONE)
                .define('P', ModItems.COPPER_PIPE.get())
                .define('B', Items.BUCKET)
                .unlockedBy("has_copper_pipe", has(ModItems.COPPER_PIPE.get()))
                .save(consumer);
    }

    private static void tieredMultiblockComponentRecipes(Consumer<FinishedRecipe> consumer) {
        for (MultiblockTier tier : MultiblockTier.values()) {
            ItemLike material = multiblockTierMaterial(tier);
            ItemLike frame = ModItems.multiblockPart(tier, MultiblockPartType.MECHANICAL_FRAME).get();
            multiblockPartRecipes(consumer, tier, material, frame);

            for (MultiblockComponentType componentType : MultiblockComponentType.values()) {
                ItemLike core = multiblockComponentCore(tier, componentType);
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.multiblockComponent(tier, componentType).get())
                        .pattern("MCM")
                        .pattern("CFC")
                        .pattern("MCM")
                        .define('M', material)
                        .define('C', core)
                        .define('F', frame)
                        .unlockedBy("has_" + tier.partItemName(MultiblockPartType.MECHANICAL_FRAME), has(frame))
                        .save(consumer);
            }
            for (MultiblockPortType portType : MultiblockPortType.values()) {
                ItemLike core = multiblockHatchCore(tier, portType);
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.multiblockPort(tier, portType).get())
                        .pattern("CCC")
                        .pattern("CHC")
                        .pattern("CFC")
                        .define('C', ModBlocks.multiblockCasing(tier).get())
                        .define('H', core)
                        .define('F', frame)
                        .unlockedBy("has_" + tier.casingBlockName(), has(ModBlocks.multiblockCasing(tier).get()))
                        .save(consumer);
            }
        }
    }

    private static void multiblockPartRecipes(Consumer<FinishedRecipe> consumer, MultiblockTier tier,
                                              ItemLike material, ItemLike frame) {
        ItemLike frameResult = ModItems.multiblockPart(tier, MultiblockPartType.MECHANICAL_FRAME).get();
        if (tier == MultiblockTier.BASIC) {
            consumer.accept(new ResearchShapedFinishedRecipe(
                    UltraTech.id(tier.partItemName(MultiblockPartType.MECHANICAL_FRAME)),
                    new ItemStack(frameResult.asItem(), 2),
                    tier.researchStage(),
                    tier.researchStage() * 4,
                    new String[]{"ICI", "C C", "ICI"},
                    Map.of("I", Items.IRON_INGOT, "C", Items.COPPER_INGOT),
                    Map.of("I", 4, "C", 4),
                    Items.IRON_INGOT));
        } else {
            MultiblockTier previous = MultiblockTier.values()[tier.ordinal() - 1];
            ItemLike previousFrame = ModItems.multiblockPart(previous, MultiblockPartType.MECHANICAL_FRAME).get();
            consumer.accept(new ResearchShapedFinishedRecipe(
                    UltraTech.id(tier.partItemName(MultiblockPartType.MECHANICAL_FRAME)),
                    new ItemStack(frameResult.asItem(), 2),
                    tier.researchStage(),
                    tier.researchStage() * 4,
                    new String[]{"MMM", "MFM", "MMM"},
                    Map.of("M", material, "F", previousFrame),
                    Map.of("M", 8, "F", 1),
                    previousFrame));
        }

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.multiblockPart(tier, MultiblockPartType.MACHINE_CIRCUIT_BOARD).get())
                .pattern("RMR")
                .pattern("FCF")
                .pattern("RMR")
                .define('R', Items.REDSTONE)
                .define('M', material)
                .define('F', frame)
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .unlockedBy("has_" + tier.partItemName(MultiblockPartType.MECHANICAL_FRAME), has(frame))
                .save(consumer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.multiblockPart(tier, MultiblockPartType.MECHANICAL_GEAR).get())
                .pattern(" M ")
                .pattern("MFM")
                .pattern(" M ")
                .define('M', material)
                .define('F', frame)
                .unlockedBy("has_" + tier.partItemName(MultiblockPartType.MECHANICAL_FRAME), has(frame))
                .save(consumer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.multiblockPart(tier, MultiblockPartType.THERMAL_DISSIPATION_COMPONENT).get())
                .pattern("MMM")
                .pattern("F F")
                .pattern("MMM")
                .define('M', material)
                .define('F', frame)
                .unlockedBy("has_" + tier.partItemName(MultiblockPartType.MECHANICAL_FRAME), has(frame))
                .save(consumer);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.multiblockPart(tier, MultiblockPartType.FIREBOX_COMPONENT).get())
                .pattern("MMM")
                .pattern("FTF")
                .pattern("MMM")
                .define('M', material)
                .define('F', frame)
                .define('T', ModItems.multiblockPart(tier, MultiblockPartType.THERMAL_DISSIPATION_COMPONENT).get())
                .unlockedBy("has_" + tier.partItemName(MultiblockPartType.THERMAL_DISSIPATION_COMPONENT),
                        has(ModItems.multiblockPart(tier, MultiblockPartType.THERMAL_DISSIPATION_COMPONENT).get()))
                .save(consumer);
    }

    private static ItemLike multiblockComponentCore(MultiblockTier tier, MultiblockComponentType componentType) {
        return switch (componentType) {
            case MACHINE_CASING -> ModItems.multiblockPart(tier, MultiblockPartType.MECHANICAL_FRAME).get();
            case REINFORCED_MACHINE_CASING -> ModItems.multiblockPart(tier, MultiblockPartType.MECHANICAL_GEAR).get();
            case MACHINE_VENT -> ModItems.multiblockPart(tier, MultiblockPartType.THERMAL_DISSIPATION_COMPONENT).get();
            case GEARBOX_CASING -> ModItems.multiblockPart(tier, MultiblockPartType.MECHANICAL_GEAR).get();
            case MACHINE_CIRCUITRY -> ModItems.multiblockPart(tier, MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
            case FIREBOX_CASING -> ModItems.multiblockPart(tier, MultiblockPartType.FIREBOX_COMPONENT).get();
        };
    }

    private static ItemLike multiblockTierMaterial(MultiblockTier tier) {
        if (tier == MultiblockTier.BASIC) {
            return Items.IRON_INGOT;
        }
        return ModItems.MATERIAL_COMPONENT_ITEMS.get(tier.materialId()).get(AlloyComponent.INGOT).get();
    }

    private static ItemLike multiblockHatchCore(MultiblockTier tier, MultiblockPortType portType) {
        return switch (portType) {
            case ITEM_INPUT, ITEM_OUTPUT -> Items.HOPPER;
            case ENERGY_INPUT, ENERGY_OUTPUT -> ModItems.multiblockPart(tier, MultiblockPartType.MACHINE_CIRCUIT_BOARD).get();
            case FLUID_INPUT -> ModItems.COPPER_PIPE.get();
            case FLUID_OUTPUT -> Items.BUCKET;
        };
    }

    private static void industrialCropRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.INDUSTRIAL_HEMP_SEEDS.get())
                .requires(ModItems.INDUSTRIAL_HEMP_FIBER.get())
                .unlockedBy("has_industrial_hemp_fiber", has(ModItems.INDUSTRIAL_HEMP_FIBER.get()))
                .save(consumer, UltraTech.id("industrial_hemp_seeds_from_fiber"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.SORGHUM_SEEDS.get())
                .requires(ModItems.SORGHUM.get())
                .unlockedBy("has_sorghum", has(ModItems.SORGHUM.get()))
                .save(consumer, UltraTech.id("sorghum_seeds_from_sorghum"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.BLUEBERRY_SEEDS.get())
                .requires(ModItems.BLUEBERRY.get())
                .unlockedBy("has_blueberry", has(ModItems.BLUEBERRY.get()))
                .save(consumer, UltraTech.id("blueberry_seeds_from_blueberry"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.CALENDULA_SEEDS.get())
                .requires(ModItems.CALENDULA.get())
                .unlockedBy("has_calendula", has(ModItems.CALENDULA.get()))
                .save(consumer, UltraTech.id("calendula_seeds_from_calendula"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.RUBBER_TREE_SEEDS.get())
                .requires(ModItems.RUBBER_TREE_FRUIT.get())
                .unlockedBy("has_rubber_tree_fruit", has(ModItems.RUBBER_TREE_FRUIT.get()))
                .save(consumer, UltraTech.id("rubber_tree_seeds_from_fruit"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.OIL_PALM_SEEDS.get())
                .requires(ModItems.OIL_PALM_FRUIT.get())
                .unlockedBy("has_oil_palm_fruit", has(ModItems.OIL_PALM_FRUIT.get()))
                .save(consumer, UltraTech.id("oil_palm_seeds_from_fruit"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, oilPalm("oil_palm_sapling"))
                .pattern(" L ")
                .pattern("SFS")
                .pattern(" S ")
                .define('L', Items.OAK_LEAVES)
                .define('S', ModBlocks.OIL_PALM_SEEDS.get())
                .define('F', ModItems.OIL_PALM_FRUIT.get())
                .unlockedBy("has_oil_palm_seed", has(ModBlocks.OIL_PALM_SEEDS.get()))
                .save(consumer, UltraTech.id("oil_palm_sapling"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.CASTOR_SEEDS.get())
                .requires(ModItems.CASTOR_BEAN.get())
                .unlockedBy("has_castor_bean", has(ModItems.CASTOR_BEAN.get()))
                .save(consumer, UltraTech.id("castor_seeds_from_bean"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.SISAL_SEEDS.get())
                .requires(ModItems.SISAL_BUNDLE.get())
                .unlockedBy("has_sisal_bundle", has(ModItems.SISAL_BUNDLE.get()))
                .save(consumer, UltraTech.id("sisal_seeds_from_bundle"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModBlocks.JOJOBA_SEEDS.get())
                .requires(ModItems.JOJOBA_BEAN.get())
                .unlockedBy("has_jojoba_bean", has(ModItems.JOJOBA_BEAN.get()))
                .save(consumer, UltraTech.id("jojoba_seeds_from_bean"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.RUBBER_TAPPING_KNIFE.get())
                .pattern(" I")
                .pattern("S ")
                .define('I', Items.IRON_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(consumer, UltraTech.id("rubber_tapping_knife"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubber("hand_kneaded_rubber"))
                .requires(rubber("coagulated_latex_sheet"))
                .requires(Items.BOWL)
                .unlockedBy("has_coagulated_latex_sheet", has(rubber("coagulated_latex_sheet")))
                .save(consumer, UltraTech.id("rubber/hand_kneaded_rubber"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubber("rough_rubber_ring"), 2)
                .requires(rubber("hand_kneaded_rubber"))
                .requires(Items.STRING)
                .unlockedBy("has_hand_kneaded_rubber", has(rubber("hand_kneaded_rubber")))
                .save(consumer, UltraTech.id("rubber/rough_rubber_ring"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, castor("castor_esterification_reagent"))
                .requires(chemical("carbon", ChemicalForm.POWDER))
                .requires(Items.SUGAR)
                .unlockedBy("has_castor_bean", has(ModItems.CASTOR_BEAN.get()))
                .save(consumer, UltraTech.id("castor/esterification_reagent"));
    }

    private static void industrialProcessMachineCraftingRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("primitive_mortar_workbench").get())
                .pattern("CSF")
                .pattern("PWP")
                .pattern("S S")
                .define('C', Items.CLAY_BALL)
                .define('S', ItemTags.SAND)
                .define('F', ModItems.STONE_MILLSTONE.get())
                .define('P', ItemTags.PLANKS)
                .define('W', Items.CRAFTING_TABLE)
                .unlockedBy("has_clay", has(Items.CLAY_BALL))
                .save(consumer, UltraTech.id("primitive_mortar_workbench"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("primitive_kiln").get())
                .pattern("BBB")
                .pattern("BFB")
                .pattern("CLC")
                .define('B', Items.BRICK)
                .define('C', Items.COBBLESTONE)
                .define('F', Items.CLAY_BALL)
                .define('L', ItemTags.LOGS)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(consumer, UltraTech.id("primitive_kiln"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("primitive_comminutor").get())
                .pattern("CSF")
                .pattern("P P")
                .pattern("CCC")
                .define('C', Items.COBBLESTONE)
                .define('S', Items.STICK)
                .define('F', ModItems.STONE_MILLSTONE.get())
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_cobblestone", has(Items.COBBLESTONE))
                .save(consumer, UltraTech.id("primitive_comminutor"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("primitive_wooden_tank").get())
                .pattern("PFP")
                .pattern("SBS")
                .pattern("PPP")
                .define('P', ItemTags.PLANKS)
                .define('B', Items.BOWL)
                .define('F', ModItems.WOODEN_GEAR.get())
                .define('S', Items.STRING)
                .unlockedBy("has_bowl", has(Items.BOWL))
                .save(consumer, UltraTech.id("primitive_wooden_tank"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("primitive_ceramic_tank").get())
                .pattern("BFB")
                .pattern("BCB")
                .pattern("BSB")
                .define('B', Items.BRICK)
                .define('C', ModItems.PRIMITIVE_INDUSTRY_ITEMS.get("ceramic_bowl").get())
                .define('F', Items.CLAY_BALL)
                .define('S', Items.STRING)
                .unlockedBy("has_ceramic_bowl", has(ModItems.PRIMITIVE_INDUSTRY_ITEMS.get("ceramic_bowl").get()))
                .save(consumer, UltraTech.id("primitive_ceramic_tank"));

        processMachineRecipe(consumer, "sorghum_harvester", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "sorghum_crusher", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "starch_separator", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "liquefaction_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "saccharification_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "fermentation_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "molecular_sieve_dehydration_tower", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "steam_explosion_machine", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "alkali_treatment_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "bleaching_system", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "pyrolysis_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "activation_furnace", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "ethylene_synthesis_tower", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "polymerization_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "ethylene_glycol_line", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "synthetic_rubber_line", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "esterification_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "spinning_machine", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "bioplastic_molder", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());

        processMachineRecipe(consumer, "latex_coagulation_vat", ModItems.BASIC_CIRCUIT.get(), ModItems.WOODEN_GEAR.get(), ModItems.WOODEN_FRAME.get());
        processMachineRecipe(consumer, "rubber_sheet_roller", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "rubber_smokehouse", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "rubber_seed_oil_press", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "rubber_vulcanization_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "rubber_compound_mixer", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());

        processMachineRecipe(consumer, "oil_palm_plantation", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "palm_steaming_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "palm_thresher", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "palm_digester_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_screw_press", ModItems.ADVANCED_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_clarification_pool", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "palm_refining_tower", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_fractionation_crystallizer", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_kernel_press", ModItems.ADVANCED_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_kernel_refining_tower", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_transesterification_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_saponification_kettle", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_biomass_power_furnace", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_activation_kiln", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "palm_feed_pelletizer", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.STEEL_PLATE.get());

        treeIndustryRecipes(consumer);

        processMachineRecipe(consumer, "castor_dehuller", ModItems.ADVANCED_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "castor_oil_press", ModItems.ADVANCED_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "castor_hydrolysis_kettle", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "castor_cracking_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "castor_polymerization_kettle", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "castor_isocyanate_synthesis_tower", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "castor_esterification_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());

        processMachineRecipe(consumer, "sisal_decorticator", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "sisal_washing_trough", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.WOODEN_FRAME.get());
        processMachineRecipe(consumer, "sisal_drying_kiln", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "sisal_carding_machine", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "sisal_spinning_machine", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "sisal_rope_maker", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "sisal_loom", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "sisal_wet_former", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());

        processMachineRecipe(consumer, "jojoba_dehuller", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "jojoba_cold_press", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "jojoba_precision_filter", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "jojoba_winterization_crystallizer", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "jojoba_blending_kettle", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "jojoba_vacuum_deaerator", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());

        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            if (isMineralOrPetroleumModule(machine.module())) {
                processMachineRecipe(consumer, machine.id(), circuitForProcessModule(machine.module()),
                        gearForProcessModule(machine.module()), plateForProcessModule(machine.module()));
            }
        }
    }

    private static boolean isMineralOrPetroleumModule(IndustrialProcessModule module) {
        return module == IndustrialProcessModule.IRON_METALLURGY
                || module == IndustrialProcessModule.COPPER_METALLURGY
                || module == IndustrialProcessModule.ALUMINUM_METALLURGY
                || module == IndustrialProcessModule.CHLOR_ALKALI
                || module == IndustrialProcessModule.ELECTROCHEMISTRY
                || module == IndustrialProcessModule.NANOMATERIALS
                || module == IndustrialProcessModule.CRYOGENIC_ENGINEERING
                || module == IndustrialProcessModule.OPTICS
                || module == IndustrialProcessModule.STANDARD_INDUSTRY
                || module == IndustrialProcessModule.MICROWAVE
                || module == IndustrialProcessModule.QUANTUM_INDUSTRY
                || module == IndustrialProcessModule.NUCLEAR_FUEL_CYCLE
                || module == IndustrialProcessModule.CERAMICS
                || module == IndustrialProcessModule.TEXTILE_COMPOSITES
                || module == IndustrialProcessModule.SURFACE_ENGINEERING
                || module == IndustrialProcessModule.POWDER_METALLURGY
                || module == IndustrialProcessModule.PAPER_PACKAGING
                || module == IndustrialProcessModule.BIOCHEMISTRY
                || module == IndustrialProcessModule.REFRIGERATION
                || module == IndustrialProcessModule.INDUSTRIAL_GASES
                || module == IndustrialProcessModule.FUSION_FUEL
                || module == IndustrialProcessModule.HELIUM3_EXTRACTION
                || module == IndustrialProcessModule.SUPERALLOYS
                || module == IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT
                || module == IndustrialProcessModule.INDUSTRIAL_CATALYSIS
                || module == IndustrialProcessModule.PLASTIC_PROCESSING
                || module == IndustrialProcessModule.RUBBER_PROCESSING
                || module == IndustrialProcessModule.COMPRESSED_AIR_SYSTEM
                || module == IndustrialProcessModule.SILICON_INDUSTRY
                || module == IndustrialProcessModule.PRECIOUS_METAL
                || module == IndustrialProcessModule.NONFERROUS_METALLURGY
                || module == IndustrialProcessModule.REFRACTORY_METALLURGY
                || module == IndustrialProcessModule.RARE_EARTH_METALLURGY
                || module == IndustrialProcessModule.DISPERSED_METAL_RECOVERY
                || module == IndustrialProcessModule.NONMETALLIC_MINERALS
                || module == IndustrialProcessModule.PRECISION_MANUFACTURING
                || module == IndustrialProcessModule.PETROLEUM
                || module == IndustrialProcessModule.INTEGRATION_FABRIC;
    }

    private static void treeIndustryRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pine("pine_sapling"))
                .requires(Items.SPRUCE_SAPLING).requires(Items.BONE_MEAL)
                .unlockedBy("has_spruce_sapling", has(Items.SPRUCE_SAPLING))
                .save(consumer, UltraTech.id("pine_tree/pine_sapling"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, eucalyptus("eucalyptus_sapling"))
                .requires(Items.JUNGLE_SAPLING).requires(Items.BONE_MEAL)
                .unlockedBy("has_jungle_sapling", has(Items.JUNGLE_SAPLING))
                .save(consumer, UltraTech.id("eucalyptus_tree/eucalyptus_sapling"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, eucommia("eucommia_sapling"))
                .requires(Items.BIRCH_SAPLING).requires(Items.BONE_MEAL)
                .unlockedBy("has_birch_sapling", has(Items.BIRCH_SAPLING))
                .save(consumer, UltraTech.id("eucommia_tree/eucommia_sapling"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, lacquer("lacquer_tree_sapling"))
                .requires(Items.OAK_SAPLING).requires(Items.BONE_MEAL)
                .unlockedBy("has_oak_sapling", has(Items.OAK_SAPLING))
                .save(consumer, UltraTech.id("lacquer_tree/lacquer_tree_sapling"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pine("terpene_catalyst"))
                .requires(chemical("sulfur", ChemicalForm.POWDER)).requires(Items.REDSTONE)
                .unlockedBy("has_sulfur", has(chemical("sulfur", ChemicalForm.POWDER)))
                .save(consumer, UltraTech.id("pine_tree/terpene_catalyst"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, lacquer("lacquer_additive"))
                .requires(Items.SLIME_BALL).requires(Items.REDSTONE)
                .unlockedBy("has_slime_ball", has(Items.SLIME_BALL))
                .save(consumer, UltraTech.id("lacquer_tree/lacquer_additive"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.PINE_TAPPING_KNIFE.get())
                .pattern(" I").pattern("S ").define('I', Items.IRON_INGOT).define('S', Items.STICK)
                .unlockedBy("has_pine_sapling", has(pine("pine_sapling")))
                .save(consumer, UltraTech.id("pine_tapping_knife"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.EUCOMMIA_BARK_KNIFE.get())
                .pattern(" I").pattern("S ").define('I', ModItems.STEEL_INGOT.get()).define('S', Items.STICK)
                .unlockedBy("has_eucommia_sapling", has(eucommia("eucommia_sapling")))
                .save(consumer, UltraTech.id("eucommia_bark_knife"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LACQUER_TAPPING_KNIFE.get())
                .pattern(" I").pattern("S ").define('I', ModItems.STEEL_INGOT.get()).define('S', Items.STICK)
                .unlockedBy("has_lacquer_sapling", has(lacquer("lacquer_tree_sapling")))
                .save(consumer, UltraTech.id("lacquer_tapping_knife"));

        processMachineRecipe(consumer, "pine_plantation", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "pine_resin_distiller", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "rosin_refining_kettle", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "turpentine_rectifier", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "pine_paper_digester", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "pine_paper_former", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "pine_paint_mixing_kettle", ModItems.BASIC_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "pine_adhesive_reactor", ModItems.BASIC_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "terpene_synthesis_tower", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "pine_woodwork_table", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());

        processMachineRecipe(consumer, "eucalyptus_plantation", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "eucalyptus_harvester", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "eucalyptus_chipper", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "eucalyptus_leaf_distillation_kettle", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "eucalyptus_oil_rectifier", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.COPPER_PLATE.get());
        processMachineRecipe(consumer, "eucalyptus_tannin_extraction_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "eucalyptus_tannin_dryer", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "eucalyptus_board_press", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());

        processMachineRecipe(consumer, "eucommia_plantation", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "eucommia_leaf_collector", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "eucommia_extract_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "eucommia_precipitation_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "eucommia_refiner", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "eucommia_vulcanization_tank", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());

        processMachineRecipe(consumer, "lacquer_tree_plantation", ModItems.BASIC_CIRCUIT.get(), ModItems.BASIC_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "lacquer_filter", ModItems.BASIC_CIRCUIT.get(), ModItems.WET_GEAR.get(), ModItems.IRON_PLATE.get());
        processMachineRecipe(consumer, "lacquer_refining_kettle", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "lacquer_modifier_reactor", ModItems.ADVANCED_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
        processMachineRecipe(consumer, "lacquer_paint_mixer", ModItems.BASIC_CIRCUIT.get(), ModItems.ADVANCED_GEAR.get(), ModItems.STEEL_PLATE.get());
    }

    private static ItemLike circuitForProcessModule(IndustrialProcessModule module) {
        return switch (module) {
            case ALUMINUM_METALLURGY, PRECIOUS_METAL, REFRACTORY_METALLURGY, RARE_EARTH_METALLURGY,
                    DISPERSED_METAL_RECOVERY, PETROLEUM -> circuit(CircuitTier.TIERS.get(1), CircuitComponent.CPU);
            case ELECTROCHEMISTRY -> ModItems.ADVANCED_CIRCUIT.get();
            case NANOMATERIALS, CRYOGENIC_ENGINEERING -> circuit(CircuitTier.TIERS.get(2), CircuitComponent.CPU);
            case OPTICS -> circuit(CircuitTier.TIERS.get(2), CircuitComponent.CPU);
            case STANDARD_INDUSTRY -> ModItems.ADVANCED_CIRCUIT.get();
            case MICROWAVE -> circuit(CircuitTier.TIERS.get(2), CircuitComponent.CPU);
            case QUANTUM_INDUSTRY -> circuit(CircuitTier.TIERS.get(3), CircuitComponent.CPU);
            case NUCLEAR_FUEL_CYCLE, FUSION_FUEL, HELIUM3_EXTRACTION, SUPERALLOYS ->
                    circuit(CircuitTier.TIERS.get(2), CircuitComponent.CPU);
            case INDUSTRIAL_WATER_TREATMENT, INDUSTRIAL_CATALYSIS ->
                    ModItems.ADVANCED_CIRCUIT.get();
            case PLASTIC_PROCESSING, RUBBER_PROCESSING, COMPRESSED_AIR_SYSTEM ->
                    ModItems.ADVANCED_CIRCUIT.get();
            case CERAMICS, TEXTILE_COMPOSITES, SURFACE_ENGINEERING, POWDER_METALLURGY,
                    PAPER_PACKAGING, BIOCHEMISTRY, REFRIGERATION, INDUSTRIAL_GASES ->
                    ModItems.ADVANCED_CIRCUIT.get();
            case PRECISION_MANUFACTURING -> circuit(CircuitTier.TIERS.get(2), CircuitComponent.CPU);
            default -> ModItems.ADVANCED_CIRCUIT.get();
        };
    }

    private static ItemLike gearForProcessModule(IndustrialProcessModule module) {
        return switch (module) {
            case IRON_METALLURGY, COPPER_METALLURGY, CHLOR_ALKALI, SILICON_INDUSTRY, NONFERROUS_METALLURGY,
                    NONMETALLIC_MINERALS, ELECTROCHEMISTRY -> ModItems.ADVANCED_GEAR.get();
            case NANOMATERIALS -> materialComponent("titanium_alloy", AlloyComponent.GEAR);
            case CRYOGENIC_ENGINEERING -> materialComponent("titanium", AlloyComponent.GEAR);
            case OPTICS -> materialComponent("titanium_alloy", AlloyComponent.GEAR);
            case STANDARD_INDUSTRY -> materialComponent("steel", AlloyComponent.GEAR);
            case MICROWAVE -> materialComponent("titanium_alloy", AlloyComponent.GEAR);
            case QUANTUM_INDUSTRY -> materialComponent("quantum_alloy", AlloyComponent.GEAR);
            case NUCLEAR_FUEL_CYCLE, FUSION_FUEL, HELIUM3_EXTRACTION, SUPERALLOYS ->
                    materialComponent("titanium_alloy", AlloyComponent.GEAR);
            case INDUSTRIAL_WATER_TREATMENT, INDUSTRIAL_CATALYSIS ->
                    materialComponent("steel", AlloyComponent.GEAR);
            case PLASTIC_PROCESSING, RUBBER_PROCESSING, COMPRESSED_AIR_SYSTEM ->
                    materialComponent("steel", AlloyComponent.GEAR);
            case CERAMICS, TEXTILE_COMPOSITES, SURFACE_ENGINEERING, POWDER_METALLURGY,
                    PAPER_PACKAGING, BIOCHEMISTRY, REFRIGERATION, INDUSTRIAL_GASES ->
                    materialComponent("steel", AlloyComponent.GEAR);
            case PRECISION_MANUFACTURING -> materialComponent("titanium_alloy", AlloyComponent.GEAR);
            default -> materialComponent("steel", AlloyComponent.GEAR);
        };
    }

    private static ItemLike plateForProcessModule(IndustrialProcessModule module) {
        return switch (module) {
            case ALUMINUM_METALLURGY, PRECIOUS_METAL, REFRACTORY_METALLURGY, RARE_EARTH_METALLURGY,
                    DISPERSED_METAL_RECOVERY -> materialComponent("titanium", AlloyComponent.PLATE);
            case NANOMATERIALS -> materialComponent("titanium_alloy", AlloyComponent.PLATE);
            case CRYOGENIC_ENGINEERING -> materialComponent("titanium", AlloyComponent.PLATE);
            case OPTICS -> materialComponent("titanium_alloy", AlloyComponent.PLATE);
            case STANDARD_INDUSTRY -> ModItems.STEEL_PLATE.get();
            case MICROWAVE -> materialComponent("titanium_alloy", AlloyComponent.PLATE);
            case QUANTUM_INDUSTRY -> materialComponent("quantum_alloy", AlloyComponent.PLATE);
            case NUCLEAR_FUEL_CYCLE, FUSION_FUEL, HELIUM3_EXTRACTION, SUPERALLOYS ->
                    materialComponent("titanium_alloy", AlloyComponent.PLATE);
            case INDUSTRIAL_WATER_TREATMENT, INDUSTRIAL_CATALYSIS ->
                    ModItems.STEEL_PLATE.get();
            case PLASTIC_PROCESSING, RUBBER_PROCESSING, COMPRESSED_AIR_SYSTEM ->
                    ModItems.STEEL_PLATE.get();
            case CERAMICS, TEXTILE_COMPOSITES, SURFACE_ENGINEERING, POWDER_METALLURGY,
                    PAPER_PACKAGING, BIOCHEMISTRY, REFRIGERATION, INDUSTRIAL_GASES ->
                    ModItems.STEEL_PLATE.get();
            case PRECISION_MANUFACTURING -> materialComponent("titanium_alloy", AlloyComponent.PLATE);
            default -> ModItems.STEEL_PLATE.get();
        };
    }

    private static void processMachineRecipe(Consumer<FinishedRecipe> consumer, String id, ItemLike circuit, ItemLike gear, ItemLike plate) {
        if (PlantMultiblockKind.isControllerId(id)) {
            PlantMultiblockKind kind = PlantMultiblockKind.byId(id);
            MultiblockTier tier = kind.tier();
            ItemLike frame = ModItems.multiblockPart(tier, MultiblockPartType.MECHANICAL_FRAME).get();
            consumer.accept(new ResearchShapedFinishedRecipe(
                    UltraTech.id(id),
                    new ItemStack(ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(id).get()),
                    tier.researchStage(),
                    tier.researchStage() * 5,
                    new String[]{"CMC", "FGF", "CMC"},
                    Map.of(
                            "C", ModBlocks.multiblockCasing(tier).get(),
                            "M", ModItems.multiblockPart(tier, MultiblockPartType.MACHINE_CIRCUIT_BOARD).get(),
                            "F", frame,
                            "G", gear),
                    Map.of("C", 4, "M", 2, "F", 2, "G", 1),
                    tier == MultiblockTier.BASIC
                            ? ModBlocks.STAGE_MACHINES.get("mechanical_gearbox").get()
                            : ModItems.multiblockPart(MultiblockTier.values()[tier.ordinal() - 1],
                            MultiblockPartType.MECHANICAL_FRAME).get()));
            return;
        }
        int researchStage = industrialResearchStage(id);
        ItemLike functionalComponent = processMachineFunctionalComponent(id, researchStage);
        if (researchStage > 0) {
            boolean insulatedStorage = id.equals("cryogenic_storage_tank");
            ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                            ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(id).get())
                    .pattern(insulatedStorage ? "PIP" : "PRP")
                    .pattern("GCG")
                    .pattern(insulatedStorage ? "PRF" : "PWF")
                    .define('P', plate)
                    .define('G', gear)
                    .define('C', circuit)
                    .define('R', researchData(researchStage))
                    .define('F', functionalComponent)
                    .unlockedBy("has_research_stage_" + researchStage, has(researchData(researchStage)));
            ItemLike standardKit = advancedMachineStandardKit(id);
            if (insulatedStorage) {
                builder.define('I', cryogenic("cryogenic_insulation_panel"));
            } else {
                builder.define('W', standardKit == null ? ModItems.COPPER_WIRE.get() : standardKit);
            }
            builder.save(consumer, UltraTech.id(id));
            return;
        }
        ItemLike standardKit = advancedMachineStandardKit(id);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(id).get())
                .pattern("PFP")
                .pattern("GCG")
                .pattern("PWP")
                .define('P', plate)
                .define('F', functionalComponent)
                .define('W', standardKit == null ? ModItems.COPPER_WIRE.get() : standardKit)
                .define('G', gear)
                .define('C', circuit)
                .unlockedBy("has_" + BuiltInRegistries.ITEM.getKey(circuit.asItem()).getPath(), has(circuit))
                .save(consumer, UltraTech.id(id));
    }

    private static ItemLike processMachineFunctionalComponent(String id, int researchStage) {
        if (id.contains("monitor") || id.contains("tester") || id.contains("evaluation")
                || id.contains("inspection") || id.contains("quality")) {
            return ModItems.BASIC_CIRCUIT.get();
        }
        if (id.contains("compressor") || id.contains("filter") || id.contains("separator")
                || id.contains("purifier") || id.contains("rectifier") || id.contains("distill")
                || id.contains("dryer") || id.contains("cooler") || id.contains("refrigeration")) {
            return researchStage >= 20 ? ModItems.HIGH_PRESSURE_PIPE.get() : ModItems.COPPER_PIPE.get();
        }
        if (id.contains("reactor") || id.contains("tank") || id.contains("tower") || id.contains("cell")
                || id.contains("electrolyzer") || id.contains("autoclave") || id.contains("liquefier")
                || id.contains("column") || id.contains("vessel")) {
            return researchStage >= 16 ? ModItems.STEEL_PRESSURE_VESSEL.get() : ModItems.COPPER_PIPE.get();
        }
        if (id.contains("furnace") || id.contains("kiln") || id.contains("sinter") || id.contains("anneal")
                || id.contains("melting") || id.contains("remelting") || id.contains("carbonization")
                || id.contains("coating")) {
            return ModItems.STEEL_ROD.get();
        }
        if (id.contains("press") || id.contains("extruder") || id.contains("molder") || id.contains("mill")
                || id.contains("grinder") || id.contains("crusher") || id.contains("cutter")
                || id.contains("lathe") || id.contains("machining") || id.contains("roller")) {
            return ModItems.STEEL_ROD.get();
        }

        return switch (IndustrialProcessMachine.byId(id).module()) {
            case SILICON_INDUSTRY, OPTICS, MICROWAVE, QUANTUM_INDUSTRY, NANOMATERIALS,
                    PRECISION_MANUFACTURING -> ModItems.SILICON_WAFER.get();
            case INDUSTRIAL_WATER_TREATMENT, COMPRESSED_AIR_SYSTEM, INDUSTRIAL_GASES,
                    CRYOGENIC_ENGINEERING, REFRIGERATION -> ModItems.COPPER_PIPE.get();
            case CHLOR_ALKALI, ELECTROCHEMISTRY, INDUSTRIAL_CATALYSIS, PETROLEUM,
                    NUCLEAR_FUEL_CYCLE, FUSION_FUEL, HELIUM3_EXTRACTION, SUPERALLOYS -> ModItems.STEEL_PRESSURE_VESSEL.get();
            default -> ModItems.ironBolt().get();
        };
    }

    private static int industrialResearchStage(String id) {
        return switch (id) {
            case "rubber_masticator", "rubber_internal_mixer" -> 13;
            case "rubber_final_mill", "rubber_calender", "rubber_profile_extruder", "plate_vulcanizer",
                    "pneumatic_primary_air_filter", "screw_air_compressor", "piston_air_compressor",
                    "centrifugal_air_compressor", "pneumatic_air_receiver", "compressed_air_distributor" -> 14;
            case "tire_vulcanizer", "rubber_injection_vulcanizer", "rubber_cutting_machine",
                    "rubber_abrasion_tester", "rubber_hose_crimper", "rubber_reclaiming_machine",
                    "compressed_air_aftercooler", "compressed_air_water_separator", "refrigerated_air_dryer",
                    "pneumatic_precision_filter", "pneumatic_service_unit", "compressed_air_flow_meter",
                    "compressed_air_dewpoint_meter" -> 15;
            case "plastic_dryer", "plastic_color_mixer", "single_screw_extruder",
                    "plastic_recycling_pelletizer", "plastic_welding_machine", "plastic_trimming_machine",
                    "plastic_foaming_machine", "cast_film_machine", "plastic_pipe_extrusion_line" -> 16;
            case "injection_molding_machine", "blow_molding_machine", "thermoforming_machine" -> 17;
            case "plastic_compounding_pelletizer", "twin_screw_extruder", "desiccant_air_dryer" -> 18;
            case "ceramic_raw_material_grinder", "ceramic_batch_mixer", "ceramic_dry_press",
                    "ceramic_slip_casting_machine", "ceramic_extruder", "ceramic_drying_kiln" -> 11;
            case "powder_mixer", "powder_compaction_press", "powder_sintering_furnace",
                    "powder_sizing_machine", "powder_injection_molding_machine", "pim_debinding_furnace",
                    "wood_chipper", "pulp_digester", "pulp_refiner", "pulp_washer_screen",
                    "pulp_bleaching_tower", "pulp_beater", "paper_headbox", "paper_press", "paper_dryer",
                    "paper_winder", "paper_cutter", "corrugated_board_machine", "pulp_molding_machine",
                    "industrial_water_intake_station", "water_coagulation_reactor", "water_sedimentation_basin",
                    "multimedia_water_filter", "water_softener" -> 12;
            case "silicon_acid_wash_tank", "silicon_powder_mill", "silicon_fluidized_bed_reactor",
                    "silicon_siemens_reactor", "wafer_grinding_machine", "wafer_polishing_machine",
                    "silicon_photolithography_machine", "silicon_plasma_etcher", "silicon_ion_implanter",
                    "silicon_cvd_deposition_furnace", "silicon_die_saw", "silicon_chip_packager",
                    "abrasive_blasting_machine", "thermal_spray_system", "hvof_spray_system",
                    "laser_cladding_machine", "hardfacing_welder", "vacuum_carburizing_furnace",
                    "gas_nitriding_furnace", "carbonitriding_furnace", "induction_hardening_machine",
                    "coating_inspection_station" -> 14;
            case "activated_carbon_water_filter", "ultrafiltration_system", "reverse_osmosis_system",
                    "mixed_bed_ion_exchanger", "catalyst_carrier_forming_machine", "carrier_dryer",
                    "carrier_calcination_furnace", "active_component_impregnation_machine" -> 14;
            case "biomass_pretreatment_reactor", "enzymatic_hydrolysis_reactor", "culture_medium_sterilizer",
                    "biological_seed_tank", "industrial_fermenter", "biochemical_membrane_separator",
                    "biochemical_ion_exchange_column", "biochemical_crystallizer", "biochemical_dryer",
                    "enzyme_immobilization_reactor", "industrial_air_filter", "industrial_air_compressor",
                    "industrial_air_dryer", "psa_gas_separator", "industrial_gas_membrane_separator",
                    "industrial_gas_purifier", "gas_cylinder_filling_station", "industrial_gas_storage_tank",
                    "gas_distribution_manifold", "hydrogen_generation_purifier", "carbon_dioxide_reclaimer" -> 15;
            case "wastewater_collection_basin", "wastewater_ph_neutralization_tank", "dissolved_air_flotation_unit",
                    "biological_wastewater_reactor", "secondary_clarifier", "advanced_oxidation_system",
                    "water_reclamation_system", "sludge_dewatering_machine" -> 15;
            case "refrigerant_compressor", "refrigerant_condenser", "refrigerant_expansion_valve",
                    "refrigerant_evaporator", "heat_pump_system", "absorption_chiller",
                    "industrial_cooling_tower", "freeze_dryer", "thermal_controller",
                    "circulating_cooling_water_system", "water_quality_monitoring_station",
                    "catalyst_dryer", "catalyst_calcination_activation_furnace", "catalyst_reduction_activator" -> 16;
            case "uranium_ore_crusher", "uranium_ball_mill", "uranium_acid_leach_tank",
                    "uranium_solvent_extraction_tower", "uranium_precipitation_tank", "uranium_calcination_furnace",
                    "uranium_conversion_furnace", "uranium_gas_centrifuge", "fuel_pellet_press",
                    "fuel_pellet_sintering_furnace", "fuel_rod_assembly_station", "fuel_assembly_machine",
                    "spent_fuel_shear", "spent_fuel_dissolver", "plutonium_extraction_tower",
                    "plutonium_conversion_furnace", "plutonium_pellet_press", "mox_fuel_assembly_machine",
                    "vacuum_induction_melting_furnace", "superalloy_vacuum_arc_remelting_furnace",
                    "electroslag_remelting_furnace", "superalloy_precision_casting_system", "isothermal_forging_press",
                    "superalloy_heat_treatment_furnace", "superalloy_machining_center", "superalloy_coating_machine" -> 17;
            case "electrodeionization_system", "terminal_ultrafilter", "catalyst_regeneration_furnace",
                    "catalyst_acid_regeneration_tank", "precious_metal_catalyst_recovery_system",
                    "catalyst_evaluation_test_bench" -> 18;
            case "fiber_opener", "fiber_carding_machine", "fiber_drawing_frame", "roving_frame",
                    "ring_spinning_frame", "twisting_machine", "industrial_loom", "needle_punch_machine",
                    "heat_setting_machine", "prepreg_preparation_machine", "composite_autoclave",
                    "composite_molding_press", "composite_cutting_machine", "carbonization_furnace" -> 18;
            case "heavy_water_electrolyzer", "lithium_neutron_irradiation_reactor", "tritium_extraction_tower",
                    "tritium_purifier", "fusion_fuel_mixer", "fusion_fuel_injector" -> 20;
            case "molecular_sieve_synthesis_reactor", "molecular_sieve_ion_exchange_tank",
                    "catalyst_coating_machine" -> 19;
            case "photocatalyst_preparation_system", "immobilized_enzyme_preparation_system" -> 20;
            case "lunar_mining_platform", "lunar_regolith_crusher", "lunar_regolith_sieve",
                    "helium_release_furnace", "helium3_separation_column", "helium3_liquefier" -> 21;
            case "cold_header", "threading_machine" -> 10;
            case "gear_hobbing_machine", "gear_grinding_machine", "bearing_grinder",
                    "bearing_assembler", "seal_vulcanizer", "precision_lathe", "precision_grinder" -> 12;
            case "standard_parts_inspection_station", "parts_washer", "parts_packaging_machine" -> 14;
            case "magnetron", "waveguide_fabricator", "microwave_coaxial_line_fabricator",
                    "microwave_dryer" -> 16;
            case "klystron", "microwave_sintering_furnace", "microwave_plasma_generator",
                    "microwave_assisted_extractor" -> 18;
            case "traveling_wave_tube", "microwave_radar_station", "microwave_communication_station" -> 20;
            case "quantum_mbe_system", "quantum_two_dimensional_cvd_furnace" -> 27;
            case "quantum_electron_beam_lithography_system", "quantum_dot_self_assembly_reactor",
                    "josephson_junction_fabrication_system", "topological_quantum_material_synthesis_furnace",
                    "quantum_dot_laser_packager" -> 28;
            case "superconducting_qubit_fabrication_station", "quantum_sensor_packager",
                    "quantum_communication_module_assembler", "quantum_memory_fabrication_system" -> 29;
            case "quantum_processor_assembly_table" -> 30;
            case "sol_gel_reactor", "coprecipitation_reactor", "hydrothermal_autoclave",
                    "high_energy_ball_mill", "nano_classifier", "dialysis_purification_system",
                    "nano_pelletizer", "nano_spray_coater" -> 16;
            case "nano_cvd_furnace", "electrospinning_machine", "nano_plasma_reactor" -> 18;
            case "supercritical_dryer" -> 19;
            case "air_filtration_compression_unit", "helium_extraction_tower",
                    "air_fractionation_column", "cryogenic_storage_tank",
                    "cryogenic_distribution_manifold" -> 19;
            case "hydrogen_purifier", "hydrogen_liquefier", "helium_liquefier" -> 20;
            case "dilution_refrigerator", "superconductivity_test_platform", "cryostat_array" -> 22;
            case "optical_glass_melting_furnace", "glass_annealing_furnace", "optical_glass_cutter" -> 16;
            case "optical_grinding_machine", "optical_lapping_machine", "optical_polishing_machine",
                    "optical_centering_edging_machine" -> 17;
            case "vacuum_coating_machine", "ion_beam_assisted_coater" -> 18;
            case "fiber_preform_fabrication_station", "optical_fiber_drawing_tower",
                    "fiber_coating_curing_machine" -> 20;
            case "laser_crystal_growth_furnace", "laser_crystal_processing_system" -> 21;
            default -> 0;
        };
    }

    @Nullable
    private static ItemLike advancedMachineStandardKit(String id) {
        IndustrialProcessModule module = IndustrialProcessMachine.byId(id).module();
        return switch (module) {
            case MICROWAVE -> standard("transmission_kit");
            case QUANTUM_INDUSTRY -> standard("standard_parts_kit");
            default -> null;
        };
    }

    private static void precisionManufacturingBootstrapRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("precision_design_blueprint"), 2)
                .requires(Items.PAPER, 2).requires(Items.LAPIS_LAZULI)
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(consumer, UltraTech.id("precision/precision_design_blueprint"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("edm_electrode"), 2)
                .requires(nonmetallic("artificial_graphite")).requires(copper("copper_wire_rod"))
                .unlockedBy("has_artificial_graphite", has(nonmetallic("artificial_graphite")))
                .save(consumer, UltraTech.id("precision/edm_electrode"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, precision("laser_tube"))
                .pattern("GGG").pattern("RDR").pattern("GGG")
                .define('G', silicon("industrial_glass"))
                .define('R', Items.REDSTONE)
                .define('D', Items.DIAMOND)
                .unlockedBy("has_industrial_glass", has(silicon("industrial_glass")))
                .save(consumer, UltraTech.id("precision/laser_tube"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("carbide_cutting_tool"))
                .requires(refractory("tungsten_stock")).requires(chemical("carbon", ChemicalForm.POWDER))
                .unlockedBy("has_tungsten_stock", has(refractory("tungsten_stock")))
                .save(consumer, UltraTech.id("precision/carbide_cutting_tool"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("abrasive_garnet"), 4)
                .requires(Items.RED_SAND).requires(Items.QUARTZ).requires(nonmetallic("barite_powder"))
                .unlockedBy("has_barite_powder", has(nonmetallic("barite_powder")))
                .save(consumer, UltraTech.id("precision/abrasive_garnet"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("seed_crystal"))
                .requires(silicon("polysilicon")).requires(Items.AMETHYST_SHARD)
                .unlockedBy("has_polysilicon", has(silicon("polysilicon")))
                .save(consumer, UltraTech.id("precision/seed_crystal"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("mask_reticle"))
                .requires(silicon("industrial_glass")).requires(precision("precision_design_blueprint")).requires(Items.REDSTONE)
                .unlockedBy("has_precision_design_blueprint", has(precision("precision_design_blueprint")))
                .save(consumer, UltraTech.id("precision/mask_reticle"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("pvd_target"))
                .requires(ModItems.getIngotItemLike("aluminum")).requires(ModItems.getIngotItemLike("titanium")).requires(ModItems.getIngotItemLike("copper"))
                .unlockedBy("has_titanium_ingot", has(ModItems.getIngotItemLike("titanium")))
                .save(consumer, UltraTech.id("precision/pvd_target"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("dopant_source"))
                .requires(ModItems.getIngotItemLike("gallium")).requires(Items.QUARTZ).requires(Items.GLOWSTONE_DUST)
                .unlockedBy("has_gallium_ingot", has(ModItems.getIngotItemLike("gallium")))
                .save(consumer, UltraTech.id("precision/dopant_source"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("lead_frame"), 4)
                .requires(copper("copper_wire_rod")).requires(materialComponent("gold", AlloyComponent.PLATE))
                .unlockedBy("has_copper_wire_rod", has(copper("copper_wire_rod")))
                .save(consumer, UltraTech.id("precision/lead_frame"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("molding_compound"), 2)
                .requires(petroleum("pvc_pellet_petro")).requires(nonmetallic("fine_kaolin")).requires(chemical("carbon", ChemicalForm.POWDER))
                .unlockedBy("has_pvc_pellet", has(petroleum("pvc_pellet_petro")))
                .save(consumer, UltraTech.id("precision/molding_compound"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("epitaxy_substrate"))
                .requires(precision("ultra_flat_wafer")).requires(precious("refined_silver"))
                .unlockedBy("has_ultra_flat_wafer", has(precision("ultra_flat_wafer")))
                .save(consumer, UltraTech.id("precision/epitaxy_substrate"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("mbe_source_material"))
                .requires(rareEarth("rare_earth_metal")).requires(dispersed("indium_ingot_cast"))
                .unlockedBy("has_rare_earth_metal", has(rareEarth("rare_earth_metal")))
                .save(consumer, UltraTech.id("precision/mbe_source_material"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("electron_resist"))
                .requires(petroleum("polystyrene_pellet")).requires(ModFluids.FLUID_SETS.get("photoresist_solution").bucket.get())
                .unlockedBy("has_polystyrene_pellet", has(petroleum("polystyrene_pellet")))
                .save(consumer, UltraTech.id("precision/electron_resist"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("nanoimprint_template"))
                .requires(precision("nano_patterned_wafer")).requires(silicon("industrial_glass"))
                .unlockedBy("has_nano_patterned_wafer", has(precision("nano_patterned_wafer")))
                .save(consumer, UltraTech.id("precision/nanoimprint_template"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("ald_precursor"))
                .requires(ModItems.getIngotItemLike("aluminum")).requires(chemical("sulfur", ChemicalForm.POWDER))
                .unlockedBy("has_aluminum_ingot", has(ModItems.getIngotItemLike("aluminum")))
                .save(consumer, UltraTech.id("precision/ald_precursor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("metal_salt"), 2)
                .requires(precious("refined_silver")).requires(ModFluids.FLUID_SETS.get("nitric_acid").bucket.get())
                .unlockedBy("has_refined_silver", has(precious("refined_silver")))
                .save(consumer, UltraTech.id("precision/metal_salt"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("nanoreductant"), 2)
                .requires(chemical("carbon", ChemicalForm.POWDER)).requires(ModFluids.FLUID_SETS.get("ethanol").bucket.get())
                .unlockedBy("has_carbon_powder", has(chemical("carbon", ChemicalForm.POWDER)))
                .save(consumer, UltraTech.id("precision/nanoreductant"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("ito_target"))
                .requires(dispersed("indium_ingot_cast")).requires(ModItems.getIngotItemLike("tin")).requires(ModItems.getIngotItemLike("gallium"))
                .unlockedBy("has_indium_ingot_cast", has(dispersed("indium_ingot_cast")))
                .save(consumer, UltraTech.id("precision/ito_target"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("laser_resist_substrate"))
                .requires(precision("ultra_flat_wafer")).requires(precision("electron_resist"))
                .unlockedBy("has_electron_resist", has(precision("electron_resist")))
                .save(consumer, UltraTech.id("precision/laser_resist_substrate"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("multiphoton_resin"))
                .requires(petroleum("pet_pellet")).requires(ModFluids.FLUID_SETS.get("photoresist_solution").bucket.get())
                .unlockedBy("has_pet_pellet", has(petroleum("pet_pellet")))
                .save(consumer, UltraTech.id("precision/multiphoton_resin"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("superconducting_target"))
                .requires(materialComponent("niobium_titanium", AlloyComponent.INGOT)).requires(rareEarth("rare_earth_metal"))
                .unlockedBy("has_niobium_titanium_ingot", has(materialComponent("niobium_titanium", AlloyComponent.INGOT)))
                .save(consumer, UltraTech.id("precision/superconducting_target"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("quantum_dot_precursor"))
                .requires(dispersed("indium_ingot_cast")).requires(ModItems.getIngotItemLike("gallium")).requires(chemical("sulfur", ChemicalForm.POWDER))
                .unlockedBy("has_indium_ingot_cast", has(dispersed("indium_ingot_cast")))
                .save(consumer, UltraTech.id("precision/quantum_dot_precursor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("topological_target"))
                .requires(dispersed("refined_bismuth")).requires(dispersed("crude_tellurium"))
                .unlockedBy("has_refined_bismuth", has(dispersed("refined_bismuth")))
                .save(consumer, UltraTech.id("precision/topological_target"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("two_dimensional_precursor"))
                .requires(nonmetallic("artificial_graphite")).requires(refractory("molybdenum_stock")).requires(chemical("sulfur", ChemicalForm.POWDER))
                .unlockedBy("has_artificial_graphite", has(nonmetallic("artificial_graphite")))
                .save(consumer, UltraTech.id("precision/two_dimensional_precursor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("molecular_feedstock"))
                .requires(precision("metal_nanoparticles")).requires(chemical("carbon", ChemicalForm.POWDER))
                .unlockedBy("has_metal_nanoparticles", has(precision("metal_nanoparticles")))
                .save(consumer, UltraTech.id("precision/molecular_feedstock"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("dna_scaffold"))
                .requires(sorghum("high_purity_cellulose")).requires(Items.SUGAR).requires(ModFluids.FLUID_SETS.get("distilled_water").bucket.get())
                .unlockedBy("has_high_purity_cellulose", has(sorghum("high_purity_cellulose")))
                .save(consumer, UltraTech.id("precision/dna_scaffold"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("plasma_catalyst"))
                .requires(precision("metal_nanoparticles")).requires(rareEarth("rare_earth_oxide"))
                .unlockedBy("has_metal_nanoparticles", has(precision("metal_nanoparticles")))
                .save(consumer, UltraTech.id("precision/plasma_catalyst"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("directed_energy_lens"))
                .requires(precision("conductive_glass")).requires(Items.DIAMOND).requires(precision("laser_tube"))
                .unlockedBy("has_conductive_glass", has(precision("conductive_glass")))
                .save(consumer, UltraTech.id("precision/directed_energy_lens"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("stress_forming_powder"))
                .requires(refractory("process_tungsten_powder")).requires(aluminum("aluminum_alloy")).requires(chemical("carbon", ChemicalForm.POWDER))
                .unlockedBy("has_process_tungsten_powder", has(refractory("process_tungsten_powder")))
                .save(consumer, UltraTech.id("precision/stress_forming_powder"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("quantum_beam_source"))
                .requires(precision("quantum_dot_solution")).requires(precision("superconducting_film"))
                .unlockedBy("has_quantum_dot_solution", has(precision("quantum_dot_solution")))
                .save(consumer, UltraTech.id("precision/quantum_beam_source"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("topological_inducer"))
                .requires(precision("topological_insulator_film")).requires(precision("superlattice_material"))
                .unlockedBy("has_topological_insulator_film", has(precision("topological_insulator_film")))
                .save(consumer, UltraTech.id("precision/topological_inducer"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("subspace_field_coil"))
                .requires(materialComponent("tungsten_rhenium", AlloyComponent.CABLE)).requires(precision("superconducting_film"))
                .unlockedBy("has_superconducting_film", has(precision("superconducting_film")))
                .save(consumer, UltraTech.id("precision/subspace_field_coil"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("time_crystal_seed"))
                .requires(precision("quantum_dot_solution")).requires(precision("topological_quantum_material"))
                .unlockedBy("has_topological_quantum_material", has(precision("topological_quantum_material")))
                .save(consumer, UltraTech.id("precision/time_crystal_seed"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, precision("dark_matter_crude"))
                .requires(Items.ECHO_SHARD).requires(precision("compressed_state_alloy")).requires(precision("time_crystal"))
                .unlockedBy("has_time_crystal", has(precision("time_crystal")))
                .save(consumer, UltraTech.id("precision/dark_matter_crude"));
    }

    private static void industrialProcessProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        process(consumer, "primitive/loess", "primitive_mortar_workbench")
                .input(Items.DIRT).input(Items.CLAY_BALL).fluidInput("minecraft:water", 250)
                .output(item("loess"), 2).output(item("imperfection")).time(100).save();
        process(consumer, "primitive/mixed_mortar_ball", "primitive_mortar_workbench")
                .input(item("simple_calcium_hydroxide")).input(Items.CLAY_BALL).input(Items.SAND).fluidInput("minecraft:water", 250)
                .output(item("mixed_mortar_ball"), 2).time(100).save();
        process(consumer, "primitive/briquette", "primitive_mortar_workbench")
                .input(ModItems.COAL_DUST.get(), 3).input(item("loess")).fluidInput("minecraft:water", 250)
                .output(item("briquette"), 4).time(120).save();
        // Renewable fallback: it deliberately keeps the same yield but takes longer than the coal-dust line.
        process(consumer, "route_variants/mechanical/charcoal_briquette", "primitive_mortar_workbench")
                .input(Items.CHARCOAL, 3).input(item("loess")).fluidInput("minecraft:water", 250)
                .output(item("briquette"), 4).time(180).stage(4).route("mechanical_foundation").save();
        process(consumer, "primitive/slaked_lime", "primitive_mortar_workbench")
                .input(item("simple_calcium_oxide")).fluidInput("minecraft:water", 250)
                .output(item("simple_calcium_hydroxide")).time(80).save();
        process(consumer, "primitive/unfired_brick", "primitive_mortar_workbench")
                .input(item("mixed_mortar_ball")).input(Items.CLAY_BALL)
                .output(item("simple_brick_embryo"), 2).time(100).save();
        process(consumer, "primitive/furnace_brick", "primitive_mortar_workbench")
                .input(item("condensed_brick"), 2).input(item("mixed_mortar_ball"))
                .output(item("furnace_brick"), 2).time(120).save();
        process(consumer, "primitive/unfired_clay_bowl", "primitive_mortar_workbench")
                .input(Items.CLAY_BALL, 3).output(item("unfired_clay_bowl")).time(80).save();
        process(consumer, "primitive/unfired_ceramic_pot", "primitive_mortar_workbench")
                .input(item("mixed_mortar_ball"), 2).input(Items.CLAY_BALL, 2)
                .output(item("mixed_mortar_hard_ceramic_pot_embryo")).time(100).save();
        process(consumer, "primitive/plant_ash", "primitive_kiln")
                .input(ItemTags.LOGS).output(item("plant_ash")).time(200).save();
        process(consumer, "primitive/quicklime", "primitive_kiln")
                .input(Items.CALCITE).output(item("simple_calcium_oxide")).time(200).save();
        // Renewable calcium-source fallback: it remains slower than the preferred calcite route.
        process(consumer, "route_variants/mechanical/biogenic_quicklime", "primitive_kiln")
                .input(Items.BONE_BLOCK).input(item("plant_ash"))
                .output(item("simple_calcium_oxide")).time(260).stage(3).route("mechanical_foundation").save();
        process(consumer, "primitive/condensed_brick", "primitive_kiln")
                .input(item("simple_brick_embryo")).output(item("condensed_brick")).time(200).save();
        process(consumer, "primitive/ceramic_bowl", "primitive_kiln")
                .input(item("unfired_clay_bowl")).output(item("ceramic_bowl")).time(180).save();
        process(consumer, "primitive/ceramic_pot", "primitive_kiln")
                .input(item("mixed_mortar_hard_ceramic_pot_embryo")).output(item("mixed_mortar_hard_ceramic_pot")).time(220).save();
        process(consumer, "primitive/cassiterite_powder", "primitive_comminutor")
                .input(ModItems.RAW_TIN.get()).output(item("powder_cassiterite"), 2).time(120).save();
        process(consumer, "primitive/malachite_powder", "primitive_comminutor")
                .input(Items.RAW_COPPER).output(item("powder_malachite"), 2).time(120).save();
        // Silk-touched ore is a low-throughput contingency source, not a replacement for ordinary raw-ore processing.
        process(consumer, "route_variants/mechanical/ore_block_malachite", "primitive_comminutor")
                .input(Items.COPPER_ORE).output(item("powder_malachite")).time(180).stage(2)
                .route("mechanical_foundation").save();
        process(consumer, "primitive/galena_powder", "primitive_comminutor")
                .input(ModItems.RAW_LEAD.get()).output(item("powder_galena"), 2).time(120).save();
        process(consumer, "primitive/rough_bronze_ingot", "primitive_kiln")
                .input(item("powder_cassiterite")).input(item("powder_malachite"), 3).input(item("briquette"))
                .output(item("ingot_rough_bronze")).time(260).save();
        process(consumer, "primitive/kaolin_slurry", "primitive_ceramic_tank")
                .input(nonmetallic("raw_kaolin")).fluidInput("minecraft:water", 500)
                .output(nonmetallic("kaolin_slurry_item")).fluidOutput("ultratech:kaolin_slurry", 500)
                .energy(4).time(200).save();

        process(consumer, "sorghum/harvest", "sorghum_harvester")
                .input(ModItems.SORGHUM.get()).output(sorghum("sorghum_grain")).output(sorghum("sorghum_stalk")).energy(12).time(160).save();
        process(consumer, "sorghum/crushed_stalk", "sorghum_crusher")
                .input(sorghum("sorghum_stalk")).output(sorghum("crushed_sorghum_stalk")).energy(10).time(120).save();
        process(consumer, "sorghum/starch_slurry", "starch_separator")
                .input(sorghum("sorghum_grain")).fluidInput("minecraft:water", 500)
                .output(sorghum("bran")).fluidOutput("ultratech:starch_slurry", 500).energy(16).time(160).save();
        process(consumer, "sorghum/gelatinized_starch", "liquefaction_reactor")
                .fluidInput("ultratech:starch_slurry", 500).output(sorghum("gelatinized_starch")).energy(22).time(180).save();
        process(consumer, "sorghum/glucose_solution", "saccharification_tank")
                .input(sorghum("gelatinized_starch")).input(sorghum("enzyme"))
                .fluidOutput("ultratech:glucose_solution", 500).energy(18).time(180).save();
        process(consumer, "sorghum/ethanol_fermentation_broth", "fermentation_tank")
                .input(sorghum("yeast")).fluidInput("ultratech:glucose_solution", 500)
                .fluidOutput("ultratech:ethanol_fermentation_broth", 500).energy(14).time(240).save();
        process(consumer, "sorghum/fuel_ethanol", "molecular_sieve_dehydration_tower")
                .fluidInput("ultratech:ethanol_fermentation_broth", 500)
                .fluidOutput("ultratech:fuel_ethanol", 400).energy(24).time(180).save();
        process(consumer, "sorghum/exploded_stalk", "steam_explosion_machine")
                .input(sorghum("crushed_sorghum_stalk")).fluidInput("ultratech:high_pressure_steam", 500)
                .output(sorghum("exploded_stalk")).energy(28).time(200).save();
        process(consumer, "sorghum/cellulose_slurry", "alkali_treatment_tank")
                .input(sorghum("exploded_stalk")).fluidInput("ultratech:alkali_liquor", 500)
                .output(sorghum("cellulose_slurry")).output(sorghum("lignin")).energy(20).time(180).save();
        process(consumer, "sorghum/high_purity_cellulose", "bleaching_system")
                .input(sorghum("cellulose_slurry")).fluidInput("ultratech:bleach", 500)
                .output(sorghum("high_purity_cellulose")).energy(20).time(160).save();
        process(consumer, "sorghum/biochar", "pyrolysis_reactor")
                .input(sorghum("lignin")).output(sorghum("biochar")).fluidOutput("ultratech:pyrolysis_gas", 250).energy(36).time(220).save();
        process(consumer, "sorghum/activated_carbon", "activation_furnace")
                .input(sorghum("biochar")).fluidInput("ultratech:high_pressure_steam", 250)
                .output(sorghum("activated_carbon")).energy(24).time(180).save();
        // Recovery line: ordinary charcoal and low-pressure steam retain a renewable filter-media path
        // after the dedicated biochar/pressure loop stalls, but deliberately take longer and more feedstock.
        process(consumer, "route_variants/biobased/charcoal_activated_carbon_recovery", "activation_furnace")
                .input(Items.CHARCOAL, 2).fluidInput("ultratech:low_pressure_steam", 500)
                .output(sorghum("activated_carbon")).energy(20).time(320).stage(8)
                .route("biobased_industry").save();
        process(consumer, "sorghum/ethylene", "ethylene_synthesis_tower")
                .fluidInput("ultratech:fuel_ethanol", 400).fluidOutput("ultratech:ethylene", 300).energy(34).time(200).save();
        process(consumer, "sorghum/polyethylene_pellet", "polymerization_reactor")
                .input(sorghum("catalyst")).fluidInput("ultratech:ethylene", 300)
                .output(sorghum("polyethylene_pellet"), 2).energy(38).time(220).save();
        process(consumer, "sorghum/antifreeze", "ethylene_glycol_line")
                .input(sorghum("oxidizer")).fluidInput("ultratech:ethylene", 250)
                .output(sorghum("antifreeze")).energy(38).time(220).save();
        process(consumer, "sorghum/synthetic_rubber", "synthetic_rubber_line")
                .input(sorghum("polymer_additive")).fluidInput("ultratech:ethylene", 250)
                .output(sorghum("synthetic_rubber")).energy(38).time(220).save();
        process(consumer, "sorghum/cellulose_acetate", "esterification_reactor")
                .input(sorghum("high_purity_cellulose")).fluidInput("ultratech:acetic_acid", 500)
                .output(sorghum("cellulose_acetate")).energy(32).time(200).save();
        process(consumer, "sorghum/bioplastic_pellet", "spinning_machine")
                .input(sorghum("cellulose_acetate")).output(sorghum("bioplastic_pellet"), 2).energy(24).time(160).save();
        process(consumer, "sorghum/bioplastic_part", "bioplastic_molder")
                .input(sorghum("bioplastic_pellet"), 2).output(sorghum("bioplastic_part")).energy(24).time(160).save();
        // Direct resin molding is a deliberately lossy contingency: it bypasses pelletizing when that
        // machine is down, while the normal pellet route remains the efficient continuous-production path.
        process(consumer, "route_variants/biobased/direct_cellulose_acetate_molding", "bioplastic_molder")
                .input(sorghum("cellulose_acetate"), 2).output(sorghum("bioplastic_part")).energy(28).time(360).stage(8)
                .route("biobased_industry").save();

        process(consumer, "rubber/latex_bulk", "primitive_wooden_tank")
                .input(rubber("latex_cup"), 2).fluidOutput("ultratech:rubber_latex", 500).time(80).save();
        process(consumer, "rubber/coagulated_latex_sheet", "latex_coagulation_vat")
                .fluidInput("ultratech:rubber_latex", 500).input(item("plant_ash"))
                .output(rubber("coagulated_latex_sheet"), 2).time(180).save();
        process(consumer, "rubber/pressed_latex_sheet", "rubber_sheet_roller")
                .input(rubber("coagulated_latex_sheet")).output(rubber("pressed_latex_sheet")).energy(4).time(120).save();
        process(consumer, "rubber/smoked_rubber_sheet", "rubber_smokehouse")
                .input(rubber("pressed_latex_sheet")).input(ItemTags.LOGS)
                .output(rubber("smoked_rubber_sheet")).time(240).save();
        // Biochar is an energy-dense but valuable alternative heat source; it trades a recovered
        // biorefinery co-product for higher throughput instead of making the wood-fired line obsolete.
        process(consumer, "route_variants/biobased/biochar_smoked_rubber_sheet", "rubber_smokehouse")
                .input(rubber("pressed_latex_sheet")).input(sorghum("biochar"))
                .output(rubber("smoked_rubber_sheet")).energy(12).time(150).stage(8)
                .route("biobased_industry").save();
        process(consumer, "rubber/industrial_rubber", "rubber_vulcanization_tank")
                .input(rubber("smoked_rubber_sheet")).input(chemical("sulfur", ChemicalForm.POWDER))
                .output(rubber("industrial_rubber")).energy(26).time(200).save();
        // Synthetic rubber is the expensive scale-up feed; the natural-latex chain remains the
        // renewable, lower-infrastructure route to the same industrial elastomer.
        process(consumer, "route_variants/biobased/synthetic_industrial_rubber", "rubber_vulcanization_tank")
                .input(sorghum("synthetic_rubber")).input(chemical("sulfur", ChemicalForm.POWDER))
                .output(rubber("industrial_rubber")).energy(36).time(140).stage(8)
                .route("biobased_industry").save();
        process(consumer, "rubber/mixed_rubber", "rubber_compound_mixer")
                .input(rubber("industrial_rubber")).input(chemical("carbon", ChemicalForm.POWDER))
                .output(rubber("rubber_seal"), 2).output(rubber("rubber_conveyor_belt")).energy(30).time(180).save();
        process(consumer, "rubber/seed_oil", "rubber_seed_oil_press")
                .input(rubber("rubber_seed"), 2).fluidOutput("ultratech:rubber_seed_oil", 250).energy(14).time(160).save();

        process(consumer, "oil_palm/plantation_harvest", "oil_palm_plantation")
                .input(oilPalm("oil_palm_sapling")).output(oilPalm("oil_palm_fresh_fruit_bunch"), 2).time(120000).save();
        process(consumer, "oil_palm/steamed_bunch", "palm_steaming_tank")
                .input(oilPalm("oil_palm_fresh_fruit_bunch")).fluidInput("minecraft:water", 250)
                .fluidInput("ultratech:low_pressure_steam", 250).output(oilPalm("sterilized_palm_fruit_bunch"))
                .energy(80).time(200).save();
        process(consumer, "oil_palm/threshed_fruit", "palm_thresher")
                .input(oilPalm("sterilized_palm_fruit_bunch"))
                .output(oilPalm("palm_fruit"), 6).output(oilPalm("empty_palm_bunch")).energy(60).time(160).save();
        process(consumer, "oil_palm/digested_pulp", "palm_digester_tank")
                .input(oilPalm("palm_fruit"), 4).fluidOutput("ultratech:digested_palm_pulp", 750).energy(100).time(180).save();
        process(consumer, "oil_palm/crude_oil", "palm_screw_press")
                .fluidInput("ultratech:digested_palm_pulp", 750).output(oilPalm("palm_kernel"), 2)
                .output(oilPalm("palm_fiber")).output(oilPalm("palm_shell"))
                .fluidOutput("ultratech:crude_palm_oil", 550).energy(120).time(240).save();
        process(consumer, "oil_palm/clarified_oil", "palm_clarification_pool")
                .fluidInput("ultratech:crude_palm_oil", 500).output(oilPalm("palm_sludge"))
                .fluidOutput("ultratech:degummed_palm_oil", 420).energy(40).time(150).save();
        process(consumer, "oil_palm/refined_oil", "palm_refining_tower")
                .fluidInput("ultratech:degummed_palm_oil", 400)
                .fluidOutput("ultratech:refined_palm_oil", 350).energy(150).time(300).save();
        process(consumer, "oil_palm/fractionation", "palm_fractionation_crystallizer")
                .fluidInput("ultratech:refined_palm_oil", 500)
                .fluidOutput("ultratech:palm_oil_24c", 180).fluidOutput("ultratech:palm_oil_33c", 160)
                .fluidOutput("ultratech:palm_oil_44c", 130).energy(80).time(200).save();
        process(consumer, "oil_palm/kernel_oil", "palm_kernel_press")
                .input(oilPalm("palm_kernel"), 2).output(oilPalm("palm_kernel_expeller"))
                .fluidOutput("ultratech:palm_kernel_oil", 350).energy(90).time(200).save();
        process(consumer, "oil_palm/refined_kernel_oil", "palm_kernel_refining_tower")
                .fluidInput("ultratech:palm_kernel_oil", 300)
                .fluidOutput("ultratech:refined_palm_kernel_oil", 260).energy(130).time(250).save();
        process(consumer, "oil_palm/biodiesel", "palm_transesterification_reactor")
                .fluidInput("ultratech:refined_palm_oil", 400).fluidInput("ultratech:methanol", 250)
                .fluidOutput("ultratech:palm_biodiesel", 450).fluidOutput("ultratech:palm_glycerol", 100)
                .energy(180).time(300).save();
        process(consumer, "oil_palm/soap", "palm_saponification_kettle")
                .fluidInput("ultratech:refined_palm_oil", 300)
                .fluidInput("ultratech:chlor_alkali_sodium_hydroxide", 250)
                .output(oilPalm("soap_bar"), 2).output(oilPalm("palm_fatty_acid_salt"))
                .fluidOutput("ultratech:palm_glycerol", 100).energy(60).time(200).save();
        process(consumer, "oil_palm/activated_carbon", "palm_activation_kiln")
                .input(oilPalm("palm_shell")).fluidInput("ultratech:high_pressure_steam", 250)
                .output(oilPalm("palm_activated_carbon")).energy(100).time(300).save();
        process(consumer, "oil_palm/shell_charcoal", "palm_activation_kiln")
                .input(oilPalm("palm_shell")).output(oilPalm("palm_shell_charcoal")).energy(100).time(300).save();
        process(consumer, "oil_palm/feed_pellet", "palm_feed_pelletizer")
                .input(oilPalm("palm_kernel_expeller")).output(oilPalm("feed_pellet"), 3).energy(40).time(100).save();
        process(consumer, "oil_palm/oleochemical_intermediate", "palm_kernel_refining_tower")
                .fluidInput("ultratech:refined_palm_kernel_oil", 250)
                .output(oilPalm("oleochemical_intermediate")).output(oilPalm("crude_palm_glycerol"))
                .energy(130).time(250).save();
        process(consumer, "oil_palm/fatty_acid_cut", "palm_refining_tower")
                .input(oilPalm("oleochemical_intermediate")).output(oilPalm("palm_fatty_acid"))
                .output(oilPalm("stearic_acid")).output(oilPalm("oleic_acid")).energy(150).time(300).save();
        process(consumer, "oil_palm/refined_glycerol", "palm_refining_tower")
                .input(oilPalm("crude_palm_glycerol")).output(oilPalm("refined_palm_glycerol")).energy(150).time(300).save();
        process(consumer, "oil_palm/palm_wax", "palm_fractionation_crystallizer")
                .fluidInput("ultratech:palm_oil_33c", 250).output(oilPalm("palm_wax")).energy(80).time(200).save();
        process(consumer, "oil_palm/surfactant", "palm_saponification_kettle")
                .input(oilPalm("palm_fatty_acid_salt")).input(oilPalm("oleochemical_intermediate"))
                .output(oilPalm("palm_surfactant"), 2).energy(60).time(200).save();
        process(consumer, "oil_palm/bio_lubricant", "palm_refining_tower")
                .fluidInput("ultratech:palm_oil_44c", 250).output(oilPalm("palm_bio_lubricant"))
                .output(oilPalm("industrial_grease")).energy(150).time(300).save();

        process(consumer, "pine_tree/plantation_harvest", "pine_plantation")
                .input(pine("pine_sapling")).output(pine("pine_log"), 2).time(192000).save();
        process(consumer, "pine_tree/resin_distillation", "pine_resin_distiller")
                .fluidInput("ultratech:pine_resin", 500)
                .fluidOutput("ultratech:crude_rosin", 300).fluidOutput("ultratech:crude_turpentine", 200)
                .energy(120).time(400).save();
        process(consumer, "pine_tree/refined_rosin", "rosin_refining_kettle")
                .fluidInput("ultratech:crude_rosin", 300).output(pine("refined_rosin"), 2).energy(80).time(300)
                .integration(integration("tree_extract_chemicals")).save();
        process(consumer, "pine_tree/refined_turpentine", "turpentine_rectifier")
                .fluidInput("ultratech:crude_turpentine", 250).fluidOutput("ultratech:refined_turpentine", 225)
                .energy(100).time(250).integration(integration("tree_extract_chemicals")).save();
        process(consumer, "pine_tree/wood_pulp", "pine_paper_digester")
                .input(pine("pine_wood_chip"), 3).fluidInput("ultratech:chlor_alkali_sodium_hydroxide", 250)
                .fluidOutput("ultratech:pine_wood_pulp", 700).energy(150).time(500).save();
        process(consumer, "pine_tree/paper", "pine_paper_former")
                .fluidInput("ultratech:pine_wood_pulp", 500).output(pine("pine_paper"), 4).energy(40).time(150).save();
        process(consumer, "pine_tree/paint", "pine_paint_mixing_kettle")
                .input(pine("refined_rosin")).input(Items.RED_DYE).fluidInput("ultratech:refined_turpentine", 150)
                .output(pine("pine_paint"), 2).energy(60).time(200).save();
        process(consumer, "pine_tree/adhesive", "pine_adhesive_reactor")
                .input(pine("refined_rosin")).fluidInput("ultratech:refined_turpentine", 100)
                .output(pine("pine_adhesive"), 2).energy(50).time(180)
                .integration(integration("tree_extract_chemicals")).save();
        process(consumer, "pine_tree/terpene_intermediate", "terpene_synthesis_tower")
                .input(pine("terpene_catalyst")).fluidInput("ultratech:refined_turpentine", 300)
                .fluidOutput("ultratech:terpene_intermediate", 260).energy(130).time(350).save();
        process(consumer, "pine_tree/plank", "pine_woodwork_table")
                .input(pine("pine_log")).output(pine("pine_plank"), 4).energy(20).time(60).save();
        process(consumer, "pine_tree/beam", "pine_woodwork_table")
                .input(pine("pine_log"), 2).output(pine("pine_beam"), 3).energy(20).time(60).save();
        process(consumer, "pine_tree/charcoal", "pine_woodwork_table")
                .input(pine("pine_log")).output(pine("pine_charcoal"), 2).energy(20).time(60).save();
        process(consumer, "pine_tree/chip", "pine_woodwork_table")
                .input(pine("pine_log")).output(pine("pine_wood_chip"), 6).energy(20).time(60).save();

        process(consumer, "eucalyptus_tree/plantation_harvest", "eucalyptus_plantation")
                .input(eucalyptus("eucalyptus_sapling")).output(eucalyptus("eucalyptus_log"), 3)
                .output(eucalyptus("eucalyptus_branch_leaf"), 2).time(96000).save();
        process(consumer, "eucalyptus_tree/automatic_harvest", "eucalyptus_harvester")
                .output(eucalyptus("eucalyptus_log"), 2).output(eucalyptus("eucalyptus_branch_leaf"))
                .energy(60).time(240).save();
        process(consumer, "eucalyptus_tree/chipping", "eucalyptus_chipper")
                .input(eucalyptus("eucalyptus_log")).output(eucalyptus("eucalyptus_chip"), 5)
                .output(eucalyptus("eucalyptus_bark")).energy(50).time(120).save();
        process(consumer, "eucalyptus_tree/crude_oil", "eucalyptus_leaf_distillation_kettle")
                .input(eucalyptus("eucalyptus_branch_leaf"), 2).fluidInput("minecraft:water", 250)
                .fluidOutput("ultratech:crude_eucalyptus_oil", 300).energy(100).time(300).save();
        process(consumer, "eucalyptus_tree/refined_oil", "eucalyptus_oil_rectifier")
                .fluidInput("ultratech:crude_eucalyptus_oil", 300).fluidOutput("ultratech:refined_eucalyptus_oil", 260)
                .energy(80).time(200).save();
        process(consumer, "eucalyptus_tree/tannin_solution", "eucalyptus_tannin_extraction_tank")
                .input(eucalyptus("eucalyptus_bark"), 2).fluidInput("minecraft:water", 250)
                .fluidOutput("ultratech:tannin_solution", 350).energy(70).time(250).save();
        process(consumer, "eucalyptus_tree/tannin_powder", "eucalyptus_tannin_dryer")
                .fluidInput("ultratech:tannin_solution", 300).output(eucalyptus("tannin_powder"), 2).energy(90).time(200).save();
        process(consumer, "eucalyptus_tree/engineered_board", "eucalyptus_board_press")
                .input(eucalyptus("eucalyptus_chip"), 4).input(pine("pine_adhesive"))
                .output(eucalyptus("eucalyptus_board"), 2).energy(120).time(300).save();

        process(consumer, "eucommia_tree/plantation_harvest", "eucommia_plantation")
                .input(eucommia("eucommia_sapling")).output(eucommia("eucommia_bark"), 3)
                .output(eucommia("eucommia_leaf"), 3).time(240000).save();
        process(consumer, "eucommia_tree/leaf_collection", "eucommia_leaf_collector")
                .output(eucommia("eucommia_leaf"), 2).energy(30).time(160).save();
        process(consumer, "eucommia_tree/extraction", "eucommia_extract_tank")
                .input(eucommia("eucommia_bark"), 2).input(eucommia("eucommia_leaf"), 2)
                .fluidInput("ultratech:refined_turpentine", 300)
                .fluidOutput("ultratech:crude_eucommia_rubber_liquor", 450).energy(140).time(500).save();
        process(consumer, "eucommia_tree/precipitation", "eucommia_precipitation_tank")
                .fluidInput("ultratech:crude_eucommia_rubber_liquor", 400)
                .output(eucommia("crude_eucommia_rubber"), 2).energy(60).time(200).save();
        process(consumer, "eucommia_tree/refining", "eucommia_refiner")
                .input(eucommia("crude_eucommia_rubber"), 2).output(eucommia("refined_eucommia_rubber"), 2)
                .energy(120).time(300).save();
        process(consumer, "eucommia_tree/vulcanization", "eucommia_vulcanization_tank")
                .input(eucommia("refined_eucommia_rubber")).input(chemical("sulfur", ChemicalForm.POWDER))
                .output(eucommia("eucommia_rubber_product"), 2).energy(100).time(250).save();

        process(consumer, "lacquer_tree/plantation_maturity", "lacquer_tree_plantation")
                .input(lacquer("lacquer_tree_sapling")).time(288000).save();
        process(consumer, "lacquer_tree/filtering", "lacquer_filter")
                .fluidInput("ultratech:raw_lacquer", 300).fluidOutput("ultratech:filtered_lacquer", 280)
                .energy(30).time(150).save();
        process(consumer, "lacquer_tree/refining", "lacquer_refining_kettle")
                .fluidInput("ultratech:filtered_lacquer", 250).output(lacquer("refined_lacquer"), 2)
                .energy(80).time(250).save();
        process(consumer, "lacquer_tree/modification", "lacquer_modifier_reactor")
                .input(lacquer("refined_lacquer")).input(lacquer("lacquer_additive"))
                .output(lacquer("modified_lacquer_resin"), 2).energy(100).time(300).save();
        process(consumer, "lacquer_tree/industrial_paint", "lacquer_paint_mixer")
                .input(lacquer("modified_lacquer_resin")).input(Items.BLUE_DYE)
                .fluidInput("ultratech:refined_turpentine", 150)
                .output(lacquer("industrial_lacquer_paint"), 2).energy(60).time(200).save();

        process(consumer, "castor/dehulled_seed", "castor_dehuller")
                .input(ModItems.CASTOR_BEAN.get()).output(castor("hulled_castor_seed"), 2).output(castor("castor_husk")).energy(18).time(150).save();
        process(consumer, "castor/oil_press", "castor_oil_press")
                .input(castor("hulled_castor_seed"), 2).output(castor("castor_meal"))
                .fluidOutput("ultratech:castor_oil", 500).energy(22).time(180).save();
        process(consumer, "castor/hydrolysis", "castor_hydrolysis_kettle")
                .fluidInput("ultratech:castor_oil", 500).input(item("plant_ash"))
                .output(castor("castor_oil_acid")).output(castor("castor_glycerol")).energy(32).time(220).save();
        process(consumer, "castor/cracking", "castor_cracking_reactor")
                .input(castor("castor_oil_acid")).output(castor("sebacic_acid")).output(castor("heptaldehyde")).energy(42).time(240).save();
        process(consumer, "castor/nylon_11", "castor_polymerization_kettle")
                .input(castor("sebacic_acid")).input(chemical("carbon", ChemicalForm.POWDER))
                .output(castor("nylon_11_pellet"), 2).energy(46).time(240).save();
        process(consumer, "castor/polyurethane", "castor_isocyanate_synthesis_tower")
                .input(castor("sebacic_acid")).fluidInput("ultratech:ammonia", 250)
                .output(castor("polyurethane_prepolymer")).energy(48).time(260).save();
        process(consumer, "castor/bio_lubricant", "castor_esterification_reactor")
                .fluidInput("ultratech:castor_oil", 500).input(castor("castor_esterification_reagent"))
                .output(castor("bio_lubricant_base")).energy(36).time(220).save();

        process(consumer, "sisal/scraped_fiber", "sisal_decorticator")
                .input(ModItems.SISAL_BUNDLE.get()).output(sisal("scraped_sisal_fiber")).output(sisal("sisal_residue")).energy(6).time(140).save();
        process(consumer, "sisal/washed_fiber", "sisal_washing_trough")
                .input(sisal("scraped_sisal_fiber")).fluidInput("minecraft:water", 500)
                .output(sisal("washed_sisal_fiber")).output(sisal("short_sisal_fiber")).time(140).save();
        process(consumer, "sisal/dried_fiber", "sisal_drying_kiln")
                .input(sisal("washed_sisal_fiber")).output(sisal("dried_sisal_fiber")).energy(8).time(180).save();
        process(consumer, "sisal/carded_sliver", "sisal_carding_machine")
                .input(sisal("dried_sisal_fiber")).output(sisal("carded_sisal_sliver")).energy(14).time(150).save();
        process(consumer, "sisal/yarn", "sisal_spinning_machine")
                .input(sisal("carded_sisal_sliver")).output(sisal("sisal_yarn"), 2).energy(22).time(170).save();
        process(consumer, "sisal/rope", "sisal_rope_maker")
                .input(sisal("sisal_yarn"), 3).output(sisal("sisal_rope")).energy(22).time(170).save();
        process(consumer, "sisal/cloth", "sisal_loom")
                .input(sisal("sisal_yarn"), 2).output(sisal("industrial_sisal_cloth")).energy(26).time(190).save();
        process(consumer, "sisal/paper", "sisal_wet_former")
                .input(sisal("short_sisal_fiber")).fluidInput("minecraft:water", 500)
                .output(sisal("insulation_paper")).output(sisal("filter_paper")).energy(30).time(200).save();
        process(consumer, "sisal/polishing_wheel", "sisal_rope_maker")
                .input(sisal("sisal_rope")).input(sisal("industrial_sisal_cloth"))
                .output(sisal("polishing_wheel")).energy(22).time(170).save();

        process(consumer, "jojoba/dehulled_seed", "jojoba_dehuller")
                .input(ModItems.JOJOBA_BEAN.get()).output(jojoba("hulled_jojoba_seed"), 2).output(jojoba("jojoba_husk")).energy(26).time(160).save();
        process(consumer, "jojoba/oil", "jojoba_cold_press")
                .input(jojoba("hulled_jojoba_seed"), 2).fluidOutput("ultratech:jojoba_oil", 500).energy(28).time(180).save();
        process(consumer, "jojoba/filtered_oil", "jojoba_precision_filter")
                .fluidInput("ultratech:jojoba_oil", 500).output(jojoba("filtered_jojoba_oil"))
                .fluidOutput("ultratech:precision_hydraulic_oil", 300).energy(34).time(200).save();
        process(consumer, "jojoba/winterized_wax", "jojoba_winterization_crystallizer")
                .input(jojoba("filtered_jojoba_oil")).output(jojoba("winterized_jojoba_wax_ester")).output(jojoba("wax_ester_residue")).energy(38).time(220).save();
        process(consumer, "jojoba/precision_lubricant", "jojoba_blending_kettle")
                .input(jojoba("winterized_jojoba_wax_ester")).input(jojoba("antioxidant_additive")).input(jojoba("extreme_pressure_additive"))
                .output(jojoba("precision_lubricant")).energy(44).time(220).save();
        process(consumer, "jojoba/hydraulic_oil", "jojoba_vacuum_deaerator")
                .input(jojoba("precision_lubricant")).fluidInput("ultratech:precision_hydraulic_oil", 250)
                .output(jojoba("aviation_hydraulic_oil")).energy(46).time(240).save();
        process(consumer, "jojoba/rust_preventive", "jojoba_blending_kettle")
                .input(jojoba("precision_lubricant")).input(chemical("carbon", ChemicalForm.POWDER))
                .output(jojoba("premium_rust_preventive")).energy(44).time(220).save();

        process(consumer, "iron/crushed_ore", "iron_ore_crusher")
                .input(ModItems.getRawOre("iron")).output(iron("crushed_iron_ore"), 2).energy(12).time(120).save();
        process(consumer, "iron/screened_concentrate", "iron_screening_machine")
                .input(iron("crushed_iron_ore"), 2).output(iron("screened_iron_concentrate")).energy(12).time(120).save();
        process(consumer, "iron/sinter", "iron_sintering_furnace")
                .input(iron("screened_iron_concentrate")).input(chemical("carbon", ChemicalForm.POWDER))
                .output(iron("iron_sinter")).energy(18).time(180).save();
        process(consumer, "iron/coke", "iron_coke_oven")
                .input(Items.COAL, 2).output(iron("coke")).fluidOutput("ultratech:iron_coal_tar", 250).energy(16).time(220).save();
        process(consumer, "iron/pig_iron", "iron_blast_furnace")
                .input(iron("iron_sinter")).input(iron("coke")).fluidInput("ultratech:compressed_air", 520)
                .output(iron("pig_iron")).output(iron("blast_furnace_slag")).fluidOutput("ultratech:iron_blast_furnace_gas", 520).energy(30).time(260).save();
        process(consumer, "iron/converter_steel", "iron_basic_oxygen_converter")
                .input(iron("pig_iron")).fluidInput("ultratech:compressed_air", 500)
                .output(iron("converter_steel")).output(iron("steelmaking_slag")).energy(34).time(220).save();
        process(consumer, "iron/electric_furnace_steel", "iron_electric_arc_furnace")
                .input(iron("pig_iron")).input(Items.IRON_INGOT)
                .output(iron("electric_furnace_steel")).energy(44).time(220).save();
        process(consumer, "iron/steel_billet_from_converter", "iron_continuous_caster")
                .input(iron("converter_steel")).output(iron("steel_billet")).energy(28).time(180).save();
        process(consumer, "iron/steel_billet_from_eaf", "iron_continuous_caster")
                .input(iron("electric_furnace_steel")).output(iron("steel_billet")).energy(28).time(180).save();
        process(consumer, "iron/rolled_stock", "iron_rolling_mill")
                .input(iron("steel_billet")).output(iron("rolled_steel_stock")).energy(34).time(180).save();
        // Controlled stock rolling is the dependable starter line: it keeps the caster and rolling mill
        // coupled, trades wall time for modest power draw, and provides a visible single-line recovery point.
        process(consumer, "iron/rolled_plate_from_stock", "iron_rolling_mill")
                .input(iron("rolled_steel_stock")).output(ModItems.IRON_PLATE.get())
                .energy(26).time(280).stage(8).route("mineral_to_metal").save();
        // The faster line accepts any recovered mineral feed, but consumes a dedicated hydraulic lubricant
        // and higher grid draw. It is a throughput choice, never a free replacement for the stock route.
        process(consumer, "route_variants/mineral/rolled_plate", "iron_rolling_mill")
                .input(routeMaterialTag("mineral_feed")).fluidInput("ultratech:precision_hydraulic_oil", 50)
                .output(ModItems.IRON_PLATE.get()).energy(54).time(130).stage(8).route("mineral_to_metal").save();
        process(consumer, "iron/alloy_steel", "iron_alloy_furnace")
                .input(iron("rolled_steel_stock")).input(ModItems.getIngotItemLike("chromium")).input(ModItems.getIngotItemLike("nickel"))
                .output(iron("alloy_steel")).energy(42).time(220).save();
        process(consumer, "iron/hardened_steel", "iron_quenching_tank")
                .input(iron("alloy_steel")).fluidInput("minecraft:water", 500)
                .output(iron("hardened_steel")).energy(24).time(160).save();

        process(consumer, "copper/crushed_ore", "copper_ore_crusher")
                .input(ModItems.getRawOre("copper")).output(copper("crushed_copper_ore"), 2).energy(12).time(120).save();
        process(consumer, "copper/milled_ore", "copper_ball_mill")
                .input(copper("crushed_copper_ore")).output(copper("milled_copper_ore")).energy(16).time(140).save();
        process(consumer, "copper/concentrate", "copper_flotation_cell")
                .input(copper("milled_copper_ore")).fluidInput("minecraft:water", 500)
                .output(copper("copper_concentrate")).energy(18).time(180).save();
        process(consumer, "copper/matte", "copper_smelting_furnace")
                .input(copper("copper_concentrate")).input(chemical("sulfur", ChemicalForm.POWDER))
                .output(copper("copper_matte")).energy(26).time(220).save();
        process(consumer, "copper/blister", "copper_converting_furnace")
                .input(copper("copper_matte")).fluidInput("ultratech:compressed_air", 500)
                .output(copper("blister_copper")).energy(28).time(200).save();
        process(consumer, "copper/anode", "copper_anode_furnace")
                .input(copper("blister_copper")).output(copper("copper_anode")).energy(24).time(180).save();
        process(consumer, "copper/cathode", "copper_electrolytic_cell")
                .input(copper("copper_anode")).fluidInput("ultratech:copper_electrolyte", 500)
                .output(copper("cathode_copper")).output(copper("copper_anode_slime")).energy(300).time(240).save();
        process(consumer, "copper/wire_rod", "copper_wire_drawing_machine")
                .input(copper("cathode_copper")).output(copper("copper_wire_rod"), 2).energy(24).time(160).save();
        process(consumer, "copper/rolled_plate", "copper_rolling_mill")
                .input(copper("cathode_copper")).output(copper("rolled_copper_plate"), 2).energy(24).time(160).save();
        process(consumer, "copper/bronze_charge", "copper_bronze_furnace")
                .input(copper("cathode_copper")).input(ModItems.getIngotItemLike("tin"))
                .output(copper("bronze_charge")).energy(20).time(180).save();
        process(consumer, "copper/brass_charge", "copper_brass_furnace")
                .input(copper("cathode_copper")).input(Items.GOLD_INGOT)
                .output(copper("brass_charge")).energy(24).time(180).save();

        process(consumer, "aluminum/crushed_bauxite", "aluminum_bauxite_crusher")
                .input(ModItems.getRawOre("aluminum")).output(aluminum("crushed_bauxite"), 2).energy(26).time(140).save();
        process(consumer, "aluminum/milled_bauxite", "aluminum_ball_mill")
                .input(aluminum("crushed_bauxite")).output(aluminum("milled_bauxite")).energy(30).time(160).save();
        process(consumer, "aluminum/sodium_aluminate", "aluminum_digestion_reactor")
                .input(aluminum("milled_bauxite")).fluidInput("ultratech:aluminum_caustic_soda", 500)
                .output(aluminum("sodium_aluminate_liquor")).output(aluminum("red_mud")).energy(40).time(240).save();
        process(consumer, "aluminum/hydroxide_precipitate", "aluminum_precipitation_tank")
                .input(aluminum("sodium_aluminate_liquor")).fluidInput("minecraft:water", 500)
                .output(aluminum("aluminum_hydroxide_precipitate")).energy(34).time(220).save();
        process(consumer, "aluminum/alumina", "aluminum_rotary_kiln")
                .input(aluminum("aluminum_hydroxide_precipitate")).output(aluminum("alumina")).energy(42).time(240).save();
        process(consumer, "aluminum/molten_charge", "aluminum_molten_salt_cell")
                .input(aluminum("alumina")).input(aluminum("cryolite_flux")).fluidInput("ultratech:high_pressure_steam", 250)
                .output(aluminum("molten_aluminum_charge")).energy(64).time(280).save();
        process(consumer, "aluminum/ingot_cast", "aluminum_ingot_caster")
                .input(aluminum("molten_aluminum_charge")).output(aluminum("aluminum_ingot_cast")).energy(36).time(180).save();
        process(consumer, "aluminum/profile", "aluminum_extrusion_press")
                .input(aluminum("aluminum_ingot_cast")).output(aluminum("aluminum_profile"), 2).energy(46).time(200).save();
        process(consumer, "aluminum/alloy", "aluminum_alloy_furnace")
                .input(aluminum("aluminum_ingot_cast")).input(ModItems.getIngotItemLike("titanium"))
                .output(aluminum("aluminum_alloy")).energy(52).time(220).save();

        process(consumer, "chlor_alkali/rock_salt", "chlor_alkali_salt_crusher")
                .input(Items.CALCITE).output(chlorAlkali("rock_salt_chunk"), 2).energy(14).time(120).save();
        process(consumer, "chlor_alkali/crushed_salt", "chlor_alkali_salt_crusher")
                .input(chlorAlkali("rock_salt_chunk")).output(chlorAlkali("crushed_salt"), 2).energy(14).time(120).save();
        process(consumer, "chlor_alkali/brine", "chlor_alkali_dissolution_tank")
                .input(chlorAlkali("crushed_salt")).fluidInput("minecraft:water", 500)
                .fluidOutput("ultratech:chlor_alkali_brine", 500).energy(10).time(160).save();
        process(consumer, "chlor_alkali/membrane_electrolysis", "chlor_alkali_electrolytic_cell")
                .fluidInput("ultratech:chlor_alkali_brine", 500)
                .fluidOutput("ultratech:chlor_alkali_chlorine", 300)
                .fluidOutput("ultratech:chlor_alkali_hydrogen", 150)
                .fluidOutput("ultratech:chlor_alkali_sodium_hydroxide", 300)
                .energy(200).time(220).save();
        process(consumer, "chlor_alkali/hydrochloric_acid", "chlor_alkali_hydrochloric_acid_tower")
                .fluidInput("ultratech:chlor_alkali_chlorine", 300)
                .fluidOutput("ultratech:chlor_alkali_hydrochloric_acid", 300).energy(28).time(180).save();
        process(consumer, "chlor_alkali/vinyl_chloride", "chlor_alkali_chlorination_reactor")
                .input(chemical("carbon", ChemicalForm.POWDER)).fluidInput("ultratech:chlor_alkali_chlorine", 300)
                .fluidOutput("ultratech:chlor_alkali_vinyl_chloride", 300).energy(36).time(220).save();
        process(consumer, "chlor_alkali/pvc_resin", "chlor_alkali_chlorination_reactor")
                .fluidInput("ultratech:chlor_alkali_vinyl_chloride", 300)
                .output(chlorAlkali("pvc_resin"), 2).energy(36).time(220).save();
        process(consumer, "chlor_alkali/bleaching_chloride", "chlor_alkali_chlorination_reactor")
                .input(chlorAlkali("crushed_salt")).fluidInput("ultratech:chlor_alkali_chlorine", 250)
                .output(chlorAlkali("bleaching_chloride")).energy(36).time(200).save();

        process(consumer, "silicon/crushed_quartz_sand", "silicon_quartz_crusher")
                .input(Items.QUARTZ).output(silicon("crushed_quartz_sand"), 2).energy(18).time(120).save();
        process(consumer, "silicon/washed_quartz_sand", "silicon_sand_washer")
                .input(silicon("crushed_quartz_sand")).fluidInput("minecraft:water", 500)
                .output(silicon("washed_quartz_sand")).energy(20).time(160).save();
        process(consumer, "silicon/industrial_silicon", "silicon_smelting_furnace")
                .input(silicon("washed_quartz_sand")).input(chemical("carbon", ChemicalForm.POWDER))
                .output(silicon("industrial_silicon")).energy(38).time(220).save();
        process(consumer, "silicon/glass_batch", "silicon_glass_melting_kiln")
                .input(silicon("washed_quartz_sand")).input(Items.CALCITE).input(chlorAlkali("crushed_salt"))
                .output(silicon("glass_batch")).energy(30).time(200).save();
        process(consumer, "silicon/industrial_glass", "silicon_glass_melting_kiln")
                .input(silicon("glass_batch")).output(silicon("industrial_glass"), 2).energy(30).time(200).save();
        process(consumer, "silicon/polysilicon", "silicon_polysilicon_reactor")
                .input(silicon("industrial_silicon")).fluidInput("ultratech:silicon_trichlorosilane", 250)
                .output(silicon("polysilicon")).energy(46).time(260).save();
        process(consumer, "silicon/monocrystal", "silicon_crystal_furnace")
                .input(silicon("polysilicon")).output(silicon("monocrystal_silicon_ingot")).energy(56).time(280).save();
        process(consumer, "silicon/wafer_blank", "silicon_slicing_machine")
                .input(silicon("monocrystal_silicon_ingot")).output(silicon("silicon_wafer_blank"), 4).energy(40).time(200).save();
        process(consumer, "silicon/photovoltaic_cell", "silicon_photovoltaic_assembly_line")
                .input(silicon("silicon_wafer_blank")).input(copper("copper_wire_rod")).input(silicon("industrial_glass"))
                .output(silicon("photovoltaic_cell")).energy(48).time(240).save();

        process(consumer, "precious/anode_slime", "precious_anode_slime_collector")
                .input(copper("copper_anode_slime")).output(precious("acid_leached_anode_slime")).energy(22).time(160).save();
        process(consumer, "precious/solution", "precious_acid_leach_reactor")
                .input(precious("acid_leached_anode_slime")).fluidInput("ultratech:precious_acid_leachate", 500)
                .output(precious("precious_metal_solution")).energy(34).time(220).save();
        process(consumer, "precious/gold_salt", "precious_solvent_extraction_tower")
                .input(precious("precious_metal_solution")).output(precious("gold_salt")).energy(42).time(240).save();
        process(consumer, "precious/silver_salt", "precious_solvent_extraction_tower")
                .input(precious("precious_metal_solution")).output(precious("silver_salt")).energy(42).time(240).save();
        process(consumer, "precious/platinum_salt", "precious_solvent_extraction_tower")
                .input(precious("precious_metal_solution")).output(precious("platinum_salt")).energy(42).time(240).save();
        process(consumer, "precious/palladium_salt", "precious_solvent_extraction_tower")
                .input(precious("precious_metal_solution")).output(precious("palladium_salt")).energy(42).time(240).save();
        process(consumer, "precious/refined_gold", "precious_reduction_furnace")
                .input(precious("gold_salt")).output(precious("refined_gold")).energy(38).time(200).save();
        process(consumer, "precious/refined_silver", "precious_reduction_furnace")
                .input(precious("silver_salt")).output(precious("refined_silver")).energy(38).time(200).save();
        process(consumer, "precious/refined_platinum", "precious_reduction_furnace")
                .input(precious("platinum_salt")).output(precious("refined_platinum")).energy(38).time(200).save();
        process(consumer, "precious/refined_palladium", "precious_reduction_furnace")
                .input(precious("palladium_salt")).output(precious("refined_palladium")).energy(38).time(200).save();

        process(consumer, "nonferrous/lead_crushed", "mineral_jaw_crusher")
                .input(ModItems.getRawOre("lead")).output(nonferrous("crushed_lead_ore"), 2).energy(18).time(120).save();
        process(consumer, "nonferrous/lead_concentrate", "mineral_flotation_cell")
                .input(nonferrous("crushed_lead_ore")).fluidInput("minecraft:water", 500)
                .output(nonferrous("lead_concentrate")).energy(28).time(180).save();
        process(consumer, "nonferrous/lead_sinter", "mineral_drying_kiln")
                .input(nonferrous("lead_concentrate")).output(nonferrous("lead_sinter")).fluidOutput("ultratech:sulfuric_acid", 150).energy(24).time(160).save();
        process(consumer, "nonferrous/crude_lead", "mineral_blast_furnace")
                .input(nonferrous("lead_sinter")).input(iron("coke")).output(nonferrous("crude_lead")).output(nonferrous("lead_anode_slime")).energy(42).time(240).save();
        process(consumer, "nonferrous/refined_lead", "mineral_reverberatory_furnace")
                .input(nonferrous("crude_lead")).output(nonferrous("refined_lead")).energy(36).time(220).save();
        process(consumer, "nonferrous/pure_lead", "mineral_electrolytic_cell")
                .input(nonferrous("refined_lead")).fluidInput("ultratech:lead_electrolyte", 500)
                .output(nonferrous("pure_lead_cathode")).energy(280).time(240).save();

        process(consumer, "nonferrous/zinc_crushed", "mineral_cone_crusher")
                .input(ModItems.getRawOre("lead")).output(nonferrous("crushed_zinc_ore"), 2).energy(22).time(130).save();
        process(consumer, "nonferrous/zinc_concentrate", "mineral_flotation_cell")
                .input(nonferrous("crushed_zinc_ore")).fluidInput("minecraft:water", 500)
                .output(nonferrous("zinc_concentrate")).energy(28).time(180).save();
        process(consumer, "nonferrous/zinc_oxide", "mineral_drying_kiln")
                .input(nonferrous("zinc_concentrate")).output(nonferrous("zinc_oxide")).fluidOutput("ultratech:sulfuric_acid", 150).energy(24).time(160).save();
        process(consumer, "nonferrous/zinc_sulfate_solution", "zinc_leaching_tank")
                .input(nonferrous("zinc_oxide")).fluidInput("ultratech:sulfuric_acid", 250)
                .fluidOutput("ultratech:zinc_sulfate_solution", 500).energy(34).time(220).save();
        process(consumer, "nonferrous/purified_zinc_liquor", "zinc_purification_tank")
                .fluidInput("ultratech:zinc_sulfate_solution", 500)
                .output(nonferrous("purified_zinc_liquor")).output(nonferrous("cadmium_byproduct"))
                .energy(34).time(140).save();
        process(consumer, "nonferrous/cathode_zinc", "mineral_electrolytic_cell")
                .input(nonferrous("purified_zinc_liquor")).fluidInput("ultratech:zinc_sulfate_solution", 500)
                .output(nonferrous("cathode_zinc")).energy(280).time(240).save();
        process(consumer, "nonferrous/zinc_ingot", "mineral_reverberatory_furnace")
                .input(nonferrous("cathode_zinc")).output(nonferrous("zinc_ingot_cast")).energy(36).time(180).save();

        process(consumer, "nonferrous/nickel_concentrate", "mineral_flotation_cell")
                .input(ModItems.getRawOre("nickel")).fluidInput("minecraft:water", 500)
                .output(nonferrous("nickel_concentrate")).energy(28).time(180).save();
        process(consumer, "nonferrous/low_nickel_matte", "mineral_blast_furnace")
                .input(nonferrous("nickel_concentrate")).input(iron("coke")).output(nonferrous("low_grade_nickel_matte")).energy(42).time(240).save();
        process(consumer, "nonferrous/high_nickel_matte", "mineral_converter")
                .input(nonferrous("low_grade_nickel_matte")).fluidInput("ultratech:compressed_air", 500)
                .output(nonferrous("high_grade_nickel_matte")).energy(40).time(210).save();
        process(consumer, "nonferrous/nickel_separation", "mineral_ball_mill")
                .input(nonferrous("high_grade_nickel_matte")).output(nonferrous("separated_nickel_concentrate")).energy(28).time(160).save();
        process(consumer, "nonferrous/electrolytic_nickel", "mineral_electrolytic_cell")
                .input(nonferrous("separated_nickel_concentrate")).fluidInput("ultratech:nickel_electrolyte", 500)
                .output(nonferrous("electrolytic_nickel")).output(nonferrous("nickel_powder")).energy(280).time(240).save();

        process(consumer, "nonferrous/cobalt_crushed", "mineral_jaw_crusher")
                .input(ModItems.getRawOre("nickel")).output(nonferrous("crushed_cobalt_ore")).energy(18).time(120).save();
        process(consumer, "nonferrous/cobalt_roasted", "mineral_drying_kiln")
                .input(nonferrous("crushed_cobalt_ore")).output(nonferrous("roasted_cobalt_ore")).energy(24).time(160).save();
        process(consumer, "nonferrous/cobalt_liquor", "zinc_leaching_tank")
                .input(nonferrous("roasted_cobalt_ore")).fluidInput("ultratech:cobalt_sulfate_solution", 500)
                .output(nonferrous("cobalt_purified_liquor")).energy(34).time(220).save();
        process(consumer, "nonferrous/cathode_cobalt", "mineral_electrolytic_cell")
                .input(nonferrous("cobalt_purified_liquor")).fluidInput("ultratech:cobalt_sulfate_solution", 500)
                .output(nonferrous("cathode_cobalt")).output(nonferrous("cobalt_powder")).energy(280).time(240).save();

        process(consumer, "nonferrous/tin_crushed", "mineral_jaw_crusher")
                .input(ModItems.getRawOre("tin")).output(nonferrous("crushed_tin_ore"), 2).energy(18).time(120).save();
        process(consumer, "nonferrous/tin_concentrate", "mineral_jig")
                .input(nonferrous("crushed_tin_ore")).fluidInput("minecraft:water", 500)
                .output(nonferrous("tin_concentrate")).energy(20).time(160).save();
        process(consumer, "nonferrous/tin_gravity_concentrate", "mineral_shaking_table")
                .input(nonferrous("crushed_tin_ore")).fluidInput("minecraft:water", 500)
                .output(nonferrous("tin_concentrate")).output(item("imperfection"))
                .energy(20).time(160).save();
        process(consumer, "nonferrous/tin_roasted", "mineral_drying_kiln")
                .input(nonferrous("tin_concentrate")).output(nonferrous("roasted_tin_ore")).energy(24).time(160).save();
        process(consumer, "nonferrous/crude_tin", "mineral_reverberatory_furnace")
                .input(nonferrous("roasted_tin_ore")).input(iron("coke")).output(nonferrous("crude_tin")).energy(36).time(220).save();
        process(consumer, "nonferrous/refined_tin", "mineral_reverberatory_furnace")
                .input(nonferrous("crude_tin")).output(nonferrous("refined_tin")).energy(36).time(200).save();

        process(consumer, "nonferrous/magnesite_dolomite", "mineral_jaw_crusher")
                .input(Items.CALCITE).output(nonferrous("crushed_magnesite_dolomite"), 2).energy(18).time(120).save();
        process(consumer, "nonferrous/calcined_magnesia", "mineral_drying_kiln")
                .input(nonferrous("crushed_magnesite_dolomite")).output(nonferrous("calcined_magnesia")).energy(24).time(180).save();
        process(consumer, "nonferrous/magnesium_chloride", "magnesium_chlorination_reactor")
                .input(nonferrous("calcined_magnesia")).fluidInput("ultratech:chlor_alkali_chlorine", 500)
                .output(nonferrous("anhydrous_magnesium_chloride")).energy(48).time(240).save();
        process(consumer, "nonferrous/magnesium_ingot", "molten_salt_electrolytic_cell")
                .input(nonferrous("anhydrous_magnesium_chloride")).fluidInput("ultratech:magnesium_chloride_melt", 500)
                .output(nonferrous("molten_magnesium_charge")).output(nonferrous("magnesium_ingot_cast"))
                .fluidOutput("ultratech:chlor_alkali_chlorine", 250).energy(600).time(280).save();

        process(consumer, "refractory/titanium_concentrate", "mineral_magnetic_separator")
                .input(ModItems.getRawOre("titanium")).output(refractory("titanium_concentrate")).energy(28).time(170).save();
        process(consumer, "refractory/ticl4", "titanium_chlorination_furnace")
                .input(refractory("titanium_concentrate")).input(iron("coke")).fluidInput("ultratech:chlor_alkali_chlorine", 500)
                .fluidOutput("ultratech:titanium_tetrachloride", 500).energy(54).time(260).save();
        process(consumer, "refractory/refined_ticl4", "titanium_distillation_column")
                .fluidInput("ultratech:titanium_tetrachloride", 500).output(refractory("refined_titanium_tetrachloride")).energy(46).time(240).save();
        process(consumer, "refractory/sponge_titanium", "kroll_reduction_vessel")
                .input(refractory("refined_titanium_tetrachloride")).input(nonferrous("magnesium_ingot_cast"))
                .output(refractory("sponge_titanium")).energy(58).time(280).save();
        process(consumer, "refractory/high_purity_titanium", "molten_salt_electrolytic_cell")
                .input(refractory("refined_titanium_tetrachloride")).fluidInput("ultratech:titanium_tetrachloride", 500)
                .output(ModItems.getIngotItemLike("titanium")).fluidOutput("ultratech:chlor_alkali_chlorine", 250)
                .energy(600).time(320).save();
        process(consumer, "refractory/titanium_stock", "vacuum_arc_remelting_furnace")
                .input(refractory("sponge_titanium")).output(refractory("titanium_ingot_cast")).output(refractory("titanium_stock")).energy(72).time(300).save();

        process(consumer, "refractory/tungsten_concentrate", "mineral_jig")
                .input(ModItems.getRawOre("tungsten")).fluidInput("minecraft:water", 500).output(refractory("tungsten_concentrate")).energy(20).time(160).save();
        process(consumer, "refractory/sodium_tungstate", "tungsten_alkali_digestion_reactor")
                .input(refractory("tungsten_concentrate")).fluidInput("ultratech:sodium_tungstate_solution", 500)
                .fluidOutput("ultratech:ammonium_tungstate_solution", 500).energy(50).time(260).save();
        process(consumer, "refractory/tungsten_oxide", "mineral_ion_exchange_column")
                .fluidInput("ultratech:ammonium_tungstate_solution", 500).output(refractory("ammonium_paratungstate")).output(refractory("tungsten_oxide")).energy(42).time(230).save();
        process(consumer, "refractory/tungsten_powder", "hydrogen_reduction_furnace")
                .input(refractory("tungsten_oxide")).fluidInput("ultratech:chlor_alkali_hydrogen", 500)
                .output(refractory("process_tungsten_powder")).energy(52).time(260).save();
        process(consumer, "refractory/tungsten_stock", "powder_metallurgy_press")
                .input(refractory("process_tungsten_powder")).output(refractory("tungsten_stock")).energy(44).time(220).save();

        process(consumer, "refractory/molybdenum_concentrate", "mineral_flotation_cell")
                .input(ModItems.getRawOre("molybdenum")).fluidInput("minecraft:water", 500).output(refractory("molybdenum_concentrate")).energy(28).time(180).save();
        process(consumer, "refractory/molybdenum_oxide", "mineral_drying_kiln")
                .input(refractory("molybdenum_concentrate")).output(refractory("molybdenum_oxide")).output(refractory("rhenium_byproduct")).energy(24).time(160).save();
        process(consumer, "refractory/molybdenum_powder", "hydrogen_reduction_furnace")
                .input(refractory("molybdenum_oxide")).output(refractory("ammonium_molybdate")).output(refractory("process_molybdenum_powder")).energy(52).time(260).save();
        process(consumer, "refractory/molybdenum_stock", "powder_metallurgy_press")
                .input(refractory("process_molybdenum_powder")).output(refractory("molybdenum_stock")).energy(44).time(220).save();

        process(consumer, "refractory/zircon_concentrate", "mineral_magnetic_separator")
                .input(ModItems.getRawOre("zirconium")).output(refractory("zircon_concentrate")).energy(28).time(170).save();
        process(consumer, "refractory/zirconium_chloride", "zirconium_chlorination_furnace")
                .input(refractory("zircon_concentrate")).fluidInput("ultratech:chlor_alkali_chlorine", 500)
                .fluidOutput("ultratech:zirconium_tetrachloride", 500).energy(54).time(260).save();
        process(consumer, "refractory/sponge_zirconium", "kroll_reduction_vessel")
                .fluidInput("ultratech:zirconium_tetrachloride", 500).input(nonferrous("magnesium_ingot_cast"))
                .output(refractory("refined_zirconium_tetrachloride")).output(refractory("hafnium_fraction")).output(refractory("sponge_zirconium")).energy(58).time(280).save();

        process(consumer, "rare_earth/concentrate", "mineral_magnetic_separator")
                .input(ModItems.getRawOre("gallium")).output(rareEarth("rare_earth_concentrate")).energy(28).time(170).save();
        process(consumer, "rare_earth/mixed_chloride", "rare_earth_decomposition_reactor")
                .input(rareEarth("rare_earth_concentrate")).fluidInput("ultratech:hydrochloric_acid", 500)
                .output(rareEarth("mixed_rare_earth_chloride")).fluidOutput("ultratech:mixed_rare_earth_chloride_solution", 500).energy(56).time(260).save();
        process(consumer, "rare_earth/group_separation", "rare_earth_solvent_extraction_tower")
                .input(rareEarth("mixed_rare_earth_chloride")).fluidInput("ultratech:rare_earth_extractant_p507", 500)
                .output(rareEarth("light_rare_earth_group")).output(rareEarth("heavy_rare_earth_group")).energy(64).time(280).save();
        process(consumer, "rare_earth/single_chloride", "rare_earth_ion_exchange_column")
                .input(rareEarth("light_rare_earth_group")).input(rareEarth("heavy_rare_earth_group"))
                .fluidInput("ultratech:naphthenic_acid_extractant", 500).output(rareEarth("single_rare_earth_chloride")).energy(56).time(260).save();
        process(consumer, "rare_earth/oxide", "rare_earth_precipitation_kiln")
                .input(rareEarth("single_rare_earth_chloride")).fluidInput("ultratech:ammonia", 250)
                .output(rareEarth("rare_earth_oxide")).output(rareEarth("rare_earth_polishing_powder")).energy(58).time(260).save();
        process(consumer, "rare_earth/metal", "rare_earth_molten_salt_cell")
                .input(rareEarth("rare_earth_oxide")).output(rareEarth("rare_earth_metal")).output(rareEarth("rare_earth_magnet_blend")).energy(72).time(300).save();

        process(consumer, "dispersed/gallium", "dispersed_solvent_extraction_tower")
                .fluidInput("ultratech:gallium_mother_liquor", 500).output(dispersed("gallium_mother_liquor_residue")).output(dispersed("electrolytic_gallium")).energy(54).time(250).save();
        process(consumer, "dispersed/indium", "dispersed_metal_leaching_tank")
                .input(nonferrous("lead_anode_slime")).fluidInput("ultratech:indium_leachate", 500)
                .output(dispersed("indium_bearing_dust")).output(dispersed("crude_indium")).energy(46).time(230).save();
        process(consumer, "dispersed/indium_ingot", "dispersed_reduction_furnace")
                .input(dispersed("crude_indium")).output(dispersed("indium_ingot_cast")).energy(50).time(230).save();
        process(consumer, "dispersed/germanium", "chlorination_distillation_column")
                .input(dispersed("indium_bearing_dust")).fluidInput("ultratech:germanium_chloride_solution", 500)
                .output(dispersed("germanium_bearing_dust")).output(dispersed("germanium_hydrolysate")).energy(54).time(250).save();
        process(consumer, "dispersed/germanium_ingot", "dispersed_reduction_furnace")
                .input(dispersed("germanium_hydrolysate")).output(dispersed("germanium_ingot_cast")).energy(50).time(230).save();
        process(consumer, "dispersed/selenium_tellurium", "dispersed_metal_leaching_tank")
                .input(copper("copper_anode_slime")).fluidInput("ultratech:selenium_tellurium_leachate", 500)
                .output(dispersed("selenium_tellurium_bearing_material")).output(dispersed("crude_selenium")).output(dispersed("crude_tellurium")).energy(46).time(230).save();
        process(consumer, "dispersed/bismuth_antimony_cadmium", "dispersed_reduction_furnace")
                .input(nonferrous("cadmium_byproduct")).input(nonferrous("tin_concentrate"))
                .output(dispersed("bismuth_slag")).output(dispersed("refined_bismuth")).output(dispersed("antimony_concentrate")).output(dispersed("crude_antimony")).output(dispersed("sponge_cadmium")).energy(50).time(230).save();
        process(consumer, "dispersed/cadmium_ingot", "dispersed_reduction_furnace")
                .input(dispersed("sponge_cadmium")).output(dispersed("cadmium_ingot_cast")).energy(50).time(210).save();
        process(consumer, "dispersed/vanadium", "vanadium_roasting_kiln")
                .input(ModItems.getRawOre("vanadium")).output(dispersed("vanadium_roasted_material")).output(dispersed("vanadium_pentoxide")).energy(50).time(240).save();
        process(consumer, "dispersed/ferrovanadium", "dispersed_reduction_furnace")
                .input(dispersed("vanadium_pentoxide")).input(iron("converter_steel")).output(dispersed("ferrovanadium")).energy(50).time(230).save();
        process(consumer, "dispersed/niobium", "fluoride_extraction_column")
                .input(ModItems.getRawOre("niobium")).fluidInput("ultratech:fluoride_tantalum_solution", 500)
                .output(dispersed("niobium_hydroxide")).output(dispersed("niobium_pentoxide")).output(dispersed("niobium_metal")).energy(58).time(260).save();
        process(consumer, "dispersed/tantalum", "fluoride_extraction_column")
                .input(dispersed("niobium_pentoxide")).fluidInput("ultratech:fluoride_tantalum_solution", 500)
                .output(dispersed("potassium_fluorotantalate")).output(dispersed("tantalum_metal_powder")).energy(58).time(260).save();

        process(consumer, "nonmetallic/graphite_powder", "nonmetallic_crusher")
                .input(Items.COAL).output(nonmetallic("graphite_powder"), 2).energy(18).time(120).save();
        process(consumer, "nonmetallic/graphite_concentrate", "nonmetallic_flotation_cell")
                .input(nonmetallic("graphite_powder")).fluidInput("minecraft:water", 500).output(nonmetallic("graphite_concentrate")).energy(26).time(170).save();
        process(consumer, "nonmetallic/high_purity_graphite", "graphite_purification_reactor")
                .input(nonmetallic("graphite_concentrate")).fluidInput("ultratech:sulfuric_acid", 250).output(nonmetallic("high_purity_graphite")).energy(36).time(220).save();
        process(consumer, "route_variants/high_purity/nano_carbon_recovery", "graphitization_furnace")
                .input(nano("nano_particle_concentrate"), 2).output(nonmetallic("high_purity_graphite"))
                .energy(42).time(360).stage(20).route("precision_campus").save();
        process(consumer, "nonmetallic/artificial_graphite", "graphitization_furnace")
                .input(routeMaterialTag("high_purity_feed")).output(nonmetallic("artificial_graphite")).energy(58).time(280).save();
        process(consumer, "nonmetallic/fluorite", "nonmetallic_ball_mill")
                .input(Items.AMETHYST_SHARD).output(nonmetallic("fluorite_powder"), 2).energy(22).time(150).save();
        process(consumer, "nonmetallic/fluorite_concentrate", "nonmetallic_flotation_cell")
                .input(nonmetallic("fluorite_powder")).fluidInput("minecraft:water", 500)
                .output(nonmetallic("fluorite_concentrate")).energy(26).time(170).save();
        process(consumer, "nonmetallic/fluorite_grade", "fluorite_dryer")
                .input(nonmetallic("fluorite_concentrate")).output(nonmetallic("acid_grade_fluorite")).output(nonmetallic("metallurgical_fluorite")).energy(24).time(150).save();
        process(consumer, "nonmetallic/barite", "nonmetallic_crusher")
                .input(Items.BASALT).output(nonmetallic("crushed_barite"), 2).energy(18).time(120).save();
        process(consumer, "nonmetallic/barite_concentrate", "barite_gravity_table")
                .input(nonmetallic("crushed_barite")).fluidInput("minecraft:water", 500)
                .output(nonmetallic("barite_concentrate")).energy(20).time(160).save();
        process(consumer, "nonmetallic/barite_powder", "nonmetallic_ball_mill")
                .input(nonmetallic("barite_concentrate")).output(nonmetallic("barite_powder")).energy(22).time(150).save();
        process(consumer, "nonmetallic/magnesite", "nonmetallic_crusher")
                .input(Items.CALCITE).output(nonmetallic("crushed_magnesite"), 2).energy(18).time(120).save();
        process(consumer, "nonmetallic/light_magnesia", "nonmetallic_drying_kiln")
                .input(nonmetallic("crushed_magnesite")).output(nonmetallic("light_burned_magnesia")).energy(24).time(160).save();
        process(consumer, "nonmetallic/dead_burned_magnesia", "magnesite_sintering_kiln")
                .input(nonmetallic("light_burned_magnesia")).output(nonmetallic("dead_burned_magnesia")).output(nonmetallic("refractory_brick_batch")).energy(42).time(240).save();
        process(consumer, "nonmetallic/kaolin_slurry", "kaolin_pulping_tank")
                .input(Items.CLAY_BALL, 2).fluidInput("minecraft:water", 500)
                .output(nonmetallic("raw_kaolin")).output(nonmetallic("kaolin_slurry_item")).fluidOutput("ultratech:kaolin_slurry", 500).energy(24).time(170).save();
        process(consumer, "nonmetallic/kaolin_filter_cake", "mineral_filter_press")
                .fluidInput("ultratech:kaolin_slurry", 500).output(nonmetallic("fine_kaolin"))
                .fluidOutput("ultratech:distilled_water", 250).energy(24).time(120).save();
        process(consumer, "nonmetallic/fine_kaolin", "kaolin_hydrocyclone")
                .fluidInput("ultratech:kaolin_slurry", 500).output(nonmetallic("fine_kaolin")).energy(28).time(180).save();
        process(consumer, "nonmetallic/high_white_kaolin", "kaolin_bleaching_separator")
                .input(nonmetallic("fine_kaolin")).fluidInput("ultratech:bleach", 250)
                .output(nonmetallic("high_white_kaolin")).energy(34).time(200).save();
        process(consumer, "nonmetallic/calcined_kaolin", "nonmetallic_drying_kiln")
                .input(nonmetallic("high_white_kaolin")).output(nonmetallic("calcined_kaolin")).energy(24).time(160).save();
        process(consumer, "nonmetallic/phosphate", "nonmetallic_flotation_cell")
                .input(Items.BONE_BLOCK).fluidInput("ultratech:phosphate_slurry", 500)
                .output(nonmetallic("phosphate_concentrate")).energy(26).time(170).save();
        process(consumer, "nonmetallic/ammonium_phosphate", "phosphate_acidulation_tank")
                .input(nonmetallic("phosphate_concentrate")).fluidInput("ultratech:phosphoric_acid", 500)
                .output(nonmetallic("ammonium_phosphate")).energy(36).time(220).save();
        process(consumer, "nonmetallic/yellow_phosphorus", "phosphorus_electric_furnace")
                .input(nonmetallic("phosphate_concentrate")).input(chemical("carbon", ChemicalForm.POWDER))
                .output(nonmetallic("yellow_phosphorus")).energy(54).time(260).save();

        process(consumer, "petroleum/drilled_crude", "petroleum_drilling_platform")
                .input(petroleum("drill_bit")).fluidOutput("ultratech:crude_oil", 1000).energy(40).time(260).save();
        process(consumer, "petroleum/oil_sand_crude", "petroleum_oil_gas_separator")
                .input(petroleum("oil_sand_clump")).fluidOutput("ultratech:heavy_crude_oil", 500).energy(28).time(180).save();
        process(consumer, "petroleum/oil_shale_crude", "petroleum_oil_gas_separator")
                .input(petroleum("oil_shale_chunk")).fluidOutput("ultratech:crude_oil", 350).energy(28).time(180).save();
        process(consumer, "petroleum/stored_crude", "petroleum_storage_tank")
                .fluidInput("ultratech:crude_oil", 1000).fluidOutput("ultratech:crude_oil", 1000).energy(8).time(80).save();
        process(consumer, "petroleum/desalted_crude", "petroleum_desalter")
                .fluidInput("ultratech:crude_oil", 1000).fluidOutput("ultratech:desalted_crude_oil", 900).energy(30).time(180).save();
        process(consumer, "petroleum/atmospheric_gas", "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1000).fluidOutput("ultratech:petroleum_gas", 140).energy(46).time(260).save();
        process(consumer, "petroleum/atmospheric_gasoline", "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1000).fluidOutput("ultratech:petroleum_gasoline", 180).energy(46).time(260).save();
        process(consumer, "petroleum/atmospheric_naphtha", "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1000).fluidOutput("ultratech:petroleum_naphtha", 180).energy(46).time(260).save();
        process(consumer, "petroleum/atmospheric_kerosene", "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1000).fluidOutput("ultratech:petroleum_kerosene", 160).energy(46).time(260).save();
        process(consumer, "petroleum/atmospheric_diesel", "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1000).fluidOutput("ultratech:petroleum_diesel", 220).energy(46).time(260).save();
        process(consumer, "petroleum/atmospheric_heavy_oil", "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1000).fluidOutput("ultratech:petroleum_heavy_oil", 300).energy(46).time(260).save();
        process(consumer, "petroleum/vacuum_gasoil", "petroleum_vacuum_distillation_tower")
                .fluidInput("ultratech:petroleum_heavy_oil", 1000).fluidOutput("ultratech:petroleum_vacuum_gasoil", 550).energy(46).time(240).save();
        process(consumer, "petroleum/residual_oil", "petroleum_vacuum_distillation_tower")
                .fluidInput("ultratech:petroleum_heavy_oil", 1000).fluidOutput("ultratech:petroleum_residual_oil", 350).energy(46).time(240).save();
        process(consumer, "petroleum/catalytic_cracked_gas", "petroleum_catalytic_cracking_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_vacuum_gasoil", 800)
                .fluidOutput("ultratech:petroleum_cracked_gas", 600).energy(54).time(240).save();
        process(consumer, "petroleum/hydrocracked_diesel", "petroleum_hydrocracking_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_vacuum_gasoil", 800)
                .fluidOutput("ultratech:petroleum_diesel", 600).energy(58).time(260).save();
        process(consumer, "petroleum/delayed_coke", "petroleum_delayed_coker")
                .fluidInput("ultratech:petroleum_residual_oil", 800)
                .output(petroleum("petroleum_coke")).fluidOutput("ultratech:petroleum_asphalt", 300).energy(50).time(260).save();
        // Heavy oil can be sacrificially converted when the vacuum-residue buffer is interrupted.
        // It consumes more feed and power, so the vacuum route remains the normal coke-and-asphalt backbone.
        process(consumer, "route_variants/petrochemical/heavy_oil_coke_recovery", "petroleum_delayed_coker")
                .fluidInput("ultratech:petroleum_heavy_oil", 1_000)
                .output(petroleum("petroleum_coke")).fluidOutput("ultratech:petroleum_asphalt", 200)
                .energy(78).time(420).stage(12).route("petrochemical_platform").save();
        process(consumer, "petroleum/reformate", "petroleum_catalytic_reformer")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_naphtha", 700)
                .fluidOutput("ultratech:petroleum_reformate", 600).energy(54).time(240).save();
        process(consumer, "petroleum/aromatics", "petroleum_catalytic_reformer")
                .fluidInput("ultratech:petroleum_reformate", 600)
                .fluidOutput("ultratech:petroleum_aromatics", 420).energy(54).time(240).save();
        process(consumer, "petroleum/hydrotreated_diesel", "petroleum_hydrotreating_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_diesel", 700)
                .fluidOutput("ultratech:petroleum_diesel", 650).energy(50).time(220).save();
        process(consumer, "petroleum/ethylene", "petroleum_steam_cracker")
                .fluidInput("ultratech:petroleum_naphtha", 800).fluidOutput("ultratech:petroleum_ethylene", 320).energy(64).time(280).save();
        process(consumer, "petroleum/propylene", "petroleum_steam_cracker")
                .fluidInput("ultratech:petroleum_naphtha", 800).fluidOutput("ultratech:petroleum_propylene", 240).energy(64).time(280).save();
        process(consumer, "petroleum/butadiene", "petroleum_steam_cracker")
                .fluidInput("ultratech:petroleum_cracked_gas", 800).fluidOutput("ultratech:petroleum_butadiene", 180).energy(64).time(280).save();
        process(consumer, "petroleum/polyethylene", "petroleum_polyethylene_kettle")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_ethylene", 500)
                .output(petroleum("polyethylene_pellet_petro"), 2).energy(54).time(240).save();
        // Renewable ethylene is not treated as identical feed: activated-carbon cleanup and a lower
        // yield make it a slow contingency route rather than a free replacement for petrochemical ethylene.
        process(consumer, "route_variants/petrochemical/renewable_ethylene_polyethylene_recovery", "petroleum_polyethylene_kettle")
                .input(sorghum("activated_carbon")).fluidInput("ultratech:ethylene", 650)
                .output(petroleum("polyethylene_pellet_petro")).energy(76).time(380).stage(12)
                .route("petrochemical_platform").save();
        process(consumer, "petroleum/polypropylene", "petroleum_polypropylene_kettle")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_propylene", 500)
                .output(petroleum("polypropylene_pellet"), 2).energy(54).time(240).save();
        process(consumer, "petroleum/ethylene_glycol", "petroleum_ethylene_glycol_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_ethylene", 400)
                .fluidOutput("ultratech:petroleum_ethylene_glycol", 300).energy(54).time(240).save();
        process(consumer, "petroleum/pvc", "petroleum_pvc_polymerization_kettle")
                .fluidInput("ultratech:chlor_alkali_vinyl_chloride", 500)
                .output(petroleum("pvc_pellet_petro"), 2).energy(54).time(240).save();
        process(consumer, "petroleum/styrene", "petroleum_styrene_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_aromatics", 400)
                .fluidOutput("ultratech:petroleum_styrene", 300).energy(58).time(240).save();
        process(consumer, "petroleum/polystyrene", "petroleum_styrene_reactor")
                .fluidInput("ultratech:petroleum_styrene", 400)
                .output(petroleum("polystyrene_pellet"), 2).energy(58).time(240).save();
        process(consumer, "petroleum/polyester", "petroleum_polyester_polycondensation_kettle")
                .input(petroleum("polyethylene_pellet_petro")).fluidInput("ultratech:petroleum_ethylene_glycol", 300)
                .output(petroleum("pet_pellet"), 2).energy(58).time(260).save();
        process(consumer, "petroleum/nylon6", "petroleum_nylon_polymerization_kettle")
                .input(petroleum("petrochemical_catalyst")).input(Items.STRING)
                .output(petroleum("nylon6_pellet"), 2).energy(58).time(260).save();
        petrochemicalServiceVariants(consumer);

        process(consumer, "precision/precision_metal_blank", "cnc_milling_machine")
                .input(iron("rolled_steel_stock")).input(precision("precision_design_blueprint"))
                .output(precision("precision_metal_blank")).energy(140).time(220).save();
        process(consumer, "precision/cnc_precision_component", "cnc_milling_machine")
                .input(precision("precision_metal_blank")).input(precision("precision_design_blueprint"))
                .output(precision("precision_component")).output(precision("gearbox_housing")).output(precision("turbine_blade_blank"))
                .energy(140).time(220).save();
        process(consumer, "precision/high_precision_cavity", "edm_machine")
                .input(precision("precision_component")).input(precision("edm_electrode")).fluidInput("ultratech:precision_dielectric_fluid", 500)
                .output(precision("high_precision_cavity")).energy(170).time(260).save();
        process(consumer, "precision/precision_sheet", "laser_cutting_machine")
                .input(copper("rolled_copper_plate")).input(precision("laser_tube"))
                .output(precision("precision_sheet"), 2).energy(180).time(220).save();
        process(consumer, "precision/vacuum_hardened_part", "vacuum_heat_treatment_furnace")
                .input(precision("precision_component")).output(precision("vacuum_hardened_part")).energy(210).time(280).save();
        process(consumer, "precision/vacuum_annealed_part", "vacuum_heat_treatment_furnace")
                .input(precision("high_precision_cavity")).output(precision("vacuum_annealed_part")).energy(210).time(280).save();
        process(consumer, "precision/deep_bore_precision_shaft", "deep_hole_drilling_machine")
                .input(refractory("titanium_stock")).input(precision("carbide_cutting_tool"))
                .output(precision("deep_bore_precision_shaft")).energy(205).time(260).save();
        process(consumer, "precision/five_axis_surface_component", "five_axis_machining_center")
                .input(precision("precision_metal_blank")).input(precision("carbide_cutting_tool"))
                .output(precision("five_axis_surface_component")).energy(260).time(320).save();
        process(consumer, "precision/mirror_metal_part", "electrolytic_polishing_machine")
                .input(precision("vacuum_hardened_part")).fluidInput("ultratech:precision_electrolyte", 500)
                .output(precision("mirror_metal_part")).energy(230).time(260).save();
        process(consumer, "precision/high_precision_cut_part", "waterjet_cutting_machine")
                .input(precision("precision_sheet")).input(precision("abrasive_garnet")).fluidInput("ultratech:waterjet_slurry", 500)
                .output(precision("high_precision_cut_part")).energy(280).time(300).save();
        process(consumer, "precision/ultra_precision_rotor", "ultra_precision_lathe")
                .input(precision("deep_bore_precision_shaft")).input(precision("mirror_metal_part"))
                .output(precision("ultra_precision_rotor")).energy(300).time(340).save();

        process(consumer, "precision/monocrystal_silicon_boule", "monocrystal_growth_furnace")
                .input(silicon("polysilicon")).input(precision("seed_crystal"))
                .output(precision("monocrystal_silicon_boule")).energy(240).time(360).save();
        process(consumer, "precision/raw_wafer_slice", "wafer_slicing_machine")
                .input(precision("monocrystal_silicon_boule")).fluidInput("ultratech:semiconductor_cutting_fluid", 500)
                .output(precision("raw_wafer_slice"), 4).energy(210).time(260).save();
        process(consumer, "precision/ground_wafer", "wafer_lapping_machine")
                .input(precision("raw_wafer_slice")).fluidInput("ultratech:semiconductor_lapping_slurry", 500)
                .output(precision("ground_wafer")).energy(230).time(280).save();
        process(consumer, "precision/ultra_flat_wafer", "cmp_machine")
                .input(precision("ground_wafer")).fluidInput("ultratech:semiconductor_cmp_slurry", 500)
                .output(precision("ultra_flat_wafer")).energy(260).time(300).save();
        process(consumer, "precision/patterned_wafer", "photolithography_stepper")
                .input(precision("ultra_flat_wafer")).input(precision("mask_reticle")).fluidInput("ultratech:photoresist_solution", 500)
                .output(precision("patterned_wafer")).energy(340).time(360).save();
        process(consumer, "precision/microstructured_wafer", "plasma_etcher")
                .input(precision("patterned_wafer")).fluidInput("ultratech:semiconductor_etching_gas", 500)
                .output(precision("microstructured_wafer")).energy(320).time(320).save();
        process(consumer, "precision/oxide_film_wafer", "cvd_furnace")
                .input(precision("microstructured_wafer")).fluidInput("ultratech:semiconductor_cvd_gas", 500)
                .output(precision("oxide_film_wafer")).energy(380).time(360).save();
        process(consumer, "precision/metallized_wafer", "pvd_system")
                .input(precision("oxide_film_wafer")).input(precision("pvd_target"))
                .output(precision("metallized_wafer")).energy(390).time(360).save();
        process(consumer, "precision/doped_wafer", "ion_implanter")
                .input(precision("metallized_wafer")).input(precision("dopant_source"))
                .output(precision("doped_wafer")).energy(420).time(380).save();
        process(consumer, "precision/activated_wafer", "wafer_annealing_furnace")
                .input(precision("doped_wafer")).output(precision("activated_wafer")).energy(440).time(340).save();
        process(consumer, "precision/tested_wafer", "wafer_probe_station")
                .input(precision("activated_wafer")).output(precision("tested_wafer")).energy(360).time(260).save();
        process(consumer, "precision/chip_die", "wafer_dicing_saw")
                .input(precision("tested_wafer")).output(precision("chip_die"), 8).energy(390).time(300).save();
        process(consumer, "precision/packaged_chip", "chip_packaging_machine")
                .input(precision("chip_die")).input(precision("lead_frame")).input(precision("molding_compound"))
                .output(precision("packaged_chip")).energy(480).time(360).save();

        process(consumer, "precision/superlattice_material", "mbe_growth_system")
                .input(precision("epitaxy_substrate")).input(precision("mbe_source_material"))
                .output(precision("superlattice_material")).energy(320).time(400).save();
        process(consumer, "precision/nano_patterned_wafer", "electron_beam_lithography_machine")
                .input(precision("ultra_flat_wafer")).input(precision("electron_resist")).fluidInput("ultratech:photoresist_solution", 500)
                .output(precision("nano_patterned_wafer")).energy(420).time(420).save();
        process(consumer, "precision/nanostructured_wafer", "nanoimprint_machine")
                .input(precision("nano_patterned_wafer")).input(precision("nanoimprint_template"))
                .output(precision("nanostructured_wafer")).energy(430).time(340).save();
        process(consumer, "precision/nano_film_substrate", "ald_furnace")
                .input(precision("epitaxy_substrate")).input(precision("ald_precursor")).fluidInput("ultratech:ald_precursor_gas", 500)
                .output(precision("nano_film_substrate")).energy(460).time(380).save();
        process(consumer, "precision/metal_nanoparticles", "nanoparticle_synthesis_reactor")
                .input(precision("metal_salt")).input(precision("nanoreductant")).fluidInput("ultratech:quantum_dot_solvent", 500)
                .output(precision("metal_nanoparticles")).energy(500).time(380).save();
        process(consumer, "precision/conductive_glass", "transparent_conductive_film_deposition_system")
                .input(precision("ito_target")).input(silicon("industrial_glass"))
                .output(precision("conductive_glass")).energy(520).time(380).save();
        process(consumer, "precision/micro_nano_structure", "laser_direct_write_lithography_machine")
                .input(precision("laser_resist_substrate")).fluidInput("ultratech:photoresist_solution", 500)
                .output(precision("micro_nano_structure")).energy(600).time(420).save();
        process(consumer, "precision/micro_3d_structure", "multiphoton_polymerization_3d_printer")
                .input(precision("multiphoton_resin")).fluidInput("ultratech:photoresist_solution", 500)
                .output(precision("micro_3d_structure")).energy(720).time(460).save();

        process(consumer, "precision/superconducting_film", "superconducting_film_deposition_system")
                .input(precision("superconducting_target")).input(precision("nano_film_substrate"))
                .output(precision("superconducting_film")).energy(760).time(420).save();
        process(consumer, "precision/quantum_dot_solution", "quantum_dot_synthesis_reactor")
                .input(precision("quantum_dot_precursor")).fluidInput("ultratech:quantum_dot_solvent", 500)
                .output(precision("quantum_dot_solution")).fluidOutput("ultratech:quantum_dot_solvent", 250).energy(760).time(420).save();
        process(consumer, "precision/topological_insulator_film", "topological_insulator_preparation_system")
                .input(precision("topological_target")).input(precision("nano_film_substrate"))
                .output(precision("topological_insulator_film")).energy(840).time(460).save();
        process(consumer, "precision/graphene_mos2_film", "two_dimensional_material_cvd_furnace")
                .input(precision("two_dimensional_precursor")).fluidInput("ultratech:semiconductor_cvd_gas", 500)
                .output(precision("graphene_mos2_film")).energy(960).time(500).save();
        process(consumer, "precision/squid_sensor", "squid_fabrication_line")
                .input(precision("superconducting_film")).input(precision("packaged_chip")).input(precision("ultra_precision_rotor"))
                .output(precision("squid_sensor")).energy(1100).time(540).save();

        process(consumer, "precision/molecular_precision_structure", "molecular_assembler")
                .input(precision("molecular_feedstock")).input(precision("atomic_flat_wafer"))
                .output(precision("molecular_precision_structure")).energy(520).time(420).save();
        process(consumer, "precision/self_assembled_nanostructure", "self_assembly_nano_reactor")
                .input(precision("dna_scaffold")).input(precision("metal_nanoparticles")).fluidInput("ultratech:quantum_dot_solvent", 500)
                .output(precision("self_assembled_nanostructure")).energy(580).time(420).save();
        process(consumer, "precision/high_energy_chemical", "plasma_catalytic_reactor")
                .input(precision("plasma_catalyst")).fluidInput("ultratech:subspace_field_plasma", 250)
                .output(precision("high_energy_chemical")).energy(620).time(420).save();
        process(consumer, "precision/directed_precision_part", "directed_energy_workbench")
                .input(precision("directed_energy_lens")).input(precision("five_axis_surface_component"))
                .output(precision("directed_precision_part")).energy(700).time(440).save();
        process(consumer, "precision/near_net_shape_part", "stress_field_forming_machine")
                .input(precision("stress_forming_powder")).input(precision("high_precision_cavity"))
                .output(precision("near_net_shape_part")).energy(760).time(440).save();
        process(consumer, "precision/atomic_flat_wafer", "quantum_beam_etcher")
                .input(precision("activated_wafer")).input(precision("quantum_beam_source")).fluidInput("ultratech:quantum_beam_flux", 250)
                .output(precision("atomic_flat_wafer")).energy(960).time(500).save();
        process(consumer, "precision/topological_quantum_material", "topological_matter_synthesis_furnace")
                .input(precision("topological_insulator_film")).input(precision("topological_inducer"))
                .output(precision("topological_quantum_material")).energy(1120).time(540).save();
        process(consumer, "precision/compressed_state_alloy", "subspace_forge")
                .input(precision("subspace_field_coil")).input(precision("near_net_shape_part")).fluidInput("ultratech:subspace_field_plasma", 500)
                .output(precision("compressed_state_alloy")).energy(1280).time(560).save();
        process(consumer, "precision/time_crystal", "time_crystal_growth_furnace")
                .input(precision("time_crystal_seed")).input(precision("topological_quantum_material"))
                .output(precision("time_crystal")).energy(1420).time(600).save();
        process(consumer, "precision/pure_dark_matter", "dark_matter_purification_tower")
                .input(precision("dark_matter_crude")).fluidInput("ultratech:dark_matter_slurry", 500)
                .output(precision("pure_dark_matter")).energy(1600).time(640).save();
    }

    private static IndustrialProcessBuilder process(Consumer<FinishedRecipe> consumer, String id, String machine) {
        return new IndustrialProcessBuilder(consumer, UltraTech.id("industrial_process/" + id), machine);
    }

    private static IndustrialIntegrationLink.Link integration(String id) {
        return IndustrialIntegrationLink.byId(id)
                .orElseThrow(() -> new IllegalStateException("Missing industrial integration link: " + id));
    }

    private static void electrochemistryBootstrapRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, electrochemistry("electrochemical_catalyst"), 2)
                .requires(ModItems.NICKEL_DUST.get())
                .requires(ModItems.COPPER_DUST.get())
                .requires(Items.REDSTONE)
                .unlockedBy("has_nickel_dust", has(ModItems.NICKEL_DUST.get()))
                .save(consumer, UltraTech.id("electrochemistry/electrochemical_catalyst"));
    }

    private static void nanoCryogenicBootstrapRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, nano("metal_salt_precursor"), 2)
                .requires(ModItems.COPPER_DUST.get())
                .requires(ModItems.NICKEL_DUST.get())
                .requires(Items.REDSTONE)
                .unlockedBy("has_copper_dust", has(ModItems.COPPER_DUST.get()))
                .save(consumer, UltraTech.id("nanomaterials/metal_salt_precursor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, nano("precipitation_agent"), 2)
                .requires(Items.CALCITE)
                .requires(Items.REDSTONE)
                .unlockedBy("has_calcite", has(Items.CALCITE))
                .save(consumer, UltraTech.id("nanomaterials/precipitation_agent"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, nano("grinding_media"), 8)
                .pattern("ISI").pattern("SCS").pattern("ISI")
                .define('I', ModItems.STEEL_INGOT.get())
                .define('S', ModItems.SILICON_WAFER.get())
                .define('C', ModItems.ADVANCED_CIRCUIT.get())
                .unlockedBy("has_advanced_circuit", has(ModItems.ADVANCED_CIRCUIT.get()))
                .save(consumer, UltraTech.id("nanomaterials/grinding_media"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, nano("carbon_catalyst_substrate"), 2)
                .pattern("ACA").pattern("CSC").pattern("ACA")
                .define('A', sorghum("activated_carbon"))
                .define('C', ModItems.COPPER_PLATE.get())
                .define('S', ModItems.NICKEL_DUST.get())
                .unlockedBy("has_activated_carbon", has(sorghum("activated_carbon")))
                .save(consumer, UltraTech.id("nanomaterials/carbon_catalyst_substrate"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, nano("polymer_spinning_polymer"), 2)
                .requires(sorghum("bioplastic_pellet"))
                .requires(petroleum("nylon6_pellet"))
                .unlockedBy("has_bioplastic", has(sorghum("bioplastic_pellet")))
                .save(consumer, UltraTech.id("nanomaterials/polymer_spinning_polymer"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cryogenic("air_filter_cartridge"))
                .pattern("PIP").pattern("IFI").pattern("PIP")
                .define('P', sisal("filter_paper"))
                .define('I', ModItems.IRON_PLATE.get())
                .define('F', ModItems.BASIC_CIRCUIT.get())
                .unlockedBy("has_filter_paper", has(sisal("filter_paper")))
                .save(consumer, UltraTech.id("cryogenic/air_filter_cartridge"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cryogenic("helium_feedstock_cartridge"))
                .pattern(" I ").pattern("IFI").pattern(" I ")
                .define('I', ModItems.STEEL_INGOT.get())
                .define('F', ModItems.ADVANCED_CIRCUIT.get())
                .unlockedBy("has_advanced_circuit", has(ModItems.ADVANCED_CIRCUIT.get()))
                .save(consumer, UltraTech.id("cryogenic/helium_feedstock_cartridge"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cryogenic("cryogenic_insulation_panel"), 2)
                .pattern("ATA").pattern("SCS").pattern("ATA")
                .define('A', nano("silica_aerogel"))
                .define('T', ModItems.NATIVE_INGOTS.get("titanium").get())
                .define('S', ModItems.STEEL_PLATE.get())
                .define('C', ModItems.ADVANCED_CIRCUIT.get())
                .unlockedBy("has_silica_aerogel", has(nano("silica_aerogel")))
                .save(consumer, UltraTech.id("cryogenic/cryogenic_insulation_panel"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, cryogenic("cryogenic_flow_meter"))
                .pattern(" T ").pattern("ICI").pattern(" T ")
                .define('T', ModItems.NATIVE_INGOTS.get("titanium").get())
                .define('I', cryogenic("cryogenic_insulation_panel"))
                .define('C', ModItems.ADVANCED_CIRCUIT.get())
                .unlockedBy("has_cryogenic_panel", has(cryogenic("cryogenic_insulation_panel")))
                .save(consumer, UltraTech.id("cryogenic/cryogenic_flow_meter"));
        cryogenicTankItemRecipe(consumer, "liquid_nitrogen_tank");
        cryogenicTankItemRecipe(consumer, "liquid_oxygen_tank");
        cryogenicTankItemRecipe(consumer, "liquid_argon_tank");
        cryogenicTankItemRecipe(consumer, "liquid_hydrogen_tank");
        cryogenicTankItemRecipe(consumer, "liquid_helium_tank");
    }

    private static void opticsBootstrapRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, optics("optical_glass_batch"), 2)
                .requires(silicon("glass_batch"))
                .requires(nano("nano_silica_powder"))
                .requires(chemical("limestone", ChemicalForm.POWDER))
                .unlockedBy("has_glass_batch", has(silicon("glass_batch")))
                .save(consumer, UltraTech.id("optics/optical_glass_batch"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, optics("high_purity_quartz_tube"), 2)
                .pattern(" Q ").pattern("Q Q").pattern(" Q ")
                .define('Q', silicon("washed_quartz_sand"))
                .unlockedBy("has_washed_quartz_sand", has(silicon("washed_quartz_sand")))
                .save(consumer, UltraTech.id("optics/high_purity_quartz_tube"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, optics("rare_earth_optical_dopant"))
                .requires(rareEarth("rare_earth_oxide"))
                .requires(Items.REDSTONE)
                .unlockedBy("has_rare_earth_oxide", has(rareEarth("rare_earth_oxide")))
                .save(consumer, UltraTech.id("optics/rare_earth_optical_dopant"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, optics("optical_coating_target"))
                .pattern("ACA").pattern("CSC").pattern("ACA")
                .define('A', nano("nano_alumina_powder"))
                .define('C', ModItems.COPPER_PLATE.get())
                .define('S', Items.QUARTZ)
                .unlockedBy("has_nano_alumina", has(nano("nano_alumina_powder")))
                .save(consumer, UltraTech.id("optics/optical_coating_target"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, optics("laser_crystal_charge"))
                .requires(rareEarth("rare_earth_oxide"))
                .requires(nano("nano_alumina_powder"))
                .requires(Items.EMERALD)
                .unlockedBy("has_rare_earth_oxide", has(rareEarth("rare_earth_oxide")))
                .save(consumer, UltraTech.id("optics/laser_crystal_charge"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, optics("cerium_polishing_powder"), 2)
                .requires(rareEarth("rare_earth_polishing_powder"))
                .requires(nano("nano_alumina_powder"))
                .unlockedBy("has_rare_earth_polishing_powder", has(rareEarth("rare_earth_polishing_powder")))
                .save(consumer, UltraTech.id("optics/cerium_polishing_powder"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, optics("optical_adhesive"))
                .requires(petroleum("pet_pellet"))
                .requires(Items.SLIME_BALL)
                .unlockedBy("has_pet_pellet", has(petroleum("pet_pellet")))
                .save(consumer, UltraTech.id("optics/optical_adhesive"));
    }

    private static void cryogenicTankItemRecipe(Consumer<FinishedRecipe> consumer, String id) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cryogenic(id))
                .pattern("TIT").pattern("IPI").pattern("TIT")
                .define('T', ModItems.NATIVE_INGOTS.get("titanium").get())
                .define('I', cryogenic("cryogenic_insulation_panel"))
                .define('P', ModItems.STEEL_PLATE.get())
                .unlockedBy("has_cryogenic_panel", has(cryogenic("cryogenic_insulation_panel")))
                .save(consumer, UltraTech.id("cryogenic/" + id));
    }

    private static void electrochemistryProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        process(consumer, "electrochemistry/water_electrolysis", "water_electrolyzer")
                .fluidInput("minecraft:water", 500)
                .fluidOutput("ultratech:chlor_alkali_hydrogen", 330)
                .fluidOutput("ultratech:electrochemical_oxygen", 165)
                .energy(150).time(200).save();

        platingRecipe(consumer, "copper", "copper_plating_electrolyte", "copper_plated_component");
        platingRecipe(consumer, "nickel", "nickel_plating_electrolyte", "nickel_plated_component");
        platingRecipe(consumer, "chromium", "chromium_plating_electrolyte", "chromium_plated_component");
        platingRecipe(consumer, "zinc", "zinc_plating_electrolyte", "zinc_plated_component");
        platingRecipe(consumer, "gold", "gold_plating_electrolyte", "gold_plated_component");
        platingRecipe(consumer, "silver", "silver_plating_electrolyte", "silver_plated_component");
        platingRecipe(consumer, "platinum", "platinum_plating_electrolyte", "platinum_plated_component");

        anodizingRecipe(consumer, "natural", null, "anodized_aluminum_natural");
        anodizingRecipe(consumer, "red", Items.RED_DYE, "anodized_aluminum_red");
        anodizingRecipe(consumer, "blue", Items.BLUE_DYE, "anodized_aluminum_blue");
        anodizingRecipe(consumer, "gold", Items.YELLOW_DYE, "anodized_aluminum_gold");
        anodizingRecipe(consumer, "green", Items.GREEN_DYE, "anodized_aluminum_green");
        anodizingRecipe(consumer, "purple", Items.PURPLE_DYE, "anodized_aluminum_purple");
        anodizingRecipe(consumer, "black", Items.BLACK_DYE, "anodized_aluminum_black");

        process(consumer, "electrochemistry/electrodialysis", "electrodialyzer")
                .fluidInput("ultratech:mixed_salt_solution", 500)
                .fluidOutput("ultratech:purified_water", 300)
                .fluidOutput("ultratech:concentrated_brine", 200)
                .energy(120).time(220).save();

        process(consumer, "electrochemistry/glyoxylic_acid", "organic_electrosynthesis_reactor")
                .input(electrochemistry("electrochemical_catalyst"))
                .fluidInput("ultratech:organic_electrosynthesis_precursor", 500)
                .fluidOutput("ultratech:glyoxylic_acid_solution", 400)
                .energy(150).time(260).save();
        process(consumer, "electrochemistry/sorbic_acid", "organic_electrosynthesis_reactor")
                .input(electrochemistry("electrochemical_catalyst"))
                .fluidInput("ultratech:ethanol", 500)
                .fluidOutput("ultratech:sorbic_acid_solution", 350)
                .energy(150).time(260).save();
        process(consumer, "electrochemistry/tetraethyl_lead", "organic_electrosynthesis_reactor")
                .input(nonferrous("refined_lead")).input(electrochemistry("electrochemical_catalyst"))
                .fluidInput("ultratech:petroleum_ethylene", 500)
                .fluidOutput("ultratech:tetraethyl_lead_solution", 250)
                .energy(150).time(300).save();

        platingInspectionRecipe(consumer, "copper_plated_component");
        platingInspectionRecipe(consumer, "nickel_plated_component");
        platingInspectionRecipe(consumer, "chromium_plated_component");
        platingInspectionRecipe(consumer, "zinc_plated_component");
        platingInspectionRecipe(consumer, "gold_plated_component");
        platingInspectionRecipe(consumer, "silver_plated_component");
        platingInspectionRecipe(consumer, "platinum_plated_component");
    }

    private static void nanoCryogenicProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        process(consumer, "nanomaterials/sol_gel", "sol_gel_reactor")
                .input(nano("metal_salt_precursor"))
                .fluidInput("minecraft:water", 500).fluidInput("ultratech:ethanol", 250)
                .fluidOutput("ultratech:nano_sol_gel", 600).energy(120).time(220).save();
        process(consumer, "nanomaterials/spinning_solution", "sol_gel_reactor")
                .input(nano("polymer_spinning_polymer")).fluidInput("ultratech:ethanol", 500)
                .fluidOutput("ultratech:polymer_spinning_solution", 600).energy(120).time(220).save();
        process(consumer, "nanomaterials/wet_aerogel_gel", "sol_gel_reactor")
                .fluidInput("ultratech:nano_sol_gel", 500).fluidOutput("ultratech:wet_aerogel_gel", 500)
                .energy(120).time(220).save();
        process(consumer, "nanomaterials/quantum_dot_precursor", "sol_gel_reactor")
                .input(nano("metal_salt_precursor")).fluidInput("ultratech:quantum_dot_solvent", 400)
                .fluidOutput("ultratech:quantum_dot_precursor_solution", 400).energy(120).time(220).save();
        process(consumer, "nanomaterials/coprecipitation", "coprecipitation_reactor")
                .input(nano("metal_salt_precursor")).input(nano("precipitation_agent"))
                .fluidInput("minecraft:water", 500).fluidOutput("ultratech:nano_precipitate_slurry", 650)
                .energy(100).time(200).save();
        process(consumer, "nanomaterials/hydrothermal_crystal", "hydrothermal_autoclave")
                .fluidInput("ultratech:nano_sol_gel", 500).fluidInput("minecraft:water", 250)
                .output(nano("nano_crystal_feedstock"), 2).energy(200).time(260).save();
        process(consumer, "nanomaterials/nano_suspension", "hydrothermal_autoclave")
                .fluidInput("ultratech:nano_sol_gel", 500).fluidOutput("ultratech:nano_particle_suspension", 450)
                .energy(200).time(260).save();
        process(consumer, "nanomaterials/cryogenic_ball_mill", "high_energy_ball_mill")
                .input(nano("nano_crystal_feedstock")).input(nano("grinding_media"))
                .fluidInput("ultratech:liquid_nitrogen", 250).output(nano("nano_oxide_mixture"), 3)
                .energy(150).time(240).save();
        process(consumer, "nanomaterials/oxide_classification", "nano_classifier")
                .input(nano("nano_oxide_mixture"), 2)
                .output(nano("nano_silica_powder")).output(nano("nano_titania_powder"))
                .energy(80).time(180).save();
        process(consumer, "nanomaterials/alumina_classification", "nano_classifier")
                .input(aluminum("alumina")).output(nano("nano_alumina_powder"), 2).energy(80).time(180).save();
        process(consumer, "nanomaterials/zirconia_hydrothermal", "hydrothermal_autoclave")
                .input(nano("metal_salt_precursor")).fluidInput("ultratech:nano_precipitate_slurry", 500)
                .output(nano("nano_zirconia_powder")).energy(200).time(260).save();
        process(consumer, "nanomaterials/cnt_cvd", "nano_cvd_furnace")
                .input(nano("carbon_catalyst_substrate")).input(nano("nano_iron_powder"))
                .fluidInput("ultratech:nano_carbon_feedstock", 500)
                .fluidInput("ultratech:liquid_argon", 100).output(nano("carbon_nanotube_powder"), 2)
                .energy(400).time(320).save();
        process(consumer, "nanomaterials/graphene_cvd", "nano_cvd_furnace")
                .input(nano("carbon_catalyst_substrate")).fluidInput("ultratech:nano_carbon_feedstock", 500)
                .output(nano("graphene_oxide")).energy(400).time(320).save();
        process(consumer, "nanomaterials/graphene_reduction", "nano_cvd_furnace")
                .input(nano("graphene_oxide")).input(nano("carbon_catalyst_substrate"))
                .fluidInput("ultratech:high_purity_hydrogen", 250).output(nano("graphene_powder"))
                .energy(400).time(320).save();
        process(consumer, "nanomaterials/electrospinning", "electrospinning_machine")
                .input(nano("polymer_spinning_polymer")).fluidInput("ultratech:polymer_spinning_solution", 500)
                .output(nano("nanofiber_mat")).energy(180).time(240).save();
        process(consumer, "nanomaterials/carbon_nanofiber", "nano_plasma_reactor")
                .input(nano("nanofiber_mat")).fluidInput("ultratech:nano_carbon_feedstock", 250)
                .output(nano("carbon_nanofiber_mat")).energy(500).time(320).save();
        process(consumer, "nanomaterials/carbon_feedstock", "nano_plasma_reactor")
                .input(Items.COAL, 2).fluidInput("ultratech:liquid_methane", 250)
                .fluidOutput("ultratech:nano_carbon_feedstock", 500).energy(500).time(320).save();
        process(consumer, "nanomaterials/nano_metals", "nano_plasma_reactor")
                .input(ModItems.IRON_DUST.get()).input(ModItems.NICKEL_DUST.get())
                .fluidInput("ultratech:nano_carbon_feedstock", 250)
                .output(nano("nano_iron_powder")).output(nano("nano_nickel_powder"))
                .energy(500).time(320).save();
        process(consumer, "nanomaterials/noble_nano_metals", "nano_plasma_reactor")
                .input(ModItems.SILVER_DUST.get()).input(ModItems.GOLD_DUST.get())
                .fluidInput("ultratech:nano_carbon_feedstock", 250)
                .output(nano("nano_silver_powder")).output(nano("nano_gold_powder"))
                .energy(500).time(320).save();
        process(consumer, "nanomaterials/supercritical_drying", "supercritical_dryer")
                .fluidInput("ultratech:wet_aerogel_gel", 500).fluidInput("ultratech:supercritical_carbon_dioxide", 500)
                .output(nano("silica_aerogel")).energy(300).time(300).save();
        process(consumer, "nanomaterials/carbon_dioxide_supercritical", "supercritical_dryer")
                .fluidInput("ultratech:liquid_carbon_dioxide", 500)
                .fluidOutput("ultratech:supercritical_carbon_dioxide", 500).energy(300).time(300).save();
        process(consumer, "nanomaterials/carbon_aerogel", "supercritical_dryer")
                .input(sorghum("activated_carbon")).fluidInput("ultratech:wet_aerogel_gel", 500)
                .fluidInput("ultratech:supercritical_carbon_dioxide", 500).output(nano("carbon_aerogel"))
                .energy(300).time(300).save();
        process(consumer, "nanomaterials/oxide_aerogel", "supercritical_dryer")
                .input(nano("nano_oxide_mixture")).fluidInput("ultratech:wet_aerogel_gel", 500)
                .fluidInput("ultratech:supercritical_carbon_dioxide", 500).output(nano("metal_oxide_aerogel"))
                .energy(300).time(300).save();
        process(consumer, "nanomaterials/dialysis_purification", "dialysis_purification_system")
                .fluidInput("ultratech:nano_particle_suspension", 500).fluidOutput("ultratech:nano_dispersion", 400)
                .output(nano("nano_particle_concentrate")).energy(60).time(200).save();
        process(consumer, "nanomaterials/nano_pellet", "nano_pelletizer")
                .input(nano("nano_alumina_powder")).input(sorghum("bioplastic_pellet"))
                .output(nano("nano_pellet_target")).energy(100).time(200).save();
        process(consumer, "nanomaterials/nano_coating", "nano_spray_coater")
                .input(nano("nano_pellet_target")).fluidInput("ultratech:nano_dispersion", 250)
                .output(nano("graphene_film")).energy(120).time(220).save();
        process(consumer, "nanomaterials/cnt_film", "nano_spray_coater")
                .input(nano("carbon_nanotube_powder")).fluidInput("ultratech:nano_dispersion", 250)
                .output(nano("carbon_nanotube_film")).energy(120).time(220).save();
        process(consumer, "nanomaterials/quantum_dots_cdse", "nano_plasma_reactor")
                .input(nano("nano_silver_powder")).input(cryogenic("millikelvin_environment_module"))
                .fluidInput("ultratech:quantum_dot_precursor_solution", 400)
                .output(nano("cadmium_selenide_quantum_dots")).energy(500).time(320).save();
        process(consumer, "nanomaterials/quantum_dots_inp", "nano_plasma_reactor")
                .input(nano("nano_gold_powder")).input(cryogenic("millikelvin_environment_module"))
                .fluidInput("ultratech:quantum_dot_precursor_solution", 400)
                .output(nano("indium_phosphide_quantum_dots")).energy(500).time(320).save();
        process(consumer, "nanomaterials/quantum_dots_perovskite", "nano_plasma_reactor")
                .input(nano("nano_zirconia_powder")).input(cryogenic("millikelvin_environment_module"))
                .fluidInput("ultratech:quantum_dot_precursor_solution", 400)
                .output(nano("perovskite_quantum_dots")).energy(500).time(320).save();

        process(consumer, "cryogenic/air_filtration", "air_filtration_compression_unit")
                .input(cryogenic("air_filter_cartridge")).fluidInput("ultratech:compressed_air", 1000)
                .fluidOutput("ultratech:filtered_compressed_air", 900).energy(200).time(240).save();
        process(consumer, "cryogenic/helium_feed_gas", "air_filtration_compression_unit")
                .input(cryogenic("helium_feedstock_cartridge")).input(cryogenic("air_filter_cartridge"))
                .fluidInput("ultratech:compressed_air", 500).fluidOutput("ultratech:helium_rich_natural_gas", 500)
                .energy(200).time(240).save();
        process(consumer, "cryogenic/hydrogen_purification", "hydrogen_purifier")
                .fluidInput("ultratech:chlor_alkali_hydrogen", 500)
                .fluidOutput("ultratech:high_purity_hydrogen", 450).output(cryogenic("high_purity_hydrogen_cartridge"))
                .energy(80).time(200).save();
        process(consumer, "cryogenic/helium_extraction", "helium_extraction_tower")
                .input(cryogenic("helium_feedstock_cartridge")).fluidInput("ultratech:helium_rich_natural_gas", 500)
                .fluidOutput("ultratech:crude_helium", 300).output(cryogenic("crude_helium_cartridge"))
                .output(cryogenic("helium_tail_gas_cartridge")).energy(300).time(320).save();
        process(consumer, "cryogenic/air_fractionation", "air_fractionation_column")
                .fluidInput("ultratech:filtered_compressed_air", 1000)
                .fluidOutput("ultratech:liquid_nitrogen", 500).fluidOutput("ultratech:liquid_oxygen", 300)
                .fluidOutput("ultratech:liquid_argon", 100).energy(500).time(360).save();
        process(consumer, "cryogenic/hydrogen_liquefaction", "hydrogen_liquefier")
                .fluidInput("ultratech:high_purity_hydrogen", 500).fluidOutput("ultratech:liquid_hydrogen", 400)
                .energy(600).time(380).save();
        process(consumer, "cryogenic/helium_liquefaction", "helium_liquefier")
                .fluidInput("ultratech:crude_helium", 500).fluidOutput("ultratech:liquid_helium", 350)
                .energy(800).time(420).save();
        cryogenicStorageRecipe(consumer, "liquid_nitrogen");
        cryogenicStorageRecipe(consumer, "liquid_oxygen");
        cryogenicStorageRecipe(consumer, "liquid_argon");
        cryogenicStorageRecipe(consumer, "liquid_hydrogen");
        cryogenicStorageRecipe(consumer, "liquid_helium");
        process(consumer, "cryogenic/distribution", "cryogenic_distribution_manifold")
                .input(cryogenic("cryogenic_flow_meter")).fluidInput("ultratech:liquid_nitrogen", 1000)
                .fluidOutput("ultratech:liquid_nitrogen", 950).energy(20).time(40).save();
        process(consumer, "cryogenic/dilution_refrigeration", "dilution_refrigerator")
                .input(nano("silica_aerogel")).fluidInput("ultratech:liquid_helium", 500)
                .fluidOutput("ultratech:cryogenic_coolant", 400).output(cryogenic("millikelvin_environment_module"))
                .energy(200).time(300).save();
        process(consumer, "cryogenic/superconductivity_test", "superconductivity_test_platform")
                .input(nano("nano_pellet_target")).input(nano("carbon_nanotube_film"))
                .fluidInput("ultratech:liquid_helium", 250).output(cryogenic("superconductivity_quality_report"))
                .energy(160).time(240).save();
        process(consumer, "cryogenic/cryostat_array", "cryostat_array")
                .input(cryogenic("cryogenic_insulation_panel")).fluidInput("ultratech:liquid_helium", 500)
                .fluidOutput("ultratech:cryogenic_coolant", 450).energy(220).time(260).save();
    }

    private static void opticsProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        process(consumer, "optics/melt_optical_glass", "optical_glass_melting_furnace")
                .input(optics("optical_glass_batch"), 2)
                .fluidOutput("ultratech:molten_optical_glass", 1000)
                .energy(600).time(360).save();
        process(consumer, "optics/cast_optical_glass", "glass_annealing_furnace")
                .fluidInput("ultratech:molten_optical_glass", 500)
                .output(optics("optical_glass_ingot"), 2)
                .energy(150).time(260).save();
        process(consumer, "optics/anneal_glass_blank", "glass_annealing_furnace")
                .input(optics("formed_optical_glass_blank"))
                .output(optics("annealed_optical_glass_blank"))
                .energy(150).time(260).save();
        process(consumer, "optics/cut_optical_glass", "optical_glass_cutter")
                .input(optics("optical_glass_ingot"))
                .output(optics("formed_optical_glass_blank"), 2)
                .energy(120).time(200).save();
        process(consumer, "optics/rough_grind", "optical_grinding_machine")
                .input(optics("annealed_optical_glass_blank"))
                .fluidInput("ultratech:optical_grinding_coolant", 250)
                .output(optics("rough_optical_blank"))
                .energy(150).time(220).save();
        process(consumer, "optics/fine_lap", "optical_lapping_machine")
                .input(optics("rough_optical_blank"))
                .input(nano("nano_alumina_powder"))
                .output(optics("lapped_optical_blank"))
                .energy(180).time(260).save();
        process(consumer, "optics/polish", "optical_polishing_machine")
                .input(optics("lapped_optical_blank"))
                .input(optics("cerium_polishing_powder"))
                .fluidInput("ultratech:optical_grinding_coolant", 250)
                .output(optics("polished_optical_blank"))
                .energy(200).time(280).save();
        process(consumer, "optics/lens", "optical_centering_edging_machine")
                .input(optics("polished_optical_blank"))
                .input(optics("optical_adhesive"))
                .output(optics("optical_lens"))
                .energy(130).time(200).save();
        process(consumer, "optics/prism", "optical_centering_edging_machine")
                .input(optics("polished_optical_blank"))
                .input(Items.AMETHYST_SHARD)
                .output(optics("optical_prism"))
                .energy(130).time(200).save();
        process(consumer, "optics/window", "optical_centering_edging_machine")
                .input(optics("polished_optical_blank"))
                .input(Items.QUARTZ)
                .output(optics("optical_window"))
                .energy(130).time(200).save();
        process(consumer, "optics/ar_coating", "vacuum_coating_machine")
                .input(optics("optical_lens"))
                .input(optics("optical_coating_target"))
                .fluidInput("ultratech:optical_coating_precursor", 250)
                .output(optics("ar_coated_optics"))
                .energy(350).time(320).save();
        process(consumer, "optics/hr_coating", "vacuum_coating_machine")
                .input(optics("optical_window"))
                .input(optics("optical_coating_target"))
                .fluidInput("ultratech:optical_coating_precursor", 250)
                .output(optics("hr_coated_optics"))
                .energy(350).time(320).save();
        process(consumer, "optics/mirror", "ion_beam_assisted_coater")
                .input(optics("polished_optical_blank"))
                .input(optics("optical_coating_target"))
                .fluidInput("ultratech:optical_coating_precursor", 250)
                .output(optics("optical_mirror"))
                .energy(400).time(340).save();
        process(consumer, "optics/beam_splitter", "ion_beam_assisted_coater")
                .input(optics("optical_prism"))
                .input(optics("optical_coating_target"))
                .fluidInput("ultratech:optical_coating_precursor", 250)
                .output(optics("beam_splitter"))
                .energy(400).time(340).save();
        process(consumer, "optics/filter", "ion_beam_assisted_coater")
                .input(optics("optical_window"))
                .input(optics("rare_earth_optical_dopant"))
                .fluidInput("ultratech:optical_coating_precursor", 250)
                .output(optics("optical_filter"))
                .energy(400).time(340).save();
        process(consumer, "optics/fiber_preform", "fiber_preform_fabrication_station")
                .input(optics("high_purity_quartz_tube"))
                .input(optics("rare_earth_optical_dopant"))
                .fluidInput("ultratech:optical_coating_precursor", 250)
                .output(optics("fiber_preform"))
                .energy(300).time(300).save();
        process(consumer, "optics/draw_fiber", "optical_fiber_drawing_tower")
                .input(optics("fiber_preform"))
                .output(optics("bare_optical_fiber"), 4)
                .energy(500).time(360).save();
        process(consumer, "optics/coat_fiber", "fiber_coating_curing_machine")
                .input(optics("bare_optical_fiber"), 2)
                .fluidInput("ultratech:fiber_coating_resin", 250)
                .output(optics("coated_optical_fiber"), 2)
                .energy(120).time(220).save();
        process(consumer, "optics/cable_fiber", "fiber_coating_curing_machine")
                .input(optics("coated_optical_fiber"), 2)
                .input(optics("optical_adhesive"))
                .output(optics("optical_cable"))
                .energy(120).time(220).save();
        process(consumer, "optics/grow_laser_crystal", "laser_crystal_growth_furnace")
                .input(optics("laser_crystal_charge"))
                .fluidInput("ultratech:liquid_argon", 250)
                .output(optics("laser_crystal_rod"))
                .energy(500).time(360).save();
        process(consumer, "optics/finish_laser_crystal", "laser_crystal_processing_system")
                .input(optics("laser_crystal_rod"))
                .input(optics("cerium_polishing_powder"))
                .fluidInput("ultratech:optical_coating_precursor", 100)
                .output(optics("laser_crystal"))
                .energy(200).time(300).save();
    }

    private static void standardMicrowaveQuantumBootstrapRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, standard("rolling_element_set"), 4)
                .requires(Items.IRON_NUGGET, 2).requires(ModItems.STEEL_NUGGET.get())
                .unlockedBy("has_steel", has(ModItems.STEEL_INGOT.get()))
                .save(consumer, UltraTech.id("standard_industry/rolling_element_set"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, standard("bearing_cage"), 2)
                .requires(ModItems.COPPER_WIRE.get(), 2).requires(ModItems.COPPER_PLATE.get())
                .unlockedBy("has_copper_wire", has(ModItems.COPPER_WIRE.get()))
                .save(consumer, UltraTech.id("standard_industry/bearing_cage"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, standard("seal_blank"), 2)
                .requires(rubber("industrial_rubber")).requires(ModItems.STEEL_PLATE.get())
                .unlockedBy("has_industrial_rubber", has(rubber("industrial_rubber")))
                .save(consumer, UltraTech.id("standard_industry/seal_blank"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, standard("machine_housing_blank"))
                .pattern("PPP").pattern("P P").pattern("PPP")
                .define('P', ModItems.STEEL_PLATE.get())
                .unlockedBy("has_steel_plate", has(ModItems.STEEL_PLATE.get()))
                .save(consumer, UltraTech.id("standard_industry/machine_housing_blank"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, microwave("microwave_shielding_panel"))
                .requires(ModItems.STEEL_PLATE.get(), 2).requires(ModItems.COPPER_WIRE.get(), 2)
                .unlockedBy("has_steel_plate", has(ModItems.STEEL_PLATE.get()))
                .save(consumer, UltraTech.id("microwave/microwave_shielding_panel"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, quantum("optical_microcavity"))
                .pattern("MLM").pattern("LGL").pattern("MLM")
                .define('M', optics("optical_mirror"))
                .define('L', optics("optical_lens"))
                .define('G', optics("optical_glass_ingot"))
                .unlockedBy("has_optical_mirror", has(optics("optical_mirror")))
                .save(consumer, UltraTech.id("quantum/optical_microcavity"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, quantum("single_photon_detector"))
                .requires(precision("packaged_chip")).requires(optics("optical_filter"))
                .unlockedBy("has_packaged_chip", has(precision("packaged_chip")))
                .save(consumer, UltraTech.id("quantum/single_photon_detector"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, quantum("superconducting_resonator"))
                .pattern("SCS").pattern("CFC").pattern("SCS")
                .define('S', precision("superconducting_film"))
                .define('C', cryogenic("millikelvin_environment_module"))
                .define('F', nano("carbon_nanotube_film"))
                .unlockedBy("has_superconducting_film", has(precision("superconducting_film")))
                .save(consumer, UltraTech.id("quantum/superconducting_resonator"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, quantum("quantum_readout_circuit"))
                .pattern("QCQ").pattern("RFR").pattern("QCQ")
                .define('Q', circuit(CircuitTier.TIERS.get(3), CircuitComponent.CPU))
                .define('C', ModItems.COPPER_WIRE.get())
                .define('R', quantum("superconducting_resonator"))
                .define('F', precision("superconducting_film"))
                .unlockedBy("has_quantum_circuit", has(circuit(CircuitTier.TIERS.get(3), CircuitComponent.CPU)))
                .save(consumer, UltraTech.id("quantum/quantum_readout_circuit"));
    }

    private static void standardMicrowaveQuantumProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        process(consumer, "standard_industry/fastener_blank", "cold_header")
                .input(ModItems.STEEL_ROD.get()).output(standard("fastener_blank"), 4).energy(100).time(180).save();
        process(consumer, "standard_industry/threaded_fastener", "threading_machine")
                .input(standard("fastener_blank"), 2).output(standard("threaded_fastener"), 2).energy(120).time(200).save();
        // Direct-cut fasteners keep field repairs possible when the header line is offline, but waste
        // more steel and take longer than the high-throughput blanking-plus-threading production route.
        process(consumer, "route_variants/standard/direct_cut_threaded_fastener", "threading_machine")
                .input(ModItems.STEEL_ROD.get(), 2).output(standard("threaded_fastener"), 2).energy(180).time(440).stage(8)
                .route("standard_parts_backbone").save();
        process(consumer, "standard_industry/gear_blank", "gear_hobbing_machine")
                .input(precision("precision_metal_blank")).output(standard("machined_gear_blank"), 2).energy(150).time(220).save();
        process(consumer, "standard_industry/precision_gear", "gear_grinding_machine")
                .input(standard("machined_gear_blank")).output(standard("precision_gear")).energy(200).time(260).save();
        // Near-net powder gears are a material-intensive recovery feed: they avoid hobbing but require
        // abrasive finishing, so the machined blank remains the efficient standardized route.
        process(consumer, "route_variants/standard/powder_gear_precision_finish", "gear_grinding_machine")
                .input(powder("powder_metallurgy_gear")).input(nano("nano_alumina_powder"))
                .output(standard("precision_gear")).energy(280).time(380).stage(8)
                .route("standard_parts_backbone").save();
        process(consumer, "standard_industry/ultra_precision_gear", "gear_grinding_machine")
                .input(standard("precision_gear")).input(nano("nano_alumina_powder"))
                .output(standard("ultra_precision_gear")).energy(200).time(300).save();
        process(consumer, "standard_industry/bearing_ring", "bearing_grinder")
                .input(standard("bearing_ring_blank")).output(standard("precision_bearing_ring")).energy(180).time(240).save();
        process(consumer, "standard_industry/bearing_assembly", "bearing_assembler")
                .input(standard("precision_bearing_ring")).input(standard("rolling_element_set"))
                .input(standard("bearing_cage")).output(standard("bearing_assembly")).energy(80).time(160).save();
        // The powder-metallurgy route is an expensive scale-up option that joins at the same assembly
        // station instead of creating a second, disconnected bearing system.
        process(consumer, "route_variants/standard/powder_bearing_assembly", "bearing_assembler")
                .input(powder("powder_metallurgy_bearing")).input(standard("bearing_cage"))
                .output(standard("bearing_assembly")).energy(180).time(240).stage(8)
                .route("standard_parts_backbone").save();
        process(consumer, "standard_industry/vulcanized_seal", "seal_vulcanizer")
                .input(standard("seal_blank")).input(rubber("industrial_rubber"))
                .output(standard("vulcanized_seal"), 2).energy(100).time(200).save();
        process(consumer, "standard_industry/shaft_blank", "precision_lathe")
                .input(ModItems.STEEL_ROD.get()).output(standard("shaft_blank")).energy(160).time(240).save();
        process(consumer, "standard_industry/precision_shaft", "precision_grinder")
                .input(standard("shaft_blank")).output(standard("precision_shaft")).energy(180).time(260).save();
        process(consumer, "standard_industry/high_precision_shaft", "precision_grinder")
                .input(standard("precision_shaft")).input(nano("nano_alumina_powder"))
                .output(standard("high_precision_shaft")).energy(180).time(280).save();
        // When the intermediate shaft buffer is lost, two rough blanks can be sacrificially finished
        // into one high-precision shaft. This is a recovery outlet, not a cheaper progression bypass.
        process(consumer, "route_variants/standard/direct_high_precision_shaft_recovery", "precision_grinder")
                .input(standard("shaft_blank"), 2).input(nano("nano_alumina_powder"))
                .output(standard("high_precision_shaft")).energy(300).time(440).stage(8)
                .route("standard_parts_backbone").save();
        process(consumer, "standard_industry/machine_housing", "precision_lathe")
                .input(standard("machine_housing_blank")).output(standard("machine_housing")).energy(160).time(220).save();
        process(consumer, "standard_industry/mix_cleaning_solution", "parts_washer")
                .input(oilPalm("soap_bar")).fluidInput("minecraft:water", 500)
                .fluidOutput("ultratech:parts_cleaning_solution", 500).energy(70).time(120).save();
        process(consumer, "standard_industry/clean_part", "parts_washer")
                .input(standard("machine_housing")).fluidInput("ultratech:parts_cleaning_solution", 250)
                .output(standard("clean_standard_part")).energy(70).time(160).save();
        process(consumer, "standard_industry/inspection", "standard_parts_inspection_station")
                .input(standard("clean_standard_part")).output(standard("certified_standard_part"))
                .output(standard("standard_parts_quality_report")).energy(60).time(140).save();
        process(consumer, "standard_industry/fastener_kit", "parts_packaging_machine")
                .input(standard("threaded_fastener"), 2).output(standard("fastener_kit")).energy(30).time(100).save();
        process(consumer, "standard_industry/transmission_kit", "parts_packaging_machine")
                .input(standard("precision_gear")).input(standard("bearing_assembly"))
                .output(standard("transmission_kit")).energy(30).time(100).save();
        process(consumer, "standard_industry/sealing_kit", "parts_packaging_machine")
                .input(standard("vulcanized_seal"), 2).output(standard("sealing_kit")).energy(30).time(100).save();
        process(consumer, "standard_industry/standard_parts_kit", "parts_packaging_machine")
                .input(standard("certified_standard_part")).input(standard("fastener_kit"))
                .input(standard("sealing_kit")).output(standard("standard_parts_kit")).energy(30).time(120).save();

        process(consumer, "microwave/magnetron_module", "magnetron")
                .input(ModItems.COPPER_WIRE.get(), 2).input(precision("laser_tube"))
                .output(microwave("magnetron_module")).energy(200).time(240).save();
        process(consumer, "microwave/klystron_module", "klystron")
                .input(microwave("magnetron_module")).input(precision("laser_tube"))
                .output(microwave("klystron_module")).energy(400).time(320).save();
        process(consumer, "microwave/twt_module", "traveling_wave_tube")
                .input(microwave("magnetron_module")).input(precision("packaged_chip"))
                .output(microwave("traveling_wave_tube_module")).energy(150).time(220).save();
        process(consumer, "microwave/waveguide", "waveguide_fabricator")
                .input(ModItems.COPPER_PLATE.get(), 2).output(microwave("waveguide_section"), 2).time(140).save();
        process(consumer, "microwave/coaxial_line", "microwave_coaxial_line_fabricator")
                .input(ModItems.COPPER_WIRE.get(), 2).input(rubber("industrial_rubber"))
                .output(microwave("microwave_coaxial_line"), 2).time(140).save();
        process(consumer, "microwave/sintered_component", "microwave_sintering_furnace")
                .input(nano("nano_pellet_target")).input(standard("machine_housing"))
                .output(microwave("microwave_sintered_component")).energy(500).time(360).save();
        process(consumer, "microwave/dried_material", "microwave_dryer")
                .input(sorghum("cellulose_slurry")).fluidInput("minecraft:water", 250)
                .output(microwave("dried_process_material")).energy(200).time(220).save();
        process(consumer, "microwave/plasma", "microwave_plasma_generator")
                .fluidInput("ultratech:compressed_air", 500).fluidOutput("ultratech:microwave_plasma", 400)
                .energy(300).time(280).save();
        process(consumer, "microwave/plasma_treated_part", "microwave_plasma_generator")
                .input(standard("certified_standard_part")).fluidInput("ultratech:microwave_plasma", 250)
                .output(microwave("microwave_plasma_treated_part")).energy(300).time(280).save();
        process(consumer, "microwave/extraction", "microwave_assisted_extractor")
                .input(eucalyptus("eucalyptus_branch_leaf")).fluidInput("ultratech:ethanol", 250)
                .output(microwave("microwave_extract_concentrate"))
                .fluidOutput("ultratech:microwave_extraction_liquor", 300).energy(180).time(240).save();
        process(consumer, "microwave/radar_data", "microwave_radar_station")
                .input(microwave("waveguide_section")).output(microwave("microwave_radar_data"))
                .energy(300).time(300).save();
        process(consumer, "microwave/communication_link", "microwave_communication_station")
                .input(microwave("microwave_coaxial_line")).input(optics("optical_cable"))
                .output(microwave("microwave_communication_link")).energy(150).time(220).save();

        process(consumer, "quantum/quantum_well_wafer", "quantum_mbe_system")
                .input(precision("mbe_source_material")).input(precision("epitaxy_substrate"))
                .fluidInput("ultratech:liquid_argon", 250).output(quantum("quantum_well_wafer"))
                .energy(500).time(420).save();
        process(consumer, "quantum/two_dimensional_film", "quantum_two_dimensional_cvd_furnace")
                .input(precision("two_dimensional_precursor")).fluidInput("ultratech:nano_carbon_feedstock", 250)
                .output(quantum("two_dimensional_material_film")).energy(400).time(360).save();
        process(consumer, "quantum/nanopatterned_substrate", "quantum_electron_beam_lithography_system")
                .input(precision("ultra_flat_wafer")).input(precision("electron_resist"))
                .output(quantum("quantum_nanopatterned_substrate")).energy(600).time(420).save();
        process(consumer, "quantum/quantum_dot_colloid", "quantum_dot_self_assembly_reactor")
                .input(precision("quantum_dot_precursor")).fluidInput("ultratech:quantum_dot_solvent", 250)
                .output(quantum("quantum_dot_colloid_capsule")).fluidOutput("ultratech:quantum_dot_colloid", 400)
                .energy(300).time(300).save();
        process(consumer, "quantum/josephson_junction", "josephson_junction_fabrication_system")
                .input(precision("superconducting_film")).input(nano("nano_alumina_powder"))
                .output(quantum("josephson_junction")).energy(450).time(360).save();
        process(consumer, "quantum/topological_crystal", "topological_quantum_material_synthesis_furnace")
                .input(precision("topological_target")).input(precision("topological_quantum_material"))
                .output(quantum("topological_quantum_crystal")).energy(500).time(380).save();
        process(consumer, "quantum/quantum_dot_laser", "quantum_dot_laser_packager")
                .input(quantum("quantum_dot_colloid_capsule")).input(quantum("optical_microcavity"))
                .output(quantum("quantum_dot_laser")).energy(350).time(320).save();
        process(consumer, "quantum/qubit_chip", "superconducting_qubit_fabrication_station")
                .input(quantum("josephson_junction")).input(quantum("superconducting_resonator"))
                .output(quantum("superconducting_qubit_chip")).energy(600).time(420).save();
        process(consumer, "quantum/sensor", "quantum_sensor_packager")
                .input(quantum("topological_quantum_crystal")).input(quantum("quantum_readout_circuit"))
                .output(quantum("quantum_sensor")).energy(350).time(320).save();
        process(consumer, "quantum/communication_module", "quantum_communication_module_assembler")
                .input(quantum("quantum_dot_laser")).input(optics("optical_cable"))
                .input(quantum("single_photon_detector")).output(quantum("quantum_communication_module"))
                .energy(400).time(340).save();
        process(consumer, "quantum/memory_unit", "quantum_memory_fabrication_system")
                .input(quantum("quantum_well_wafer")).input(quantum("optical_microcavity"))
                .output(quantum("quantum_memory_unit")).energy(450).time(360).save();
        process(consumer, "quantum/processor_module", "quantum_processor_assembly_table")
                .input(quantum("superconducting_qubit_chip")).input(quantum("quantum_memory_unit"))
                .input(quantum("quantum_readout_circuit")).output(quantum("quantum_processor_module"))
                .energy(800).time(480).save();
    }

    private static void fluidDynamicsRecipes(Consumer<FinishedRecipe> consumer) {
        for (HydraulicPipeSpec pipe : HydraulicPipeSpec.SPECS) {
            ItemLike material = hydraulicPipeMaterial(pipe);
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.HYDRAULIC_PIPE_BLOCKS.get(pipe.id()).get(), 8)
                    .pattern("P P").pattern("P P").pattern(" P ")
                    .define('P', material)
                    .unlockedBy("has_hydraulic_material_" + pipe.id(), has(material))
                    .save(consumer, UltraTech.id("hydraulics/pipes/" + pipe.id()));
        }
        for (HydraulicDeviceSpec device : HydraulicDeviceSpec.SPECS) {
            ItemLike plate = hydraulicPlate(device.stage());
            ItemLike gear = hydraulicGear(device.stage());
            ItemLike circuit = hydraulicCircuit(device.stage());
            ItemLike pipe = hydraulicPipeIngredient(device.stage());
            ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE,
                            ModBlocks.HYDRAULIC_DEVICE_BLOCKS.get(device.id()).get())
                    .pattern("PWP").pattern("GCG").pattern("PVP")
                    .define('P', plate)
                    .define('W', ModItems.COPPER_WIRE.get())
                    .define('G', gear)
                    .define('C', circuit)
                    .define('V', pipe)
                    .unlockedBy("has_hydraulic_circuit_" + device.id(), has(circuit));
            builder.save(consumer, UltraTech.id("hydraulics/devices/" + device.id()));
        }
        for (HydraulicFitting fitting : HydraulicFitting.FITTINGS) {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModItems.HYDRAULIC_FITTING_ITEMS.get(fitting.id()).get())
                    .requires(ModItems.COPPER_PLATE.get())
                    .requires(fitting.id().contains("filter") ? nano("nano_alumina_powder") : ModItems.COPPER_WIRE.get())
                    .unlockedBy("has_copper_plate", has(ModItems.COPPER_PLATE.get()))
                    .save(consumer, UltraTech.id("hydraulics/fittings/" + fitting.id()));
        }
    }

    private static ItemLike hydraulicPipeMaterial(HydraulicPipeSpec pipe) {
        if (pipe.id().startsWith("copper")) return ModItems.COPPER_PLATE.get();
        if (pipe.id().startsWith("titanium")) return materialComponent("titanium", AlloyComponent.PLATE);
        if (pipe.id().startsWith("pvc")) return petroleum("pvc_pellet_petro");
        if (pipe.id().startsWith("polyethylene")) return petroleum("polyethylene_pellet_petro");
        if (pipe.id().startsWith("rubber")) return ModItems.RUBBER_TREE_ITEMS.get("rubber_seal").get();
        return ModItems.STEEL_PLATE.get();
    }

    private static ItemLike hydraulicPlate(int stage) {
        if (stage >= 18) return materialComponent("titanium", AlloyComponent.PLATE);
        if (stage >= 15) return ModItems.STEEL_PLATE.get();
        return ModItems.IRON_PLATE.get();
    }

    private static ItemLike hydraulicGear(int stage) {
        if (stage >= 18) return materialComponent("titanium", AlloyComponent.GEAR);
        if (stage >= 15) return ModItems.ADVANCED_GEAR.get();
        return ModItems.BASIC_GEAR.get();
    }

    private static ItemLike hydraulicCircuit(int stage) {
        return stage >= 18 ? circuit(CircuitTier.TIERS.get(2), CircuitComponent.CPU) : ModItems.ADVANCED_CIRCUIT.get();
    }

    private static ItemLike hydraulicPipeIngredient(int stage) {
        if (stage >= 18) return ModBlocks.HYDRAULIC_PIPE_BLOCKS.get("titanium_standard_pipe").get();
        if (stage >= 15) return ModBlocks.HYDRAULIC_PIPE_BLOCKS.get("steel_standard_pipe").get();
        return ModBlocks.HYDRAULIC_PIPE_BLOCKS.get("copper_standard_pipe").get();
    }

    private static void cryogenicStorageRecipe(Consumer<FinishedRecipe> consumer, String fluid) {
        String tankId = fluid + "_tank";
        process(consumer, "cryogenic/storage/" + fluid, "cryogenic_storage_tank")
                .input(cryogenic(tankId)).fluidInput("ultratech:" + fluid, 1000)
                .output(cryogenic(tankId)).fluidOutput("ultratech:" + fluid, 1000)
                .energy(12).time(40).save();
    }

    private static void platingRecipe(Consumer<FinishedRecipe> consumer, String id, String electrolyte, String result) {
        process(consumer, "electrochemistry/plating/" + id, "electroplating_tank")
                .input(precision("precision_metal_blank"))
                .fluidInput("ultratech:" + electrolyte, 250)
                .output(electrochemistry(result))
                .energy(100).time(180).save();
    }

    private static void anodizingRecipe(Consumer<FinishedRecipe> consumer, String id, @Nullable ItemLike dye, String result) {
        IndustrialProcessBuilder builder = process(consumer, "electrochemistry/anodizing/" + id, "anodizing_tank")
                .input(aluminum("aluminum_profile"))
                .fluidInput("ultratech:anodizing_electrolyte", 250)
                .output(electrochemistry(result))
                .energy(80).time(160);
        if (dye != null) {
            builder.input(dye);
        }
        builder.save();
    }

    private static void platingInspectionRecipe(Consumer<FinishedRecipe> consumer, String platedComponent) {
        process(consumer, "electrochemistry/inspection/" + platedComponent, "plating_thickness_tester")
                .input(electrochemistry(platedComponent))
                .output(electrochemistry("plating_quality_report"))
                .energy(40).time(100).save();
    }

    private static ItemLike item(String id) {
        return ModItems.PRIMITIVE_INDUSTRY_ITEMS.get(id).get();
    }

    private static ItemLike sorghum(String id) {
        return ModItems.SORGHUM_BIOPLASTIC_ITEMS.get(id).get();
    }

    private static ItemLike rubber(String id) {
        return ModItems.RUBBER_TREE_ITEMS.get(id).get();
    }

    private static ItemLike oilPalm(String id) {
        return ModItems.OIL_PALM_ITEMS.get(id).get();
    }

    private static ItemLike electrochemistry(String id) {
        return ModItems.ELECTROCHEMISTRY_ITEMS.get(id).get();
    }

    private static ItemLike nano(String id) {
        return ModItems.NANOMATERIALS_ITEMS.get(id).get();
    }

    private static ItemLike cryogenic(String id) {
        return ModItems.CRYOGENIC_ENGINEERING_ITEMS.get(id).get();
    }

    private static ItemLike optics(String id) {
        return ModItems.OPTICS_ITEMS.get(id).get();
    }

    private static ItemLike standard(String id) {
        return ModItems.STANDARD_INDUSTRY_ITEMS.get(id).get();
    }

    private static ItemLike microwave(String id) {
        return ModItems.MICROWAVE_ITEMS.get(id).get();
    }

    private static ItemLike quantum(String id) {
        return ModItems.QUANTUM_INDUSTRY_ITEMS.get(id).get();
    }

    private static ItemLike pine(String id) {
        return ModItems.PINE_TREE_ITEMS.get(id).get();
    }

    private static ItemLike eucalyptus(String id) {
        return ModItems.EUCALYPTUS_TREE_ITEMS.get(id).get();
    }

    private static ItemLike eucommia(String id) {
        return ModItems.EUCOMMIA_TREE_ITEMS.get(id).get();
    }

    private static ItemLike lacquer(String id) {
        return ModItems.LACQUER_TREE_ITEMS.get(id).get();
    }

    private static ItemLike castor(String id) {
        return ModItems.CASTOR_ITEMS.get(id).get();
    }

    private static ItemLike sisal(String id) {
        return ModItems.SISAL_ITEMS.get(id).get();
    }

    private static ItemLike jojoba(String id) {
        return ModItems.JOJOBA_ITEMS.get(id).get();
    }

    private static ItemLike iron(String id) {
        return ModItems.IRON_METALLURGY_ITEMS.get(id).get();
    }

    private static ItemLike copper(String id) {
        return ModItems.COPPER_METALLURGY_ITEMS.get(id).get();
    }

    private static ItemLike aluminum(String id) {
        return ModItems.ALUMINUM_METALLURGY_ITEMS.get(id).get();
    }

    private static ItemLike chlorAlkali(String id) {
        return ModItems.CHLOR_ALKALI_ITEMS.get(id).get();
    }

    private static ItemLike silicon(String id) {
        return ModItems.SILICON_INDUSTRY_ITEMS.get(id).get();
    }

    private static ItemLike precious(String id) {
        return ModItems.PRECIOUS_METAL_ITEMS.get(id).get();
    }

    private static ItemLike nonferrous(String id) {
        return ModItems.NONFERROUS_METALLURGY_ITEMS.get(id).get();
    }

    private static ItemLike refractory(String id) {
        return ModItems.REFRACTORY_METALLURGY_ITEMS.get(id).get();
    }

    private static ItemLike rareEarth(String id) {
        return ModItems.RARE_EARTH_METALLURGY_ITEMS.get(id).get();
    }

    private static ItemLike dispersed(String id) {
        return ModItems.DISPERSED_METAL_RECOVERY_ITEMS.get(id).get();
    }

    private static ItemLike nonmetallic(String id) {
        return ModItems.NONMETALLIC_MINERALS_ITEMS.get(id).get();
    }

    private static ItemLike petroleum(String id) {
        return ModItems.PETROLEUM_ITEMS.get(id).get();
    }

    private static ItemLike precision(String id) {
        return ModItems.PRECISION_MANUFACTURING_ITEMS.get(id).get();
    }

    private static ItemLike chemical(String id, ChemicalForm form) {
        return ModItems.CHEMICAL_INTERMEDIATE_ITEMS.get(id).get(form).get();
    }

    private static void midgameIndustryProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        nuclearFuelCycleRecipes(consumer);
        ceramicIndustryRecipes(consumer);
        textileCompositeRecipes(consumer);
        surfaceEngineeringRecipes(consumer);
        powderMetallurgyRecipes(consumer);
        paperPackagingRecipes(consumer);
        independentSiliconRecipes(consumer);
        biochemicalRecipes(consumer);
        refrigerationRecipes(consumer);
        industrialGasRecipes(consumer);
        fusionFuelRecipes(consumer);
        helium3ExtractionRecipes(consumer);
        superalloyRecipes(consumer);
    }

    private static void infrastructureBootstrapRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("water_coagulant"), 4)
                .requires(Items.CLAY_BALL).requires(Items.IRON_INGOT)
                .unlockedBy("has_clay", has(Items.CLAY_BALL))
                .save(consumer, UltraTech.id("industrial_water_treatment/water_coagulant"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("water_flocculant"), 2)
                .requires(Items.SLIME_BALL).requires(Items.REDSTONE)
                .unlockedBy("has_slime_ball", has(Items.SLIME_BALL))
                .save(consumer, UltraTech.id("industrial_water_treatment/water_flocculant"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("ion_exchange_resin"), 2)
                .requires(sorghum("bioplastic_pellet")).requires(Items.QUARTZ)
                .unlockedBy("has_bioplastic_pellet", has(sorghum("bioplastic_pellet")))
                .save(consumer, UltraTech.id("industrial_water_treatment/ion_exchange_resin"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("activated_carbon_filter_media"), 2)
                .requires(sorghum("activated_carbon")).requires(Items.IRON_NUGGET)
                .unlockedBy("has_activated_carbon", has(sorghum("activated_carbon")))
                .save(consumer, UltraTech.id("industrial_water_treatment/activated_carbon_filter_media"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, water("reverse_osmosis_membrane_element"))
                .pattern("QFQ").pattern("ICI").pattern("QFQ")
                .define('Q', Items.QUARTZ).define('F', sisal("filter_paper"))
                .define('I', ModItems.IRON_PLATE.get()).define('C', ModItems.ADVANCED_CIRCUIT.get())
                .unlockedBy("has_advanced_circuit", has(ModItems.ADVANCED_CIRCUIT.get()))
                .save(consumer, UltraTech.id("industrial_water_treatment/reverse_osmosis_membrane_element"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, water("edi_membrane_stack"))
                .pattern("RMR").pattern("ICI").pattern("RMR")
                .define('R', water("ion_exchange_resin")).define('M', water("reverse_osmosis_membrane_element"))
                .define('I', ModItems.IRON_PLATE.get()).define('C', ModItems.ADVANCED_CIRCUIT.get())
                .unlockedBy("has_ro_membrane", has(water("reverse_osmosis_membrane_element")))
                .save(consumer, UltraTech.id("industrial_water_treatment/edi_membrane_stack"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, water("ultrafiltration_membrane_module"))
                .pattern("FFF").pattern("ICI").pattern("FFF")
                .define('F', sisal("filter_paper")).define('I', ModItems.IRON_PLATE.get())
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .unlockedBy("has_filter_paper", has(sisal("filter_paper")))
                .save(consumer, UltraTech.id("industrial_water_treatment/ultrafiltration_membrane_module"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("ph_adjustment_agent"), 2)
                .requires(Items.CLAY_BALL).requires(Items.REDSTONE)
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(consumer, UltraTech.id("industrial_water_treatment/ph_adjustment_agent"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("biological_nutrient_salt"), 4)
                .requires(Items.BONE_MEAL).requires(Items.KELP)
                .unlockedBy("has_bone_meal", has(Items.BONE_MEAL))
                .save(consumer, UltraTech.id("industrial_water_treatment/biological_nutrient_salt"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("antifoaming_agent"), 2)
                .requires(Items.SLIME_BALL).requires(Items.HONEY_BOTTLE)
                .unlockedBy("has_honey", has(Items.HONEY_BOTTLE))
                .save(consumer, UltraTech.id("industrial_water_treatment/antifoaming_agent"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("scale_inhibitor"), 2)
                .requires(Items.QUARTZ).requires(Items.REDSTONE)
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(consumer, UltraTech.id("industrial_water_treatment/scale_inhibitor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("water_biocide"), 2)
                .requires(Items.SPIDER_EYE).requires(Items.GUNPOWDER)
                .unlockedBy("has_spider_eye", has(Items.SPIDER_EYE))
                .save(consumer, UltraTech.id("industrial_water_treatment/water_biocide"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, water("regeneration_brine"), 4)
                .requires(chlorAlkali("rock_salt_chunk")).requires(Items.WATER_BUCKET)
                .unlockedBy("has_rock_salt", has(chlorAlkali("rock_salt_chunk")))
                .save(consumer, UltraTech.id("industrial_water_treatment/regeneration_brine"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("alumina_carrier_powder"), 2)
                .requires(Items.CLAY_BALL).requires(Items.QUARTZ)
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(consumer, UltraTech.id("industrial_catalysis/alumina_carrier_powder"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("silica_carrier_powder"), 2)
                .requires(Items.QUARTZ).requires(Items.SAND)
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(consumer, UltraTech.id("industrial_catalysis/silica_carrier_powder"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("molecular_sieve_carrier_powder"), 2)
                .requires(catalyst("silica_carrier_powder")).requires(water("water_coagulant"))
                .unlockedBy("has_silica_carrier_powder", has(catalyst("silica_carrier_powder")))
                .save(consumer, UltraTech.id("industrial_catalysis/molecular_sieve_carrier_powder"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, catalyst("honeycomb_ceramic_carrier"), 2)
                .pattern("CCC").pattern("C C").pattern("CCC")
                .define('C', catalyst("alumina_carrier_powder"))
                .unlockedBy("has_alumina_carrier", has(catalyst("alumina_carrier_powder")))
                .save(consumer, UltraTech.id("industrial_catalysis/honeycomb_ceramic_carrier"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("catalyst_coating_slurry"), 2)
                .requires(catalyst("silica_carrier_powder")).requires(water("water_flocculant"))
                .unlockedBy("has_silica_carrier_powder", has(catalyst("silica_carrier_powder")))
                .save(consumer, UltraTech.id("industrial_catalysis/catalyst_coating_slurry"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("titanium_dioxide_precursor"), 2)
                .requires(Items.QUARTZ).requires(ModItems.NICKEL_DUST.get())
                .unlockedBy("has_nickel_dust", has(ModItems.NICKEL_DUST.get()))
                .save(consumer, UltraTech.id("industrial_catalysis/titanium_dioxide_precursor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("catalyst_dopant"), 2)
                .requires(Items.LAPIS_LAZULI).requires(Items.REDSTONE)
                .unlockedBy("has_lapis", has(Items.LAPIS_LAZULI))
                .save(consumer, UltraTech.id("industrial_catalysis/catalyst_dopant"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("catalyst_regenerator"))
                .requires(Items.BLAZE_POWDER).requires(Items.IRON_INGOT)
                .unlockedBy("has_blaze_powder", has(Items.BLAZE_POWDER))
                .save(consumer, UltraTech.id("industrial_catalysis/catalyst_regenerator"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, catalyst("catalyst_protector"))
                .requires(Items.HONEY_BOTTLE).requires(Items.REDSTONE)
                .unlockedBy("has_honey", has(Items.HONEY_BOTTLE))
                .save(consumer, UltraTech.id("industrial_catalysis/catalyst_protector"));
    }

    private static void materialProcessingBootstrapRecipes(Consumer<FinishedRecipe> consumer) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, plastic("color_masterbatch"), 4)
                .requires(Items.RED_DYE).requires(routeMaterialTag("polymer_feed"))
                .unlockedBy("has_polyethylene_pellet", has(petroleum("polyethylene_pellet_petro")))
                .save(consumer, UltraTech.id("plastic_processing/color_masterbatch"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, plastic("impact_modifier"), 2)
                .requires(Items.SLIME_BALL).requires(sorghum("bioplastic_pellet"))
                .unlockedBy("has_slime_ball", has(Items.SLIME_BALL))
                .save(consumer, UltraTech.id("plastic_processing/impact_modifier"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, plastic("reinforcement_additive"), 2)
                .requires(Items.QUARTZ).requires(Items.IRON_NUGGET)
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(consumer, UltraTech.id("plastic_processing/reinforcement_additive"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, plastic("flame_retardant_additive"), 2)
                .requires(Items.BLAZE_POWDER).requires(Items.REDSTONE)
                .unlockedBy("has_blaze_powder", has(Items.BLAZE_POWDER))
                .save(consumer, UltraTech.id("plastic_processing/flame_retardant_additive"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, plastic("anti_aging_additive"), 2)
                .requires(Items.HONEY_BOTTLE).requires(Items.COAL)
                .unlockedBy("has_honey", has(Items.HONEY_BOTTLE))
                .save(consumer, UltraTech.id("plastic_processing/anti_aging_additive"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, plastic("foaming_agent"), 2)
                .requires(Items.SUGAR).requires(Items.BONE_MEAL)
                .unlockedBy("has_sugar", has(Items.SUGAR))
                .save(consumer, UltraTech.id("plastic_processing/foaming_agent"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("carbon_black_n330"), 4)
                .requires(Items.COAL).requires(Items.FLINT)
                .unlockedBy("has_coal", has(Items.COAL))
                .save(consumer, UltraTech.id("rubber_processing/carbon_black_n330"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("carbon_black_n660"), 4)
                .requires(Items.CHARCOAL).requires(Items.FLINT)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL))
                .save(consumer, UltraTech.id("rubber_processing/carbon_black_n660"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_process_oil"), 2)
                .requires(Items.HONEY_BOTTLE).requires(Items.COAL)
                .unlockedBy("has_honey", has(Items.HONEY_BOTTLE))
                .save(consumer, UltraTech.id("rubber_processing/rubber_process_oil"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("vulcanizing_sulfur"), 4)
                .requires(chemical("sulfur", ChemicalForm.POWDER))
                .unlockedBy("has_sulfur", has(chemical("sulfur", ChemicalForm.POWDER)))
                .save(consumer, UltraTech.id("rubber_processing/vulcanizing_sulfur"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_accelerator_mbt"), 2)
                .requires(Items.REDSTONE).requires(Items.GLOWSTONE_DUST)
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(consumer, UltraTech.id("rubber_processing/rubber_accelerator_mbt"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_accelerator_cz"), 2)
                .requires(rubberProcessing("rubber_accelerator_mbt")).requires(Items.SUGAR)
                .unlockedBy("has_mbt", has(rubberProcessing("rubber_accelerator_mbt")))
                .save(consumer, UltraTech.id("rubber_processing/rubber_accelerator_cz"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_accelerator_tmtd"), 2)
                .requires(rubberProcessing("rubber_accelerator_mbt")).requires(Items.GUNPOWDER)
                .unlockedBy("has_mbt", has(rubberProcessing("rubber_accelerator_mbt")))
                .save(consumer, UltraTech.id("rubber_processing/rubber_accelerator_tmtd"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_antioxidant_rd"), 2)
                .requires(Items.COAL).requires(Items.REDSTONE)
                .unlockedBy("has_coal", has(Items.COAL))
                .save(consumer, UltraTech.id("rubber_processing/rubber_antioxidant_rd"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_antioxidant_4010na"), 2)
                .requires(rubberProcessing("rubber_antioxidant_rd")).requires(Items.LAPIS_LAZULI)
                .unlockedBy("has_antioxidant_rd", has(rubberProcessing("rubber_antioxidant_rd")))
                .save(consumer, UltraTech.id("rubber_processing/rubber_antioxidant_4010na"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_zinc_oxide"), 2)
                .requires(Items.WHITE_DYE).requires(nonferrous("zinc_oxide"))
                .unlockedBy("has_white_dye", has(Items.WHITE_DYE))
                .save(consumer, UltraTech.id("rubber_processing/rubber_zinc_oxide"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rubberProcessing("rubber_stearic_acid"), 2)
                .requires(Items.BEEF).requires(Items.SUGAR)
                .unlockedBy("has_beef", has(Items.BEEF))
                .save(consumer, UltraTech.id("rubber_processing/rubber_stearic_acid"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pneumatic("air_filter_element"), 2)
                .requires(sisal("filter_paper")).requires(Items.IRON_NUGGET)
                .unlockedBy("has_filter_paper", has(sisal("filter_paper")))
                .save(consumer, UltraTech.id("compressed_air_system/air_filter_element"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pneumatic("desiccant_pellet"), 4)
                .requires(Items.QUARTZ).requires(Items.CLAY_BALL)
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(consumer, UltraTech.id("compressed_air_system/desiccant_pellet"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pneumatic("pneumatic_lubricant"), 2)
                .requires(Items.HONEY_BOTTLE).requires(Items.SLIME_BALL)
                .unlockedBy("has_slime_ball", has(Items.SLIME_BALL))
                .save(consumer, UltraTech.id("compressed_air_system/pneumatic_lubricant"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, pneumatic("compressed_air_joint"), 2)
                .pattern(" I ").pattern("ICI").pattern(" I ")
                .define('I', Items.IRON_INGOT).define('C', ModItems.COPPER_WIRE.get())
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(consumer, UltraTech.id("compressed_air_system/compressed_air_joint"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pneumatic("pneumatic_quick_connector"), 2)
                .requires(pneumatic("compressed_air_joint")).requires(ModItems.RUBBER_TREE_ITEMS.get("rubber_seal").get())
                .unlockedBy("has_compressed_air_joint", has(pneumatic("compressed_air_joint")))
                .save(consumer, UltraTech.id("compressed_air_system/pneumatic_quick_connector"));

        for (PneumaticPipeSpec pipe : PneumaticPipeSpec.SPECS) {
            ItemLike material = pipe.id().contains("copper") ? ModItems.COPPER_PLATE.get()
                    : pipe.id().contains("aluminum") ? ModItems.getIngotItemLike("aluminum")
                    : pipe.id().contains("plastic") ? petroleum("polyethylene_pellet_petro")
                    : pipe.id().contains("stainless") ? ModItems.STEEL_PLATE.get()
                    : ModItems.STEEL_PLATE.get();
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.PNEUMATIC_PIPE_BLOCKS.get(pipe.id()).get(), 6)
                    .pattern("M M").pattern("MJM").pattern("M M")
                    .define('M', material).define('J', pneumatic("compressed_air_joint"))
                    .unlockedBy("has_compressed_air_joint", has(pneumatic("compressed_air_joint")))
                    .save(consumer, UltraTech.id("compressed_air_system/" + pipe.id()));
        }
    }

    private static void infrastructureIndustryProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        waterTreatmentRecipes(consumer);
        catalystIndustryRecipes(consumer);
    }

    private static void materialProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        plasticProcessingRecipes(consumer);
        rubberProcessingRecipes(consumer);
        polymerServiceVariants(consumer);
        compressedAirRecipes(consumer);
    }

    private static void plasticProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "plastic_dryer").input(routeMaterialTag("polymer_feed"))
                .output(plastic("dry_plastic_pellet"), 2).save();
        midgame(consumer, "plastic_color_mixer").input(plastic("dry_plastic_pellet"))
                .input(plastic("color_masterbatch")).output(plastic("colored_plastic_pellet"), 2).save();
        midgame(consumer, "plastic_compounding_pelletizer").input(plastic("dry_plastic_pellet"))
                .input(plastic("impact_modifier")).input(plastic("reinforcement_additive"))
                .output(plastic("modified_plastic_pellet"), 2).save();
        midgame(consumer, "single_screw_extruder").input(plastic("dry_plastic_pellet"), 2)
                .output(plastic("plastic_profile")).output(plastic("plastic_rod_stock")).save();
        midgame(consumer, "twin_screw_extruder").input(plastic("modified_plastic_pellet"), 2)
                .input(plastic("flame_retardant_additive")).output(plastic("plastic_profile"), 2).save();
        midgame(consumer, "injection_molding_machine").input(plastic("colored_plastic_pellet"), 2)
                .output(plastic("injection_molded_part")).output(plastic("plastic_scrap")).save();
        midgame(consumer, "blow_molding_machine").input(plastic("plastic_parison"))
                .fluidInput("ultratech:pneumatic_service_air", 100).output(plastic("blow_molded_part")).save();
        midgame(consumer, "thermoforming_machine").input(plastic("plastic_sheet"))
                .fluidInput("ultratech:pneumatic_clean_air", 100).output(plastic("thermoformed_part")).save();
        midgame(consumer, "plastic_recycling_pelletizer").input(plastic("plastic_scrap"), 2)
                .output(plastic("recycled_plastic_pellet"), 2).save();
        midgame(consumer, "plastic_welding_machine").input(plastic("injection_molded_part"), 2)
                .output(plastic("plastic_welded_assembly")).save();
        midgame(consumer, "plastic_trimming_machine").input(plastic("injection_molded_part"))
                .output(plastic("trimmed_plastic_part")).output(plastic("plastic_scrap")).save();
        midgame(consumer, "plastic_foaming_machine").input(plastic("dry_plastic_pellet"))
                .input(plastic("foaming_agent")).output(plastic("foam_plastic_part"), 2)
                .output(plastic("foam_plastic_board")).save();
        midgame(consumer, "cast_film_machine").input(plastic("dry_plastic_pellet"), 2)
                .output(plastic("plastic_sheet")).output(plastic("plastic_film"), 2).save();
        midgame(consumer, "plastic_pipe_extrusion_line").input(plastic("modified_plastic_pellet"), 2)
                .output(plastic("plastic_pipe_stock")).output(plastic("plastic_pipe"), 2).save();
    }

    private static void rubberProcessingRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "rubber_masticator").input(rubber("industrial_rubber"))
                .output(rubberProcessing("masticated_rubber")).save();
        midgame(consumer, "rubber_internal_mixer").input(rubberProcessing("masticated_rubber"))
                .input(rubberProcessing("carbon_black_n330")).input(rubberProcessing("rubber_process_oil"))
                .output(rubberProcessing("compounded_rubber"), 2).save();
        midgame(consumer, "rubber_final_mill").input(rubberProcessing("compounded_rubber"))
                .input(rubberProcessing("vulcanizing_sulfur")).input(rubberProcessing("rubber_accelerator_cz"))
                .output(rubberProcessing("final_mix_rubber"), 2).save();
        midgame(consumer, "rubber_calender").input(rubberProcessing("final_mix_rubber"), 2)
                .output(rubberProcessing("rubber_sheet"), 2).output(rubberProcessing("rubberized_cord_fabric")).save();
        midgame(consumer, "rubber_profile_extruder").input(rubberProcessing("final_mix_rubber"), 2)
                .output(rubberProcessing("rubber_profile")).output(rubberProcessing("rubber_precured_blank")).save();
        midgame(consumer, "plate_vulcanizer").input(rubberProcessing("rubber_precured_blank"))
                .output(rubberProcessing("vulcanized_rubber_seal"), 2).output(rubberProcessing("vulcanized_rubber_sheet")).save();
        midgame(consumer, "tire_vulcanizer").input(rubber("rubber_tire_blank"))
                .output(rubberProcessing("passenger_tire")).output(rubberProcessing("truck_tire")).output(rubberProcessing("offroad_tire")).save();
        midgame(consumer, "rubber_injection_vulcanizer").input(rubberProcessing("final_mix_rubber"))
                .output(rubberProcessing("precision_rubber_part"), 2).save();
        midgame(consumer, "rubber_cutting_machine").input(rubberProcessing("rubber_sheet"))
                .output(rubberProcessing("rubber_precured_blank"), 2).output(rubberProcessing("rubber_test_coupon")).save();
        midgame(consumer, "rubber_abrasion_tester").input(rubberProcessing("rubber_test_coupon"))
                .output(rubberProcessing("rubber_wear_report")).save();
        midgame(consumer, "rubber_hose_crimper").input(rubberProcessing("rubber_profile"))
                .input(ModItems.STEEL_PLATE.get()).output(rubberProcessing("hydraulic_hose_assembly"))
                .output(rubberProcessing("pneumatic_hose_assembly")).output(rubberProcessing("water_hose_assembly")).save();
        midgame(consumer, "rubber_reclaiming_machine").input(rubberProcessing("waste_rubber"), 2)
                .output(rubberProcessing("reclaimed_rubber"), 2).save();
    }

    private static void compressedAirRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "pneumatic_primary_air_filter").input(pneumatic("air_filter_element"))
                .fluidOutput("ultratech:pneumatic_filtered_air", 250).save();
        midgame(consumer, "screw_air_compressor").fluidInput("ultratech:pneumatic_filtered_air", 250)
                .fluidOutput("ultratech:compressed_air", 250).save();
        midgame(consumer, "piston_air_compressor").fluidInput("ultratech:pneumatic_filtered_air", 200)
                .fluidOutput("ultratech:compressed_air", 200).save();
        midgame(consumer, "centrifugal_air_compressor").fluidInput("ultratech:pneumatic_filtered_air", 500)
                .fluidOutput("ultratech:pneumatic_hot_compressed_air", 500).save();
        midgame(consumer, "compressed_air_aftercooler").fluidInput("ultratech:pneumatic_hot_compressed_air", 250)
                .fluidOutput("ultratech:pneumatic_cooled_air", 250).save();
        midgame(consumer, "compressed_air_water_separator").fluidInput("ultratech:pneumatic_cooled_air", 250)
                .fluidOutput("ultratech:pneumatic_dewatered_air", 220).fluidOutput("ultratech:pneumatic_condensate", 30).save();
        midgame(consumer, "refrigerated_air_dryer").fluidInput("ultratech:pneumatic_dewatered_air", 250)
                .fluidOutput("ultratech:pneumatic_refrigerated_dry_air", 240).save();
        midgame(consumer, "desiccant_air_dryer").input(pneumatic("desiccant_pellet"))
                .fluidInput("ultratech:pneumatic_refrigerated_dry_air", 250)
                .fluidOutput("ultratech:pneumatic_adsorption_dry_air", 230).save();
        midgame(consumer, "pneumatic_precision_filter").input(pneumatic("air_filter_element"))
                .fluidInput("ultratech:pneumatic_adsorption_dry_air", 250)
                .fluidOutput("ultratech:pneumatic_clean_air", 240).save();
        midgame(consumer, "pneumatic_air_receiver").fluidInput("ultratech:pneumatic_clean_air", 250)
                .fluidOutput("ultratech:pneumatic_clean_air", 250).save();
        midgame(consumer, "compressed_air_distributor").fluidInput("ultratech:pneumatic_clean_air", 250)
                .fluidOutput("ultratech:pneumatic_clean_air", 250).save();
        midgame(consumer, "pneumatic_service_unit").input(pneumatic("pneumatic_lubricant"))
                .fluidInput("ultratech:pneumatic_clean_air", 250).fluidOutput("ultratech:pneumatic_service_air", 250).save();
        midgame(consumer, "compressed_air_flow_meter").fluidInput("ultratech:pneumatic_service_air", 250)
                .fluidOutput("ultratech:pneumatic_service_air", 250).save();
        midgame(consumer, "compressed_air_dewpoint_meter").fluidInput("ultratech:pneumatic_clean_air", 250)
                .fluidOutput("ultratech:pneumatic_clean_air", 250).save();
    }

    private static void waterTreatmentRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "industrial_water_intake_station").fluidInput("minecraft:water", 250)
                .fluidOutput("ultratech:lifted_water", 250).save();
        midgameVariant(consumer, "industrial_water_intake_station", "groundwater").fluidInput("ultratech:groundwater", 250)
                .fluidOutput("ultratech:lifted_water", 250).save();
        midgame(consumer, "water_coagulation_reactor").input(water("water_coagulant"))
                .fluidInput("ultratech:lifted_water", 250).fluidOutput("ultratech:coagulated_water", 250).save();
        midgame(consumer, "water_sedimentation_basin").fluidInput("ultratech:coagulated_water", 250)
                .fluidOutput("ultratech:clarified_water", 220).output(water("water_treatment_sludge")).save();
        midgame(consumer, "multimedia_water_filter").fluidInput("ultratech:clarified_water", 250)
                .fluidOutput("ultratech:filtered_water", 240).save();
        midgame(consumer, "water_softener").input(water("regeneration_brine"))
                .fluidInput("ultratech:filtered_water", 250).fluidOutput("ultratech:softened_water", 240).save();
        midgame(consumer, "boiler_deaerator").fluidInput("ultratech:softened_water", 250)
                .fluidOutput("ultratech:deaerated_water", 240).save();
        midgame(consumer, "activated_carbon_water_filter").input(water("activated_carbon_filter_media"))
                .fluidInput("ultratech:filtered_water", 250).fluidOutput("ultratech:dechlorinated_water", 240).save();
        midgame(consumer, "ultrafiltration_system").input(water("ultrafiltration_membrane_module"))
                .fluidInput("ultratech:dechlorinated_water", 250).fluidOutput("ultratech:ultrafiltered_water", 230).save();
        midgame(consumer, "reverse_osmosis_system").input(water("reverse_osmosis_membrane_element"))
                .fluidInput("ultratech:ultrafiltered_water", 250).fluidOutput("ultratech:reverse_osmosis_permeate", 180)
                .fluidOutput("ultratech:reverse_osmosis_brine", 70).save();
        midgame(consumer, "mixed_bed_ion_exchanger").input(water("ion_exchange_resin"))
                .fluidInput("ultratech:reverse_osmosis_permeate", 250).fluidOutput("ultratech:process_pure_water", 240).save();
        midgame(consumer, "electrodeionization_system").input(water("edi_membrane_stack"))
                .fluidInput("ultratech:process_pure_water", 250).fluidOutput("ultratech:high_purity_water", 240).save();
        midgame(consumer, "terminal_ultrafilter").input(water("ultrafiltration_membrane_module"))
                .fluidInput("ultratech:high_purity_water", 250).fluidOutput("ultratech:ultrapure_water", 245).save();
        midgame(consumer, "wastewater_collection_basin").fluidInput("ultratech:reverse_osmosis_brine", 250)
                .fluidOutput("ultratech:mixed_wastewater", 250).save();
        midgame(consumer, "wastewater_ph_neutralization_tank").input(water("ph_adjustment_agent"))
                .fluidInput("ultratech:mixed_wastewater", 250).fluidOutput("ultratech:neutralized_wastewater", 250).save();
        midgame(consumer, "dissolved_air_flotation_unit").input(water("water_coagulant"))
                .fluidInput("ultratech:neutralized_wastewater", 250).fluidOutput("ultratech:flotation_effluent", 220)
                .output(water("water_treatment_sludge")).save();
        midgame(consumer, "biological_wastewater_reactor").input(water("biological_nutrient_salt"))
                .fluidInput("ultratech:flotation_effluent", 250).fluidOutput("ultratech:biologically_treated_water", 220)
                .output(water("water_treatment_sludge")).save();
        midgame(consumer, "secondary_clarifier").fluidInput("ultratech:biologically_treated_water", 250)
                .fluidOutput("ultratech:advanced_treated_water", 230).output(water("water_treatment_sludge")).save();
        midgame(consumer, "advanced_oxidation_system").fluidInput("ultratech:advanced_treated_water", 250)
                .fluidOutput("ultratech:advanced_treated_water", 240).save();
        midgame(consumer, "water_reclamation_system").input(water("scale_inhibitor"))
                .fluidInput("ultratech:advanced_treated_water", 250).fluidOutput("ultratech:reclaimed_water", 240).save();
        midgame(consumer, "sludge_dewatering_machine").input(water("water_treatment_sludge"), 2)
                .output(water("sludge_cake")).fluidOutput("ultratech:water_treatment_blowdown", 150).save();
        midgameVariant(consumer, "circulating_cooling_water_system", "makeup").input(water("scale_inhibitor"))
                .fluidInput("ultratech:reclaimed_water", 250)
                .fluidOutput("ultratech:industrial_cooling_water", 240)
                .fluidOutput("ultratech:water_treatment_blowdown", 10).save();
        midgame(consumer, "circulating_cooling_water_system").input(water("scale_inhibitor"))
                .fluidInput("ultratech:industrial_cooling_return_water", 250)
                .fluidOutput("ultratech:industrial_cooling_water", 240)
                .fluidOutput("ultratech:water_treatment_blowdown", 10).save();
        midgame(consumer, "water_quality_monitoring_station").fluidInput("ultratech:ultrapure_water", 250)
                .fluidOutput("ultratech:ultrapure_water", 250).output(water("water_quality_report")).save();
    }

    private static void catalystIndustryRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "catalyst_carrier_forming_machine").input(catalyst("alumina_carrier_powder"))
                .input(catalyst("silica_carrier_powder")).output(catalyst("carrier_green_body")).save();
        midgame(consumer, "carrier_dryer").input(catalyst("carrier_green_body")).output(catalyst("dried_catalyst_carrier")).save();
        midgame(consumer, "carrier_calcination_furnace").input(catalyst("dried_catalyst_carrier"))
                .output(catalyst("finished_catalyst_carrier")).save();
        midgame(consumer, "active_component_impregnation_machine").input(catalyst("finished_catalyst_carrier"))
                .fluidInput("ultratech:catalyst_impregnation_liquor", 250).output(catalyst("impregnated_catalyst")).save();
        midgame(consumer, "catalyst_dryer").input(catalyst("impregnated_catalyst")).output(catalyst("dried_catalyst")).save();
        midgame(consumer, "catalyst_calcination_activation_furnace").input(catalyst("dried_catalyst"))
                .output(catalyst("active_catalyst")).save();
        midgame(consumer, "catalyst_reduction_activator").input(catalyst("active_catalyst"))
                .fluidInput("ultratech:high_purity_hydrogen", 100).output(catalyst("reduced_catalyst")).save();
        midgame(consumer, "catalyst_regeneration_furnace").input(catalyst("spent_catalyst"))
                .input(catalyst("catalyst_regenerator")).fluidInput("ultratech:electrochemical_oxygen", 100)
                .output(catalyst("regenerated_catalyst")).save();
        midgame(consumer, "catalyst_acid_regeneration_tank").input(catalyst("spent_catalyst"))
                .fluidInput("ultratech:sulfuric_acid", 100).output(catalyst("acid_washed_catalyst")).save();
        midgame(consumer, "precious_metal_catalyst_recovery_system").input(catalyst("spent_catalyst"))
                .fluidInput("ultratech:catalyst_regeneration_acid", 100).output(catalyst("precious_metal_salt_residue"))
                .output(catalyst("spent_catalyst_carrier")).save();
        midgame(consumer, "catalyst_evaluation_test_bench").input(catalyst("reduced_catalyst"))
                .output(catalyst("catalyst_quality_report")).save();
        midgame(consumer, "molecular_sieve_synthesis_reactor").input(catalyst("silica_carrier_powder"))
                .input(catalyst("molecular_sieve_carrier_powder")).fluidInput("ultratech:high_purity_water", 250)
                .output(catalyst("zeolite_raw_powder")).fluidOutput("ultratech:catalyst_impregnation_liquor", 250).save();
        midgame(consumer, "molecular_sieve_ion_exchange_tank").input(catalyst("zeolite_raw_powder"))
                .input(water("water_coagulant")).fluidInput("ultratech:catalyst_impregnation_liquor", 250)
                .output(catalyst("modified_zeolite")).fluidOutput("ultratech:catalyst_coating_slurry_fluid", 250).save();
        midgame(consumer, "catalyst_coating_machine").input(catalyst("honeycomb_ceramic_carrier"))
                .input(catalyst("catalyst_coating_slurry")).fluidInput("ultratech:catalyst_coating_slurry_fluid", 250)
                .output(catalyst("coated_catalyst")).save();
        midgame(consumer, "photocatalyst_preparation_system").input(catalyst("titanium_dioxide_precursor"))
                .input(catalyst("catalyst_dopant")).fluidInput("ultratech:high_purity_water", 250)
                .output(catalyst("photocatalyst")).fluidOutput("ultratech:enzyme_solution", 50).save();
        midgame(consumer, "immobilized_enzyme_preparation_system").input(catalyst("finished_catalyst_carrier"))
                .fluidInput("ultratech:enzyme_solution", 50).output(biochemistry("immobilized_enzyme")).save();
    }

    private static void nuclearFuelCycleRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "uranium_ore_crusher").input(ModItems.RAW_URANIUM.get()).output(nuclear("crushed_uranium_ore"), 2).save();
        midgameVariant(consumer, "uranium_ore_crusher", "buffered_batch")
                .input(ModItems.RAW_URANIUM.get(), 2).output(nuclear("crushed_uranium_ore"), 4).energy(44).time(150).save();
        midgame(consumer, "uranium_ball_mill").input(nuclear("crushed_uranium_ore")).output(nuclear("uranium_ore_powder"), 2).save();
        midgameVariant(consumer, "uranium_ball_mill", "buffered_batch")
                .input(nuclear("crushed_uranium_ore"), 2).output(nuclear("uranium_ore_powder"), 4).energy(60).time(140).save();
        midgame(consumer, "uranium_acid_leach_tank").input(nuclear("uranium_ore_powder"))
                .fluidInput("ultratech:sulfuric_acid", 250).fluidOutput("ultratech:uranium_sulfate_solution", 500).output(nuclear("uranium_tailings")).save();
        midgameVariant(consumer, "uranium_acid_leach_tank", "buffered_batch")
                .input(nuclear("uranium_ore_powder"), 2).fluidInput("ultratech:sulfuric_acid", 500)
                .fluidOutput("ultratech:uranium_sulfate_solution", 1_000).output(nuclear("uranium_tailings"), 2)
                .energy(180).time(150).save();
        midgame(consumer, "uranium_solvent_extraction_tower").fluidInput("ultratech:uranium_sulfate_solution", 500)
                .fluidOutput("ultratech:purified_uranium_solution", 400).save();
        midgame(consumer, "uranium_precipitation_tank").fluidInput("ultratech:purified_uranium_solution", 400)
                .fluidInput("ultratech:ammonia", 100).output(nuclear("ammonium_diuranate"), 2).save();
        midgameVariant(consumer, "uranium_precipitation_tank", "buffered_batch")
                .fluidInput("ultratech:purified_uranium_solution", 800).fluidInput("ultratech:ammonia", 200)
                .output(nuclear("ammonium_diuranate"), 4).energy(280).time(160).save();
        midgame(consumer, "uranium_calcination_furnace").input(nuclear("ammonium_diuranate"))
                .output(nuclear("uranium_trioxide")).save();
        midgameVariant(consumer, "uranium_calcination_furnace", "thermal_batch")
                .input(nuclear("ammonium_diuranate"), 2).fluidInput("ultratech:high_pressure_steam", 250)
                .output(nuclear("uranium_trioxide"), 2).energy(420).time(180).save();
        midgame(consumer, "uranium_conversion_furnace").input(nuclear("uranium_trioxide"))
                .fluidInput("ultratech:hydrogen_fluoride", 100).fluidOutput("ultratech:uranium_hexafluoride", 250).save();
        midgame(consumer, "uranium_gas_centrifuge").fluidInput("ultratech:uranium_hexafluoride", 250)
                .output(nuclear("uranium_dioxide_powder")).fluidOutput("ultratech:uranium_hexafluoride", 75).output(nuclear("depleted_uranium_hexafluoride")).save();
        midgameVariant(consumer, "uranium_gas_centrifuge", "buffered_batch")
                .fluidInput("ultratech:uranium_hexafluoride", 500).output(nuclear("uranium_dioxide_powder"), 2)
                .fluidOutput("ultratech:uranium_hexafluoride", 150).output(nuclear("depleted_uranium_hexafluoride"), 2)
                .energy(960).time(180).save();
        midgame(consumer, "fuel_pellet_press").input(nuclear("uranium_dioxide_powder")).output(nuclear("fuel_pellet"), 4).save();
        // The sealed batch line is an in-game throughput choice: it doubles the prepared feed and output,
        // but charges a higher grid load and hydraulic service consumable instead of bypassing the fuel chain.
        midgameVariant(consumer, "fuel_pellet_press", "sealed_batch")
                .input(nuclear("uranium_dioxide_powder"), 2).fluidInput("ultratech:precision_hydraulic_oil", 50)
                .output(nuclear("fuel_pellet"), 8).energy(400).time(100).save();
        midgame(consumer, "fuel_pellet_sintering_furnace").input(nuclear("fuel_pellet"), 4).output(nuclear("sintered_fuel_pellet"), 4).save();
        // Thermal-service batching keeps the normal furnace as the low-infrastructure line while making
        // stored high-pressure steam, feed buffering and higher peak power the cost of faster throughput.
        midgameVariant(consumer, "fuel_pellet_sintering_furnace", "thermal_batch")
                .input(nuclear("fuel_pellet"), 8).fluidInput("ultratech:high_pressure_steam", 250)
                .output(nuclear("sintered_fuel_pellet"), 8).energy(900).time(160).save();
        midgame(consumer, "fuel_rod_assembly_station").input(nuclear("sintered_fuel_pellet"), 4)
                .input(nuclear("zirconium_alloy_cladding_tube")).output(nuclear("uranium_fuel_rod")).save();
        midgameVariant(consumer, "fuel_rod_assembly_station", "paired_batch")
                .input(nuclear("sintered_fuel_pellet"), 8).input(nuclear("zirconium_alloy_cladding_tube"), 2)
                .output(nuclear("uranium_fuel_rod"), 2).energy(240).time(120).save();
        midgame(consumer, "fuel_assembly_machine").input(nuclear("uranium_fuel_rod"), 4)
                .input(ModItems.STEEL_PLATE.get()).output(nuclear("uranium_fuel_assembly")).save();
        midgameVariant(consumer, "fuel_assembly_machine", "paired_batch")
                .input(nuclear("uranium_fuel_rod"), 8).input(ModItems.STEEL_PLATE.get(), 2)
                .output(nuclear("uranium_fuel_assembly"), 2).energy(350).time(150).save();
        midgame(consumer, "spent_fuel_shear").input(nuclear("spent_fuel_assembly")).output(nuclear("spent_fuel_segments"), 4).save();
        midgameVariant(consumer, "spent_fuel_shear", "buffered_batch")
                .input(nuclear("spent_fuel_assembly"), 2).output(nuclear("spent_fuel_segments"), 8)
                .energy(500).time(160).save();
        midgame(consumer, "spent_fuel_dissolver").input(nuclear("spent_fuel_segments"), 2)
                .fluidInput("ultratech:nitric_acid", 250).fluidOutput("ultratech:uranium_plutonium_nitrate_solution", 500).save();
        // Recovery is also batchable, but only when the player maintains acid storage, output buffering
        // and the higher grid draw. This remains a fictional game route rather than a real-world procedure.
        midgameVariant(consumer, "spent_fuel_dissolver", "buffered_batch")
                .input(nuclear("spent_fuel_segments"), 4).fluidInput("ultratech:nitric_acid", 500)
                .fluidOutput("ultratech:uranium_plutonium_nitrate_solution", 1_000).energy(300).time(160).save();
        midgame(consumer, "plutonium_extraction_tower").fluidInput("ultratech:uranium_plutonium_nitrate_solution", 500)
                .fluidOutput("ultratech:plutonium_solution", 200).fluidOutput("ultratech:purified_uranium_solution", 250).save();
        midgame(consumer, "plutonium_conversion_furnace").fluidInput("ultratech:plutonium_solution", 200)
                .output(nuclear("plutonium_dioxide")).output(nuclear("vitrified_radioactive_waste")).save();
        midgameVariant(consumer, "plutonium_conversion_furnace", "buffered_batch")
                .fluidInput("ultratech:plutonium_solution", 400).output(nuclear("plutonium_dioxide"), 2)
                .output(nuclear("vitrified_radioactive_waste"), 2).energy(750).time(180).save();
        midgame(consumer, "plutonium_pellet_press").input(nuclear("plutonium_dioxide")).output(nuclear("plutonium_fuel_pellet"), 4).save();
        midgameVariant(consumer, "plutonium_pellet_press", "sealed_batch")
                .input(nuclear("plutonium_dioxide"), 2).fluidInput("ultratech:precision_hydraulic_oil", 50)
                .output(nuclear("plutonium_fuel_pellet"), 8).energy(480).time(120).save();
        midgame(consumer, "mox_fuel_assembly_machine").input(nuclear("plutonium_fuel_pellet"), 4)
                .input(nuclear("zirconium_alloy_cladding_tube")).output(nuclear("mox_fuel_assembly")).save();
        midgameVariant(consumer, "mox_fuel_assembly_machine", "paired_batch")
                .input(nuclear("plutonium_fuel_pellet"), 8).input(nuclear("zirconium_alloy_cladding_tube"), 2)
                .output(nuclear("mox_fuel_assembly"), 2).energy(450).time(160).save();
    }

    private static void ceramicIndustryRecipes(Consumer<FinishedRecipe> consumer) {
        process(consumer, "midgame/ceramics/ceramic_raw_material_grinder", "ceramic_raw_material_grinder")
                .input(nonmetallic("raw_kaolin")).output(ceramic("kaolin_ceramic_powder")).energy(80).time(160).save();
        process(consumer, "midgame/ceramics/ceramic_batch_mixer", "ceramic_batch_mixer")
                .input(ceramic("kaolin_ceramic_powder")).fluidInput("minecraft:water", 250)
                .output(ceramic("mixed_ceramic_powder")).fluidOutput("ultratech:ceramic_slurry", 500)
                .energy(90).time(180).save();
        // Controlled air dispersion is the capital-and-utility fast lane. It preserves both normal
        // outputs, but requires the already-built clean-air service instead of creating a new material tax.
        process(consumer, "route_variants/precision/ceramic_batch_mixer_air_assisted", "ceramic_batch_mixer")
                .input(ceramic("kaolin_ceramic_powder")).fluidInput("minecraft:water", 250)
                .fluidInput("ultratech:pneumatic_clean_air", 100)
                .output(ceramic("mixed_ceramic_powder")).fluidOutput("ultratech:ceramic_slurry", 500)
                .energy(180).time(110).stage(16).route("precision_campus").save();

        // Pressing is the efficient continuous route; slurry casting and extrusion keep shape production
        // recoverable when the press line is unavailable, with their own feed and throughput penalties.
        process(consumer, "midgame/ceramics/ceramic_dry_press", "ceramic_dry_press")
                .input(ceramic("mixed_ceramic_powder")).output(ceramic("ceramic_green_body")).energy(100).time(180).save();
        process(consumer, "route_variants/precision/ceramic_dry_press_hydraulic_service", "ceramic_dry_press")
                .input(ceramic("mixed_ceramic_powder")).fluidInput("ultratech:precision_hydraulic_oil", 50)
                .output(ceramic("ceramic_green_body")).energy(240).time(110).stage(16)
                .route("precision_campus").save();
        process(consumer, "midgame/ceramics/ceramic_slip_casting_machine", "ceramic_slip_casting_machine")
                .fluidInput("ultratech:ceramic_slurry", 500).output(ceramic("ceramic_green_body")).energy(90).time(260).save();
        process(consumer, "route_variants/precision/ceramic_slip_casting_dry_mix_recovery", "ceramic_slip_casting_machine")
                .input(ceramic("mixed_ceramic_powder"), 2).fluidInput("minecraft:water", 250)
                .output(ceramic("ceramic_green_body")).energy(110).time(360).stage(11)
                .route("precision_campus").save();
        process(consumer, "midgame/ceramics/ceramic_extruder", "ceramic_extruder")
                .input(ceramic("mixed_ceramic_powder")).fluidInput("minecraft:water", 250)
                .output(ceramic("ceramic_green_body")).energy(110).time(240).save();
        process(consumer, "route_variants/precision/ceramic_extruder_air_assisted", "ceramic_extruder")
                .input(ceramic("mixed_ceramic_powder")).fluidInput("minecraft:water", 250)
                .fluidInput("ultratech:pneumatic_service_air", 100)
                .output(ceramic("ceramic_green_body")).energy(250).time(145).stage(16)
                .route("precision_campus").save();
        process(consumer, "midgame/ceramics/ceramic_drying_kiln", "ceramic_drying_kiln")
                .input(ceramic("ceramic_green_body")).output(ceramic("dried_ceramic_body")).energy(120).time(220).save();
        process(consumer, "route_variants/precision/ceramic_drying_kiln_clean_air", "ceramic_drying_kiln")
                .input(ceramic("ceramic_green_body")).fluidInput("ultratech:pneumatic_clean_air", 100)
                .output(ceramic("dried_ceramic_body")).energy(270).time(135).stage(16)
                .route("precision_campus").save();
        process(consumer, "midgame/ceramics/ceramic_high_temperature_sintering_furnace", "ceramic_high_temperature_sintering_furnace")
                .input(ceramic("dried_ceramic_body")).output(ceramic("sintered_ceramic_part")).energy(180).time(260).save();
        process(consumer, "route_variants/precision/ceramic_sintering_argon_service", "ceramic_high_temperature_sintering_furnace")
                .input(ceramic("dried_ceramic_body")).fluidInput("ultratech:high_purity_argon", 100)
                .output(ceramic("sintered_ceramic_part")).energy(420).time(160).stage(16)
                .route("precision_campus").save();
        process(consumer, "midgame/ceramics/ceramic_hot_isostatic_press", "ceramic_hot_isostatic_press")
                .input(ceramic("sintered_ceramic_part")).output(ceramic("high_density_ceramic_part")).energy(220).time(280).save();
        process(consumer, "route_variants/precision/ceramic_hot_isostatic_argon_service", "ceramic_hot_isostatic_press")
                .input(ceramic("sintered_ceramic_part")).fluidInput("ultratech:high_purity_argon", 150)
                .fluidInput("ultratech:precision_hydraulic_oil", 50)
                .output(ceramic("high_density_ceramic_part")).energy(500).time(165).stage(16)
                .route("precision_campus").save();
        process(consumer, "midgame/ceramics/ceramic_processing_center", "ceramic_processing_center")
                .input(ceramic("high_density_ceramic_part")).output(ceramic("precision_ceramic_part")).energy(150).time(220).save();
        // Direct finishing is a material-hungry recovery option. The normal hot-isostatic route stays
        // superior for continuous output; this route prevents a stalled densification step from orphaning stock.
        process(consumer, "route_variants/precision/direct_sintered_ceramic_finish", "ceramic_processing_center")
                .input(ceramic("sintered_ceramic_part"), 2).input(nano("nano_alumina_powder"))
                .output(ceramic("precision_ceramic_part")).energy(260).time(420).stage(11)
                .route("precision_campus").save();
        midgameVariant(consumer, "ceramic_processing_center", "components").input(ceramic("precision_ceramic_part"))
                .output(ceramic("ceramic_bearing_component")).output(ceramic("ceramic_insulator")).save();
    }

    private static void textileCompositeRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "textile_composites", new String[]{
                        "fiber_opener", "fiber_carding_machine", "fiber_drawing_frame", "roving_frame",
                        "ring_spinning_frame", "twisting_machine", "industrial_loom", "needle_punch_machine",
                        "heat_setting_machine", "prepreg_preparation_machine", "composite_autoclave",
                        "composite_molding_press", "composite_cutting_machine", "carbonization_furnace"},
                sisal("dried_sisal_fiber"), textile("opened_fiber"), textile("fiber_sliver"),
                textile("drawn_fiber_sliver"), textile("roving"), textile("fine_yarn"), textile("ply_yarn"),
                textile("industrial_fabric"), textile("nonwoven_fabric"), textile("heat_set_fabric"),
                textile("fiber_prepreg"), textile("composite_laminate"), textile("composite_molded_part"),
                textile("composite_structural_part"), textile("carbon_fiber_tow"));
        // The base line remains the low-capital continuous route. These variants turn already-built
        // air, steam, inert-gas, cooling and hydraulic utilities into faster occupied-machine cycles.
        serviceFastVariant(consumer, "precision_campus", 16, "textile_fiber_opener_air_service",
                "fiber_opener", sisal("dried_sisal_fiber"), textile("opened_fiber"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_carding_air_service",
                "fiber_carding_machine", textile("opened_fiber"), textile("fiber_sliver"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_drawing_air_service",
                "fiber_drawing_frame", textile("fiber_sliver"), textile("drawn_fiber_sliver"),
                "ultratech:pneumatic_service_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_roving_air_service",
                "roving_frame", textile("drawn_fiber_sliver"), textile("roving"),
                "ultratech:pneumatic_service_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_spinning_air_service",
                "ring_spinning_frame", textile("roving"), textile("fine_yarn"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_twisting_air_service",
                "twisting_machine", textile("fine_yarn"), textile("ply_yarn"),
                "ultratech:pneumatic_service_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_loom_air_service",
                "industrial_loom", textile("ply_yarn"), textile("industrial_fabric"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_needle_punch_air_service",
                "needle_punch_machine", textile("industrial_fabric"), textile("nonwoven_fabric"),
                "ultratech:pneumatic_service_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_heat_setting_steam_service",
                "heat_setting_machine", textile("nonwoven_fabric"), textile("heat_set_fabric"),
                "ultratech:high_pressure_steam", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_prepreg_inert_service",
                "prepreg_preparation_machine", textile("heat_set_fabric"), textile("fiber_prepreg"),
                "ultratech:high_purity_nitrogen", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_autoclave_steam_service",
                "composite_autoclave", textile("fiber_prepreg"), textile("composite_laminate"),
                "ultratech:high_pressure_steam", 150);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_molding_hydraulic_service",
                "composite_molding_press", textile("composite_laminate"), textile("composite_molded_part"),
                "ultratech:precision_hydraulic_oil", 50);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_cutting_air_service",
                "composite_cutting_machine", textile("composite_molded_part"), textile("composite_structural_part"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "textile_carbonization_inert_service",
                "carbonization_furnace", textile("composite_structural_part"), textile("carbon_fiber_tow"),
                "ultratech:high_purity_nitrogen", 150);
        midgameVariant(consumer, "industrial_loom", "woven_fabric").input(textile("fine_yarn"), 2).output(textile("industrial_fabric")).save();
        midgameVariant(consumer, "prepreg_preparation_machine", "resin_impregnation").input(textile("heat_set_fabric"))
                .fluidInput("ultratech:composite_resin_matrix", 250).output(textile("fiber_prepreg")).save();
        midgameVariant(consumer, "carbonization_furnace", "weave").input(textile("carbon_fiber_tow")).output(textile("carbon_fiber_fabric")).save();
    }

    private static void surfaceEngineeringRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "surface_engineering", new String[]{
                        "abrasive_blasting_machine", "thermal_spray_system", "hvof_spray_system",
                        "laser_cladding_machine", "hardfacing_welder", "vacuum_carburizing_furnace",
                        "gas_nitriding_furnace", "carbonitriding_furnace", "induction_hardening_machine",
                        "coating_inspection_station"},
                precision("precision_metal_blank"), surface("abrasive_cleaned_component"), surface("thermal_sprayed_component"),
                surface("hvof_coated_component"), surface("laser_clad_component"), surface("hardfaced_component"),
                surface("carburized_component"), surface("nitrided_component"), surface("carbonitrided_component"),
                surface("induction_hardened_component"), surface("coating_quality_report"));
        serviceFastVariant(consumer, "precision_campus", 16, "surface_blasting_air_service",
                "abrasive_blasting_machine", precision("precision_metal_blank"), surface("abrasive_cleaned_component"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_thermal_spray_air_service",
                "thermal_spray_system", surface("abrasive_cleaned_component"), surface("thermal_sprayed_component"),
                "ultratech:pneumatic_service_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_hvof_air_service",
                "hvof_spray_system", surface("thermal_sprayed_component"), surface("hvof_coated_component"),
                "ultratech:pneumatic_service_air", 150);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_laser_cooling_service",
                "laser_cladding_machine", surface("hvof_coated_component"), surface("laser_clad_component"),
                "ultratech:industrial_cooling_water", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_hardfacing_inert_service",
                "hardfacing_welder", surface("laser_clad_component"), surface("hardfaced_component"),
                "ultratech:high_purity_argon", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_carburizing_inert_service",
                "vacuum_carburizing_furnace", surface("hardfaced_component"), surface("carburized_component"),
                "ultratech:high_purity_nitrogen", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_nitriding_gas_service",
                "gas_nitriding_furnace", surface("carburized_component"), surface("nitrided_component"),
                "ultratech:high_purity_nitrogen", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_carbonitriding_gas_service",
                "carbonitriding_furnace", surface("nitrided_component"), surface("carbonitrided_component"),
                "ultratech:high_purity_nitrogen", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_induction_cooling_service",
                "induction_hardening_machine", surface("carbonitrided_component"), surface("induction_hardened_component"),
                "ultratech:industrial_cooling_water", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "surface_inspection_air_service",
                "coating_inspection_station", surface("induction_hardened_component"), surface("coating_quality_report"),
                "ultratech:pneumatic_clean_air", 50);
    }

    private static void powderMetallurgyRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "powder_metallurgy", new String[]{
                        "powder_mixer", "powder_compaction_press", "powder_sintering_furnace",
                        "powder_sizing_machine", "powder_injection_molding_machine", "pim_debinding_furnace"},
                ModItems.IRON_DUST.get(), powder("mixed_metal_powder"), powder("powder_compact"),
                powder("powder_sintered_part"), powder("sized_powder_part"), powder("powder_injection_molded_part"),
                powder("debound_powder_part"));
        serviceFastVariant(consumer, "precision_campus", 16, "powder_mixing_air_service",
                "powder_mixer", ModItems.IRON_DUST.get(), powder("mixed_metal_powder"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "powder_compaction_hydraulic_service",
                "powder_compaction_press", powder("mixed_metal_powder"), powder("powder_compact"),
                "ultratech:precision_hydraulic_oil", 50);
        serviceFastVariant(consumer, "precision_campus", 16, "powder_sintering_inert_service",
                "powder_sintering_furnace", powder("powder_compact"), powder("powder_sintered_part"),
                "ultratech:high_purity_argon", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "powder_sizing_air_service",
                "powder_sizing_machine", powder("powder_sintered_part"), powder("sized_powder_part"),
                "ultratech:pneumatic_service_air", 100);
        serviceFastVariant(consumer, "precision_campus", 16, "powder_injection_hydraulic_service",
                "powder_injection_molding_machine", powder("sized_powder_part"), powder("powder_injection_molded_part"),
                "ultratech:precision_hydraulic_oil", 50);
        serviceFastVariant(consumer, "precision_campus", 16, "powder_debinding_inert_service",
                "pim_debinding_furnace", powder("powder_injection_molded_part"), powder("debound_powder_part"),
                "ultratech:high_purity_nitrogen", 100);
        midgameVariant(consumer, "powder_sizing_machine", "precision_parts").input(powder("powder_sintered_part"))
                .output(powder("powder_metallurgy_gear")).output(powder("powder_metallurgy_bearing")).save();
    }

    private static void paperPackagingRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "paper_packaging", new String[]{
                        "wood_chipper", "pulp_digester", "pulp_refiner", "pulp_washer_screen", "pulp_bleaching_tower",
                        "pulp_beater", "paper_headbox", "paper_press", "paper_dryer", "paper_winder", "paper_cutter",
                        "corrugated_board_machine", "pulp_molding_machine"},
                pine("pine_log"), paper("industrial_wood_chip"), paper("raw_pulp"), paper("refined_pulp"),
                paper("washed_pulp"), paper("bleached_pulp"), paper("beaten_pulp"), paper("wet_paper_web"),
                paper("pressed_wet_paper"), paper("dry_paper"), paper("paper_roll"), paper("cut_paper"),
                paper("corrugated_board"), paper("paper_pulp_molding"));
        midgameVariant(consumer, "paper_cutter", "industrial_grades").input(paper("paper_roll")).output(paper("industrial_filter_paper"))
                .output(paper("industrial_insulation_paper")).save();
    }

    private static void independentSiliconRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "silicon_industry", new String[]{
                        "silicon_acid_wash_tank", "silicon_powder_mill", "silicon_fluidized_bed_reactor",
                        "silicon_siemens_reactor", "wafer_grinding_machine", "wafer_polishing_machine",
                        "silicon_photolithography_machine", "silicon_plasma_etcher", "silicon_ion_implanter",
                        "silicon_cvd_deposition_furnace", "silicon_die_saw", "silicon_chip_packager"},
                silicon("washed_quartz_sand"), silicon("acid_washed_silicon"), silicon("metallurgical_grade_silicon"),
                silicon("silicon_process_powder"), silicon("polysilicon_rod"), silicon("ground_silicon_wafer"),
                silicon("polished_silicon_wafer"), silicon("photolithographic_wafer"), silicon("etched_silicon_wafer"),
                silicon("doped_silicon_wafer"), silicon("deposited_silicon_wafer"), silicon("silicon_chip_die"),
                silicon("independent_packaged_chip"));
        midgameVariant(consumer, "silicon_fluidized_bed_reactor", "trichlorosilane").input(silicon("silicon_process_powder"))
                .fluidInput("ultratech:hydrogen_chloride", 100).fluidOutput("ultratech:silicon_trichlorosilane", 250).save();
        midgameVariant(consumer, "silicon_siemens_reactor", "polysilicon").fluidInput("ultratech:silicon_trichlorosilane", 250)
                .fluidInput("ultratech:high_purity_hydrogen", 100).output(silicon("polysilicon_rod")).save();
    }

    private static void biochemicalRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "biochemistry", new String[]{
                        "biomass_pretreatment_reactor", "enzymatic_hydrolysis_reactor", "culture_medium_sterilizer",
                        "biological_seed_tank", "industrial_fermenter", "biochemical_membrane_separator",
                        "biochemical_ion_exchange_column", "biochemical_crystallizer", "biochemical_dryer",
                        "enzyme_immobilization_reactor"},
                sorghum("cellulose_slurry"), biochemistry("pretreated_biomass"), biochemistry("saccharified_liquor"),
                biochemistry("sterile_culture_medium"), biochemistry("seed_culture"), biochemistry("biochemical_fermentation_broth"),
                biochemistry("clarified_fermentation_liquor"), biochemistry("purified_biochemical_product"),
                biochemistry("biochemical_crystal"), biochemistry("biochemical_powder"), biochemistry("immobilized_enzyme"));
        // Biological production is a stable low-capital chain first. Its faster variants consume
        // water, steam, air and cooling services already maintained by the factory, preserving
        // the same material yield while making utility reliability a visible throughput choice.
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_hydrolysis_pure_water_service",
                "enzymatic_hydrolysis_reactor", biochemistry("pretreated_biomass"), biochemistry("saccharified_liquor"),
                "ultratech:high_purity_water", 100);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_sterilizer_steam_service",
                "culture_medium_sterilizer", biochemistry("saccharified_liquor"), biochemistry("sterile_culture_medium"),
                "ultratech:high_pressure_steam", 100);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_seed_clean_air_service",
                "biological_seed_tank", biochemistry("sterile_culture_medium"), biochemistry("seed_culture"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_fermenter_clean_air_service",
                "industrial_fermenter", biochemistry("seed_culture"), biochemistry("biochemical_fermentation_broth"),
                "ultratech:pneumatic_clean_air", 150);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_membrane_air_service",
                "biochemical_membrane_separator", biochemistry("biochemical_fermentation_broth"),
                biochemistry("clarified_fermentation_liquor"), "ultratech:pneumatic_service_air", 100);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_ion_exchange_pure_water_service",
                "biochemical_ion_exchange_column", biochemistry("clarified_fermentation_liquor"),
                biochemistry("purified_biochemical_product"), "ultratech:high_purity_water", 100);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_crystallizer_cooling_service",
                "biochemical_crystallizer", biochemistry("purified_biochemical_product"), biochemistry("biochemical_crystal"),
                "ultratech:industrial_cooling_water", 100);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_dryer_clean_air_service",
                "biochemical_dryer", biochemistry("biochemical_crystal"), biochemistry("biochemical_powder"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "biobased_industry", 12, "biochemistry_immobilization_inert_service",
                "enzyme_immobilization_reactor", biochemistry("biochemical_powder"), biochemistry("immobilized_enzyme"),
                "ultratech:high_purity_nitrogen", 100);
        midgameVariant(consumer, "biochemical_dryer", "organic_acids").input(biochemistry("biochemical_crystal"))
                .output(biochemistry("citric_acid_product")).output(biochemistry("amino_acid_product")).save();
    }

    private static void refrigerationRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "refrigeration", new String[]{
                        "refrigerant_compressor", "refrigerant_condenser", "refrigerant_expansion_valve",
                        "refrigerant_evaporator"},
                refrigeration("refrigerant_cartridge"), refrigeration("high_pressure_refrigerant"),
                refrigeration("condensed_refrigerant"), refrigeration("expanded_refrigerant"),
                refrigeration("refrigerant_cartridge"));
        midgame(consumer, "heat_pump_system").input(refrigeration("refrigerant_cartridge"))
                .fluidInput("ultratech:cooling_water", 250).output(refrigeration("heat_pump_module")).save();
        midgame(consumer, "absorption_chiller").input(refrigeration("heat_pump_module"))
                .fluidInput("ultratech:low_pressure_steam", 250).output(refrigeration("cold_water_module")).save();
        midgame(consumer, "industrial_cooling_tower").input(refrigeration("cold_water_module"))
                .fluidInput("minecraft:water", 250).output(refrigeration("cooling_tower_module")).save();
        midgame(consumer, "freeze_dryer").input(sorghum("cellulose_slurry")).output(refrigeration("freeze_dried_material")).save();
        midgame(consumer, "thermal_controller").input(Items.COMPARATOR).output(refrigeration("heat_pump_module")).save();

        // 257-pack thermal-infrastructure pattern: retain a slow, broad-input service line and offer
        // a faster line that spends prepared cooling/steam service. These routes preserve every output
        // quantity, so the refrigerant cycle cannot multiply its working fluid or bypass the heat budget.
        process(consumer, "route_variants/thermal/refrigerant_compressor_precool", "refrigerant_compressor")
                .input(refrigeration("refrigerant_cartridge")).fluidInput("ultratech:cooling_water", 100)
                .output(refrigeration("high_pressure_refrigerant")).energy(173).time(153)
                .stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/refrigerant_condenser_precool", "refrigerant_condenser")
                .input(refrigeration("high_pressure_refrigerant")).fluidInput("ultratech:cooling_water", 100)
                .output(refrigeration("condensed_refrigerant")).energy(58).time(102)
                .stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/refrigerant_expansion_controlled", "refrigerant_expansion_valve")
                .input(refrigeration("condensed_refrigerant")).fluidInput("ultratech:cooling_water", 50)
                .output(refrigeration("expanded_refrigerant")).energy(12).time(68)
                .stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/refrigerant_evaporator_service", "refrigerant_evaporator")
                .input(refrigeration("expanded_refrigerant")).fluidInput("ultratech:cooling_water", 50)
                .output(refrigeration("refrigerant_cartridge")).energy(23).time(85)
                .stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/heat_pump_pure_water", "heat_pump_system")
                .input(refrigeration("refrigerant_cartridge")).fluidInput("ultratech:high_purity_water", 250)
                .output(refrigeration("heat_pump_module")).energy(345).time(221)
                .stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/absorption_chiller_high_pressure", "absorption_chiller")
                .input(refrigeration("heat_pump_module")).fluidInput("ultratech:high_pressure_steam", 250)
                .fluidInput("ultratech:cooling_water", 100).output(refrigeration("cold_water_module"))
                .energy(58).time(170).stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/cooling_tower_recirculation", "industrial_cooling_tower")
                .input(refrigeration("cold_water_module")).fluidInput("ultratech:cooling_water", 250)
                .output(refrigeration("cooling_tower_module")).energy(35).time(119)
                .stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/freeze_dryer_cooling_service", "freeze_dryer")
                .input(sorghum("cellulose_slurry")).fluidInput("ultratech:cooling_water", 250)
                .output(refrigeration("freeze_dried_material")).energy(230).time(221)
                .stage(12).route("thermal_logistics").save();
        process(consumer, "route_variants/thermal/thermal_controller_precision", "thermal_controller")
                .input(Items.COMPARATOR).input(ModItems.BASIC_CIRCUIT.get())
                .output(refrigeration("heat_pump_module")).energy(23).time(68)
                .stage(12).route("thermal_logistics").save();
    }

    private static void industrialGasRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "industrial_air_filter").fluidInput("ultratech:compressed_air", 250)
                .fluidOutput("ultratech:filtered_industrial_air", 250).save();
        midgame(consumer, "industrial_air_compressor").fluidInput("ultratech:filtered_industrial_air", 250)
                .fluidOutput("ultratech:dry_compressed_air", 250).save();
        midgame(consumer, "industrial_air_dryer").fluidInput("ultratech:dry_compressed_air", 250)
                .fluidOutput("ultratech:filtered_compressed_air", 250).save();
        midgame(consumer, "psa_gas_separator").fluidInput("ultratech:filtered_compressed_air", 250)
                .fluidOutput("ultratech:oxygen_rich_air", 125).fluidOutput("ultratech:nitrogen_rich_air", 125).save();
        midgame(consumer, "industrial_gas_membrane_separator").fluidInput("ultratech:oxygen_rich_air", 250)
                .fluidOutput("ultratech:high_purity_oxygen", 200).save();
        midgame(consumer, "industrial_gas_purifier").fluidInput("ultratech:nitrogen_rich_air", 250)
                .fluidOutput("ultratech:high_purity_nitrogen", 200).save();
        midgame(consumer, "gas_cylinder_filling_station").fluidInput("ultratech:high_purity_oxygen", 250)
                .output(gases("oxygen_cylinder")).save();
        midgame(consumer, "industrial_gas_storage_tank").input(gases("oxygen_cylinder")).output(gases("high_purity_gas_cylinder")).save();
        midgame(consumer, "gas_distribution_manifold").input(gases("high_purity_gas_cylinder")).output(gases("industrial_gas_manifold")).save();
        midgame(consumer, "hydrogen_generation_purifier").fluidInput("minecraft:water", 250)
                .fluidOutput("ultratech:high_purity_hydrogen", 200).output(gases("hydrogen_cylinder")).save();
        midgame(consumer, "carbon_dioxide_reclaimer").fluidInput("ultratech:petroleum_cracked_gas", 250)
                .fluidOutput("ultratech:high_purity_carbon_dioxide", 200).output(gases("carbon_dioxide_cylinder")).save();
    }

    private static void fusionFuelRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "heavy_water_electrolyzer").fluidInput("ultratech:heavy_water", 250)
                .fluidOutput("ultratech:fusion_deuterium_gas", 200).output(fusion("deuterium_gas_cylinder")).save();
        midgame(consumer, "lithium_neutron_irradiation_reactor").input(fusion("lithium_target"))
                .fluidInput("ultratech:fusion_deuterium_gas", 100).output(fusion("tritium_breeding_blanket_module"))
                .fluidOutput("ultratech:fusion_tritium_gas", 100).save();
        midgame(consumer, "tritium_extraction_tower").input(fusion("tritium_breeding_blanket_module"))
                .fluidOutput("ultratech:fusion_tritium_gas", 150).save();
        midgame(consumer, "tritium_purifier").fluidInput("ultratech:fusion_tritium_gas", 150)
                .output(fusion("tritium_gas_cylinder")).save();
        midgame(consumer, "fusion_fuel_mixer").fluidInput("ultratech:fusion_deuterium_gas", 100)
                .fluidInput("ultratech:fusion_tritium_gas", 100).fluidOutput("ultratech:deuterium_tritium_mix", 200).save();
        midgame(consumer, "fusion_fuel_injector").fluidInput("ultratech:deuterium_tritium_mix", 200)
                .output(fusion("fusion_fuel_target"), 2).save();
    }

    private static void helium3ExtractionRecipes(Consumer<FinishedRecipe> consumer) {
        midgame(consumer, "lunar_mining_platform").input(ModItems.LUNAR_REGOLITH_DUST.get()).output(helium3("lunar_regolith"), 2).save();
        process(consumer, "route_variants/cryogenic_field_infrastructure/lunar_mining_cooling_service", "lunar_mining_platform")
                .input(ModItems.LUNAR_REGOLITH_DUST.get()).fluidInput("ultratech:liquid_nitrogen", 100)
                .output(helium3("lunar_regolith"), 2).energy(IndustrialProcessMachine.byId("lunar_mining_platform").energyPerTick() * 2)
                .time(IndustrialProcessMachine.byId("lunar_mining_platform").processTicks() * 2 / 3)
                .stage(22).route("cryogenic_field_infrastructure").save();
        linearChain(consumer, "helium3_extraction", new String[]{
                        "lunar_regolith_crusher", "lunar_regolith_sieve", "helium_release_furnace"},
                helium3("lunar_regolith"), helium3("crushed_lunar_regolith"), helium3("screened_lunar_regolith"),
                helium3("degassed_lunar_regolith"));
        serviceFastVariant(consumer, "cryogenic_field_infrastructure", 22, "lunar_regolith_crushing_clean_air_service",
                "lunar_regolith_crusher", helium3("lunar_regolith"), helium3("crushed_lunar_regolith"),
                "ultratech:pneumatic_clean_air", 100);
        serviceFastVariant(consumer, "cryogenic_field_infrastructure", 22, "lunar_regolith_sieving_clean_air_service",
                "lunar_regolith_sieve", helium3("crushed_lunar_regolith"), helium3("screened_lunar_regolith"),
                "ultratech:pneumatic_clean_air", 100);
        midgameVariant(consumer, "helium_release_furnace", "helium_outgassing").input(helium3("screened_lunar_regolith"))
                .fluidOutput("ultratech:crude_lunar_helium", 250).output(helium3("degassed_lunar_regolith")).save();
        midgame(consumer, "helium3_separation_column").fluidInput("ultratech:crude_lunar_helium", 250)
                .fluidInput("ultratech:liquid_helium", 50).fluidOutput("ultratech:enriched_helium3_gas", 100)
                .fluidOutput("ultratech:helium4_offgas", 150).save();
        midgame(consumer, "helium3_liquefier").fluidInput("ultratech:enriched_helium3_gas", 100)
                .fluidOutput("ultratech:liquid_helium3", 100).output(helium3("liquid_helium3_canister")).save();
    }

    private static void superalloyRecipes(Consumer<FinishedRecipe> consumer) {
        linearChain(consumer, "superalloys", new String[]{
                        "vacuum_induction_melting_furnace", "superalloy_vacuum_arc_remelting_furnace",
                        "electroslag_remelting_furnace", "superalloy_precision_casting_system", "isothermal_forging_press",
                        "superalloy_heat_treatment_furnace", "superalloy_machining_center", "superalloy_coating_machine"},
                superalloy("superalloy_charge"), superalloy("vim_superalloy_ingot"), superalloy("var_superalloy_ingot"),
                superalloy("esr_superalloy_ingot"), superalloy("superalloy_casting"), superalloy("superalloy_forging"),
                superalloy("heat_treated_superalloy_part"), superalloy("precision_superalloy_part"),
                superalloy("thermal_barrier_coated_part"));
        serviceFastVariant(consumer, "precision_campus", 20, "superalloy_vim_argon_service",
                "vacuum_induction_melting_furnace", superalloy("superalloy_charge"), superalloy("vim_superalloy_ingot"),
                "ultratech:high_purity_argon", 150);
        serviceFastVariant(consumer, "precision_campus", 20, "superalloy_var_argon_service",
                "superalloy_vacuum_arc_remelting_furnace", superalloy("vim_superalloy_ingot"),
                superalloy("var_superalloy_ingot"), "ultratech:high_purity_argon", 150);
        serviceFastVariant(consumer, "precision_campus", 20, "superalloy_esr_argon_service",
                "electroslag_remelting_furnace", superalloy("var_superalloy_ingot"),
                superalloy("esr_superalloy_ingot"), "ultratech:high_purity_argon", 150);
        serviceFastVariant(consumer, "precision_campus", 20, "superalloy_casting_argon_service",
                "superalloy_precision_casting_system", superalloy("esr_superalloy_ingot"),
                superalloy("superalloy_casting"), "ultratech:high_purity_argon", 150);
        serviceFastVariant(consumer, "precision_campus", 20, "superalloy_forging_hydraulic_service",
                "isothermal_forging_press", superalloy("superalloy_casting"), superalloy("superalloy_forging"),
                "ultratech:precision_hydraulic_oil", 100);
        serviceFastVariant(consumer, "precision_campus", 20, "superalloy_heat_treatment_inert_service",
                "superalloy_heat_treatment_furnace", superalloy("superalloy_forging"),
                superalloy("heat_treated_superalloy_part"), "ultratech:high_purity_nitrogen", 150);
        serviceFastVariant(consumer, "precision_campus", 20, "superalloy_machining_cooling_service",
                "superalloy_machining_center", superalloy("heat_treated_superalloy_part"),
                superalloy("precision_superalloy_part"), "ultratech:industrial_cooling_water", 150);
        midgameVariant(consumer, "superalloy_precision_casting_system", "directional_blades").input(superalloy("esr_superalloy_ingot"))
                .output(superalloy("single_crystal_blade")).output(superalloy("directionally_solidified_blade")).save();
        midgameVariant(consumer, "superalloy_coating_machine", "first_wall").input(superalloy("precision_superalloy_part"))
                .output(superalloy("thermal_barrier_coated_part")).output(superalloy("fusion_first_wall_material")).save();
    }

    /**
     * Prepared-service alternatives for the stage-12 petrochemical backbone.
     *
     * <p>The base lines remain the stable, broad-input routes. These variants
     * consume already prepared steam, water, hydrogen, oxygen or inert-gas
     * service to shorten the occupied machine time at a materially higher FE
     * draw. They deliberately preserve the primary output quantity: service
     * infrastructure increases throughput but cannot create a material
     * multiplier. This is the project's own application of the sampled
     * {@code alternative_route}, {@code flow_and_backpressure}, and
     * {@code energy_infrastructure} patterns.</p>
     */
    private static void petrochemicalServiceVariants(Consumer<FinishedRecipe> consumer) {
        process(consumer, "route_variants/petrochemical/desalter_prepared_water", "petroleum_desalter")
                .fluidInput("ultratech:crude_oil", 1_000).fluidInput("ultratech:high_purity_water", 250)
                .fluidOutput("ultratech:desalted_crude_oil", 900).energy(50).time(120)
                .stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/atmospheric_naphtha_steam_service",
                        "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1_000).fluidInput("ultratech:high_pressure_steam", 250)
                .fluidOutput("ultratech:petroleum_naphtha", 180).energy(72).time(160)
                .stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/atmospheric_diesel_steam_service",
                        "petroleum_atmospheric_distillation_tower")
                .fluidInput("ultratech:desalted_crude_oil", 1_000).fluidInput("ultratech:high_pressure_steam", 250)
                .fluidOutput("ultratech:petroleum_diesel", 220).energy(72).time(160)
                .stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/vacuum_gasoil_steam_service",
                        "petroleum_vacuum_distillation_tower")
                .fluidInput("ultratech:petroleum_heavy_oil", 1_000).fluidInput("ultratech:high_pressure_steam", 250)
                .fluidOutput("ultratech:petroleum_vacuum_gasoil", 550).energy(72).time(150)
                .stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/catalytic_cracked_gas_hydrogen_service",
                        "petroleum_catalytic_cracking_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_vacuum_gasoil", 800)
                .fluidInput("ultratech:high_purity_hydrogen", 100).fluidOutput("ultratech:petroleum_cracked_gas", 600)
                .energy(90).time(150).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/hydrocracked_diesel_hydrogen_service",
                        "petroleum_hydrocracking_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_vacuum_gasoil", 800)
                .fluidInput("ultratech:high_purity_hydrogen", 200).fluidOutput("ultratech:petroleum_diesel", 600)
                .energy(100).time(170).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/reformate_hydrogen_service",
                        "petroleum_catalytic_reformer")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_naphtha", 700)
                .fluidInput("ultratech:high_purity_hydrogen", 100).fluidOutput("ultratech:petroleum_reformate", 600)
                .energy(92).time(160).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/hydrotreated_diesel_hydrogen_service",
                        "petroleum_hydrotreating_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_diesel", 700)
                .fluidInput("ultratech:high_purity_hydrogen", 100).fluidOutput("ultratech:petroleum_diesel", 650)
                .energy(86).time(140).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/ethylene_steam_service", "petroleum_steam_cracker")
                .fluidInput("ultratech:petroleum_naphtha", 800).fluidInput("ultratech:high_pressure_steam", 250)
                .fluidOutput("ultratech:petroleum_ethylene", 320).energy(104).time(180)
                .stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/propylene_steam_service", "petroleum_steam_cracker")
                .fluidInput("ultratech:petroleum_naphtha", 800).fluidInput("ultratech:high_pressure_steam", 250)
                .fluidOutput("ultratech:petroleum_propylene", 240).energy(104).time(180)
                .stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/polypropylene_inert_service",
                        "petroleum_polypropylene_kettle")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_propylene", 500)
                .fluidInput("ultratech:high_purity_nitrogen", 100).output(petroleum("polypropylene_pellet"), 2)
                .energy(88).time(150).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/ethylene_glycol_oxidant_service",
                        "petroleum_ethylene_glycol_reactor")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:petroleum_ethylene", 400)
                .fluidInput("ultratech:high_purity_oxygen", 100).fluidOutput("ultratech:petroleum_ethylene_glycol", 300)
                .energy(88).time(150).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/pvc_inert_service",
                        "petroleum_pvc_polymerization_kettle")
                .input(petroleum("petrochemical_catalyst")).fluidInput("ultratech:chlor_alkali_vinyl_chloride", 500)
                .fluidInput("ultratech:high_purity_nitrogen", 100).output(petroleum("pvc_pellet_petro"), 2)
                .energy(88).time(150).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/styrene_inert_service", "petroleum_styrene_reactor")
                .fluidInput("ultratech:petroleum_styrene", 400).fluidInput("ultratech:high_purity_nitrogen", 100)
                .output(petroleum("polystyrene_pellet"), 2).energy(92).time(150)
                .stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/polyester_catalyst_service",
                        "petroleum_polyester_polycondensation_kettle")
                .input(petroleum("polyethylene_pellet_petro")).input(petroleum("petrochemical_catalyst"))
                .fluidInput("ultratech:petroleum_ethylene_glycol", 300).output(petroleum("pet_pellet"), 2)
                .energy(96).time(180).stage(12).route("petrochemical_platform").save();
        process(consumer, "route_variants/petrochemical/nylon_inert_service",
                        "petroleum_nylon_polymerization_kettle")
                .input(petroleum("petrochemical_catalyst")).input(Items.STRING)
                .fluidInput("ultratech:high_purity_nitrogen", 100).output(petroleum("nylon6_pellet"), 2)
                .energy(100).time(190).stage(12).route("petrochemical_platform").save();
    }

    /**
     * Polymer forming keeps its normal lines usable from basic FE and material
     * feed. Prepared steam, clean-air and cooling-water utilities provide the
     * later high-throughput option without changing any product count.
     */
    private static void polymerServiceVariants(Consumer<FinishedRecipe> consumer) {
        process(consumer, "route_variants/polymer/plastic_dryer_steam_service", "plastic_dryer")
                .input(routeMaterialTag("polymer_feed")).fluidInput("ultratech:high_pressure_steam", 100)
                .output(plastic("dry_plastic_pellet"), 2).energy(128).time(100)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/plastic_color_clean_air", "plastic_color_mixer")
                .input(plastic("dry_plastic_pellet")).input(plastic("color_masterbatch"))
                .fluidInput("ultratech:pneumatic_clean_air", 100).output(plastic("colored_plastic_pellet"), 2)
                .energy(80).time(75).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/plastic_compounding_clean_air", "plastic_compounding_pelletizer")
                .input(plastic("dry_plastic_pellet")).input(plastic("impact_modifier"))
                .input(plastic("reinforcement_additive")).fluidInput("ultratech:pneumatic_service_air", 100)
                .output(plastic("modified_plastic_pellet"), 2).energy(192).time(140)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/single_screw_cooling_service", "single_screw_extruder")
                .input(plastic("dry_plastic_pellet"), 2).fluidInput("ultratech:industrial_cooling_water", 100)
                .output(plastic("plastic_profile")).output(plastic("plastic_rod_stock")).energy(320).time(150)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/twin_screw_cooling_service", "twin_screw_extruder")
                .input(plastic("modified_plastic_pellet"), 2).input(plastic("flame_retardant_additive"))
                .fluidInput("ultratech:industrial_cooling_water", 150).output(plastic("plastic_profile"), 2)
                .energy(448).time(160).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/injection_clean_air", "injection_molding_machine")
                .input(plastic("colored_plastic_pellet"), 2).fluidInput("ultratech:pneumatic_clean_air", 100)
                .output(plastic("injection_molded_part")).output(plastic("plastic_scrap")).energy(400).time(150)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/blow_molding_cooling_service", "blow_molding_machine")
                .input(plastic("plastic_parison")).fluidInput("ultratech:pneumatic_service_air", 100)
                .fluidInput("ultratech:industrial_cooling_water", 100).output(plastic("blow_molded_part"))
                .energy(288).time(135).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/thermoforming_cooling_service", "thermoforming_machine")
                .input(plastic("plastic_sheet")).fluidInput("ultratech:pneumatic_clean_air", 100)
                .fluidInput("ultratech:industrial_cooling_water", 100).output(plastic("thermoformed_part"))
                .energy(240).time(120).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/recycling_steam_service", "plastic_recycling_pelletizer")
                .input(plastic("plastic_scrap"), 2).fluidInput("ultratech:high_pressure_steam", 100)
                .output(plastic("recycled_plastic_pellet"), 2).energy(208).time(140)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/plastic_welding_clean_air", "plastic_welding_machine")
                .input(plastic("injection_molded_part"), 2).fluidInput("ultratech:pneumatic_clean_air", 100)
                .output(plastic("plastic_welded_assembly")).energy(160).time(110)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/plastic_trimming_clean_air", "plastic_trimming_machine")
                .input(plastic("injection_molded_part")).fluidInput("ultratech:pneumatic_service_air", 50)
                .output(plastic("trimmed_plastic_part")).output(plastic("plastic_scrap")).energy(96).time(85)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/plastic_foaming_inert_service", "plastic_foaming_machine")
                .input(plastic("dry_plastic_pellet")).input(plastic("foaming_agent"))
                .fluidInput("ultratech:high_purity_nitrogen", 100).output(plastic("foam_plastic_part"), 2)
                .output(plastic("foam_plastic_board")).energy(272).time(140)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/cast_film_cooling_service", "cast_film_machine")
                .input(plastic("dry_plastic_pellet"), 2).fluidInput("ultratech:industrial_cooling_water", 100)
                .output(plastic("plastic_sheet")).output(plastic("plastic_film"), 2).energy(256).time(140)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/pipe_extrusion_cooling_service", "plastic_pipe_extrusion_line")
                .input(plastic("modified_plastic_pellet"), 2).fluidInput("ultratech:industrial_cooling_water", 150)
                .output(plastic("plastic_pipe_stock")).output(plastic("plastic_pipe"), 2).energy(352).time(165)
                .stage(12).route("electrochemical_polymer").save();

        process(consumer, "route_variants/polymer/rubber_masticator_service", "rubber_masticator")
                .input(rubber("industrial_rubber")).fluidInput("ultratech:pneumatic_service_air", 100)
                .output(rubberProcessing("masticated_rubber")).energy(240).time(140)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_internal_mixer_service", "rubber_internal_mixer")
                .input(rubberProcessing("masticated_rubber")).input(rubberProcessing("carbon_black_n330"))
                .input(rubberProcessing("rubber_process_oil")).fluidInput("ultratech:pneumatic_service_air", 100)
                .output(rubberProcessing("compounded_rubber"), 2).energy(320).time(155)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_final_mill_service", "rubber_final_mill")
                .input(rubberProcessing("compounded_rubber")).input(rubberProcessing("vulcanizing_sulfur"))
                .input(rubberProcessing("rubber_accelerator_cz")).fluidInput("ultratech:pneumatic_service_air", 100)
                .output(rubberProcessing("final_mix_rubber"), 2).energy(208).time(130)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_calender_cooling_service", "rubber_calender")
                .input(rubberProcessing("final_mix_rubber"), 2).fluidInput("ultratech:industrial_cooling_water", 100)
                .output(rubberProcessing("rubber_sheet"), 2).output(rubberProcessing("rubberized_cord_fabric"))
                .energy(288).time(140).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_profile_service", "rubber_profile_extruder")
                .input(rubberProcessing("final_mix_rubber"), 2).fluidInput("ultratech:pneumatic_service_air", 100)
                .output(rubberProcessing("rubber_profile")).output(rubberProcessing("rubber_precured_blank"))
                .energy(320).time(150).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/plate_vulcanizer_steam_service", "plate_vulcanizer")
                .input(rubberProcessing("rubber_precured_blank")).fluidInput("ultratech:high_pressure_steam", 150)
                .output(rubberProcessing("vulcanized_rubber_seal"), 2).output(rubberProcessing("vulcanized_rubber_sheet"))
                .energy(352).time(160).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/tire_vulcanizer_steam_service", "tire_vulcanizer")
                .input(rubber("rubber_tire_blank")).fluidInput("ultratech:high_pressure_steam", 250)
                .output(rubberProcessing("passenger_tire")).output(rubberProcessing("truck_tire"))
                .output(rubberProcessing("offroad_tire")).energy(480).time(200)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_injection_steam_service", "rubber_injection_vulcanizer")
                .input(rubberProcessing("final_mix_rubber")).fluidInput("ultratech:high_pressure_steam", 150)
                .output(rubberProcessing("precision_rubber_part"), 2).energy(400).time(175)
                .stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_cutting_clean_air", "rubber_cutting_machine")
                .input(rubberProcessing("rubber_sheet")).fluidInput("ultratech:pneumatic_clean_air", 50)
                .output(rubberProcessing("rubber_precured_blank"), 2).output(rubberProcessing("rubber_test_coupon"))
                .energy(96).time(85).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_hose_crimp_service", "rubber_hose_crimper")
                .input(rubberProcessing("rubber_profile")).input(ModItems.STEEL_PLATE.get())
                .fluidInput("ultratech:pneumatic_service_air", 100).output(rubberProcessing("hydraulic_hose_assembly"))
                .output(rubberProcessing("pneumatic_hose_assembly")).output(rubberProcessing("water_hose_assembly"))
                .energy(160).time(110).stage(12).route("electrochemical_polymer").save();
        process(consumer, "route_variants/polymer/rubber_reclaim_steam_service", "rubber_reclaiming_machine")
                .input(rubberProcessing("waste_rubber"), 2).fluidInput("ultratech:high_pressure_steam", 100)
                .output(rubberProcessing("reclaimed_rubber"), 2).energy(256).time(160)
                .stage(12).route("electrochemical_polymer").save();
    }

    private static void linearChain(Consumer<FinishedRecipe> consumer, String folder, String[] machines,
                                    ItemLike initial, ItemLike... results) {
        if (machines.length != results.length) {
            throw new IllegalArgumentException("Industrial chain " + folder + " has mismatched machine and result counts");
        }
        ItemLike input = initial;
        for (int index = 0; index < machines.length; index++) {
            midgame(consumer, machines[index]).input(input).output(results[index]).save();
            input = results[index];
        }
    }

    /**
     * A high-capital throughput option for a single-input/single-output core process.
     * It intentionally keeps the base material yield unchanged: completed utility
     * infrastructure buys shorter machine occupancy at a higher FE draw, rather than
     * becoming a free material multiplier.
     */
    private static void serviceFastVariant(Consumer<FinishedRecipe> consumer, String routeId, int stage,
                                           String variantId, String machineId, ItemLike input, ItemLike output,
                                           String serviceFluid, int serviceAmount) {
        IndustrialProcessMachine machine = IndustrialProcessMachine.byId(machineId);
        process(consumer, "route_variants/" + routeId.replace("_campus", "") + "/" + variantId, machineId)
                .input(input).fluidInput(serviceFluid, serviceAmount).output(output)
                .energy(Math.max(1, machine.energyPerTick() * 2))
                .time(Math.max(1, machine.processTicks() * 2 / 3))
                .stage(stage).route(routeId).save();
    }

    private static IndustrialProcessBuilder midgame(Consumer<FinishedRecipe> consumer, String machineId) {
        IndustrialProcessMachine machine = IndustrialProcessMachine.byId(machineId);
        return process(consumer, "midgame/" + machine.module().id() + "/" + machineId, machineId)
                .energy(machine.energyPerTick()).time(machine.processTicks());
    }

    private static IndustrialProcessBuilder midgameVariant(Consumer<FinishedRecipe> consumer, String machineId, String variant) {
        IndustrialProcessMachine machine = IndustrialProcessMachine.byId(machineId);
        return process(consumer, "midgame/" + machine.module().id() + "/" + machineId + "_" + variant, machineId)
                .energy(machine.energyPerTick()).time(machine.processTicks());
    }

    private static ItemLike nuclear(String id) {
        return ModItems.NUCLEAR_FUEL_CYCLE_ITEMS.get(id).get();
    }

    private static ItemLike ceramic(String id) {
        return ModItems.CERAMICS_ITEMS.get(id).get();
    }

    private static ItemLike textile(String id) {
        return ModItems.TEXTILE_COMPOSITES_ITEMS.get(id).get();
    }

    private static ItemLike surface(String id) {
        return ModItems.SURFACE_ENGINEERING_ITEMS.get(id).get();
    }

    private static ItemLike powder(String id) {
        return ModItems.POWDER_METALLURGY_ITEMS.get(id).get();
    }

    private static ItemLike paper(String id) {
        return ModItems.PAPER_PACKAGING_ITEMS.get(id).get();
    }

    private static ItemLike biochemistry(String id) {
        return ModItems.BIOCHEMISTRY_ITEMS.get(id).get();
    }

    private static ItemLike refrigeration(String id) {
        return ModItems.REFRIGERATION_ITEMS.get(id).get();
    }

    private static ItemLike gases(String id) {
        return ModItems.INDUSTRIAL_GASES_ITEMS.get(id).get();
    }

    private static ItemLike fusion(String id) {
        return ModItems.FUSION_FUEL_ITEMS.get(id).get();
    }

    private static ItemLike helium3(String id) {
        return ModItems.HELIUM3_EXTRACTION_ITEMS.get(id).get();
    }

    private static ItemLike superalloy(String id) {
        return ModItems.SUPERALLOY_ITEMS.get(id).get();
    }

    private static ItemLike water(String id) {
        return ModItems.INDUSTRIAL_WATER_TREATMENT_ITEMS.get(id).get();
    }

    private static ItemLike catalyst(String id) {
        return ModItems.INDUSTRIAL_CATALYSIS_ITEMS.get(id).get();
    }

    private static ItemLike plastic(String id) {
        return ModItems.PLASTIC_PROCESSING_ITEMS.get(id).get();
    }

    private static ItemLike rubberProcessing(String id) {
        return ModItems.RUBBER_PROCESSING_ITEMS.get(id).get();
    }

    private static ItemLike pneumatic(String id) {
        return ModItems.COMPRESSED_AIR_SYSTEM_ITEMS.get(id).get();
    }

    private static void nativeMetalRecipes(Consumer<FinishedRecipe> consumer) {
        for (NativeMetal metal : NativeMetal.METALS) {
            ItemLike rawOre = ModItems.getRawOre(metal.id());
            ItemLike ingot = ModItems.getIngotItemLike(metal.id());
            ItemLike rawBlock = ModBlocks.RAW_BLOCKS.get(metal.id()).get();

            SimpleCookingRecipeBuilder.smelting(Ingredient.of(rawOre), RecipeCategory.MISC, ingot, 0.7F, 200)
                    .unlockedBy("has_raw_" + metal.id(), has(rawOre))
                    .save(consumer, UltraTech.id(metal.id() + "_ingot_from_smelting_raw_" + metal.id()));
            SimpleCookingRecipeBuilder.blasting(Ingredient.of(rawOre), RecipeCategory.MISC, ingot, 0.7F, 100)
                    .unlockedBy("has_raw_" + metal.id(), has(rawOre))
                    .save(consumer, UltraTech.id(metal.id() + "_ingot_from_blasting_raw_" + metal.id()));

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, rawBlock)
                    .pattern("RRR")
                    .pattern("RRR")
                    .pattern("RRR")
                    .define('R', rawOre)
                    .unlockedBy("has_raw_" + metal.id(), has(rawOre))
                    .save(consumer, UltraTech.id("raw_" + metal.id() + "_block"));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, rawOre, 9)
                    .requires(rawBlock)
                    .unlockedBy("has_raw_" + metal.id() + "_block", has(rawBlock))
                    .save(consumer, UltraTech.id("raw_" + metal.id() + "_from_block"));
        }
    }

    private static void circuitRecipes(Consumer<FinishedRecipe> consumer) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.getIngotItemLike("silicon")),
                        RecipeCategory.MISC, ModItems.SILICON_WAFER.get(), 0.2F, 120)
                .unlockedBy("has_silicon_ingot", has(ModItems.getIngotItemLike("silicon")))
                .save(consumer, UltraTech.id("silicon_wafer_from_smelting_silicon"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PHOTORESIST.get(), 4)
                .requires(Items.SLIME_BALL)
                .requires(Items.GLOWSTONE_DUST)
                .requires(ModItems.COAL_DUST.get())
                .unlockedBy("has_glowstone_dust", has(Items.GLOWSTONE_DUST))
                .save(consumer, UltraTech.id("photoresist"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ETCHING_SOLUTION.get(), 10)
                .requires(ModItems.PHOTORESIST.get())
                .requires(ModItems.COPPER_DUST.get())
                .requires(Items.REDSTONE)
                .unlockedBy("has_photoresist", has(ModItems.PHOTORESIST.get()))
                .save(consumer, UltraTech.id("etching_solution_batch"));

        for (int i = 0; i < CircuitTier.TIERS.size(); i++) {
            CircuitTier tier = CircuitTier.TIERS.get(i);
            ItemLike wire = tier.stage() >= 17 ? ModItems.GOLD_WIRE.get() : ModItems.COPPER_WIRE.get();
            ItemLike stageAnchor = i == 0
                    ? ModItems.IRON_PLATE.get()
                    : circuit(CircuitTier.TIERS.get(i - 1), CircuitComponent.CPU);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, circuit(tier, CircuitComponent.BLANK_WAFER), 6)
                    .pattern(" W ")
                    .pattern("ESE")
                    .pattern(" W ")
                    .define('W', wire)
                    .define('E', ModItems.ETCHING_SOLUTION.get())
                    .define('S', stageAnchor)
                    .unlockedBy("has_etching_solution", has(ModItems.ETCHING_SOLUTION.get()))
                    .save(consumer, UltraTech.id(tier.id() + "_blank_wafer_batch"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, circuit(tier, CircuitComponent.ETCHED_WAFER))
                    .requires(circuit(tier, CircuitComponent.BLANK_WAFER))
                    .requires(ModItems.PHOTORESIST.get())
                    .requires(ModItems.ETCHING_SOLUTION.get())
                    .unlockedBy("has_" + tier.id() + "_blank_wafer", has(circuit(tier, CircuitComponent.BLANK_WAFER)))
                    .save(consumer, UltraTech.id(tier.id() + "_etched_wafer"));

            chipRecipe(consumer, tier, CircuitComponent.CPU, Items.REDSTONE, Items.QUARTZ);
            chipRecipe(consumer, tier, CircuitComponent.RAM, Items.REDSTONE, Items.LAPIS_LAZULI);
            chipRecipe(consumer, tier, CircuitComponent.IO, Items.REDSTONE, Items.COPPER_INGOT);
            chipRecipe(consumer, tier, CircuitComponent.GPU, Items.REDSTONE, Items.AMETHYST_SHARD);
            chipRecipe(consumer, tier, CircuitComponent.NIC, Items.REDSTONE, Items.ENDER_PEARL);
            chipRecipe(consumer, tier, CircuitComponent.CRYPTO, Items.REDSTONE, Items.PRISMARINE_CRYSTALS);

            if (tier.stage() >= CircuitComponent.NPU.introducedStage()) {
                chipRecipe(consumer, tier, CircuitComponent.NPU, Items.ECHO_SHARD, Items.LAPIS_LAZULI);
            }
            if (tier.stage() >= CircuitComponent.QPU.introducedStage()) {
                chipRecipe(consumer, tier, CircuitComponent.QPU, Items.ECHO_SHARD, Items.AMETHYST_SHARD);
            }
            if (tier.stage() >= CircuitComponent.TCP.introducedStage()) {
                chipRecipe(consumer, tier, CircuitComponent.TCP, Items.ENDER_EYE, Items.ECHO_SHARD);
            }
            if (tier.stage() >= CircuitComponent.UCC.introducedStage()) {
                chipRecipe(consumer, tier, CircuitComponent.UCC, Items.NETHER_STAR, Items.ECHO_SHARD);
            }
        }
    }

    private static void chipRecipe(Consumer<FinishedRecipe> consumer, CircuitTier tier, CircuitComponent component,
                                   ItemLike catalystA, ItemLike catalystB) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, circuit(tier, component))
                .pattern("ABA")
                .pattern("CEC")
                .pattern("ABA")
                .define('A', catalystA)
                .define('B', catalystB)
                .define('C', ModItems.ETCHING_SOLUTION.get())
                .define('E', circuit(tier, CircuitComponent.ETCHED_WAFER))
                .unlockedBy("has_" + tier.id() + "_etched_wafer", has(circuit(tier, CircuitComponent.ETCHED_WAFER)))
                .save(consumer, UltraTech.id(tier.id() + "_" + component.suffix()));
    }

    private static ItemLike circuit(CircuitTier tier, CircuitComponent component) {
        return ModItems.CIRCUIT_ITEMS.get(tier.id()).get(component).get();
    }

    private static void powerCoreRecipes(Consumer<FinishedRecipe> consumer) {
        for (PowerCoreType type : PowerCoreType.TYPES) {
            for (PowerLevel level : PowerLevel.values()) {
                String tierId = type.circuitTier().id();
                ItemLike circuit = circuit(type.circuitTier(), CircuitComponent.CPU);
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, powerCore(type, level))
                        .pattern("HCH")
                        .pattern("WMW")
                        .pattern("HCH")
                        .define('H', futureComponentTag("casings", tierId))
                        .define('W', futureComponentTag("coils", tierId))
                        .define('M', futureComponentTag("magnetic_cores", tierId))
                        .define('C', circuit)
                        .unlockedBy("has_" + tierId + "_cpu", has(circuit))
                        .save(consumer, UltraTech.id(type.itemName(level)));
            }
        }
    }

    private static TagKey<Item> futureComponentTag(String family, String tierId) {
        return TagKey.create(Registries.ITEM, UltraTech.id("future/" + family + "/" + tierId));
    }

    private static TagKey<Item> routeMaterialTag(String id) {
        return TagKey.create(Registries.ITEM, UltraTech.id("route_materials/" + id));
    }

    private static ItemLike powerCore(PowerCoreType type, PowerLevel level) {
        return ModItems.POWER_CORE_ITEMS.get(type.id()).get(level).get();
    }

    private static void galliumMaterialRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike galliumIngot = ModItems.getIngotItemLike("gallium");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, galliumIngot)
                .pattern("NNN")
                .pattern("NNN")
                .pattern("NNN")
                .define('N', ModItems.GALLIUM_NUGGET.get())
                .unlockedBy("has_gallium_nugget", has(ModItems.GALLIUM_NUGGET.get()))
                .save(consumer, UltraTech.id("gallium_ingot_from_nuggets"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GALLIUM_NUGGET.get(), 9)
                .requires(galliumIngot)
                .unlockedBy("has_gallium_ingot", has(galliumIngot))
                .save(consumer, UltraTech.id("gallium_nuggets_from_ingot"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GALLIUM_PLATE.get(), 2)
                .pattern("II")
                .define('I', galliumIngot)
                .unlockedBy("has_gallium_ingot", has(galliumIngot))
                .save(consumer, UltraTech.id("gallium_plate"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GALLIUM_ROD.get(), 2)
                .pattern("I")
                .pattern("I")
                .define('I', galliumIngot)
                .unlockedBy("has_gallium_ingot", has(galliumIngot))
                .save(consumer, UltraTech.id("gallium_rod"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GALLIUM_WIRE.get(), 3)
                .pattern("P")
                .pattern("P")
                .define('P', ModItems.GALLIUM_PLATE.get())
                .unlockedBy("has_gallium_plate", has(ModItems.GALLIUM_PLATE.get()))
                .save(consumer, UltraTech.id("gallium_wire"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GALLIUM_FOIL.get(), 4)
                .requires(ModItems.GALLIUM_PLATE.get())
                .unlockedBy("has_gallium_plate", has(ModItems.GALLIUM_PLATE.get()))
                .save(consumer, UltraTech.id("gallium_foil"));
    }

    private static void casingRecipes(Consumer<FinishedRecipe> consumer) {
        for (CasingMaterial material : CasingMaterial.MATERIALS) {
            for (CasingFunction function : CasingFunction.values()) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, casing(material, function), 8)
                        .pattern("PSP")
                        .pattern("SRS")
                        .pattern("PSP")
                        .define('P', futureComponentTag("plates", material.id()))
                        .define('S', futureComponentTag("screws", material.id()))
                        .define('R', futureComponentTag("sealing_rings", material.id()))
                        .unlockedBy("has_" + material.id() + "_plate_tag", has(futureComponentTag("plates", material.id())))
                        .save(consumer, UltraTech.id(function.itemName(material) + "_batch"));
            }
        }

        for (StructureFrameTier tier : StructureFrameTier.TIERS) {
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, structureFrame(tier))
                    .pattern("CGC")
                    .pattern("R R")
                    .pattern("CGC")
                    .define('C', casing(tier.material(), tier.casingFunction()))
                    .define('G', futureComponentTag("gears", tier.material().id()))
                    .define('R', futureComponentTag("rods", tier.material().id()))
                    .unlockedBy("has_" + tier.casingFunction().itemName(tier.material()), has(casing(tier.material(), tier.casingFunction())))
                    .save(consumer, UltraTech.id(tier.itemName()));
        }
    }

    private static ItemLike casing(CasingMaterial material, CasingFunction function) {
        return ModItems.CASING_ITEMS.get(material.id()).get(function).get();
    }

    private static ItemLike structureFrame(StructureFrameTier tier) {
        return ModItems.STRUCTURE_FRAME_ITEMS.get(tier.id()).get();
    }

    private static void electromagneticRecipes(Consumer<FinishedRecipe> consumer) {
        for (WindingInsulation insulation : WindingInsulation.INSULATIONS) {
            for (int layer = WindingInsulation.MIN_LAYERS; layer <= WindingInsulation.MAX_LAYERS; layer++) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, winding(layer, insulation))
                        .pattern("IWI")
                        .pattern("WWW")
                        .pattern("IWI")
                        .define('W', futureComponentTag("wire_bundles", "copper"))
                        .define('I', futureComponentTag("insulations", insulation.id()))
                        .unlockedBy("has_copper_wire_bundle", has(futureComponentTag("wire_bundles", "copper")))
                        .save(consumer, UltraTech.id(insulation.itemName(layer)));
            }
        }

        for (MagneticCoreMaterial material : MagneticCoreMaterial.MATERIALS) {
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, magneticCore(material))
                    .pattern("MMM")
                    .pattern("M M")
                    .pattern("MMM")
                    .define('M', futureComponentTag("magnetic_core_materials", material.id()))
                    .unlockedBy("has_" + material.id() + "_core_material", has(futureComponentTag("magnetic_core_materials", material.id())))
                    .save(consumer, UltraTech.id(material.itemName()));
        }

        for (CoilMaterial material : CoilMaterial.MATERIALS) {
            WindingInsulation insulation = windingFor(material);
            for (CoilForm form : CoilForm.FORMS) {
                int windingLayer = Math.min(WindingInsulation.MAX_LAYERS, Math.max(WindingInsulation.MIN_LAYERS, form.patternSeed()));
                MagneticCoreMaterial core = MagneticCoreMaterial.MATERIALS.get((form.patternSeed() - 1) % MagneticCoreMaterial.MATERIALS.size());
                TagKey<Item> primary = coilPrimaryTag(material);
                TagKey<Item> secondary = coilSecondaryTag(material);
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, coil(material, form))
                        .pattern("WRW")
                        .pattern("CMC")
                        .pattern("WRW")
                        .define('W', winding(windingLayer, insulation))
                        .define('R', secondary)
                        .define('C', magneticCore(core))
                        .define('M', primary)
                        .unlockedBy("has_" + material.id() + "_coil_primary", has(primary))
                        .save(consumer, UltraTech.id(material.itemName(form)));
            }
        }
    }

    private static WindingInsulation windingFor(CoilMaterial material) {
        WindingInsulation selected = WindingInsulation.INSULATIONS.get(0);
        for (WindingInsulation insulation : WindingInsulation.INSULATIONS) {
            if (insulation.stage() <= material.stage()) {
                selected = insulation;
            }
        }
        return selected;
    }

    private static TagKey<Item> coilPrimaryTag(CoilMaterial material) {
        return switch (material.recipeFamily()) {
            case BASIC -> futureComponentTag("wire_bundles", material.id());
            case SUPERCONDUCTING -> futureComponentTag("alloys", material.id());
            case QUANTUM -> futureComponentTag("ingots", "shadow");
            case VOID -> futureComponentTag("alloys", "void");
        };
    }

    private static TagKey<Item> coilSecondaryTag(CoilMaterial material) {
        return switch (material.recipeFamily()) {
            case BASIC -> futureComponentTag("insulations", "rubber");
            case SUPERCONDUCTING -> futureComponentTag("coolants", "liquid_helium");
            case QUANTUM -> futureComponentTag("crystals", "void");
            case VOID -> futureComponentTag("crystals", "spacetime");
        };
    }

    private static ItemLike coil(CoilMaterial material, CoilForm form) {
        return ModItems.COIL_ITEMS.get(material.id()).get(form).get();
    }

    private static ItemLike winding(int layer, WindingInsulation insulation) {
        return ModItems.WINDING_ITEMS.get(layer).get(insulation.id()).get();
    }

    private static ItemLike magneticCore(MagneticCoreMaterial material) {
        return ModItems.MAGNETIC_CORE_ITEMS.get(material.id()).get();
    }

    private static void mechanicalPartRecipes(Consumer<FinishedRecipe> consumer) {
        for (FastenerMaterial material : FastenerMaterial.MATERIALS) {
            for (FastenerType type : FastenerType.TYPES) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, fastener(material, type), 8)
                        .pattern(" M ")
                        .pattern("RFR")
                        .pattern(" M ")
                        .define('M', futureComponentTag("plates", material.id()))
                        .define('R', futureComponentTag("rods", material.id()))
                        .define('F', futureComponentTag("forming_dies", type.id()))
                        .unlockedBy("has_" + material.id() + "_plate_tag", has(futureComponentTag("plates", material.id())))
                        .save(consumer, UltraTech.id(material.itemName(type) + "_batch"));
            }
        }

        for (SealMaterial material : SealMaterial.MATERIALS) {
            for (PressureLevel pressureLevel : PressureLevel.LEVELS) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, seal(material, pressureLevel), 4)
                        .pattern("MPM")
                        .pattern("P P")
                        .pattern("MPM")
                        .define('M', futureComponentTag("seal_materials", material.id()))
                        .define('P', futureComponentTag("pressure_frames", pressureLevel.id()))
                        .unlockedBy("has_" + material.id() + "_seal_material", has(futureComponentTag("seal_materials", material.id())))
                        .save(consumer, UltraTech.id(material.itemName(pressureLevel) + "_batch"));
            }
        }

        for (ConnectorVariant variant : ConnectorVariant.VARIANTS) {
            PressureLevel pressureLevel = PressureLevel.LEVELS.get(Math.max(0, Math.min(PressureLevel.LEVELS.size() - 1, variant.tier() - 1)));
            SealMaterial sealMaterial = SealMaterial.MATERIALS.get(Math.max(0, Math.min(SealMaterial.MATERIALS.size() - 1, variant.tier() + 2)));
            FastenerMaterial fastenerMaterial = FastenerMaterial.MATERIALS.get(Math.max(0, Math.min(FastenerMaterial.MATERIALS.size() - 1, variant.tier() + 1)));
            ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, connector(variant))
                    .pattern("FSF")
                    .pattern("CMC")
                    .pattern("FSF")
                    .define('F', fastener(fastenerMaterial, FastenerType.TYPES.get(0)))
                    .define('S', seal(sealMaterial, pressureLevel))
                    .define('M', futureComponentTag("connector_housings", variant.family().suffix()))
                    .unlockedBy("has_" + sealMaterial.id() + "_seal", has(seal(sealMaterial, pressureLevel)));
            if (variant.family() == ConnectorFamily.PIPE) {
                builder.define('C', futureComponentTag("pipes", pressureLevel.id()));
            } else if (variant.family() == ConnectorFamily.CABLE) {
                builder.define('C', futureComponentTag("cables", variant.id()));
            } else {
                builder.define('C', futureComponentTag("fluid_channels", variant.id()));
            }
            builder.save(consumer, UltraTech.id(variant.itemName()));
        }
    }

    private static ItemLike fastener(FastenerMaterial material, FastenerType type) {
        return ModItems.FASTENER_ITEMS.get(material.id()).get(type).get();
    }

    private static ItemLike seal(SealMaterial material, PressureLevel pressureLevel) {
        return ModItems.SEAL_ITEMS.get(material.id()).get(pressureLevel).get();
    }

    private static ItemLike connector(ConnectorVariant variant) {
        return ModItems.CONNECTOR_ITEMS.get(variant.itemName()).get();
    }

    private static void materialComponentRecipes(Consumer<FinishedRecipe> consumer) {
        for (NativeMetal metal : NativeMetal.METALS) {
            materialPartRecipes(consumer, metal.id());
        }
        for (AlloyMaterial alloy : AlloyMaterial.ALLOYS) {
            materialPartRecipes(consumer, alloy.id());
        }
    }

    private static void materialPartRecipes(Consumer<FinishedRecipe> consumer, String materialId) {
        ItemLike ingot = materialComponent(materialId, AlloyComponent.INGOT);
        ItemLike block = ModBlocks.MATERIAL_BLOCKS.get(materialId).get();
        ItemLike plate = materialComponent(materialId, AlloyComponent.PLATE);
        ItemLike rod = materialComponent(materialId, AlloyComponent.ROD);
        ItemLike gear = materialComponent(materialId, AlloyComponent.GEAR);
        ItemLike screw = materialComponent(materialId, AlloyComponent.SCREW);
        ItemLike ring = materialComponent(materialId, AlloyComponent.RING);
        ItemLike casing = materialComponent(materialId, AlloyComponent.CASING);
        ItemLike cable = materialComponent(materialId, AlloyComponent.CABLE);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, block)
                .pattern("III")
                .pattern("III")
                .pattern("III")
                .define('I', ingot)
                .unlockedBy("has_" + materialId + "_ingot", has(ingot))
                .save(consumer, UltraTech.id(materialId + "_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ingot, 9)
                .requires(block)
                .unlockedBy("has_" + materialId + "_block", has(block))
                .save(consumer, UltraTech.id(materialId + "_ingot_from_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, plate, 2)
                .pattern("II")
                .define('I', ingot)
                .unlockedBy("has_" + materialId + "_ingot", has(ingot))
                .save(consumer, UltraTech.id("component_" + materialId + "_plate"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, rod, 2)
                .pattern("I")
                .pattern("I")
                .define('I', ingot)
                .unlockedBy("has_" + materialId + "_ingot", has(ingot))
                .save(consumer, UltraTech.id("component_" + materialId + "_rod"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, gear)
                .pattern(" P ")
                .pattern("PIP")
                .pattern(" P ")
                .define('P', plate)
                .define('I', ingot)
                .unlockedBy("has_" + materialId + "_plate", has(plate))
                .save(consumer, UltraTech.id("component_" + materialId + "_gear"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, screw, 4)
                .requires(rod)
                .unlockedBy("has_" + materialId + "_rod", has(rod))
                .save(consumer, UltraTech.id("component_" + materialId + "_screw"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ring, 2)
                .pattern(" P ")
                .pattern("P P")
                .pattern(" P ")
                .define('P', plate)
                .unlockedBy("has_" + materialId + "_plate", has(plate))
                .save(consumer, UltraTech.id("component_" + materialId + "_ring"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, casing, 4)
                .pattern("PSP")
                .pattern("R R")
                .pattern("PSP")
                .define('P', plate)
                .define('S', screw)
                .define('R', ring)
                .unlockedBy("has_" + materialId + "_plate", has(plate))
                .save(consumer, UltraTech.id("component_" + materialId + "_casing"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cable, 4)
                .pattern("RPR")
                .pattern("PPP")
                .pattern("RPR")
                .define('P', plate)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_" + materialId + "_plate", has(plate))
                .save(consumer, UltraTech.id("component_" + materialId + "_cable"));
    }

    private static ItemLike materialComponent(String materialId, AlloyComponent component) {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get(materialId).get(component).get();
    }

    private static void technicalComponentRecipes(Consumer<FinishedRecipe> consumer) {
        for (TechnicalComponent component : TechnicalComponent.COMPONENTS) {
            String tierId = technicalTier(component.stage());
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, technicalComponent(component))
                    .pattern("PCP")
                    .pattern("SRS")
                    .pattern("PWP")
                    .define('P', futureComponentTag("plates", technicalMaterial(component.stage())))
                    .define('C', circuit(CircuitTier.TIERS.stream()
                            .filter(tier -> tier.id().equals(tierId))
                            .findFirst()
                            .orElse(CircuitTier.TIERS.get(0)), CircuitComponent.CPU))
                    .define('S', futureComponentTag("sensors", component.family()))
                    .define('R', Items.REDSTONE)
                    .define('W', futureComponentTag("cables", technicalMaterial(component.stage())))
                    .unlockedBy("has_redstone", has(Items.REDSTONE))
                    .save(consumer, UltraTech.id(component.id()));
        }
    }

    private static String technicalTier(int stage) {
        if (stage >= 30) return "cosmic";
        if (stage >= 28) return "spacetime";
        if (stage >= 25) return "singularity";
        if (stage >= 20) return "ultimate";
        if (stage >= 17) return "elite";
        if (stage >= 9) return "advanced";
        return "basic";
    }

    private static String technicalMaterial(int stage) {
        if (stage >= 30) return "cosmic_alloy";
        if (stage >= 28) return "quantum_alloy";
        if (stage >= 25) return "shadow_alloy";
        if (stage >= 20) return "titanium_alloy";
        if (stage >= 17) return "stainless_steel";
        if (stage >= 9) return "steel";
        return "copper";
    }

    private static ItemLike technicalComponent(TechnicalComponent component) {
        return ModItems.TECHNICAL_COMPONENT_ITEMS.get(component.id()).get();
    }

    private static void endgameEquipmentRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike alloy = ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_alloy").get();
        ItemLike casing = ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_casing").get();
        ItemLike circuit = ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_circuit_board").get();
        ItemLike coil = ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_coil").get();
        ItemLike frame = ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_frame").get();
        ItemLike ring = ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_ring").get();
        ItemLike cable = ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_cable").get();
        ItemLike spacetimeCrystal = ModItems.ENDGAME_TECH_ITEMS.get("endgame_spacetime_crystal").get();

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.NIHILITY_HELMET.get())
                .pattern("ACA")
                .pattern("R R")
                .define('A', alloy)
                .define('C', circuit)
                .define('R', ring)
                .unlockedBy("has_nihility_alloy", has(alloy))
                .save(consumer, UltraTech.id("nihility_helmet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.NIHILITY_CHESTPLATE.get())
                .pattern("A A")
                .pattern("CFC")
                .pattern("ARA")
                .define('A', alloy)
                .define('C', casing)
                .define('F', frame)
                .define('R', ring)
                .unlockedBy("has_nihility_casing", has(casing))
                .save(consumer, UltraTech.id("nihility_chestplate"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.NIHILITY_LEGGINGS.get())
                .pattern("AFA")
                .pattern("C C")
                .pattern("R R")
                .define('A', alloy)
                .define('F', frame)
                .define('C', casing)
                .define('R', ring)
                .unlockedBy("has_nihility_frame", has(frame))
                .save(consumer, UltraTech.id("nihility_leggings"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.NIHILITY_BOOTS.get())
                .pattern("R R")
                .pattern("A A")
                .pattern("C C")
                .define('R', ring)
                .define('A', alloy)
                .define('C', casing)
                .unlockedBy("has_nihility_ring", has(ring))
                .save(consumer, UltraTech.id("nihility_boots"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.NIHILITY_SWORD.get())
                .pattern("A")
                .pattern("X")
                .pattern("F")
                .define('A', alloy)
                .define('X', spacetimeCrystal)
                .define('F', frame)
                .unlockedBy("has_nihility_alloy", has(alloy))
                .save(consumer, UltraTech.id("nihility_sword"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.NIHILITY_PICKAXE.get())
                .pattern("AXA")
                .pattern(" C ")
                .pattern(" F ")
                .define('A', alloy)
                .define('X', spacetimeCrystal)
                .define('C', cable)
                .define('F', frame)
                .unlockedBy("has_nihility_alloy", has(alloy))
                .save(consumer, UltraTech.id("nihility_pickaxe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.NIHILITY_AXE.get())
                .pattern("AX")
                .pattern("AF")
                .pattern(" C")
                .define('A', alloy)
                .define('X', spacetimeCrystal)
                .define('F', frame)
                .define('C', cable)
                .unlockedBy("has_nihility_alloy", has(alloy))
                .save(consumer, UltraTech.id("nihility_axe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.NIHILITY_SHOVEL.get())
                .pattern("A")
                .pattern("X")
                .pattern("C")
                .define('A', alloy)
                .define('X', spacetimeCrystal)
                .define('C', cable)
                .unlockedBy("has_nihility_alloy", has(alloy))
                .save(consumer, UltraTech.id("nihility_shovel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.NIHILITY_HOE.get())
                .pattern("AX")
                .pattern(" F")
                .pattern(" C")
                .define('A', alloy)
                .define('X', coil)
                .define('F', frame)
                .define('C', cable)
                .unlockedBy("has_nihility_coil", has(coil))
                .save(consumer, UltraTech.id("nihility_hoe"));
    }

    private static void maintenanceWrenchRecipes(Consumer<FinishedRecipe> consumer) {
        maintenanceWrenchRecipe(consumer, "copper", "copper");
        maintenanceWrenchRecipe(consumer, "steel", "steel");
        maintenanceWrenchRecipe(consumer, "titanium_alloy", "titanium");
        maintenanceWrenchRecipe(consumer, "tungsten_steel", "tungsten");
        maintenanceWrenchRecipe(consumer, "shadow_alloy", "shadow_alloy");
        maintenanceWrenchRecipe(consumer, "quantum_alloy", "quantum_alloy");
        maintenanceWrenchRecipe(consumer, "spacetime_alloy", "spacetime_alloy");
        maintenanceWrenchRecipe(consumer, "cosmic_alloy", "cosmic_alloy");
        maintenanceWrenchRecipe(consumer, "nihility_alloy", "nihility_alloy");
    }

    private static void maintenanceWrenchRecipe(Consumer<FinishedRecipe> consumer, String componentMaterial, String wrenchMaterial) {
        ItemLike output = ModItems.MAINTENANCE_WRENCH_ITEMS.get(wrenchMaterial).get();
        ItemLike plate = ModItems.MATERIAL_COMPONENT_ITEMS.get(componentMaterial).get(AlloyComponent.PLATE).get();
        ItemLike rod = ModItems.MATERIAL_COMPONENT_ITEMS.get(componentMaterial).get(AlloyComponent.ROD).get();
        ItemLike screw = ModItems.MATERIAL_COMPONENT_ITEMS.get(componentMaterial).get(AlloyComponent.SCREW).get();
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, output)
                .pattern("S S")
                .pattern(" R ")
                .pattern(" P ")
                .define('S', screw)
                .define('R', rod)
                .define('P', plate)
                .unlockedBy("has_" + componentMaterial + "_plate", has(plate))
                .save(consumer, UltraTech.id(wrenchMaterial + "_wrench"));
    }

    private static void metalWireRecipes(Consumer<FinishedRecipe> consumer) {
        for (NativeMetal metal : NativeMetal.METALS) {
            if (metal.id().equals("gallium")) {
                continue;
            }
            ItemLike output = ModItems.wire(metal.id());
            ItemLike ingot = ModItems.getIngotItemLike(metal.id());
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, output, 4)
                    .pattern("I")
                    .pattern("I")
                    .define('I', ingot)
                    .unlockedBy("has_" + metal.id() + "_ingot", has(ingot))
                    .save(consumer, UltraTech.id(metal.id() + "_wire"));
        }
        for (AlloyMaterial alloy : AlloyMaterial.ALLOYS) {
            ItemLike output = ModItems.wire(alloy.id());
            ItemLike ingot = ModItems.MATERIAL_COMPONENT_ITEMS.get(alloy.id()).get(AlloyComponent.INGOT).get();
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, output, 4)
                    .pattern("I")
                    .pattern("I")
                    .define('I', ingot)
                    .unlockedBy("has_" + alloy.id() + "_ingot", has(ingot))
                    .save(consumer, UltraTech.id(alloy.id() + "_wire"));
        }
    }

    private static void conduitItemRecipes(Consumer<FinishedRecipe> consumer) {
        for (ConduitTier tier : ConduitTier.TIERS) {
            Map<String, net.minecraftforge.registries.RegistryObject<Item>> tierItems = ModItems.CONDUIT_ITEMS.get(tier.id());
            if (tierItems == null || !tierItems.containsKey(ConduitKind.STRAIN.id())) {
                continue;
            }
            ItemLike output = tierItems.get(ConduitKind.STRAIN.id()).get();
            if (tier.id().equals("wooden")) {
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, output, 8)
                        .pattern("SWS")
                        .pattern("WGW")
                        .pattern("SWS")
                        .define('S', Items.STICK)
                        .define('W', ItemTags.PLANKS)
                        .define('G', ModItems.WOODEN_GEAR.get())
                        .unlockedBy("has_wooden_gear", has(ModItems.WOODEN_GEAR.get()))
                        .save(consumer, UltraTech.id(ConduitKind.STRAIN.itemName(tier)));
                continue;
            }
            ItemLike wire = conduitWire(tier);
            ItemLike gear = tier.id().equals("copper") ? ModItems.WOODEN_GEAR.get() : ModItems.MATERIAL_COMPONENT_ITEMS.get("bronze").get(AlloyComponent.GEAR).get();
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, output, 8)
                    .pattern(" W ")
                    .pattern("WGW")
                    .pattern(" W ")
                    .define('W', wire)
                    .define('G', gear)
                    .unlockedBy("has_" + tier.id() + "_wire", has(wire))
                    .save(consumer, UltraTech.id(ConduitKind.STRAIN.itemName(tier)));
        }
    }

    private static ItemLike conduitWire(ConduitTier tier) {
        return switch (tier.id()) {
            case "copper" -> ModItems.wire("copper");
            case "steel" -> ModItems.wire("steel");
            case "tungsten" -> ModItems.wire("tungsten");
            case "quantum" -> ModItems.wire("quantum_alloy");
            case "nihility" -> ModItems.wire("nihility_alloy");
            default -> ModItems.wire("copper");
        };
    }

    private static void computeResearchRecipes(Consumer<FinishedRecipe> consumer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.RESEARCH_TERMINAL.get())
                .pattern("SGS")
                .pattern("CDC")
                .pattern("SHS")
                .define('S', ModItems.IRON_PLATE.get())
                .define('G', ModItems.TECHNICAL_COMPONENT_ITEMS.get("led_panel").get())
                .define('C', circuit(CircuitTier.TIERS.get(0), CircuitComponent.CPU))
                .define('D', ModItems.TECHNICAL_COMPONENT_ITEMS.get("relay_logic_controller").get())
                .define('H', ModItems.TECHNICAL_COMPONENT_ITEMS.get("copper_heat_sink").get())
                .unlockedBy("has_basic_cpu", has(circuit(CircuitTier.TIERS.get(0), CircuitComponent.CPU)))
                .save(consumer, UltraTech.id("research_terminal"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.COMPUTE_BROADCAST_TERMINAL.get())
                .pattern("SAS")
                .pattern("CRC")
                .pattern("SWS")
                .define('S', ModItems.IRON_PLATE.get())
                .define('A', ModItems.TECHNICAL_COMPONENT_ITEMS.get("hall_magnetic_field_sensor").get())
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .define('R', ModItems.TECHNICAL_COMPONENT_ITEMS.get("relay_logic_controller").get())
                .define('W', ModItems.wire("copper"))
                .unlockedBy("has_basic_circuit", has(ModItems.BASIC_CIRCUIT.get()))
                .save(consumer, UltraTech.id("compute_broadcast_terminal"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.INFERENCE_COMPUTE_TERMINAL.get())
                .pattern("SPS")
                .pattern("CBC")
                .pattern("SHS")
                .define('S', ModItems.IRON_PLATE.get())
                .define('P', computeProcessor(ComputeTier.TIERS.get(0)))
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .define('B', computeStorage(ComputeTier.TIERS.get(0)))
                .define('H', ModItems.TECHNICAL_COMPONENT_ITEMS.get("copper_heat_sink").get())
                .unlockedBy("has_basic_compute_processor", has(computeProcessor(ComputeTier.TIERS.get(0))))
                .save(consumer, UltraTech.id("inference_compute_terminal"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLANETARY_PROBE.get())
                .pattern("ARA")
                .pattern("CNC")
                .pattern("SWS")
                .define('A', ModItems.TECHNICAL_COMPONENT_ITEMS.get("piezoelectric_acceleration_sensor").get())
                .define('R', researchData(24))
                .define('C', ModItems.ADVANCED_CIRCUIT.get())
                .define('N', ModItems.SPACECRAFT_NAVIGATION_CORE.get())
                .define('S', ModItems.STEEL_PLATE.get())
                .define('W', ModItems.wire("silver"))
                .unlockedBy("has_stage_24_research_data", has(researchData(24)))
                .save(consumer, UltraTech.id("planetary_probe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PROBE_LAUNCH_TERMINAL.get())
                .pattern("SNS")
                .pattern("CLC")
                .pattern("SWS")
                .define('S', ModItems.STEEL_PLATE.get())
                .define('N', ModItems.SPACECRAFT_NAVIGATION_CORE.get())
                .define('C', ModItems.ADVANCED_CIRCUIT.get())
                .define('L', ModItems.TECHNICAL_COMPONENT_ITEMS.get("relay_logic_controller").get())
                .define('W', ModItems.wire("silver"))
                .unlockedBy("has_planetary_probe", has(ModItems.PLANETARY_PROBE.get()))
                .save(consumer, UltraTech.id("probe_launch_terminal"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PROBE_MONITOR_TERMINAL.get())
                .pattern("SGS")
                .pattern("CMC")
                .pattern("SWS")
                .define('S', ModItems.STEEL_PLATE.get())
                .define('G', Items.GLASS_PANE)
                .define('C', ModItems.BASIC_CIRCUIT.get())
                .define('M', ModItems.TECHNICAL_COMPONENT_ITEMS.get("led_panel").get())
                .define('W', ModItems.wire("copper"))
                .unlockedBy("has_planetary_probe", has(ModItems.PLANETARY_PROBE.get()))
                .save(consumer, UltraTech.id("probe_monitor_terminal"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.PROBE_TRANSCEIVER_TERMINAL.get())
                .pattern("SAS")
                .pattern("CRC")
                .pattern("SWS")
                .define('S', ModItems.STEEL_PLATE.get())
                .define('A', ModItems.TECHNICAL_COMPONENT_ITEMS.get("hall_magnetic_field_sensor").get())
                .define('C', ModItems.ADVANCED_CIRCUIT.get())
                .define('R', ModItems.TECHNICAL_COMPONENT_ITEMS.get("relay_logic_controller").get())
                .define('W', ModItems.wire("silver"))
                .unlockedBy("has_planetary_probe", has(ModItems.PLANETARY_PROBE.get()))
                .save(consumer, UltraTech.id("probe_transceiver_terminal"));

        for (int i = 0; i < ComputeTier.TIERS.size(); i++) {
            ComputeTier tier = ComputeTier.TIERS.get(i);
            CircuitTier circuitTier = circuitTierForCompute(tier);
            ItemLike cpu = circuit(circuitTier, CircuitComponent.CPU);
            ItemLike etchedWafer = circuit(circuitTier, CircuitComponent.ETCHED_WAFER);
            ItemLike blankWafer = circuit(circuitTier, CircuitComponent.BLANK_WAFER);
            ItemLike ram = circuit(circuitTier, CircuitComponent.RAM);
            ItemLike processorCore = i == 0 ? cpu : computeProcessor(ComputeTier.TIERS.get(i - 1));
            ItemLike tierWire = computeWire(tier);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, computeProcessor(tier))
                    .pattern("EEE")
                    .pattern("EWP")
                    .pattern("EBE")
                    .define('E', etchedWafer)
                    .define('W', tierWire)
                    .define('P', processorCore)
                    .define('B', blankWafer)
                    .unlockedBy("has_" + computeWireMaterial(tier) + "_wire", has(tierWire))
                    .save(consumer, UltraTech.id(tier.processorItemName()));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, computeStorage(tier))
                    .pattern("RBS")
                    .pattern("RWR")
                    .pattern("RSR")
                    .define('R', ram)
                    .define('B', blankWafer)
                    .define('S', ModItems.SILICON_WAFER.get())
                    .define('W', tierWire)
                    .unlockedBy("has_" + tier.processorItemName(), has(computeProcessor(tier)))
                    .save(consumer, UltraTech.id(tier.storageItemName()));
        }

        for (int i = 1; i < ComputeTier.TIERS.size(); i++) {
            ComputeTier tier = ComputeTier.TIERS.get(i);
            ComputeTier previous = ComputeTier.TIERS.get(i - 1);
            CircuitTier circuitTier = circuitTierForCompute(tier);
            ItemLike processor = computeProcessor(tier);
            ItemLike storage = computeStorage(tier);
            ItemLike previousTerminal = ModBlocks.RESEARCH_TERMINAL_BLOCKS.get(previous.id()).get();
            TagKey<Item> casing = futureComponentTag("casings", computeMaterial(tier));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RESEARCH_TERMINAL_UPGRADE_MODULES.get(tier.id()).get())
                    .pattern("CPC")
                    .pattern("RTR")
                    .pattern("CSC")
                    .define('C', casing)
                    .define('P', processor)
                    .define('T', previousTerminal)
                    .define('R', researchData(Math.max(1, previous.stage())))
                    .define('S', storage)
                    .unlockedBy("has_" + previous.id() + "_research_terminal", has(previousTerminal))
                    .save(consumer, UltraTech.id(tier.id() + "_research_terminal_upgrade_module"));
        }

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RESEARCH_SHARE_CHIP.get())
                .pattern("SCS")
                .pattern("QRQ")
                .pattern("SCS")
                .define('S', ModItems.ENDGAME_TECH_ITEMS.get("endgame_spacetime_crystal").get())
                .define('C', ModItems.CIRCUIT_ITEMS.get("cosmic").get(CircuitComponent.UCC).get())
                .define('Q', ModItems.ENDGAME_TECH_ITEMS.get("endgame_quantum_circuit_board").get())
                .define('R', researchData(29))
                .unlockedBy("has_stage_29_research_data", has(researchData(29)))
                .save(consumer, UltraTech.id("research_share_chip"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RESEARCH_PURGE_CHIP.get())
                .pattern("NVN")
                .pattern("CRC")
                .pattern("NVN")
                .define('N', ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_quintessence").get())
                .define('V', ModItems.ENDGAME_TECH_ITEMS.get("endgame_nihility_circuit_board").get())
                .define('C', ModItems.MATERIAL_COMPONENT_ITEMS.get("nihility_alloy").get(AlloyComponent.CASING).get())
                .define('R', researchData(30))
                .unlockedBy("has_stage_30_research_data", has(researchData(30)))
                .save(consumer, UltraTech.id("research_purge_chip"));
    }

    private static void stageMachineRecipes(Consumer<FinishedRecipe> consumer) {
        ItemLike previousMachine = ModBlocks.STAGE_MACHINES.get("animal_power_millstone").get();
        for (StageMachine machine : StageMachine.MACHINES) {
            if (machine.id().equals("animal_power_millstone")) {
                continue;
            }
            if (machine.id().equals("water_wheel")) {
                previousMachine = ModBlocks.STAGE_MACHINES.get("water_wheel").get();
                continue;
            }
            if (machine.id().equals("windmill_tower")) {
                previousMachine = ModBlocks.STAGE_MACHINES.get("windmill_tower").get();
                continue;
            }
            if (machine.id().equals("mechanical_gearbox")) {
                previousMachine = ModBlocks.STAGE_MACHINES.get("mechanical_gearbox").get();
                continue;
            }
            if (machine.id().equals("low_pressure_boiler")) {
                previousMachine = ModBlocks.STAGE_MACHINES.get("low_pressure_boiler").get();
                continue;
            }
            if (machine.id().equals("high_pressure_boiler")) {
                previousMachine = ModBlocks.STAGE_MACHINES.get("high_pressure_boiler").get();
                continue;
            }
            if (machine.id().equals("steam_turbine")
                    || machine.id().equals("stirling_engine")
                    || machine.id().equals("piston_combustion_engine")
                    || machine.id().equals("turbo_combustion_engine")
                    || machine.id().equals("gas_turbine")
                    || machine.id().equals("thermoelectric_generator")
                    || machine.id().equals("dc_converter_station")
                    || machine.id().equals("ac_substation_tower")
                    || machine.id().equals("photovoltaic_matrix")
                    || machine.id().equals("solar_thermal_collector")
                    || machine.id().equals("fission_reactor")
                    || machine.id().equals("breeder_reactor")
                    || machine.id().equals("molten_salt_reactor")
                    || machine.id().equals("deuterium_fusion_reactor")
                    || machine.id().equals("helium_fusion_reactor")
                    || machine.id().equals("proton_accelerator")
                    || machine.id().equals("tokamak_ring")
                    || machine.id().equals("laser_fusion_chamber")
                    || machine.id().equals("muon_generator")
                    || machine.id().equals("strange_matter_compressor")
                    || machine.id().equals("degenerate_matter_generator")
                    || machine.id().equals("antimatter_collector")
                    || machine.id().equals("casimir_extractor")
                    || machine.id().equals("singularity_generator")
                    || machine.id().equals("void_energy_siphon")
                    || machine.id().equals("cosmic_gate")
                    || machine.id().equals("nihility_engine")
                    || machine.id().equals("genesis_core")) {
                previousMachine = ModBlocks.STAGE_MACHINES.get(machine.id()).get();
                continue;
            }
            int stage = Math.max(1, Math.min(30, machine.stage()));
            TagKey<Item> casing = futureComponentTag("casings", stageMaterial(stage));
            TagKey<Item> gear = futureComponentTag("gears", stageMaterial(stage));
            TagKey<Item> cable = futureComponentTag("cables", stageMaterial(stage));
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.STAGE_MACHINES.get(machine.id()).get())
                    .pattern("CRC")
                    .pattern("GMG")
                    .pattern("CDC")
                    .define('C', casing)
                    .define('R', researchData(stage))
                    .define('G', gear)
                    .define('M', previousMachine)
                    .define('D', cable)
                    .unlockedBy("has_research_stage_" + stage, has(researchData(stage)))
                    .save(consumer, UltraTech.id(machine.id()));
            previousMachine = ModBlocks.STAGE_MACHINES.get(machine.id()).get();
        }
    }

    private static ItemLike computeProcessor(ComputeTier tier) {
        return ModItems.COMPUTE_PROCESSOR_ITEMS.get(tier.id()).get();
    }

    private static ItemLike computeStorage(ComputeTier tier) {
        return ModItems.COMPUTE_STORAGE_ITEMS.get(tier.id()).get();
    }

    private static ItemLike researchData(int stage) {
        return ModItems.RESEARCH_DATA_ITEMS.get(stage).get();
    }

    private static ItemLike fastener(String materialId, String typeId) {
        return ModItems.FASTENER_ITEMS.get(materialId).get(FastenerType.TYPES.stream()
                .filter(type -> type.id().equals(typeId))
                .findFirst()
                .orElse(FastenerType.TYPES.get(0))).get();
    }

    private static CircuitTier circuitTierForCompute(ComputeTier tier) {
        return CircuitTier.TIERS.stream()
                .filter(circuitTier -> circuitTier.id().equals(tier.id()))
                .findFirst()
                .orElse(CircuitTier.TIERS.get(0));
    }

    private static ItemLike computeCooling(ComputeTier tier) {
        String id = switch (tier.id()) {
            case "basic" -> "basic_heat_pipe";
            case "advanced" -> "advanced_heat_pipe";
            case "elite" -> "elite_heat_pipe";
            case "ultimate" -> "ultimate_heat_pipe";
            case "singularity", "spacetime" -> "quantum_heat_pipe";
            case "cosmic", "nihility" -> "cosmic_heat_pipe";
            default -> "basic_heat_pipe";
        };
        return ModItems.TECHNICAL_COMPONENT_ITEMS.get(id).get();
    }

    private static String computeMaterial(ComputeTier tier) {
        return switch (tier.id()) {
            case "basic" -> "steel";
            case "advanced" -> "stainless_steel";
            case "elite" -> "titanium_alloy";
            case "ultimate" -> "nickel_superalloy";
            case "singularity" -> "singularity_alloy";
            case "spacetime" -> "spacetime_alloy";
            case "cosmic" -> "cosmic_alloy";
            case "nihility" -> "nihility_alloy";
            default -> "steel";
        };
    }

    private static ItemLike computeWire(ComputeTier tier) {
        return ModItems.wire(computeWireMaterial(tier));
    }

    private static String computeWireMaterial(ComputeTier tier) {
        return switch (tier.id()) {
            case "basic" -> "copper";
            case "advanced" -> "silver";
            case "elite" -> "gold";
            case "ultimate" -> "titanium_alloy";
            case "singularity" -> "singularity_alloy";
            case "spacetime" -> "spacetime_alloy";
            case "cosmic" -> "cosmic_alloy";
            case "nihility" -> "nihility_alloy";
            default -> "copper";
        };
    }

    private static String stageMaterial(int stage) {
        if (stage >= 30) return "nihility_alloy";
        if (stage >= 29) return "cosmic_alloy";
        if (stage >= 28) return "spacetime_alloy";
        if (stage >= 25) return "singularity_alloy";
        if (stage >= 21) return "titanium_alloy";
        if (stage >= 17) return "stainless_steel";
        if (stage >= 9) return "steel";
        return "bronze";
    }

    private static void spaceComputeStationAssemblyRecipes(Consumer<FinishedRecipe> consumer) {
        for (int tier = 1; tier <= 7; tier++) {
            SpaceAssemblyRecipeBuilder builder = new SpaceAssemblyRecipeBuilder(tier);
            builder.entry("compute", computeProcessor(assemblyComputeTier(tier)), processorCount(tier));
            builder.entry("structure", materialComponent(assemblyMaterial(tier), AlloyComponent.CASING), casingCount(tier));
            builder.entry("structure", materialComponent(assemblyMaterial(tier), AlloyComponent.PLATE), Math.max(4, casingCount(tier) / 2));
            builder.entry("structure", structureFrame(assemblyFrameTier(tier)), frameCount(tier));
            builder.entry("structure", assemblyComponent("installation_base"), switch (tier) {
                case 1 -> 2;
                case 2, 3 -> 4;
                case 4 -> 6;
                case 5 -> 8;
                case 6 -> 10;
                default -> 12;
            });
            if (tier >= 2) {
                builder.entry("structure", assemblyComponent("deploying_mechanism"), Math.min(12, tier * 2));
            }
            if (tier >= 3) {
                builder.entry("structure", assemblyComponent("sun_shield"), (tier - 2) * 2);
            }
            if (tier >= 4) {
                builder.entry("structure", assemblyComponent("micrometeorite_shield"), tier + 2);
            }

            CircuitTier circuitTier = assemblyCircuitTier(tier);
            builder.entry("electronics", ModItems.CIRCUIT_ITEMS.get(circuitTier.id()).get(CircuitComponent.BLANK_WAFER).get(), circuitBoardCount(tier));
            builder.entry("electronics", ModItems.CIRCUIT_ITEMS.get(circuitTier.id()).get(CircuitComponent.CPU).get(), Math.max(1, tier * 2));
            builder.entry("electronics", ModItems.CIRCUIT_ITEMS.get(circuitTier.id()).get(CircuitComponent.NIC).get(), Math.max(1, tier));
            builder.entry("electronics", assemblyControlComponent(tier), Math.max(1, tier + tier / 2));

            builder.entry("energy", assemblyComponent(solarComponentId(tier)), Math.min(14, tier + 3 + tier / 2));
            builder.entry("energy", assemblyComponent("battery_bank"), Math.min(14, tier * 2));
            builder.entry("energy", assemblyComponent("power_management_unit"), tier == 1 ? 1 : tier + 1);
            if (tier >= 3 && tier <= 6) {
                builder.entry("energy", assemblyComponent("radioisotope_auxiliary_power"), Math.max(1, tier - 2));
            }
            if (tier == 7) {
                builder.entry("energy", assemblyComponent("self_sustaining_power_core"), 6);
            }

            builder.entry("communication", assemblyComponent("omnidirectional_antenna"), tier * 2);
            if (tier >= 2) {
                builder.entry("communication", assemblyComponent("directional_antenna"), tier + 1);
            }
            builder.entry("communication", assemblyComponent("transceiver_module"), Math.max(1, tier + tier / 2));
            if (tier >= 6) {
                builder.entry("communication", assemblyComponent(tier == 6 ? "interstellar_comm_array" : "deep_space_comm_array"), tier == 6 ? 4 : 8);
            }

            builder.entry("thermal", assemblyComponent(tier >= 3 ? "thermal_radiator" : "insulation_layer"), Math.max(4, tier * 2));
            builder.entry("thermal", computeCooling(assemblyComputeTier(tier)), Math.max(2, tier * 2));
            builder.entry("thermal", assemblyComponent("insulation_layer"), Math.max(4, tier * 4));
            if (tier >= 6) {
                builder.entry("thermal", assemblyComponent("active_cooling_system"), tier - 2);
            }
            if (tier == 6) {
                builder.entry("thermal", assemblyComponent("low_temperature_maintenance_module"), 4);
            }
            if (tier == 7) {
                builder.entry("thermal", assemblyComponent("ultra_low_temperature_maintenance_module"), 6);
            }

            String fastenerMaterial = assemblyFastenerMaterial(tier);
            builder.entry("fastener", fastener(fastenerMaterial, "bolt"), 64 << Math.min(4, tier - 1));
            builder.entry("fastener", fastener(fastenerMaterial, "nut"), 64 << Math.min(4, tier - 1));
            builder.entry("fastener", fastener(fastenerMaterial, "washer"), 128 << Math.min(4, tier - 1));
            builder.entry("seal", seal(assemblySealMaterial(tier), assemblyPressureLevel(tier)), sealCount(tier));

            builder.entry("wiring", assemblyComponent("power_harness"), 32 * tier);
            builder.entry("wiring", assemblyComponent("signal_harness"), 16 * tier);
            builder.entry("wiring", assemblyComponent("waveguide"), 4 * tier);
            builder.entry("propulsion", assemblyComponent("attitude_thruster"), tier * 2);
            builder.entry("propulsion", assemblyComponent("propellant_tank"), tier);
            if (tier >= 4) {
                builder.entry("special", assemblyComponent("radiation_shield_layer"), (tier - 2) * 2);
            }
            if (tier >= 4 && tier <= 5) {
                builder.entry("special", assemblyComponent("cluster_synchronizer"), 2);
            }
            if (tier >= 5) {
                builder.entry("special", assemblyComponent("deep_space_navigation_array"), 2);
            }
            if (tier == 7) {
                builder.entry("special", assemblyComponent("self_diagnostic_module"), 4);
            }

            consumer.accept(builder.build());
        }
    }

    private static void planetaryProbeAssemblyRecipes(Consumer<FinishedRecipe> consumer) {
        for (int tier = 1; tier <= 7; tier++) {
            SpaceAssemblyRecipeBuilder builder = new SpaceAssemblyRecipeBuilder(tier);
            builder.entry("structure", probeCasing(tier), switch (tier) {
                case 1 -> 2;
                case 2, 3 -> 3;
                case 4 -> 4;
                case 5 -> 5;
                case 6 -> 6;
                default -> 8;
            });
            builder.entry("electronics", circuitBoard(tier), switch (tier) {
                case 1 -> 2;
                case 2 -> 3;
                case 3 -> 4;
                case 4 -> 5;
                case 5 -> 6;
                case 6 -> 8;
                default -> 10;
            });
            builder.entry("communication", assemblyComponent("omnidirectional_antenna"), Math.min(6, tier == 1 ? 1 : tier));
            if (tier >= 3) {
                builder.entry("communication", assemblyComponent("directional_antenna"), Math.max(1, tier - 2));
            }
            builder.entry("communication", assemblyComponent("transceiver_module"), Math.max(1, tier - 1));
            builder.entry("energy", assemblyComponent(probeSolarComponentId(tier)), switch (tier) {
                case 1 -> 2;
                case 2, 3 -> 3;
                case 4 -> 4;
                case 5 -> 5;
                case 6 -> 6;
                default -> 8;
            });
            builder.entry("energy", assemblyComponent("battery_bank"), Math.max(1, tier));
            builder.entry("propulsion", assemblyComponent("attitude_thruster"), switch (tier) {
                case 1 -> 2;
                case 2 -> 4;
                case 3 -> 6;
                case 4 -> 8;
                case 5 -> 10;
                case 6 -> 12;
                default -> 16;
            });
            builder.entry("propulsion", assemblyComponent("propellant_tank"), Math.max(1, tier - 0));
            builder.entry("wiring", assemblyComponent(cableHarnessId(tier)), switch (tier) {
                case 1 -> 6;
                case 2 -> 12;
                case 3 -> 16;
                case 4 -> 24;
                case 5 -> 32;
                case 6 -> 48;
                default -> 64;
            });
            builder.entry("fastener", fastener(fastenerMaterialForAssembly(tier), "bolt"), switch (tier) {
                case 1 -> 24;
                case 2 -> 48;
                case 3 -> 64;
                case 4 -> 96;
                case 5 -> 128;
                case 6 -> 192;
                default -> 256;
            });
            builder.entry("seal", sealComponentOrItem(tier, false), switch (tier) {
                case 1 -> 8;
                case 2 -> 16;
                case 3 -> 20;
                case 4 -> 16;
                case 5 -> 12;
                case 6 -> 16;
                default -> 20;
            });
            if (tier >= 3) {
                builder.entry("special", assemblyComponent("radiation_shield_layer"), Math.max(1, tier - 3));
            }
            if (tier >= 6) {
                builder.entry("thermal", assemblyComponent("active_cooling_system"), tier - 5);
            }
            if (tier == 7) {
                builder.entry("special", assemblyComponent("self_diagnostic_module"), 1);
            }
            long computeCost = 18_000L * (long) Math.pow(5.0D, tier - 1);
            long energyCost = 160_000L * (long) Math.pow(4.0D, tier - 1);
            consumer.accept(builder.build("planetary_probe_assembly", new ItemStack(ModItems.PLANETARY_PROBE_ITEMS.get(tier).get()),
                    ModRecipes.PLANETARY_PROBE_ASSEMBLY_SERIALIZER.get(), computeCost, energyCost));
        }
    }

    private static void relaySignalStationAssemblyRecipes(Consumer<FinishedRecipe> consumer) {
        for (int tier = 1; tier <= 7; tier++) {
            SpaceAssemblyRecipeBuilder builder = new SpaceAssemblyRecipeBuilder(tier);
            builder.entry("structure", relayCasing(tier), switch (tier) {
                case 1 -> 4;
                case 2, 3 -> 6;
                case 4 -> 8;
                case 5 -> 10;
                case 6 -> 12;
                default -> 16;
            });
            builder.entry("structure", relayFrame(tier), switch (tier) {
                case 1 -> 2;
                case 2, 3 -> 4;
                case 4 -> 6;
                case 5 -> 8;
                case 6 -> 10;
                default -> 12;
            });
            builder.entry("electronics", circuitBoard(tier), switch (tier) {
                case 1 -> 3;
                case 2 -> 4;
                case 3 -> 6;
                case 4 -> 8;
                case 5 -> 12;
                case 6 -> 16;
                default -> 20;
            });
            builder.entry("communication", assemblyComponent("omnidirectional_antenna"), switch (tier) {
                case 1 -> 2;
                case 2 -> 3;
                case 3 -> 4;
                case 4 -> 5;
                case 5 -> 6;
                case 6 -> 8;
                default -> 10;
            });
            if (tier >= 2) {
                builder.entry("communication", assemblyComponent("directional_antenna"), switch (tier) {
                    case 2 -> 1;
                    case 3 -> 2;
                    case 4 -> 3;
                    case 5 -> 4;
                    case 6 -> 6;
                    default -> 8;
                });
            }
            builder.entry("communication", assemblyComponent("transceiver_module"), switch (tier) {
                case 1, 2 -> tier;
                case 3 -> 3;
                case 4 -> 4;
                case 5 -> 5;
                case 6 -> 6;
                default -> 8;
            });
            builder.entry("wiring", assemblyComponent(cableHarnessId(tier)), switch (tier) {
                case 1 -> 8;
                case 2 -> 16;
                case 3 -> 24;
                case 4 -> 32;
                case 5 -> 48;
                case 6 -> 64;
                default -> 96;
            });
            builder.entry("energy", assemblyComponent("battery_bank"), switch (tier) {
                case 1 -> 1;
                case 2 -> 2;
                case 3 -> 3;
                case 4 -> 4;
                case 5 -> 6;
                case 6 -> 8;
                default -> 10;
            });
            builder.entry("energy", assemblyComponent(solarComponentId(tier)), switch (tier) {
                case 1 -> 2;
                case 2, 3 -> 4;
                case 4 -> 6;
                case 5 -> 8;
                case 6 -> 10;
                default -> 12;
            });
            builder.entry("thermal", relayRadiator(tier), switch (tier) {
                case 1 -> 2;
                case 2 -> 4;
                case 3 -> 2;
                case 4 -> 3;
                case 5 -> 4;
                case 6 -> 6;
                default -> 8;
            });
            builder.entry("thermal", computeCooling(assemblyComputeTier(tier)), switch (tier) {
                case 1 -> 2;
                case 2 -> 2;
                case 3 -> 4;
                case 4 -> 6;
                case 5 -> 8;
                case 6 -> 12;
                default -> 16;
            });
            builder.entry("fastener", fastener(fastenerMaterialForAssembly(tier), "bolt"), switch (tier) {
                case 1 -> 32;
                case 2 -> 64;
                case 3 -> 96;
                case 4 -> 144;
                case 5 -> 192;
                case 6 -> 256;
                default -> 384;
            });
            builder.entry("seal", sealComponentOrItem(tier, true), switch (tier) {
                case 1 -> 12;
                case 2 -> 24;
                case 3 -> 32;
                case 4 -> 24;
                case 5 -> 16;
                case 6 -> 24;
                default -> 32;
            });
            if (tier >= 3) {
                builder.entry("special", assemblyComponent("radiation_shield_layer"), tier == 3 ? 1 : tier - 2);
            }
            if (tier >= 6) {
                builder.entry("thermal", assemblyComponent("active_cooling_system"), tier == 6 ? 2 : 4);
            }
            if (tier == 7) {
                builder.entry("special", assemblyComponent("self_diagnostic_module"), 2);
            }
            long computeCost = 24_000L * (long) Math.pow(5.0D, tier - 1);
            long energyCost = 240_000L * (long) Math.pow(4.0D, tier - 1);
            consumer.accept(builder.build("relay_signal_station_assembly", new ItemStack(ModItems.RELAY_SIGNAL_STATION_ITEMS.get(tier).get()),
                    ModRecipes.RELAY_SIGNAL_STATION_ASSEMBLY_SERIALIZER.get(), computeCost, energyCost));
        }
    }

    private static ComputeTier assemblyComputeTier(int tier) {
        return ComputeTier.byIndex(switch (tier) {
            case 1 -> 0;
            case 2 -> 1;
            case 3 -> 2;
            case 4 -> 3;
            case 5 -> 4;
            case 6 -> 5;
            default -> 7;
        });
    }

    private static CircuitTier assemblyCircuitTier(int tier) {
        return CircuitTier.TIERS.get(Math.max(0, Math.min(CircuitTier.TIERS.size() - 1, switch (tier) {
            case 1 -> 0;
            case 2 -> 1;
            case 3 -> 2;
            case 4 -> 3;
            case 5 -> 4;
            case 6 -> 5;
            default -> 7;
        })));
    }

    private static String assemblyMaterial(int tier) {
        return switch (tier) {
            case 1, 2 -> "aluminum";
            case 3 -> "titanium_alloy";
            case 4 -> "tungsten_steel";
            case 5 -> "beryllium_copper";
            case 6 -> "zirconium_alloy";
            default -> "cosmic_alloy";
        };
    }

    private static String assemblyFrameTier(int tier) {
        return switch (tier) {
            case 1, 2 -> "integrated";
            case 3, 4 -> "heavy";
            case 5 -> "quantum";
            case 6 -> "spacetime";
            default -> "cosmic";
        };
    }

    private static String assemblyFastenerMaterial(int tier) {
        return switch (tier) {
            case 1, 2 -> "stainless_steel";
            case 3 -> "titanium";
            case 4 -> "tungsten";
            case 5 -> "quantum";
            case 6 -> "spacetime";
            default -> "cosmic";
        };
    }

    private static String assemblySealMaterial(int tier) {
        return switch (tier) {
            case 1 -> "silicone";
            case 2 -> "ptfe";
            case 3 -> "ceramic";
            case 4, 5 -> "metal_graphite";
            case 6 -> "silicon_carbide";
            default -> "alumina";
        };
    }

    private static String assemblyPressureLevel(int tier) {
        return switch (tier) {
            case 1 -> "low_pressure";
            case 2 -> "medium_pressure";
            case 3 -> "high_pressure";
            case 4 -> "ultra_high_pressure";
            case 5, 6 -> "extra_high_pressure";
            default -> "extreme";
        };
    }

    private static String solarComponentId(int tier) {
        return switch (tier) {
            case 1 -> "solar_wing";
            case 2 -> "focused_solar_array";
            case 3 -> "thermal_solar_wing";
            case 4 -> "radiation_hardened_solar_wing";
            case 5 -> "superconducting_solar_wing";
            case 6 -> "quantum_solar_wing";
            default -> "void_solar_wing";
        };
    }

    private static int processorCount(int tier) {
        return switch (tier) {
            case 1 -> 2;
            case 2 -> 8;
            case 3 -> 32;
            case 4 -> 128;
            case 5 -> 512;
            case 6 -> 2048;
            default -> 8192;
        };
    }

    private static int casingCount(int tier) {
        return switch (tier) {
            case 1 -> 6;
            case 2, 3 -> 12;
            case 4 -> 16;
            case 5 -> 20;
            case 6 -> 24;
            default -> 32;
        };
    }

    private static int frameCount(int tier) {
        return switch (tier) {
            case 1 -> 4;
            case 2, 3 -> 8;
            case 4 -> 12;
            case 5 -> 16;
            case 6 -> 20;
            default -> 24;
        };
    }

    private static int circuitBoardCount(int tier) {
        return switch (tier) {
            case 1 -> 4;
            case 2 -> 8;
            case 3 -> 16;
            case 4 -> 32;
            case 5 -> 48;
            case 6 -> 64;
            default -> 80;
        };
    }

    private static int sealCount(int tier) {
        return switch (tier) {
            case 1 -> 48;
            case 2, 3 -> 96;
            case 4 -> 72;
            case 5 -> 96;
            case 6 -> 144;
            default -> 192;
        };
    }

    private static ItemLike structureFrame(String tierId) {
        return ModItems.STRUCTURE_FRAME_ITEMS.get(tierId).get();
    }

    private static ItemLike assemblyComponent(String id) {
        return ModItems.SPACE_COMPUTE_ASSEMBLY_COMPONENT_ITEMS.get(SpaceComputeAssemblyComponent.byId(id).id()).get();
    }

    private static ItemLike probeCasing(int tier) {
        return materialComponent(assemblyMaterial(tier), AlloyComponent.CASING);
    }

    private static ItemLike relayCasing(int tier) {
        return materialComponent(assemblyMaterial(tier), AlloyComponent.CASING);
    }

    private static ItemLike relayFrame(int tier) {
        return structureFrame(assemblyFrameTier(tier));
    }

    private static ItemLike circuitBoard(int tier) {
        CircuitTier circuitTier = assemblyCircuitTier(tier);
        return ModItems.CIRCUIT_ITEMS.get(circuitTier.id()).get(CircuitComponent.BLANK_WAFER).get();
    }

    private static String cableHarnessId(int tier) {
        return switch (tier) {
            case 1, 2 -> "copper_cable_harness";
            case 3 -> "silver_plated_cable_harness";
            case 4 -> "radiation_hardened_cable_harness";
            case 5 -> "superconducting_cable_harness";
            case 6 -> "quantum_cable_harness";
            default -> "void_cable_harness";
        };
    }

    private static ItemLike sealComponentOrItem(int tier, boolean relay) {
        return switch (tier) {
            case 1 -> seal("silicone", "low_pressure");
            case 2 -> seal("ptfe", "medium_pressure");
            case 3 -> assemblyComponent("ceramic_seal_ring");
            case 4 -> assemblyComponent("metal_seal_ring");
            case 5, 6 -> assemblyComponent("cryogenic_seal");
            default -> assemblyComponent(relay ? "cosmic_seal" : "cosmic_seal");
        };
    }

    private static String probeSolarComponentId(int tier) {
        return switch (tier) {
            case 1, 2 -> "solar_wing";
            default -> solarComponentId(tier);
        };
    }

    private static ItemLike relayRadiator(int tier) {
        return switch (tier) {
            case 1, 2 -> assemblyComponent("thermal_radiator");
            case 3, 4, 5 -> assemblyComponent("thermal_radiator");
            case 6 -> assemblyComponent("low_temperature_radiator");
            default -> assemblyComponent("deep_space_radiator");
        };
    }

    private static String fastenerMaterialForAssembly(int tier) {
        return switch (tier) {
            case 1, 2 -> "steel";
            case 3 -> "titanium";
            case 4 -> "tungsten";
            case 5, 6 -> "quantum";
            default -> "cosmic";
        };
    }

    private static ItemLike assemblyControlComponent(int tier) {
        String id = switch (tier) {
            case 1 -> "relay_logic_controller";
            case 2 -> "plc_logic_controller";
            case 3 -> "electronic_pid_controller";
            case 4 -> "fpga_logic_controller";
            case 5 -> "atomic_clock_timing_controller";
            case 6 -> "quantum_logic_controller";
            default -> "cosmic_clock_timing_controller";
        };
        return ModItems.TECHNICAL_COMPONENT_ITEMS.get(id).get();
    }

    private static ItemLike seal(String materialId, String pressureId) {
        PressureLevel pressure = PressureLevel.LEVELS.stream()
                .filter(level -> level.id().equals(pressureId))
                .findFirst()
                .orElse(PressureLevel.LEVELS.get(0));
        return ModItems.SEAL_ITEMS.get(materialId).get(pressure).get();
    }

    private static void basicCrusherRecipes(Consumer<FinishedRecipe> consumer) {
        crushing(consumer, "iron_ingot_to_dust", Items.IRON_INGOT, ModItems.IRON_DUST.get(), 1, 100);
        crushing(consumer, "gold_ingot_to_dust", Items.GOLD_INGOT, ModItems.GOLD_DUST.get(), 1, 100);
        crushing(consumer, "copper_ingot_to_dust", Items.COPPER_INGOT, ModItems.COPPER_DUST.get(), 1, 100);
        crushing(consumer, "coal_to_dust", Items.COAL, ModItems.COAL_DUST.get(), 1, 80);

        crushing(consumer, "raw_iron_to_dust", Items.RAW_IRON, ModItems.IRON_DUST.get(), 2, 120);
        crushing(consumer, "raw_gold_to_dust", Items.RAW_GOLD, ModItems.GOLD_DUST.get(), 2, 120);
        crushing(consumer, "raw_copper_to_dust", Items.RAW_COPPER, ModItems.COPPER_DUST.get(), 2, 120);

        crushing(consumer, "tin_ingot_to_dust", ModItems.TIN_INGOT.get(), ModItems.TIN_DUST.get(), 1, 100);
        crushing(consumer, "lead_ingot_to_dust", ModItems.LEAD_INGOT.get(), ModItems.LEAD_DUST.get(), 1, 100);
        crushing(consumer, "silver_ingot_to_dust", ModItems.SILVER_INGOT.get(), ModItems.SILVER_DUST.get(), 1, 100);
        crushing(consumer, "nickel_ingot_to_dust", ModItems.NICKEL_INGOT.get(), ModItems.NICKEL_DUST.get(), 1, 100);
        crushing(consumer, "steel_ingot_to_dust", ModItems.STEEL_INGOT.get(), ModItems.STEEL_DUST.get(), 1, 110);
        crushing(consumer, "bronze_ingot_to_dust", ModItems.BRONZE_INGOT.get(), ModItems.BRONZE_DUST.get(), 1, 100);
        crushing(consumer, "uranium_ingot_to_dust", ModItems.URANIUM_INGOT.get(), ModItems.URANIUM_DUST.get(), 1, 140);
        crushing(consumer, "gallium_ingot_to_dust", ModItems.getIngotItemLike("gallium"), ModItems.GALLIUM_DUST.get(), 1, 100);

        crushing(consumer, "raw_tin_to_dust", ModItems.RAW_TIN.get(), ModItems.TIN_DUST.get(), 2, 120);
        crushing(consumer, "raw_lead_to_dust", ModItems.RAW_LEAD.get(), ModItems.LEAD_DUST.get(), 2, 120);
        crushing(consumer, "raw_silver_to_dust", ModItems.RAW_SILVER.get(), ModItems.SILVER_DUST.get(), 2, 120);
        crushing(consumer, "raw_nickel_to_dust", ModItems.RAW_NICKEL.get(), ModItems.NICKEL_DUST.get(), 2, 120);
        crushing(consumer, "raw_uranium_to_dust", ModItems.RAW_URANIUM.get(), ModItems.URANIUM_DUST.get(), 2, 160);
        crushing(consumer, "raw_gallium_to_dust", ModItems.getRawOre("gallium"), ModItems.GALLIUM_DUST.get(), 2, 120);
    }

    private static void crushing(Consumer<FinishedRecipe> consumer, String name, ItemLike input, ItemLike output, int outputCount, int processingTime) {
        consumer.accept(new CrushingFinishedRecipe(
                UltraTech.id("crushing/" + name),
                Ingredient.of(input),
                new ItemStack(output, outputCount),
                processingTime));
    }

    private static final class IndustrialProcessBuilder {
        private final Consumer<FinishedRecipe> consumer;
        private final ResourceLocation id;
        private final String machine;
        private final java.util.List<CountedIngredientJson> ingredients = new java.util.ArrayList<>();
        private final java.util.List<FluidEntryJson> fluidInputs = new java.util.ArrayList<>();
        private final java.util.List<ItemStack> results = new java.util.ArrayList<>();
        private final java.util.List<FluidEntryJson> fluidResults = new java.util.ArrayList<>();
        private int energyPerTick;
        private int processingTime = 160;
        private int unlockStage;
        private String integrationRoute = "";
        @Nullable
        private IndustrialIntegrationLink.Link integrationLink;

        private IndustrialProcessBuilder(Consumer<FinishedRecipe> consumer, ResourceLocation id, String machine) {
            this.consumer = consumer;
            this.id = id;
            this.machine = machine;
        }

        private IndustrialProcessBuilder input(ItemLike item) {
            return input(item, 1);
        }

        private IndustrialProcessBuilder input(ItemLike item, int count) {
            ingredients.add(new CountedIngredientJson(Ingredient.of(item), Math.max(1, count)));
            return this;
        }

        private IndustrialProcessBuilder input(TagKey<Item> tag) {
            return input(tag, 1);
        }

        private IndustrialProcessBuilder input(TagKey<Item> tag, int count) {
            ingredients.add(new CountedIngredientJson(Ingredient.of(tag), Math.max(1, count)));
            return this;
        }

        private IndustrialProcessBuilder fluidInput(String fluid, int amount) {
            fluidInputs.add(new FluidEntryJson(location(fluid), Math.max(1, amount)));
            return this;
        }

        private IndustrialProcessBuilder output(ItemLike item) {
            return output(item, 1);
        }

        private IndustrialProcessBuilder output(ItemLike item, int count) {
            results.add(new ItemStack(item, Math.max(1, count)));
            return this;
        }

        private IndustrialProcessBuilder fluidOutput(String fluid, int amount) {
            fluidResults.add(new FluidEntryJson(location(fluid), Math.max(1, amount)));
            return this;
        }

        private IndustrialProcessBuilder energy(int energyPerTick) {
            this.energyPerTick = Math.max(0, energyPerTick);
            return this;
        }

        private IndustrialProcessBuilder time(int processingTime) {
            this.processingTime = Math.max(1, processingTime);
            return this;
        }

        private IndustrialProcessBuilder stage(int stage) {
            unlockStage = Math.max(1, Math.min(30, stage));
            return this;
        }

        private IndustrialProcessBuilder route(String route) {
            integrationRoute = route == null ? "" : route;
            return this;
        }

        private IndustrialProcessBuilder integration(IndustrialIntegrationLink.Link link) {
            integrationLink = link;
            return this;
        }

        private void save() {
            consumer.accept(new IndustrialProcessFinishedRecipe(id, machine, ingredients, fluidInputs, results,
                    fluidResults, energyPerTick, processingTime, unlockStage, integrationRoute, integrationLink));
        }

        private static ResourceLocation location(String id) {
            int separator = id.indexOf(':');
            if (separator >= 0) {
                return ResourceLocation.fromNamespaceAndPath(id.substring(0, separator), id.substring(separator + 1));
            }
            return UltraTech.id(id);
        }
    }

    private record CountedIngredientJson(Ingredient ingredient, int count) {
        private JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.add("ingredient", ingredient.toJson());
            json.addProperty("count", count);
            return json;
        }
    }

    private record FluidEntryJson(ResourceLocation fluid, int amount) {
        private JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("fluid", fluid.toString());
            json.addProperty("amount", amount);
            return json;
        }
    }

    private record IndustrialProcessFinishedRecipe(ResourceLocation id, String machine,
                                                   java.util.List<CountedIngredientJson> ingredients,
                                                   java.util.List<FluidEntryJson> fluidInputs,
                                                   java.util.List<ItemStack> results,
                                                   java.util.List<FluidEntryJson> fluidResults,
                                                   int energyPerTick,
                                                   int processingTime,
                                                   int unlockStage,
                                                   String integrationRoute,
                                                   @Nullable IndustrialIntegrationLink.Link integrationLink) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.addProperty("machine", machine);
            if (!ingredients.isEmpty()) {
                JsonArray ingredientsJson = new JsonArray();
                ingredients.forEach(entry -> ingredientsJson.add(entry.toJson()));
                json.add("ingredients", ingredientsJson);
            }
            if (!fluidInputs.isEmpty()) {
                JsonArray fluidsJson = new JsonArray();
                fluidInputs.forEach(entry -> fluidsJson.add(entry.toJson()));
                json.add("fluid_inputs", fluidsJson);
            }
            if (!results.isEmpty()) {
                JsonArray resultsJson = new JsonArray();
                for (ItemStack result : results) {
                    JsonObject resultJson = new JsonObject();
                    resultJson.addProperty("item", BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
                    if (result.getCount() != 1) {
                        resultJson.addProperty("count", result.getCount());
                    }
                    resultsJson.add(resultJson);
                }
                json.add("results", resultsJson);
            }
            if (!fluidResults.isEmpty()) {
                JsonArray fluidsJson = new JsonArray();
                fluidResults.forEach(entry -> fluidsJson.add(entry.toJson()));
                json.add("fluid_results", fluidsJson);
            }
            json.addProperty("energy_per_tick", energyPerTick);
            json.addProperty("processing_time", processingTime);
            if (unlockStage > 0) {
                json.addProperty("unlock_stage", unlockStage);
                json.addProperty("minimum_flops", StageBalanceProfile.forStage(unlockStage).minimumFloPsFor(unlockStage));
            }
            if (!integrationRoute.isBlank()) {
                json.addProperty("integration_route", integrationRoute);
            }
            if (integrationLink != null) {
                json.addProperty("integration_link", integrationLink.id());
                json.addProperty("unlock_stage", integrationLink.unlockStage());
                json.addProperty("research_cost", integrationLink.researchCost());
            }
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return ModRecipes.INDUSTRIAL_PROCESS_SERIALIZER.get();
        }

        @Override
        @Nullable
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        @Nullable
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }

    private static final class SpaceAssemblyRecipeBuilder {
        private final int tier;
        private final java.util.List<SpaceComputeStationAssemblyRecipe.Entry> entries = new java.util.ArrayList<>();

        private SpaceAssemblyRecipeBuilder(int tier) {
            this.tier = Math.max(1, Math.min(7, tier));
        }

        private void entry(String group, ItemLike item, int count) {
            entries.add(new SpaceComputeStationAssemblyRecipe.Entry(Ingredient.of(item), Math.max(1, count), group));
        }

        private FinishedRecipe build() {
            long computeCost = 120_000L * (long) Math.pow(8.0D, tier - 1);
            long energyCost = 800_000L * (long) Math.pow(6.0D, tier - 1);
            return build("space_compute_station_assembly", new ItemStack(ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(tier).get()),
                    ModRecipes.SPACE_COMPUTE_STATION_ASSEMBLY_SERIALIZER.get(), computeCost, energyCost);
        }

        private FinishedRecipe build(String folder, ItemStack result, RecipeSerializer<?> serializer, long computeCost, long energyCost) {
            return new SpaceAssemblyFinishedRecipe(
                    UltraTech.id(folder + "/tier" + tier),
                    tier,
                    entries,
                    result,
                    computeCost,
                    energyCost,
                    serializer);
        }
    }

    private record SpaceAssemblyFinishedRecipe(ResourceLocation id, int tier,
                                               java.util.List<SpaceComputeStationAssemblyRecipe.Entry> entries,
                                               ItemStack result, long computeCost,
                                               long energyCost,
                                               RecipeSerializer<?> serializer) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.addProperty("tier", tier);
            json.addProperty("compute_cost", computeCost);
            json.addProperty("energy_cost", energyCost);
            JsonArray materials = new JsonArray();
            for (SpaceComputeStationAssemblyRecipe.Entry entry : entries) {
                JsonObject material = new JsonObject();
                material.addProperty("group", entry.group());
                material.add("ingredient", entry.ingredient().toJson());
                material.addProperty("count", entry.count());
                materials.add(material);
            }
            json.add("materials", materials);

            JsonObject resultJson = new JsonObject();
            resultJson.addProperty("item", BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
            if (result.getCount() != 1) {
                resultJson.addProperty("count", result.getCount());
            }
            json.add("result", resultJson);
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return serializer;
        }

        @Override
        @Nullable
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        @Nullable
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }

    private record ResearchShapedFinishedRecipe(ResourceLocation id, ItemStack result, int stage, int researchCost,
                                                String[] pattern, Map<String, ItemLike> key,
                                                Map<String, Integer> ingredientCounts,
                                                ItemLike prerequisite) implements FinishedRecipe {
        static ResearchShapedFinishedRecipe advancedKineticBuffer() {
            return new ResearchShapedFinishedRecipe(
                    UltraTech.id("advanced_kinetic_buffer"),
                    new ItemStack(ModBlocks.ADVANCED_KINETIC_BUFFER.get()),
                    6,
                    20,
                    new String[]{"CEC", "GFG", "BGB"},
                    Map.of(
                            "C", ModItems.MATERIAL_COMPONENT_ITEMS.get("steel").get(AlloyComponent.CASING).get(),
                            "E", ModItems.BASIC_CIRCUIT.get(),
                            "G", ModItems.MATERIAL_COMPONENT_ITEMS.get("bronze").get(AlloyComponent.GEAR).get(),
                            "B", ModItems.ironBolt().get(),
                            "F", ModBlocks.BASIC_KINETIC_BUFFER.get()),
                    Map.of("C", 2, "E", 1, "G", 4, "B", 8, "F", 1),
                    ModBlocks.STAGE_MACHINES.get("mechanical_gearbox").get());
        }

        @Override
        public void serializeRecipeData(JsonObject json) {
            JsonArray patternJson = new JsonArray();
            for (String row : pattern) {
                patternJson.add(row);
            }
            json.add("pattern", patternJson);

            JsonObject keyJson = new JsonObject();
            key.forEach((symbol, item) -> keyJson.add(symbol, itemIngredient(item)));
            json.add("key", keyJson);

            JsonObject counts = new JsonObject();
            ingredientCounts.forEach(counts::addProperty);
            json.add("ingredient_counts", counts);

            JsonObject resultJson = new JsonObject();
            resultJson.addProperty("item", BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
            if (result.getCount() != 1) {
                resultJson.addProperty("count", result.getCount());
            }
            json.add("result", resultJson);
            json.addProperty("stage", stage);
            json.addProperty("research_cost", researchCost);
            json.add("research_data", itemIngredient(researchData(stage)));
            json.add("prerequisite", itemIngredient(prerequisite));
        }

        private static JsonObject itemIngredient(ItemLike item) {
            JsonObject json = new JsonObject();
            json.addProperty("item", BuiltInRegistries.ITEM.getKey(item.asItem()).toString());
            return json;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return ModRecipes.RESEARCH_SHAPED_SERIALIZER.get();
        }

        @Override
        @Nullable
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        @Nullable
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }

    private record CrushingFinishedRecipe(ResourceLocation id, Ingredient ingredient, ItemStack result, int processingTime) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            json.add("ingredient", ingredient.toJson());

            JsonObject resultJson = new JsonObject();
            resultJson.addProperty("item", BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
            if (result.getCount() != 1) {
                resultJson.addProperty("count", result.getCount());
            }
            json.add("result", resultJson);
            json.addProperty("processing_time", processingTime);
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return ModRecipes.BASIC_CRUSHING_SERIALIZER.get();
        }

        @Override
        @Nullable
        public JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        @Nullable
        public ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
