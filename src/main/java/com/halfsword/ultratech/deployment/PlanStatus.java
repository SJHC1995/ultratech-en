package com.halfsword.ultratech.deployment;

public enum PlanStatus {
    DRAFT("gui.ultratech.deployment.status.draft"),
    PENDING("gui.ultratech.deployment.status.pending"),
    ACTIVE("gui.ultratech.deployment.status.active"),
    PAUSED("gui.ultratech.deployment.status.paused"),
    COMPLETED("gui.ultratech.deployment.status.completed"),
    CANCELLED("gui.ultratech.deployment.status.cancelled");

    private final String translationKey;

    PlanStatus(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    public static PlanStatus byOrdinal(int ordinal) {
        PlanStatus[] values = values();
        return values[Math.max(0, Math.min(values.length - 1, ordinal))];
    }
}
