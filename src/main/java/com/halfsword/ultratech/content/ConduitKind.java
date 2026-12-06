package com.halfsword.ultratech.content;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public enum ConduitKind {
    ITEM("item", "Item Conduit", "Item Conduit", 1, "i/s", 0xD2B48C,
            "wooden", "copper", "steel", "titanium", "quantum", "nihility"),
    STRAIN("strain", "SU Power Conduit", "SU Power Conduit", 128, "SU/t", 0xB87333,
            "wooden", "copper", "steel", "tungsten", "quantum", "nihility"),
    ELECTRIC("electric", "Electric Conduit", "Electric Conduit", 128, "FE/t", 0xFFDD55,
            "copper", "steel", "titanium", "quantum"),
    THERMAL("thermal", "Thermal Conduit", "Thermal Conduit", 64, "HU/t", 0xFF6A25,
            "copper", "steel", "tungsten", "cosmic"),
    ADVANCED_ENERGY("advanced_energy", "Advanced Energy Conduit", "Advanced Energy Conduit", 512, "FE/t", 0x78F7FF,
            "tungsten", "quantum", "cosmic", "nihility"),
    FLUID("fluid", "Fluid Conduit", "Fluid Conduit", 100, "mB/t", 0x46A8FF,
            "wooden", "copper", "steel", "titanium", "tungsten", "quantum", "cosmic", "nihility"),
    GAS("gas", "Gas Conduit", "Gas Conduit", 80, "mB/t", 0xB8FFFF,
            "steel", "titanium", "tungsten", "cosmic"),
    REDSTONE("redstone", "Signal Conduit", "Signal Conduit", 15, "signal", 0xFF3030,
            "copper", "steel", "quantum");

    public static final List<ConduitKind> KINDS = List.of(values());

    private final String id;
    private final String enName;
    private final String zhName;
    private final int baseRate;
    private final String unit;
    private final int color;
    private final Set<String> allowedTierIds;

    ConduitKind(String id, String enName, String zhName, int baseRate, String unit, int color, String... allowedTierIds) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.baseRate = baseRate;
        this.unit = unit;
        this.color = color;
        this.allowedTierIds = Arrays.stream(allowedTierIds).collect(Collectors.toUnmodifiableSet());
    }

    public String id() { return id; }
    public String enName() { return enName; }
    public String zhName() { return zhName; }
    public int baseRate() { return baseRate; }
    public String unit() { return unit; }
    public int color() { return color; }

    public boolean isAvailableFor(ConduitTier tier) {
        return allowedTierIds.contains(tier.id());
    }

    public String itemName(ConduitTier tier) {
        return tier.id() + "_" + id + "_conduit";
    }

    public int rate(ConduitTier tier) {
        return baseRate * tier.multiplier();
    }

    public int strainMilliRate(ConduitTier tier) {
        return rate(tier) * 1000;
    }
}
