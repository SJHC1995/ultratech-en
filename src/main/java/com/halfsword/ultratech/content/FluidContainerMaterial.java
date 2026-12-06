package com.halfsword.ultratech.content;

import java.util.List;

public record FluidContainerMaterial(String id, String enName, String zhName, int stage, int capacityMb, int pressureRating, int color) {
    public static final List<FluidContainerMaterial> MATERIALS = List.of(
            material("copper", "Copper", "Copper", 4, 8000, 2, 0xC87533),
            material("steel", "Steel", "Steel", 9, 16000, 5, 0x9AA0A8),
            material("titanium", "Titanium", "Titanium", 17, 32000, 8, 0x9DB6CF),
            material("tungsten", "Tungsten", "Tungsten", 20, 64000, 12, 0x596273),
            material("shadow", "Shadow", "Shadow", 25, 128000, 18, 0x2A173F),
            material("quantum", "Quantum", "Quantum", 28, 256000, 28, 0x2ED7FF),
            material("spacetime", "Spacetime", "Spacetime", 29, 512000, 40, 0x4656FF),
            material("cosmic", "Cosmic", "Cosmic", 30, 1024000, 60, 0xFFD36A)
    );

    private static FluidContainerMaterial material(String id, String enName, String zhName, int stage, int capacityMb, int pressureRating, int color) {
        return new FluidContainerMaterial(id, enName, zhName, stage, capacityMb, pressureRating, color);
    }

    public String itemName(IndustrialFluid fluid) {
        return id + "_" + fluid.id() + "_fluid_container";
    }

    public String emptyItemName() {
        return id + "_empty_fluid_container";
    }
}
