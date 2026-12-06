package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class KnowledgeBookFragmentItem extends Item {
    private final int stage;
    private final int piece;

    public KnowledgeBookFragmentItem(Properties properties, int stage) {
        this(properties, stage, 1);
    }

    public KnowledgeBookFragmentItem(Properties properties, int stage, int piece) {
        super(properties);
        this.stage = Math.max(1, Math.min(4, stage));
        this.piece = Math.max(1, Math.min(8, piece));
    }

    public int stage() {
        return stage;
    }

    public int piece() {
        return piece;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, stage);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.page", piece + "/8", "", TechTooltip.PRIMARY);
        TechTooltip.info(tooltip, "tooltip.ultratech.knowledge_fragment.source");
        TechTooltip.info(tooltip, "tooltip.ultratech.knowledge_fragment.use", stage);
        TechTooltip.texture32(tooltip);
    }
}
