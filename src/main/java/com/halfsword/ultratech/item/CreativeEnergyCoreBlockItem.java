package com.halfsword.ultratech.item;

import com.halfsword.ultratech.blockentity.CreativeEnergyCoreBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CreativeEnergyCoreBlockItem extends BlockItem {
    public CreativeEnergyCoreBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.creative_energy_core.role").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.ultratech.creative_energy_core.output",
                CreativeEnergyCoreBlockEntity.formatFe(CreativeEnergyCoreBlockEntity.PER_SIDE_OUTPUT)).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.creative_energy_core.extract").withStyle(ChatFormatting.GRAY));
    }
}
