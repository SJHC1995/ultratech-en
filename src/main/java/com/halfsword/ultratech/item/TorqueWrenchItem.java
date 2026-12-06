package com.halfsword.ultratech.item;

import com.halfsword.ultratech.blockentity.MechanicalGearboxBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TorqueWrenchItem extends Item {
    public TorqueWrenchItem(Properties properties) {
        super(properties.durability(128));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(context.getClickedPos());
        if (!level.isClientSide && blockEntity instanceof MechanicalGearboxBlockEntity gearbox && context.getPlayer() != null) {
            gearbox.adjustGearRatio(context.getPlayer().isShiftKeyDown() ? -1 : 1);
            context.getItemInHand().hurtAndBreak(1, context.getPlayer(),
                    player -> player.broadcastBreakEvent(context.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
            return InteractionResult.CONSUME;
        }
        return blockEntity instanceof MechanicalGearboxBlockEntity ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TechTooltip.stage(tooltip, 4);
        TechTooltip.info(tooltip, "tooltip.ultratech.torque_wrench.usage");
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.ratio", "+/-0.05", "", TechTooltip.PRIMARY);
    }
}
