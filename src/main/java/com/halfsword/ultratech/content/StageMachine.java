package com.halfsword.ultratech.content;

import com.halfsword.ultratech.config.UltraTechConfig;

import java.math.BigInteger;
import java.util.List;

public record StageMachine(
        int stage,
        String id,
        String enName,
        String zhName,
        String family,
        int energyCapacity,
        int powerRate,
        int computeRequirement,
        int fluidCapacity,
        int modelWidth,
        int modelHeight,
        int modelDepth,
        String symmetry,
        String materialDescription,
        int requiredResearch,
        int colorA,
        int colorB
) {
    private static final BigInteger POST_STAGE_POWER_BASE = BigInteger.valueOf(20L);
    private static final int RUNTIME_POWER_CAP = Integer.MAX_VALUE / 2;
    private static final int RUNTIME_CAPACITY_CAP = Integer.MAX_VALUE - 16;
    private static final String[] BIG_SUFFIXES = {"", "K", "M", "B", "T", "P", "E", "Z", "Y", "R", "Q"};

    @Override
    public int requiredResearch() {
        if ("mechanical_gearbox".equals(id)) {
            return safeConfigValue(UltraTechConfig.RESEARCH_COST_MECHANICAL_GEARBOX, 15);
        }
        if ("low_pressure_boiler".equals(id)) {
            return safeConfigValue(UltraTechConfig.RESEARCH_COST_LOW_PRESSURE_BOILER, 20);
        }
        if ("high_pressure_boiler".equals(id)) {
            return safeConfigValue(UltraTechConfig.RESEARCH_COST_HIGH_PRESSURE_BOILER, 25);
        }
        return switch (stage) {
            case 1 -> safeConfigValue(UltraTechConfig.RESEARCH_COST_STAGE_1, 10);
            case 2 -> safeConfigValue(UltraTechConfig.RESEARCH_COST_STAGE_2, 20);
            case 3 -> safeConfigValue(UltraTechConfig.RESEARCH_COST_STAGE_3, 30);
            default -> requiredResearch;
        };
    }

    private static int safeConfigValue(net.minecraftforge.common.ForgeConfigSpec.IntValue value, int fallback) {
        try {
            return value.get();
        } catch (IllegalStateException exception) {
            return fallback;
        }
    }

    public String blockName() {
        return id;
    }

    public String containerKey() {
        return "container.ultratech." + id;
    }


    public String powerSystemId() {
        return switch (family) {
            case "primitive" -> "mechanical";
            case "steam" -> "steam";
            case "combustion" -> "combustion";
            case "electric" -> "electric";
            case "nuclear" -> "nuclear";
            case "fusion" -> "fusion_plasma";
            case "exotic" -> "exotic_field";
            case "endgame" -> id.contains("void") || id.contains("nihility") ? "void_field" : "spacetime_quantum";
            default -> "hybrid";
        };
    }

    public String powerSystemKey() {
        return "power_system.ultratech." + powerSystemId();
    }

    public String primaryMetricKey() {
        return "power_metric.ultratech." + powerSystemId() + ".primary";
    }

    public String secondaryMetricKey() {
        return "power_metric.ultratech." + powerSystemId() + ".secondary";
    }

    public int primaryMetricValue() {
        return switch (powerSystemId()) {
            case "mechanical" -> Math.max(20, powerRate * 2);
            case "steam" -> Math.max(100, powerRate * 3);
            case "combustion" -> Math.max(20, powerRate / 4);
            case "electric" -> Math.max(1, powerRate / 100);
            case "nuclear" -> Math.max(50, powerRate / 10);
            case "fusion_plasma" -> Math.max(100, powerRate / 8);
            case "exotic_field" -> Math.max(100, powerRate / 6);
            case "void_field" -> Math.max(1000, powerRate / 4);
            case "spacetime_quantum" -> Math.max(1000, powerRate / 5);
            default -> powerRate;
        };
    }

    public int secondaryMetricValue() {
        return switch (powerSystemId()) {
            case "mechanical" -> 60 + stage * 90;
            case "steam" -> Math.max(1, fluidCapacity / 100);
            case "combustion" -> 900 + stage * 170;
            case "electric" -> Math.max(32, powerRate * 2);
            case "nuclear" -> Math.max(1, computeRequirement / 8);
            case "fusion_plasma" -> Math.max(1, stage * 2);
            case "exotic_field" -> Math.max(1, computeRequirement / 32);
            case "void_field" -> Math.max(1, computeRequirement / 16);
            case "spacetime_quantum" -> Math.max(1, computeRequirement / 20);
            default -> computeRequirement;
        };
    }

    public String primaryMetricUnit() {
        return switch (powerSystemId()) {
            case "mechanical" -> "N*m";
            case "steam" -> "kPa";
            case "combustion" -> "kW";
            case "electric" -> "kV";
            case "nuclear", "fusion_plasma" -> "MW";
            case "exotic_field" -> "kPhi/t";
            case "void_field" -> "VE/t";
            case "spacetime_quantum" -> "QF/t";
            default -> "FE/t";
        };
    }

    public String secondaryMetricUnit() {
        return switch (powerSystemId()) {
            case "mechanical", "combustion" -> "RPM";
            case "steam" -> "mB/t";
            case "electric" -> "A";
            case "nuclear" -> "n/cm2/s";
            case "fusion_plasma" -> "T";
            case "exotic_field", "void_field", "spacetime_quantum" -> "FloPS";
            default -> "units";
        };
    }

    public BigInteger managedPowerRate() {
        BigInteger base = BigInteger.valueOf(powerRate);
        if (stage <= 20) {
            return base;
        }
        return base.multiply(POST_STAGE_POWER_BASE.pow(stage - 20));
    }

    public BigInteger managedEnergyCapacity() {
        if (stage <= 20) {
            return BigInteger.valueOf(energyCapacity);
        }
        return managedPowerRate().multiply(BigInteger.valueOf(200L + (long) stage * 20L));
    }

    public int runtimePowerRate() {
        return clampRuntime(managedPowerRate(), Math.max(64, powerRate), RUNTIME_POWER_CAP);
    }

    public int runtimeEnergyCapacity() {
        return clampRuntime(managedEnergyCapacity(), Math.max(256, energyCapacity), RUNTIME_CAPACITY_CAP);
    }

    public String managedPowerRateText() {
        return formatBig(managedPowerRate());
    }

    public String powerRateUnit() {
        return switch (powerSystemId()) {
            case "mechanical" -> "SU/t";
            case "steam" -> "mB Steam/t";
            case "combustion" -> "kWm";
            case "electric" -> "FE/t";
            case "nuclear" -> "MWth";
            case "fusion_plasma" -> "MWp";
            case "exotic_field" -> "kPhi/t";
            case "void_field" -> "VE/t";
            case "spacetime_quantum" -> "QF/t";
            default -> "FE/t";
        };
    }

    public String managedEnergyCapacityText() {
        return formatBig(managedEnergyCapacity());
    }

    public String primaryMetricText() {
        return formatBig(managedPrimaryMetricValue());
    }

    public String secondaryMetricText() {
        return formatBig(managedSecondaryMetricValue());
    }

    private BigInteger managedPrimaryMetricValue() {
        BigInteger managed = managedPowerRate();
        return switch (powerSystemId()) {
            case "mechanical" -> BigInteger.valueOf(Math.max(20, powerRate * 2L));
            case "steam" -> BigInteger.valueOf(Math.max(100, powerRate * 3L));
            case "combustion" -> BigInteger.valueOf(Math.max(20, powerRate / 4L));
            case "electric" -> BigInteger.valueOf(Math.max(1, powerRate / 100L));
            case "nuclear" -> managed.divide(BigInteger.TEN).max(BigInteger.valueOf(50));
            case "fusion_plasma" -> managed.divide(BigInteger.valueOf(8)).max(BigInteger.valueOf(100));
            case "exotic_field" -> managed.divide(BigInteger.valueOf(6)).max(BigInteger.valueOf(100));
            case "void_field" -> managed.divide(BigInteger.valueOf(4)).max(BigInteger.valueOf(1000));
            case "spacetime_quantum" -> managed.divide(BigInteger.valueOf(5)).max(BigInteger.valueOf(1000));
            default -> managed;
        };
    }

    private BigInteger managedSecondaryMetricValue() {
        BigInteger managed = managedPowerRate();
        return switch (powerSystemId()) {
            case "mechanical" -> BigInteger.valueOf(60L + stage * 90L);
            case "steam" -> BigInteger.valueOf(Math.max(1, fluidCapacity / 100L));
            case "combustion" -> BigInteger.valueOf(900L + stage * 170L);
            case "electric" -> BigInteger.valueOf(Math.max(32, powerRate * 2L));
            case "nuclear" -> managed.divide(BigInteger.valueOf(2048)).max(BigInteger.valueOf(Math.max(1, computeRequirement / 8L)));
            case "fusion_plasma" -> BigInteger.valueOf(Math.max(1, stage * 2L));
            case "exotic_field" -> managed.divide(BigInteger.valueOf(4096)).max(BigInteger.valueOf(Math.max(1, computeRequirement / 32L)));
            case "void_field" -> managed.divide(BigInteger.valueOf(2048)).max(BigInteger.valueOf(Math.max(1, computeRequirement / 16L)));
            case "spacetime_quantum" -> managed.divide(BigInteger.valueOf(3072)).max(BigInteger.valueOf(Math.max(1, computeRequirement / 20L)));
            default -> BigInteger.valueOf(computeRequirement);
        };
    }

    private static int clampRuntime(BigInteger value, int minimum, int maximum) {
        BigInteger min = BigInteger.valueOf(minimum);
        BigInteger max = BigInteger.valueOf(maximum);
        if (value.compareTo(min) < 0) {
            return minimum;
        }
        if (value.compareTo(max) > 0) {
            return maximum;
        }
        return value.intValue();
    }

    private static String formatBig(BigInteger value) {
        String raw = value.toString();
        int group = (raw.length() - 1) / 3;
        if (group <= 0) {
            return raw;
        }
        int firstLen = raw.length() - group * 3;
        String head = raw.substring(0, firstLen);
        int decimalEnd = Math.min(raw.length(), firstLen + 2);
        String decimal = raw.substring(firstLen, decimalEnd);
        while (decimal.endsWith("0")) {
            decimal = decimal.substring(0, decimal.length() - 1);
        }
        String mantissa = decimal.isEmpty() ? head : head + "." + decimal;
        if (group < BIG_SUFFIXES.length) {
            return mantissa + BIG_SUFFIXES[group];
        }
        return mantissa + "e" + (raw.length() - 1);
    }

    public static final List<StageMachine> MACHINES = List.of(
            machine(1, "animal_power_millstone", "Animal-Power Millstone", "Animal-Power Millstone", "primitive", 80, 12, 0, 0, 21, 32, 25, "C2", "user-designed stone base, central leash post and two-animal yoke", 0xC7CCD2, 0xC58A3A),
            machine(2, "water_wheel", "Water Wheel", "Water Wheel", "primitive", 120, 24, 0, 500, 24, 28, 12, "C8", "oversized wooden wheel with wet bronze hub", 0x426E92, 0xB78345),
            machine(3, "windmill_tower", "Windmill Tower", "Windmill Tower", "primitive", 160, 36, 0, 700, 20, 34, 20, "C4", "vertical tower, canvas vanes, oak frame", 0xD8D0B8, 0x6E8DB2),
            machine(4, "mechanical_gearbox", "Mechanical Gearbox", "Mechanical Gearbox", "primitive", 220, 48, 8, 0, 16, 16, 16, "C2", "interlocked brass gears in riveted casing", 0xB88738, 0x56524A),
            machine(5, "low_pressure_boiler", "Low-Pressure Boiler", "Low-Pressure Boiler", "steam", 320, 80, 12, 900, 18, 22, 18, "C1", "copper barrel, pressure seam, small chimney", 0xB66A35, 0x3A3F44),
            machine(6, "high_pressure_boiler", "High-Pressure Boiler", "High-Pressure Boiler", "steam", 480, 140, 18, 1500, 18, 24, 18, "C1", "reinforced steel boiler, double valve crown", 0x6B7078, 0xD9793D),
            machine(7, "steam_turbine", "L3 Steam Turbine", "L3 Steam Turbine", "steam", 720, 210, 22, 2200, 22, 18, 16, "C4", "axial turbine drum with steam shroud", 0x8F99A5, 0x5DBAD6),
            machine(8, "stirling_engine", "Stirling Engine", "Stirling Engine", "steam", 880, 40, 26, 1800, 20, 20, 18, "C2", "hot cap piston, flywheel, cold fin stack", 0xA23D32, 0xC8D6DF),
            machine(9, "piston_combustion_engine", "Piston Combustion Engine", "Piston Combustion Engine", "combustion", 1200, 360, 32, 0, 22, 18, 18, "C2", "four piston bank, crankcase, exhaust manifold", 0x33363A, 0xE05B30),
            machine(10, "turbo_combustion_engine", "Turbo Combustion Engine", "Turbo Combustion Engine", "combustion", 1550, 520, 42, 0, 22, 20, 18, "C2", "turbocharger spiral over compact engine block", 0x2F3338, 0xF08436),
            machine(11, "gas_turbine", "Gas Turbine", "Gas Turbine", "combustion", 2100, 760, 56, 0, 24, 18, 18, "C4", "jet turbine cone, compressor rings, hot nozzle", 0x51555C, 0xFF9A30),
            machine(12, "thermoelectric_generator", "Thermoelectric Generator", "Thermoelectric Generator", "electric", 2400, 820, 72, 0, 18, 18, 18, "C4", "stacked thermal plates and red-blue gradient fins", 0xB74436, 0x3AA7D8),
            machine(13, "dc_converter_station", "DC Converter Station", "DC Converter Station", "electric", 3200, 736, 96, 0, 20, 22, 20, "C2", "rectifier columns, bus bars, red polarity core", 0x7A828C, 0xF04444),
            machine(14, "ac_substation_tower", "AC Substation Tower", "AC Substation Tower", "electric", 4200, 1380, 128, 0, 24, 30, 24, "C4", "open lattice tower with ceramic insulators", 0xA4AAB2, 0x54A8FF),
            machine(15, "photovoltaic_matrix", "Photovoltaic Matrix", "Photovoltaic Matrix", "electric", 5000, 1750, 180, 0, 28, 8, 28, "C4", "folded solar matrix panels on servo pedestal", 0x101B35, 0x37C7FF),
            machine(16, "solar_thermal_collector", "Solar Thermal Collector", "Solar Thermal Collector", "electric", 5400, 1900, 220, 0, 30, 14, 24, "C2", "parabolic mirror trough and molten heat pipe", 0xF0D066, 0xB24820),
            machine(17, "fission_reactor", "Fission Reactor", "Fission Reactor", "nuclear", 8200, 2800, 320, 3000, 24, 26, 24, "C4", "armored reactor vessel, control rods, hazard glow", 0x3D4B3A, 0x9CFF4E),
            machine(18, "breeder_reactor", "Breeder Reactor", "Breeder Reactor", "nuclear", 9800, 3600, 420, 3600, 24, 28, 24, "C4", "dual core breeder shell with neutron reflector bands", 0x596151, 0xC6FF58),
            machine(19, "molten_salt_reactor", "Molten Salt Reactor", "Molten Salt Reactor", "nuclear", 11600, 4300, 520, 6000, 26, 24, 26, "C4", "glowing salt loops around graphite moderator", 0x52514A, 0xFF9E38),
            machine(20, "deuterium_fusion_reactor", "Deuterium Fusion Reactor", "Deuterium Fusion Reactor", "fusion", 15000, 6200, 680, 4200, 26, 26, 26, "C8", "blue plasma bottle with injector petals", 0x17446E, 0x43E8FF),
            machine(21, "helium_fusion_reactor", "Helium Fusion Reactor", "Helium Fusion Reactor", "fusion", 19000, 8400, 860, 4200, 26, 28, 26, "C8", "gold-blue fusion chamber and helium exhaust vanes", 0x243E70, 0xFFD86A),
            machine(22, "proton_accelerator", "Proton Accelerator", "Proton Accelerator", "fusion", 23000, 10500, 1050, 2000, 32, 18, 16, "C2", "linear accelerator tube with focusing magnets", 0x303648, 0xFF4D72),
            machine(23, "tokamak_ring", "Tokamak Ring", "Tokamak Ring", "fusion", 28000, 14000, 1300, 5000, 30, 30, 30, "C8", "toroidal ring coils wrapped around plasma donut", 0x23263A, 0xD85CFF),
            machine(24, "laser_fusion_chamber", "Laser Fusion Chamber", "Laser Fusion Chamber", "fusion", 33000, 18000, 1600, 2600, 28, 28, 28, "C6", "faceted target chamber with radial laser emitters", 0x20222D, 0x6AF7FF),
            machine(25, "muon_generator", "Muon Generator", "Muon Generator", "exotic", 42000, 23000, 2100, 0, 24, 28, 24, "C4", "muon cascade column with violet decay rings", 0x251B38, 0xBA68FF),
            machine(26, "strange_matter_compressor", "Strange Matter Compressor", "Strange Matter Compressor", "exotic", 56000, 30000, 2700, 1400, 26, 24, 26, "C4", "diamond anvil cage squeezing iridescent core", 0x15484B, 0x80FFE8),
            machine(27, "degenerate_matter_generator", "Degenerate Matter Generator", "Degenerate Matter Generator", "exotic", 72000, 42000, 3500, 0, 26, 30, 26, "C6", "white dwarf lattice with gravitational braces", 0xDDE8FF, 0x5A6DFF),
            machine(28, "antimatter_collector", "Antimatter Collector", "Antimatter Collector", "endgame", 98000, 62000, 4600, 0, 28, 28, 28, "C8", "magnetic bottle with pink annihilation halo", 0x281627, 0xFF68D2),
            machine(28, "casimir_extractor", "Casimir Extractor", "Casimir Extractor", "endgame", 118000, 76000, 5200, 0, 30, 18, 30, "Mirror", "nano plate vacuum gap with force-field shimmer", 0x101018, 0x69F0FF),
            machine(29, "singularity_generator", "Singularity Generator", "Singularity Generator", "endgame", 160000, 110000, 7000, 0, 30, 30, 30, "C8", "black-hole core suspended in nested containment rings", 0x05050B, 0xFFFFFF),
            machine(29, "void_energy_siphon", "Void Energy Siphon", "Void Energy Siphon", "endgame", 190000, 140000, 8200, 0, 28, 34, 28, "C4", "obsidian siphon tower pulling blue-black filaments", 0x020411, 0x45B7FF),
            machine(30, "cosmic_gate", "Cosmic Gate", "Cosmic Gate", "endgame", 240000, 190000, 10000, 0, 32, 36, 12, "C2", "standing portal gate with gold star lattice", 0x18245E, 0xFFD36A),
            machine(30, "nihility_engine", "Nihility Engine", "Nihility Engine", "endgame", 300000, 260000, 13000, 0, 30, 30, 30, "C8", "void turbine consuming light around white singular core", 0x020203, 0xFFFFFF),
            machine(30, "genesis_core", "Genesis Core", "Genesis Core", "endgame", 420000, 360000, 16000, 0, 32, 32, 32, "C12", "miniature creation lattice and rotating prismatic shell", 0xF7E7A4, 0x72F7FF)
    );

    private static StageMachine machine(int stage, String id, String enName, String zhName, String family,
                                        int energyCapacity, int powerRate, int computeRequirement, int fluidCapacity,
                                        int modelWidth, int modelHeight, int modelDepth, String symmetry,
                                        String materialDescription, int colorA, int colorB) {
        return new StageMachine(stage, id, enName, zhName, family, energyCapacity, powerRate, computeRequirement,
                fluidCapacity, modelWidth, modelHeight, modelDepth, symmetry, materialDescription,
                requiredResearchForStage(stage), colorA, colorB);
    }

    private static int requiredResearchForStage(int stage) {
        return switch (stage) {
            case 1 -> 10;
            case 2 -> 20;
            case 3 -> 30;
            default -> Math.max(0, stage * 10);
        };
    }
}
