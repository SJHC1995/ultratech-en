package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Validates the three cryogenic industrial buildings declared by the design:
 * the 3x3x6 air fractionation column, 3x3x4 insulated tank, and 3x3x5
 * dilution refrigerator. Their normal item/fluid/FE processing stays on the
 * shared industrial-process implementation.
 */
public final class CryogenicMultiblockMachineBlockEntity extends IndustrialProcessMachineBlockEntity {
    private static final int VALIDATION_INTERVAL = 20;
    private static final int STORAGE_EVAPORATION_INTERVAL = 200;
    private static final int AMBIENT_TEMPERATURE_MILLIKELVIN = 293_000;
    private static final int TARGET_DILUTION_TEMPERATURE_MILLIKELVIN = 10;
    private static final int COOLING_RATE_MILLIKELVIN = 1_000;
    private static final int WARMING_RATE_MILLIKELVIN = 500;
    private int validationCooldown;
    private int evaporationCooldown;
    private int dilutionTemperatureMilliKelvin = AMBIENT_TEMPERATURE_MILLIKELVIN;
    private int lastEvaporationLoss;
    private boolean structureReady;

    public CryogenicMultiblockMachineBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine) {
        super(pos, state, machine, ModBlockEntities.CRYOGENIC_MULTIBLOCK_MACHINE.get());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CryogenicMultiblockMachineBlockEntity machine) {
        if (++machine.validationCooldown >= VALIDATION_INTERVAL) {
            machine.validationCooldown = 0;
            machine.structureReady = machine.hasRequiredStructure();
        }
        if (machine.structureReady) {
            IndustrialProcessMachineBlockEntity.serverTick(level, pos, state, machine);
        }
        machine.tickCryogenicState();
    }

    public boolean structureReady() {
        return structureReady;
    }

    @Override
    protected int getMachineStatusPrimary() {
        return switch (getMachine().id()) {
            case "dilution_refrigerator" -> dilutionTemperatureMilliKelvin;
            case "cryogenic_storage_tank" -> lastEvaporationLoss;
            default -> structureReady ? 1 : 0;
        };
    }

    @Override
    protected int getMachineStatusSecondary() {
        return structureReady ? 1 : 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("cryogenic_evaporation_cooldown", evaporationCooldown);
        tag.putInt("cryogenic_temperature_mk", dilutionTemperatureMilliKelvin);
        tag.putInt("cryogenic_last_evaporation", lastEvaporationLoss);
        tag.putBoolean("cryogenic_structure_ready", structureReady);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        evaporationCooldown = tag.getInt("cryogenic_evaporation_cooldown");
        dilutionTemperatureMilliKelvin = tag.contains("cryogenic_temperature_mk")
                ? tag.getInt("cryogenic_temperature_mk") : AMBIENT_TEMPERATURE_MILLIKELVIN;
        lastEvaporationLoss = tag.getInt("cryogenic_last_evaporation");
        structureReady = tag.getBoolean("cryogenic_structure_ready");
    }

    private void tickCryogenicState() {
        if ("cryogenic_storage_tank".equals(getMachine().id())) {
            if (++evaporationCooldown >= STORAGE_EVAPORATION_INTERVAL) {
                evaporationCooldown = 0;
                lastEvaporationLoss = structureReady ? evaporateOutputFluids(1) : 0;
            }
            return;
        }
        if ("dilution_refrigerator".equals(getMachine().id())) {
            if (structureReady && isProcessing()) {
                dilutionTemperatureMilliKelvin = Math.max(TARGET_DILUTION_TEMPERATURE_MILLIKELVIN,
                        dilutionTemperatureMilliKelvin - COOLING_RATE_MILLIKELVIN);
            } else {
                dilutionTemperatureMilliKelvin = Math.min(AMBIENT_TEMPERATURE_MILLIKELVIN,
                        dilutionTemperatureMilliKelvin + WARMING_RATE_MILLIKELVIN);
            }
        }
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
                    if (memberState.is(ModBlocks.multiblockComponent(spec.tier(),
                            MultiblockComponentType.MACHINE_VENT).get())) {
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
        return vents >= spec.requiredVents() && circuitry >= 1;
    }

    private static boolean isCasing(Block block, MultiblockTier tier) {
        return block == ModBlocks.multiblockCasing(tier).get()
                || block == ModBlocks.multiblockComponent(tier,
                MultiblockComponentType.REINFORCED_MACHINE_CASING).get();
    }

    private record StructureSpec(MultiblockTier tier, int height, int requiredVents) {
        private static StructureSpec forMachine(String id) {
            return switch (id) {
                case "air_fractionation_column" -> new StructureSpec(MultiblockTier.ADVANCED, 6, 2);
                case "cryogenic_storage_tank" -> new StructureSpec(MultiblockTier.ELITE, 4, 2);
                case "dilution_refrigerator" -> new StructureSpec(MultiblockTier.ULTIMATE, 5, 2);
                default -> null;
            };
        }
    }
}
