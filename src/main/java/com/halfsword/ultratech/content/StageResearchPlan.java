package com.halfsword.ultratech.content;

import java.util.List;
import java.util.Map;
import java.math.BigInteger;

/**
 * Keeps the 30-stage mainline and its mandatory research pairs in one place.
 * These nodes are part of the main progression: a stage cannot advance until
 * both are completed. Magic stages replace the generic pair with industrial
 * magic nodes; they are not optional side content. All mandatory research
 * consumes the existing stage budget rather than adding another time budget.
 */
public final class StageResearchPlan {
    private static final Map<Integer, List<String>> MAINLINE_MAGIC_NODES = Map.of(
            16, List.of("botanic_mana_regulation", "botanic_energy_infusion"),
            17, List.of("hematic_essence_containment", "hematic_entropy_infusion"),
            19, List.of("draconic_field_stabilization", "draconic_mineral_imprinting"),
            26, List.of("avaritia_singularity_preform", "terminal_material_compression")
    );

    private StageResearchPlan() {
    }

    public static boolean isMagicStage(int stage) {
        return MAINLINE_MAGIC_NODES.containsKey(stage);
    }

    public static List<String> branchIdsForStage(int stage) {
        List<String> magic = MAINLINE_MAGIC_NODES.get(stage);
        if (magic != null) {
            return magic;
        }
        return TheoryResearchCatalog.DEFINITIONS.stream()
                .filter(definition -> definition.stage() == stage)
                .map(TheoryResearchCatalog.Definition::id)
                .limit(2)
                .toList();
    }

    public static List<String> mainlinePrerequisites(int stage) {
        if (stage <= 1) {
            return List.of();
        }
        if (stage == 5) {
            return List.of("stage:4");
        }
        return List.of("stage:" + (stage - 1),
                branchIdsForStage(stage - 1).get(0),
                branchIdsForStage(stage - 1).get(1));
    }

    public static Allocation allocationFor(int stage) {
        int total = (int) Math.max(1L, Math.min(Integer.MAX_VALUE,
                TechTreeStage.byStage(stage).researchCost()));
        int branch = total / 4;
        return new Allocation(total - branch * 2, branch, branch);
    }

    /** Split the original whole-stage compute budget after applying its floor. */
    public static ComputeAllocation computeAllocationFor(int stage) {
        BigInteger points = BigInteger.valueOf(TechTreeStage.byStage(stage).researchCost())
                .multiply(ComputeTier.RESEARCH_COST_MULTIPLIER);
        BigInteger floor = StageBalanceProfile.researchMinimumFloPsFor(stage)
                .multiply(BigInteger.valueOf(24_000L));
        BigInteger total = points.max(floor).max(BigInteger.ONE);
        BigInteger branch = total.divide(BigInteger.valueOf(4));
        return new ComputeAllocation(total.subtract(branch.multiply(BigInteger.TWO)), branch, branch);
    }

    public record ComputeAllocation(BigInteger mainline, BigInteger branchOne, BigInteger branchTwo) {
        public BigInteger branchCost(int slot) {
            return slot == 1 ? branchOne : branchTwo;
        }
    }

    public static boolean finalBranchesComplete(com.halfsword.ultratech.research.PlayerResearchSavedData.PlayerResearch research) {
        return branchIdsForStage(30).stream().allMatch(research::hasResearchedBlueprint);
    }

    public record Allocation(int mainline, int branchOne, int branchTwo) {
        public int branchCost(int slot) {
            return slot == 1 ? branchOne : branchTwo;
        }
    }
}
