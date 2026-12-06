package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.List;

/**
 * Data-driven acceptance scenarios for the six established progression
 * milestones. They describe original UltraTech verification goals rather than
 * external-pack tasks or recipes.
 */
public record MilestoneAcceptanceScenario(
        String id,
        String milestoneId,
        String routeId,
        String scenarioKind,
        String successCondition,
        String failureState,
        String recoveryAction
) {
    public static final List<MilestoneAcceptanceScenario> SCENARIOS = List.of(
            scenario("mechanical_constrained_bootstrap", "mechanical_foundation", "mechanical_foundation",
                    "constrained_bootstrap", "sustained_mechanical_preparation",
                    "missing_rotation_or_raw_feed", "restore_rotation_and_tailings_output"),
            scenario("thermal_batch_scale", "thermal_logistics", "thermal_logistics",
                    "batch_scale", "continuous_steam_and_condensate",
                    "fuel_water_or_pressure_shortfall", "restore_fuel_water_and_condensate_loop"),
            scenario("electric_recovery_restart", "electric_automation", "standard_parts_backbone",
                    "recovery_restart", "regulated_component_assembly",
                    "grid_shortfall_or_component_backpressure", "restore_grid_and_scrap_remelt_route"),
            scenario("precision_parallel_expansion", "precision_materials", "precision_campus",
                    "parallel_expansion", "clean_parallel_material_cells",
                    "contaminated_feed_or_reject_buffer_full", "restore_clean_feed_and_reject_recovery"),
            scenario("field_containment_recovery", "field_infrastructure", "cryogenic_field_infrastructure",
                    "containment_recovery", "stable_high_field_service",
                    "cryogen_loss_or_field_instability", "restore_cryogen_coil_and_containment_service"),
            scenario("cosmic_terminal_cycle", "cosmic_industry", "terminal_compression",
                    "terminal_cycle", "controlled_terminal_output_and_reclaim",
                    "compute_starvation_or_terminal_backpressure", "restore_compute_reservation_and_fragment_recovery")
    );

    public MilestoneAcceptanceScenario {
        if (id.isBlank() || milestoneId.isBlank() || routeId.isBlank() || scenarioKind.isBlank()
                || successCondition.isBlank() || failureState.isBlank() || recoveryAction.isBlank()) {
            throw new IllegalArgumentException("Incomplete milestone acceptance scenario: " + id);
        }
    }

    public static List<String> validateCatalog() {
        List<String> issues = new ArrayList<>();
        for (ProgressionMilestone milestone : ProgressionMilestone.MILESTONES) {
            long scenarioCount = SCENARIOS.stream().filter(scenario -> scenario.milestoneId().equals(milestone.id())).count();
            if (scenarioCount != 1L) {
                issues.add("Milestone must have exactly one acceptance scenario: " + milestone.id());
            }
        }
        for (MilestoneAcceptanceScenario scenario : SCENARIOS) {
            boolean knownMilestone = ProgressionMilestone.MILESTONES.stream()
                    .anyMatch(milestone -> milestone.id().equals(scenario.milestoneId()));
            if (!knownMilestone) {
                issues.add("Acceptance scenario references unknown milestone: " + scenario.id());
            }
            if (IndustrialRoute.byId(scenario.routeId()).isEmpty()) {
                issues.add("Acceptance scenario references unknown industrial route: " + scenario.id());
            }
        }
        return issues;
    }

    private static MilestoneAcceptanceScenario scenario(String id, String milestoneId, String routeId,
                                                         String scenarioKind, String successCondition,
                                                         String failureState, String recoveryAction) {
        return new MilestoneAcceptanceScenario(id, milestoneId, routeId, scenarioKind, successCondition,
                failureState, recoveryAction);
    }
}
