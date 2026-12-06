package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Microwave equipment only runs inside an adequate shielding envelope.
 * The shared process menu renders the synchronized shielding and radiation
 * values through the existing primary and secondary data slots.
 */
public final class MicrowaveProcessMachineBlockEntity extends IndustrialProcessMachineBlockEntity {
    private static final int SAFE_RADIATION = 250;
    private int shieldingPercent;
    private int radiation;
    private boolean structureReady = true;

    public MicrowaveProcessMachineBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine) {
        super(pos, state, machine, ModBlockEntities.MICROWAVE_PROCESS_MACHINE.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MicrowaveProcessMachineBlockEntity machine) {
        machine.updateSafety(level, state);
        if (machine.structureReady && machine.radiation <= SAFE_RADIATION) {
            IndustrialProcessMachineBlockEntity.serverTick(level, pos, state, machine);
        }
    }

    @Override
    protected int getMachineStatusPrimary() {
        return shieldingPercent;
    }

    @Override
    protected int getMachineStatusSecondary() {
        return radiation;
    }

    private void updateSafety(Level level, BlockState state) {
        shieldingPercent = calculateShielding(level);
        structureReady = !"microwave_sintering_furnace".equals(getMachine().id()) || hasSinteringStructure(level, state);
        if (!structureReady) {
            shieldingPercent = Math.min(shieldingPercent, 40);
        }
        radiation = Math.max(0, 1_000 - shieldingPercent * 10);
        setChanged(level, worldPosition, state);
    }

    private int calculateShielding(Level level) {
        int score = 0;
        for (Direction direction : Direction.values()) {
            Block block = level.getBlockState(worldPosition.relative(direction)).getBlock();
            for (MultiblockTier tier : MultiblockTier.values()) {
                if (block == ModBlocks.multiblockCasing(tier).get()) {
                    score += 25 + tier.ordinal() * 2;
                    break;
                }
                if (block == ModBlocks.multiblockComponent(tier,
                        MultiblockComponentType.REINFORCED_MACHINE_CASING).get()) {
                    score += 30 + tier.ordinal() * 2;
                    break;
                }
            }
        }
        return Math.min(100, score);
    }

    private boolean hasSinteringStructure(Level level, BlockState state) {
        Direction facing = state.getValue(IndustrialProcessMachineBlock.FACING);
        Direction right = facing.getClockWise();
        int vents = 0;
        int circuitry = 0;
        for (int y = 0; y < 3; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = 0; z < 3; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }
                    BlockPos member = worldPosition.relative(right, x).above(y).relative(facing, z);
                    BlockState memberState = level.getBlockState(member);
                    if (memberState.is(ModBlocks.multiblockComponent(MultiblockTier.ELITE,
                            MultiblockComponentType.MACHINE_VENT).get())) {
                        vents++;
                    } else if (memberState.is(ModBlocks.multiblockComponent(MultiblockTier.ELITE,
                            MultiblockComponentType.MACHINE_CIRCUITRY).get())) {
                        circuitry++;
                    } else if (!isEliteShielding(memberState.getBlock())) {
                        return false;
                    }
                }
            }
        }
        return vents >= 2 && circuitry >= 1;
    }

    private static boolean isEliteShielding(Block block) {
        return block == ModBlocks.multiblockCasing(MultiblockTier.ELITE).get()
                || block == ModBlocks.multiblockComponent(MultiblockTier.ELITE,
                MultiblockComponentType.REINFORCED_MACHINE_CASING).get();
    }
}
