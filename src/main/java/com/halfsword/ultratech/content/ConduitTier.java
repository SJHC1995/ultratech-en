package com.halfsword.ultratech.content;

import java.util.List;

public record ConduitTier(String id, String enName, String zhName, int stage, int multiplier, int color) {
    public static final List<ConduitTier> TIERS = List.of(
            tier("wooden", "Wooden", "Wooden", 1, 1, 0x8B6914),
            tier("copper", "Copper", "Copper", 4, 4, 0xCD7F32),
            tier("steel", "Steel", "Steel", 8, 16, 0xAAB4C0),
            tier("titanium", "Titanium", "Titanium", 16, 64, 0xC9D8E8),
            tier("tungsten", "Tungsten", "Tungsten", 22, 256, 0x60636A),
            tier("quantum", "Quantum", "Quantum", 26, 1024, 0x46D9FF),
            tier("cosmic", "Cosmic", "Cosmic", 29, 4096, 0xB879FF),
            tier("nihility", "Nihility", "Nihility", 30, 16384, 0x1C101F)
    );

    private static ConduitTier tier(String id, String enName, String zhName, int stage, int multiplier, int color) {
        return new ConduitTier(id, enName, zhName, stage, multiplier, color);
    }
}
