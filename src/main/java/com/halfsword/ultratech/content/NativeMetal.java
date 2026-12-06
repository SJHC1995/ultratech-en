package com.halfsword.ultratech.content;

import java.util.List;

public record NativeMetal(
        String id,
        String enName,
        String zhName,
        int color,
        MiningTier miningTier,
        float hardness,
        int overworldCount,
        int netherCount,
        int endCount,
        int veinSize,
        int minY,
        int maxY
) {
    public static final List<NativeMetal> METALS = List.of(
            new NativeMetal("copper", "Copper", "Copper", 0xD27A45, MiningTier.STONE, 3.0F, 12, 6, 4, 10, -16, 112),
            new NativeMetal("tin", "Tin", "Tin", 0xD8E2E3, MiningTier.STONE, 3.0F, 9, 4, 3, 8, -32, 80),
            new NativeMetal("iron", "Iron", "Iron", 0xD8C7B0, MiningTier.STONE, 3.0F, 12, 5, 3, 9, -48, 80),
            new NativeMetal("gold", "Gold", "Gold", 0xF4D34F, MiningTier.IRON, 3.2F, 4, 8, 5, 7, -64, 32),
            new NativeMetal("lead", "Lead", "Lead", 0x5B627A, MiningTier.STONE, 3.4F, 7, 4, 3, 8, -48, 48),
            new NativeMetal("uranium", "Uranium", "Uranium", 0x6DCE57, MiningTier.IRON, 4.2F, 3, 2, 3, 5, -64, 24),
            new NativeMetal("plutonium", "Plutonium", "Plutonium", 0x74F27C, MiningTier.DIAMOND, 5.0F, 1, 1, 2, 4, -64, 0),
            new NativeMetal("titanium", "Titanium", "Titanium", 0xBFC8D2, MiningTier.IRON, 4.4F, 4, 3, 3, 6, -48, 48),
            new NativeMetal("tungsten", "Tungsten", "Tungsten", 0x4E5664, MiningTier.DIAMOND, 5.8F, 2, 2, 3, 5, -64, 16),
            new NativeMetal("niobium", "Niobium", "Niobium", 0x7DA5C8, MiningTier.DIAMOND, 5.0F, 2, 1, 3, 5, -48, 24),
            new NativeMetal("beryllium", "Beryllium", "Beryllium", 0x9FD56A, MiningTier.IRON, 4.0F, 3, 2, 3, 5, -16, 64),
            new NativeMetal("nickel", "Nickel", "Nickel", 0xCBD084, MiningTier.STONE, 3.4F, 7, 4, 3, 8, -32, 80),
            new NativeMetal("chromium", "Chromium", "Chromium", 0xB4C1CC, MiningTier.IRON, 4.4F, 5, 3, 3, 6, -48, 48),
            new NativeMetal("silicon", "Silicon", "Silicon", 0x8B7E74, MiningTier.STONE, 3.0F, 8, 4, 4, 8, 0, 96),
            new NativeMetal("aluminum", "Aluminum", "Aluminum", 0xD3DDE5, MiningTier.STONE, 3.0F, 8, 4, 3, 8, -16, 96),
            new NativeMetal("gallium", "Gallium", "Gallium", 0xB9C7D2, MiningTier.STONE, 2.8F, 4, 2, 3, 6, -16, 80),
            new NativeMetal("silver", "Silver", "Silver", 0xDCE8F2, MiningTier.STONE, 3.2F, 5, 3, 4, 7, -48, 48),
            new NativeMetal("zirconium", "Zirconium", "Zirconium", 0xC9D2C8, MiningTier.IRON, 4.5F, 3, 2, 4, 5, -32, 48),
            new NativeMetal("vanadium", "Vanadium", "Vanadium", 0x8EA0A8, MiningTier.IRON, 4.2F, 4, 3, 3, 6, -48, 48),
            new NativeMetal("molybdenum", "Molybdenum", "Molybdenum", 0x7C8A96, MiningTier.IRON, 4.8F, 3, 2, 3, 5, -64, 24),
            new NativeMetal("rhenium", "Rhenium", "Rhenium", 0x9AA3B2, MiningTier.DIAMOND, 5.6F, 1, 1, 3, 4, -64, 8)
    );

    public boolean usesVanillaIngot() {
        return id.equals("copper") || id.equals("iron") || id.equals("gold");
    }

    public enum MiningTier {
        STONE("stone", "tooltip.ultratech.mining_level.stone"),
        IRON("iron", "tooltip.ultratech.mining_level.iron"),
        DIAMOND("diamond", "tooltip.ultratech.mining_level.diamond");

        private final String id;
        private final String translationKey;

        MiningTier(String id, String translationKey) {
            this.id = id;
            this.translationKey = translationKey;
        }

        public String id() {
            return id;
        }

        public String translationKey() {
            return translationKey;
        }
    }
}
