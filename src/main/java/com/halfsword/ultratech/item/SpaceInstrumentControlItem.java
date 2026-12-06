package com.halfsword.ultratech.item;

import com.halfsword.ultratech.research.SpaceInstrumentDeployment;
import com.halfsword.ultratech.world.UltraTechDimensions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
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

public class SpaceInstrumentControlItem extends Item {
    private final boolean deploy;

    public SpaceInstrumentControlItem(Properties properties, boolean deploy) {
        super(properties);
        this.deploy = deploy;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.getServer() != null) {
            int body = player.isShiftKeyDown() ? bodyForDimension(level.dimension()) : SpaceInstrumentDeployment.ALL_BODIES;
            if (player.isShiftKeyDown() && body == SpaceInstrumentDeployment.ALL_BODIES) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_instruments.item.no_body_dimension"), true);
                return InteractionResultHolder.fail(stack);
            }
            SpaceInstrumentDeployment.apply(serverPlayer.getServer(), List.of(serverPlayer), body, deploy);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(deploy
                ? "tooltip.ultratech.creative_space_instrument_deployer"
                : "tooltip.ultratech.creative_space_instrument_remover"));
        tooltip.add(Component.translatable("tooltip.ultratech.space_instrument_control.shift"));
    }

    private static int bodyForDimension(ResourceKey<Level> dimension) {
        if (dimension.equals(UltraTechDimensions.MOON) || dimension.equals(UltraTechDimensions.LUNAR)) {
            return 0;
        }
        if (dimension.equals(UltraTechDimensions.MARTIAN)) {
            return 1;
        }
        if (dimension.equals(UltraTechDimensions.MERCURIAN)) {
            return 2;
        }
        if (dimension.equals(UltraTechDimensions.VENUSIAN)) {
            return 3;
        }
        if (dimension.equals(UltraTechDimensions.CERES)) {
            return 4;
        }
        return SpaceInstrumentDeployment.ALL_BODIES;
    }
}
