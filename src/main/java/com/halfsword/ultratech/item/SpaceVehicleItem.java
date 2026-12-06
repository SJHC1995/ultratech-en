package com.halfsword.ultratech.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class SpaceVehicleItem<T extends Entity> extends Item {
    private final Supplier<EntityType<T>> entityType;
    private final String tooltipKey;

    public SpaceVehicleItem(Properties properties, Supplier<EntityType<T>> entityType, String tooltipKey) {
        super(properties);
        this.entityType = entityType;
        this.tooltipKey = tooltipKey;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Vec3 spawn = Vec3.atBottomCenterOf(clicked.relative(context.getClickedFace())).add(0.0D, 0.05D, 0.0D);
        if (!level.isClientSide()) {
            T entity = entityType.get().create(level);
            if (entity == null) {
                return InteractionResult.FAIL;
            }
            entity.moveTo(spawn.x, spawn.y, spawn.z, player.getYRot(), 0.0F);
            level.addFreshEntity(entity);
            ItemStack stack = context.getItemInHand();
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey));
    }
}
