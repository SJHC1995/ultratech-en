package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.PowerCoreType;
import com.halfsword.ultratech.content.PowerLevel;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class PowerCoreTooltipUtil {
    private PowerCoreTooltipUtil() {
    }

    public static void append(List<Component> tooltip, PowerCoreType type, PowerLevel level) {
        TechTooltip.stageRange(tooltip, type.stageRange());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.power", type.power(level), "FE/t", TechTooltip.ENERGY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.rpm", type.rpm(level), "RPM", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.torque", type.torque(level), "N\u00b7m", TechTooltip.INFO));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.efficiency", type.efficiency(level), "%", TechTooltip.PRIMARY));
    }
}
