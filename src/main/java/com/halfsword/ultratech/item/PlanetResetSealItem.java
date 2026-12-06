package com.halfsword.ultratech.item;

import com.halfsword.ultratech.util.DimensionResetManager;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.List;

public class PlanetResetSealItem extends Item {
    private static final String TARGET_DIMENSION = "target_dimension";
    private static final String[] COMMON_DIMENSIONS = {
            "ultratech:moon",
            "ultratech:lunar",
            "ultratech:martian",
            "ultratech:mercurian",
            "ultratech:venusian",
            "ultratech:ceres",
            "ultratech:space",
            "ultratech:jovian",
            "ultratech:saturnian",
            "ultratech:uranian",
            "ultratech:neptunian",
            "ultratech:plutonian",
            "minecraft:overworld",
            "minecraft:the_nether",
            "minecraft:the_end"
    };

    public PlanetResetSealItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(stack);
        }
        if (!serverPlayer.isCreative() && !serverPlayer.hasPermissions(4)) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.planet_reset_seal.no_permission").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (serverPlayer.isShiftKeyDown()) {
            ResourceLocation next = cycleTarget(stack);
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.planet_reset_seal.target", next.toString()).withStyle(ChatFormatting.AQUA), true);
            return InteractionResultHolder.success(stack);
        }
        ResourceLocation target = targetDimension(stack);
        try {
            DimensionResetManager.scheduleReset(serverPlayer.server, target);
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.planet_reset_seal.scheduled", target.toString()).withStyle(ChatFormatting.GOLD), false);
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.planet_reset_seal.shutdown_notice").withStyle(ChatFormatting.YELLOW), true);
        } catch (IOException exception) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.planet_reset_seal.schedule_failed").withStyle(ChatFormatting.RED), true);
        }
        return InteractionResultHolder.success(stack);
    }

    public static ResourceLocation targetDimension(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        String value = tag.getString(TARGET_DIMENSION);
        ResourceLocation parsed = ResourceLocation.tryParse(value);
        if (parsed == null) {
            parsed = ResourceLocation.tryParse(COMMON_DIMENSIONS[0]);
            tag.putString(TARGET_DIMENSION, COMMON_DIMENSIONS[0]);
        }
        return parsed;
    }

    public static void setTargetDimension(ItemStack stack, ResourceLocation dimension) {
        stack.getOrCreateTag().putString(TARGET_DIMENSION, dimension.toString());
    }

    private static ResourceLocation cycleTarget(ItemStack stack) {
        ResourceLocation current = targetDimension(stack);
        int nextIndex = 0;
        for (int i = 0; i < COMMON_DIMENSIONS.length; i++) {
            if (COMMON_DIMENSIONS[i].equals(current.toString())) {
                nextIndex = (i + 1) % COMMON_DIMENSIONS.length;
                break;
            }
        }
        ResourceLocation next = ResourceLocation.tryParse(COMMON_DIMENSIONS[nextIndex]);
        setTargetDimension(stack, next);
        return next;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.planet_reset_seal.role").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.ultratech.planet_reset_seal.target", targetDimension(stack).toString()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.planet_reset_seal.use").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ultratech.planet_reset_seal.warning").withStyle(ChatFormatting.RED));
    }
}
