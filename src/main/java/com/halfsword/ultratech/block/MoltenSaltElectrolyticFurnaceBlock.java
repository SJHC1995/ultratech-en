package com.halfsword.ultratech.block;

import com.halfsword.ultratech.blockentity.MoltenSaltElectrolyticFurnaceBlockEntity;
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
 * Keeps the familiar industrial-process UI and capabilities, while enforcing
 * the insulated 3x3x3 furnace shell required by high-temperature electrolysis.
 */
public class MoltenSaltElectrolyticFurnaceBlock extends IndustrialProcessMachineBlock {
    public MoltenSaltElectrolyticFurnaceBlock(Properties properties, IndustrialProcessMachine machine) {
        super(properties, machine);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MoltenSaltElectrolyticFurnaceBlockEntity(pos, state, machine());
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                              BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.MOLTEN_SALT_ELECTROLYTIC_FURNACE.get(),
                MoltenSaltElectrolyticFurnaceBlockEntity::serverTick);
    }
}
