package com.halfsword.ultratech.multiblock;

import net.minecraft.core.BlockPos;

public record MultiblockValidationIssue(BlockPos worldPos, MultiblockRequirement expected) {
}
