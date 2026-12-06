package com.halfsword.ultratech.content;

import java.util.Arrays;

/**
 * The public facility contract used by the catalogue, data generator and
 * in-world workbench.  L8 is intentionally an UltraTech multiblock: official
 * Extended Crafting 1.20.1 stops at a 9x9 table and does not expose a 10x10
 * table API.
 */
public enum FusionFacility {
    L2_4X4("l2_4x4", 4, 4, false, "Extended Crafting 4x4 frame"),
    L3_5X5("l3_5x5", 8, 5, false, "Extended Crafting 5x5 frame"),
    L4_6X6("l4_6x6", 12, 6, false, "UltraTech controlled 6x6 assembly deck"),
    L5_7X7("l5_7x7", 16, 7, false, "Extended Crafting 7x7 frame"),
    L6_8X8("l6_8x8", 19, 8, true, "Extended Crafting frame deck + UltraTech control core"),
    L7_9X9("l7_9x9", 23, 9, true, "Extended Crafting ultimate frame + UltraTech control core"),
    L8_10X10("l8_10x10", 27, 10, true, "UltraTech 10x10 genesis assembly deck"),
    PRECISION_ASSEMBLY_LINE("precision_assembly_line", 19, 5, true, "Precision Assembly Line"),
    INDUSTRIAL_ASSEMBLER("industrial_assembler", 25, 7, true, "Industrial Assembler");

    private final String id;
    private final int requiredStage;
    private final int gridSize;
    private final boolean multiblock;
    private final String description;

    FusionFacility(String id, int requiredStage, int gridSize, boolean multiblock, String description) {
        this.id = id;
        this.requiredStage = requiredStage;
        this.gridSize = gridSize;
        this.multiblock = multiblock;
        this.description = description;
    }

    public String id() {
        return id;
    }

    public int requiredStage() {
        return requiredStage;
    }

    public int gridSize() {
        return gridSize;
    }

    public boolean multiblock() {
        return multiblock;
    }

    public String description() {
        return description;
    }

    public int structureHeight() {
        return switch (this) {
            case PRECISION_ASSEMBLY_LINE -> 3;
            case INDUSTRIAL_ASSEMBLER -> 5;
            default -> 1;
        };
    }

    public String dimensions() {
        return switch (this) {
            case PRECISION_ASSEMBLY_LINE -> "5x3x5";
            case INDUSTRIAL_ASSEMBLER -> "7x5x7";
            default -> gridSize + "x" + gridSize;
        };
    }

    public static FusionFacility byId(String id) {
        return Arrays.stream(values())
                .filter(facility -> facility.id.equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown fusion facility: " + id));
    }
}
