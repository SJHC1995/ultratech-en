package com.halfsword.ultratech.item;

import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.content.UltraResearchCatalog;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.List;

public class CreativeResearchUnlockerItem extends Item {
    public CreativeResearchUnlockerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(serverPlayer.getUUID());
        research.setUnlockedStage(30);
        research.unlockAllBlueprints(UltraResearchCatalog.researchEntries().stream()
                .filter(entry -> !entry.stageMachine())
                .map(UltraResearchCatalog.ResearchEntry::id)
                .toList());
        research.setComputeStored(BigInteger.ZERO);
        savedData.setDirty();
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.creative_research_unlocker.success"), true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.creative_research_unlocker.role").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.ultratech.creative_research_unlocker.effect").withStyle(ChatFormatting.AQUA));
        TechTooltip.texture32(tooltip);
    }
}
