package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.SpaceSuitTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpaceSuitArmorItem extends ArmorItem {
    private final SpaceSuitTier tier;

    public SpaceSuitArmorItem(ArmorMaterial material, Type type, Properties properties, SpaceSuitTier tier) {
        super(material, type, properties);
        this.tier = tier;
    }

    public SpaceSuitTier tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.space_suit.tier", tier.level(),
                Component.translatable("tooltip.ultratech.space_suit.tier_name." + tier.id())).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.space_suit.temperature", tier.temperatureLimit()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.space_suit.pressure", tier.pressureLimit()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.space_suit.radiation", tier.radiationShieldPercent()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(tier.corrosionImmune()
                ? "tooltip.ultratech.space_suit.corrosion_yes"
                : "tooltip.ultratech.space_suit.corrosion_no").withStyle(tier.corrosionImmune() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
    }
}
