package com.halfsword.ultratech.deployment;

public final class PlanExecutorConfig {
    public static final int L1_THREADS = 1;
    public static final int L2_THREADS = 1;
    public static final int L3_THREADS = 2;
    public static final int L4_THREADS = 2;
    public static final int L5_THREADS = 4;
    public static final int L6_THREADS = 4;
    public static final int L7_THREADS = 8;
    public static final int PROGRESS_MICRO_PER_EXECUTION = 100;
    public static final long COMPUTE_COST_PER_EXECUTION = 250L;
    public static final long ENERGY_COST_PER_EXECUTION = 25_000L;
    public static final long BASE_COMPUTE_REQUEST = 520_000L;
    public static final long BASE_ENERGY_REQUEST = 1_200_000L;
    public static final long BASE_TOTAL_SECONDS = 86_400L;
    public static final long FE_CACHE_CAPACITY = 10_000_000_000L;
    public static final double ACCELERATION_MULTIPLIER = 2.0D;

    public static int threadsFor(PlanLevel level) {
        return switch (level) {
            case L1 -> L1_THREADS;
            case L2 -> L2_THREADS;
            case L3 -> L3_THREADS;
            case L4 -> L4_THREADS;
            case L5 -> L5_THREADS;
            case L6 -> L6_THREADS;
            case L7 -> L7_THREADS;
        };
    }

    private PlanExecutorConfig() {
    }
}
