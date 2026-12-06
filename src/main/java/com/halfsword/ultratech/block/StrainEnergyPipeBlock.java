package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.StrainEnergyPipeBlockEntity;
import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.blockentity.KineticOutputShaftBlockEntity;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntSupplier;

@SuppressWarnings({"deprecation", "removal"})

public class StrainEnergyPipeBlock extends ConnectedPipeBlock implements EntityBlock {
    private final IntSupplier transferMilliSu;

    public StrainEnergyPipeBlock(Properties properties, IntSupplier transferMilliSu) {
        super(properties);
        this.transferMilliSu = transferMilliSu;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean canConnectTo(LevelAccessor level, BlockPos pos, Direction direction) {
        BlockPos neighborPos = pos.relative(direction);
        if (level.getBlockState(neighborPos).getBlock() instanceof StrainEnergyPipeBlock) {
            return true;
        }
        BlockEntity neighbor = level.getBlockEntity(neighborPos);
        return neighbor != null
                && KineticOutputShaftBlockEntity.isValidPipeConnectionTarget(neighbor)
                && neighbor.getCapability(CapabilityStrainEnergy.STRAIN, direction.getOpposite()).isPresent();
    }

    public int transferMilliSu() {
        return Math.max(1, transferMilliSu.getAsInt());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StrainEnergyPipeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.STRAIN_ENERGY_PIPE.get(), StrainEnergyPipeBlockEntity::serverTick);
    }
}
