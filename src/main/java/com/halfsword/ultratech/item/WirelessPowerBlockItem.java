package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.WirelessPowerComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WirelessPowerBlockItem extends BlockItem {
    private final WirelessPowerComponent component;

    public WirelessPowerBlockItem(Block block, Properties properties, WirelessPowerComponent component) {
        super(block, properties);
        this.component = component;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, component.stage());
        TechTooltip.info(tooltip, "tooltip.ultratech.requires_stage", component.stage());
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.transfer_rate", component.transfer(), "FE/t", TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.loss", component.lossPercent(), "%", TechTooltip.SECONDARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.coverage", Component.translatable(component.rangeKey()), "", TechTooltip.INFO);
        TechTooltip.texture32(tooltip);
    }
}
