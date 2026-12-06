package com.halfsword.ultratech.content;

public enum AlloyComponent {
    INGOT("ingot", "Ingot", "Ingot"),
    BLOCK("block", "Block", "Block"),
    PLATE("plate", "Plate", "Plate"),
    ROD("rod", "Rod", "Rod"),
    GEAR("gear", "Gear", "Gear"),
    SCREW("screw", "Screw", "Screw"),
    RING("ring", "Ring", "Ring"),
    CASING("casing", "Casing", "Casing"),
    CABLE("cable", "Cable", "Cable");

    private final String suffix;
    private final String enName;
    private final String zhName;

    AlloyComponent(String suffix, String enName, String zhName) {
        this.suffix = suffix;
        this.enName = enName;
        this.zhName = zhName;
    }

    public String suffix() { return suffix; }

    public String itemName(AlloyMaterial alloy) { return alloy.id() + "_" + suffix; }

    public String itemName(String materialId) { return materialId + "_" + suffix; }

    public String enName() { return enName; }

    public String zhName() { return zhName; }
}
