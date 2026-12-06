package com.halfsword.ultratech.content;

import java.util.List;

public enum MiningRobotKind {
    SOLID("solid", "tooltip.ultratech.mining_robot.kind.solid", 0),
    LIQUID("liquid", "tooltip.ultratech.mining_robot.kind.liquid", 1),
    GAS("gas", "tooltip.ultratech.mining_robot.kind.gas", 2);

    public static final List<MiningRobotKind> VALUES = List.of(values());

    private final String id;
    private final String nameKey;
    private final int index;

    MiningRobotKind(String id, String nameKey, int index) {
        this.id = id;
        this.nameKey = nameKey;
        this.index = index;
    }

    public String id() {
        return id;
    }

    public String nameKey() {
        return nameKey;
    }

    public int index() {
        return index;
    }

    public String itemName(int tier) {
        return "tier" + Math.max(1, Math.min(7, tier)) + "_" + id + "_mining_robot";
    }

    public static MiningRobotKind byIndex(int index) {
        return VALUES.get(Math.max(0, Math.min(VALUES.size() - 1, index)));
    }
}
