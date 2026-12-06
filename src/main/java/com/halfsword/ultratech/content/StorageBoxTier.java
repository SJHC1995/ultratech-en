package com.halfsword.ultratech.content;

import java.util.List;

public record StorageBoxTier(String id, String enName, String zhName, int stage, int pages, int color) {
    public static final int SLOTS_PER_PAGE = 54;
    public static final List<StorageBoxTier> TIERS = List.of(
            tier("basic", "Basic", "Basic", 2, 2, 0x8B6914),
            tier("advanced", "Advanced", "Advanced", 6, 4, 0xCD7F32),
            tier("elite", "Elite", "Elite", 12, 8, 0xAAB4C0),
            tier("ultimate", "Ultimate", "Ultimate", 18, 16, 0x78F7FF),
            tier("singularity", "Singularity", "Singularity", 24, 32, 0xFF78D8),
            tier("spacetime", "Spacetime", "Spacetime", 28, 48, 0x4656FF),
            tier("cosmic", "Cosmic", "Cosmic", 29, 64, 0xB879FF),
            tier("nihility", "Nihility", "Nihility", 30, 128, 0x1C101F)
    );

    private static StorageBoxTier tier(String id, String enName, String zhName, int stage, int pages, int color) {
        return new StorageBoxTier(id, enName, zhName, stage, pages, color);
    }

    public String blockName() {
        return id + "_storage_box";
    }

    public int totalSlots() {
        return pages * SLOTS_PER_PAGE;
    }
}
