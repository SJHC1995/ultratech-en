package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class MaterialComponentTooltipUtil {
    private MaterialComponentTooltipUtil() {
    }

    public static void append(List<Component> tooltip, String materialName, String componentName, String stageRange,
                              float hardness, int conductivity) {
        TechTooltip.header(tooltip, "tooltip.ultratech.material_component", materialName, componentName);
        TechTooltip.stageRange(tooltip, stageRange);
        TechTooltip.param(tooltip, TechTooltip.INFO, "tooltip.ultratech.hardness", String.format(Locale.ROOT, "%.1f", hardness));
        TechTooltip.param(tooltip, TechTooltip.SECONDARY, "tooltip.ultratech.conductivity", conductivity);
    }
}
