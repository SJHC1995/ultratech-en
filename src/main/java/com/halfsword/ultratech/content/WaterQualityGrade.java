package com.halfsword.ultratech.content;

public enum WaterQualityGrade {
    INDUSTRIAL_RAW("industrial_raw"),
    COOLING("cooling"),
    BOILER_FEED("boiler_feed"),
    PROCESS_PURE("process_pure"),
    HIGH_PURITY("high_purity"),
    ULTRAPURE("ultrapure");

    private final String id;

    WaterQualityGrade(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static WaterQualityGrade fromOrdinal(int ordinal) {
        WaterQualityGrade[] grades = values();
        return grades[Math.max(0, Math.min(grades.length - 1, ordinal))];
    }
}
