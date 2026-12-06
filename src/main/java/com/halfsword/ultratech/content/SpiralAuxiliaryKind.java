package com.halfsword.ultratech.content;

/**
 * Adjacent retrofit modules keep earlier factory equipment useful after a
 * stage crossing. Multipliers are basis points for network and GUI sync.
 */
public enum SpiralAuxiliaryKind {
    MECHANICAL_ASSIST_MODULE("mechanical_assist_module", 12_000, 1, 4),
    THERMAL_PREHEATER_MODULE("thermal_preheater_module", 12_000, 4, 8),
    COMBUSTION_STABILIZER_MODULE("combustion_stabilizer_module", 12_000, 8, 12),
    GRID_REGULATOR_MODULE("grid_regulator_module", 12_000, 12, 20),
    CRYOGENIC_RECIRCULATION_MODULE("cryogenic_recirculation_module", 12_000, 20, 29),
    SINGULARITY_RETROFIT_MODULE("singularity_retrofit_module", 1_000_000, 1, 5);

    private final String id;
    private final int outputMultiplierBps;
    private final int minStage;
    private final int maxStage;

    SpiralAuxiliaryKind(String id, int outputMultiplierBps, int minStage, int maxStage) {
        this.id = id;
        this.outputMultiplierBps = outputMultiplierBps;
        this.minStage = minStage;
        this.maxStage = maxStage;
    }

    public String id() {
        return id;
    }

    public int outputMultiplierBps() {
        return outputMultiplierBps;
    }

    public boolean supportsStage(int stage) {
        return stage >= minStage && stage <= maxStage;
    }

    public String nameKey() {
        return "block.ultratech." + id;
    }
}
