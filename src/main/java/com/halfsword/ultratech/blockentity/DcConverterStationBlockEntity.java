package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class DcConverterStationBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int REQUIRED_MILLI_SU = 200_000;
    // 200 SU/t is 800 IEU/t. The converter deliberately retains 92% after
    // busbar and cooling losses, matching the internal energy ledger.
    private static final int OUTPUT_FE = 736;
    private int storedMilliSu;

    public DcConverterStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DC_CONVERTER_STATION.get(), pos, state, machine("dc_converter_station"), 0, stack -> false, 0, false);
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        storedMilliSu = Math.min(REQUIRED_MILLI_SU * 2, storedMilliSu + pullStrain(level, pos, REQUIRED_MILLI_SU * 2 - storedMilliSu));
        if (storedMilliSu < REQUIRED_MILLI_SU) {
            return ElectricTickResult.stopped(90, storedMilliSu / 1_000, 0);
        }
        storedMilliSu -= REQUIRED_MILLI_SU;
        return new ElectricTickResult(true, OUTPUT_FE, 90, REQUIRED_MILLI_SU / 1_000, 1);
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("dc_converter_milli_su", storedMilliSu);
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        storedMilliSu = Math.max(0, Math.min(REQUIRED_MILLI_SU * 2, tag.getInt("dc_converter_milli_su")));
    }
}
