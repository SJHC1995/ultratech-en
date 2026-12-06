package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.TechTreeStage;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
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

import java.util.List;

public class ResearchDataItem extends Item {
    private final TechTreeStage stage;

    public ResearchDataItem(Properties properties, TechTreeStage stage) {
        super(properties);
        this.stage = stage;
    }

    public TechTreeStage stage() {
        return stage;
    }

    /**
     * Research data is a player-bound construction certificate rather than a
     * consumable material. Recipes retain the certificate so a completed
     * research stage remains usable for replacement machines and recovery.
     */
    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copy();
    }

    public static void grantTo(ServerPlayer player, int stage) {
        if (stage < 1 || stage > 30 || !ModItems.RESEARCH_DATA_ITEMS.containsKey(stage)) {
            return;
        }
        ItemStack certificate = new ItemStack(ModItems.RESEARCH_DATA_ITEMS.get(stage).get());
        if (!player.getInventory().add(certificate)) {
            player.drop(certificate, false);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(serverPlayer.getUUID());
        int currentStage = research.unlockedStage();
        int targetStage = stage.stage();
        if (targetStage <= 4) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.research_data.needs_wooden_table", targetStage), true);
            return InteractionResultHolder.fail(stack);
        }
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.research_data.needs_scanner_terminal", targetStage), true);
        return InteractionResultHolder.fail(stack);
        /*
        if (targetStage <= currentStage) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.research_data.already_learned", targetStage), true);
            return InteractionResultHolder.success(stack);
        }
        if (targetStage != currentStage + 1) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.research_data.need_previous", currentStage + 1), true);
            return InteractionResultHolder.fail(stack);
        }

        research.setUnlockedStage(targetStage);
        savedData.setDirty();
        if (!serverPlayer.getAbilities().instabuild) {
            stack.shrink(1);
        }
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.research_data.learned", targetStage), true);
        return InteractionResultHolder.success(stack);
        */
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, stage.stage());
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.research_cost", stage.researchCost(), stage.computeUnit(), TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.cumulative_research", stage.cumulativeResearchCost(), stage.computeUnit(), TechTooltip.SECONDARY);
        TechTooltip.info(tooltip, "tooltip.ultratech.research_data.unlock", stage.stage());
        TechTooltip.info(tooltip, "tooltip.ultratech.research_data.right_click_learn", stage.stage());
        TechTooltip.texture32(tooltip);
    }
}
