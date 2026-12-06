package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.ChemicalForm;
import com.halfsword.ultratech.content.ChemicalIntermediate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class ChemicalIntermediateItem extends Item {
    public static final String PURITY_TAG = "Purity";

    private final ChemicalIntermediate chemical;
    private final ChemicalForm form;

    public ChemicalIntermediateItem(Properties properties, ChemicalIntermediate chemical, ChemicalForm form) {
        super(properties);
        this.chemical = chemical;
        this.form = form;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        stack.getOrCreateTag().putFloat(PURITY_TAG, 99.5F);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.category(tooltip, "tooltip.ultratech.chemical_form", Component.translatable(form.translationKey()));
        TechTooltip.stage(tooltip, chemical.stage());
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.purity", formatPurity(getPurity(stack)), "%", TechTooltip.PRIMARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.molecular_weight",
                String.format(Locale.ROOT, "%.2f", chemical.molecularWeight()), "g/mol", TechTooltip.SECONDARY));
        TechTooltip.parameter(tooltip, new TooltipParameter("tooltip.ultratech.param.melting_point", chemical.meltingPoint(), "\u00b0C", TechTooltip.ENERGY));
    }

    private static float getPurity(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(PURITY_TAG)) {
            return tag.getFloat(PURITY_TAG);
        }
        return 99.5F;
    }

    private static String formatPurity(float purity) {
        return String.format(Locale.ROOT, "%.1f", Math.max(0.0F, Math.min(100.0F, purity)));
    }
}
