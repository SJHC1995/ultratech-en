package com.halfsword.ultratech.content;

import java.util.List;

public record PneumaticPipeSpec(
        String id,
        String enName,
        String zhName,
        int stage,
        int transferRate,
        int capacity
) {
    public static final List<PneumaticPipeSpec> SPECS = List.of(
            new PneumaticPipeSpec("steel_compressed_air_pipe", "Steel Compressed Air Pipe", "Steel Compressed Air Pipe", 14, 1_000, 8_000),
            new PneumaticPipeSpec("stainless_compressed_air_pipe", "Stainless Compressed Air Pipe", "Stainless Compressed Air Pipe", 15, 2_000, 12_000),
            new PneumaticPipeSpec("copper_compressed_air_pipe", "Copper Compressed Air Pipe", "Copper Compressed Air Pipe", 15, 1_500, 10_000),
            new PneumaticPipeSpec("aluminum_compressed_air_pipe", "Aluminum Compressed Air Pipe", "Aluminum Compressed Air Pipe", 16, 3_000, 16_000),
            new PneumaticPipeSpec("plastic_compressed_air_pipe", "Plastic Compressed Air Pipe", "Plastic Compressed Air Pipe", 16, 1_200, 8_000)
    );
}
