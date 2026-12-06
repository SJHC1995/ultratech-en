package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.TechnicalComponent;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class TechnicalComponentTooltipUtil {
    private TechnicalComponentTooltipUtil() {
    }

    public static void append(List<Component> tooltip, TechnicalComponent component) {
        TechTooltip.category(tooltip, "tooltip.ultratech.technical_family", Component.translatable("tooltip.ultratech.technical_family." + component.family()));
        TechTooltip.stage(tooltip, component.stage());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.accuracy", component.accuracy(), "", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.response", component.responseTime(), "", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.range", component.workingRange(), "", TechTooltip.INFO));
    }
}
