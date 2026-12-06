package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.FastenerMaterial;
import com.halfsword.ultratech.content.FastenerType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FastenerTooltipItem extends Item {
    private final FastenerMaterial material;
    private final FastenerType type;

    public FastenerTooltipItem(Properties properties, FastenerMaterial material, FastenerType type) {
        super(properties);
        this.material = material;
        this.type = type;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        MechanicalPartTooltipUtil.appendFastener(tooltip, material, type);
    }
}
