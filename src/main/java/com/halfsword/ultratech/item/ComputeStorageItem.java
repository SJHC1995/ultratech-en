package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.ComputeTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ComputeStorageItem extends Item {
    private final ComputeTier tier;

    public ComputeStorageItem(Properties properties, ComputeTier tier) {
        super(properties);
        this.tier = tier;
    }

    public ComputeTier tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.tier(tooltip, tier.zhName(), tier.stage());
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.storage_capacity",
                ComputeTier.formatCompute(tier.storageCapacity()), "", TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.durability", stack.getMaxDamage() - stack.getDamageValue(), "/" + stack.getMaxDamage(), TechTooltip.SECONDARY);
        TechTooltip.texture32(tooltip);
    }
}
