package com.halfsword.ultratech.blockentity;

import net.minecraft.core.Direction;

public interface SideModeBlockEntity {
    int MODE_DISABLED = 0;
    int MODE_INPUT = 1;
    int MODE_OUTPUT = 2;
    int MODE_BOTH = 3;

    int getSideMode(Direction direction);

    void setSideMode(Direction direction, int mode);

    default int cycleSideMode(Direction direction, boolean reverse) {
        int current = getSideMode(direction);
        int next = reverse ? switch (current) {
            case MODE_BOTH -> MODE_DISABLED;
            case MODE_INPUT -> MODE_BOTH;
            case MODE_OUTPUT -> MODE_INPUT;
            default -> MODE_OUTPUT;
        } : switch (current) {
            case MODE_BOTH -> MODE_INPUT;
            case MODE_INPUT -> MODE_OUTPUT;
            case MODE_OUTPUT -> MODE_DISABLED;
            default -> MODE_BOTH;
        };
        setSideMode(direction, next);
        return next;
    }

    default boolean canSideInput(Direction direction) {
        int mode = getSideMode(direction);
        return mode == MODE_INPUT || mode == MODE_BOTH;
    }

    default boolean canSideOutput(Direction direction) {
        int mode = getSideMode(direction);
        return mode == MODE_OUTPUT || mode == MODE_BOTH;
    }

    static int clampMode(int value) {
        return Math.max(MODE_DISABLED, Math.min(MODE_BOTH, value));
    }
}
