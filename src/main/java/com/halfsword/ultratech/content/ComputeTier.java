package com.halfsword.ultratech.content;

import java.math.BigInteger;
import java.util.List;

public record ComputeTier(
        String id,
        String enName,
        String zhName,
        int stage,
        BigInteger productionPerTick,
        BigInteger storageCapacity,
        int fePerTick,
        int color,
        String coolingKey
) {
    public String processorItemName() {
        return id + "_compute_processor";
    }

    public String storageItemName() {
        return id + "_compute_storage";
    }

    public String computeUnit() {
        return ComputeUnit.unitForStage(stage);
    }

    private static final long TIER_MULTIPLIER = 10_000L;
    public static final BigInteger RESEARCH_COST_MULTIPLIER = BigInteger.ONE;

    public static final List<ComputeTier> TIERS = List.of(
            tier("basic", "Basic", "Basic", 5, 0, "4000000000", 20, 0x57D36A),
            tier("advanced", "Advanced", "Advanced", 9, 1, "64000000000", 80, 0x4AA3FF),
            tier("elite", "Elite", "Elite", 13, 2, "2000000000000", 320, 0xB865FF),
            tier("ultimate", "Ultimate", "Ultimate", 17, 3, "64000000000000", 1_200, 0xFFB342),
            tier("singularity", "Singularity", "Singularity", 21, 4, "2000000000000000", 4_800, 0xF2F2FF),
            tier("spacetime", "Spacetime", "Spacetime", 25, 5, "64000000000000000", 19_200, 0x6D7BFF),
            tier("cosmic", "Cosmic", "Cosmic", 28, 6, "2000000000000000000", 76_800, 0xFFD36A),
            tier("nihility", "Nihility", "Nihility", 30, 7, "64000000000000000000", 307_000, 0xFFFFFF)
    );

    public static ComputeTier byId(String id) {
        return TIERS.stream().filter(tier -> tier.id().equals(id)).findFirst().orElse(TIERS.get(0));
    }

    public static int indexOf(ComputeTier tier) {
        return Math.max(0, TIERS.indexOf(tier));
    }

    public static ComputeTier byIndex(int index) {
        return TIERS.get(Math.max(0, Math.min(TIERS.size() - 1, index)));
    }

    private static ComputeTier tier(String id, String enName, String zhName, int stage, int tierIndex,
                                    String productionPerTick, int fePerTick, int color) {
        return new ComputeTier(id, enName, zhName, stage, new BigInteger(productionPerTick),
                scaled(1_000_000L, tierIndex), fePerTick, color,
                "tooltip.ultratech.compute.cooling." + id);
    }

    private static BigInteger scaled(long base, int tierIndex) {
        return BigInteger.valueOf(base).multiply(BigInteger.valueOf(TIER_MULTIPLIER).pow(tierIndex));
    }

    public BigInteger energyCostPerTick() {
        return BigInteger.valueOf(fePerTick);
    }

    public BigInteger effectiveResearchPerTick() {
        return productionPerTick;
    }

    public int maxComponentDurability() {
        int index = indexOf(this) + 1;
        return Math.max(1024, 4096 * index * index);
    }

    public static String formatAmount(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0";
        }
        BigInteger thousand = BigInteger.valueOf(1000L);
        String[] suffixes = {"", "K", "M", "B", "T", "P", "E", "Z", "Y", "R", "Q"};
        int group = 0;
        BigInteger divisor = BigInteger.ONE;
        while (value.compareTo(divisor.multiply(thousand)) >= 0 && group < suffixes.length - 1) {
            divisor = divisor.multiply(thousand);
            group++;
        }
        if (group == 0) {
            return value.toString();
        }
        BigInteger scaled = value.multiply(BigInteger.valueOf(10L)).divide(divisor);
        BigInteger whole = scaled.divide(BigInteger.TEN);
        BigInteger decimal = scaled.remainder(BigInteger.TEN);
        if (whole.compareTo(BigInteger.valueOf(100L)) >= 0 || decimal.signum() == 0) {
            return whole + suffixes[group];
        }
        return whole + "." + decimal + suffixes[group];
    }

    public static String formatCompute(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0 FloPS";
        }
        BigInteger thousand = BigInteger.valueOf(1_000L);
        String[] prefixes = {"", "K", "M", "G", "T", "P", "E"};
        int group = 0;
        BigInteger divisor = BigInteger.ONE;
        while (value.compareTo(divisor.multiply(thousand)) >= 0 && group < prefixes.length - 1) {
            divisor = divisor.multiply(thousand);
            group++;
        }
        if (group == 0) {
            return value + " FloPS";
        }
        BigInteger scaledTenths = value.multiply(BigInteger.TEN).divide(divisor);
        BigInteger whole = scaledTenths.divide(BigInteger.TEN);
        BigInteger decimal = scaledTenths.remainder(BigInteger.TEN);
        if (whole.compareTo(BigInteger.valueOf(100L)) >= 0 || decimal.signum() == 0) {
            return whole + prefixes[group] + " FloPS";
        }
        return whole + "." + decimal + prefixes[group] + " FloPS";
    }
}
