package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.AlloyComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MaterialComponentTooltipItem extends Item {
    private final String materialName;
    private final AlloyComponent component;
    private final String stageRange;
    private final float hardness;
    private final int conductivity;

    public MaterialComponentTooltipItem(Properties properties, String materialName, AlloyComponent component,
                                        String stageRange, float hardness, int conductivity) {
        super(properties);
        this.materialName = materialName;
        this.component = component;
        this.stageRange = stageRange;
        this.hardness = hardness;
        this.conductivity = conductivity;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        MaterialComponentTooltipUtil.append(tooltip, materialName, component.zhName(), stageRange, hardness, conductivity);
    }
}
