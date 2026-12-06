package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.IStrainEnergyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashSet;
import java.util.Set;

public final class RealtimeStrainOutputHelper {
    public static final int TARGET_NONE = 0;
    public static final int TARGET_KINETIC_BUFFER = 1;
    public static final int TARGET_STAGE_MACHINE = 2;
    public static final int TARGET_OTHER = 3;

    private RealtimeStrainOutputHelper() {
    }

    public static Result push(Level level, BlockPos pos, int outputMilliSu) {
        return pushFrom(level, outputMilliSu, pos);
    }

    public static Result pushFrom(Level level, int outputMilliSu, BlockPos... sourcePositions) {
        int remaining = Math.max(0, outputMilliSu);
        int delivered = 0;
        int targetType = TARGET_NONE;
        boolean connected = false;
        Set<BlockPos> visitedTargets = new HashSet<>();

        for (BlockPos sourcePos : sourcePositions) {
            for (Direction direction : Direction.values()) {
                BlockPos targetPos = sourcePos.relative(direction);
                if (!visitedTargets.add(targetPos)) {
                    continue;
                }
                BlockEntity target = level.getBlockEntity(targetPos);
                if (target == null) {
                    continue;
                }

                Direction targetSide = direction.getOpposite();
                if (!KineticOutputShaftBlockEntity.isValidRealtimePushTarget(target)) {
                    continue;
                }
                IStrainEnergyStorage storage = target.getCapability(CapabilityStrainEnergy.STRAIN, targetSide).orElse(null);
                boolean canReceive = storage != null && storage.canReceive();
                boolean conduitPullsFromThisSide = false;
                if (canReceive || conduitPullsFromThisSide) {
                    connected = true;
                    if (targetType == TARGET_NONE) {
                        targetType = classify(target);
                    }
                }
                if (!canReceive || remaining <= 0) {
                    continue;
                }

                int moved = storage.receiveStrain(remaining, false);
                if (moved > 0) {
                    delivered += moved;
                    remaining -= moved;
                }
            }
        }
        return new Result(delivered, remaining, targetType, connected);
    }

    private static int classify(BlockEntity target) {
        if (target instanceof BasicKineticBufferBlockEntity) {
            return TARGET_KINETIC_BUFFER;
        }
        if (target instanceof StageMachineBlockEntity) {
            return TARGET_STAGE_MACHINE;
        }
        return TARGET_OTHER;
    }

    public record Result(int deliveredMilliSu, int discardedMilliSu, int targetType, boolean connected) {
        public boolean connected() {
            return connected;
        }

        public boolean idling() {
            return discardedMilliSu > 0;
        }
    }
}
