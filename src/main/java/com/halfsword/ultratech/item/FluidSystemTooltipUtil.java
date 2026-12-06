package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FluidContainerMaterial;
import com.halfsword.ultratech.content.FluidPipeMaterial;
import com.halfsword.ultratech.content.FluidPumpTier;
import com.halfsword.ultratech.content.IndustrialFluid;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class FluidSystemTooltipUtil {
    private FluidSystemTooltipUtil() {
    }

    public static void appendFluid(List<Component> tooltip, IndustrialFluid fluid) {
        TechTooltip.stageText(tooltip, fluid.stageText());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.density", fluid.density(), "kg/m\u00b3", TechTooltip.INFO));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.viscosity", fluid.viscosity(), "mPa\u00b7s", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.boiling_point", fluid.boilingPoint(), "\u00b0C", TechTooltip.ENERGY));
        TechTooltip.param(tooltip, TechTooltip.TIER, "tooltip.ultratech.fluid_corrosiveness",
                Component.translatable("tooltip.ultratech.fluid_corrosiveness." + corrosionKey(fluid.corrosiveness())));
    }

    public static void appendContainer(List<Component> tooltip, IndustrialFluid fluid, FluidContainerMaterial material) {
        appendFluid(tooltip, fluid);
        TechTooltip.param(tooltip, TechTooltip.PRIMARY, "tooltip.ultratech.fluid_container_material", material.zhName());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.capacity", material.capacityMb(), "mB", TechTooltip.INFO));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.pressure", material.pressureRating(), "MPa", TechTooltip.SECONDARY));
    }

    public static void appendPipe(List<Component> tooltip, FluidPipeMaterial material) {
        TechTooltip.category(tooltip, "tooltip.ultratech.fluid_pipe_material", material.zhName());
        TechTooltip.stage(tooltip, material.stage());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.transfer_rate", material.transferRate(), "mB/t", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.pressure", material.pressureRating(), "MPa", TechTooltip.SECONDARY));
    }

    public static void appendPump(List<Component> tooltip, FluidPumpTier tier) {
        TechTooltip.header(tooltip, "tooltip.ultratech.fluid_pump_tier", tier.zhName());
        TechTooltip.stage(tooltip, tier.stage());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.transfer_rate", tier.transferRate(), "mB/t", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.pressure", tier.pressureRating(), "MPa", TechTooltip.SECONDARY));
    }

    private static String corrosionKey(String corrosiveness) {
        return corrosiveness.toLowerCase(Locale.ROOT).replace("-", "_");
    }
}
