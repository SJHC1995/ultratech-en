package com.halfsword.ultratech.item;

import com.halfsword.ultratech.block.RubberLogBlock;
import com.halfsword.ultratech.block.TallIndustrialCropBlock;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class RubberTappingKnifeItem extends Item {
    public RubberTappingKnifeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.is(ModBlocks.RUBBER_LOG.get())) {
            return tapRubberLog(context, level, pos, state);
        }
        if (!state.is(ModBlocks.RUBBER_TREE_CROP.get())) {
            return InteractionResult.PASS;
        }

        return tapLegacyCrop(context, level, pos, state);
    }

    private InteractionResult tapRubberLog(UseOnContext context, Level level, BlockPos pos, BlockState state) {
        RubberLogBlock.ResinState resin = state.getValue(RubberLogBlock.RESIN_STATE);
        if (resin == RubberLogBlock.ResinState.NONE || context.getClickedFace() != state.getValue(RubberLogBlock.RESIN_FACE)) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel serverLevel) {
            int latexCount = resin == RubberLogBlock.ResinState.WET
                    ? 1 + serverLevel.random.nextInt(3)
                    : serverLevel.random.nextBoolean() ? 1 : 0;
            giveLatex(serverLevel, pos, context.getPlayer(), latexCount);

            BlockState nextState = state.setValue(RubberLogBlock.RESIN_STATE, RubberLogBlock.ResinState.DRY);
            if (resin == RubberLogBlock.ResinState.DRY && serverLevel.random.nextInt(5) == 0) {
                nextState = nextState.setValue(RubberLogBlock.RESIN_STATE, RubberLogBlock.ResinState.NONE);
            }
            level.setBlock(pos, nextState, 2);
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_STEP, SoundSource.BLOCKS, 0.7F,
                    resin == RubberLogBlock.ResinState.WET ? 1.05F : 0.85F);
            damageKnife(context);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private InteractionResult tapLegacyCrop(UseOnContext context, Level level, BlockPos pos, BlockState state) {

        if (state.getValue(TallIndustrialCropBlock.HALF) == DoubleBlockHalf.UPPER) {
            pos = pos.below();
            state = level.getBlockState(pos);
        }

        if (!state.is(ModBlocks.RUBBER_TREE_CROP.get()) || state.getValue(CropBlock.AGE) < 7) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (level instanceof ServerLevel serverLevel) {
            giveLatex(serverLevel, pos, context.getPlayer(), 1);
            level.setBlock(pos, state.setValue(CropBlock.AGE, 5).setValue(TallIndustrialCropBlock.HALF, DoubleBlockHalf.LOWER), 2);
            BlockPos upperPos = pos.above();
            BlockState upper = level.getBlockState(upperPos);
            if (upper.is(ModBlocks.RUBBER_TREE_CROP.get())) {
                level.setBlock(upperPos, state.setValue(CropBlock.AGE, 5).setValue(TallIndustrialCropBlock.HALF, DoubleBlockHalf.UPPER), 2);
            }
            level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 0.7F, 1.25F);
            damageKnife(context);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void giveLatex(ServerLevel level, BlockPos pos, Player player, int count) {
        if (count <= 0) {
            return;
        }
        ItemStack latex = new ItemStack(ModItems.RUBBER_TREE_ITEMS.get("latex_cup").get(), count);
        if (player == null || !player.addItem(latex)) {
            Block.popResource(level, pos, latex);
        }
    }

    private void damageKnife(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null) {
            context.getItemInHand().hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(context.getHand()));
        }
    }
}
