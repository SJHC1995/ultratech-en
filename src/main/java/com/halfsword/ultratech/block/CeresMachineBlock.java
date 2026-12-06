package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.CeresIceDrillBlockEntity;
import com.halfsword.ultratech.blockentity.CeresMiningOutpostBlockEntity;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class CeresMachineBlock extends BaseEntityBlock implements EntityBlock {
    @SuppressWarnings({"deprecation", "removal"})
    public enum Kind {
        MINING_OUTPOST,
        ICE_DRILL
    }

    private final Kind kind;

    public CeresMachineBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof MenuProvider provider) {
            NetworkHooks.openScreen(serverPlayer, provider, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return kind == Kind.ICE_DRILL ? new CeresIceDrillBlockEntity(pos, state) : new CeresMiningOutpostBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        if (kind == Kind.ICE_DRILL) {
            return createTickerHelper(type, ModBlockEntities.CERES_ICE_DRILL.get(), CeresIceDrillBlockEntity::serverTick);
        }
        return createTickerHelper(type, ModBlockEntities.CERES_MINING_OUTPOST.get(), CeresMiningOutpostBlockEntity::serverTick);
    }
}
