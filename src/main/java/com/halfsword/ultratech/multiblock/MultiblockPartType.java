package com.halfsword.ultratech.multiblock;

public enum MultiblockPartType {
    MECHANICAL_FRAME("mechanical_frame", "Mechanical Frame", "Mechanical Frame"),
    MACHINE_CIRCUIT_BOARD("machine_circuit_board", "Machine Circuit Board", "Machine Circuitry"),
    MECHANICAL_GEAR("mechanical_gear", "Mechanical Gear", "Mechanical Gear"),
    THERMAL_DISSIPATION_COMPONENT("thermal_dissipation_component", "Thermal Dissipation Component", "Thermal Dissipation Component"),
    FIREBOX_COMPONENT("firebox_component", "Firebox Component", "Firebox Component");

    private final String id;
    private final String enName;
    private final String zhName;

    MultiblockPartType(String id, String enName, String zhName) {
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
