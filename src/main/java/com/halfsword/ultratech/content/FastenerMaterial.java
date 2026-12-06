package com.halfsword.ultratech.content;

import java.util.List;

public record FastenerMaterial(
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
    public static final List<FastenerMaterial> MATERIALS = List.of(
            material("copper", "Copper", "Copper", 4, 240, 3, 90, 620, 0xB86B3C, 0xF0A15A),
            material("iron", "Iron", "Iron", 4, 360, 2, 80, 720, 0x8A8A8A, 0xD0D0D0),
            material("steel", "Steel", "Steel", 6, 620, 4, 70, 860, 0x65707A, 0xC7D0D8),
            material("stainless_steel", "Stainless Steel", "Stainless Steel", 10, 760, 7, 70, 920, 0xA5B3BE, 0xF1FAFF),
            material("titanium", "Titanium", "Titanium", 17, 980, 8, 55, 1100, 0x8FA2B5, 0xD7E7F4),
            material("tungsten", "Tungsten", "Tungsten", 21, 1320, 6, 45, 1600, 0x4B5260, 0xA6B0BC),
            material("shadow", "Shadow", "Shadow", 25, 1880, 9, 20, 1900, 0x171021, 0x8756FF),
            material("quantum", "Quantum", "Quantum", 28, 2400, 10, 4, 2200, 0x2ED7FF, 0xC264FF),
            material("spacetime", "Spacetime", "Spacetime", 29, 3100, 11, 2, 2600, 0x4656FF, 0xFF68D2),
            material("cosmic", "Cosmic", "Cosmic", 30, 3800, 12, 1, 3100, 0x18245E, 0xFFD36A),
            material("nihility", "Nihility", "Nihility", 30, 5200, 14, 1, 4200, 0x020203, 0xFFFFFF),
            material("dark_matter", "Dark Matter", "Dark Matter", 30, 6200, 15, 1, 5200, 0x07000F, 0x9E35FF)
    );

    public String itemName(FastenerType type) {
        return id + "_" + type.id();
    }

    public String stageText() {
        return stage + "+";
    }

    private static FastenerMaterial material(String id, String enName, String zhName, int stage, int baseStrengthMpa,
                                             int corrosionGrade, int minTemperature, int maxTemperature,
                                             int colorA, int colorB) {
        return new FastenerMaterial(id, enName, zhName, stage, baseStrengthMpa, corrosionGrade,
                minTemperature, maxTemperature, colorA, colorB);
    }
}
