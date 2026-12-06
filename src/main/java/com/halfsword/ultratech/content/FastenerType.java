package com.halfsword.ultratech.content;

import java.util.List;

public record FastenerType(
        String id,
        String enName,
        String zhName,
        double strengthMultiplier,
        int corrosionBonus,
        int temperatureBonus,
        int shapeSeed
) {
    public static final List<FastenerType> TYPES = List.of(
            type("bolt", "Bolt", "Bolt", 1.10, 0, 30, 1),
            type("nut", "Nut", "Nut", 0.92, 1, 20, 2),
            type("rivet", "Rivet", "Rivet", 1.00, 0, 25, 3),
            type("screw", "Screw", "Screw", 0.86, 0, 18, 4),
            type("washer", "Washer", "Washer", 0.55, 2, 12, 5),
            type("pin", "Pin", "Pin", 0.78, 0, 16, 6),
            type("key", "Key", "Key", 0.88, 0, 22, 7),
            type("circlip", "Circlip", "Circlip", 0.64, 2, 14, 8),
            type("expansion_bolt", "Expansion Bolt", "Expansion Bolt", 1.28, 1, 35, 9),
            type("self_tapping_screw", "Self-Tapping Screw", "Self-Tapping Screw", 0.96, 0, 24, 10)
    );

    private static FastenerType type(String id, String enName, String zhName, double strengthMultiplier,
                                     int corrosionBonus, int temperatureBonus, int shapeSeed) {
        return new FastenerType(id, enName, zhName, strengthMultiplier, corrosionBonus, temperatureBonus, shapeSeed);
    }
}
