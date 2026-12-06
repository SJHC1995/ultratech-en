package com.halfsword.ultratech.multiblock;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MultiblockRegistry {
    public static final MultiblockDefinition BLAST_FURNACE = createBlastFurnace();
    public static final MultiblockDefinition PINE_RESIN_DISTILLERY = createPineResinDistillery();
    public static final MultiblockDefinition EUCALYPTUS_OIL_DISTILLERY = createEucalyptusOilDistillery();
    public static final MultiblockDefinition EUCOMMIA_EXTRACTION = createEucommiaExtraction();
    public static final MultiblockDefinition LACQUER_REFINERY = createLacquerRefinery();
    public static final MultiblockDefinition TANNIN_EXTRACTION = createTanninExtraction();
    public static final MultiblockDefinition CRYOGENIC_THERMAL_CORE = createCryogenicThermalCore();
    public static final MultiblockDefinition SUPERCONDUCTOR_FABRICATION_ZONE = createSuperconductorFabricationZone();
    public static final MultiblockDefinition MAGNETIC_FIELD_GENERATION_RING = createMagneticFieldGenerationRing();
    public static final MultiblockDefinition MAGNETIC_CONFINEMENT_VESSEL = createMagneticConfinementVessel();
    public static final MultiblockDefinition MHD_GENERATOR_ARRAY = createMhdGeneratorArray();
    public static final MultiblockDefinition ELECTROCHEMICAL_GRID_ARRAY = createElectrochemicalGridArray();
    public static final MultiblockDefinition PRECISION_SOLAR_ARRAY = createPrecisionSolarArray();
    public static final MultiblockDefinition SOLAR_THERMAL_POWER_FIELD = createSolarThermalPowerField();
    public static final MultiblockDefinition NUCLEAR_SALT_POWER_COMPLEX = createNuclearSaltPowerComplex();
    private static final Map<SciFiMegastructureKind, MultiblockDefinition> SCIFI_MEGASTRUCTURES =
            createSciFiMegastructures();

    private MultiblockRegistry() {
    }

    private static MultiblockDefinition createBlastFurnace() {
        List<MultiblockPatternEntry> entries = new ArrayList<>();
        for (int y = 0; y < 3; y++) {
            for (int z = -2; z <= 0; z++) {
                for (int x = -1; x <= 1; x++) {
                    BlockPos local = new BlockPos(x, y, z);
                    entries.add(new MultiblockPatternEntry(local, requirementAt(x, y, z)));
                }
            }
        }
        return new MultiblockDefinition(UltraTech.id("multiblock_blast_furnace"), List.copyOf(entries));
    }

    private static MultiblockRequirement requirementAt(int x, int y, int z) {
        MultiblockTier tier = MultiblockTier.REINFORCED;
        if (x == 0 && y == 0 && z == 0) {
            return MultiblockRequirement.controller();
        }
        if (x == 0 && y == 1 && z == -1) {
            return MultiblockRequirement.air();
        }
        if (x == -1 && y == 0 && z == 0) {
            return MultiblockRequirement.port(tier, MultiblockPortType.ITEM_INPUT);
        }
        if (x == 1 && y == 0 && z == 0) {
            return MultiblockRequirement.port(tier, MultiblockPortType.ITEM_OUTPUT);
        }
        if (x == 0 && y == 0 && z == -2) {
            return MultiblockRequirement.port(tier, MultiblockPortType.ENERGY_INPUT);
        }
        if (x == 0 && y == 1 && z == -2) {
            return MultiblockRequirement.port(tier, MultiblockPortType.FLUID_INPUT);
        }
        if (x == 0 && y == 2 && z == -2) {
            return MultiblockRequirement.port(tier, MultiblockPortType.FLUID_OUTPUT);
        }
        return MultiblockRequirement.casing(tier);
    }

    public static MultiblockDefinition plantDefinition(PlantMultiblockKind kind) {
        return switch (kind) {
            case PINE_RESIN_DISTILLERY -> PINE_RESIN_DISTILLERY;
            case EUCALYPTUS_OIL_DISTILLERY -> EUCALYPTUS_OIL_DISTILLERY;
            case EUCOMMIA_EXTRACTION -> EUCOMMIA_EXTRACTION;
            case LACQUER_REFINERY -> LACQUER_REFINERY;
            case TANNIN_EXTRACTION -> TANNIN_EXTRACTION;
        };
    }

    public static MultiblockDefinition superconductingDefinition(SuperconductingFactoryKind kind) {
        return switch (kind) {
            case ELECTROCHEMICAL_GRID_ARRAY -> ELECTROCHEMICAL_GRID_ARRAY;
            case PRECISION_SOLAR_ARRAY -> PRECISION_SOLAR_ARRAY;
            case SOLAR_THERMAL_POWER_FIELD -> SOLAR_THERMAL_POWER_FIELD;
            case NUCLEAR_SALT_POWER_COMPLEX -> NUCLEAR_SALT_POWER_COMPLEX;
            case CRYOGENIC_CORE -> CRYOGENIC_THERMAL_CORE;
            case SUPERCONDUCTOR_FABRICATION -> SUPERCONDUCTOR_FABRICATION_ZONE;
            case MAGNETIC_FIELD_RING -> MAGNETIC_FIELD_GENERATION_RING;
            case MAGNETIC_CONFINEMENT -> MAGNETIC_CONFINEMENT_VESSEL;
            case MHD_GENERATOR -> MHD_GENERATOR_ARRAY;
        };
    }

    public static MultiblockDefinition scifiMegastructureDefinition(SciFiMegastructureKind kind) {
        return SCIFI_MEGASTRUCTURES.get(kind);
    }

    private static Map<SciFiMegastructureKind, MultiblockDefinition> createSciFiMegastructures() {
        Map<SciFiMegastructureKind, MultiblockDefinition> definitions = new EnumMap<>(SciFiMegastructureKind.class);
        for (SciFiMegastructureKind kind : SciFiMegastructureKind.values()) {
            definitions.put(kind, createSciFiMegastructure(kind));
        }
        return Map.copyOf(definitions);
    }

    /**
     * The definition intentionally validates the pressure frame, the central
     * process cage and every service hatch instead of filling a 30+ cube.
     * This keeps the interior accessible while still enforcing the full
     * facility footprint declared by the kind dimensions.
     */
    private static MultiblockDefinition createSciFiMegastructure(SciFiMegastructureKind kind) {
        int minX = -(kind.width() / 2 - 1);
        int maxX = minX + kind.width() - 1;
        int maxZ = kind.depth() - 1;
        int maxY = kind.height() - 1;
        Map<BlockPos, MultiblockRequirement> pattern = new LinkedHashMap<>();

        for (int y = 0; y <= maxY; y++) {
            put(pattern, new BlockPos(minX, y, 0), MultiblockRequirement.casing(kind.tier()));
            put(pattern, new BlockPos(maxX, y, 0), MultiblockRequirement.casing(kind.tier()));
            put(pattern, new BlockPos(minX, y, maxZ), MultiblockRequirement.casing(kind.tier()));
            put(pattern, new BlockPos(maxX, y, maxZ), MultiblockRequirement.casing(kind.tier()));
        }
        for (int y = 0; y <= maxY; y += 5) {
            perimeterRing(pattern, minX, maxX, maxZ, y, kind.tier());
        }
        perimeterRing(pattern, minX, maxX, maxZ, maxY, kind.tier());

        int coreRadius = switch (kind) {
            case QUANTUM_COMPRESSION_WORKSHOP -> 6;
            case SPACETIME_RIFT_STABILIZER -> 8;
            case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> 6;
            case HYPERDIMENSIONAL_ENERGY_WELL -> 8;
            case STARGATE_ARRAY -> 10;
            case GRAVITY_WELL_ANCHOR -> 8;
            case CASIMIR_INDUSTRIAL_ARRAY -> 12;
            case TIME_CRYSTAL_STABILIZER -> 8;
            case STRANGE_MATTER_CULTIVATION_RING -> 12;
            case ARTIFICIAL_SINGULARITY_FABRICATOR -> 10;
            case VACUUM_DECAY_TRIGGER_ARRAY -> 12;
            case TOPOLOGICAL_DEFECT_MINE -> 14;
            case CAUSALITY_RESETTER -> 10;
            case DIMENSIONAL_FOLDING_ENGINE -> 8;
            case INFORMATION_MATERIALIZATION_REACTOR -> 12;
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> 12;
            case SPACETIME_WEAVING_LOOM -> 14;
            case NEGATIVE_ENERGY_FACTORY -> 10;
        };
        int centerZ = maxZ / 2;
        int coreTop = Math.min(maxY - 5, switch (kind) {
            case QUANTUM_COMPRESSION_WORKSHOP -> 20;
            case SPACETIME_RIFT_STABILIZER -> 22;
            case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> 26;
            case HYPERDIMENSIONAL_ENERGY_WELL -> 22;
            case STARGATE_ARRAY -> 20;
            case GRAVITY_WELL_ANCHOR -> 24;
            case CASIMIR_INDUSTRIAL_ARRAY -> 20;
            case TIME_CRYSTAL_STABILIZER -> 26;
            case STRANGE_MATTER_CULTIVATION_RING -> 22;
            case ARTIFICIAL_SINGULARITY_FABRICATOR -> 28;
            case VACUUM_DECAY_TRIGGER_ARRAY -> 28;
            case TOPOLOGICAL_DEFECT_MINE -> 20;
            case CAUSALITY_RESETTER -> 28;
            case DIMENSIONAL_FOLDING_ENGINE -> 22;
            case INFORMATION_MATERIALIZATION_REACTOR -> 28;
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> 30;
            case SPACETIME_WEAVING_LOOM -> 26;
            case NEGATIVE_ENERGY_FACTORY -> 26;
        });
        for (int y = 4; y <= coreTop; y += 4) {
            innerRing(pattern, coreRadius, centerZ, y, kind.tier());
        }
        for (int y = 4; y <= coreTop; y++) {
            put(pattern, new BlockPos(-coreRadius, y, centerZ - coreRadius), MultiblockRequirement.casing(kind.tier()));
            put(pattern, new BlockPos(coreRadius, y, centerZ - coreRadius), MultiblockRequirement.casing(kind.tier()));
            put(pattern, new BlockPos(-coreRadius, y, centerZ + coreRadius), MultiblockRequirement.casing(kind.tier()));
            put(pattern, new BlockPos(coreRadius, y, centerZ + coreRadius), MultiblockRequirement.casing(kind.tier()));
        }

        // A permanent 3x3 entrance connects the front control deck to the
        // hollow interior; players can walk through the built facility.
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 3; y++) {
                put(pattern, new BlockPos(x, y, 0), MultiblockRequirement.air());
            }
        }
        put(pattern, BlockPos.ZERO, MultiblockRequirement.controller());

        int[] inputPositions = {-12, -8, -4, 4, 8, 12};
        for (int x : inputPositions) {
            if (x >= minX && x <= maxX) put(pattern, new BlockPos(x, 0, 0),
                    MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_INPUT));
        }
        int[] outputPositions = {-11, -7, 7, 11};
        for (int x : outputPositions) {
            if (x >= minX && x <= maxX) put(pattern, new BlockPos(x, 0, maxZ),
                    MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_OUTPUT));
        }
        put(pattern, new BlockPos(minX, 0, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_INPUT));
        put(pattern, new BlockPos(maxX, 0, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        if (kind.outputFePerTick() > 0) {
            put(pattern, new BlockPos(maxX, 0, maxZ), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_OUTPUT));
        }
        if (kind == SciFiMegastructureKind.CASIMIR_INDUSTRIAL_ARRAY
                || kind == SciFiMegastructureKind.NEGATIVE_ENERGY_FACTORY) {
            put(pattern, new BlockPos(minX, 0, maxZ), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_OUTPUT));
        }

        int componentY = Math.min(coreTop, 8);
        for (int index = 0; index < 8; index++) {
            double angle = Math.PI * 2.0D * index / 8.0D;
            int x = (int) Math.round(Math.cos(angle) * coreRadius);
            int z = centerZ + (int) Math.round(Math.sin(angle) * coreRadius);
            put(pattern, new BlockPos(x, componentY, z),
                    MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        }
        put(pattern, new BlockPos(minX, Math.min(5, maxY), 0),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        put(pattern, new BlockPos(maxX, Math.min(5, maxY), 0),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        put(pattern, new BlockPos(minX, Math.min(5, maxY), maxZ),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        put(pattern, new BlockPos(maxX, Math.min(5, maxY), maxZ),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        for (int x = -coreRadius; x <= coreRadius; x += Math.max(2, coreRadius / 2)) {
            put(pattern, new BlockPos(x, 4, centerZ - coreRadius),
                    MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        }
        addSciFiSignatureComponents(pattern, kind, coreRadius, centerZ, coreTop);
        return new MultiblockDefinition(kind.structureId(), pattern.entrySet().stream()
                .map(entry -> new MultiblockPatternEntry(entry.getKey(), entry.getValue())).toList());
    }

    private static void addSciFiSignatureComponents(Map<BlockPos, MultiblockRequirement> pattern,
                                                    SciFiMegastructureKind kind, int coreRadius,
                                                    int centerZ, int coreTop) {
        switch (kind) {
            case GRAVITY_WELL_ANCHOR -> {
                for (int y = 0; y <= Math.min(12, coreTop); y += 3) {
                    put(pattern, new BlockPos(0, y, centerZ), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
            }
            case CASIMIR_INDUSTRIAL_ARRAY -> {
                for (int x = -coreRadius; x <= coreRadius; x += 4) {
                    for (int z = centerZ - coreRadius; z <= centerZ + coreRadius; z += 4) {
                        put(pattern, new BlockPos(x, 8, z), MultiblockRequirement.component(
                                kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                    }
                }
            }
            case TIME_CRYSTAL_STABILIZER -> {
                for (int y = 4; y <= coreTop; y += 4) {
                    put(pattern, new BlockPos(-coreRadius, y, centerZ), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                    put(pattern, new BlockPos(coreRadius, y, centerZ), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
            }
            case STRANGE_MATTER_CULTIVATION_RING, ARTIFICIAL_SINGULARITY_FABRICATOR -> {
                for (int index = 0; index < 12; index++) {
                    double angle = Math.PI * 2.0D * index / 12.0D;
                    int x = (int) Math.round(Math.cos(angle) * coreRadius);
                    int z = centerZ + (int) Math.round(Math.sin(angle) * coreRadius);
                    put(pattern, new BlockPos(x, Math.min(coreTop, 12), z), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
            }
            case VACUUM_DECAY_TRIGGER_ARRAY -> {
                for (int x = -12; x <= 12; x += 4) {
                    for (int z = centerZ - 12; z <= centerZ + 12; z += 4) {
                        put(pattern, new BlockPos(x, 10, z), MultiblockRequirement.component(
                                kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                    }
                }
            }
            case TOPOLOGICAL_DEFECT_MINE -> {
                for (int index = 0; index < 16; index++) {
                    double angle = Math.PI * 2.0D * index / 16.0D;
                    int x = (int) Math.round(Math.cos(angle) * coreRadius);
                    int z = centerZ + (int) Math.round(Math.sin(angle) * coreRadius);
                    put(pattern, new BlockPos(x, coreTop, z), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
            }
            case CAUSALITY_RESETTER -> {
                for (int index = 0; index < 8; index++) {
                    double angle = Math.PI * 2.0D * index / 8.0D;
                    int x = (int) Math.round(Math.cos(angle) * (coreRadius + 5));
                    int z = centerZ + (int) Math.round(Math.sin(angle) * (coreRadius + 5));
                    put(pattern, new BlockPos(x, 2, z), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
                for (int y = 8; y <= coreTop; y += 4) {
                    int radius = y < coreTop / 2 ? coreRadius : Math.max(4, coreRadius - 3);
                    innerRing(pattern, radius, centerZ, y, kind.tier());
                }
            }
            case DIMENSIONAL_FOLDING_ENGINE -> {
                int[][] faces = {{coreRadius, 0}, {-coreRadius, 0}, {0, coreRadius}, {0, -coreRadius}};
                for (int[] face : faces) {
                    put(pattern, new BlockPos(face[0], 12, centerZ + face[1]), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
                put(pattern, new BlockPos(0, 4, centerZ), MultiblockRequirement.component(
                        kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                put(pattern, new BlockPos(0, coreTop, centerZ), MultiblockRequirement.component(
                        kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
            }
            case INFORMATION_MATERIALIZATION_REACTOR -> {
                for (int index = 0; index < 12; index++) {
                    double angle = Math.PI * 2.0D * index / 12.0D;
                    int x = (int) Math.round(Math.cos(angle) * coreRadius);
                    int z = centerZ + (int) Math.round(Math.sin(angle) * coreRadius);
                    put(pattern, new BlockPos(x, 16, z), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
            }
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> {
                int[][] corners = {{-coreRadius, centerZ - coreRadius}, {coreRadius, centerZ - coreRadius},
                        {-coreRadius, centerZ + coreRadius}, {coreRadius, centerZ + coreRadius}};
                for (int[] corner : corners) {
                    put(pattern, new BlockPos(corner[0], 18, corner[1]), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
            }
            case SPACETIME_WEAVING_LOOM -> {
                for (int offset = -coreRadius; offset <= coreRadius; offset += 2) {
                    put(pattern, new BlockPos(offset, 14, centerZ), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                    put(pattern, new BlockPos(0, 14, centerZ + offset), MultiblockRequirement.component(
                            kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                }
            }
            case NEGATIVE_ENERGY_FACTORY -> {
                for (int x = -12; x <= 12; x += 4) {
                    for (int z = centerZ - 12; z <= centerZ + 12; z += 4) {
                        put(pattern, new BlockPos(x, 10, z), MultiblockRequirement.component(
                                kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
                    }
                }
            }
            default -> {
            }
        }
    }

    private static void perimeterRing(Map<BlockPos, MultiblockRequirement> pattern, int minX, int maxX, int maxZ,
                                      int y, MultiblockTier tier) {
        for (int x = minX; x <= maxX; x++) {
            put(pattern, new BlockPos(x, y, 0), MultiblockRequirement.casing(tier));
            put(pattern, new BlockPos(x, y, maxZ), MultiblockRequirement.casing(tier));
        }
        for (int z = 1; z < maxZ; z++) {
            put(pattern, new BlockPos(minX, y, z), MultiblockRequirement.casing(tier));
            put(pattern, new BlockPos(maxX, y, z), MultiblockRequirement.casing(tier));
        }
    }

    private static void innerRing(Map<BlockPos, MultiblockRequirement> pattern, int radius, int centerZ, int y,
                                  MultiblockTier tier) {
        for (int x = -radius; x <= radius; x++) {
            put(pattern, new BlockPos(x, y, centerZ - radius), MultiblockRequirement.casing(tier));
            put(pattern, new BlockPos(x, y, centerZ + radius), MultiblockRequirement.casing(tier));
        }
        for (int z = centerZ - radius + 1; z < centerZ + radius; z++) {
            put(pattern, new BlockPos(-radius, y, z), MultiblockRequirement.casing(tier));
            put(pattern, new BlockPos(radius, y, z), MultiblockRequirement.casing(tier));
        }
    }

    private static void put(Map<BlockPos, MultiblockRequirement> pattern, BlockPos pos, MultiblockRequirement requirement) {
        pattern.put(pos.immutable(), requirement);
    }

    private static MultiblockDefinition createCryogenicThermalCore() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.CRYOGENIC_CORE;
        List<MultiblockPatternEntry> entries = shellBox(-3, 4, 0, 5, 0, 7, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-2, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(2, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_OUTPUT));
        replace(entries, new BlockPos(-3, 2, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(4, 2, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(0, 5, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createSuperconductorFabricationZone() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.SUPERCONDUCTOR_FABRICATION;
        List<MultiblockPatternEntry> entries = shellBox(-5, 6, 0, 5, 0, 7, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_INPUT));
        replace(entries, new BlockPos(-1, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(2, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_OUTPUT));
        replace(entries, new BlockPos(4, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(-5, 4, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(6, 4, 5), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(-2, 5, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(0, 5, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(2, 5, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createMagneticFieldGenerationRing() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.MAGNETIC_FIELD_RING;
        List<MultiblockPatternEntry> entries = ringShell(-5, 4, 0, 3, 0, 9, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_INPUT));
        replace(entries, new BlockPos(3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(-5, 2, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(4, 2, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        for (int x = -4; x <= 3; x += 2) {
            replace(entries, new BlockPos(x, 3, 0), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        }
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createMagneticConfinementVessel() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.MAGNETIC_CONFINEMENT;
        List<MultiblockPatternEntry> entries = sphereShell(-5, 4, 0, 5, 0, 7, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(0, 5, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(-5, 2, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(4, 2, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(0, 1, 7), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_OUTPUT));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createMhdGeneratorArray() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.MHD_GENERATOR;
        List<MultiblockPatternEntry> entries = shellBox(-5, 6, 0, 4, 0, 5, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_OUTPUT));
        replace(entries, new BlockPos(-5, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(-2, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(1, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(4, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(0, 4, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(-5, 3, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(6, 3, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createElectrochemicalGridArray() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.ELECTROCHEMICAL_GRID_ARRAY;
        List<MultiblockPatternEntry> entries = shellBox(-3, 3, 0, 4, 0, 4, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(3, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_OUTPUT));
        replace(entries, new BlockPos(-3, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(-1, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(1, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(3, 0, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(0, 4, 2), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(-3, 3, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(3, 3, 4), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createPrecisionSolarArray() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.PRECISION_SOLAR_ARRAY;
        List<MultiblockPatternEntry> entries = shellBox(-4, 4, 0, 4, 0, 6, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-4, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(4, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_OUTPUT));
        replace(entries, new BlockPos(-4, 0, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(-2, 0, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(0, 0, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(2, 0, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(4, 0, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(0, 4, 3), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(-4, 3, 6), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(4, 3, 6), MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createSolarThermalPowerField() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.SOLAR_THERMAL_POWER_FIELD;
        List<MultiblockPatternEntry> entries = shellBox(-6, 6, 0, 6, 0, 10, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-6, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(6, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_OUTPUT));
        replace(entries, new BlockPos(0, 1, 10), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_OUTPUT));
        for (int x = -6; x <= 6; x += 3) {
            replace(entries, new BlockPos(x, 0, 5),
                    MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        }
        for (int x = -4; x <= 4; x += 4) {
            replace(entries, new BlockPos(x, 6, 5),
                    MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        }
        replace(entries, new BlockPos(-6, 4, 10),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(6, 4, 10),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createNuclearSaltPowerComplex() {
        SuperconductingFactoryKind kind = SuperconductingFactoryKind.NUCLEAR_SALT_POWER_COMPLEX;
        List<MultiblockPatternEntry> entries = shellBox(-7, 7, 0, 8, 0, 12, kind.tier());
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-7, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_INPUT));
        replace(entries, new BlockPos(-4, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(4, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.FLUID_OUTPUT));
        replace(entries, new BlockPos(7, 1, 0), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ITEM_OUTPUT));
        replace(entries, new BlockPos(0, 1, 12), MultiblockRequirement.port(kind.tier(), MultiblockPortType.ENERGY_OUTPUT));
        for (int x = -6; x <= 6; x += 3) {
            replace(entries, new BlockPos(x, 0, 6),
                    MultiblockRequirement.component(kind.tier(), MultiblockComponentType.GEARBOX_CASING));
        }
        for (int x = -4; x <= 4; x += 4) {
            replace(entries, new BlockPos(x, 8, 6),
                    MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_CIRCUITRY));
        }
        replace(entries, new BlockPos(-7, 4, 12),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(7, 4, 12),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(-7, 4, 6),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(7, 4, 6),
                MultiblockRequirement.component(kind.tier(), MultiblockComponentType.MACHINE_VENT));
        return superconductingDefinition(kind, entries);
    }

    private static MultiblockDefinition createPineResinDistillery() {
        MultiblockTier tier = MultiblockTier.BASIC;
        List<MultiblockPatternEntry> entries = filledBox(-1, 1, -1, 4, -1, 1, tier);
        replace(entries, new BlockPos(0, 0, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-1, -1, 0), MultiblockRequirement.component(tier, MultiblockComponentType.FIREBOX_CASING));
        replace(entries, new BlockPos(1, -1, 0), MultiblockRequirement.port(tier, MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(-1, 0, 0), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(0, 2, -1), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(-1, 3, 0), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(1, 3, 0), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(-1, 4, 0), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_OUTPUT));
        replace(entries, new BlockPos(1, 4, 0), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_OUTPUT));
        return definition(PlantMultiblockKind.PINE_RESIN_DISTILLERY, entries);
    }

    private static MultiblockDefinition createEucalyptusOilDistillery() {
        MultiblockTier tier = MultiblockTier.BASIC;
        List<MultiblockPatternEntry> entries = filledBox(-2, 2, 0, 2, -1, 1, tier);
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-2, 1, -1), MultiblockRequirement.port(tier, MultiblockPortType.ITEM_INPUT));
        replace(entries, new BlockPos(-2, 1, 1), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(-2, 0, 0), MultiblockRequirement.port(tier, MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(-1, 0, 0), MultiblockRequirement.component(tier, MultiblockComponentType.FIREBOX_CASING));
        replace(entries, new BlockPos(0, 2, 0), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(2, 1, 0), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_OUTPUT));
        replace(entries, new BlockPos(2, 0, -1), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(2, 0, 1), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        return definition(PlantMultiblockKind.EUCALYPTUS_OIL_DISTILLERY, entries);
    }

    private static MultiblockDefinition createEucommiaExtraction() {
        MultiblockTier tier = MultiblockTier.REINFORCED;
        List<MultiblockPatternEntry> entries = new ArrayList<>();
        for (int y = 0; y <= 1; y++) {
            for (int z = -2; z <= 1; z++) {
                if (z == -2) {
                    for (int x = -2; x <= 2; x++) {
                        entries.add(new MultiblockPatternEntry(new BlockPos(x, y, z), MultiblockRequirement.casing(tier)));
                    }
                } else {
                    entries.add(new MultiblockPatternEntry(new BlockPos(-2, y, z), MultiblockRequirement.casing(tier)));
                    entries.add(new MultiblockPatternEntry(new BlockPos(2, y, z), MultiblockRequirement.casing(tier)));
                }
            }
        }
        // Reinforced overhead cross-beam keeps the open U profile while
        // providing the structural mass required by the tiered casing rule.
        for (int x = -2; x <= 2; x++) {
            entries.add(new MultiblockPatternEntry(new BlockPos(x, 2, -2), MultiblockRequirement.casing(tier)));
        }
        replace(entries, new BlockPos(0, 0, -2), MultiblockRequirement.controller());
        replace(entries, new BlockPos(-2, 0, 1), MultiblockRequirement.port(tier, MultiblockPortType.ITEM_INPUT));
        replace(entries, new BlockPos(-2, 1, 1), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(-2, 0, 0), MultiblockRequirement.port(tier, MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(0, 1, -2), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(1, 0, -2), MultiblockRequirement.component(tier, MultiblockComponentType.FIREBOX_CASING));
        replace(entries, new BlockPos(2, 0, 0), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(2, 1, 0), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(2, 0, 1), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_OUTPUT));
        return definition(PlantMultiblockKind.EUCOMMIA_EXTRACTION, entries);
    }

    private static MultiblockDefinition createLacquerRefinery() {
        MultiblockTier tier = MultiblockTier.REINFORCED;
        List<MultiblockPatternEntry> entries = new ArrayList<>();
        for (int stage = 0; stage < 3; stage++) {
            for (int x = stage * 2; x <= stage * 2 + 1; x++) {
                for (int y = stage * 2; y <= stage * 2 + 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        entries.add(new MultiblockPatternEntry(new BlockPos(x, y, z), MultiblockRequirement.casing(tier)));
                    }
                }
            }
        }
        replace(entries, new BlockPos(2, 2, 0), MultiblockRequirement.controller());
        replace(entries, new BlockPos(0, 0, -1), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(1, 0, 1), MultiblockRequirement.port(tier, MultiblockPortType.ENERGY_INPUT));
        replace(entries, new BlockPos(0, 1, 0), MultiblockRequirement.component(tier, MultiblockComponentType.FIREBOX_CASING));
        replace(entries, new BlockPos(3, 2, 0), MultiblockRequirement.component(tier, MultiblockComponentType.GEARBOX_CASING));
        replace(entries, new BlockPos(4, 4, -1), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(5, 4, 1), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(4, 5, 0), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(5, 5, 0), MultiblockRequirement.port(tier, MultiblockPortType.ITEM_OUTPUT));
        return definition(PlantMultiblockKind.LACQUER_REFINERY, entries);
    }

    private static MultiblockDefinition createTanninExtraction() {
        MultiblockTier tier = MultiblockTier.ADVANCED;
        List<MultiblockPatternEntry> entries = new ArrayList<>();
        for (int y = 0; y <= 1; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                        entries.add(new MultiblockPatternEntry(new BlockPos(x, y, z), MultiblockRequirement.casing(tier)));
                    } else {
                        entries.add(new MultiblockPatternEntry(new BlockPos(x, y, z), MultiblockRequirement.air()));
                    }
                }
            }
        }
        replace(entries, new BlockPos(-2, 0, -2), MultiblockRequirement.port(tier, MultiblockPortType.ITEM_INPUT));
        replace(entries, new BlockPos(2, 0, -2), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_INPUT));
        replace(entries, new BlockPos(-2, 0, 2), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(2, 0, 2), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_VENT));
        replace(entries, new BlockPos(0, 0, -2), MultiblockRequirement.controller());
        replace(entries, new BlockPos(2, 0, 0), MultiblockRequirement.component(tier, MultiblockComponentType.FIREBOX_CASING));
        replace(entries, new BlockPos(0, 0, 2), MultiblockRequirement.port(tier, MultiblockPortType.FLUID_OUTPUT));
        replace(entries, new BlockPos(-2, 0, 0), MultiblockRequirement.component(tier, MultiblockComponentType.MACHINE_CIRCUITRY));
        replace(entries, new BlockPos(-1, 0, -2), MultiblockRequirement.port(tier, MultiblockPortType.ENERGY_INPUT));
        return definition(PlantMultiblockKind.TANNIN_EXTRACTION, entries);
    }

    private static List<MultiblockPatternEntry> filledBox(int minX, int maxX, int minY, int maxY,
                                                           int minZ, int maxZ, MultiblockTier tier) {
        List<MultiblockPatternEntry> entries = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    entries.add(new MultiblockPatternEntry(new BlockPos(x, y, z), MultiblockRequirement.casing(tier)));
                }
            }
        }
        return entries;
    }

    private static List<MultiblockPatternEntry> shellBox(int minX, int maxX, int minY, int maxY,
                                                         int minZ, int maxZ, MultiblockTier tier) {
        List<MultiblockPatternEntry> entries = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ) {
                        entries.add(new MultiblockPatternEntry(new BlockPos(x, y, z), MultiblockRequirement.casing(tier)));
                    }
                }
            }
        }
        return entries;
    }

    private static List<MultiblockPatternEntry> ringShell(int minX, int maxX, int minY, int maxY,
                                                          int minZ, int maxZ, MultiblockTier tier) {
        List<MultiblockPatternEntry> entries = shellBox(minX, maxX, minY, maxY, minZ, maxZ, tier);
        for (int y = minY + 1; y < maxY; y++) {
            for (int x = minX + 1; x < maxX; x++) {
                for (int z = minZ + 1; z < maxZ; z++) {
                    if (Math.abs(x) == Math.abs(minX) - 1 || z == minZ + 1 || z == maxZ - 1) {
                        entries.add(new MultiblockPatternEntry(new BlockPos(x, y, z), MultiblockRequirement.casing(tier)));
                    }
                }
            }
        }
        return entries;
    }

    private static List<MultiblockPatternEntry> sphereShell(int minX, int maxX, int minY, int maxY,
                                                            int minZ, int maxZ, MultiblockTier tier) {
        // The rounded vessel silhouette is supplied by the dedicated block textures;
        // a complete pressure shell keeps every required hatch position unambiguous.
        return shellBox(minX, maxX, minY, maxY, minZ, maxZ, tier);
    }

    private static void replace(List<MultiblockPatternEntry> entries, BlockPos pos, MultiblockRequirement requirement) {
        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).localPos().equals(pos)) {
                entries.set(index, new MultiblockPatternEntry(pos, requirement));
                return;
            }
        }
        throw new IllegalArgumentException("Structure position is outside its layout: " + pos);
    }

    private static MultiblockDefinition definition(PlantMultiblockKind kind, List<MultiblockPatternEntry> entries) {
        return new MultiblockDefinition(kind.structureId(), List.copyOf(entries));
    }

    private static MultiblockDefinition superconductingDefinition(SuperconductingFactoryKind kind,
                                                                   List<MultiblockPatternEntry> entries) {
        return new MultiblockDefinition(kind.structureId(), List.copyOf(entries));
    }
}
