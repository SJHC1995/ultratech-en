package com.halfsword.ultratech.content;

import java.util.List;

public record PressureLevel(
        String id,
        String enName,
        String zhName,
        int tier,
        double strengthMultiplier,
        int corrosionBonus,
        int temperatureBonus,
        int color
) {
    public static final List<PressureLevel> LEVELS = List.of(
            level("low_pressure", "Low Pressure", "Low Pressure", 1, 1.00, 0, 20, 0x57D36A),
            level("medium_pressure", "Medium Pressure", "Medium Pressure", 2, 1.45, 1, 45, 0x4AA3FF),
            level("high_pressure", "High Pressure", "High Pressure", 3, 2.10, 2, 80, 0xB865FF),
            level("ultra_high_pressure", "Ultra-High Pressure", "Ultra-High Pressure", 4, 3.20, 3, 120, 0xFFB342),
            level("extra_high_pressure", "Extra-High Pressure", "Extra-High Pressure", 5, 4.60, 4, 170, 0xFF5A42),
            level("extreme", "Extreme", "Extreme", 6, 6.20, 5, 240, 0xFFFFFF)
    );

    private static PressureLevel level(String id, String enName, String zhName, int tier, double strengthMultiplier,
                                       int corrosionBonus, int temperatureBonus, int color) {
        return new PressureLevel(id, enName, zhName, tier, strengthMultiplier, corrosionBonus, temperatureBonus, color);
    }
}
