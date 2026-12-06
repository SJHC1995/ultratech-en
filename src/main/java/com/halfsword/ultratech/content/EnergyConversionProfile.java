package com.halfsword.ultratech.content;

import java.util.List;

/**
 * Conversion efficiency is deliberately always below 100% so neither fuel
 * nor recovered heat can create a positive-energy loop.
 */
public record EnergyConversionProfile(
        String id,
        int firstStage,
        EnergyCarrier input,
        EnergyCarrier output,
        int efficiencyPermille,
        String coolingRequirement,
        String byproductOutlet
) {
    public static final List<EnergyConversionProfile> PROFILES = List.of(
            conversion("low_pressure_boiler", 5, EnergyCarrier.CHEMICAL_FUEL, EnergyCarrier.LOW_PRESSURE_STEAM, 720,
                    "treated_water_and_condensate_return", "ash_or_flue_gas_recovery"),
            conversion("high_pressure_boiler", 6, EnergyCarrier.CHEMICAL_FUEL, EnergyCarrier.HIGH_PRESSURE_STEAM, 660,
                    "reinforced_condensate_loop", "ash_or_flue_gas_recovery"),
            conversion("steam_turbine", 7, EnergyCarrier.HIGH_PRESSURE_STEAM, EnergyCarrier.SU, 760,
                    "condenser_and_cooling_loop", "condensate_return"),
            conversion("stirling_cycle", 8, EnergyCarrier.THERMAL_FLUID, EnergyCarrier.SU, 700,
                    "hot_and_cold_side_service", "low_grade_heat"),
            conversion("combustion_generator", 9, EnergyCarrier.CHEMICAL_FUEL, EnergyCarrier.FE, 780,
                    "radiator_or_heat_recovery", "exhaust_to_scrubbing_or_generation"),
            conversion("mechanical_grid_conversion", 10, EnergyCarrier.SU, EnergyCarrier.FE, 920,
                    "converter_busbar_and_transformer_cooling", "conversion_heat"),
            conversion("grid_distribution", 13, EnergyCarrier.FE, EnergyCarrier.FE, 920,
                    "busbar_and_transformer_cooling", "conversion_heat"),
            conversion("fission_generation", 17, EnergyCarrier.NUCLEAR_FUEL, EnergyCarrier.FE, 830,
                    "pressurized_coolant_service", "spent_fuel_route"),
            conversion("fusion_generation", 20, EnergyCarrier.FUSION_FUEL, EnergyCarrier.FE, 880,
                    "cryogenic_field_and_blanket_cooling", "helium_and_coil_recovery"),
            conversion("exotic_conversion", 25, EnergyCarrier.FE, EnergyCarrier.FE, 900,
                    "containment_and_thermal_rejection", "exotic_waste_recovery")
    );

    public EnergyConversionProfile {
        if (id.isBlank() || firstStage < 1 || input == null || output == null
                || efficiencyPermille <= 0 || efficiencyPermille >= 1_000
                || coolingRequirement.isBlank() || byproductOutlet.isBlank()) {
            throw new IllegalArgumentException("Invalid energy conversion profile: " + id);
        }
    }

    private static EnergyConversionProfile conversion(String id, int stage, EnergyCarrier input, EnergyCarrier output,
                                                      int efficiencyPermille, String coolingRequirement, String byproductOutlet) {
        return new EnergyConversionProfile(id, stage, input, output, efficiencyPermille, coolingRequirement, byproductOutlet);
    }
}
