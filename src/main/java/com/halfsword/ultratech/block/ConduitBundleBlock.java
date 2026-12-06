package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.blockentity.KineticOutputShaftBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class ConduitBundleBlock extends ConnectedPipeBlock implements EntityBlock {
    public ConduitBundleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean canConnectTo(LevelAccessor level, BlockPos pos, Direction direction) {
        BlockEntity selfEntity = level.getBlockEntity(pos);
        if (!(selfEntity instanceof ConduitBundleBlockEntity self) || !self.canSideInput(direction) && !self.canSideOutput(direction)) {
            return false;
        }
        BlockPos neighborPos = pos.relative(direction);
        BlockEntity neighborEntity = level.getBlockEntity(neighborPos);
        if (neighborEntity instanceof ConduitBundleBlockEntity neighbor) {
            for (ConduitKind kind : ConduitKind.values()) {
                if (self.hasConduit(kind) && neighbor.hasConduit(kind)) {
                    return true;
                }
            }
            return false;
        }
        if (neighborEntity == null) {
            return self.hasConduit(ConduitKind.REDSTONE) && !level.getBlockState(neighborPos).isAir();
        }
        Direction neighborSide = direction.getOpposite();
        for (ConduitKind kind : ConduitKind.values()) {
            if (!self.hasConduit(kind)) {
                continue;
            }
            boolean present = switch (kind) {
                case ITEM -> neighborEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, neighborSide).isPresent();
                case STRAIN -> KineticOutputShaftBlockEntity.isValidPipeConnectionTarget(neighborEntity)
                        && neighborEntity.getCapability(CapabilityStrainEnergy.STRAIN, neighborSide).isPresent();
                case FLUID, GAS -> neighborEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, neighborSide).isPresent();
                case ELECTRIC, ADVANCED_ENERGY, THERMAL -> neighborEntity.getCapability(ForgeCapabilities.ENERGY, neighborSide).isPresent();
                case REDSTONE -> true;
            };
            if (present) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConduitBundleBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.CONDUIT_BUNDLE.get(), ConduitBundleBlockEntity::serverTick);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof ConduitBundleBlockEntity bundle
                && bundle.hasConduit(ConduitKind.REDSTONE)
                && bundle.canSideOutput(direction)) {
            return bundle.lastRedstoneSignal();
        }
        return 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }
}
