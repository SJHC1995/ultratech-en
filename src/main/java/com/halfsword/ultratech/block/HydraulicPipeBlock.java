package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.HydraulicPipeBlockEntity;
import com.halfsword.ultratech.content.HydraulicPipeSpec;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.Nullable;

public final class HydraulicPipeBlock extends ConnectedPipeBlock {
    private final HydraulicPipeSpec spec;

    public HydraulicPipeBlock(Properties properties, HydraulicPipeSpec spec) {
        super(properties);
        this.spec = spec;
    }

    public HydraulicPipeSpec spec() {
        return spec;
    }

    @Override
    protected boolean canConnectTo(LevelAccessor level, BlockPos pos, Direction direction) {
        BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
        return neighbor instanceof HydraulicPipeBlockEntity
                || neighbor != null && neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).isPresent();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HydraulicPipeBlockEntity(pos, state, spec);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                              BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.HYDRAULIC_PIPE.get(), HydraulicPipeBlockEntity::serverTick);
    }
}
