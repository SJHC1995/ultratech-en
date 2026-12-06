package com.halfsword.ultratech.content;

import java.util.List;

public record CoilMaterial(
        String id,
        String enName,
        String zhName,
        int stage,
        double baseInductance,
        double baseResistance,
        double baseFlux,
        int workingTemperature,
        int colorA,
        int colorB,
        RecipeFamily recipeFamily
) {
    public enum RecipeFamily {
        BASIC,
        SUPERCONDUCTING,
        QUANTUM,
        VOID
    }

    public static final List<CoilMaterial> MATERIALS = List.of(
            material("copper", "Copper", "Copper", 4, 0.18, 0.82, 0.22, 330, 0xB86B3C, 0xF0A15A, RecipeFamily.BASIC),
            material("silver", "Silver", "Silver", 8, 0.22, 0.54, 0.28, 340, 0xC8D8E8, 0xFFFFFF, RecipeFamily.BASIC),
            material("gold", "Gold", "Gold", 10, 0.25, 0.62, 0.31, 350, 0xD6A93D, 0xFFE88A, RecipeFamily.BASIC),
            material("superconducting", "Superconducting", "Superconducting", 23, 0.95, 0.015, 1.18, 8, 0x72F7FF, 0xFFFFFF, RecipeFamily.SUPERCONDUCTING),
            material("niobium_titanium", "Niobium-Titanium", "Niobium-Titanium", 23, 1.12, 0.010, 1.36, 7, 0x8197FF, 0x68F0FF, RecipeFamily.SUPERCONDUCTING),
            material("niobium_tin", "Niobium-Tin", "Niobium-Tin", 24, 1.35, 0.008, 1.58, 6, 0xAC8DFF, 0xE6F2FF, RecipeFamily.SUPERCONDUCTING),
            material("high_temperature_superconductor", "High-Temperature Superconductor", "High-Temperature Superconductor", 25, 1.60, 0.012, 1.82, 77, 0xFF6CE8, 0x6CFFF1, RecipeFamily.SUPERCONDUCTING),
            material("quantum", "Quantum", "Quantum", 28, 2.20, 0.004, 2.45, 4, 0x2ED7FF, 0xC264FF, RecipeFamily.QUANTUM),
            material("shadow", "Shadow", "Shadow", 28, 2.45, 0.006, 2.70, 5, 0x171021, 0x8756FF, RecipeFamily.QUANTUM),
            material("void", "Void", "Void", 30, 3.10, 0.002, 3.60, 3, 0x050510, 0x7A1DFF, RecipeFamily.VOID),
            material("spacetime", "Spacetime", "Spacetime", 30, 3.45, 0.0015, 4.10, 2, 0x4656FF, 0xFF68D2, RecipeFamily.VOID),
            material("cosmic", "Cosmic", "Cosmic", 30, 3.90, 0.0010, 4.80, 1, 0x18245E, 0xFFD36A, RecipeFamily.VOID)
    );

    public String stageText() {
        return stage + "+";
    }

    public String itemName(CoilForm form) {
        return id + "_" + form.id() + "_coil";
    }

    private static CoilMaterial material(String id, String enName, String zhName, int stage, double baseInductance,
                                         double baseResistance, double baseFlux, int workingTemperature,
                                         int colorA, int colorB, RecipeFamily recipeFamily) {
        return new CoilMaterial(id, enName, zhName, stage, baseInductance, baseResistance, baseFlux,
                workingTemperature, colorA, colorB, recipeFamily);
    }
}
