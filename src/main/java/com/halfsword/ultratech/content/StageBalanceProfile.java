package com.halfsword.ultratech.content;

import net.minecraft.resources.ResourceLocation;

import java.math.BigInteger;
import java.util.List;

/**
 * Single progression budget used by research presentation and audit tooling.
 *
 * <p>The values are capability gates, not timers. They deliberately track the
 * compute hardware curve so a stage never requests more compute than the
 * corresponding generation of UltraTech infrastructure can provide.</p>
 */
public record StageBalanceProfile(
        int firstStage,
        int lastStage,
        int targetHours,
        int pointBase,
        int pointFactorStep,
        long minimumFloPs,
        long maximumFloPs,
        long minimumEnergyPerTick,
        long maximumEnergyPerTick
) {
    public static final List<StageBalanceProfile> PROFILES = List.of(
            profile(1, 5, 35, 1_000, 3, 0L, 1L, 0L, 100L),
            profile(6, 10, 60, 1_000, 3, 1L, 16L, 10L, 1_000L),
            profile(11, 15, 75, 1_000, 3, 16L, 256L, 100L, 10_000L),
            profile(16, 20, 100, 1_000, 3, 256L, 4_096L, 1_000L, 100_000L),
            profile(21, 25, 175, 1_000, 3, 4_096L, 1_048_576L, 10_000L, 1_000_000L),
            profile(26, 30, 255, 1_000, 3, 65_536L, 268_435_456L, 100_000L, Long.MAX_VALUE)
    );

    public StageBalanceProfile {
        if (firstStage < 1 || lastStage > 30 || firstStage > lastStage) {
            throw new IllegalArgumentException("Invalid stage balance range");
        }
    }

    public static StageBalanceProfile forStage(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        return PROFILES.stream()
                .filter(profile -> profile.containsStage(normalized))
                .findFirst()
                .orElse(PROFILES.get(PROFILES.size() - 1));
    }

    public boolean containsStage(int stage) {
        return stage >= firstStage && stage <= lastStage;
    }

    public int researchPointBaseFor(int stage) {
        return stage <= 1 ? 0 : pointBase;
    }

    public int researchPointFactorFor(int stage) {
        return stage <= 1 ? 1 : stage * pointFactorStep + pointFactorStep;
    }

    public long minimumFloPsFor(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        if (normalized <= 4) {
            return 0L;
        }
        if (normalized <= 8) {
            return 4L;
        }
        if (normalized <= 12) {
            return 32L;
        }
        if (normalized <= 16) {
            return 512L;
        }
        if (normalized <= 20) {
            return 8_192L;
        }
        if (normalized <= 24) {
            return 131_072L;
        }
        if (normalized <= 27) {
            return 2_097_152L;
        }
        if (normalized == 28) {
            return 33_554_432L;
        }
        if (normalized == 29) {
            return 536_870_912L;
        }
        return 1_073_741_824L;
    }

    /**
     * Research gates have a wider numeric range than industrial recipe
     * metadata. Stage 29 and 30 deliberately exceed {@code long}.
     */
    public static BigInteger researchMinimumFloPsFor(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        if (normalized <= 4) {
            return BigInteger.ZERO;
        }
        if (normalized <= 8) {
            return BigInteger.valueOf(8_000_000_000L);
        }
        if (normalized <= 12) {
            return BigInteger.valueOf(128_000_000_000L);
        }
        if (normalized <= 16) {
            return BigInteger.valueOf(4_000_000_000_000L);
        }
        if (normalized <= 20) {
            return BigInteger.valueOf(128_000_000_000_000L);
        }
        if (normalized <= 24) {
            return BigInteger.valueOf(4_000_000_000_000_000L);
        }
        if (normalized <= 27) {
            return BigInteger.valueOf(128_000_000_000_000_000L);
        }
        if (normalized == 28) {
            return new BigInteger("4000000000000000000");
        }
        if (normalized == 29) {
            return new BigInteger("64000000000000000000");
        }
        return new BigInteger("256000000000000000000");
    }

    public static int inferRecipeStage(ResourceLocation recipeId, String machineId, String primaryResultId) {
        if (machineId != null && !machineId.isBlank()) {
            IndustrialProcessMachine machine = IndustrialProcessMachine.MACHINES.stream()
                    .filter(candidate -> candidate.id().equals(machineId))
                    .findFirst()
                    .orElse(null);
            if (machine != null) {
                return UltraResearchCatalog.stageFor(machine.module());
            }
        }
        if (primaryResultId != null && !primaryResultId.isBlank()) {
            try {
                ResourceLocation resultId = ResourceLocation.parse(primaryResultId);
                int stageMachineStage = StageMachine.MACHINES.stream()
                        .filter(machine -> machine.id().equals(resultId.getPath()))
                        .mapToInt(StageMachine::stage)
                        .findFirst()
                        .orElse(0);
                if (stageMachineStage > 0) {
                    return stageMachineStage;
                }
                return UltraResearchCatalog.forItem(resultId)
                        .map(UltraResearchCatalog.MachineProfile::stage)
                        .orElse(0);
            } catch (IllegalArgumentException ignored) {
                // A malformed result ID is reported by the manifest verifier.
            }
        }
        String path = recipeId.getPath();
        if (path.contains("primitive/")) return 2;
        if (path.contains("sorghum/") || path.contains("rubber/") || path.contains("oil_palm/")
                || path.contains("pine_tree/") || path.contains("eucalyptus_tree/")) return 8;
        if (path.contains("integration/") || path.contains("industrial_loops/")) return 12;
        if (path.contains("quantum/") || path.contains("cryogenic/") || path.contains("nanomaterials/")) return 22;
        if (path.contains("scifi") || path.contains("cosmic") || path.contains("spiral/")) return 30;
        return 0;
    }

    private static StageBalanceProfile profile(int firstStage, int lastStage, int targetHours,
                                               int pointBase, int pointFactorStep,
                                               long minimumFloPs, long maximumFloPs,
                                               long minimumEnergyPerTick, long maximumEnergyPerTick) {
        return new StageBalanceProfile(firstStage, lastStage, targetHours, pointBase, pointFactorStep,
                minimumFloPs, maximumFloPs, minimumEnergyPerTick, maximumEnergyPerTick);
    }
}
