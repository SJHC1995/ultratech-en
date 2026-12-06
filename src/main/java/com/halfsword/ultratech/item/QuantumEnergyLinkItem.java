package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class QuantumEnergyLinkItem extends Item {
    public QuantumEnergyLinkItem(Properties properties) {
        super(properties.stacksTo(1).fireResistant());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, 22);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.transfer_rate", 80_000, "FE/t", TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.loss", 10, "%", TechTooltip.SECONDARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.coverage", Component.translatable("wireless_range.ultratech.point_to_point"), "", TechTooltip.INFO);
        TechTooltip.info(tooltip, "tooltip.ultratech.quantum_energy_link.desc");
        TechTooltip.texture32(tooltip);
    }
}
