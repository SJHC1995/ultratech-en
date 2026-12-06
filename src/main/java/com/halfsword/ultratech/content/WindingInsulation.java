package com.halfsword.ultratech.content;

import java.util.List;

public record WindingInsulation(
        String id,
        String enName,
        String zhName,
        int stage,
        int maxTemperature,
        double resistanceFactor,
        int color
) {
    public static final int MIN_LAYERS = 1;
    public static final int MAX_LAYERS = 16;

    public static final List<WindingInsulation> INSULATIONS = List.of(
            insulation("enamel", "Enamel", "Enamel", 4, 395, 1.00, 0xB35A2A),
            insulation("polyester", "Polyester", "Polyester", 6, 430, 0.94, 0x5AA7FF),
            insulation("polyimide", "Polyimide", "Polyimide", 9, 510, 0.88, 0xD68B22),
            insulation("mica", "Mica", "Mica", 11, 620, 0.82, 0xD8CFAE),
            insulation("ceramic", "Ceramic", "Ceramic", 13, 760, 0.76, 0xE9E8DE),
            insulation("glass", "Glass", "Glass", 15, 680, 0.78, 0x9EEBFF),
            insulation("teflon", "Teflon", "Teflon", 17, 540, 0.72, 0xF4FFFF),
            insulation("peek", "PEEK", "PEEK", 19, 600, 0.68, 0xC7B072),
            insulation("pps", "PPS", "PPS", 20, 575, 0.66, 0x8F9AA8),
            insulation("pei", "PEI", "PEI", 21, 590, 0.64, 0xD18C42),
            insulation("lcp", "LCP", "LCP", 22, 610, 0.60, 0xCE6DFF),
            insulation("pai", "PAI", "PAI", 23, 640, 0.56, 0xFF6D8F)
    );

    public String itemName(int layers) {
        return "layer_" + layers + "_" + id + "_winding";
    }

    private static WindingInsulation insulation(String id, String enName, String zhName, int stage,
                                                int maxTemperature, double resistanceFactor, int color) {
        return new WindingInsulation(id, enName, zhName, stage, maxTemperature, resistanceFactor, color);
    }
}
