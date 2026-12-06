package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.AlloyComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MaterialComponentBlockItem extends BlockItem {
    private final String materialName;
    private final String stageRange;
    private final float hardness;
    private final int conductivity;

    public MaterialComponentBlockItem(Block block, Properties properties, String materialName,
                                      String stageRange, float hardness, int conductivity) {
        super(block, properties);
        this.materialName = materialName;
        this.stageRange = stageRange;
        this.hardness = hardness;
        this.conductivity = conductivity;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        MaterialComponentTooltipUtil.append(tooltip, materialName, AlloyComponent.BLOCK.zhName(), stageRange, hardness, conductivity);
    }
}
