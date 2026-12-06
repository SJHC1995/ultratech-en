package com.halfsword.ultratech.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class MultiblockStructureValidator {
    private static final int MAX_REPORTED_ISSUES = 8;

    private MultiblockStructureValidator() {
    }

    public static MultiblockValidationResult validate(Level level, BlockPos controllerPos, Direction facing,
                                                       MultiblockDefinition definition) {
        List<MultiblockValidationIssue> issues = new ArrayList<>();
        for (MultiblockPatternEntry entry : definition.entries()) {
            BlockPos targetPos = definition.toWorldPos(controllerPos, facing, entry.localPos());
            BlockState actual = level.getBlockState(targetPos);
            if (!entry.requirement().matches(actual)) {
                issues.add(new MultiblockValidationIssue(targetPos, entry.requirement()));
                if (issues.size() >= MAX_REPORTED_ISSUES) {
                    break;
                }
            }
        }
        return new MultiblockValidationResult(List.copyOf(issues));
    }
}
