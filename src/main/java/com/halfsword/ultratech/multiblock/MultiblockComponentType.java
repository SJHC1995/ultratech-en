package com.halfsword.ultratech.multiblock;

public enum MultiblockComponentType {
    MACHINE_CASING("machine_casing", "Machine Casing", "Machine Casing"),
    REINFORCED_MACHINE_CASING("reinforced_machine_casing", "Reinforced Machine Casing", "Reinforced Machine Casing"),
    MACHINE_VENT("machine_vent", "Machine Vent", "Machine Vent"),
    GEARBOX_CASING("gearbox_casing", "Gearbox Casing", "Mechanical Gearbox"),
    MACHINE_CIRCUITRY("machine_circuitry", "Machine Circuitry", "Machine Circuitry"),
    FIREBOX_CASING("firebox_casing", "Firebox Casing", "Firebox Casing");

    private final String id;
    private final String enName;
    private final String zhName;

    MultiblockComponentType(String id, String enName, String zhName) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
    }

    public String id() {
        return id;
    }

    public String enName() {
        return enName;
    }

    public String zhName() {
        return zhName;
    }
}
