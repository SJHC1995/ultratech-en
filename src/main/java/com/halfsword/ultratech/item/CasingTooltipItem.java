package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.CasingFunction;
import com.halfsword.ultratech.content.CasingMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CasingTooltipItem extends Item {
    private final CasingMaterial material;
    private final CasingFunction function;

    public CasingTooltipItem(Properties properties, CasingMaterial material, CasingFunction function) {
        super(properties);
        this.material = material;
        this.function = function;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CasingTooltipUtil.appendCasing(tooltip, material, function);
    }
}
