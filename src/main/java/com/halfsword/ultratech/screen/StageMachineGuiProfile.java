package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.content.StageMachine;

/**
 * Visual metadata for the shared stage-machine menu. This keeps every stage
 * machine distinct without multiplying Forge menu registrations.
 */
public record StageMachineGuiProfile(int accent, String primaryKey, String secondaryKey, String tertiaryKey,
                                     int primaryMaximum, int secondaryMaximum, int tertiaryMaximum) {
    public static StageMachineGuiProfile forMachine(StageMachine machine) {
        return switch (machine.id()) {
            case "stirling_engine" -> profile(0xFFE06048,
                    "gui.ultratech.stirling.hot_temperature", "gui.ultratech.stirling.cold_temperature",
                    "gui.ultratech.stirling.temperature_difference", 1_200, 200, 1_200);
            case "piston_combustion_engine" -> profile(0xFFFF9B43,
                    "gui.ultratech.piston.flywheel_charge", "gui.ultratech.piston.cycle_phase",
                    "gui.ultratech.piston.power_stroke", 100, 20, 1);
            case "turbo_combustion_engine" -> profile(0xFF58C9E8,
                    "gui.ultratech.turbo.air_pressure", "gui.ultratech.machine.input_state",
                    "gui.ultratech.machine.output_state", 160, 1, 1);
            case "gas_turbine" -> profile(0xFFFFA343,
                    "gui.ultratech.gas_turbine.blade_temperature", "gui.ultratech.machine.input_state",
                    "gui.ultratech.machine.maintenance_state", 1_200, 1, 1);
            case "thermoelectric_generator" -> profile(0xFFDC5A57,
                    "gui.ultratech.thermoelectric.hot_temperature", "gui.ultratech.thermoelectric.cold_temperature",
                    "gui.ultratech.thermoelectric.temperature_difference", 1_200, 200, 1_200);
            case "fission_reactor" -> profile(0xFF9DE353,
                    "gui.ultratech.fission.core_temperature", "gui.ultratech.fission.fuel_life",
                    "gui.ultratech.fission.neutron_flux", 1_000, 100, 1_000);
            case "tokamak_ring" -> profile(0xFFD568FF,
                    "gui.ultratech.tokamak.field_strength", "gui.ultratech.tokamak.confinement_time",
                    "gui.ultratech.tokamak.plasma_temperature", 24, 3_600, 120);
            case "dc_converter_station" -> profile(0xFF4CCBE6,
                    "gui.ultratech.dc_converter.efficiency", "gui.ultratech.dc_converter.input_su",
                    "gui.ultratech.machine.output_state", 100, 220, 1);
            case "photovoltaic_matrix" -> profile(0xFFFFD45E,
                    "gui.ultratech.photovoltaic.light_level", "gui.ultratech.photovoltaic.output_percent",
                    "gui.ultratech.machine.output_state", 15, 100, 1);
            case "solar_thermal_collector" -> profile(0xFFFFA34C,
                    "gui.ultratech.solar_thermal.molten_salt_temperature", "gui.ultratech.photovoltaic.light_level",
                    "gui.ultratech.machine.output_state", 2_500, 15, 1);
            case "breeder_reactor", "molten_salt_reactor" -> profile(0xFFA7E65A,
                    "gui.ultratech.machine.primary_metric", "gui.ultratech.fission.fuel_life",
                    "gui.ultratech.machine.output_state", 1_000, 100, 1);
            case "deuterium_fusion_reactor", "helium_fusion_reactor", "proton_accelerator", "laser_fusion_chamber" ->
                    profile(0xFF62DFF7, "gui.ultratech.machine.primary_metric",
                            "gui.ultratech.machine.secondary_metric", "gui.ultratech.machine.output_state",
                            1_200, 3_600, 1);
            case "muon_generator", "strange_matter_compressor", "degenerate_matter_generator",
                    "antimatter_collector", "casimir_extractor", "singularity_generator",
                    "void_energy_siphon", "cosmic_gate", "nihility_engine", "genesis_core" ->
                    profile(0xFFBD82FF, "gui.ultratech.machine.primary_metric",
                            "gui.ultratech.machine.secondary_metric", "gui.ultratech.machine.output_state",
                            1_500, 1_000, 1);
            default -> familyProfile(machine);
        };
    }

    private static StageMachineGuiProfile familyProfile(StageMachine machine) {
        return switch (machine.family()) {
            case "primitive" -> profile(0xFFC69A55, "gui.ultratech.machine.output",
                    "gui.ultratech.machine.maintenance", "gui.ultratech.machine.connection", 100, 100, 1);
            case "steam" -> profile(0xFF6ECDEB, "gui.ultratech.machine.primary_metric",
                    "gui.ultratech.machine.secondary_metric", "gui.ultratech.machine.output_state", 1_200, 1_200, 1);
            case "combustion" -> profile(0xFFFF994D, "gui.ultratech.machine.primary_metric",
                    "gui.ultratech.machine.secondary_metric", "gui.ultratech.machine.output_state", 1_200, 1_200, 1);
            default -> profile(0xFF4ED7F2, "gui.ultratech.machine.primary_metric",
                    "gui.ultratech.machine.secondary_metric", "gui.ultratech.machine.output_state", 1_200, 1_200, 1);
        };
    }

    private static StageMachineGuiProfile profile(int accent, String primary, String secondary, String tertiary,
                                                   int primaryMax, int secondaryMax, int tertiaryMax) {
        return new StageMachineGuiProfile(accent, primary, secondary, tertiary, primaryMax, secondaryMax, tertiaryMax);
    }
}
