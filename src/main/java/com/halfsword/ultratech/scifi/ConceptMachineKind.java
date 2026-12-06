package com.halfsword.ultratech.scifi;

/**
 * Compact late-game machines that work independently of the large sci-fi
 * facilities. The dimensions are the local casing envelope, with the
 * controller occupying its front-bottom corner.
 */
public enum ConceptMachineKind {
    PASCAL_ENGINE("pascal_engine", "Pascal Engine", "Pascal Engine", 28, 1, 0, 0, 0),
    BOSON_CONDENSER("boson_condenser", "Boson Condenser", "Boson Condenser", 29, 1, 600, 50_000, 200),
    ENTROPY_REDUCER("entropy_reducer", "Entropy Reducer", "Entropy Reducer", 29, 2, 400, 300_000, 50),
    AXION_CONVERTER("axion_converter", "Axion Converter", "Axion Converter", 30, 1, 0, 100_000, 0),
    LAMINAR_SPACETIME_COMPRESSOR("laminar_spacetime_compressor", "Laminar Spacetime Compressor", "Laminar Spacetime Compressor", 29, 2, 600, 200_000, 20),
    DELAYED_CHOICE_SELECTOR("delayed_choice_selector", "Delayed Choice Selector", "Delayed Choice Selector", 30, 1, 240, 500_000, 0),
    FOUR_DIMENSIONAL_CUTTER("four_dimensional_cutter", "Four-Dimensional Cutting Table", "Four-Dimensional Cutting Table", 30, 2, 300, 400_000, 0),
    SHADOW_MATTER_SYNTHESIZER("shadow_matter_synthesizer", "Shadow Matter Synthesizer", "Shadow Matter Synthesizer", 30, 1, 400, 600_000, 0),
    FERMION_RECOMBINER("fermion_recombiner", "Fermion Recombiner", "Fermion Recombiner", 30, 1, 300, 500_000, 0),
    OBSERVER_CORE("observer_core", "Observer Core", "Observer Core", 30, 2, 0, 0, 0),
    COSMIC_BENCHMARK_RESETTER("cosmic_benchmark_resetter", "Cosmic Benchmark Resetter", "Cosmic Benchmark Resetter", 30, 4, 400, 1_000_000, 0);

    private final String id;
    private final String enName;
    private final String zhName;
    private final int stage;
    private final int size;
    private final int processTicks;
    private final int fePerTick;
    private final int coolantPerTick;

    ConceptMachineKind(String id, String enName, String zhName, int stage, int size,
                       int processTicks, int fePerTick, int coolantPerTick) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.stage = stage;
        this.size = size;
        this.processTicks = processTicks;
        this.fePerTick = fePerTick;
        this.coolantPerTick = coolantPerTick;
    }

    public String id() { return id; }
    public String enName() { return enName; }
    public String zhName() { return zhName; }
    public int stage() { return stage; }
    public int size() { return size; }
    public int processTicks() { return processTicks; }
    public int fePerTick() { return fePerTick; }
    public int coolantPerTick() { return coolantPerTick; }
    public boolean needsStructure() { return size > 1; }
    public boolean hasSelection() {
        return this == DELAYED_CHOICE_SELECTOR || this == COSMIC_BENCHMARK_RESETTER;
    }

    public static ConceptMachineKind byId(String id) {
        for (ConceptMachineKind kind : values()) {
            if (kind.id.equals(id)) return kind;
        }
        throw new IllegalArgumentException("Unknown concept machine: " + id);
    }
}
