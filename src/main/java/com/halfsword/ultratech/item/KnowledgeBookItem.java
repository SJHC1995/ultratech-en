package com.halfsword.ultratech.item;

import com.halfsword.ultratech.research.EarlyKnowledgeCatalog;
import com.halfsword.ultratech.research.EarlyResearchProgression;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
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
import java.util.Optional;

public class KnowledgeBookItem extends Item {
    private static final String TAG_KNOWLEDGE_ID = "KnowledgeId";

    public KnowledgeBookItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(EarlyKnowledgeCatalog.KnowledgeEntry entry) {
        ItemStack stack = new ItemStack(com.halfsword.ultratech.registry.ModItems.KNOWLEDGE_BOOK.get());
        stack.getOrCreateTag().putString(TAG_KNOWLEDGE_ID, entry.id());
        return stack;
    }

    public static Optional<EarlyKnowledgeCatalog.KnowledgeEntry> entry(ItemStack stack) {
        if (!(stack.getItem() instanceof KnowledgeBookItem) || !stack.hasTag()) {
            return Optional.empty();
        }
        CompoundTag tag = stack.getTag();
        return tag == null ? Optional.empty() : EarlyKnowledgeCatalog.byId(tag.getString(TAG_KNOWLEDGE_ID));
    }

    @Override
    public Component getName(ItemStack stack) {
        return entry(stack)
                .<Component>map(value -> Component.translatable("item.ultratech.knowledge_book.named",
                        Component.translatable(value.translationKey())))
                .orElseGet(() -> super.getName(stack));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return entry(stack).isPresent();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        Optional<EarlyKnowledgeCatalog.KnowledgeEntry> entry = entry(stack);
        if (entry.isEmpty()) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.knowledge_book.invalid"), true);
            return InteractionResultHolder.fail(stack);
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(serverPlayer.getUUID());
        if (!research.unlockKnowledge(entry.get().id())) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.knowledge_book.already_learned",
                    Component.translatable(entry.get().translationKey())), true);
            return InteractionResultHolder.fail(stack);
        }

        int newlyOpenedStages = EarlyResearchProgression.unlockEligibleStages(serverPlayer, research);
        savedData.setDirty();
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.knowledge_book.learned",
                Component.translatable(entry.get().translationKey())), false);
        if (newlyOpenedStages > 0) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "message.ultratech.knowledge_book.early_research_opened", research.unlockedStage()), true);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Optional<EarlyKnowledgeCatalog.KnowledgeEntry> entry = entry(stack);
        if (entry.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.ultratech.knowledge_book.invalid").withStyle(ChatFormatting.RED));
            return;
        }
        TechTooltip.stage(tooltip, entry.get().stage());
        tooltip.add(Component.translatable("tooltip.ultratech.knowledge_book.topic",
                Component.translatable(entry.get().translationKey())).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.knowledge_book.use").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.ultratech.knowledge_book.scan").withStyle(ChatFormatting.LIGHT_PURPLE));
        TechTooltip.texture32(tooltip);
    }
}
