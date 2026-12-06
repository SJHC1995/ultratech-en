package com.halfsword.ultratech.content;

public enum PowerLevel {
    MICRO("micro", "Micro", "Micro", 1, 1.00F),
    SMALL("small", "Small", "Small", 2, 1.03F),
    MEDIUM("medium", "Medium", "Medium", 4, 1.06F),
    LARGE("large", "Large", "Large", 8, 1.10F),
    GIANT("giant", "Giant", "Giant", 16, 1.15F),
    SINGULARITY("singularity", "Singularity", "Singularity", 64, 1.25F);

    private final String id;
    private final String enName;
    private final String zhName;
    private final int multiplier;
    private final float efficiencyMultiplier;

    PowerLevel(String id, String enName, String zhName, int multiplier, float efficiencyMultiplier) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
        this.multiplier = multiplier;
        this.efficiencyMultiplier = efficiencyMultiplier;
    }

    public String id() {
        return id;
    }

    public String enName() {
        return enName;
    }

    public String zhName() {
        return zhName;
    }

    public int multiplier() {
        return multiplier;
    }

    public float efficiencyMultiplier() {
        return efficiencyMultiplier;
    }
}
