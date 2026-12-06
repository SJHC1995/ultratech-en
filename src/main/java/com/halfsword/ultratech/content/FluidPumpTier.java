package com.halfsword.ultratech.content;

import java.util.List;

public record FluidPumpTier(String id, String enName, String zhName, int stage, int transferRate, int pressureRating) {
    public static final List<FluidPumpTier> TIERS = List.of(
            tier("basic", "Basic", "Basic", 4, 1000, 2),
            tier("advanced", "Advanced", "Advanced", 9, 4000, 5),
            tier("elite", "Elite", "Elite", 17, 16000, 10),
            tier("ultimate", "Ultimate", "Ultimate", 20, 64000, 16),
            tier("singularity", "Singularity", "Singularity", 25, 256000, 28),
            tier("spacetime", "Spacetime", "Spacetime", 28, 512000, 40),
            tier("cosmic", "Cosmic", "Cosmic", 29, 1024000, 60),
            tier("nihility", "Nihility", "Nihility", 30, 4096000, 99)
    );

    private static FluidPumpTier tier(String id, String enName, String zhName, int stage, int transferRate, int pressureRating) {
        return new FluidPumpTier(id, enName, zhName, stage, transferRate, pressureRating);
    }

    public String itemName() {
        return id + "_fluid_pump";
    }
}
