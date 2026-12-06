package com.halfsword.ultratech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class OxygenTankItem extends Item {
    public static final int CAPACITY = 1000;
    private static final String OXYGEN = "oxygen";

    public OxygenTankItem(Properties properties) {
        super(properties);
    }

    public static int oxygen(ItemStack stack) {
        if (!stack.hasTag()) {
            return CAPACITY;
        }
        return Math.max(0, Math.min(CAPACITY, stack.getOrCreateTag().getInt(OXYGEN)));
    }

    public static void setOxygen(ItemStack stack, int oxygen) {
        stack.getOrCreateTag().putInt(OXYGEN, Math.max(0, Math.min(CAPACITY, oxygen)));
    }

    public static boolean consume(ItemStack stack, int amount) {
        int stored = oxygen(stack);
        if (stored < amount) {
            setOxygen(stack, 0);
            return false;
        }
        setOxygen(stack, stored - amount);
        return true;
    }

    public static int fill(ItemStack stack, int amount) {
        int stored = oxygen(stack);
        int inserted = Math.min(amount, CAPACITY - stored);
        setOxygen(stack, stored + inserted);
        return inserted;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return oxygen(stack) < CAPACITY;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * oxygen(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x58D7FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.oxygen_tank.oxygen", oxygen(stack), CAPACITY).withStyle(ChatFormatting.AQUA));
    }
}
