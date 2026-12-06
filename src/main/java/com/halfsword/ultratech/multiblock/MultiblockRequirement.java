package com.halfsword.ultratech.multiblock;

import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.block.MultiblockControllerBlock;
import com.halfsword.ultratech.block.PlantMultiblockControllerBlock;
import com.halfsword.ultratech.block.SuperconductingFactoryControllerBlock;
import com.halfsword.ultratech.block.SciFiMegastructureControllerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Structure-slot requirements are defined by component role rather than by a
 * controller-specific block list. Authors can optionally allow reinforced
 * casings to replace ordinary structural casings.
 */
public record MultiblockRequirement(Kind kind, @Nullable MultiblockTier tier,
                                    @Nullable MultiblockPortType portType,
                                    @Nullable MultiblockComponentType componentType,
                                    boolean allowReinforcedCasing) {
    public enum Kind {
        CONTROLLER,
        CASING,
        COMPONENT,
        PORT,
        AIR
    }

    public static MultiblockRequirement controller() {
        return new MultiblockRequirement(Kind.CONTROLLER, null, null, null, false);
    }

    public static MultiblockRequirement casing(MultiblockTier tier) {
        return casing(tier, true);
    }

    public static MultiblockRequirement casing(MultiblockTier tier, boolean allowReinforcedCasing) {
        return new MultiblockRequirement(Kind.CASING, tier, null, null, allowReinforcedCasing);
    }

    public static MultiblockRequirement component(MultiblockTier tier, MultiblockComponentType componentType) {
        return new MultiblockRequirement(Kind.COMPONENT, tier, null, componentType, false);
    }

    public static MultiblockRequirement port(MultiblockTier tier, MultiblockPortType portType) {
        return new MultiblockRequirement(Kind.PORT, tier, portType, null, false);
    }

    public static MultiblockRequirement air() {
        return new MultiblockRequirement(Kind.AIR, null, null, null, false);
    }

    public boolean matches(BlockState state) {
        return switch (kind) {
            case CONTROLLER -> state.getBlock() instanceof MultiblockControllerBlock
                    || state.getBlock() instanceof PlantMultiblockControllerBlock
                    || state.getBlock() instanceof SuperconductingFactoryControllerBlock
                    || state.getBlock() instanceof SciFiMegastructureControllerBlock;
            case CASING -> state.is(ModBlocks.multiblockCasing(tier).get())
                    || allowReinforcedCasing && state.is(ModBlocks.multiblockComponent(tier,
                    MultiblockComponentType.REINFORCED_MACHINE_CASING).get())
                    || tier == MultiblockTier.REINFORCED && state.is(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get());
            case COMPONENT -> state.is(ModBlocks.multiblockComponent(tier, componentType).get());
            case PORT -> state.is(ModBlocks.multiblockPort(tier, portType).get()) || matchesLegacyPort(state);
            case AIR -> state.isAir();
        };
    }

    private boolean matchesLegacyPort(BlockState state) {
        if (tier != MultiblockTier.REINFORCED) {
            return false;
        }
        return switch (portType) {
            case ITEM_INPUT -> state.is(ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get());
            case ITEM_OUTPUT -> state.is(ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get());
            case ENERGY_INPUT -> state.is(ModBlocks.MULTIBLOCK_ENERGY_PORT.get());
            case FLUID_INPUT -> state.is(ModBlocks.MULTIBLOCK_FLUID_PORT.get());
            case FLUID_OUTPUT -> state.is(ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get());
            case ENERGY_OUTPUT -> false;
        };
    }

    public boolean isPort() {
        return kind == Kind.PORT;
    }

    public String requirementKey() {
        return switch (kind) {
            case CONTROLLER -> "multiblock.ultratech.requirement.controller";
            case CASING -> "block.ultratech." + tier.casingBlockName();
            case COMPONENT -> "block.ultratech." + tier.componentBlockName(componentType);
            case PORT -> "block.ultratech." + tier.hatchBlockName(portType);
            case AIR -> "multiblock.ultratech.requirement.air";
        };
    }
}
