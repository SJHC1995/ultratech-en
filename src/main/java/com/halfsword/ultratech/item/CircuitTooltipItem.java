package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.CircuitComponent;
import com.halfsword.ultratech.content.CircuitTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CircuitTooltipItem extends Item {
    private final CircuitTier tier;
    private final CircuitComponent component;

    public CircuitTooltipItem(Properties properties, CircuitTier tier, CircuitComponent component) {
        super(properties);
        this.tier = tier;
        this.component = component;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CircuitTooltipUtil.append(tooltip, tier, component);
    }
}
