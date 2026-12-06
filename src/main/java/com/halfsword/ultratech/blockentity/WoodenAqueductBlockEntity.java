package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WoodenAqueductBlockEntity extends BlockEntity {
    private int animationTicks;

    public WoodenAqueductBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WOODEN_AQUEDUCT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WoodenAqueductBlockEntity aqueduct) {
        aqueduct.animationTicks = (aqueduct.animationTicks + 1) & 31;
        setChanged(level, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("animation_ticks", animationTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        animationTicks = tag.getInt("animation_ticks");
    }
}
