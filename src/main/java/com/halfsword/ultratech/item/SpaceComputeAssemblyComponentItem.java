package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.SpaceComputeAssemblyComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpaceComputeAssemblyComponentItem extends Item {
    private final SpaceComputeAssemblyComponent component;

    public SpaceComputeAssemblyComponentItem(Properties properties, SpaceComputeAssemblyComponent component) {
        super(properties);
        this.component = component;
    }

    public SpaceComputeAssemblyComponent component() {
        return component;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.space_compute_assembly_component.role").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.space_compute_assembly_component.component", Component.translatable("item.ultratech." + component.id())).withStyle(ChatFormatting.GRAY));
    }
}
