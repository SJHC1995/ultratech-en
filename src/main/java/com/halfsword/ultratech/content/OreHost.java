package com.halfsword.ultratech.content;

import net.minecraft.world.level.material.MapColor;

public enum OreHost {
    OVERWORLD_STONE("overworld_stone", "", "_ore", "Stone", "Stone", MapColor.STONE, 1.0F),
    DEEPSLATE("deepslate", "deepslate_", "_ore", "Deepslate", "Deepslate", MapColor.DEEPSLATE, 1.5F),
    END_STONE("end_stone", "end_stone_", "_ore", "End Stone", "End Stone", MapColor.SAND, 1.2F),
    NETHERRACK("netherrack", "netherrack_", "_ore", "Netherrack", "Netherrack", MapColor.NETHER, 0.9F);

    private final String id;
    private final String prefix;
    private final String suffix;
    private final String enMaterial;
    private final String zhMaterial;
    private final MapColor mapColor;
    private final float hardnessMultiplier;

    OreHost(String id, String prefix, String suffix, String enMaterial, String zhMaterial, MapColor mapColor, float hardnessMultiplier) {
        this.id = id;
        this.prefix = prefix;
        this.suffix = suffix;
        this.enMaterial = enMaterial;
        this.zhMaterial = zhMaterial;
        this.mapColor = mapColor;
        this.hardnessMultiplier = hardnessMultiplier;
    }

    public String id() {
        return id;
    }

    public String blockName(NativeMetal metal) {
        return prefix + metal.id() + suffix;
    }

    public String enMaterial() {
        return enMaterial;
    }

    public String zhMaterial() {
        return zhMaterial;
    }

    public MapColor mapColor() {
        return mapColor;
    }

    public float hardnessMultiplier() {
        return hardnessMultiplier;
    }
}
