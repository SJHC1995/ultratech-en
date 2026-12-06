package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Original player-facing contract layered over an existing industrial route.
 *
 * <p>The fields are deliberately qualitative. They encode UltraTech's own
 * consumer, automation, operating, recovery, and next-objective requirements;
 * no third-party recipe, task, identifier, or numeric balance data is stored
 * here.</p>
 */
public record IndustrialRouteContract(
        String routeId,
        String firstConsumer,
        String energyLogisticsConstraint,
        String batchBoundary,
        String automationExit,
        String recoveryAction,
        String failureState,
        String nextObjective,
        List<String> evidenceTags
) {
    public static final List<IndustrialRouteContract> CONTRACTS = List.of(
            contract("mechanical_foundation", "mineral_to_metal", "su_shaft_load_and_raw_feed",
                    "prepared_raw_material_buffer", "powered_crushing_line", "tailings_to_building",
                    "missing_rotation_or_output_backpressure", "continuous_mineral_supply",
                    "automation_exit", "recovery_outlet", "visible_next_objective"),
            contract("mineral_to_metal", "standard_parts_backbone", "mechanical_to_thermal_material_buffer",
                    "beneficiated_ore_batch", "continuous_ore_preparation", "slag_and_tailings_recovery",
                    "input_grade_or_throughput_shortfall", "shared_machine_components",
                    "batch_boundary", "consumer_before_stockpiling", "recovery_outlet"),
            contract("standard_parts_backbone", "precision_campus", "component_bus_and_fe_distribution",
                    "shared_component_lot", "standardized_component_assembly", "scrap_remelt",
                    "component_shortage_or_output_backpressure", "regulated_electrical_assembly",
                    "automation_exit", "first_consumer", "parallelization"),
            contract("thermal_logistics", "standard_parts_backbone", "fuel_water_pressure_and_condensate_loop",
                    "steam_buffer_cycle", "continuous_steam_bus", "condensate_recovery",
                    "fuel_shortage_pressure_loss_or_full_condensate", "regulated_electrical_grid",
                    "energy_infrastructure", "recovery_outlet", "visible_constraint"),
            contract("biobased_industry", "petrochemical_platform", "renewable_feed_and_fluid_logistics",
                    "biomass_processing_batch", "renewable_feed_processing", "biomass_and_black_liquor_recovery",
                    "feedstock_gap_or_liquid_output_backpressure", "bulk_chemical_feed",
                    "alternative_route", "recovery_outlet", "renewable_supply"),
            contract("petrochemical_platform", "electrochemical_polymer", "bulk_fluid_gas_and_scrubber_capacity",
                    "cracking_fraction_batch", "continuous_fractionation_and_scrubbing", "off_gas_scrubbing",
                    "gas_backpressure_or_missing_scrubber", "corrosion_resistant_polymer_line",
                    "batch_boundary", "logistics_constraint", "recovery_outlet"),
            contract("electrochemical_polymer", "precision_campus", "regulated_fe_brine_and_corrosion_service",
                    "polymer_feed_batch", "electrochemical_polymer_automation", "polymer_regrind",
                    "corrosion_service_or_polymer_output_full", "clean_precision_components",
                    "automation_exit", "energy_constraint", "recovery_outlet"),
            contract("gas_and_catalyst", "precision_campus", "purity_buffer_catalyst_and_process_gas",
                    "gas_catalyst_campaign", "buffered_gas_synthesis", "catalyst_regeneration",
                    "purity_shortfall_or_spent_catalyst", "clean_precision_components",
                    "operating_constraint", "recovery_outlet", "first_consumer"),
            contract("precision_campus", "cryogenic_field_infrastructure", "clean_feed_cooling_and_parallel_fe",
                    "precision_component_lot", "parallel_precision_cells", "reject_material_recovery",
                    "contaminated_feed_or_reject_buffer_full", "high_field_containment",
                    "parallelization", "visible_constraint", "recovery_outlet"),
            contract("ae2_factory_fabric", "large_scale_infrastructure", "network_contract_and_backpressure_control",
                    "classified_subnet_batch", "checked_network_automation", "contract_recovery_or_backpressure",
                    "network_contract_failure_or_storage_backpressure", "parallelized_industrial_infrastructure",
                    "automation_exit", "logistics_constraint", "recovery_outlet"),
            contract("three_domain_infusion", "cryogenic_field_infrastructure", "separate_energy_compute_and_material_inputs",
                    "energy_bound_infusion_batch", "controlled_domain_infusion", "failure_fragment_recovery",
                    "missing_domain_input_or_compute_shortfall", "high_field_containment",
                    "separate_compute", "recovery_outlet", "visible_next_objective"),
            contract("cryogenic_field_infrastructure", "large_scale_infrastructure", "cryogen_coil_and_high_field_service",
                    "superconducting_containment_batch", "cryogenic_field_automation", "cryogen_and_coil_recovery",
                    "cryogen_loss_coil_fault_or_field_instability", "parallelized_industrial_infrastructure",
                    "maintenance", "recovery_outlet", "operating_constraint"),
            contract("nuclear_material_cycle", "cryogenic_field_infrastructure", "fuel_accounting_coolant_and_shielded_logistics",
                    "fuel_cycle_campaign", "closed_fuel_cycle_processing", "mox_and_vitrified_waste",
                    "fuel_accounting_gap_or_shielded_output_full", "high_field_containment",
                    "closed_loop", "recovery_outlet", "safety_constraint"),
            contract("large_scale_infrastructure", "cosmic_materials", "parallel_energy_logistics_and_maintenance",
                    "multiblock_startup_campaign", "distributed_machine_cluster", "maintenance_recovery",
                    "structure_fault_or_maintenance_backlog", "spacetime_and_topology_materials",
                    "parallelization", "maintenance", "visible_next_objective"),
            contract("cosmic_materials", "terminal_compression", "compute_reservation_exotic_containment_and_cross_region_logistics",
                    "cosmic_material_batch", "controlled_cosmic_processing", "exotic_waste_reclaim",
                    "compute_starvation_or_exotic_output_backpressure", "terminal_preform_compression",
                    "separate_compute", "recovery_outlet", "endgame_continuity"),
            contract("terminal_compression", "cosmic_materials", "terminal_stability_energy_and_recovery_capacity",
                    "terminal_preform_batch", "terminal_foundry_automation", "terminal_fragment_recovery",
                    "stability_loss_or_terminal_output_full", "terminal_feedback_and_spacetime_projects",
                    "batch_boundary", "recovery_outlet", "endgame_continuity"),
            contract("circular_reclamation", "standard_parts_backbone", "waste_buffer_sorting_and_secondary_feed_logistics",
                    "reclamation_sorting_batch", "secondary_feed_reclamation", "lower_efficiency_reuse",
                    "mixed_waste_input_or_recovery_output_full", "waste_to_secondary_feed",
                    "recovery_outlet", "alternative_route", "non_destructive_restart")
    );

    private static final Map<String, IndustrialRouteContract> BY_ROUTE = CONTRACTS.stream()
            .collect(Collectors.toUnmodifiableMap(IndustrialRouteContract::routeId, value -> value));

    public IndustrialRouteContract {
        if (routeId.isBlank() || firstConsumer.isBlank() || energyLogisticsConstraint.isBlank()
                || batchBoundary.isBlank() || automationExit.isBlank() || recoveryAction.isBlank()
                || failureState.isBlank() || nextObjective.isBlank() || evidenceTags.isEmpty()) {
            throw new IllegalArgumentException("Incomplete industrial route contract: " + routeId);
        }
        evidenceTags = List.copyOf(evidenceTags);
    }

    public static Optional<IndustrialRouteContract> forRoute(String routeId) {
        return Optional.ofNullable(BY_ROUTE.get(routeId));
    }

    public static List<String> validateCatalog() {
        List<String> issues = new ArrayList<>();
        for (IndustrialRoute route : IndustrialRoute.ROUTES) {
            IndustrialRouteContract contract = BY_ROUTE.get(route.id());
            if (contract == null) {
                issues.add("Industrial route has no player-facing contract: " + route.id());
                continue;
            }
            if (!contract.recoveryAction().equals(route.recoveryRoute())) {
                issues.add("Route contract recovery does not match route recovery: " + route.id());
            }
            if (IndustrialRoute.byId(contract.firstConsumer()).isEmpty()
                    && !contract.firstConsumer().equals(route.capability())) {
                issues.add("Route contract first consumer is not a route or route capability: "
                        + route.id() + " -> " + contract.firstConsumer());
            }
        }
        for (IndustrialRouteContract contract : CONTRACTS) {
            if (IndustrialRoute.byId(contract.routeId()).isEmpty()) {
                issues.add("Route contract references unknown industrial route: " + contract.routeId());
            }
        }
        return issues;
    }

    private static IndustrialRouteContract contract(String routeId, String firstConsumer,
                                                    String energyLogisticsConstraint, String batchBoundary,
                                                    String automationExit, String recoveryAction,
                                                    String failureState, String nextObjective,
                                                    String... evidenceTags) {
        return new IndustrialRouteContract(routeId, firstConsumer, energyLogisticsConstraint, batchBoundary,
                automationExit, recoveryAction, failureState, nextObjective, List.of(evidenceTags));
    }
}
