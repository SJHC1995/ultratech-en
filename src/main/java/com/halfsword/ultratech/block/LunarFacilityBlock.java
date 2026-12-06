package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.LunarFacilityBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SuppressWarnings({"deprecation", "removal"})

public class LunarFacilityBlock extends BaseEntityBlock implements EntityBlock {
    private final Type type;

    public LunarFacilityBlock(Properties properties, Type type) {
        super(properties);
        this.type = type;
    }

    public Type type() {
        return type;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.lunar_facility." + type.id).withStyle(ChatFormatting.AQUA));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LunarFacilityBlockEntity(pos, state);
    }

    @SuppressWarnings({"deprecation", "removal"})

    public enum Type {
        HEATER("heater"),
        COOLER("cooler"),
        SEALED_BASE("sealed_base");

        private final String id;

        Type(String id) {
            this.id = id;
        }
    }
}
