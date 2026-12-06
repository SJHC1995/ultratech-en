package com.halfsword.ultratech.content;

import java.util.List;

public record StructureFrameTier(
        String id,
        String enName,
        String zhName,
        CasingMaterial material,
        CasingFunction casingFunction,
        int durabilityBonus,
        int resistanceBonus,
        int weightBonus,
        int colorA,
        int colorB
) {
    public String itemName() {
        return id + "_structure_frame";
    }

    public int durability() {
        return casingFunction.durability(material) + durabilityBonus;
    }

    public int resistance() {
        return casingFunction.resistance(material) + resistanceBonus;
    }

    public int weight() {
        return casingFunction.weight(material) + weightBonus;
    }

    public static final List<StructureFrameTier> TIERS = List.of(
            tier("basic", "Basic", "Basic", "wood", CasingFunction.NORMAL, 80, 8, 6, 0x7A4A24, 0xC48A46),
            tier("heavy", "Heavy", "Heavy", "steel", CasingFunction.REINFORCED, 260, 28, 18, 0x68727D, 0xC7D0D8),
            tier("integrated", "Integrated", "Integrated", "aluminum", CasingFunction.SEALED, 360, 38, 10, 0xC8D5DE, 0x4AA3FF),
            tier("quantum", "Quantum", "Quantum", "quantum", CasingFunction.INSULATED, 680, 70, 14, 0x2ED7FF, 0xC264FF),
            tier("void", "Void", "Void", "shadow", CasingFunction.SELF_REPAIRING, 820, 90, 16, 0x171021, 0x8756FF),
            tier("spacetime", "Spacetime", "Spacetime", "spacetime", CasingFunction.THERMAL, 1100, 130, 18, 0x4656FF, 0xFF68D2),
            tier("cosmic", "Cosmic", "Cosmic", "cosmic", CasingFunction.RADIATION_SHIELDED, 1500, 175, 20, 0x18245E, 0xFFD36A),
            tier("nihility", "Nihility", "Nihility", "nihility", CasingFunction.SELF_REPAIRING, 2400, 260, 12, 0x020203, 0xFFFFFF)
    );

    private static StructureFrameTier tier(String id, String enName, String zhName, String materialId,
                                           CasingFunction casingFunction, int durabilityBonus, int resistanceBonus,
                                           int weightBonus, int colorA, int colorB) {
        return new StructureFrameTier(id, enName, zhName, CasingMaterial.byId(materialId), casingFunction,
                durabilityBonus, resistanceBonus, weightBonus, colorA, colorB);
    }
}
