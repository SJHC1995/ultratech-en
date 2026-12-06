package com.halfsword.ultratech.content;

import java.util.List;

public record AlloyMaterial(
        String id,
        String enName,
        String zhName,
        int stageMin,
        int stageMax,
        float hardness,
        int conductivity,
        int colorA,
        int colorB,
        List<String> ingredients
) {
    public String stageRange() {
        return stageMin == stageMax ? String.valueOf(stageMin) : stageMin + "-" + stageMax;
    }

    public static final List<AlloyMaterial> ALLOYS = List.of(
            alloy("bronze", "Bronze", "Bronze", 4, 8, 3.6F, 42, 0xB87333, 0xF0B35A, "minecraft:copper_ingot", "ultratech:tin_ingot"),
            alloy("brass", "Brass", "Brass", 4, 8, 3.4F, 37, 0xC9A13A, 0xF6D15A, "minecraft:copper_ingot", "ultratech:zinc_ingot"),
            alloy("steel", "Steel", "Steel", 4, 8, 5.0F, 12, 0x6F7882, 0xB6C1CA, "minecraft:iron_ingot", "ultratech:carbon_dust"),
            alloy("red_copper", "Red Copper", "Red Copper", 4, 8, 3.2F, 72, 0xB84A35, 0xF4A252, "minecraft:copper_ingot", "minecraft:gold_ingot"),
            alloy("white_copper", "White Copper", "White Copper", 4, 8, 3.8F, 24, 0xBCC5B6, 0xEAF0D4, "minecraft:copper_ingot", "ultratech:nickel_ingot"),
            alloy("electrum", "Electrum", "Electrum", 4, 8, 3.1F, 70, 0xD7C05B, 0xFFF0A0, "minecraft:gold_ingot", "ultratech:silver_ingot"),
            alloy("stainless_steel", "Stainless Steel", "Stainless Steel", 9, 16, 6.0F, 10, 0x88949A, 0xE4EEF2, "ultratech:steel_ingot", "ultratech:chromium_ingot", "ultratech:nickel_ingot"),
            alloy("tungsten_steel", "Tungsten Steel", "Tungsten Steel", 9, 16, 7.4F, 8, 0x4B5260, 0xA6B0BC, "ultratech:steel_ingot", "ultratech:tungsten_ingot", "ultratech:carbon_dust"),
            alloy("aluminum_bronze", "Aluminum Bronze", "Aluminum Bronze", 9, 16, 4.4F, 32, 0xC78B3A, 0xF6D77B, "ultratech:bronze_ingot", "ultratech:aluminum_ingot", "minecraft:copper_ingot"),
            alloy("beryllium_copper", "Beryllium Copper", "Beryllium Copper", 9, 16, 4.8F, 45, 0xB67943, 0xF2D18A, "ultratech:white_copper_ingot", "ultratech:beryllium_ingot", "minecraft:copper_ingot"),
            alloy("manganese_steel", "Manganese Steel", "Manganese Steel", 9, 16, 6.8F, 9, 0x5F6870, 0xC1C7CC, "ultratech:steel_ingot", "ultratech:manganese_ingot", "minecraft:iron_ingot"),
            alloy("invar", "Invar", "Invar", 9, 16, 5.2F, 15, 0x9AA096, 0xDCE2D8, "ultratech:steel_ingot", "ultratech:nickel_ingot"),
            alloy("titanium_alloy", "Titanium Alloy", "Titanium Alloy", 17, 24, 7.0F, 18, 0x8FA2B5, 0xD7E7F4, "ultratech:aluminum_bronze_ingot", "ultratech:titanium_ingot", "ultratech:vanadium_dust"),
            alloy("nickel_superalloy", "Nickel Superalloy", "Nickel Superalloy", 17, 24, 7.2F, 16, 0xA9A86D, 0xD9D6A2, "ultratech:stainless_steel_ingot", "ultratech:nickel_ingot", "ultratech:molybdenum_ingot"),
            alloy("cobalt_alloy", "Cobalt Alloy", "Cobalt Alloy", 17, 24, 7.1F, 14, 0x476AA8, 0x94B8F0, "ultratech:stainless_steel_ingot", "ultratech:cobalt_ingot", "ultratech:chromium_ingot"),
            alloy("zirconium_alloy", "Zirconium Alloy", "Zirconium Alloy", 17, 24, 6.5F, 12, 0xB5C0B8, 0xEFF7EF, "ultratech:bronze_ingot", "ultratech:zirconium_ingot", "ultratech:tin_ingot"),
            alloy("hastelloy", "Hastelloy", "Hastelloy", 17, 24, 7.6F, 13, 0x8B9288, 0xCAD2C7, "ultratech:nickel_superalloy_ingot", "ultratech:molybdenum_ingot", "ultratech:chromium_ingot"),
            alloy("inconel", "Inconel", "Inconel", 17, 24, 7.4F, 14, 0xB0A36B, 0xF0D88E, "ultratech:stainless_steel_ingot", "ultratech:nickel_ingot", "minecraft:iron_ingot"),
            alloy("niobium_titanium", "Niobium-Titanium Alloy", "Niobium-Titanium Alloy", 25, 28, 8.0F, 20, 0x7F9DBB, 0xC9E1F3, "ultratech:titanium_alloy_ingot", "ultratech:niobium_ingot"),
            alloy("tantalum_alloy", "Tantalum Alloy", "Tantalum Alloy", 25, 28, 8.6F, 12, 0x5B5965, 0xB2AFC0, "ultratech:tungsten_steel_ingot", "ultratech:tantalum_ingot"),
            alloy("rhenium_alloy", "Rhenium Alloy", "Rhenium Alloy", 25, 28, 8.4F, 16, 0x858EA0, 0xE0E6F4, "ultratech:nickel_superalloy_ingot", "ultratech:rhenium_ingot"),
            alloy("tungsten_rhenium", "Tungsten-Rhenium Alloy", "Tungsten-Rhenium Alloy", 25, 28, 9.0F, 14, 0x555E70, 0xBAC5D8, "ultratech:tungsten_steel_ingot", "ultratech:rhenium_alloy_ingot"),
            alloy("molybdenum_rhenium", "Molybdenum-Rhenium Alloy", "Molybdenum-Rhenium Alloy", 25, 28, 8.8F, 15, 0x737F91, 0xD0D8E8, "ultratech:rhenium_alloy_ingot", "ultratech:molybdenum_ingot"),
            alloy("shadow_alloy", "Shadow Alloy", "Shadow Alloy", 29, 30, 10.0F, 4, 0x1B1228, 0x7C52D6, "ultratech:shadow_ingot", "ultratech:void_crystal"),
            alloy("quantum_alloy", "Quantum Alloy", "Quantum Alloy", 29, 30, 11.0F, 90, 0x2ED7FF, 0xC264FF, "ultratech:quantum_shard", "ultratech:shadow_alloy_ingot"),
            alloy("spacetime_alloy", "Spacetime Alloy", "Spacetime Alloy", 29, 30, 11.5F, 55, 0x4656FF, 0xFF68D2, "ultratech:spacetime_crystal", "ultratech:antimatter"),
            alloy("singularity_alloy", "Singularity Alloy", "Singularity Alloy", 29, 30, 12.0F, 35, 0x08080D, 0xF5F5FF, "ultratech:singularity_shard", "ultratech:spacetime_alloy_ingot"),
            alloy("void_alloy", "Void Alloy", "Void Alloy", 29, 30, 12.5F, 20, 0x080411, 0x45B7FF, "ultratech:void_crystal", "ultratech:singularity_alloy_ingot"),
            alloy("cosmic_alloy", "Cosmic Alloy", "Cosmic Alloy", 29, 30, 13.5F, 65, 0x18245E, 0xFFD36A, "ultratech:void_alloy_ingot", "ultratech:cosmic_shard"),
            alloy("nihility_alloy", "Nihility Alloy", "Nihility Alloy", 29, 30, 15.0F, 0, 0x020203, 0xFFFFFF, "ultratech:cosmic_alloy_ingot", "ultratech:nihility_essence")
    );

    private static AlloyMaterial alloy(String id, String enName, String zhName, int stageMin, int stageMax,
                                       float hardness, int conductivity, int colorA, int colorB, String... ingredients) {
        return new AlloyMaterial(id, enName, zhName, stageMin, stageMax, hardness, conductivity, colorA, colorB, List.of(ingredients));
    }
}
