package com.halfsword.ultratech.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EndgameArmorItem extends ArmorItem {
    public EndgameArmorItem(Type type, Properties properties) {
        super(EndgameArmorMaterials.NIHILITY, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        EndgameEquipmentTooltipUtil.append(tooltip,
                "tooltip.ultratech.endgame_equipment.role.armor",
                5_456_000,
                99,
                "tooltip.ultratech.endgame_equipment.special.armor");
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player
                && stack == player.getItemBySlot(EquipmentSlot.HEAD)
                && EndgameEquipmentTooltipUtil.hasNihilityArmorSet(player)
                && player.tickCount % 60 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 260, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 260, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 260, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 260, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 260, 0, true, false, true));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
