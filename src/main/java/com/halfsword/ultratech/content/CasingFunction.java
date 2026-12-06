package com.halfsword.ultratech.content;

public enum CasingFunction {
    NORMAL("casing", "Casing", "Casing", 1.00F, 0, 1.00F, 0xBFC7D5, "tooltip.ultratech.casing_feature.normal"),
    REINFORCED("reinforced_casing", "Reinforced Casing", "Reinforced Casing", 2.00F, 18, 1.18F, 0xFFB342, "tooltip.ultratech.casing_feature.reinforced"),
    SEALED("sealed_casing", "Sealed Casing", "Sealed Casing", 1.15F, 12, 1.08F, 0x4AA3FF, "tooltip.ultratech.casing_feature.sealed"),
    BLASTPROOF("blastproof_casing", "Blastproof Casing", "Blastproof Casing", 1.35F, 42, 1.25F, 0xFF5A42, "tooltip.ultratech.casing_feature.blastproof"),
    THERMAL("thermal_casing", "Thermal Casing", "Thermal Casing", 1.25F, 24, 1.12F, 0xFF7A25, "tooltip.ultratech.casing_feature.thermal"),
    INSULATED("insulated_casing", "Insulated Casing", "Insulated Casing", 1.10F, 20, 1.06F, 0xE8F45F, "tooltip.ultratech.casing_feature.insulated"),
    RADIATION_SHIELDED("radiation_shielded_casing", "Radiation-Shielded Casing", "Radiation-Shielded Casing", 1.40F, 55, 1.30F, 0x70FF55, "tooltip.ultratech.casing_feature.radiation_shielded"),
    SELF_REPAIRING("self_repairing_casing", "Self-Repairing Casing", "Self-Repairing Casing", 1.30F, 30, 1.14F, 0xB865FF, "tooltip.ultratech.casing_feature.self_repairing");

    private final String suffix;
    private final String enName;
    private final String zhName;
    private final float durabilityMultiplier;
    private final int resistanceBonus;
    private final float weightMultiplier;
    private final int markerColor;
    private final String featureKey;

    CasingFunction(String suffix, String enName, String zhName, float durabilityMultiplier, int resistanceBonus,
                   float weightMultiplier, int markerColor, String featureKey) {
        this.suffix = suffix;
        this.enName = enName;
        this.zhName = zhName;
        this.durabilityMultiplier = durabilityMultiplier;
        this.resistanceBonus = resistanceBonus;
        this.weightMultiplier = weightMultiplier;
        this.markerColor = markerColor;
        this.featureKey = featureKey;
    }

    public String suffix() {
        return suffix;
    }

    public String itemName(CasingMaterial material) {
        return material.id() + "_" + suffix;
    }

    public String enName() {
        return enName;
    }

    public String zhName() {
        return zhName;
    }

    public int durability(CasingMaterial material) {
        return Math.round(material.baseDurability() * durabilityMultiplier);
    }

    public int resistance(CasingMaterial material) {
        return material.baseResistance() + resistanceBonus;
    }

    public int weight(CasingMaterial material) {
        return Math.round(material.baseWeight() * weightMultiplier);
    }

    public int markerColor() {
        return markerColor;
    }

    public String featureKey() {
        return featureKey;
    }
}
