package com.halfsword.ultratech.content;

public enum SpaceIndustryTerminalKind {
    SPACE_COMPUTE_LAUNCH("space_compute_station_launch_terminal", "container.ultratech.space_compute_station_launch_terminal", true, StationType.SPACE_COMPUTE),
    SPACE_COMPUTE_MONITOR("space_compute_station_monitor_terminal", "container.ultratech.space_compute_station_monitor_terminal", false, StationType.SPACE_COMPUTE),
    GROUND_TRANSFER_DEPLOY("planet_ground_transfer_station_deploy_terminal", "container.ultratech.planet_ground_transfer_station_deploy_terminal", true, StationType.GROUND_TRANSFER),
    GROUND_TRANSFER_MONITOR("planet_ground_transfer_station_monitor_terminal", "container.ultratech.planet_ground_transfer_station_monitor_terminal", false, StationType.GROUND_TRANSFER),
    ORBIT_TRANSFER_DEPLOY("planet_orbit_transfer_station_deploy_terminal", "container.ultratech.planet_orbit_transfer_station_deploy_terminal", true, StationType.ORBIT_TRANSFER),
    ORBIT_TRANSFER_MONITOR("planet_orbit_transfer_station_monitor_terminal", "container.ultratech.planet_orbit_transfer_station_monitor_terminal", false, StationType.ORBIT_TRANSFER),
    SPACE_COMPUTE_ASSEMBLY("space_compute_station_assembly_terminal", "container.ultratech.space_compute_station_assembly_terminal", true, StationType.SPACE_COMPUTE_ASSEMBLY),
    PROBE_ASSEMBLY("planetary_probe_assembly_terminal", "container.ultratech.planetary_probe_assembly_terminal", true, StationType.PROBE_ASSEMBLY),
    RELAY_ASSEMBLY("relay_signal_station_assembly_terminal", "container.ultratech.relay_signal_station_assembly_terminal", true, StationType.RELAY_ASSEMBLY),
    ASSEMBLY_CLUSTER_DEPLOYMENT("multi_environment_assembly_robot_cluster_deployment_terminal", "container.ultratech.multi_environment_assembly_robot_cluster_deployment_terminal", true, StationType.ASSEMBLY_DEPLOYMENT),
    ASSEMBLY_CLUSTER_MONITOR("multi_environment_assembly_robot_cluster_monitor_terminal", "container.ultratech.multi_environment_assembly_robot_cluster_monitor_terminal", false, StationType.ASSEMBLY_MONITOR),
    VIRTUAL_RESOURCE_CONVERTER("virtual_resource_converter", "container.ultratech.virtual_resource_converter", true, StationType.CONVERTER);

    private final String id;
    private final String titleKey;
    private final boolean deployTerminal;
    private final StationType stationType;

    SpaceIndustryTerminalKind(String id, String titleKey, boolean deployTerminal, StationType stationType) {
        this.id = id;
        this.titleKey = titleKey;
        this.deployTerminal = deployTerminal;
        this.stationType = stationType;
    }

    public String id() {
        return id;
    }

    public String titleKey() {
        return titleKey;
    }

    public boolean deployTerminal() {
        return deployTerminal;
    }

    public StationType stationType() {
        return stationType;
    }

    public enum StationType {
        SPACE_COMPUTE,
        SPACE_COMPUTE_ASSEMBLY,
        PROBE_ASSEMBLY,
        RELAY_ASSEMBLY,
        GROUND_TRANSFER,
        ORBIT_TRANSFER,
        ASSEMBLY_DEPLOYMENT,
        ASSEMBLY_MONITOR,
        CONVERTER
    }
}
