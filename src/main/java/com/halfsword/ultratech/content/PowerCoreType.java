package com.halfsword.ultratech.content;

import java.util.List;

public record PowerCoreType(
        String id,
        String enName,
        String zhName,
        int stageMin,
        int stageMax,
        int basePower,
        int baseRpm,
        int baseTorque,
        int baseEfficiency,
        int colorA,
        int colorB,
        CircuitTier circuitTier
) {
    public String stageRange() {
        return stageMin == stageMax ? String.valueOf(stageMin) : stageMin + "-" + stageMax;
    }

    public String itemName(PowerLevel level) {
        return level.id() + "_" + id;
    }

    public int power(PowerLevel level) {
        return basePower * level.multiplier();
    }

    public int rpm(PowerLevel level) {
        return Math.max(1, baseRpm / Math.max(1, level.multiplier() / 2));
    }

    public int torque(PowerLevel level) {
        return baseTorque * level.multiplier();
    }

    public int efficiency(PowerLevel level) {
        return Math.min(99, Math.round(baseEfficiency * level.efficiencyMultiplier()));
    }

    public static final List<PowerCoreType> TYPES = List.of(
            // Stage 4-12 motor age: two foundational motor lines are generated now; remaining motor names are reserved for future expansion.
            type("direct_current_motor", "Direct Current Motor", "Direct Current Motor", 4, 12, 32, 3600, 18, 78, 0x5AD7FF, 0x3478FF, "basic"),
            type("servo_motor", "Servo Motor", "Servo Motor", 4, 12, 48, 4200, 24, 82, 0x65F0A2, 0x2AA35F, "basic"),

            // Stage 13-20 driver age.
            type("pulse_driver", "Pulse Driver", "Pulse Driver", 13, 20, 128, 7200, 48, 86, 0xFFB84A, 0xFF5F35, "advanced"),
            type("vector_driver", "Vector Driver", "Vector Driver", 13, 20, 192, 8600, 60, 88, 0x56E8FF, 0x7A5CFF, "elite"),

            // Stage 21-27 engine age.
            type("plasma_engine", "Plasma Engine", "Plasma Engine", 21, 27, 512, 14000, 120, 91, 0xFF5AF2, 0x652DFF, "ultimate"),
            type("warp_engine", "Warp Engine", "Warp Engine", 21, 27, 768, 18000, 150, 93, 0x44E5FF, 0x2E4BFF, "singularity"),

            // Stage 28-30 core age.
            type("quantum_pulse_core", "Quantum Pulse Core", "Quantum Pulse Core", 28, 30, 2048, 32000, 320, 96, 0x30F7FF, 0xD05CFF, "spacetime"),
            type("singularity_compression_core", "Singularity Compression Core", "Singularity Compression Core", 28, 30, 4096, 48000, 520, 98, 0x17101F, 0xFFFFFF, "nihility")
    );

    private static PowerCoreType type(String id, String enName, String zhName, int stageMin, int stageMax,
                                      int basePower, int baseRpm, int baseTorque, int baseEfficiency,
                                      int colorA, int colorB, String circuitTierId) {
        CircuitTier circuitTier = CircuitTier.TIERS.stream()
                .filter(tier -> tier.id().equals(circuitTierId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown circuit tier: " + circuitTierId));
        return new PowerCoreType(id, enName, zhName, stageMin, stageMax, basePower, baseRpm, baseTorque,
                baseEfficiency, colorA, colorB, circuitTier);
    }
}
