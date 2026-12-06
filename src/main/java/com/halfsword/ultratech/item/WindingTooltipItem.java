package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.WindingInsulation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WindingTooltipItem extends Item {
    private final int layers;
    private final WindingInsulation insulation;

    public WindingTooltipItem(Properties properties, int layers, WindingInsulation insulation) {
        super(properties);
        this.layers = layers;
        this.insulation = insulation;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ElectromagneticTooltipUtil.appendWinding(tooltip, layers, insulation);
    }
}
