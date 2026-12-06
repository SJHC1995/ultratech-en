package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpacecraftNavigationCoreItem extends Item {
    public SpacecraftNavigationCoreItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.spacecraft_navigation_core.role").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.spacecraft_navigation_core.requirement").withStyle(ChatFormatting.GRAY));
        TechTooltip.texture32(tooltip);
    }
}
