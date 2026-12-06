package com.halfsword.ultratech.scifi;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import net.minecraft.resources.ResourceLocation;

/**
 * Physical terminal-scale facilities. Dimensions describe their complete
 * construction envelope, not merely the set of controller-adjacent blocks.
 */
public enum SciFiMegastructureKind {
    QUANTUM_COMPRESSION_WORKSHOP("quantum_compression_workshop", "Quantum Compression Workshop", "Quantum Compression Workshop",
            MultiblockTier.SPACETIME, 28, 30, 30, 32, 500_000, 200, 600, 0, null),
    SPACETIME_RIFT_STABILIZER("spacetime_rift_stabilizer", "Spacetime Rift Stabilizer", "Spacetime Rift Stabilizer",
            MultiblockTier.SPACETIME, 29, 32, 32, 30, 800_000, 300, 800, 0, "megafacility.quantum_compression_workshop"),
    MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER("matter_reconstruction_tower", "Matter Deconstruction & Reconstruction Tower", "Matter Deconstruction & Reconstruction Tower",
            MultiblockTier.NIHILITY, 29, 30, 30, 36, 1_000_000, 400, 1_000, 0, "megafacility.spacetime_rift_stabilizer"),
    HYPERDIMENSIONAL_ENERGY_WELL("hyperdimensional_energy_well", "Hyperdimensional Energy Well", "Hyperdimensional Energy Well",
            MultiblockTier.NIHILITY, 30, 34, 34, 34, 1_200_000, 500, 1_200, 5_000_000, "megafacility.matter_reconstruction_tower"),
    STARGATE_ARRAY("stargate_array", "Stargate Array", "Stargate Array",
            MultiblockTier.NIHILITY, 30, 40, 40, 30, 1_000_000, 800, 1_600, 300_000, "megafacility.hyperdimensional_energy_well"),
    GRAVITY_WELL_ANCHOR("gravity_well_anchor", "Gravity Well Anchor", "Gravity Well Anchor",
            MultiblockTier.NIHILITY, 29, 32, 32, 34, 1_000_000, 300, 900, 0, "megafacility.stargate_array"),
    CASIMIR_INDUSTRIAL_ARRAY("casimir_industrial_array", "Casimir Industrial Array", "Casimir Industrial Array",
            MultiblockTier.NIHILITY, 29, 40, 40, 32, 400_000, 200, 1_000, 500_000, "megafacility.gravity_well_anchor"),
    TIME_CRYSTAL_STABILIZER("time_crystal_stabilizer", "Time Crystal Stabilizer", "Time Crystal Stabilizer",
            MultiblockTier.NIHILITY, 30, 34, 34, 36, 1_400_000, 400, 1_200, 0, "megafacility.casimir_industrial_array"),
    STRANGE_MATTER_CULTIVATION_RING("strange_matter_cultivation_ring", "Strange Matter Cultivation Ring", "Strange Matter Cultivation Ring",
            MultiblockTier.NIHILITY, 30, 36, 36, 32, 1_600_000, 600, 1_400, 0, "megafacility.time_crystal_stabilizer"),
    ARTIFICIAL_SINGULARITY_FABRICATOR("artificial_singularity_fabricator", "Artificial Singularity Fabricator", "Artificial Singularity Fabricator",
            MultiblockTier.NIHILITY, 30, 38, 38, 38, 2_000_000, 800, 1_800, 6_000_000, "megafacility.strange_matter_cultivation_ring"),
    VACUUM_DECAY_TRIGGER_ARRAY("vacuum_decay_trigger_array", "Vacuum Decay Trigger Array", "Vacuum Decay Trigger Array",
            MultiblockTier.NIHILITY, 30, 40, 40, 40, 2_400_000, 500, 2_000, 8_000_000, "megafacility.artificial_singularity_fabricator"),
    TOPOLOGICAL_DEFECT_MINE("topological_defect_mine", "Topological Defect Mine", "Topological Defect Mine",
            MultiblockTier.NIHILITY, 30, 42, 42, 34, 2_000_000, 600, 2_200, 0, "megafacility.vacuum_decay_trigger_array"),
    CAUSALITY_RESETTER("causality_resetter", "Causality Resetter", "Causality Resetter",
            MultiblockTier.NIHILITY, 30, 36, 36, 40, 1_800_000, 200, 1_500, 0, "megafacility.topological_defect_mine"),
    DIMENSIONAL_FOLDING_ENGINE("dimensional_folding_engine", "Dimensional Folding Engine", "Dimensional Folding Engine",
            MultiblockTier.NIHILITY, 30, 34, 34, 34, 1_600_000, 200, 1_400, 4_000_000, "megafacility.causality_resetter"),
    INFORMATION_MATERIALIZATION_REACTOR("information_materialization_reactor", "Information Materialization Reactor", "Information Materialization Reactor",
            MultiblockTier.NIHILITY, 30, 38, 38, 38, 1_200_000, 0, 1_600, 0, "megafacility.dimensional_folding_engine"),
    PARALLEL_UNIVERSE_BRIDGEHEAD("parallel_universe_bridgehead", "Parallel Universe Bridgehead", "Parallel Universe Bridgehead",
            MultiblockTier.NIHILITY, 30, 40, 40, 40, 2_200_000, 400, 1_800, 0, "megafacility.information_materialization_reactor"),
    SPACETIME_WEAVING_LOOM("spacetime_weaving_loom", "Spacetime Weaving Loom", "Spacetime Weaving Loom",
            MultiblockTier.NIHILITY, 30, 42, 42, 38, 2_600_000, 600, 2_000, 0, "megafacility.parallel_universe_bridgehead"),
    NEGATIVE_ENERGY_FACTORY("negative_energy_factory", "Negative Energy Factory", "Negative Energy Factory",
            MultiblockTier.NIHILITY, 30, 36, 36, 36, 2_000_000, 800, 2_200, 0, "megafacility.spacetime_weaving_loom");

    private final String id;
    private final String enName;
    private final String zhName;
    private final MultiblockTier tier;
    private final int researchStage;
    private final int width;
    private final int depth;
    private final int height;
    private final int fePerTick;
    private final int coolantPerTick;
    private final int processTicks;
    private final int outputFePerTick;
    private final String requiredKnowledge;

    SciFiMegastructureKind(String id, String enName, String zhName, MultiblockTier tier, int researchStage,
                           int width, int depth, int height, int fePerTick, int coolantPerTick,
                           int processTicks, int outputFePerTick, String requiredKnowledge) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.tier = tier;
        this.researchStage = researchStage;
        this.width = width;
        this.depth = depth;
        this.height = height;
        this.fePerTick = fePerTick;
        this.coolantPerTick = coolantPerTick;
        this.processTicks = processTicks;
        this.outputFePerTick = outputFePerTick;
        this.requiredKnowledge = requiredKnowledge;
    }

    public String id() { return id; }
    public String enName() { return enName; }
    public String zhName() { return zhName; }
    public MultiblockTier tier() { return tier; }
    public int researchStage() { return researchStage; }
    public int width() { return width; }
    public int depth() { return depth; }
    public int height() { return height; }
    public int fePerTick() { return fePerTick; }
    public int coolantPerTick() { return coolantPerTick; }
    public int processTicks() { return processTicks; }
    public int outputFePerTick() { return outputFePerTick; }
    public String requiredKnowledge() { return requiredKnowledge; }
    public String completionKnowledge() { return "megafacility." + id; }

    /** Vacuum-energy feed is a second process fluid alongside liquid-helium cooling. */
    public int processFluidPerTick() {
        return switch (this) {
            case DIMENSIONAL_FOLDING_ENGINE -> 200;
            case NEGATIVE_ENERGY_FACTORY -> 400;
            default -> 0;
        };
    }

    public int computePerTick() {
        return this == INFORMATION_MATERIALIZATION_REACTOR ? 500_000 : 0;
    }

    public int computePerSecond() {
        return computePerTick() * 20;
    }

    public boolean hasProcessFluidInput() {
        return processFluidPerTick() > 0;
    }

    public ResourceLocation structureId() {
        return UltraTech.id("scifi_megastructure/" + id);
    }

    public static SciFiMegastructureKind byId(String id) {
        for (SciFiMegastructureKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Unknown sci-fi megastructure controller: " + id);
    }
}
