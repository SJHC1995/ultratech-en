package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.block.HydraulicDeviceBlock;
import com.halfsword.ultratech.content.HydraulicDeviceSpec;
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
 * Validates the optical furnace and drawing tower before their shared
 * industrial-process runtime is permitted to advance.
 */
public final class OpticalMultiblockMachineBlockEntity extends IndustrialProcessMachineBlockEntity {
    private static final int VALIDATION_INTERVAL = 20;
    private int validationCooldown;
    private boolean structureReady;

    public OpticalMultiblockMachineBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine) {
        super(pos, state, machine, ModBlockEntities.OPTICAL_MULTIBLOCK_MACHINE.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OpticalMultiblockMachineBlockEntity machine) {
        if (++machine.validationCooldown >= VALIDATION_INTERVAL) {
            machine.validationCooldown = 0;
            machine.structureReady = machine.hasRequiredStructure();
        }
        if (machine.structureReady) {
            IndustrialProcessMachineBlockEntity.serverTick(level, pos, state, machine);
        }
    }

    @Override
    protected int getMachineStatusPrimary() {
        return structureReady ? 1 : 0;
    }

    private boolean hasRequiredStructure() {
        if (level == null || !(getBlockState().getBlock() instanceof IndustrialProcessMachineBlock)) {
            return false;
        }
        StructureSpec spec = StructureSpec.forMachine(getMachine().id());
        if (spec == null) {
            return false;
        }
        Direction facing = getBlockState().getValue(IndustrialProcessMachineBlock.FACING);
        Direction right = facing.getClockWise();
        int vents = 0;
        int circuitry = 0;

        for (int y = 0; y < spec.height(); y++) {
            for (int width = -1; width <= 1; width++) {
                for (int depth = 0; depth < 3; depth++) {
                    if (y == 0 && width == 0 && depth == 0) {
                        continue;
                    }
                    BlockPos member = worldPosition.relative(right, width).above(y).relative(facing, depth);
                    BlockState memberState = level.getBlockState(member);
                    if (memberState.is(ModBlocks.multiblockComponent(spec.tier(), MultiblockComponentType.MACHINE_VENT).get())) {
                        vents++;
                    } else if (memberState.is(ModBlocks.multiblockComponent(spec.tier(),
                            MultiblockComponentType.MACHINE_CIRCUITRY).get())) {
                        circuitry++;
                    } else if (!isCasing(memberState.getBlock(), spec.tier())) {
                        return false;
                    }
                }
            }
        }
        return vents >= spec.requiredVents() && circuitry >= 1
                && (!spec.requiresVacuumPump() || hasAdjacentVacuumPump());
    }

    private boolean hasAdjacentVacuumPump() {
        if (level == null) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(worldPosition.relative(direction)).getBlock() instanceof HydraulicDeviceBlock device
                    && device.spec().kind() == HydraulicDeviceSpec.Kind.VACUUM_PUMP) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCasing(Block block, MultiblockTier tier) {
        return block == ModBlocks.multiblockCasing(tier).get()
                || block == ModBlocks.multiblockComponent(tier,
                MultiblockComponentType.REINFORCED_MACHINE_CASING).get();
    }

    private record StructureSpec(MultiblockTier tier, int height, int requiredVents, boolean requiresVacuumPump) {
        private static StructureSpec forMachine(String id) {
            return switch (id) {
                case "optical_glass_melting_furnace" -> new StructureSpec(MultiblockTier.ELITE, 4, 2, false);
                case "optical_fiber_drawing_tower" -> new StructureSpec(MultiblockTier.ULTIMATE, 6, 2, false);
                case "quantum_mbe_system" -> new StructureSpec(MultiblockTier.SINGULARITY, 4, 2, true);
                case "ceramic_high_temperature_sintering_furnace" -> new StructureSpec(MultiblockTier.ELITE, 3, 2, false);
                case "ceramic_hot_isostatic_press" -> new StructureSpec(MultiblockTier.ELITE, 3, 2, true);
                case "heat_pump_system" -> new StructureSpec(MultiblockTier.ADVANCED, 3, 1, false);
                case "circulating_cooling_water_system" -> new StructureSpec(MultiblockTier.ADVANCED, 3, 2, false);
                case "lunar_mining_platform" -> new StructureSpec(MultiblockTier.ULTIMATE, 3, 2, false);
                case "vacuum_induction_melting_furnace" -> new StructureSpec(MultiblockTier.ULTIMATE, 3, 2, true);
                case "superalloy_vacuum_arc_remelting_furnace" -> new StructureSpec(MultiblockTier.SINGULARITY, 3, 2, true);
                case "electroslag_remelting_furnace" -> new StructureSpec(MultiblockTier.SINGULARITY, 3, 2, false);
                default -> null;
            };
        }
    }
}
