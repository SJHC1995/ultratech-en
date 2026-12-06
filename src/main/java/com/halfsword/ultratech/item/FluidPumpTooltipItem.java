package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FluidPumpTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FluidPumpTooltipItem extends Item {
    private final FluidPumpTier tier;

    public FluidPumpTooltipItem(Properties properties, FluidPumpTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        FluidSystemTooltipUtil.appendPump(tooltip, tier);
    }
}
