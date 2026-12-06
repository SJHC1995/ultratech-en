package com.halfsword.ultratech.content;

import java.math.BigInteger;
import java.util.List;

public record CircuitTier(
        String id,
        String enName,
        String zhName,
        int stage,
        BigInteger gflops,
        int powerPerTick,
        double processNm,
        int color,
        String alloyId
) {
    public static final List<CircuitTier> TIERS = List.of(
            tier("basic", "Basic", "Basic", 4, 0, 8, 180.0D, 0x57D36A, "bronze"),
            tier("advanced", "Advanced", "Advanced", 9, 1, 24, 90.0D, 0x4AA3FF, "stainless_steel"),
            tier("elite", "Elite", "Elite", 17, 2, 80, 45.0D, 0xB865FF, "titanium_alloy"),
            tier("ultimate", "Ultimate", "Ultimate", 20, 3, 220, 22.0D, 0xFFB342, "nickel_superalloy"),
            tier("singularity", "Singularity", "Singularity", 25, 4, 640, 7.0D, 0xF2F2FF, "singularity_alloy"),
            tier("spacetime", "Spacetime", "Spacetime", 28, 5, 1600, 3.0D, 0x6D7BFF, "spacetime_alloy"),
            tier("cosmic", "Cosmic", "Cosmic", 29, 6, 4200, 1.0D, 0xFFD36A, "cosmic_alloy"),
            tier("nihility", "Nihility", "Nihility", 30, 7, 12000, 0.1D, 0xFFFFFF, "nihility_alloy")
    );

    private static CircuitTier tier(String id, String enName, String zhName, int stage, int tierIndex, int powerPerTick,
                                    double processNm, int color, String alloyId) {
        return new CircuitTier(id, enName, zhName, stage, BigInteger.valueOf(64L).multiply(BigInteger.valueOf(10_000L).pow(tierIndex)), powerPerTick, processNm, color, alloyId);
    }
}
