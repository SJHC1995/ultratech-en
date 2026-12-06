package com.halfsword.ultratech.content;

import java.math.BigInteger;
import java.util.List;

/**
 * A standard industrial unit contains four process machines plus logistics,
 * recovery, and utility service. It is the single stage-level energy target.
 */
public record StageEnergyBudget(
        String id,
        int firstStage,
        int lastStage,
        BigInteger processLoadIeu,
        BigInteger logisticsLoadIeu,
        BigInteger recoveryLoadIeu,
        BigInteger utilityLoadIeu,
        BigInteger peakLoadIeu,
        BigInteger recommendedSupplyIeu
) {
    public static final int PROCESS_MACHINE_COUNT = 4;
    public static final int SUPPLY_MARGIN_NUMERATOR = 5;
    public static final int SUPPLY_MARGIN_DENOMINATOR = 2;
    public static final int NORMAL_LOAD_PERCENT = 80;
    public static final int BUFFER_TICKS = 12_000;

    public static final List<StageEnergyBudget> BUDGETS = List.of(
            budget("mechanical", 1, 3, 10L),
            budget("steam", 4, 6, 100L),
            budget("fuel", 7, 9, 1_000L),
            budget("electrochemical", 10, 12, 10_000L),
            budget("precision", 13, 15, 100_000L),
            budget("high_purity", 16, 18, 1_000_000L),
            budget("isotope_cryogenic", 19, 21, 10_000_000L),
            budget("superconducting_fusion", 22, 24, 100_000_000L),
            budget("quantum_matter", 25, 27, 1_000_000_000L),
            budget("cosmic_terminal", 28, 30, 10_000_000_000L)
    );

    public StageEnergyBudget {
        if (id.isBlank() || firstStage < 1 || lastStage > 30 || firstStage > lastStage
                || processLoadIeu.signum() <= 0 || peakLoadIeu.signum() <= 0
                || recommendedSupplyIeu.compareTo(peakLoadIeu) <= 0) {
            throw new IllegalArgumentException("Invalid stage energy budget: " + id);
        }
    }

    public static StageEnergyBudget forStage(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        return BUDGETS.stream().filter(budget -> budget.containsStage(normalized)).findFirst()
                .orElse(BUDGETS.get(BUDGETS.size() - 1));
    }

    public boolean containsStage(int stage) {
        return stage >= firstStage && stage <= lastStage;
    }

    public BigInteger nominalSupplyIeu() {
        return recommendedSupplyIeu.multiply(BigInteger.valueOf(NORMAL_LOAD_PERCENT))
                .divide(BigInteger.valueOf(100L));
    }

    public BigInteger minimumBufferIeu() {
        return recommendedSupplyIeu.multiply(BigInteger.valueOf(BUFFER_TICKS));
    }

    /**
     * Converts the audit-only IEU budget into the facility's native player-facing
     * carrier. IEU never leaves development reports or generated audit data.
     */
    public PlayerFacingSupply playerFacingSupply(int stage) {
        EnergyCarrier carrier = EnergyCarrier.valueOf(CoreFacilityProfile.forStage(stage).startupEnergyCarrier());
        return new PlayerFacingSupply(carrier,
                ceilDivide(recommendedSupplyIeu, carrier.ieuPerUnit()),
                ceilDivide(minimumBufferIeu(), carrier.ieuPerUnit()));
    }

    private static BigInteger ceilDivide(BigInteger dividend, BigInteger divisor) {
        return dividend.add(divisor).subtract(BigInteger.ONE).divide(divisor);
    }

    private static StageEnergyBudget budget(String id, int firstStage, int lastStage, long processLoad) {
        BigInteger process = BigInteger.valueOf(processLoad);
        BigInteger logistics = process.divide(BigInteger.valueOf(4L));
        BigInteger recovery = process.divide(BigInteger.valueOf(4L));
        BigInteger utility = process.divide(BigInteger.valueOf(2L));
        BigInteger peak = process.multiply(BigInteger.valueOf(PROCESS_MACHINE_COUNT))
                .add(logistics).add(recovery).add(utility);
        BigInteger supply = peak.multiply(BigInteger.valueOf(SUPPLY_MARGIN_NUMERATOR))
                .add(BigInteger.valueOf(SUPPLY_MARGIN_DENOMINATOR - 1L))
                .divide(BigInteger.valueOf(SUPPLY_MARGIN_DENOMINATOR));
        return new StageEnergyBudget(id, firstStage, lastStage, process, logistics, recovery, utility, peak, supply);
    }

    public record PlayerFacingSupply(EnergyCarrier carrier, BigInteger continuousRate, BigInteger bufferAmount) {
        public String continuousRateDisplay() {
            return ComputeTier.formatAmount(continuousRate);
        }

        public String bufferAmountDisplay() {
            return ComputeTier.formatAmount(bufferAmount);
        }

        public String unitKey() {
            return "energy_carrier.ultratech." + carrier.id();
        }
    }
}
