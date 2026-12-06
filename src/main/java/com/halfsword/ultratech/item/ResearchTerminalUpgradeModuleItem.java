package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.ComputeTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ResearchTerminalUpgradeModuleItem extends Item {
    private final ComputeTier tier;

    public ResearchTerminalUpgradeModuleItem(Properties properties, ComputeTier tier) {
        super(properties);
        this.tier = tier;
    }

    public ComputeTier tier() {
        return tier;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return tier.stage() >= 25;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.research_terminal_upgrade_module.role", tier.zhName()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.research_terminal_upgrade_module.cap", tier.stage()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.research_terminal_upgrade_module.use").withStyle(ChatFormatting.GREEN));
        TechTooltip.texture32(tooltip);
    }
}
