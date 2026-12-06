package com.halfsword.ultratech.content;

import com.halfsword.ultratech.item.StarChartItem;

import java.util.List;

public record SpaceBody(int index, String chartBody, String nameKey, int researchStage, long distanceKm,
                        int minProbeTier, int minRelayTier, int targetX, int targetZ, int landingY,
                        int signalInterferencePercent, boolean implemented, BodyType bodyType) {
    public static final SpaceBody MOON = new SpaceBody(0, StarChartItem.BODY_MOON, "gui.ultratech.spacecraft_console.moon", 20,
            384_400L, 1, 1, 400, 400, 400, 0, true, BodyType.MOON);
    public static final SpaceBody MARS = new SpaceBody(1, StarChartItem.BODY_MARS, "gui.ultratech.spacecraft_console.mars", 24,
            78_000_000L, 1, 1, 1200, 81_600, 400, 0, true, BodyType.TERRESTRIAL);
    public static final SpaceBody MERCURY = new SpaceBody(2, StarChartItem.BODY_MERCURY, "gui.ultratech.spacecraft_console.mercury", 23,
            91_700_000L, 2, 2, 2000, 258_800, 400, 0, true, BodyType.TERRESTRIAL);
    public static final SpaceBody VENUS = new SpaceBody(3, StarChartItem.BODY_VENUS, "gui.ultratech.spacecraft_console.venus", 28,
            108_000_000L, 3, 3, -1600, 108_000, 500, 0, true, BodyType.TERRESTRIAL);
    public static final SpaceBody CERES = new SpaceBody(4, StarChartItem.BODY_CERES, "gui.ultratech.spacecraft_console.ceres", 27,
            420_000_000L, 3, 3, 2800, 420_000, 400, 20, true, BodyType.DWARF_PLANET);
    public static final SpaceBody VESTA = new SpaceBody(5, StarChartItem.BODY_VESTA, "gui.ultratech.spacecraft_console.vesta", 27,
            440_000_000L, 4, 4, -3200, 440_000, 400, 20, true, BodyType.DWARF_PLANET);
    public static final SpaceBody SATURN = new SpaceBody(6, StarChartItem.BODY_SATURN, "gui.ultratech.spacecraft_console.saturn", 28,
            572_000_000L, 5, 5, 4200, 572_000, 192, 35, true, BodyType.GAS_GIANT);
    public static final SpaceBody URANUS = new SpaceBody(7, StarChartItem.BODY_URANUS, "gui.ultratech.spacecraft_console.uranus", 29,
            1_150_000_000L, 6, 6, -5000, 1_150_000, 400, 45, true, BodyType.ICE_GIANT);
    public static final SpaceBody NEPTUNE = new SpaceBody(8, StarChartItem.BODY_NEPTUNE, "gui.ultratech.spacecraft_console.neptune", 29,
            1_800_000_000L, 6, 6, 5600, 1_800_000, 400, 55, true, BodyType.ICE_GIANT);
    public static final SpaceBody PLUTO = new SpaceBody(9, StarChartItem.BODY_PLUTO, "gui.ultratech.spacecraft_console.pluto", 30,
            2_100_000_000L, 7, 7, -6400, 2_100_000, 400, 60, true, BodyType.DWARF_PLANET);
    public static final List<SpaceBody> IMPLEMENTED = List.of(MOON, MARS, MERCURY, VENUS, CERES, VESTA,
            SATURN, URANUS, NEPTUNE, PLUTO);

    public static SpaceBody byIndex(int index) {
        return IMPLEMENTED.stream().filter(body -> body.index == index).findFirst().orElse(MOON);
    }

    public static SpaceBody byChartBody(String chartBody) {
        return IMPLEMENTED.stream().filter(body -> body.chartBody.equals(chartBody)).findFirst().orElse(MOON);
    }

    public boolean unlockedBy(int researchStage) {
        return researchStage >= this.researchStage;
    }

    public boolean canUseProbeTier(int tier) {
        return tier >= minProbeTier;
    }

    public boolean canUseRelayTier(int tier) {
        return tier >= minRelayTier;
    }

    public boolean canLand() {
        return bodyType != BodyType.GAS_GIANT;
    }

    public boolean isOrbitalOnly() {
        return !canLand();
    }

    public enum BodyType {
        MOON,
        TERRESTRIAL,
        DWARF_PLANET,
        ICE_GIANT,
        GAS_GIANT
    }
}
