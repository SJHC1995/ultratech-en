package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.GearGroupTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GearGroupItem extends Item {
    private final GearGroupTier tier;

    public GearGroupItem(Properties properties, GearGroupTier tier) {
        super(properties);
        this.tier = tier;
    }

    public GearGroupTier tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, tier.stage());
        TechTooltip.info(tooltip, "tooltip.ultratech.gear_group.role");
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.durability", stack.getMaxDamage() - stack.getDamageValue(), "/" + stack.getMaxDamage(), TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.ratio", String.format(java.util.Locale.ROOT, "%.2f", tier.maxRatioHundredths() / 100.0D), "x", TechTooltip.INFO);
        tooltip.add(Component.translatable("tooltip.ultratech.gear_group.consume").withStyle(ChatFormatting.GRAY));
    }
}
