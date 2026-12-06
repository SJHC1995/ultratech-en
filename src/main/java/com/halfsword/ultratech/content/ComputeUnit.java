package com.halfsword.ultratech.content;

public final class ComputeUnit {
    private ComputeUnit() {
    }

    public static String unitForStage(int stage) {
        return "FloPS";
    }

    public static String tierNameKeyForStage(int stage) {
        return "compute_unit.ultratech.flops";
    }
}
