package com.halfsword.ultratech.content;

import java.util.List;

/**
 * The ten recurring construction peaks. Existing controllers remain the
 * runtime owners; this contract supplies stage, startup, legacy and recovery
 * requirements to research, JEI and audit tooling.
 */
public record CoreFacilityProfile(
        String id,
        int firstStage,
        int lastStage,
        String representativeController,
        String capability,
        String legacyComponentA,
        int legacyComponentAStage,
        String legacyComponentB,
        int legacyComponentBStage,
        String startupEnergyCarrier,
        String recoveryOutlet,
        CoreFacilityRole primaryRole,
        String bottleneckRemoved,
        String startupContract,
        String operatingConstraint,
        String secondaryBenefit
) {
    public enum CoreFacilityRole {
        DISTRIBUTION("distribution"),
        THERMAL("thermal"),
        FUEL("fuel"),
        ELECTROCHEMICAL("electrochemical"),
        ASSEMBLY("assembly"),
        PURITY("purity"),
        CRYOGENIC("cryogenic"),
        FIELD("field"),
        QUANTUM("quantum"),
        COSMIC("cosmic");

        private final String id;

        CoreFacilityRole(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        public String translationKey() {
            return "core_facility_role.ultratech." + id;
        }
    }

    public static final List<CoreFacilityProfile> FACILITIES = List.of(
            facility("mechanical_transmission_hall", 1, 3, "mechanical_gearbox",
                    "su_distribution_and_mineral_preparation", "wooden_gear", 0, "copper_plate", 0,
                    "SU", "tailings_to_building", CoreFacilityRole.DISTRIBUTION,
                    "single_shaft_torque", "aligned_shaft_feed_and_tailings_bin",
                    "flow_or_wind_input_and_loaded_output_shaft", "legacy_mills_provide_auxiliary_torque"),
            facility("steamworks", 4, 6, "high_pressure_boiler",
                    "steam_condensate_and_pressure_logistics", "copper_pipe", 3, "safety_valve", 3,
                    "LOW_PRESSURE_STEAM", "condensate_return", CoreFacilityRole.THERMAL,
                    "disposable_water_and_unstable_pressure", "treated_water_valve_group_and_return_pipe",
                    "fuel_water_pressure_and_condensate_loop", "low_pressure_boilers_become_preheaters"),
            facility("fuel_refinery_island", 7, 9, "turbo_combustion_engine",
                    "continuous_fuel_and_combustion", "steel_pressure_vessel", 5, "pressure_gauge", 6,
                    "CHEMICAL_FUEL", "generation_or_scrubbing", CoreFacilityRole.FUEL,
                    "batch_fuel_and_uncontrolled_exhaust", "fuel_buffer_process_gas_and_scrubber_connection",
                    "continuous_fuel_feed_temperature_and_exhaust_route", "biofuels_remain_resilient_backup"),
            facility("electrochemical_grid_center", 10, 12, "electrochemical_grid_array",
                    "fe_grid_chlor_alkali_and_water_treatment", "copper_wire", 9, "basic_circuit", 9,
                    "FE", "off_gas_scrubbing", CoreFacilityRole.ELECTROCHEMICAL,
                    "single_converter_fe_and_unusable_brine", "brine_feed_process_gas_buffer_and_output_bus",
                    "process_gas_continuity_corrosion_service_and_scrubber", "dc_converters_become_local_regulators"),
            facility("precision_assembly_campus", 13, 15, "precision_solar_array",
                    "batch_assembly_and_material_network", "steel_rod", 11, "basic_circuit", 12,
                    "FE", "scrap_remelt", CoreFacilityRole.ASSEMBLY,
                    "manual_component_bundles_and_unbuffered_generation", "water_cooling_material_buffer_and_grid_bus",
                    "daylight_sky_exposure_cooling_and_output_storage", "photovoltaics_supply_distributed_auxiliary_power"),
            facility("high_purity_materials_plant", 16, 18, "botanic_metallurgical_infuser",
                    "polymer_catalyst_and_clean_materials", "advanced_circuit", 14, "steel_plate", 13,
                    "FE", "reject_material_recovery", CoreFacilityRole.PURITY,
                    "mixed_grade_feed_and_contaminated_catalysts", "classified_feed_clean_water_and_reject_buffer",
                    "stable_power_clean_feed_and_recovery_capacity", "prior_chemical_lines_supply_bulk_precursors"),
            facility("isotope_cryogenic_complex", 19, 21, "nuclear_salt_power_complex",
                    "fuel_cycle_and_cryogenic_service", "solar_thermal_power_field", 16, "precision_solar_array", 13,
                    "NUCLEAR_FUEL", "mox_or_vitrified_waste", CoreFacilityRole.CRYOGENIC,
                    "one_pass_fuel_and_warm_process_gases", "fuel_batch_coolant_loop_and_shielded_waste_port",
                    "continuous_coolant_fuel_accounting_and_shielded_output", "fission_loops_become_isotope_preheaters"),
            facility("superconducting_fusion_field", 22, 24, "tokamak_ring",
                    "magnetic_confinement_and_fusion", "superconducting_solenoid_coil", 20, "cryogenic_pipe", 20,
                    "FUSION_FUEL", "helium_and_coil_recovery", CoreFacilityRole.FIELD,
                    "field_loss_and_single_reactor_throughput", "charged_magnets_cryogen_loop_and_fuel_manifold",
                    "continuous_cryogen_magnet_service_and_blanket_recovery", "older_reactors_become_preheat_and_buffer_service"),
            facility("quantum_matter_foundry", 25, 27, "strange_matter_compressor",
                    "compute_bound_exotic_materials", "superconducting_solenoid_coil", 22, "cryogenic_pipe", 22,
                    "FE", "exotic_waste_reclaim", CoreFacilityRole.QUANTUM,
                    "serial_exotic_processing_and_compute_starvation", "compute_reservation_field_parts_and_reclaim_line",
                    "stable_compute_allocation_containment_and_output_backpressure", "fusion_fields_supply_high_density_preconditioning"),
            facility("cosmic_terminal_megastructure", 28, 30, "cosmic_gate",
                    "terminal_feedback_and_spacetime_projects", "quantum_logic_controller", 25, "quantum_structure_frame", 25,
                    "FE", "terminal_fragment_recovery", CoreFacilityRole.COSMIC,
                    "terminal_material_fragility_and_isolated_final_projects", "terminal_preforms_stability_reserve_and_recovery_port",
                    "stability_budget_controlled_energy_and_terminal_output_route", "terminal_feedback_retrofits_early_factory_infrastructure")
    );

    public CoreFacilityProfile {
        if (id.isBlank() || firstStage < 1 || lastStage > 30 || firstStage > lastStage
                || representativeController.isBlank() || capability.isBlank() || legacyComponentA.isBlank()
                || legacyComponentAStage < 0 || legacyComponentAStage >= firstStage
                || legacyComponentB.isBlank() || legacyComponentBStage < 0 || legacyComponentBStage >= firstStage
                || startupEnergyCarrier.isBlank() || recoveryOutlet.isBlank() || primaryRole == null
                || bottleneckRemoved.isBlank() || startupContract.isBlank() || operatingConstraint.isBlank()
                || secondaryBenefit.isBlank()) {
            throw new IllegalArgumentException("Invalid core facility profile: " + id);
        }
    }

    public boolean containsStage(int stage) {
        return stage >= firstStage && stage <= lastStage;
    }

    public String translationKey() {
        return "core_facility.ultratech." + id;
    }

    public String capabilityKey() {
        return translationKey() + ".capability";
    }

    public String recoveryKey() {
        return translationKey() + ".recovery";
    }

    public String primaryRoleKey() {
        return translationKey() + ".primary_role";
    }

    public String bottleneckKey() {
        return translationKey() + ".bottleneck";
    }

    public String startupKey() {
        return translationKey() + ".startup";
    }

    public String operatingConstraintKey() {
        return translationKey() + ".operating_constraint";
    }

    public String secondaryBenefitKey() {
        return translationKey() + ".secondary_benefit";
    }

    public static CoreFacilityProfile forStage(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        return FACILITIES.stream().filter(profile -> profile.containsStage(normalized)).findFirst()
                .orElse(FACILITIES.get(FACILITIES.size() - 1));
    }

    private static CoreFacilityProfile facility(String id, int firstStage, int lastStage, String controller,
                                                String capability, String legacyA, int legacyAStage,
                                                String legacyB, int legacyBStage, String startupCarrier,
                                                String recoveryOutlet, CoreFacilityRole primaryRole,
                                                String bottleneckRemoved, String startupContract,
                                                String operatingConstraint, String secondaryBenefit) {
        return new CoreFacilityProfile(id, firstStage, lastStage, controller, capability,
                legacyA, legacyAStage, legacyB, legacyBStage, startupCarrier, recoveryOutlet,
                primaryRole, bottleneckRemoved, startupContract, operatingConstraint, secondaryBenefit);
    }
}
