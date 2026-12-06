package com.halfsword.ultratech.superconducting;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import net.minecraft.resources.ResourceLocation;

public enum SuperconductingFactoryKind {
    ELECTROCHEMICAL_GRID_ARRAY("electrochemical_grid_array", "Electrochemical Grid Array", "Electrochemical Grid Array",
            MultiblockTier.ADVANCED, 10, 7, 5, 5, 0, 160, 8_000),
    PRECISION_SOLAR_ARRAY("precision_solar_array", "Precision Solar Array", "Precision Solar Array",
            MultiblockTier.ADVANCED, 13, 9, 7, 5, 0, 240, 100_000),
    SOLAR_THERMAL_POWER_FIELD("solar_thermal_power_field", "Solar Thermal Power Field", "Solar Thermal Power Field",
            MultiblockTier.ELITE, 16, 13, 11, 7, 0, 160, 1_600_000),
    NUCLEAR_SALT_POWER_COMPLEX("nuclear_salt_power_complex", "Nuclear Salt Power Complex", "Nuclear Salt Power Complex",
            MultiblockTier.ELITE, 19, 15, 13, 9, 0, 64, 16_000_000),
    CRYOGENIC_CORE("cryogenic_thermal_core", "Cryogenic Thermal Core", "Cryogenic Thermal Core",
            MultiblockTier.ULTIMATE, 22, 8, 8, 6, 2_000, 240, 0),
    SUPERCONDUCTOR_FABRICATION("superconductor_fabrication_zone", "Superconductor Fabrication Zone", "Superconductor Fabrication Zone",
            MultiblockTier.SINGULARITY, 25, 12, 8, 6, 8_000, 360, 0),
    MAGNETIC_FIELD_RING("magnetic_field_generation_ring", "Magnetic Field Generation Ring", "Magnetic Field Generation Ring",
            MultiblockTier.SINGULARITY, 25, 10, 10, 4, 18_000, 280, 0),
    MAGNETIC_CONFINEMENT("magnetic_confinement_vessel", "Magnetic Confinement Vessel", "Magnetic Confinement Vessel",
            MultiblockTier.SPACETIME, 27, 10, 8, 6, 30_000, 400, 0),
    MHD_GENERATOR("magnetohydrodynamic_generator_array", "Magnetohydrodynamic Generator Array", "Magnetohydrodynamic Generator Array",
            MultiblockTier.SPACETIME, 28, 12, 6, 5, 0, 320, 2_812);

    private final String id;
    private final String enName;
    private final String zhName;
    private final MultiblockTier tier;
    private final int researchStage;
    private final int width;
    private final int depth;
    private final int height;
    private final int fePerTick;
    private final int processTicks;
    private final int outputFePerTick;

    SuperconductingFactoryKind(String id, String enName, String zhName, MultiblockTier tier, int researchStage,
                               int width, int depth, int height, int fePerTick, int processTicks,
                               int outputFePerTick) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.tier = tier;
        this.researchStage = researchStage;
        this.width = width;
        this.depth = depth;
        this.height = height;
        this.fePerTick = fePerTick;
        this.processTicks = processTicks;
        this.outputFePerTick = outputFePerTick;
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

    public MultiblockTier tier() {
        return tier;
    }

    public int researchStage() {
        return researchStage;
    }

    public int width() {
        return width;
    }

    public int depth() {
        return depth;
    }

    public int height() {
        return height;
    }

    public int fePerTick() {
        return fePerTick;
    }

    public int processTicks() {
        return processTicks;
    }

    public int outputFePerTick() {
        return outputFePerTick;
    }

    public int outputEnergyPerCycle() {
        long total = (long) outputFePerTick * processTicks;
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    public boolean isEnergyGenerator() {
        return outputFePerTick > 0;
    }

    public ResourceLocation structureId() {
        return UltraTech.id("superconducting_factory/" + id);
    }

    public static SuperconductingFactoryKind byId(String id) {
        for (SuperconductingFactoryKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Unknown superconducting factory controller: " + id);
    }
}
