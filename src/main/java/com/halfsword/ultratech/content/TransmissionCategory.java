package com.halfsword.ultratech.content;

public enum TransmissionCategory {
    SHAFT("shaft", "Shaft", "Shaft"),
    BEARING("bearing", "Bearing", "Bearing"),
    GEARBOX("gearbox", "Gearbox", "Mechanical Gearbox"),
    BELT("belt", "Belt", "Belt"),
    CHAIN("chain", "Chain", "Chain"),
    COUPLING("coupling", "Coupling", "Coupling"),
    CLUTCH("clutch", "Clutch", "Clutch"),
    TRANSMISSION("transmission", "Transmission", "Transmission");

    private final String id;
    private final String enName;
    private final String zhName;

    TransmissionCategory(String id, String enName, String zhName) {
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
