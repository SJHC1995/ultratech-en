package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.PowerCoreType;
import com.halfsword.ultratech.content.PowerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PowerCoreTooltipItem extends Item {
    private final PowerCoreType type;
    private final PowerLevel level;

    public PowerCoreTooltipItem(Properties properties, PowerCoreType type, PowerLevel level) {
        super(properties);
        this.type = type;
        this.level = level;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level levelContext, List<Component> tooltip, TooltipFlag flag) {
        PowerCoreTooltipUtil.append(tooltip, type, level);
    }
}
