package com.halfsword.ultratech.content;

import java.util.List;

public record GearGroupTier(
        String id,
        String enName,
        String zhName,
        int stage,
        int durability,
        int maxRatioHundredths,
        int colorA,
        int colorB
) {
    public String itemName() {
        return id + "_gear_group";
    }

    public static final List<GearGroupTier> TIERS = List.of(
            tier("wooden", "Wooden", "Wooden", 1, 256, 125, 0x8B6914, 0xD2A35B),
            tier("wet", "Wet", "Wet", 2, 384, 175, 0x4682B4, 0x87CEEB),
            tier("bronze", "Bronze", "Bronze", 4, 768, 250, 0xB87333, 0xF0B35A),
            tier("steel", "Steel", "Steel", 4, 1024, 400, 0x6F7882, 0xC8D0D8),
            tier("titanium", "Titanium", "Titanium", 6, 2048, 400, 0x8FA2B5, 0xD7E7F4),
            tier("tungsten", "Tungsten", "Tungsten", 8, 4096, 400, 0x4B5260, 0xA6B0BC),
            tier("shadow", "Shadow", "Shadow", 25, 8192, 400, 0x1B1228, 0x7C52D6),
            tier("quantum", "Quantum", "Quantum", 28, 16384, 400, 0x2ED7FF, 0xC264FF),
            tier("nihility", "Nihility", "Nihility", 30, 32767, 400, 0x020203, 0xFFFFFF)
    );

    public static GearGroupTier byItemName(String itemName) {
        return TIERS.stream()
                .filter(tier -> tier.itemName().equals(itemName))
                .findFirst()
                .orElse(TIERS.get(0));
    }

    private static GearGroupTier tier(String id, String enName, String zhName, int stage, int durability,
                                      int maxRatioHundredths, int colorA, int colorB) {
        return new GearGroupTier(id, enName, zhName, stage, durability, maxRatioHundredths, colorA, colorB);
    }
}
