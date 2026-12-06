package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.block.WindmillTowerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class WindmillTowerBlockEntity extends StageMachineBlockEntity {
    public WindmillTowerBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, StageMachine.MACHINES.stream()
                .filter(machine -> machine.id().equals("windmill_tower"))
                .findFirst()
                .orElse(StageMachine.MACHINES.get(2)));
    }

    public WindmillTowerBlockEntity(BlockPos pos, BlockState state, StageMachine machine) {
        super(ModBlockEntities.WINDMILL_TOWER.get(), pos, state, machine);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WindmillTowerBlockEntity blockEntity) {
        WindmillTowerBlock.clearOutputSocket(level, pos);
        StageMachineBlockEntity.serverTick(level, pos, state, blockEntity);
    }
}
