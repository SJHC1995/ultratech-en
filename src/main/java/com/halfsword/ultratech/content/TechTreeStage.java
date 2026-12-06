package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record TechTreeStage(
        int stage,
        String id,
        String enName,
        String zhName,
        long researchCost,
        long cumulativeResearchCost,
        String computeUnit
) {
    public String dataItemName() {
        return "research_data_stage_" + stage;
    }

    public static final List<TechTreeStage> STAGES = createStages();

    public static TechTreeStage byStage(int stage) {
        return STAGES.get(Math.max(1, Math.min(30, stage)) - 1);
    }

    private static List<TechTreeStage> createStages() {
        List<TechTreeStage> stages = new ArrayList<>();
        long cumulative = 0L;
        for (int stage = 1; stage <= 30; stage++) {
            long cost = calculateResearchCost(stage);
            cumulative += cost;
            stages.add(new TechTreeStage(stage, "stage_" + stage, "Stage " + stage, "Stage" + stage,
                    cost, cumulative, ComputeUnit.unitForStage(stage)));
        }
        return Collections.unmodifiableList(stages);
    }

    private static long calculateResearchCost(int stage) {
        return researchOutputForStage(stage) * targetResearchTicks(stage);
    }

    private static long targetResearchTicks(int stage) {
        return targetResearchHoursX100(stage) * 720L;
    }

    private static long targetResearchHoursX100(int stage) {
        return switch (stage) {
            case 1 -> 25L;
            case 2 -> 50L;
            case 3 -> 100L;
            case 4 -> 150L;
            case 5 -> 200L;
            case 6 -> 300L;
            case 7 -> 400L;
            case 8 -> 500L;
            case 9 -> 800L;
            case 10 -> 1_000L;
            case 11 -> 1_200L;
            case 12 -> 1_400L;
            case 13 -> 1_600L;
            case 14 -> 1_800L;
            case 15 -> 2_000L;
            case 16 -> 2_500L;
            case 17 -> 3_000L;
            case 18 -> 3_500L;
            case 19 -> 4_000L;
            case 20 -> 5_000L;
            case 21 -> 5_500L;
            case 22 -> 6_000L;
            case 23 -> 6_500L;
            case 24 -> 7_000L;
            case 25 -> 9_000L;
            case 26 -> 10_000L;
            case 27 -> 11_000L;
            case 28 -> 7_000L;
            case 29 -> 4_000L;
            case 30 -> 4_400L;
            default -> 100L;
        };
    }

    private static long researchOutputForStage(int stage) {
        if (stage <= 8) {
            return 1L;
        }
        if (stage <= 16) {
            return 16L;
        }
        if (stage <= 19) {
            return 256L;
        }
        if (stage <= 24) {
            return 4_096L;
        }
        if (stage <= 27) {
            return 65_536L;
        }
        if (stage == 28) {
            return 1_048_576L;
        }
        if (stage == 29) {
            return 16_777_216L;
        }
        return 268_435_456L;
    }
}
