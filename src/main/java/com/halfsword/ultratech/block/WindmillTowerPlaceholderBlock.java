package com.halfsword.ultratech.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings({"deprecation", "removal"})

public class WindmillTowerPlaceholderBlock extends Block {
    public WindmillTowerPlaceholderBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos masterPos = pos.below();
        BlockState masterState = level.getBlockState(masterPos);
        if (!level.isClientSide && masterState.getBlock() instanceof WindmillTowerBlock windmill && player instanceof ServerPlayer) {
            BlockHitResult masterHit = new BlockHitResult(hit.getLocation(), hit.getDirection(), masterPos, hit.isInside());
            return windmill.use(masterState, level, masterPos, player, hand, masterHit);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !WindmillTowerBlock.isRemovingUpperPart()) {
            BlockPos masterPos = pos.below();
            if (level.getBlockState(masterPos).getBlock() instanceof WindmillTowerBlock) {
                WindmillTowerBlock.removeWholeStructure(level, masterPos, !player.isCreative());
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && !WindmillTowerBlock.isRemovingUpperPart()) {
            BlockPos masterPos = pos.below();
            if (level.getBlockState(masterPos).getBlock() instanceof WindmillTowerBlock) {
                WindmillTowerBlock.removeWholeStructure(level, masterPos, true);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
