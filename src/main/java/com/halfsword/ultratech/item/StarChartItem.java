package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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

public class StarChartItem extends Item {
    private static final String TARGET_X = "moon_target_x";
    private static final String TARGET_Z = "moon_target_z";
    private static final String HAS_TARGET = "has_moon_target";
    private static final String SPACECRAFT_CALIBRATED = "spacecraft_calibrated";
    private static final String RETURN_X = "overworld_return_x";
    private static final String RETURN_Z = "overworld_return_z";
    private static final String TARGET_BODY = "target_body";
    private static final int DEFAULT_EARTH_RETURN_X = 0;
    private static final int DEFAULT_EARTH_RETURN_Z = 0;
    public static final String BODY_MOON = "moon";
    public static final String BODY_VENUS = "venusian";
    public static final String BODY_MARS = "martian";
    public static final String BODY_MERCURY = "mercurian";
    public static final String BODY_IO = "ionian";
    public static final String BODY_CERES = "ceres";
    public static final String BODY_VESTA = "vesta";
    public static final String BODY_JUPITER = "jovian";
    public static final String BODY_SATURN = "saturnian";
    public static final String BODY_URANUS = "uranian";
    public static final String BODY_NEPTUNE = "neptunian";
    public static final String BODY_PLUTO = "plutonian";

    public StarChartItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (hasTarget(stack)) {
                serverPlayer.displayClientMessage(Component.translatable("message.ultratech.star_chart.status",
                        Component.translatable(bodyTranslationKey(stack)), targetX(stack), targetZ(stack)), true);
            } else {
                serverPlayer.displayClientMessage(Component.translatable("message.ultratech.star_chart.need_spacecraft_console").withStyle(ChatFormatting.YELLOW), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void bindMoonTarget(ItemStack stack, int targetX, int targetZ) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(HAS_TARGET, true);
        tag.putInt(TARGET_X, targetX);
        tag.putInt(TARGET_Z, targetZ);
    }

    public static void bindMoonTargetFromSpacecraft(ItemStack stack, int targetX, int targetZ, int returnX, int returnZ) {
        bindPlanetTargetFromSpacecraft(stack, BODY_MOON, targetX, targetZ, returnX, returnZ);
    }

    public static void bindPlanetTargetFromSpacecraft(ItemStack stack, String body, int targetX, int targetZ, int returnX, int returnZ) {
        bindPlanetTargetPreservingEarthReturn(stack, body, targetX, targetZ);
        if (!hasEarthReturn(stack)) {
            bindEarthReturn(stack, returnX, returnZ);
        }
    }

    public static void bindPlanetTargetPreservingEarthReturn(ItemStack stack, String body, int targetX, int targetZ) {
        bindMoonTarget(stack, targetX, targetZ);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(SPACECRAFT_CALIBRATED, true);
        tag.putString(TARGET_BODY, body == null || body.isBlank() ? BODY_MOON : body);
    }

    public static void bindEarthReturn(ItemStack stack, int returnX, int returnZ) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(RETURN_X, returnX);
        tag.putInt(RETURN_Z, returnZ);
    }

    public static boolean hasEarthReturn(ItemStack stack) {
        return stack.hasTag() && stack.getOrCreateTag().contains(RETURN_X) && stack.getOrCreateTag().contains(RETURN_Z);
    }

    public static boolean hasTarget(ItemStack stack) {
        return stack.hasTag() && stack.getOrCreateTag().getBoolean(HAS_TARGET);
    }

    public static boolean isSpacecraftCalibrated(ItemStack stack) {
        return hasTarget(stack) && stack.getOrCreateTag().getBoolean(SPACECRAFT_CALIBRATED);
    }

    public static int targetX(ItemStack stack) {
        return hasTarget(stack) ? stack.getOrCreateTag().getInt(TARGET_X) : 0;
    }

    public static int targetZ(ItemStack stack) {
        return hasTarget(stack) ? stack.getOrCreateTag().getInt(TARGET_Z) : 0;
    }

    public static int returnX(ItemStack stack) {
        return stack.hasTag() && stack.getOrCreateTag().contains(RETURN_X) ? stack.getOrCreateTag().getInt(RETURN_X) : DEFAULT_EARTH_RETURN_X;
    }

    public static int returnZ(ItemStack stack) {
        return stack.hasTag() && stack.getOrCreateTag().contains(RETURN_Z) ? stack.getOrCreateTag().getInt(RETURN_Z) : DEFAULT_EARTH_RETURN_Z;
    }

    public static String targetBody(ItemStack stack) {
        if (!stack.hasTag() || !stack.getOrCreateTag().contains(TARGET_BODY)) {
            return BODY_MOON;
        }
        return stack.getOrCreateTag().getString(TARGET_BODY);
    }

    public static boolean targetsMars(ItemStack stack) {
        return BODY_MARS.equals(targetBody(stack));
    }

    public static boolean targetsMercury(ItemStack stack) {
        return BODY_MERCURY.equals(targetBody(stack));
    }

    public static String bodyTranslationKey(String body) {
        return "tooltip.ultratech.star_chart.body." + (body == null || body.isBlank() ? BODY_MOON : body);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.star_chart.header").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.ultratech.star_chart.role").withStyle(ChatFormatting.AQUA));
        appendRouteTooltip(stack, tooltip);
        TechTooltip.texture32(tooltip);
    }

    public static void appendRouteTooltip(ItemStack stack, List<Component> tooltip) {
        if (hasTarget(stack)) {
            tooltip.add(Component.translatable(bodyTranslationKey(stack)).withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable(profileTranslationKey(stack)).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(researchTranslationKey(stack)).withStyle(ChatFormatting.DARK_AQUA));
            tooltip.add(Component.translatable("tooltip.ultratech.star_chart.target", targetX(stack), targetZ(stack)).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable("tooltip.ultratech.star_chart.return", returnX(stack), returnZ(stack)).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable("tooltip.ultratech.star_chart.route").withStyle(ChatFormatting.DARK_GREEN));
            if (isSpacecraftCalibrated(stack)) {
                tooltip.add(Component.translatable("tooltip.ultratech.star_chart.calibrated").withStyle(ChatFormatting.AQUA));
            } else {
                tooltip.add(Component.translatable("tooltip.ultratech.star_chart.legacy_target").withStyle(ChatFormatting.YELLOW));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.ultratech.star_chart.unbound").withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.translatable("tooltip.ultratech.star_chart.factory_return", returnX(stack), returnZ(stack)).withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable("tooltip.ultratech.star_chart.use").withStyle(ChatFormatting.GRAY));
        }
    }

    private static String bodyTranslationKey(ItemStack stack) {
        return bodyTranslationKey(targetBody(stack));
    }

    private static String profileTranslationKey(ItemStack stack) {
        return "tooltip.ultratech.star_chart.profile." + targetBody(stack);
    }

    private static String researchTranslationKey(ItemStack stack) {
        return "tooltip.ultratech.star_chart.research." + targetBody(stack);
    }
}
