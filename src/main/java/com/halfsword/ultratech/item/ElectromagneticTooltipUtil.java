package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.CoilForm;
import com.halfsword.ultratech.content.CoilMaterial;
import com.halfsword.ultratech.content.MagneticCoreMaterial;
import com.halfsword.ultratech.content.WindingInsulation;

import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.Locale;

public final class ElectromagneticTooltipUtil {
    private ElectromagneticTooltipUtil() {
    }

    public static void appendCoil(List<Component> tooltip, CoilMaterial material, CoilForm form) {
        TechTooltip.stageText(tooltip, material.stageText());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.coil_material", material.zhName());
        TechTooltip.param(tooltip, TechTooltip.INFO, "tooltip.ultratech.coil_form", form.zhName());
        appendElectromagneticParameters(tooltip,
                material.baseInductance() * form.inductanceMultiplier(),
                material.baseResistance() * form.resistanceMultiplier(),
                material.baseFlux() * form.fluxMultiplier(),
                Math.max(1, material.workingTemperature() + form.temperatureBonus()));
    }

    public static void appendWinding(List<Component> tooltip, int layers, WindingInsulation insulation) {
        TechTooltip.stage(tooltip, insulation.stage());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.winding_layers", layers);
        TechTooltip.param(tooltip, TechTooltip.INFO, "tooltip.ultratech.winding_insulation", insulation.zhName());
        appendElectromagneticParameters(tooltip,
                0.035D * layers * layers,
                0.24D * layers * insulation.resistanceFactor(),
                0.08D * layers,
                insulation.maxTemperature());
    }

    public static void appendMagneticCore(List<Component> tooltip, MagneticCoreMaterial material) {
        TechTooltip.stage(tooltip, material.stage());
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.magnetic_core_material", material.zhName());
        appendElectromagneticParameters(tooltip,
                material.baseInductance(),
                material.baseResistance(),
                material.baseFlux(),
                material.workingTemperature());
    }

    private static void appendElectromagneticParameters(List<Component> tooltip, double inductance, double resistance, double flux, int temperature) {
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.inductance", format(inductance), "H", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.resistance_ohm", format(resistance), "\u03a9", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.flux", format(flux), "Wb", TechTooltip.INFO));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.temperature", temperature, "K", TechTooltip.ENERGY));
    }

    private static String format(double value) {
        if (value >= 10.0D) {
            return String.format(Locale.ROOT, "%.1f", value);
        }
        if (value >= 1.0D) {
            return String.format(Locale.ROOT, "%.2f", value);
        }
        return String.format(Locale.ROOT, "%.4f", value);
    }
}
