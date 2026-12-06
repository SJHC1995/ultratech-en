package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.List;

public record HydraulicDeviceSpec(
        String id,
        String enName,
        String zhName,
        Kind kind,
        int stage,
        int transferRate,
        int energyPerTick,
        int capacity,
        int ports
) {
    public enum Kind {
        CENTRIFUGAL_PUMP,
        GEAR_PUMP,
        DIAPHRAGM_PUMP,
        VACUUM_PUMP,
        PERISTALTIC_PUMP,
        GLOBE_VALVE,
        BALL_VALVE,
        CHECK_VALVE,
        PRESSURE_REDUCING_VALVE,
        SAFETY_VALVE,
        DISTRIBUTOR,
        FILTER,
        FLOW_METER,
        PRESSURE_GAUGE,
        THERMOMETER,
        LEVEL_GAUGE,
        BUFFER_TANK
    }

    public static final List<HydraulicDeviceSpec> SPECS = createSpecs();

    public boolean isMeter() {
        return kind == Kind.FLOW_METER || kind == Kind.PRESSURE_GAUGE
                || kind == Kind.THERMOMETER || kind == Kind.LEVEL_GAUGE;
    }

    public boolean isRedstoneControlled() {
        return kind == Kind.GLOBE_VALVE || kind == Kind.BALL_VALVE
                || kind == Kind.PRESSURE_REDUCING_VALVE || kind == Kind.DISTRIBUTOR;
    }

    public boolean isPump() {
        return switch (kind) {
            case CENTRIFUGAL_PUMP, GEAR_PUMP, DIAPHRAGM_PUMP, VACUUM_PUMP, PERISTALTIC_PUMP -> true;
            default -> false;
        };
    }

    private static List<HydraulicDeviceSpec> createSpecs() {
        List<HydraulicDeviceSpec> specs = new ArrayList<>();
        addTiered(specs, "centrifugal_pump", "Centrifugal Pump", "Centrifugal Pump", Kind.CENTRIFUGAL_PUMP,
                new int[]{12, 15, 17, 20}, new int[]{1_000, 4_000, 8_000, 10_000}, 40, 8_000);
        addTiered(specs, "gear_pump", "Gear Pump", "Gear Pump", Kind.GEAR_PUMP,
                new int[]{14, 16, 18, 20}, new int[]{100, 250, 400, 500}, 60, 4_000);
        addTiered(specs, "diaphragm_pump", "Diaphragm Pump", "Diaphragm Pump", Kind.DIAPHRAGM_PUMP,
                new int[]{17, 18, 20, 22}, new int[]{50, 100, 160, 200}, 50, 4_000);
        addTiered(specs, "vacuum_pump", "Vacuum Pump", "Vacuum Pump", Kind.VACUUM_PUMP,
                new int[]{17, 19, 21}, new int[]{250, 1_000, 4_000}, 80, 8_000);
        addTiered(specs, "peristaltic_pump", "Peristaltic Pump", "Peristaltic Pump", Kind.PERISTALTIC_PUMP,
                new int[]{17, 19, 21}, new int[]{25, 60, 100}, 30, 2_000);
        addTiered(specs, "globe_valve", "Globe Valve", "Globe Valve", Kind.GLOBE_VALVE,
                new int[]{12, 15, 17, 20}, new int[]{1_000, 4_000, 8_000, 16_000}, 0, 2_000);
        addTiered(specs, "ball_valve", "Ball Valve", "Ball Valve", Kind.BALL_VALVE,
                new int[]{12, 15, 17, 20}, new int[]{1_500, 6_000, 12_000, 24_000}, 0, 2_000);
        addTiered(specs, "check_valve", "Check Valve", "Check Valve", Kind.CHECK_VALVE,
                new int[]{12, 15, 17, 20}, new int[]{1_000, 4_000, 8_000, 16_000}, 0, 2_000);
        addTiered(specs, "pressure_reducing_valve", "Pressure Reducing Valve", "Pressure Reducing Valve",
                Kind.PRESSURE_REDUCING_VALVE, new int[]{14, 16, 18, 20},
                new int[]{500, 2_000, 4_000, 8_000}, 0, 4_000);
        addTiered(specs, "safety_valve", "Safety Valve", "Safety Valve", Kind.SAFETY_VALVE,
                new int[]{14, 16, 18, 20}, new int[]{500, 2_000, 4_000, 8_000}, 0, 4_000);
        specs.add(spec("fluid_distributor_2", "2-Port Fluid Distributor", "2-Port Fluid Distributor",
                Kind.DISTRIBUTOR, 16, 2_000, 20, 8_000, 2));
        specs.add(spec("fluid_distributor_4", "4-Port Fluid Distributor", "4-Port Fluid Distributor",
                Kind.DISTRIBUTOR, 17, 4_000, 30, 16_000, 4));
        specs.add(spec("fluid_distributor_6", "6-Port Fluid Distributor", "6-Port Fluid Distributor",
                Kind.DISTRIBUTOR, 19, 8_000, 40, 32_000, 6));
        specs.add(spec("fluid_distributor_8", "8-Port Fluid Distributor", "8-Port Fluid Distributor",
                Kind.DISTRIBUTOR, 20, 16_000, 60, 64_000, 8));
        specs.add(spec("coarse_fluid_filter", "Coarse Fluid Filter", "Coarse Fluid Filter", Kind.FILTER, 14, 2_000, 10, 8_000, 2));
        specs.add(spec("precision_fluid_filter", "Precision Fluid Filter", "Precision Fluid Filter", Kind.FILTER, 17, 1_000, 20, 8_000, 2));
        specs.add(spec("micro_fluid_filter", "Micro Fluid Filter", "Micro Fluid Filter", Kind.FILTER, 20, 500, 30, 8_000, 2));
        addMeters(specs, "flow_meter", "Flow Meter", "Flow Meter", Kind.FLOW_METER, 15, 20);
        addMeters(specs, "pressure_gauge", "Pressure Gauge", "Pressure Gauge", Kind.PRESSURE_GAUGE, 14, 0);
        addMeters(specs, "thermometer", "Thermometer", "Thermometer", Kind.THERMOMETER, 15, 10);
        addMeters(specs, "level_gauge", "Level Gauge", "Level Gauge", Kind.LEVEL_GAUGE, 15, 10);
        specs.add(spec("small_buffer_tank", "Small Buffer Tank", "Small Buffer Tank", Kind.BUFFER_TANK, 14, 1_000, 0, 16_000, 2));
        specs.add(spec("medium_buffer_tank", "Medium Buffer Tank", "Medium Buffer Tank", Kind.BUFFER_TANK, 17, 4_000, 0, 64_000, 2));
        specs.add(spec("large_buffer_tank", "Large Buffer Tank", "Large Buffer Tank", Kind.BUFFER_TANK, 20, 16_000, 0, 256_000, 2));
        return List.copyOf(specs);
    }

    private static void addTiered(List<HydraulicDeviceSpec> specs, String id, String enName, String zhName,
                                  Kind kind, int[] stages, int[] rates, int energy, int capacity) {
        String[] tiers = {"basic", "advanced", "elite", "ultimate"};
        for (int index = 0; index < rates.length; index++) {
            specs.add(spec(id + "_" + tiers[index], tiers[index] + " " + enName,
                    tierZh(tiers[index]) + zhName, kind, stages[index], rates[index], energy, capacity * (index + 1), 2));
        }
    }

    private static void addMeters(List<HydraulicDeviceSpec> specs, String id, String enName, String zhName,
                                  Kind kind, int stage, int energy) {
        String[] tiers = {"basic", "advanced", "precision"};
        for (int index = 0; index < tiers.length; index++) {
            specs.add(spec(id + "_" + tiers[index], tiers[index] + " " + enName,
                    tierZh(tiers[index]) + zhName, kind, stage + index * 2, 1_000 * (index + 1), energy, 2_000, 1));
        }
    }

    private static HydraulicDeviceSpec spec(String id, String enName, String zhName, Kind kind, int stage,
                                            int rate, int energy, int capacity, int ports) {
        return new HydraulicDeviceSpec(id, enName, zhName, kind, stage, rate, energy, capacity, ports);
    }

    private static String tierZh(String tier) {
        return switch (tier) {
            case "basic" -> "Basic";
            case "advanced" -> "Advanced";
            case "elite" -> "Elite";
            case "ultimate" -> "Ultimate";
            case "precision" -> "Precision";
            default -> tier;
        };
    }
}
