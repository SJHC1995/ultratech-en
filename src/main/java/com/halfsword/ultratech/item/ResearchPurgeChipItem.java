package com.halfsword.ultratech.item;

import com.halfsword.ultratech.research.PlayerResearchSavedData;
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

public class ResearchPurgeChipItem extends Item {
    public ResearchPurgeChipItem(Properties properties) {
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
        if (research.unlockedStage() <= 0 && research.computeStored().signum() <= 0) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.research_purge_chip.no_research"), true);
            return InteractionResultHolder.fail(stack);
        }

        int oldStage = research.unlockedStage();
        research.setUnlockedStage(0);
        research.setComputeStored(BigInteger.ZERO);
        savedData.setDirty();
        if (!serverPlayer.getAbilities().instabuild) {
            stack.shrink(1);
        }
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.research_purge_chip.cleared", oldStage), true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.research_purge_chip.role").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.ultratech.research_purge_chip.effect").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.ultratech.research_purge_chip.warning").withStyle(ChatFormatting.GOLD));
        TechTooltip.texture32(tooltip);
    }
}
