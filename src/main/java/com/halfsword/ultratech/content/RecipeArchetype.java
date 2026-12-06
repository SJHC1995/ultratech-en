package com.halfsword.ultratech.content;

import net.minecraft.resources.ResourceLocation;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Original UltraTech process contracts. They describe the shape of a recipe
 * family without importing any third-party recipe data or balancing values.
 */
public record RecipeArchetype(
        String id,
        int firstStage,
        int lastStage,
        String machineFamily,
        String inputState,
        String batchGuideline,
        String recoveryPolicy,
        String jeiCategory,
        String failureState,
        List<String> legacyComponents
) {
    public static final List<RecipeArchetype> ARCHETYPES = List.of(
            archetype("raw_material_preparation", 1, 4, "mechanical_preparation", "raw_solid",
                    "1 raw unit -> 2 prepared units", "tailings_to_building_or_crushing",
                    "crushing", "waiting_for_mechanical_power", "wooden_gear", "wooden_frame"),
            archetype("mineral_beneficiation", 3, 10, "washing_and_separation", "crushed_mineral_plus_water",
                    "2 crushed units + 250 mB water -> 2 concentrate + tailings", "tailings_to_ceramic_or_recovery",
                    "industrial_process", "waiting_for_treated_water", "basic_gear", "copper_pipe"),
            archetype("metal_smelting", 4, 13, "thermal_metalwork", "concentrate_or_dust",
                    "2 concentrate -> 2 metal units + slag", "slag_to_recovery_or_refractory_filler",
                    "industrial_process", "waiting_for_heat_or_refractory", "iron_plate", "steel_rod"),
            archetype("standard_components", 4, 15, "precision_fabrication", "plate_rod_and_fastener",
                    "2 plates + 1 rod + fasteners -> 1-4 components", "scrap_to_remelt",
                    "industrial_process", "waiting_for_standard_parts", "steel_rod", "basic_circuit"),
            archetype("steam_cycle", 5, 12, "thermal_logistics", "treated_water_and_fuel",
                    "1,000 mB water + fuel -> steam + condensate", "condensate_to_treated_water",
                    "industrial_process", "waiting_for_steam_pressure", "copper_pipe", "safety_valve"),
            archetype("biofuel_biorefinery", 6, 12, "biochemical_processing", "biomass_and_water",
                    "2 biomass + 250 mB water -> intermediate fuel stream", "residue_to_pulp_heat_or_soil",
                    "industrial_process", "waiting_for_biomass_feed", "steel_pressure_vessel", "pressure_gauge"),
            archetype("petrochemical_cracking", 12, 18, "chemical_reaction", "refined_hydrocarbon",
                    "800 mB fraction -> 320-480 mB primary product + off-gas", "off_gas_to_scrubber_or_generation",
                    "industrial_loop", "waiting_for_catalyst_or_feedstock", "steel_pressure_vessel", "pressure_gauge"),
            archetype("chlor_alkali_polymer", 12, 18, "electrochemical_polymer", "brine_or_olefin",
                    "300 mB reactant + 300 mB reactant -> 500 mB monomer", "monomer_to_polymer_or_neutralization",
                    "industrial_process", "waiting_for_chlor_alkali_feed", "copper_wire", "basic_circuit"),
            archetype("industrial_gas_synthesis", 14, 20, "pressurized_gas", "high_purity_process_gas",
                    "150 mB nitrogen + 450 mB hydrogen -> 300 mB ammonia", "spent_catalyst_to_regeneration",
                    "industrial_process", "waiting_for_pure_gas_or_pressure", "copper_wire", "basic_circuit"),
            archetype("precision_materials", 15, 22, "clean_precision_processing", "high_purity_solid_or_fluid",
                    "2 high-purity inputs + 1 substrate -> 1 precision component", "reject_to_low_purity_recovery",
                    "industrial_process", "waiting_for_cleanroom_material", "copper_wire", "basic_circuit"),
            archetype("cryogenic_superconducting", 20, 29, "cryogenic_field_processing", "cryogen_and_coil",
                    "4 coils + 250 mB liquid helium -> 1 field component", "coil_scrap_to_material_recovery",
                    "industrial_process", "waiting_for_cryogenic_service", "steel_pressure_vessel", "copper_pipe"),
            archetype("nuclear_fuel_cycle", 20, 25, "nuclear_processing", "isotope_or_fuel_material",
                    "enrichment chain -> fuel assembly", "spent_fuel_to_mox_or_vitrification",
                    "industrial_process", "waiting_for_containment_or_isotope_feed", "steel_pressure_vessel", "basic_circuit"),
            archetype("multiblock_startup", 21, 30, "large_infrastructure", "casing_port_and_initial_charge",
                    "structure parts + startup charge -> sustained infrastructure", "maintenance_parts_to_recovery",
                    "industrial_process", "waiting_for_multiblock_startup", "reinforced_frame", "basic_circuit"),
            archetype("endgame_materials", 26, 30, "cosmic_processing", "exotic_material_and_compute",
                    "large batch inputs -> scarce terminal material", "exotic_waste_to_terminal_recovery",
                    "industrial_process", "waiting_for_compute_or_containment", "superconducting_coil", "quantum_circuit"),
            archetype("ae2_factory_network", 15, 26, "factory_network", "classified_material_batches",
                    "complete input reservation -> checked primary and recovery outputs", "contract_recovery_or_queue",
                    "industrial_process", "waiting_for_material_compute_or_bandwidth", "basic_circuit", "steel_pressure_vessel"),
            archetype("domain_infusion", 16, 26, "energy_infusion", "industrial_substrate_and_domain_source",
                    "2 substrate + catalyst -> 1 infused industrial material", "failure_fragment_to_low_grade_recovery",
                    "industrial_process", "waiting_for_domain_material_or_stability", "advanced_circuit", "steel_plate"),
            archetype("avaritia_terminal_synthesis", 26, 30, "terminal_compression", "ultratech_megastructure_preforms",
                    "large preform batch -> one terminal component", "terminal_fragment_to_sealing_or_recovery",
                    "industrial_process", "waiting_for_terminal_preform_or_stability", "superconducting_coil", "quantum_circuit"),
            archetype("circular_recovery", 4, 30, "reclamation", "scrap_waste_or_byproduct",
                    "recovery always returns less than the primary route", "must_declare_next_outlet",
                    "industrial_loop", "output_blocked_by_recovery_buffer", "steel_rod", "copper_pipe"),
            archetype("general_fabrication", 1, 30, "support_fabrication", "registered_components",
                    "support recipes retain registered-source traceability", "recycle_or_explicit_sink",
                    "vanilla_or_external", "waiting_for_registered_input", "wooden_gear", "copper_pipe")
    );

    private static final Map<String, RecipeArchetype> BY_ID = ARCHETYPES.stream()
            .collect(Collectors.toUnmodifiableMap(RecipeArchetype::id, value -> value));

    public RecipeArchetype {
        if (id.isBlank() || firstStage < 1 || lastStage > 30 || firstStage > lastStage) {
            throw new IllegalArgumentException("Invalid recipe archetype stage range: " + id);
        }
        legacyComponents = List.copyOf(legacyComponents);
        if (legacyComponents.size() < 2) {
            throw new IllegalArgumentException("Recipe archetypes require two legacy components: " + id);
        }
    }

    public boolean supportsStage(int stage) {
        return stage == 0 || (stage >= firstStage && stage <= lastStage);
    }

    public boolean isIndustrial() {
        return !"general_fabrication".equals(id);
    }

    public static Optional<RecipeArchetype> byId(String id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    public static RecipeArchetype classify(ResourceLocation recipeId, String serializer, String machine,
                                           String primaryResult) {
        String path = recipeId.getPath().toLowerCase(Locale.ROOT);
        String normalizedMachine = machine == null ? "" : machine.toLowerCase(Locale.ROOT);
        String normalizedResult = primaryResult == null ? "" : primaryResult.toLowerCase(Locale.ROOT);

        if (normalizedMachine.equals("industrial_contract_interface")
                || normalizedMachine.equals("controlled_draconic_converter")) {
            return require("ae2_factory_network");
        }
        if (normalizedMachine.equals("avaritia_preform_foundry")) {
            return require("avaritia_terminal_synthesis");
        }
        RecipeArchetype machineArchetype = IndustrialProcessMachine.MACHINES.stream()
                .filter(candidate -> candidate.id().equals(normalizedMachine))
                .findFirst()
                .map(candidate -> forModule(candidate.module()))
                .orElse(null);
        if (machineArchetype != null) {
            return machineArchetype;
        }
        if (path.contains("recovery/") || path.contains("metal_recovery/") || path.contains("industrial_loops/")) {
            if (path.contains("petrochemistry/")) {
                return require("petrochemical_cracking");
            }
            if (path.contains("biomass/")) {
                return require("biofuel_biorefinery");
            }
            return require("circular_recovery");
        }
        if (contains(path, normalizedMachine, normalizedResult, "scifi", "cosmic", "concept_machine",
                "singularity", "negative_energy", "antimatter", "void_energy", "final/")) {
            return require("endgame_materials");
        }
        if (contains(path, normalizedMachine, normalizedResult, "nuclear", "uranium", "plutonium", "mox",
                "fuel_assembly", "gas_centrifuge")) {
            return require("nuclear_fuel_cycle");
        }
        if (contains(path, normalizedMachine, normalizedResult, "cryogenic", "helium", "superconduct",
                "magnetic_confinement", "fusion")) {
            return require("cryogenic_superconducting");
        }
        if (contains(path, normalizedMachine, normalizedResult, "petroleum", "oil_palm", "naphtha",
                "hydrocarbon", "steam_cracker")) {
            return require("petrochemical_cracking");
        }
        if (contains(path, normalizedMachine, normalizedResult, "chlor_alkali", "polymer", "plastic",
                "vinyl_chloride", "rubber_processing")) {
            return require("chlor_alkali_polymer");
        }
        if (contains(path, normalizedMachine, normalizedResult, "industrial_gas", "catalyst", "ammonia",
                "compressed_air")) {
            return require("industrial_gas_synthesis");
        }
        if (contains(path, normalizedMachine, normalizedResult, "quantum", "nanomaterial", "silicon",
                "optics", "microwave", "surface_engineering", "powder_metallurgy", "precision")) {
            return require("precision_materials");
        }
        if (contains(path, normalizedMachine, normalizedResult, "multiblock", "space_compute_station",
                "relay_signal_station", "planetary_probe", "superconducting_factory")) {
            return require("multiblock_startup");
        }
        if (contains(path, normalizedMachine, normalizedResult, "steam", "boiler", "turbine", "stirling")) {
            return require("steam_cycle");
        }
        if (contains(path, normalizedMachine, normalizedResult, "sorghum", "biochemistry", "ferment",
                "biomass", "pulp", "tree", "sisal", "eucalyptus")) {
            return require("biofuel_biorefinery");
        }
        if (contains(path, normalizedMachine, normalizedResult, "crushing", "crusher", "ore_washing",
                "beneficiation")) {
            return require("mineral_beneficiation");
        }
        if (contains(path, normalizedMachine, normalizedResult, "primitive", "animal_power", "millstone")) {
            return require("raw_material_preparation");
        }
        if (contains(path, normalizedMachine, normalizedResult, "iron", "copper", "aluminum", "nonferrous",
                "refractory", "rare_earth", "molten_salt", "smelting")) {
            return require("metal_smelting");
        }
        if (contains(path, normalizedMachine, normalizedResult, "standard_industry", "fastener", "bearing",
                "gear", "shaft", "casing", "conduit", "pipe", "fitting", "mechanical")) {
            return require("standard_components");
        }
        return require("general_fabrication");
    }

    private static RecipeArchetype forModule(IndustrialProcessModule module) {
        return switch (module) {
            case PRIMITIVE -> require("raw_material_preparation");
            case SORGHUM_BIOPLASTIC, RUBBER_TREE, OIL_PALM, PINE_TREE, EUCALYPTUS_TREE, EUCOMMIA_TREE,
                    LACQUER_TREE, CASTOR, SISAL, JOJOBA, PAPER_PACKAGING, BIOCHEMISTRY ->
                    require("biofuel_biorefinery");
            case IRON_METALLURGY, COPPER_METALLURGY, ALUMINUM_METALLURGY ->
                    require("metal_smelting");
            case NONFERROUS_METALLURGY, REFRACTORY_METALLURGY, RARE_EARTH_METALLURGY,
                    DISPERSED_METAL_RECOVERY, NONMETALLIC_MINERALS, PRECIOUS_METAL ->
                    require("precision_materials");
            case CHLOR_ALKALI, ELECTROCHEMISTRY, PLASTIC_PROCESSING, RUBBER_PROCESSING ->
                    require("chlor_alkali_polymer");
            case INDUSTRIAL_GASES, INDUSTRIAL_CATALYSIS -> require("industrial_gas_synthesis");
            case NANOMATERIALS, OPTICS, MICROWAVE, QUANTUM_INDUSTRY, SILICON_INDUSTRY,
                    PRECISION_MANUFACTURING, SUPERALLOYS -> require("precision_materials");
            case CERAMICS, TEXTILE_COMPOSITES, SURFACE_ENGINEERING, POWDER_METALLURGY ->
                    require("precision_materials");
            case STANDARD_INDUSTRY, FLUID_DYNAMICS, COMPRESSED_AIR_SYSTEM, INDUSTRIAL_WATER_TREATMENT ->
                    require("standard_components");
            case CRYOGENIC_ENGINEERING, FUSION_FUEL, HELIUM3_EXTRACTION ->
                    require("cryogenic_superconducting");
            case NUCLEAR_FUEL_CYCLE -> require("nuclear_fuel_cycle");
            case INTEGRATION_FABRIC -> require("domain_infusion");
            case REFRIGERATION -> require("steam_cycle");
            case PETROLEUM -> require("petrochemical_cracking");
        };
    }

    public static List<String> validateCatalog() {
        long unique = ARCHETYPES.stream().map(RecipeArchetype::id).distinct().count();
        if (unique != ARCHETYPES.size()) {
            return List.of("Recipe archetype catalog contains duplicate IDs.");
        }
        return ARCHETYPES.stream()
                .sorted(Comparator.comparingInt(RecipeArchetype::firstStage).thenComparing(RecipeArchetype::id))
                .filter(archetype -> archetype.legacyComponents().size() < 2 || archetype.jeiCategory().isBlank())
                .map(archetype -> "Recipe archetype is missing legacy components or JEI category: " + archetype.id())
                .toList();
    }

    private static RecipeArchetype require(String id) {
        return byId(id).orElseThrow(() -> new IllegalStateException("Missing recipe archetype: " + id));
    }

    private static boolean contains(String path, String machine, String result, String... tokens) {
        for (String token : tokens) {
            if (path.contains(token) || machine.contains(token) || result.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static RecipeArchetype archetype(String id, int firstStage, int lastStage, String machineFamily,
                                              String inputState, String batchGuideline, String recoveryPolicy,
                                              String jeiCategory, String failureState, String... legacyComponents) {
        return new RecipeArchetype(id, firstStage, lastStage, machineFamily, inputState, batchGuideline,
                recoveryPolicy, jeiCategory, failureState, List.of(legacyComponents));
    }
}
