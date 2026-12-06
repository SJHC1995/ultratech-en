package com.halfsword.ultratech.content;

import java.util.List;

public record MagneticCoreMaterial(
        String id,
        String enName,
        String zhName,
        int stage,
        double baseInductance,
        double baseResistance,
        double baseFlux,
        int workingTemperature,
        int colorA,
        int colorB
) {
    public static final List<MagneticCoreMaterial> MATERIALS = List.of(
            core("ferrite", "Ferrite", "Ferrite", 4, 0.45, 0.20, 0.88, 430, 0x25252A, 0x5E636A),
            core("silicon_steel", "Silicon Steel", "Silicon Steel", 6, 0.52, 0.18, 1.02, 470, 0x5E6570, 0xAEB7C2),
            core("permalloy", "Permalloy", "Permalloy", 9, 0.72, 0.15, 1.28, 490, 0xA09CC0, 0xE6E2FF),
            core("amorphous", "Amorphous", "Amorphous", 12, 0.90, 0.12, 1.55, 520, 0x262D39, 0x56B6C8),
            core("nanocrystalline", "Nanocrystalline", "Nanocrystalline", 15, 1.10, 0.095, 1.82, 550, 0x334B5A, 0x8FFFF0),
            core("neodymium_magnet", "Neodymium Magnet", "Neodymium Magnet", 17, 1.25, 0.080, 2.05, 500, 0xC7D8E8, 0x70B8FF),
            core("samarium_cobalt", "Samarium Cobalt", "Samarium Cobalt", 18, 1.34, 0.074, 2.18, 600, 0x6E6A74, 0xD0A58A),
            core("rubidium_magnet", "Rubidium Magnet", "Rubidium Magnet", 19, 1.48, 0.069, 2.35, 560, 0x7A2DD6, 0xE079FF),
            core("neodymium_iron_boron", "Neodymium-Iron-Boron", "Neodymium-Iron-Boron", 20, 1.62, 0.061, 2.60, 535, 0xBFC9D6, 0x5FA7FF),
            core("alnico", "Alnico", "Alnico", 21, 1.52, 0.070, 2.45, 800, 0xC98B54, 0xEAD38A),
            core("samarium_iron_nitrogen", "Samarium-Iron-Nitrogen", "Samarium-Iron-Nitrogen", 22, 1.74, 0.055, 2.82, 640, 0x87676A, 0xFFB6A3),
            core("neodymium_nitrogen", "Neodymium-Nitrogen", "Neodymium-Nitrogen", 24, 1.92, 0.049, 3.05, 610, 0x5F82FF, 0xC9F1FF),
            core("iron_nitrogen", "Iron-Nitrogen", "Iron-Nitrogen", 25, 2.08, 0.043, 3.34, 680, 0x777F88, 0xD8E6F2),
            core("cobalt_iron", "Cobalt-Iron", "Cobalt-Iron", 27, 2.28, 0.038, 3.70, 720, 0x6570A8, 0xFF8686),
            core("nickel_iron", "Nickel-Iron", "Nickel-Iron", 28, 2.55, 0.032, 4.10, 760, 0x94A4A8, 0xDDECF0)
    );

    public String itemName() {
        return id + "_magnetic_core";
    }

    private static MagneticCoreMaterial core(String id, String enName, String zhName, int stage,
                                             double baseInductance, double baseResistance, double baseFlux,
                                             int workingTemperature, int colorA, int colorB) {
        return new MagneticCoreMaterial(id, enName, zhName, stage, baseInductance, baseResistance, baseFlux,
                workingTemperature, colorA, colorB);
    }
}
