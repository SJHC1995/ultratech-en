package com.halfsword.ultratech.content;

import java.util.List;

public record SealMaterial(
        String id,
        String enName,
        String zhName,
        int stage,
        int baseStrengthMpa,
        int corrosionGrade,
        int minTemperature,
        int maxTemperature,
        int colorA,
        int colorB
) {
    public static final List<SealMaterial> MATERIALS = List.of(
            material("rubber", "Rubber", "Rubber", 4, 28, 3, 190, 420, 0x151515, 0x4C4C4C),
            material("silicone", "Silicone", "Silicone", 6, 34, 5, 170, 520, 0xD7E3EF, 0xFFFFFF),
            material("ptfe", "PTFE", "PTFE", 9, 42, 8, 120, 590, 0xE6FFFF, 0xFFFFFF),
            material("metal_graphite", "Metal Graphite", "Metal Graphite", 12, 110, 7, 80, 880, 0x202025, 0x9A9388),
            material("carbon_fiber", "Carbon Fiber", "Carbon Fiber", 15, 180, 8, 60, 1050, 0x11161A, 0x5C6D78),
            material("ceramic", "Ceramic", "Ceramic", 17, 260, 9, 40, 1450, 0xE9E8DE, 0xB8C8D8),
            material("diamond", "Diamond", "Diamond", 22, 520, 10, 20, 1800, 0xA7F2FF, 0xFFFFFF),
            material("boron_nitride", "Boron Nitride", "Boron Nitride", 24, 430, 11, 20, 1700, 0xF1E6C8, 0xFFFFFF),
            material("silicon_carbide", "Silicon Carbide", "Silicon Carbide", 26, 610, 12, 12, 2100, 0x1B2D2C, 0x64D5C5),
            material("alumina", "Alumina", "Alumina", 28, 560, 12, 10, 1950, 0xDEE6F0, 0xFFFFFF)
    );

    public String itemName(PressureLevel pressureLevel) {
        return id + "_" + pressureLevel.id() + "_seal";
    }

    public String stageText() {
        return stage + "+";
    }

    private static SealMaterial material(String id, String enName, String zhName, int stage, int baseStrengthMpa,
                                         int corrosionGrade, int minTemperature, int maxTemperature,
                                         int colorA, int colorB) {
        return new SealMaterial(id, enName, zhName, stage, baseStrengthMpa, corrosionGrade,
                minTemperature, maxTemperature, colorA, colorB);
    }
}
