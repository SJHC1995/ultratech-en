package com.halfsword.ultratech.content;

import java.util.List;

public record FluidPipeMaterial(String id, String enName, String zhName, int stage, int transferRate, int pressureRating, int color) {
    public static final List<FluidPipeMaterial> MATERIALS = List.of(
            material("copper", "Copper", "Copper", 4, 4000, 2, 0xC87533),
            material("steel", "Steel", "Steel", 9, 8000, 5, 0x9AA0A8),
            material("titanium", "Titanium", "Titanium", 17, 16000, 8, 0x9DB6CF),
            material("tungsten", "Tungsten", "Tungsten", 20, 32000, 12, 0x596273),
            material("shadow", "Shadow", "Shadow", 25, 64000, 18, 0x2A173F),
            material("quantum", "Quantum", "Quantum", 28, 128000, 28, 0x2ED7FF),
            material("spacetime", "Spacetime", "Spacetime", 29, 256000, 40, 0x4656FF),
            material("cosmic", "Cosmic", "Cosmic", 30, 512000, 60, 0xFFD36A)
    );

    private static FluidPipeMaterial material(String id, String enName, String zhName, int stage, int transferRate, int pressureRating, int color) {
        return new FluidPipeMaterial(id, enName, zhName, stage, transferRate, pressureRating, color);
    }

    public String itemName() {
        return id + "_fluid_pipe";
    }
}
