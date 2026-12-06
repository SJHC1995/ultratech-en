package com.halfsword.ultratech.content;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Player-facing routes are intentionally compact: representative chains stay
 * visible while specialist machines remain optional alternatives or recovery.
 */
public record IndustrialRoute(
        String id,
        String archetypeId,
        int firstStage,
        int lastStage,
        String capability,
        String alternativeRoute,
        String recoveryRoute,
        String jeiCategory,
        String statusIcon,
        List<String> integrationLinks
) {
    public static final List<IndustrialRoute> ROUTES = List.of(
            route("mechanical_foundation", "raw_material_preparation", 1, 4,
                    "stable_mechanical_preparation", "vanilla_smelting", "tailings_to_building",
                    "crushing", "mechanical", List.of()),
            route("mineral_to_metal", "mineral_beneficiation", 3, 10,
                    "continuous_mineral_supply", "direct_smelting", "slag_and_tailings_recovery",
                    "industrial_process", "materials", List.of()),
            route("standard_parts_backbone", "standard_components", 4, 15,
                    "shared_machine_components", "powder_metallurgy_parts", "scrap_remelt",
                    "industrial_process", "components", List.of("powder_precision_parts")),
            route("thermal_logistics", "steam_cycle", 5, 12,
                    "continuous_steam_and_condensate", "stirling_heat_work", "condensate_recovery",
                    "industrial_process", "thermal", List.of()),
            route("biobased_industry", "biofuel_biorefinery", 6, 12,
                    "renewable_fuel_and_fiber", "palm_biodiesel", "biomass_and_black_liquor_recovery",
                    "industrial_process", "biomass", List.of(
                    "biomass_pulp", "tree_extract_chemicals", "tannin_water_treatment",
                    "palm_biodiesel_logistics", "rubber_pressure_seal")),
            route("petrochemical_platform", "petrochemical_cracking", 12, 18,
                    "bulk_olefin_and_aromatic_supply", "bio_based_chemical_feed", "off_gas_scrubbing",
                    "industrial_loop", "chemical", List.of("chlorine_pvc", "caustic_pulp_alumina")),
            route("electrochemical_polymer", "chlor_alkali_polymer", 12, 18,
                    "corrosion_resistant_polymers", "natural_rubber_line", "polymer_regrind",
                    "industrial_process", "electrochemical", List.of("chlorine_pvc", "caustic_pulp_alumina")),
            route("gas_and_catalyst", "industrial_gas_synthesis", 14, 20,
                    "high_purity_process_gases", "stored_process_gas", "catalyst_regeneration",
                    "industrial_process", "gas", List.of("gas_catalyst")),
            route("precision_campus", "precision_materials", 15, 22,
                    "clean_precision_components", "powder_precision_parts", "reject_material_recovery",
                    "industrial_process", "precision", List.of(
                    "ceramic_electronics", "nano_specialty_materials", "silicon_quantum", "optics_precision")),
            route("ae2_factory_fabric", "ae2_factory_network", 15, 26,
                    "classified_subnets_and_checked_contracts", "core_logistics_interface",
                    "contract_recovery_or_backpressure", "industrial_process", "network", List.of()),
            route("three_domain_infusion", "domain_infusion", 16, 26,
                    "energy_bound_industrial_materials", "core_infused_substrates",
                    "failure_fragment_recovery", "industrial_process", "infusion", List.of()),
            route("cryogenic_field_infrastructure", "cryogenic_superconducting", 20, 29,
                    "high_field_containment", "helium3_fusion", "cryogen_and_coil_recovery",
                    "industrial_process", "cryogenic", List.of(
                    "fusion_fuel", "fusion_first_wall", "helium3_fusion", "superconducting_containment")),
            route("nuclear_material_cycle", "nuclear_fuel_cycle", 20, 25,
                    "closed_fuel_and_isotope_cycle", "fusion_power", "mox_and_vitrified_waste",
                    "industrial_process", "nuclear", List.of()),
            route("large_scale_infrastructure", "multiblock_startup", 21, 30,
                    "parallelized_industrial_infrastructure", "distributed_machine_cluster", "maintenance_recovery",
                    "industrial_process", "infrastructure", List.of("ruins_research")),
            route("cosmic_materials", "endgame_materials", 26, 30,
                    "spacetime_and_topology_materials", "quantum_acceleration", "exotic_waste_reclaim",
                    "industrial_process", "cosmic", List.of("scifi_cosmic_machine", "final_cosmic_projects")),
            route("terminal_compression", "avaritia_terminal_synthesis", 26, 30,
                    "terminal_preform_compression", "core_terminal_foundry", "terminal_fragment_recovery",
                    "industrial_process", "terminal", List.of()),
            route("circular_reclamation", "circular_recovery", 4, 30,
                    "waste_to_secondary_feed", "explicit_disposal", "lower_efficiency_reuse",
                    "industrial_loop", "recovery", List.of())
    );

    private static final Map<String, IndustrialRoute> BY_ID = ROUTES.stream()
            .collect(Collectors.toUnmodifiableMap(IndustrialRoute::id, value -> value));

    public IndustrialRoute {
        if (id.isBlank() || firstStage < 1 || lastStage > 30 || firstStage > lastStage) {
            throw new IllegalArgumentException("Invalid industrial route: " + id);
        }
        integrationLinks = List.copyOf(integrationLinks);
        if (RecipeArchetype.byId(archetypeId).isEmpty()) {
            throw new IllegalArgumentException("Industrial route references unknown archetype: " + archetypeId);
        }
    }

    public static Optional<IndustrialRoute> byId(String id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    public String translationKey() {
        return "industrial_route.ultratech." + id;
    }

    public String fallbackKey() {
        return translationKey() + ".fallback";
    }

    public String recoveryKey() {
        return translationKey() + ".recovery";
    }

    public static IndustrialRoute forRecipe(ResourceLocation recipeId, RecipeArchetype archetype, String integrationLink) {
        Optional<IndustrialRoute> explicitRoute = forIntegrationLink(integrationLink);
        if (explicitRoute.isPresent()) {
            return explicitRoute.get();
        }
        return byArchetype(archetype.id());
    }

    public static Optional<IndustrialRoute> forIntegrationLink(String integrationLink) {
        if (integrationLink == null || integrationLink.isBlank()) {
            return Optional.empty();
        }
        return ROUTES.stream()
                .filter(route -> route.integrationLinks().contains(integrationLink))
                .findFirst();
    }

    public static List<String> validateCatalog() {
        List<String> issues = new ArrayList<>();
        for (IndustrialRoute route : ROUTES) {
            RecipeArchetype archetype = RecipeArchetype.byId(route.archetypeId()).orElseThrow();
            if (route.firstStage() < archetype.firstStage() || route.lastStage() > archetype.lastStage()) {
                issues.add("Industrial route stage range exceeds its archetype: " + route.id());
            }
            for (String integrationId : route.integrationLinks()) {
                if (IndustrialIntegrationLink.byId(integrationId).isEmpty()) {
                    issues.add("Industrial route references unknown integration link: " + route.id() + " -> " + integrationId);
                }
            }
        }
        for (IndustrialIntegrationLink.Link link : IndustrialIntegrationLink.LINKS) {
            boolean found = ROUTES.stream().anyMatch(route -> route.integrationLinks().contains(link.id()));
            if (!found) {
                issues.add("Integration link is not assigned to an industrial route: " + link.id());
            }
        }
        return issues;
    }

    private static IndustrialRoute byArchetype(String archetypeId) {
        return ROUTES.stream()
                .filter(route -> route.archetypeId().equals(archetypeId))
                .findFirst()
                .orElseGet(() -> BY_ID.get("standard_parts_backbone"));
    }

    private static IndustrialRoute route(String id, String archetypeId, int firstStage, int lastStage,
                                         String capability, String alternativeRoute, String recoveryRoute,
                                         String jeiCategory, String statusIcon, List<String> integrationLinks) {
        return new IndustrialRoute(id, archetypeId, firstStage, lastStage, capability, alternativeRoute,
                recoveryRoute, jeiCategory, statusIcon, integrationLinks);
    }
}
