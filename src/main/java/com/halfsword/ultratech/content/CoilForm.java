package com.halfsword.ultratech.content;

import java.util.List;

public record CoilForm(
        String id,
        String enName,
        String zhName,
        double inductanceMultiplier,
        double resistanceMultiplier,
        double fluxMultiplier,
        int temperatureBonus,
        int patternSeed
) {
    public static final List<CoilForm> FORMS = List.of(
            form("air_core", "Air-Core", "Air-Core", 0.82, 1.00, 0.72, 18, 1),
            form("iron_core", "Iron-Core", "Iron-Core", 1.12, 1.08, 1.18, 10, 2),
            form("toroidal", "Toroidal", "Toroidal", 1.35, 0.92, 1.30, 12, 3),
            form("solenoid", "Solenoid", "Solenoid", 1.22, 0.96, 1.12, 8, 4),
            form("helmholtz", "Helmholtz", "Helmholtz", 1.48, 1.04, 1.55, 16, 5),
            form("multipole", "Multipole", "Multipole", 1.62, 1.12, 1.78, 20, 6),
            form("twisted", "Twisted", "Twisted", 1.75, 1.18, 1.92, 22, 7),
            form("fractal", "Fractal", "Fractal", 1.96, 1.25, 2.15, 24, 8),
            form("topological", "Topological", "Topological", 2.18, 1.30, 2.42, 26, 9),
            form("vacuum", "Vacuum", "Vacuum", 2.35, 0.72, 2.68, -4, 10),
            form("klein_bottle", "Klein Bottle", "Klein Bottle", 2.70, 1.40, 3.05, 28, 11),
            form("mobius", "Mobius", "Mobius", 2.55, 1.34, 2.88, 25, 12),
            form("tornado", "Tornado", "Tornado", 2.85, 1.45, 3.20, 30, 13),
            form("fibonacci", "Fibonacci", "Fibonacci", 3.10, 1.52, 3.55, 32, 14),
            form("fractal_spiral", "Fractal Spiral", "Fractal Spiral", 3.38, 1.60, 3.96, 36, 15)
    );

    private static CoilForm form(String id, String enName, String zhName, double inductanceMultiplier,
                                 double resistanceMultiplier, double fluxMultiplier, int temperatureBonus,
                                 int patternSeed) {
        return new CoilForm(id, enName, zhName, inductanceMultiplier, resistanceMultiplier,
                fluxMultiplier, temperatureBonus, patternSeed);
    }
}
