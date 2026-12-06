package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.SuperconductingLinkBlockEntity;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.superconducting.SuperconductingLinkKind;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"deprecation", "removal"})

public class SuperconductingLinkBlock extends BaseEntityBlock {
    private final SuperconductingLinkKind kind;

    public SuperconductingLinkBlock(Properties properties, SuperconductingLinkKind kind) {
        super(properties);
        this.kind = kind;
    }

    public SuperconductingLinkKind kind() {
        return kind;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SuperconductingLinkBlockEntity(pos, state, kind);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.SUPERCONDUCTING_LINK.get(), SuperconductingLinkBlockEntity::serverTick);
    }
}
