package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.EndgameTechMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class EndgameTechMaterialItem extends Item {
    private final EndgameTechMaterial material;

    public EndgameTechMaterialItem(Properties properties, EndgameTechMaterial material) {
        super(properties);
        this.material = material;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stageRange(tooltip, material.stageRange());
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.energy_density", material.energyDensity(), "FE/mm^3", TechTooltip.ENERGY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.hardness", String.format(Locale.ROOT, "%.2f", material.hardness()), "", TechTooltip.SECONDARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.rarity", Component.translatable("endgame_rarity.ultratech." + material.series()), "", TechTooltip.SPECIAL);
        TechTooltip.texture32(tooltip);
    }
}
