package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.StructureFrameTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StructureFrameTooltipItem extends Item {
    private final StructureFrameTier tier;

    public StructureFrameTooltipItem(Properties properties, StructureFrameTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CasingTooltipUtil.appendFrame(tooltip, tier);
    }
}
