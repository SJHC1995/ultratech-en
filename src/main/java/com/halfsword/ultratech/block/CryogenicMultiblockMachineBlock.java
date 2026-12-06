package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.CryogenicMultiblockMachineBlockEntity;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Controller block for the tall low-temperature facilities. It keeps the
 * common process menu and capabilities, while the companion block entity
 * validates the insulated casing before a recipe can advance.
 */
public final class CryogenicMultiblockMachineBlock extends IndustrialProcessMachineBlock {
    public CryogenicMultiblockMachineBlock(Properties properties, IndustrialProcessMachine machine) {
        super(properties, machine);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CryogenicMultiblockMachineBlockEntity(pos, state, machine());
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                              BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.CRYOGENIC_MULTIBLOCK_MACHINE.get(),
                CryogenicMultiblockMachineBlockEntity::serverTick);
    }
}
