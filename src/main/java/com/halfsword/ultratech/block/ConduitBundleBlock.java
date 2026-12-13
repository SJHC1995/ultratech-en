package com.halfsword.ultratech.block;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.blockentity.KineticOutputShaftBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.util.ConduitBundleGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.Nullable;
import java.util.List;

@SuppressWarnings({"deprecation", "removal"})

public class ConduitBundleBlock extends ConnectedPipeBlock implements EntityBlock {
    public static final ResourceLocation INSTALLED_CONDUITS = new ResourceLocation(UltraTech.MODID, "installed_conduits");

    public ConduitBundleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity entity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        // Do not silently change the previously undecided explosion recovery policy.
        List<ItemStack> drops = params.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS) != null
                ? List.of(new ItemStack(this))
                : entity instanceof ConduitBundleBlockEntity bundle ? bundle.installedConduitDrops() : List.of();
        params.withDynamicDrop(INSTALLED_CONDUITS, consumer -> drops.forEach(consumer));
        return super.getDrops(state, params);
    }

    @Override
    protected boolean canConnectTo(LevelAccessor level, BlockPos pos, Direction direction) {
        for (ConduitKind kind : ConduitKind.values()) {
            if (connectionType(level, pos, direction, kind) != 0) return true;
        }
        return false;
    }

    /** 0 = closed, 1 = plain join, 2 = external socket, 3 = tier/armor reducer. */
    public int connectionType(LevelAccessor level, BlockPos pos, Direction direction, ConduitKind kind) {
        BlockEntity selfEntity = level.getBlockEntity(pos);
        if (!(selfEntity instanceof ConduitBundleBlockEntity self) || !self.hasConduit(kind)
                || !self.canSideInput(direction) && !self.canSideOutput(direction)) {
            return 0;
        }
        BlockPos neighborPos = pos.relative(direction);
        BlockEntity neighborEntity = level.getBlockEntity(neighborPos);
        if (neighborEntity instanceof ConduitBundleBlockEntity neighbor) {
            if (!self.canLinkTo(kind, direction, neighbor)) return 0;
            return java.util.Objects.equals(self.tierFor(kind), neighbor.tierFor(kind))
                    && self.conduitCount()==neighbor.conduitCount() ? 1 : 3;
        }
        if (neighborEntity == null) {
            return kind == ConduitKind.REDSTONE && !level.getBlockState(neighborPos).isAir() ? 2 : 0;
        }
        Direction neighborSide = direction.getOpposite();
        boolean present = switch (kind) {
                case ITEM -> neighborEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, neighborSide).isPresent();
                case STRAIN -> KineticOutputShaftBlockEntity.isValidPipeConnectionTarget(neighborEntity)
                        && neighborEntity.getCapability(CapabilityStrainEnergy.STRAIN, neighborSide).isPresent();
                case FLUID, GAS -> neighborEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, neighborSide).isPresent();
                case ELECTRIC, ADVANCED_ENERGY, THERMAL -> neighborEntity.getCapability(ForgeCapabilities.ENERGY, neighborSide).isPresent();
                case REDSTONE -> true;
        };
        return present ? 2 : 0;
    }

    @Override
    protected BlockState updateConnections(BlockState state, LevelAccessor level, BlockPos pos) {
        BlockState result = super.updateConnections(state, level, pos);
        if (level.getBlockEntity(pos) instanceof ConduitBundleBlockEntity bundle) bundle.refreshVisualState();
        return result;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof ConduitBundleBlockEntity bundle) {
            return ConduitBundleGeometry.get(bundle.visualState()).shape();
        }
        return ConduitBundleGeometry.get(com.halfsword.ultratech.util.ConduitVisualState.EMPTY).shape();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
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
