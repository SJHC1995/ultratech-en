package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.AlloyMaterial;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class AlloyTooltipUtil {
    private AlloyTooltipUtil() {
    }

    public static void append(List<Component> tooltip, AlloyMaterial alloy) {
        TechTooltip.stageRange(tooltip, alloy.stageRange());
        TechTooltip.param(tooltip, TechTooltip.INFO, "tooltip.ultratech.hardness",
                String.format(Locale.ROOT, "%.1f", alloy.hardness()));
        TechTooltip.param(tooltip, TechTooltip.SECONDARY, "tooltip.ultratech.conductivity", alloy.conductivity());
    }
}
