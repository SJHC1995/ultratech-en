package com.halfsword.ultratech.content;

import net.minecraft.world.level.material.MapColor;

import java.util.List;

public record PlanetaryResource(String id, String enName, String zhName, MapColor mapColor, int baseColor, int oreColor) {
    public static final List<PlanetaryResource> PLANETS = List.of(
            new PlanetaryResource("mercurian", "Mercurian", "Mercury", MapColor.TERRACOTTA_LIGHT_GRAY, 0xFF8D8378, 0xFFD8C26A),
            new PlanetaryResource("venusian", "Venusian", "Venus", MapColor.TERRACOTTA_YELLOW, 0xFFC68D45, 0xFFFFD36A),
            new PlanetaryResource("earth", "Earth", "Earth", MapColor.GRASS, 0xFF3F7F5B, 0xFF64B5F6),
            new PlanetaryResource("martian", "Martian", "Mars", MapColor.TERRACOTTA_RED, 0xFFA54A32, 0xFFFF8A4A),
            new PlanetaryResource("jovian", "Jovian", "Jupiter", MapColor.TERRACOTTA_ORANGE, 0xFFD1A06A, 0xFFFFE0A3),
            new PlanetaryResource("saturnian", "Saturnian", "Saturn", MapColor.SAND, 0xFFD6BE82, 0xFFFFDFA0),
            new PlanetaryResource("uranian", "Uranian", "Uranus", MapColor.COLOR_CYAN, 0xFF77C8D3, 0xFFB8F6FF),
            new PlanetaryResource("neptunian", "Neptunian", "Neptune", MapColor.COLOR_BLUE, 0xFF2F5FAE, 0xFF7FA8FF),
            new PlanetaryResource("plutonian", "Plutonian", "Pluto", MapColor.TERRACOTTA_WHITE, 0xFFB8A997, 0xFFE6D2C0)
    );

    public String surfaceBlockName() {
        return id + "_surface_rock";
    }

    public String oreBlockName() {
        return id + "_resource_ore";
    }

    public String sampleItemName() {
        return id + "_mineral_sample";
    }
}
