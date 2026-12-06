package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.RadiologicalProcessMachineBlockEntity;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class RadiologicalProcessMachineBlock extends IndustrialProcessMachineBlock {
    public RadiologicalProcessMachineBlock(Properties properties, IndustrialProcessMachine machine) {
        super(properties, machine);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadiologicalProcessMachineBlockEntity(pos, state, machine());
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                              BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.RADIOLOGICAL_PROCESS_MACHINE.get(),
                RadiologicalProcessMachineBlockEntity::serverTick);
    }
}
