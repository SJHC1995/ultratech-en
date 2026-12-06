package com.halfsword.ultratech.content;

import java.util.List;

public record ProbeTier(int level, String id, String enName, String zhName, long speedKmPerSecond,
                        int durability, boolean corrosionResistant) {
    public static final long[] SPEED_KM_PER_SECOND = {50L, 365L, 2_660L, 19_400L, 141_000L, 1_030_000L, 7_500_000L};

    public static final List<ProbeTier> TIERS = List.of(
            new ProbeTier(1, "tier1", "Tier 1", "Tier 1", SPEED_KM_PER_SECOND[0], 1000, false),
            new ProbeTier(2, "tier2", "Tier 2", "Tier 2", SPEED_KM_PER_SECOND[1], 1400, false),
            new ProbeTier(3, "tier3", "Tier 3", "Tier 3", SPEED_KM_PER_SECOND[2], 1900, true),
            new ProbeTier(4, "tier4", "Tier 4", "Tier 4", SPEED_KM_PER_SECOND[3], 2600, true),
            new ProbeTier(5, "tier5", "Tier 5", "Tier 5", SPEED_KM_PER_SECOND[4], 3400, true),
            new ProbeTier(6, "tier6", "Tier 6", "Tier 6", SPEED_KM_PER_SECOND[5], 4400, true),
            new ProbeTier(7, "tier7", "Tier 7", "Tier 7", SPEED_KM_PER_SECOND[6], 6400, true)
    );

    public static ProbeTier byLevel(int level) {
        int clamped = Math.max(1, Math.min(TIERS.size(), level));
        return TIERS.get(clamped - 1);
    }

    public String itemName() {
        return level == 1 ? "planetary_probe" : id + "_planetary_probe";
    }
}
