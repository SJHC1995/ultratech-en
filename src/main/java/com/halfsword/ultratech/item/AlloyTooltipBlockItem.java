package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.AlloyMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AlloyTooltipBlockItem extends BlockItem {
    private final AlloyMaterial alloy;

    public AlloyTooltipBlockItem(Block block, Properties properties, AlloyMaterial alloy) {
        super(block, properties);
        this.alloy = alloy;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        AlloyTooltipUtil.append(tooltip, alloy);
    }
}
