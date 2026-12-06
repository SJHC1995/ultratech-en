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
 * A high-temperature 3x3x3 furnace controller. The controller occupies the
 * middle position of the rear lower edge; the other 26 locations must be
 * Elite insulated casing, with one Elite vent and one Elite circuitry block.
 */
public class MoltenSaltElectrolyticFurnaceBlockEntity extends IndustrialProcessMachineBlockEntity {
    private static final MultiblockTier INSULATION_TIER = MultiblockTier.ELITE;
    private static final int VALIDATION_INTERVAL = 20;

    private int validationCooldown;
    private boolean insulatedStructure;

    public MoltenSaltElectrolyticFurnaceBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine) {
        super(pos, state, machine, ModBlockEntities.MOLTEN_SALT_ELECTROLYTIC_FURNACE.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  MoltenSaltElectrolyticFurnaceBlockEntity furnace) {
        if (++furnace.validationCooldown >= VALIDATION_INTERVAL) {
            furnace.validationCooldown = 0;
            furnace.insulatedStructure = furnace.hasInsulatedStructure();
        }
        if (!furnace.insulatedStructure) {
            return;
        }
        IndustrialProcessMachineBlockEntity.serverTick(level, pos, state, furnace);
    }

    public boolean hasInsulatedStructure() {
        if (level == null || !(getBlockState().getBlock() instanceof IndustrialProcessMachineBlock)) {
            return false;
        }
        Direction facing = getBlockState().getValue(IndustrialProcessMachineBlock.FACING);
        Direction right = facing.getClockWise();
        int vents = 0;
        int circuitry = 0;

        for (int y = 0; y < 3; y++) {
            for (int width = -1; width <= 1; width++) {
                for (int depth = 0; depth < 3; depth++) {
                    if (y == 0 && width == 0 && depth == 0) {
                        continue;
                    }
                    BlockPos member = worldPosition.relative(right, width).above(y).relative(facing, depth);
                    BlockState memberState = level.getBlockState(member);
                    if (memberState.is(ModBlocks.multiblockComponent(INSULATION_TIER,
                            MultiblockComponentType.MACHINE_VENT).get())) {
                        vents++;
                    } else if (memberState.is(ModBlocks.multiblockComponent(INSULATION_TIER,
                            MultiblockComponentType.MACHINE_CIRCUITRY).get())) {
                        circuitry++;
                    } else if (!isInsulatedCasing(memberState.getBlock())) {
                        return false;
                    }
                }
            }
        }
        return vents >= 1 && circuitry >= 1;
    }

    private static boolean isInsulatedCasing(Block block) {
        return block == ModBlocks.multiblockCasing(INSULATION_TIER).get()
                || block == ModBlocks.multiblockComponent(INSULATION_TIER,
                MultiblockComponentType.REINFORCED_MACHINE_CASING).get();
    }
}
