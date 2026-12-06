package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.TransmissionComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TransmissionTooltipItem extends Item {
    private final TransmissionComponent component;

    public TransmissionTooltipItem(Properties properties, TransmissionComponent component) {
        super(properties);
        this.component = component;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TransmissionTooltipUtil.append(tooltip, component);
    }
}
