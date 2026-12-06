package com.halfsword.ultratech.content;

import java.util.List;

public record SpaceSuitTier(int level, String id, String enName, String zhName, int temperatureLimit,
                            int pressureLimit, int radiationShieldPercent, boolean corrosionImmune) {
    public static final List<SpaceSuitTier> TIERS = List.of(
            new SpaceSuitTier(1, "basic", "Basic", "Basic", 120, 1, 15, false),
            new SpaceSuitTier(2, "reinforced", "Reinforced", "Reinforced", 180, 2, 25, false),
            new SpaceSuitTier(3, "radiation_resistant", "Radiation Resistant", "Radiation Resistant", 220, 2, 55, false),
            new SpaceSuitTier(4, "pressure_resistant", "Pressure Resistant", "Pressure Resistant", 320, 12, 65, false),
            new SpaceSuitTier(5, "corrosion_resistant", "Corrosion Resistant", "Corrosion Resistant", 520, 96, 75, true),
            new SpaceSuitTier(6, "thermal", "Thermal", "Thermal", 700, 140, 82, true),
            new SpaceSuitTier(7, "quantum_reinforced", "Quantum Reinforced", "Quantum Reinforced", 1100, 220, 90, true),
            new SpaceSuitTier(8, "spacetime_stabilized", "Spacetime Stabilized", "Spacetime Stabilized", 1600, 360, 96, true),
            new SpaceSuitTier(9, "void_adaptive", "Void Adaptive", "Void Adaptive", 2400, 560, 100, true)
    );

    public static SpaceSuitTier byLevel(int level) {
        int clamped = Math.max(1, Math.min(TIERS.size(), level));
        return TIERS.get(clamped - 1);
    }

    public String itemName(String part) {
        return level == 1 ? "space_" + part : level == 5 ? "tier5_insulated_space_" + part : id + "_space_" + part;
    }

    public boolean protectsAgainstVenus() {
        return level >= 5 && corrosionImmune && temperatureLimit >= 460 && pressureLimit >= 92;
    }
}
