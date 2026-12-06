package com.halfsword.ultratech.deployment;

public enum PlanLevel {
    L1(1),
    L2(2),
    L3(3),
    L4(4),
    L5(5),
    L6(6),
    L7(7);

    private final int tier;

    PlanLevel(int tier) {
        this.tier = tier;
    }

    public int tier() {
        return tier;
    }

    public static PlanLevel byTier(int tier) {
        int clamped = Math.max(1, Math.min(7, tier));
        return values()[clamped - 1];
    }
}
