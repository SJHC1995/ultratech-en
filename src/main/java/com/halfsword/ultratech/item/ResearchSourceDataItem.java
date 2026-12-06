package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ResearchSourceDataItem extends Item {
    private final String sourceKey;
    private final int minStage;

    public ResearchSourceDataItem(Properties properties, String sourceKey, int minStage) {
        super(properties);
        this.sourceKey = sourceKey;
        this.minStage = minStage;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, minStage);
        TechTooltip.info(tooltip, sourceKey);
        TechTooltip.info(tooltip, "tooltip.ultratech.research_source_data.scanner");
        TechTooltip.texture32(tooltip);
    }
}
