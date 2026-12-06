package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.TechnicalComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TechnicalComponentTooltipItem extends Item {
    private final TechnicalComponent component;

    public TechnicalComponentTooltipItem(Properties properties, TechnicalComponent component) {
        super(properties);
        this.component = component;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechnicalComponentTooltipUtil.append(tooltip, component);
    }
}
