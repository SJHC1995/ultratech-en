package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.NativeMetal;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class TooltipBlockItem extends BlockItem {
    private final NativeMetal.MiningTier miningTier;
    private final float hardness;

    public TooltipBlockItem(Block block, Item.Properties properties, NativeMetal.MiningTier miningTier, float hardness) {
        super(block, properties);
        this.miningTier = miningTier;
        this.hardness = hardness;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.mining_level", Component.translatable(miningTier.translationKey()), "", TechTooltip.INFO);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.hardness", String.format(Locale.ROOT, "%.1f", hardness), "", TechTooltip.MUTED);
        TechTooltip.texture16(tooltip);
    }
}
