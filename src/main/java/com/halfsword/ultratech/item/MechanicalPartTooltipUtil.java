package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.ConnectorVariant;
import com.halfsword.ultratech.content.FastenerMaterial;
import com.halfsword.ultratech.content.FastenerType;
import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.SealMaterial;

import net.minecraft.network.chat.Component;
import java.util.List;

public final class MechanicalPartTooltipUtil {
    private MechanicalPartTooltipUtil() {
    }

    public static void appendFastener(List<Component> tooltip, FastenerMaterial material, FastenerType type) {
        TechTooltip.stageText(tooltip, material.stageText());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.fastener_material", material.zhName());
        TechTooltip.param(tooltip, TechTooltip.INFO, "tooltip.ultratech.fastener_type", type.zhName());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.strength", Math.round(material.baseStrengthMpa() * type.strengthMultiplier()), "MPa", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.corrosion", material.corrosionGrade() + type.corrosionBonus(), "", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.temperature", material.minTemperature() + "-" + (material.maxTemperature() + type.temperatureBonus()), "K", TechTooltip.ENERGY));
    }

    public static void appendSeal(List<Component> tooltip, SealMaterial material, PressureLevel pressureLevel) {
        TechTooltip.stageText(tooltip, material.stageText());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.seal_material", material.zhName());
        TechTooltip.param(tooltip, TechTooltip.INFO, "tooltip.ultratech.pressure_level", pressureLevel.zhName());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.strength", Math.round(material.baseStrengthMpa() * pressureLevel.strengthMultiplier()), "MPa", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.corrosion", material.corrosionGrade() + pressureLevel.corrosionBonus(), "", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.temperature", material.minTemperature() + "-" + (material.maxTemperature() + pressureLevel.temperatureBonus()), "K", TechTooltip.ENERGY));
    }

    public static void appendConnector(List<Component> tooltip, ConnectorVariant variant) {
        TechTooltip.stage(tooltip, variant.tier());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.connector_family", variant.family().zhName());
        TechTooltip.param(tooltip, TechTooltip.INFO, "tooltip.ultratech.connector_variant", variant.zhName());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.strength", variant.strengthMpa(), "MPa", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.corrosion", variant.corrosionGrade(), "", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.temperature", variant.minTemperature() + "-" + variant.maxTemperature(), "K", TechTooltip.ENERGY));
    }
}
