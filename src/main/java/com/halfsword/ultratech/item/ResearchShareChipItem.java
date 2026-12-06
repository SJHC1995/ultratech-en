package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.TechTreeStage;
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

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

public class ResearchShareChipItem extends Item {
    private static final String TAG_SHARED_STAGE = "SharedStage";
    private static final String TAG_OWNER_UUID = "OwnerUUID";
    private static final String TAG_OWNER_NAME = "OwnerName";

    public ResearchShareChipItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return hasSharedStage(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        if (hasSharedStage(stack)) {
            return applySharedResearch(serverLevel, serverPlayer, stack);
        }
        return encodeSharedResearch(serverLevel, serverPlayer, hand, stack);
    }

    private InteractionResultHolder<ItemStack> encodeSharedResearch(ServerLevel level, ServerPlayer player, InteractionHand hand, ItemStack stack) {
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(level.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        int currentStage = research.unlockedStage();
        if (currentStage < 6) {
            player.displayClientMessage(Component.translatable("message.ultratech.research_share_chip.need_stage"), true);
            return InteractionResultHolder.fail(stack);
        }

        int sharedStage = currentStage - 5;
        ItemStack encoded = new ItemStack(this);
        writeSharedStage(encoded, sharedStage, player.getUUID(), player.getGameProfile().getName());
        research.setUnlockedStage(currentStage - 1);
        research.setComputeStored(BigInteger.ZERO);
        savedData.setDirty();

        if (stack.getCount() == 1) {
            player.setItemInHand(hand, encoded);
        } else {
            stack.shrink(1);
            if (!player.getInventory().add(encoded)) {
                player.drop(encoded, false);
            }
        }
        player.displayClientMessage(Component.translatable("message.ultratech.research_share_chip.encoded", sharedStage), true);
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    private InteractionResultHolder<ItemStack> applySharedResearch(ServerLevel level, ServerPlayer player, ItemStack stack) {
        int sharedStage = getSharedStage(stack);
        if (sharedStage < 1) {
            player.displayClientMessage(Component.translatable("message.ultratech.research_share_chip.invalid"), true);
            return InteractionResultHolder.fail(stack);
        }

        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(level.getServer());
        PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
        if (research.unlockedStage() >= sharedStage) {
            player.displayClientMessage(Component.translatable("message.ultratech.research_share_chip.already_learned", sharedStage), true);
            return InteractionResultHolder.fail(stack);
        }

        research.setUnlockedStage(sharedStage);
        research.setComputeStored(BigInteger.ZERO);
        savedData.setDirty();
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.displayClientMessage(Component.translatable("message.ultratech.research_share_chip.received", sharedStage), true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (hasSharedStage(stack)) {
            int stage = getSharedStage(stack);
            String owner = getOwnerName(stack);
            tooltip.add(Component.translatable("tooltip.ultratech.research_share_chip.encoded", stage).withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.ultratech.research_share_chip.owner", owner).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.ultratech.research_share_chip.apply").withStyle(ChatFormatting.GREEN));
            if (stage >= 1) {
                TechTreeStage treeStage = TechTreeStage.byStage(stage);
                tooltip.add(Component.translatable("tooltip.ultratech.research_share_chip.stage_name", treeStage.zhName()).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.ultratech.research_share_chip.blank").withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.translatable("tooltip.ultratech.research_share_chip.encode_rule").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tooltip.ultratech.research_share_chip.cost").withStyle(ChatFormatting.RED));
        }
        TechTooltip.texture32(tooltip);
    }

    private static boolean hasSharedStage(ItemStack stack) {
        return stack.hasTag() && stack.getOrCreateTag().contains(TAG_SHARED_STAGE);
    }

    private static int getSharedStage(ItemStack stack) {
        return stack.hasTag() ? Math.max(0, Math.min(29, stack.getOrCreateTag().getInt(TAG_SHARED_STAGE))) : 0;
    }

    private static void writeSharedStage(ItemStack stack, int sharedStage, UUID owner, String ownerName) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(TAG_SHARED_STAGE, Math.max(1, Math.min(29, sharedStage)));
        tag.putUUID(TAG_OWNER_UUID, owner);
        tag.putString(TAG_OWNER_NAME, ownerName == null || ownerName.isBlank() ? "Unknown" : ownerName);
    }

    private static String getOwnerName(ItemStack stack) {
        return stack.hasTag() ? stack.getOrCreateTag().getString(TAG_OWNER_NAME) : "";
    }
}
