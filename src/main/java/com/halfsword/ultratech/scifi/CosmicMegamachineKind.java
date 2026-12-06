package com.halfsword.ultratech.scifi;

/**
 * Standalone 30-block-class cosmic industrial installations. These machines
 * deliberately have no prerequisite knowledge chain between one another.
 */
public enum CosmicMegamachineKind {
    QUANTUM_ENTANGLEMENT_NETWORK_CORE("quantum_entanglement_network_core",
            "Quantum Entanglement Network Core", "Quantum Entanglement Network Core", 29, 30, 30, 30, 200_000, 600),
    FASTER_THAN_LIGHT_PARTICLE_ACCELERATOR("faster_than_light_particle_accelerator",
            "Faster-Than-Light Particle Accelerator", "Faster-Than-Light Particle Accelerator", 30, 32, 32, 34, 1_000_000, 1_200),
    COSMIC_STRING_FORGE("cosmic_string_forge",
            "Cosmic String Forge", "Cosmic String Forge", 30, 32, 32, 32, 800_000, 800),
    BLACK_HOLE_FARM("black_hole_farm",
            "Black Hole Farm", "Black Hole Farm", 30, 34, 34, 34, 500_000, 1_200),
    DIMENSIONAL_ERODER("dimensional_eroder",
            "Dimensional Eroder", "Dimensional Eroder", 30, 30, 30, 30, 1_200_000, 900),
    TEMPORAL_TRANSLOCATOR("temporal_translocator",
            "Temporal Translocator", "Temporal Translocator", 30, 30, 30, 30, 1_000_000, 400);

    private final String id;
    private final String enName;
    private final String zhName;
    private final int stage;
    private final int width;
    private final int depth;
    private final int height;
    private final int fePerTick;
    private final int processTicks;

    CosmicMegamachineKind(String id, String enName, String zhName, int stage, int width, int depth,
                          int height, int fePerTick, int processTicks) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.stage = stage;
        this.width = width;
        this.depth = depth;
        this.height = height;
        this.fePerTick = fePerTick;
        this.processTicks = processTicks;
    }

    public String id() { return id; }
    public String enName() { return enName; }
    public String zhName() { return zhName; }
    public int stage() { return stage; }
    public int width() { return width; }
    public int depth() { return depth; }
    public int height() { return height; }
    public int fePerTick() { return fePerTick; }
    public int processTicks() { return processTicks; }
    public boolean hasIntervalSelection() { return this == TEMPORAL_TRANSLOCATOR; }
}
