package com.halfsword.ultratech.content;

import java.math.BigInteger;
import java.util.List;

/**
 * Runtime-facing generation facts. Unlike {@link StageEnergyBudget}, these
 * profiles describe what one fully supplied machine can actually export.
 *
 * <p>The stage budget is intentionally an industrial-array target. The
 * calculated unit count makes the required scale visible without pretending
 * that a single legacy generator can satisfy a late-stage factory.</p>
 */
public record RuntimeEnergyProfile(
        String id,
        int firstStage,
        int lastStage,
        String machineId,
        EnergyCarrier outputCarrier,
        BigInteger ratedOutputPerMachine,
        int availabilityPermille,
        String runtimeSource,
        String operatingContract
) {
    public static final List<RuntimeEnergyProfile> PROFILES = List.of(
            profile("mechanical_renewables", 1, 3, "water_wheel", EnergyCarrier.SU, 10L,
                    "WaterWheelBlockEntity.DRIVEN_OUTPUT_MILLI_SU", "valid_flow_and_output_shaft"),
            profile("steamworks", 4, 6, "high_pressure_boiler", EnergyCarrier.HIGH_PRESSURE_STEAM, 24L,
                    "HighPressureSteamBoilerBlockEntity.STEAM_PER_TICK", "fuel_water_pressure_and_condensate"),
            profile("fuel_refinery", 7, 9, "gas_turbine", EnergyCarrier.SU, 760L,
                    "GasTurbineBlockEntity.BASE_OUTPUT_SU", "process_gas_and_blade_temperature"),
            profile("electrochemical_grid", 10, 12, "electrochemical_grid_array", EnergyCarrier.FE, 8_000L,
                    "SuperconductingFactoryControllerBlockEntity.ELECTROCHEMICAL_GRID_ARRAY",
                    "270_mB_process_gas_per_tick_and_advanced_grid_array"),
            intermittentProfile("precision_grid", 13, 15, "precision_solar_array", EnergyCarrier.FE, 100_000L, 500,
                    "SuperconductingFactoryControllerBlockEntity.PRECISION_SOLAR_ARRAY",
                    "daylight_water_cooling_and_advanced_solar_array"),
            intermittentProfile("high_purity_heat", 16, 18, "solar_thermal_power_field", EnergyCarrier.FE, 1_600_000L, 500,
                    "SuperconductingFactoryControllerBlockEntity.SOLAR_THERMAL_POWER_FIELD",
                    "daylight_industrial_cooling_water_and_return_loop"),
            profile("isotope_cryogenic", 19, 21, "nuclear_salt_power_complex", EnergyCarrier.FE, 16_000_000L,
                    "SuperconductingFactoryControllerBlockEntity.NUCLEAR_SALT_POWER_COMPLEX",
                    "mox_fuel_cold_molten_salt_and_spent_fuel_recovery"),
            profile("superconducting_fusion", 22, 24, "tokamak_ring", EnergyCarrier.FE, 112_000_000L,
                    "TokamakRingBlockEntity.scaledEndgameOutput", "fuel_magnets_and_external_preheat"),
            profile("quantum_matter", 25, 27, "degenerate_matter_generator", EnergyCarrier.FE, 672_000L,
                    "DegenerateMatterGeneratorBlockEntity.scaledEndgameOutput", "dark_matter_and_grid_input"),
            profile("cosmic_terminal", 28, 30, "genesis_core", EnergyCarrier.FE, 368_640_000L,
                    "GenesisCoreBlockEntity.scaledEndgameOutput", "cosmic_shard_stability_and_grid_input")
    );

    public RuntimeEnergyProfile {
        if (id.isBlank() || firstStage < 1 || lastStage > 30 || firstStage > lastStage
                || machineId.isBlank() || outputCarrier == null || ratedOutputPerMachine.signum() <= 0
                || availabilityPermille <= 0 || availabilityPermille > 1_000
                || runtimeSource.isBlank() || operatingContract.isBlank()) {
            throw new IllegalArgumentException("Invalid runtime energy profile: " + id);
        }
    }

    public boolean containsStage(int stage) {
        return stage >= firstStage && stage <= lastStage;
    }

    public BigInteger ratedOutputIeu() {
        return outputCarrier.toIeu(ratedOutputPerMachine);
    }

    public BigInteger continuousEquivalentOutputPerMachine() {
        return ratedOutputPerMachine.multiply(BigInteger.valueOf(availabilityPermille))
                .divide(BigInteger.valueOf(1_000L));
    }

    public BigInteger continuousOutputIeu() {
        return outputCarrier.toIeu(continuousEquivalentOutputPerMachine());
    }

    public BigInteger machinesFor(StageEnergyBudget budget) {
        BigInteger perMachine = continuousOutputIeu();
        return budget.recommendedSupplyIeu().add(perMachine).subtract(BigInteger.ONE).divide(perMachine);
    }

    public static RuntimeEnergyProfile forStage(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        return PROFILES.stream().filter(profile -> profile.containsStage(normalized)).findFirst()
                .orElse(PROFILES.get(PROFILES.size() - 1));
    }

    private static RuntimeEnergyProfile profile(String id, int firstStage, int lastStage, String machineId,
                                                EnergyCarrier carrier, long outputPerMachine,
                                                String runtimeSource, String operatingContract) {
        return new RuntimeEnergyProfile(id, firstStage, lastStage, machineId, carrier,
                BigInteger.valueOf(outputPerMachine), 1_000, runtimeSource, operatingContract);
    }

    private static RuntimeEnergyProfile intermittentProfile(String id, int firstStage, int lastStage,
                                                            String machineId, EnergyCarrier carrier,
                                                            long outputPerMachine, int availabilityPermille,
                                                            String runtimeSource, String operatingContract) {
        return new RuntimeEnergyProfile(id, firstStage, lastStage, machineId, carrier,
                BigInteger.valueOf(outputPerMachine), availabilityPermille, runtimeSource, operatingContract);
    }
}
