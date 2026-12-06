package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.CasingFunction;
import com.halfsword.ultratech.content.CasingMaterial;
import com.halfsword.ultratech.content.StructureFrameTier;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class CasingTooltipUtil {
    private CasingTooltipUtil() {
    }

    public static void appendCasing(List<Component> tooltip, CasingMaterial material, CasingFunction function) {
        TechTooltip.category(tooltip, "tooltip.ultratech.casing_material", material.zhName());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.casing_function", function.zhName());
        TechTooltip.note(tooltip, function.featureKey());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.durability", function.durability(material), "", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.resistance", function.resistance(material), "", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.weight", function.weight(material), "kg", TechTooltip.INFO));
    }

    public static void appendFrame(List<Component> tooltip, StructureFrameTier tier) {
        TechTooltip.header(tooltip, "tooltip.ultratech.structure_frame_tier", tier.zhName());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.casing_material", tier.material().zhName());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.durability", tier.durability(), "", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.resistance", tier.resistance(), "", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.weight", tier.weight(), "kg", TechTooltip.INFO));
    }
}
