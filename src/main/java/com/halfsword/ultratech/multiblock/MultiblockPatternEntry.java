package com.halfsword.ultratech.multiblock;

import net.minecraft.core.BlockPos;

public record MultiblockPatternEntry(BlockPos localPos, MultiblockRequirement requirement) {
}
