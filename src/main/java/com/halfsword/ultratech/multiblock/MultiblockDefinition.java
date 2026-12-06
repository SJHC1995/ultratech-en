package com.halfsword.ultratech.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record MultiblockDefinition(ResourceLocation id, List<MultiblockPatternEntry> entries) {
    public BlockPos toWorldPos(BlockPos controllerPos, Direction facing, BlockPos localPos) {
        Direction right = facing.getClockWise();
        return controllerPos
                .relative(right, localPos.getX())
                .above(localPos.getY())
                .relative(facing, localPos.getZ());
    }
}
