package com.halfsword.ultratech.block;

import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings({"deprecation", "removal"})

public class RuinProtectedBlock extends Block {
    public RuinProtectedBlock(Properties properties) {
        super(properties);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.getAbilities().instabuild && !player.getMainHandItem().is(ModItems.RUINS_EXCAVATOR.get())) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }
}
