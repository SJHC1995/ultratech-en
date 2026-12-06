package com.halfsword.ultratech.content;

import java.util.List;

public record ConnectorVariant(
        ConnectorFamily family,
        String id,
        String enName,
        String zhName,
        int tier,
        int strengthMpa,
        int corrosionGrade,
        int minTemperature,
        int maxTemperature,
        int colorA,
        int colorB
) {
    public String itemName() {
        return id + "_" + family.suffix();
    }

    public static final List<ConnectorVariant> PIPE = List.of(
            pipe("low_pressure", "Low Pressure", "Low Pressure", 1, 180, 4, 160, 520, 0x57D36A),
            pipe("medium_pressure", "Medium Pressure", "Medium Pressure", 2, 320, 5, 140, 680, 0x4AA3FF),
            pipe("high_pressure", "High Pressure", "High Pressure", 3, 620, 7, 100, 860, 0xB865FF),
            pipe("ultra_high_pressure", "Ultra-High Pressure", "Ultra-High Pressure", 4, 980, 9, 60, 1200, 0xFFB342),
            pipe("extra_high_pressure", "Extra-High Pressure", "Extra-High Pressure", 5, 1480, 11, 20, 1600, 0xFF5A42),
            pipe("extreme", "Extreme", "Extreme", 6, 2200, 13, 4, 2300, 0xFFFFFF)
    );

    public static final List<ConnectorVariant> CABLE = List.of(
            cable("low_voltage", "Low Voltage", "Low Pressure", 1, 120, 4, 170, 480, 0x57D36A),
            cable("medium_voltage", "Medium Voltage", "Medium Pressure", 2, 220, 5, 150, 620, 0x4AA3FF),
            cable("high_voltage", "High Voltage", "High Pressure", 3, 420, 7, 120, 760, 0xB865FF),
            cable("extra_high_voltage", "Extra-High Voltage", "Extra-High Voltage", 4, 760, 8, 80, 980, 0xFFB342),
            cable("ultra_high_voltage", "Ultra-High Voltage", "Ultra-High Voltage", 5, 1180, 10, 40, 1350, 0xFF5A42),
            cable("superconducting", "Superconducting", "Superconducting", 6, 1680, 12, 1, 2200, 0x72F7FF)
    );

    public static final List<ConnectorVariant> FLUID = List.of(
            fluid("1x", "1x", "1x", 1, 140, 4, 160, 520, 0x57D36A),
            fluid("2x", "2x", "2x", 2, 260, 5, 140, 650, 0x4AA3FF),
            fluid("4x", "4x", "4x", 3, 500, 7, 100, 820, 0xB865FF),
            fluid("8x", "8x", "8x", 4, 860, 8, 70, 1100, 0xFFB342),
            fluid("16x", "16x", "16x", 5, 1320, 10, 30, 1500, 0xFF5A42),
            fluid("32x", "32x", "32x", 6, 1980, 12, 4, 2100, 0xFFFFFF)
    );

    public static final List<ConnectorVariant> VARIANTS = List.of(
            PIPE.get(0), PIPE.get(1), PIPE.get(2), PIPE.get(3), PIPE.get(4), PIPE.get(5),
            CABLE.get(0), CABLE.get(1), CABLE.get(2), CABLE.get(3), CABLE.get(4), CABLE.get(5),
            FLUID.get(0), FLUID.get(1), FLUID.get(2), FLUID.get(3), FLUID.get(4), FLUID.get(5)
    );

    private static ConnectorVariant pipe(String id, String enName, String zhName, int tier, int strengthMpa,
                                         int corrosionGrade, int minTemperature, int maxTemperature, int color) {
        return new ConnectorVariant(ConnectorFamily.PIPE, id, enName, zhName, tier, strengthMpa, corrosionGrade,
                minTemperature, maxTemperature, 0x5A6670, color);
    }

    private static ConnectorVariant cable(String id, String enName, String zhName, int tier, int strengthMpa,
                                          int corrosionGrade, int minTemperature, int maxTemperature, int color) {
        return new ConnectorVariant(ConnectorFamily.CABLE, id, enName, zhName, tier, strengthMpa, corrosionGrade,
                minTemperature, maxTemperature, 0x282A36, color);
    }

    private static ConnectorVariant fluid(String id, String enName, String zhName, int tier, int strengthMpa,
                                          int corrosionGrade, int minTemperature, int maxTemperature, int color) {
        return new ConnectorVariant(ConnectorFamily.FLUID_COUPLER, "flow_" + id, enName, zhName, tier,
                strengthMpa, corrosionGrade, minTemperature, maxTemperature, 0x1E5C75, color);
    }
}
