package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.CoilForm;
import com.halfsword.ultratech.content.CoilMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CoilTooltipItem extends Item {
    private final CoilMaterial material;
    private final CoilForm form;

    public CoilTooltipItem(Properties properties, CoilMaterial material, CoilForm form) {
        super(properties);
        this.material = material;
        this.form = form;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ElectromagneticTooltipUtil.appendCoil(tooltip, material, form);
    }
}
