package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.SpiralAuxiliaryBlock;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

final class SpiralAuxiliarySupport {
    private SpiralAuxiliarySupport() {
    }

    static SpiralAuxiliaryKind find(Level level, BlockPos pos, int stage) {
        SpiralAuxiliaryKind selected = null;
        for (Direction direction : Direction.values()) {
            if (!(level.getBlockState(pos.relative(direction)).getBlock() instanceof SpiralAuxiliaryBlock module)
                    || !module.kind().supportsStage(stage)) {
                continue;
            }
            if (selected == null || module.kind().outputMultiplierBps() > selected.outputMultiplierBps()) {
                selected = module.kind();
            }
        }
        return selected;
    }

    static int scale(int value, SpiralAuxiliaryKind kind) {
        int multiplier = kind == null ? 10_000 : kind.outputMultiplierBps();
        return Math.max(0, (int) Math.min(Integer.MAX_VALUE, Math.round(value * (multiplier / 10_000.0D))));
    }
}
