package com.halfsword.ultratech.content;

public enum ConnectorFamily {
    PIPE("pipe_connector", "Pipe Connector", "Pipe Connector"),
    CABLE("cable_connector", "Cable Connector", "Cable Connector"),
    FLUID_COUPLER("fluid_coupler", "Fluid Coupler", "Fluid Coupler");

    private final String suffix;
    private final String enName;
    private final String zhName;

    ConnectorFamily(String suffix, String enName, String zhName) {
        this.suffix = suffix;
        this.enName = enName;
        this.zhName = zhName;
    }

    public String suffix() {
        return suffix;
    }

    public String enName() {
        return enName;
    }

    public String zhName() {
        return zhName;
    }
}
