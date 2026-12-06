package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class IdentityCardItem extends Item {
    public static final String OWNER_UUID = "owner_uuid";
    public static final String OWNER_NAME = "owner_name";

    public IdentityCardItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            bind(stack, player);
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.ultratech.identity_card.bound", player.getName()), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    public static void bind(ItemStack stack, Player player) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putUUID(OWNER_UUID, player.getUUID());
        tag.putString(OWNER_NAME, player.getGameProfile().getName());
    }

    public static boolean isBound(ItemStack stack) {
        return stack.hasTag() && stack.getOrCreateTag().hasUUID(OWNER_UUID);
    }

    @Nullable
    public static UUID ownerUuid(ItemStack stack) {
        return isBound(stack) ? stack.getOrCreateTag().getUUID(OWNER_UUID) : null;
    }

    public static String ownerName(ItemStack stack) {
        return isBound(stack) ? stack.getOrCreateTag().getString(OWNER_NAME) : "";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, 13);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.bound_player", isBound(stack) ? ownerName(stack) : Component.translatable("tooltip.ultratech.identity_card.unbound"), "", TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.connection", Component.translatable(isBound(stack) ? "tooltip.ultratech.identity_card.ready" : "tooltip.ultratech.identity_card.offline"), "", isBound(stack) ? TechTooltip.PRIMARY : TechTooltip.MUTED);
        TechTooltip.info(tooltip, "tooltip.ultratech.identity_card.bind_hint");
        TechTooltip.texture32(tooltip);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isBound(stack) || super.isFoil(stack);
    }
}
