package com.halfsword.ultratech.item;

public enum TechLevel {
    PRIMITIVE(1, 3, "tooltip.ultratech.tech_level.primitive"),
    BASIC(4, 8, "tooltip.ultratech.tech_level.basic"),
    ADVANCED(9, 16, "tooltip.ultratech.tech_level.advanced"),
    ELITE(17, 20, "tooltip.ultratech.tech_level.elite"),
    FUSION(21, 24, "tooltip.ultratech.tech_level.fusion"),
    SINGULARITY(25, 27, "tooltip.ultratech.tech_level.singularity"),
    SPACETIME(28, 28, "tooltip.ultratech.tech_level.spacetime"),
    COSMIC(29, 29, "tooltip.ultratech.tech_level.cosmic"),
    NIHILITY(30, 30, "tooltip.ultratech.tech_level.nihility");

    private final int minStage;
    private final int maxStage;
    private final String translationKey;

    TechLevel(int minStage, int maxStage, String translationKey) {
        this.minStage = minStage;
        this.maxStage = maxStage;
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    public static TechLevel forStage(int stage) {
        for (TechLevel level : values()) {
            if (stage >= level.minStage && stage <= level.maxStage) {
                return level;
            }
        }
        return stage < 1 ? PRIMITIVE : NIHILITY;
    }
}
