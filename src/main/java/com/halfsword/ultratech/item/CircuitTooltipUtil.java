package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.CircuitComponent;
import com.halfsword.ultratech.content.CircuitTier;
import com.halfsword.ultratech.content.ComputeTier;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class CircuitTooltipUtil {
    private CircuitTooltipUtil() {
    }

    public static void append(List<Component> tooltip, CircuitTier tier, CircuitComponent component) {
        TechTooltip.stage(tooltip, tier.stage());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.compute",
                ComputeTier.formatCompute(tier.gflops()), "", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.power", tier.powerPerTick(), "FE/t", TechTooltip.ENERGY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.process", String.format(Locale.ROOT, "%.1f", tier.processNm()), "nm", TechTooltip.TIER));
        if (component.introducedStage() > tier.stage()) {
            TechTooltip.note(tooltip, "tooltip.ultratech.circuit_future", component.introducedStage());
        }
    }
}
