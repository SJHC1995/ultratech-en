package com.halfsword.ultratech.content;

import java.util.List;

public record FluidTankTier(String id, String enName, String zhName, int stage, int capacityMb, int transferRateMb) {
    public static final List<FluidTankTier> TIERS = List.of(
            tier("basic", "Basic", "Basic", 4, 16_000, 250),
            tier("advanced", "Advanced", "Advanced", 9, 64_000, 1_000),
            tier("elite", "Elite", "Elite", 17, 256_000, 4_000),
            tier("ultimate", "Ultimate", "Ultimate", 20, 1_024_000, 16_000),
            tier("singularity", "Singularity", "Singularity", 25, 4_096_000, 64_000),
            tier("spacetime", "Spacetime", "Spacetime", 28, 16_384_000, 256_000),
            tier("cosmic", "Cosmic", "Cosmic", 29, 65_536_000, 1_024_000),
            tier("nihility", "Nihility", "Nihility", 30, 262_144_000, 4_096_000)
    );

    private static FluidTankTier tier(String id, String enName, String zhName, int stage, int capacityMb, int transferRateMb) {
        return new FluidTankTier(id, enName, zhName, stage, capacityMb, transferRateMb);
    }

    public String blockName() {
        return id + "_fluid_tank";
    }
}
