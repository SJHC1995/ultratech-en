package com.halfsword.ultratech.content;

import java.util.List;

/**
 * Internal progression targets. These are deliberately not a quest system:
 * they constrain research, recipes and balance while leaving the finished
 * terminal panel and player-facing flow intact.
 */
public record ProgressionMilestone(
        String id,
        int firstStage,
        int lastStage,
        String capability,
        String throughput,
        String infrastructure,
        String recovery,
        String painPointRemoved,
        List<String> requiredResearch
) {
    public static final List<ProgressionMilestone> MILESTONES = List.of(
            milestone("mechanical_foundation", 1, 5,
                    "Stable rotational power and basic processing",
                    "From hand work to sustained 10-100 SU/t lines",
                    "Shafts, gear ratios and safe low-pressure steam",
                    "Wood residue and worn parts return through basic crushing",
                    "Manual repeat processing",
                    "animal_power_millstone", "mechanical_gearbox", "low_pressure_boiler"),
            milestone("thermal_logistics", 6, 10,
                    "Continuous steam, fuel and pressure logistics",
                    "100-1,000 SU/t with batch fuel buffering",
                    "Pressure vessels, valves, steam buses and combustion support",
                    "Fuel residues become char, heat or controlled disposal",
                    "Unstable fuel and single-machine throughput",
                    "high_pressure_boiler", "steam_turbine", "turbo_combustion_engine"),
            milestone("electric_automation", 11, 15,
                    "Expandable electrical grids and automated assembly",
                    "1,000-10,000 FE/t across a regulated grid",
                    "Gas turbines, DC conversion, AC distribution and circuits",
                    "Chemical streams gain recovery and routing outlets",
                    "Short-range power and hand-fed assembly",
                    "gas_turbine", "dc_converter_station", "ac_substation_tower"),
            milestone("precision_materials", 16, 20,
                    "High-purity materials, cold processing and parallel lines",
                    "Parallel process cells with high-purity feed buffers",
                    "Low-temperature handling, precision machines and material buses",
                    "Catalyst, black liquor and metal scrap reuse loops",
                    "Impure supply and slow single-path processing",
                    "solar_thermal_collector", "fission_reactor", "deuterium_fusion_reactor"),
            milestone("field_infrastructure", 21, 25,
                    "Fusion-scale fields, superconductivity and high-energy tooling",
                    "10,000-1,000,000 FE/t with high-field infrastructure",
                    "Cryogenic loops, superconducting magnets and containment",
                    "Spent high-energy feed returns through dedicated recovery",
                    "Energy density and field stability",
                    "helium_fusion_reactor", "tokamak_ring", "muon_generator"),
            milestone("cosmic_industry", 26, 30,
                    "Quantum computation, spacetime materials and terminal industry",
                    "Rare batch outputs with controlled multi-billion FE projects",
                    "Exotic containment, megastructures and cosmic logistics",
                    "Endgame waste particle reclaim and explicit disposal endpoints",
                    "Material limits, compute ceiling and cross-region logistics",
                    "strange_matter_compressor", "singularity_generator", "genesis_core")
    );

    public ProgressionMilestone {
        if (firstStage < 1 || lastStage > 30 || firstStage > lastStage) {
            throw new IllegalArgumentException("Invalid progression milestone stage range");
        }
        requiredResearch = List.copyOf(requiredResearch);
        if (requiredResearch.isEmpty()) {
            throw new IllegalArgumentException("Milestones must name their required research");
        }
    }

    public boolean containsStage(int stage) {
        return stage >= firstStage && stage <= lastStage;
    }

    public static ProgressionMilestone forStage(int stage) {
        int normalizedStage = Math.max(1, Math.min(30, stage));
        return MILESTONES.stream()
                .filter(milestone -> milestone.containsStage(normalizedStage))
                .findFirst()
                .orElse(MILESTONES.get(MILESTONES.size() - 1));
    }

    private static ProgressionMilestone milestone(String id, int firstStage, int lastStage,
                                                   String capability, String throughput,
                                                   String infrastructure, String recovery,
                                                   String painPointRemoved,
                                                   String... requiredResearch) {
        return new ProgressionMilestone(id, firstStage, lastStage, capability, throughput,
                infrastructure, recovery, painPointRemoved, List.of(requiredResearch));
    }
}
