package com.halfsword.ultratech.content;

import java.util.List;

public record ChemicalIntermediate(
        String id,
        String enName,
        String zhName,
        String group,
        int stage,
        double molecularWeight,
        int meltingPoint,
        int colorA,
        int colorB
) {
    public String stageText() {
        return stage + "+";
    }

    public static final List<ChemicalIntermediate> CHEMICALS = List.of(
            chemical("sulfur", "Sulfur", "Sulfur", "basic", 4, 32.06D, 115, 0xE4C64A, 0xFFF18A),
            chemical("carbon", "Carbon", "Carbon", "basic", 4, 12.01D, 3550, 0x151515, 0x555555),
            chemical("redstone_alloy", "Redstone Alloy", "Redstone Alloy", "basic", 6, 156.40D, 980, 0x8B1616, 0xFF3838),
            chemical("glowstone", "Glowstone", "Glowstone", "basic", 6, 110.00D, 1120, 0xD9B13E, 0xFFF0A0),
            chemical("limestone", "Limestone", "Limestone", "basic", 5, 100.09D, 825, 0xBFC0AE, 0xF0F0DC),
            chemical("silicon_dioxide", "Silicon Dioxide", "Silicon Dioxide", "chemical", 9, 60.08D, 1710, 0xD6E2EA, 0xFFFFFF),
            chemical("silicon_carbide", "Silicon Carbide", "Silicon Carbide", "chemical", 11, 40.10D, 2730, 0x28303A, 0x8EA0A8),
            chemical("silicon_nitride", "Silicon Nitride", "Silicon Nitride", "chemical", 12, 140.28D, 1900, 0x9AA2A7, 0xE8EEF2),
            chemical("borax", "Borax", "Borax", "chemical", 9, 381.37D, 743, 0xD9F4FF, 0xFFFFFF),
            chemical("titanium_dioxide", "Titanium Dioxide", "Titanium Dioxide", "chemical", 10, 79.87D, 1843, 0xF4F4F0, 0xFFFFFF),
            chemical("aluminum_oxide", "Aluminum Oxide", "Alumina", "chemical", 10, 101.96D, 2072, 0xC9D3DD, 0xFFFFFF),
            chemical("magnesium_oxide", "Magnesium Oxide", "Magnesium Oxide", "chemical", 10, 40.30D, 2852, 0xE2E4D8, 0xFFFFFF),
            chemical("zirconium_oxide", "Zirconium Oxide", "Zirconium Oxide", "chemical", 12, 123.22D, 2715, 0xD6DDE2, 0xFFFFFF),
            chemical("high_purity_silicon", "High-Purity Silicon", "High-Purity Silicon", "semiconductor", 13, 28.09D, 1414, 0x505A66, 0xD0D8E8),
            chemical("gallium_arsenide", "Gallium Arsenide", "Gallium Arsenide", "semiconductor", 14, 144.64D, 1238, 0x596273, 0xC8D5E8),
            chemical("gallium_nitride", "Gallium Nitride", "Gallium Nitride", "semiconductor", 14, 83.73D, 2500, 0x4C6F8F, 0xBDE8FF),
            chemical("indium_phosphide", "Indium Phosphide", "Indium Phosphide", "semiconductor", 15, 145.79D, 1062, 0x4E4A68, 0xBDB6EF),
            chemical("cadmium_telluride", "Cadmium Telluride", "Cadmium Telluride", "semiconductor", 16, 240.01D, 1092, 0x4A2932, 0xD88A9A),
            chemical("silicon_carbide_wafer", "Silicon Carbide Wafer", "Silicon Carbide Wafer", "semiconductor", 18, 40.10D, 2730, 0x1C252B, 0x62E7FF),
            chemical("uranium_oxide", "Uranium Oxide", "Uranium Oxide", "nuclear", 17, 270.03D, 2865, 0x46662E, 0xA8FF4A),
            chemical("uranyl_fluoride", "Uranyl Fluoride", "Uranyl Fluoride", "nuclear", 18, 308.02D, 300, 0x6B8A31, 0xE0FF73),
            chemical("plutonium_oxide", "Plutonium Oxide", "Plutonium Oxide", "nuclear", 20, 276.00D, 2400, 0x334222, 0x88E05B),
            chemical("thorium_oxide", "Thorium Oxide", "Thorium Oxide", "nuclear", 19, 264.04D, 3390, 0xB6B197, 0xF2EBC4),
            chemical("beryllium_oxide", "Beryllium Oxide", "Beryllium Oxide", "nuclear", 17, 25.01D, 2530, 0xD6F0D2, 0xFFFFFF),
            chemical("nuclear_grade_zirconium_oxide", "Nuclear-Grade Zirconium Oxide", "Nuclear-Grade Zirconium Oxide", "nuclear", 20, 123.22D, 2715, 0xC9DDE8, 0xFFFFFF),
            chemical("tantalum", "Tantalum", "Tantalum", "advanced_alloy", 25, 180.95D, 3017, 0x5B5965, 0xB2AFC0),
            chemical("rhenium", "Rhenium", "Rhenium", "advanced_alloy", 25, 186.21D, 3186, 0x858EA0, 0xE0E6F4),
            chemical("hafnium", "Hafnium", "Hafnium", "advanced_alloy", 25, 178.49D, 2233, 0x6F7985, 0xCDD6E0),
            chemical("zirconium", "Zirconium", "Zirconium", "advanced_alloy", 25, 91.22D, 1855, 0xB5C0B8, 0xEFF7EF),
            chemical("vanadium", "Vanadium", "Vanadium", "advanced_alloy", 25, 50.94D, 1910, 0x667A8A, 0xC5D9E8),
            chemical("chromium", "Chromium", "Chromium", "advanced_alloy", 25, 52.00D, 1907, 0x8AA0A8, 0xE1F0F4),
            chemical("molybdenum", "Molybdenum", "Molybdenum", "advanced_alloy", 25, 95.95D, 2623, 0x737F91, 0xD0D8E8),
            chemical("tungsten", "Tungsten", "Tungsten", "advanced_alloy", 25, 183.84D, 3422, 0x555E70, 0xBAC5D8),
            chemical("ruthenium", "Ruthenium", "Ruthenium", "advanced_alloy", 26, 101.07D, 2334, 0x6B7480, 0xC3CCD7),
            chemical("rhodium", "Rhodium", "Rhodium", "advanced_alloy", 26, 102.91D, 1964, 0x9AA5B2, 0xF0F6FF),
            chemical("palladium", "Palladium", "Palladium", "advanced_alloy", 26, 106.42D, 1555, 0xA7A8A0, 0xF4F4E8),
            chemical("osmium", "Osmium", "Osmium", "advanced_alloy", 27, 190.23D, 3033, 0x35445A, 0x8EA1BF),
            chemical("iridium", "Iridium", "Iridium", "advanced_alloy", 27, 192.22D, 2446, 0x7B7C88, 0xE0E2F0),
            chemical("platinum", "Platinum", "Platinum", "advanced_alloy", 28, 195.08D, 1768, 0xB5B7C4, 0xFFFFFF),
            chemical("shadow_dust", "Shadow Dust", "Shadow Dust", "endgame", 29, 0.00D, 666, 0x160C22, 0x7C52D6),
            chemical("quantum_shard", "Quantum Shard", "Quantum Shard", "endgame", 29, 0.01D, -273, 0x2ED7FF, 0xC264FF),
            chemical("spacetime_crystal", "Spacetime Crystal", "Spacetime Crystal", "endgame", 29, 0.02D, -273, 0x4656FF, 0xFF68D2),
            chemical("antimatter_particle", "Antimatter Particle", "Antimatter Particle", "endgame", 29, 0.00D, -273, 0xFF68D2, 0xFFFFFF),
            chemical("singularity_shard", "Singularity Shard", "Singularity Shard", "endgame", 30, 9999.00D, -273, 0x08080D, 0xF5F5FF),
            chemical("void_essence", "Void Essence", "Void Essence", "endgame", 30, 0.00D, -273, 0x080411, 0x45B7FF),
            chemical("cosmic_shard", "Cosmic Shard", "Cosmic Shard", "endgame", 30, 0.00D, 9999, 0x18245E, 0xFFD36A),
            chemical("nihility_quintessence", "Nihility Quintessence", "Nihility Quintessence", "endgame", 30, 0.00D, -273, 0x020203, 0xFFFFFF)
    );

    private static ChemicalIntermediate chemical(String id, String enName, String zhName, String group, int stage,
                                                 double molecularWeight, int meltingPoint, int colorA, int colorB) {
        return new ChemicalIntermediate(id, enName, zhName, group, stage, molecularWeight, meltingPoint, colorA, colorB);
    }
}
