package com.halfsword.ultratech.deployment;

public enum DeploymentType {
    ASSEMBLY_CLUSTER("gui.ultratech.deployment.type.assembly_cluster"),
    SPACE_COMPUTE_STATION("gui.ultratech.deployment.type.space_compute_station"),
    GROUND_TRANSFER_STATION("gui.ultratech.deployment.type.ground_transfer_station"),
    ORBIT_TRANSFER_STATION("gui.ultratech.deployment.type.orbit_transfer_station");

    private final String translationKey;

    DeploymentType(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    public static DeploymentType byOrdinal(int ordinal) {
        DeploymentType[] values = values();
        return values[Math.max(0, Math.min(values.length - 1, ordinal))];
    }
}
