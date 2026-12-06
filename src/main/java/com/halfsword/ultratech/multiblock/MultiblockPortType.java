package com.halfsword.ultratech.multiblock;

public enum MultiblockPortType {
    ITEM_INPUT("item_input"),
    ITEM_OUTPUT("item_output"),
    ENERGY_INPUT("energy_input"),
    ENERGY_OUTPUT("energy_output"),
    FLUID_INPUT("fluid_input"),
    FLUID_OUTPUT("fluid_output");

    private final String id;

    MultiblockPortType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "block.ultratech." + id + "_hatch";
    }

    public boolean isInput() {
        return this == ITEM_INPUT || this == ENERGY_INPUT || this == FLUID_INPUT;
    }

    public boolean isOutput() {
        return !isInput();
    }

    public boolean supportsItems() {
        return this == ITEM_INPUT || this == ITEM_OUTPUT;
    }

    public boolean supportsEnergy() {
        return this == ENERGY_INPUT || this == ENERGY_OUTPUT;
    }

    public boolean supportsFluids() {
        return this == FLUID_INPUT || this == FLUID_OUTPUT;
    }
}
