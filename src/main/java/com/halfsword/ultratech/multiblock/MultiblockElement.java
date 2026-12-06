package com.halfsword.ultratech.multiblock;

import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.world.level.block.state.BlockState;

public enum MultiblockElement {
    CONTROLLER("controller"),
    CASING("industrial_steel_casing"),
    ITEM_INPUT("item_input_port"),
    ITEM_OUTPUT("item_output_port"),
    ENERGY("energy_port"),
    FLUID("fluid_port"),
    FLUID_OUTPUT("fluid_output_port"),
    AIR("air");

    private final String id;

    MultiblockElement(String id) {
        this.id = id;
    }

    public boolean matches(BlockState state) {
        return switch (this) {
            case CONTROLLER -> state.is(ModBlocks.MULTIBLOCK_BLAST_FURNACE_CONTROLLER.get());
            case CASING -> state.is(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get());
            case ITEM_INPUT -> state.is(ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get());
            case ITEM_OUTPUT -> state.is(ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get());
            case ENERGY -> state.is(ModBlocks.MULTIBLOCK_ENERGY_PORT.get());
            case FLUID -> state.is(ModBlocks.MULTIBLOCK_FLUID_PORT.get());
            case FLUID_OUTPUT -> state.is(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get());
            case AIR -> state.isAir();
        };
    }

    public boolean isPort() {
        return this == ITEM_INPUT || this == ITEM_OUTPUT || this == ENERGY || this == FLUID || this == FLUID_OUTPUT;
    }

    public MultiblockPortType portType() {
        return switch (this) {
            case ITEM_INPUT -> MultiblockPortType.ITEM_INPUT;
            case ITEM_OUTPUT -> MultiblockPortType.ITEM_OUTPUT;
            case ENERGY -> MultiblockPortType.ENERGY_INPUT;
            case FLUID -> MultiblockPortType.FLUID_INPUT;
            case FLUID_OUTPUT -> MultiblockPortType.FLUID_OUTPUT;
            default -> throw new IllegalStateException(id + " is not a multiblock port");
        };
    }

    public String requirementKey() {
        return "multiblock.ultratech.requirement." + id;
    }
}
