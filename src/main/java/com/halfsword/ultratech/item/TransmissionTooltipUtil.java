package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.TransmissionComponent;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class TransmissionTooltipUtil {
    private TransmissionTooltipUtil() {
    }

    public static void append(List<Component> tooltip, TransmissionComponent component) {
        TechTooltip.category(tooltip, "tooltip.ultratech.transmission_category", component.category().zhName());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.efficiency", component.efficiency(), "%", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.max_torque", component.maxTorque(), "N\u00b7m", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.lifespan", component.lifespan(), "h", TechTooltip.INFO));
    }
}
