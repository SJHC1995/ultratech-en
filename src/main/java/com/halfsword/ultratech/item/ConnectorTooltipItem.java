package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.ConnectorVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ConnectorTooltipItem extends Item {
    private final ConnectorVariant variant;

    public ConnectorTooltipItem(Properties properties, ConnectorVariant variant) {
        super(properties);
        this.variant = variant;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        MechanicalPartTooltipUtil.appendConnector(tooltip, variant);
    }
}
