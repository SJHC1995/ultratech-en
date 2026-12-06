package com.halfsword.ultratech.content;

/**
 * A deliberately isolated content family.  These entries must never become
 * ingredients of the existing technology- or magic-fusion catalogues.
 */
public enum FusionProductCategory {
    ESSENCE_CROP("essence_crop", "Essence / Crop Fusion", "Essence / Crop Fusion"),
    SINGULARITY_TERMINAL("singularity_terminal", "Singularity / Terminal Fusion", "Singularity / Terminal Fusion"),
    WORKTABLE_COMPONENT("worktable_component", "Large Worktable Component", "Large Worktable Component"),
    CROSS_MOD_PROCESS("cross_mod_process", "Cross-mod Process Material", "Cross-mod Process Material"),
    MACHINE_DEVICE("machine_device", "Fusion Machine / Device", "Fusion Machine / Device"),
    CONSUMABLE_CATALYST("consumable_catalyst", "Fusion Consumable / Catalyst", "Fusion Consumable / Catalyst");

    private final String id;
    private final String english;
    private final String chinese;

    FusionProductCategory(String id, String english, String chinese) {
        this.id = id;
        this.english = english;
        this.chinese = chinese;
    }

    public String id() {
        return id;
    }

    public String english() {
        return english;
    }

    public String chinese() {
        return chinese;
    }
}
