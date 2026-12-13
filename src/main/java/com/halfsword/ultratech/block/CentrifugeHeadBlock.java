package com.halfsword.ultratech.block;

import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Upper clearance, selection and casing only. One inventory and one drop owner below. */
public final class CentrifugeHeadBlock extends Block {
    public static final String ID = CentrifugeBlock.ID + "_head";
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);

    public CentrifugeHeadBlock(Properties properties) {
        super(properties.pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get(CentrifugeBlock.ID).get());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                  BlockHitResult hit) {
        var lower = level.getBlockState(pos.below());
        return lower.getBlock() instanceof CentrifugeBlock
                ? lower.use(level, player, hand, hit.withPosition(pos.below())) : InteractionResult.PASS;
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                       boolean harvest, FluidState fluid) {
        if (!level.isClientSide && level.getBlockState(pos.below()).getBlock() instanceof CentrifugeBlock) {
            return level.destroyBlock(pos.below(), harvest && !player.isCreative(), player);
        }
        return super.onDestroyedByPlayer(state, level, pos, player, harvest, fluid);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        super.onRemove(state, level, pos, next, moving);
        if (!level.isClientSide && !next.is(this) && level.getBlockState(pos.below()).getBlock() instanceof CentrifugeBlock) {
            level.destroyBlock(pos.below(), true);
        }
    }
}
