package com.halfsword.ultratech.block;

import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import net.minecraft.world.level.block.Block;

/** Passive retrofit block. The neighboring machine owns its runtime behavior. */
public final class SpiralAuxiliaryBlock extends Block {
    private final SpiralAuxiliaryKind kind;

    public SpiralAuxiliaryBlock(Properties properties, SpiralAuxiliaryKind kind) {
        super(properties);
        this.kind = kind;
    }

    public SpiralAuxiliaryKind kind() {
        return kind;
    }
}
