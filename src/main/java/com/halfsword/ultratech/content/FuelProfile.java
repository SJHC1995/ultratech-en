package com.halfsword.ultratech.content;

import java.math.BigInteger;
import java.util.List;

/**
 * Heating-value and residue contract for fuels used by the industrial audit.
 * Recipe IDs remain the authoritative in-game source of exact ingredient
 * quantities.
 */
public record FuelProfile(
        String id,
        int firstStage,
        EnergyCarrier carrier,
        BigInteger ieuPerUnit,
        String sourceRoute,
        String residueOutlet
) {
    public static final List<FuelProfile> PROFILES = List.of(
            fuel("biomass_char", 4, 18_000L, "biobased_industry", "ash_to_soil_or_filler"),
            fuel("fuel_ethanol", 7, 28_000L, "biobased_industry", "condensate_and_co2_reuse"),
            fuel("palm_biodiesel", 9, 36_000L, "biobased_industry", "glycerol_to_chemical_route"),
            fuel("petroleum_distillate", 12, 44_000L, "petrochemical_platform", "off_gas_to_scrubbing_or_generation"),
            fuel("hydrogen_process_gas", 14, 54_000L, "gas_and_catalyst", "water_recovery"),
            fuel("uranium_fuel", 20, EnergyCarrier.NUCLEAR_FUEL, 2_000_000_000L,
                    "nuclear_material_cycle", "mox_or_vitrified_waste"),
            fuel("dt_fusion_fuel", 22, EnergyCarrier.FUSION_FUEL, 20_000_000L,
                    "cryogenic_field_infrastructure", "helium_and_coil_recovery")
    );

    public FuelProfile {
        if (id.isBlank() || firstStage < 1 || ieuPerUnit.signum() <= 0 || sourceRoute.isBlank() || residueOutlet.isBlank()) {
            throw new IllegalArgumentException("Invalid fuel balance profile: " + id);
        }
    }

    public static FuelProfile fuel(String id, int stage, long ieuPerUnit, String sourceRoute, String residueOutlet) {
        return fuel(id, stage, EnergyCarrier.CHEMICAL_FUEL, ieuPerUnit, sourceRoute, residueOutlet);
    }

    public static FuelProfile fuel(String id, int stage, EnergyCarrier carrier, long ieuPerUnit,
                                   String sourceRoute, String residueOutlet) {
        return new FuelProfile(id, stage, carrier,
                BigInteger.valueOf(ieuPerUnit), sourceRoute, residueOutlet);
    }
}
