package com.halfsword.ultratech.superconducting;

public enum SuperconductingLinkKind {
    CRYOGENIC_PIPE("cryogenic_pipe", "Cryogenic Pipe", "Cryogenic Pipe"),
    MAGNETIC_FIELD_CONDUCTOR("magnetic_field_conductor", "Magnetic Field Conductor", "Magnetic Field Conductor"),
    SUPERCONDUCTING_BUSBAR("superconducting_busbar", "Superconducting Busbar", "Superconducting Busbar");

    private final String id;
    private final String enName;
    private final String zhName;

    SuperconductingLinkKind(String id, String enName, String zhName) {
        this.id = id;
        this.enName = enName;
        this.zhName = zhName;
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
}
