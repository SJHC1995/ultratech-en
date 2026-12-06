package com.halfsword.ultratech.content;

import java.util.List;

public record RelayStationTier(int level, String id, String enName, String zhName, double speedKmPerSecond,
                               int coverageRadiusTenThousandKm, boolean corrosionResistant) {
    public static final double[] SPEED_KM_PER_SECOND = {30.0D, 120.0D, 480.0D, 1_920.0D, 7_680.0D, 30_720.0D, 122_880.0D};
    public static final int[] COVERAGE_RADIUS_TEN_THOUSAND_KM = {500, 800, 1_280, 2_048, 3_277, 5_243, 8_389};

    public static final List<RelayStationTier> TIERS = List.of(
            new RelayStationTier(1, "tier1", "Tier 1", "Tier 1", SPEED_KM_PER_SECOND[0], COVERAGE_RADIUS_TEN_THOUSAND_KM[0], false),
            new RelayStationTier(2, "tier2", "Tier 2", "Tier 2", SPEED_KM_PER_SECOND[1], COVERAGE_RADIUS_TEN_THOUSAND_KM[1], false),
            new RelayStationTier(3, "tier3", "Tier 3", "Tier 3", SPEED_KM_PER_SECOND[2], COVERAGE_RADIUS_TEN_THOUSAND_KM[2], true),
            new RelayStationTier(4, "tier4", "Tier 4", "Tier 4", SPEED_KM_PER_SECOND[3], COVERAGE_RADIUS_TEN_THOUSAND_KM[3], true),
            new RelayStationTier(5, "tier5", "Tier 5", "Tier 5", SPEED_KM_PER_SECOND[4], COVERAGE_RADIUS_TEN_THOUSAND_KM[4], true),
            new RelayStationTier(6, "tier6", "Tier 6", "Tier 6", SPEED_KM_PER_SECOND[5], COVERAGE_RADIUS_TEN_THOUSAND_KM[5], true),
            new RelayStationTier(7, "tier7", "Tier 7", "Tier 7", SPEED_KM_PER_SECOND[6], COVERAGE_RADIUS_TEN_THOUSAND_KM[6], true)
    );

    public static RelayStationTier byLevel(int level) {
        int clamped = Math.max(1, Math.min(TIERS.size(), level));
        return TIERS.get(clamped - 1);
    }

    public String itemName() {
        return level == 1 ? "relay_signal_station" : id + "_relay_signal_station";
    }
}
