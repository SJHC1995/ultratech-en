package com.halfsword.ultratech.content;

import java.util.List;

public record CasingMaterial(
        String id,
        String enName,
        String zhName,
        int baseDurability,
        int baseResistance,
        int baseWeight,
        int colorA,
        int colorB
) {
    public static final List<CasingMaterial> MATERIALS = List.of(
            material("wood", "Wood", "Wood", 120, 8, 6, 0x7A4A24, 0xC48A46),
            material("stone", "Stone", "Stone", 220, 18, 18, 0x6E6E6E, 0xB3B3B3),
            material("copper", "Copper", "Copper", 320, 26, 22, 0xB86B3C, 0xF0A15A),
            material("iron", "Iron", "Iron", 460, 38, 32, 0x9A9A9A, 0xDCD1C3),
            material("steel", "Steel", "Steel", 680, 56, 34, 0x68727D, 0xC7D0D8),
            material("aluminum", "Aluminum", "Aluminum", 520, 44, 18, 0xC8D5DE, 0xF3FAFF),
            material("titanium", "Titanium", "Titanium", 860, 72, 24, 0x8FA2B5, 0xD7E7F4),
            material("tungsten", "Tungsten", "Tungsten", 1120, 95, 48, 0x4B5260, 0xA6B0BC),
            material("beryllium", "Beryllium", "Beryllium", 760, 64, 16, 0x8ECF5E, 0xD8F3A2),
            material("carbon_fiber", "Carbon Fiber", "Carbon Fiber", 900, 80, 12, 0x11161A, 0x5C6D78),
            material("shadow", "Shadow", "Shadow", 1400, 120, 28, 0x171021, 0x8756FF),
            material("quantum", "Quantum", "Quantum", 1900, 155, 20, 0x2ED7FF, 0xC264FF),
            material("spacetime", "Spacetime", "Spacetime", 2500, 205, 22, 0x4656FF, 0xFF68D2),
            material("cosmic", "Cosmic", "Cosmic", 3200, 260, 26, 0x18245E, 0xFFD36A),
            material("nihility", "Nihility", "Nihility", 4800, 360, 14, 0x020203, 0xFFFFFF)
    );

    public static CasingMaterial byId(String id) {
        return MATERIALS.stream()
                .filter(material -> material.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown casing material: " + id));
    }

    private static CasingMaterial material(String id, String enName, String zhName, int baseDurability,
                                           int baseResistance, int baseWeight, int colorA, int colorB) {
        return new CasingMaterial(id, enName, zhName, baseDurability, baseResistance, baseWeight, colorA, colorB);
    }
}
