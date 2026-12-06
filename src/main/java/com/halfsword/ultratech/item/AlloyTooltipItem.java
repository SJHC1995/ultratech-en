package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.AlloyMaterial;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AlloyTooltipItem extends Item {
    private final AlloyMaterial alloy;

    public AlloyTooltipItem(Properties properties, AlloyMaterial alloy) {
        super(properties);
        this.alloy = alloy;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        AlloyTooltipUtil.append(tooltip, alloy);
    }
}
