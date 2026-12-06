package com.halfsword.ultratech.content;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Authoritative contract for the twenty cross-system industrial handoffs.
 *
 * <p>The same definition is consumed by datagen, JEI, research-terminal
 * recommendations, machine status indicators and item tooltips. Keeping the
 * progression contract here prevents a recipe, handbook page and UI hint from
 * drifting apart.</p>
 */
public final class IndustrialIntegrationLink {
    public static final List<Link> LINKS = List.of(
            link("biomass_pulp", 12, 3, 12, 1_200, 180, 90, 0,
                    "Plant and forestry", "Paper and biochemistry",
                    "pulp_digester", "paper_headbox", "biomass_pretreatment_reactor",
                    items("empty_palm_bunch", 2), fluid("minecraft:water", 250),
                    items("biomass_pulp", 2), fluid("biomass_slurry", 250)),
            link("fusion_fuel", 24, 20, 24, 4_800, 240, 600, 0,
                    "Fusion fuel cycle", "Fusion reactors",
                    "fusion_fuel_mixer", "fusion_fuel_injector", "helium3_liquefier",
                    fluid("fusion_deuterium_gas", 100), fluid("fusion_tritium_gas", 100),
                    fluid("dt_fuel", 200)),
            link("tree_extract_chemicals", 12, 5, 12, 1_200, 220, 120, 10,
                    "Tree extraction", "Resin, adhesive and coating chemistry",
                    "rosin_refining_kettle", "turpentine_rectifier", "pine_adhesive_reactor",
                    fluid("crude_rosin", 300), fluid("refined_turpentine", 100),
                    items("pine_adhesive", 2)),
            link("tannin_water_treatment", 12, 5, 12, 1_200, 180, 110, 0,
                    "Eucalyptus extraction", "Industrial water treatment",
                    "water_coagulation_reactor",
                    items("tannin_powder", 1), fluid("lifted_water", 250),
                    fluid("coagulated_water", 250)),
            link("palm_biodiesel_logistics", 10, 5, 10, 1_000, 160, 80, 0,
                    "Oil palm", "Combustion logistics",
                    "piston_combustion_engine", "turbo_combustion_engine",
                    fluid("palm_biodiesel", 100),
                    items("piston_combustion_engine", 1)),
            link("rubber_pressure_seal", 12, 8, 12, 1_200, 180, 100, 0,
                    "Rubber and Eucommia", "Standard industry and fluid mechanics",
                    "seal_vulcanizer",
                    items("compounded_rubber", 1),
                    items("vulcanized_seal", 2)),
            link("chlorine_pvc", 12, 12, 12, 1_200, 220, 36, 0,
                    "Chlor-alkali", "Plastic processing",
                    "chlor_alkali_chlorination_reactor",
                    fluid("ethylene", 300), fluid("chlor_alkali_chlorine", 300),
                    fluid("chlor_alkali_vinyl_chloride", 500)),
            link("caustic_pulp_alumina", 13, 12, 13, 1_300, 240, 110, 30,
                    "Chlor-alkali", "Paper and aluminum processing",
                    "pulp_digester", "aluminum_digestion_reactor",
                    fluid("chlor_alkali_sodium_hydroxide", 250), items("pine_wood_chip", 2),
                    items("raw_pulp", 2), fluid("black_liquor", 150)),
            link("gas_catalyst", 17, 15, 17, 1_700, 260, 160, 0,
                    "Industrial gases", "Industrial catalysts",
                    "industrial_gas_purifier", "carrier_calcination_furnace",
                    "active_component_impregnation_machine", "catalyst_regeneration_furnace",
                    fluid("high_purity_nitrogen", 150), fluid("high_purity_hydrogen", 450),
                    fluid("ammonia", 300), items("impregnated_catalyst", 1)),
            link("ceramic_electronics", 17, 15, 17, 1_700, 280, 220, 0,
                    "Ceramics and nanomaterials", "Microwave electronics",
                    "ceramic_high_temperature_sintering_furnace", "magnetron",
                    items("electronic_ceramic_substrate", 1), items("ferrite_magnetic_core", 1),
                    items("magnetron_module", 1)),
            link("nano_specialty_materials", 22, 16, 22, 2_200, 320, 420, 0,
                    "Nanomaterials", "Catalyst, composite and quantum industry",
                    "catalyst_carrier_forming_machine", "prepreg_preparation_machine",
                    "quantum_dot_self_assembly_reactor",
                    items("nano_silica_powder", 1), items("nano_alumina_powder", 1),
                    items("carrier_green_body", 1), items("quantum_dot_colloid_capsule", 1)),
            link("silicon_quantum", 22, 16, 22, 2_200, 360, 520, 0,
                    "Silicon semiconductor", "Quantum industry",
                    "quantum_electron_beam_lithography_system", "quantum_sensor_packager",
                    "quantum_communication_module_assembler",
                    items("deposited_silicon_wafer", 1), items("independent_packaged_chip", 1),
                    items("quantum_sensor", 1), items("quantum_communication_module", 1)),
            link("optics_precision", 22, 15, 22, 2_200, 300, 360, 0,
                    "Optics", "Laser processing, radar and quantum communications",
                    "laser_cladding_machine", "microwave_radar_station",
                    items("laser_crystal", 1), items("ar_coated_optics", 1),
                    items("laser_clad_component", 1), items("microwave_radar_data", 1)),
            link("fusion_first_wall", 24, 18, 24, 2_400, 320, 520, 0,
                    "Surface engineering and superalloys", "Fusion fuel handling",
                    "fusion_fuel_injector",
                    items("fusion_first_wall_material", 1), fluid("dt_fuel", 200),
                    items("fusion_fuel_target", 2)),
            link("powder_precision_parts", 15, 14, 15, 1_500, 220, 180, 0,
                    "Powder metallurgy", "Standard industry",
                    "parts_packaging_machine",
                    items("powder_metallurgy_gear", 1), items("machined_gear_blank", 1),
                    items("precision_gear", 1)),
            link("ruins_research", 29, 21, 29, 2_900, 600, 50_000, 0,
                    "Space ruins and artifact analysis", "Research progression",
                    "artifact_analysis_terminal",
                    items("lunar_tech_fragment", 1),
                    items("research_data_stage_25", 1)),
            link("helium3_fusion", 24, 22, 24, 2_400, 260, 600, 0,
                    "Helium-3 extraction", "Helium fusion",
                    "helium3_liquefier", "helium_fusion_reactor",
                    fluid("liquid_helium3", 100), fluid("fusion_deuterium_gas", 100),
                    fluid("helium3_deuterium_fuel", 200)),
            link("superconducting_containment", 29, 22, 29, 2_900, 360, 800, 0,
                    "Superconducting technology", "Antimatter and singularity systems",
                    "superconductivity_test_platform",
                    items("superconducting_solenoid_coil", 4), fluid("liquid_helium", 250),
                    items("magnetic_confinement_bottle", 1), items("superconducting_magnet", 1)),
            link("scifi_cosmic_machine", 30, 30, 30, 3_000, 800, 60_000_000, 0,
                    "Sci-Fi Industry 2.0", "Independent cosmic machines",
                    "cosmic_string_forge", "pascal_engine", "temporal_translocator",
                    items("cosmic_string_fragment", 4), fluid("vacuum_energy_liquid", 250),
                    items("cosmic_string_wire", 1), items("temporal_completion_capsule", 1)),
            link("final_cosmic_projects", 30, 30, 30, 3_000, 1_800, 1_000_000_000, 0,
                    "Topology and negative energy", "Final cosmic projects",
                    "cosmic_gate",
                    items("closed_loop_space_node", 4), items("space_topology_crystal", 8),
                    fluid("negative_energy_beam", 1_000),
                    items("stable_wormhole", 1), items("warp_drive_core", 1))
    );

    private static final Map<String, Link> BY_ID;
    private static final Map<String, List<Link>> BY_MACHINE;
    /**
     * Every declared link that can emit a secondary stream has a documented
     * lower-efficiency outlet. Recipe definitions remain in ModRecipeProvider;
     * this map makes the outlet auditable by tooling, JEI and handbook exports.
     */
    public static final Map<String, String> BYPRODUCT_RECOVERY_ROUTES = Map.of(
            "tree_extract_chemicals", "industrial_loops/biomass/pyrolysis",
            "caustic_pulp_alumina", "industrial_loops/recovery/black_liquor_reclaim"
    );

    static {
        Map<String, Link> byId = new LinkedHashMap<>();
        Map<String, List<Link>> byMachine = new LinkedHashMap<>();
        for (Link link : LINKS) {
            byId.put(link.id(), link);
            for (String machineId : link.machineIds()) {
                byMachine.computeIfAbsent(machineId, ignored -> new ArrayList<>()).add(link);
            }
        }
        BY_ID = Collections.unmodifiableMap(byId);
        Map<String, List<Link>> immutableMachineMap = new LinkedHashMap<>();
        byMachine.forEach((id, links) -> immutableMachineMap.put(id, List.copyOf(links)));
        BY_MACHINE = Collections.unmodifiableMap(immutableMachineMap);
    }

    private IndustrialIntegrationLink() {
    }

    public static Optional<Link> byId(String id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    public static List<Link> forMachine(String machineId) {
        return BY_MACHINE.getOrDefault(machineId, List.of());
    }

    public static List<Link> forEndpoint(ResourceLocation id, boolean fluid) {
        return LINKS.stream()
                .filter(link -> link.usesEndpoint(id, fluid))
                .toList();
    }

    public static Optional<String> recoveryRouteFor(Link link) {
        return Optional.ofNullable(BYPRODUCT_RECOVERY_ROUTES.get(link.id()));
    }

    public static Link recommendedForStage(int stage) {
        int normalizedStage = Math.max(1, Math.min(30, stage));
        return LINKS.stream()
                .filter(link -> link.unlockStage() >= normalizedStage)
                .findFirst()
                .orElse(LINKS.get(LINKS.size() - 1));
    }

    public record Endpoint(ResourceLocation id, int amount, boolean fluid) {
        public Endpoint {
            amount = Math.max(1, amount);
        }

        public String bucketPath() {
            return id.getNamespace().equals(UltraTech.MODID) ? id.getPath() + "_bucket" : "";
        }
    }

    public record Link(String id, int unlockStage, int sourceStage, int destinationStage,
                       int researchCost, int processingTime, int energyPerTick, int byproductPercent,
                       String sourceSystem, String destinationSystem, List<String> machineIds,
                       List<Endpoint> inputs, List<Endpoint> outputs, SpiralContract spiral) {
        public Link {
            unlockStage = Math.max(Math.max(sourceStage, destinationStage), unlockStage);
            machineIds = List.copyOf(machineIds);
            inputs = List.copyOf(inputs);
            outputs = List.copyOf(outputs);
        }

        public String titleKey() {
            return "integration.ultratech." + id + ".title";
        }

        public String recommendationKey() {
            return "integration.ultratech." + id + ".recommendation";
        }

        public String sourceKey() {
            return "integration.ultratech." + id + ".source";
        }

        public String destinationKey() {
            return "integration.ultratech." + id + ".destination";
        }

        public boolean usesEndpoint(ResourceLocation endpoint, boolean fluid) {
            return inputs.stream().anyMatch(value -> value.fluid() == fluid && value.id().equals(endpoint))
                    || outputs.stream().anyMatch(value -> value.fluid() == fluid && value.id().equals(endpoint));
        }

        public boolean handlesMachine(String machineId) {
            return machineIds.contains(machineId);
        }
    }

    /**
     * Player-facing progression contract. It keeps every cross-system bridge
     * tied to an earlier factory rather than treating it as an isolated recipe.
     */
    public record SpiralContract(List<String> legacyComponents, String bottleneckKey,
                                 String breakthroughKey, SpiralAuxiliaryKind auxiliaryKind,
                                 String crossingRewardKey, boolean terminalFeedback) {
        public SpiralContract {
            legacyComponents = List.copyOf(legacyComponents);
            if (legacyComponents.size() < 2) {
                throw new IllegalArgumentException("Spiral contracts require at least two legacy components");
            }
        }
    }

    private static Link link(String id, int stage, int sourceStage, int destinationStage,
                             int researchCost, int processingTime, int energyPerTick, int byproductPercent,
                             String sourceSystem, String destinationSystem, String machine,
                             Endpoint... endpoints) {
        return link(id, stage, sourceStage, destinationStage, researchCost, processingTime, energyPerTick,
                byproductPercent, sourceSystem, destinationSystem, List.of(machine), endpoints);
    }

    private static Link link(String id, int stage, int sourceStage, int destinationStage,
                             int researchCost, int processingTime, int energyPerTick, int byproductPercent,
                             String sourceSystem, String destinationSystem, String machineOne, String machineTwo,
                             Endpoint... endpoints) {
        return link(id, stage, sourceStage, destinationStage, researchCost, processingTime, energyPerTick,
                byproductPercent, sourceSystem, destinationSystem, List.of(machineOne, machineTwo), endpoints);
    }

    private static Link link(String id, int stage, int sourceStage, int destinationStage,
                             int researchCost, int processingTime, int energyPerTick, int byproductPercent,
                             String sourceSystem, String destinationSystem, String machineOne, String machineTwo,
                             String machineThree, Endpoint... endpoints) {
        return link(id, stage, sourceStage, destinationStage, researchCost, processingTime, energyPerTick,
                byproductPercent, sourceSystem, destinationSystem,
                List.of(machineOne, machineTwo, machineThree), endpoints);
    }

    private static Link link(String id, int stage, int sourceStage, int destinationStage,
                             int researchCost, int processingTime, int energyPerTick, int byproductPercent,
                             String sourceSystem, String destinationSystem, String machineOne, String machineTwo,
                             String machineThree, String machineFour, Endpoint... endpoints) {
        return link(id, stage, sourceStage, destinationStage, researchCost, processingTime, energyPerTick,
                byproductPercent, sourceSystem, destinationSystem,
                List.of(machineOne, machineTwo, machineThree, machineFour), endpoints);
    }

    private static Link link(String id, int stage, int sourceStage, int destinationStage,
                             int researchCost, int processingTime, int energyPerTick, int byproductPercent,
                             String sourceSystem, String destinationSystem, List<String> machines,
                             Endpoint... endpoints) {
        List<Endpoint> inputs = new ArrayList<>();
        List<Endpoint> outputs = new ArrayList<>();
        boolean output = false;
        for (Endpoint endpoint : endpoints) {
            if (!output) {
                inputs.add(endpoint);
                if (inputs.size() >= 2) {
                    output = true;
                }
            } else {
                outputs.add(endpoint);
            }
        }
        if (outputs.isEmpty() && !inputs.isEmpty()) {
            outputs.add(inputs.remove(inputs.size() - 1));
        }
        return new Link(id, stage, sourceStage, destinationStage, researchCost, processingTime, energyPerTick,
                byproductPercent, sourceSystem, destinationSystem, machines, inputs, outputs,
                spiral(id, stage));
    }

    private static Endpoint items(String path, int amount) {
        return new Endpoint(UltraTech.id(path), amount, false);
    }

    private static SpiralContract spiral(String id, int stage) {
        if (stage <= 4) {
            return new SpiralContract(List.of("wooden_gear", "wooden_frame"),
                    "mechanical_torque", "gearbox_torque", SpiralAuxiliaryKind.MECHANICAL_ASSIST_MODULE,
                    "mechanical_legacy_upgrade", false);
        }
        if (stage <= 8) {
            return new SpiralContract(List.of("copper_pipe", "safety_valve"),
                    "steam_pressure", "high_pressure_preheat", SpiralAuxiliaryKind.THERMAL_PREHEATER_MODULE,
                    "steam_legacy_upgrade", false);
        }
        if (stage <= 12) {
            return new SpiralContract(List.of("steel_pressure_vessel", "pressure_gauge"),
                    "fuel_throughput", "combustion_stability", SpiralAuxiliaryKind.COMBUSTION_STABILIZER_MODULE,
                    "combustion_legacy_upgrade", false);
        }
        if (stage <= 20) {
            return new SpiralContract(List.of("copper_wire", "basic_circuit"),
                    "grid_instability", "regulated_power_grid", SpiralAuxiliaryKind.GRID_REGULATOR_MODULE,
                    "grid_legacy_upgrade", false);
        }
        if (stage <= 29) {
            return new SpiralContract(List.of("steel_pressure_vessel", "copper_pipe"),
                    "cryogenic_heat_leak", "coolant_recirculation", SpiralAuxiliaryKind.CRYOGENIC_RECIRCULATION_MODULE,
                    "cryogenic_legacy_upgrade", false);
        }
        return new SpiralContract(List.of("wooden_gear", "copper_pipe"),
                "terminal_energy_density", "singularity_retrofit", SpiralAuxiliaryKind.SINGULARITY_RETROFIT_MODULE,
                "singularity_legacy_upgrade", true);
    }

    private static Endpoint fluid(String path, int amount) {
        return new Endpoint(location(path), amount, true);
    }

    private static ResourceLocation location(String id) {
        int separator = id.indexOf(':');
        return separator >= 0
                ? ResourceLocation.fromNamespaceAndPath(id.substring(0, separator), id.substring(separator + 1))
                : UltraTech.id(id);
    }
}
