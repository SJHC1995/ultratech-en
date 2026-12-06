package com.halfsword.ultratech.content;

import java.util.List;

public record HydraulicFitting(String id, String enName, String zhName) {
    public static final List<HydraulicFitting> FITTINGS = List.of(
            fitting("pipe_elbow", "Pipe Elbow", "Pipe Elbow"),
            fitting("pipe_tee", "Pipe Tee", "Pipe Tee"),
            fitting("pipe_reducer", "Pipe Reducer", "Pipe Reducer"),
            fitting("pipe_flange", "Pipe Flange", "Pipe Flange"),
            fitting("flexible_hose_connector", "Flexible Hose Connector", "Flexible Hose Connector"),
            fitting("coarse_filter_cartridge", "Coarse Filter Cartridge", "Coarse Filter Cartridge"),
            fitting("precision_filter_cartridge", "Precision Filter Cartridge", "Precision Filter Cartridge"),
            fitting("micro_filter_cartridge", "Micro Filter Cartridge", "Micro Filter Cartridge")
    );

    private static HydraulicFitting fitting(String id, String enName, String zhName) {
        return new HydraulicFitting(id, enName, zhName);
    }
}
