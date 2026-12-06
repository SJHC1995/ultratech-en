package com.halfsword.ultratech.worldgen;

import com.halfsword.ultratech.block.RubberLogBlock;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.List;

public final class RubberTreeGenerator {
    private static final Direction[] HORIZONTAL_DIRECTIONS = {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };

    private RubberTreeGenerator() {
    }

    public static boolean grow(LevelAccessor level, BlockPos origin, RandomSource random) {
        int trunkHeight = 5 + random.nextInt(3);
        if (!canGrowAt(level, origin, trunkHeight)) {
            return false;
        }

        level.setBlock(origin, Blocks.AIR.defaultBlockState(), 4);
        int resinNodes = 2 + random.nextInt(2);
        List<BlockPos> crownCenters = new ArrayList<>();

        for (int y = 0; y < trunkHeight; y++) {
            BlockPos trunkPos = origin.above(y);
            boolean canHaveResin = y >= 1 && y < trunkHeight - 1 && resinNodes > 0;
            int remainingResinSegments = trunkHeight - 1 - y;
            if (canHaveResin && (random.nextFloat() < 0.48F || remainingResinSegments <= resinNodes)) {
                placeLog(level, trunkPos, HORIZONTAL_DIRECTIONS[random.nextInt(HORIZONTAL_DIRECTIONS.length)],
                        RubberLogBlock.ResinState.WET);
                resinNodes--;
            } else {
                placeLog(level, trunkPos, Direction.NORTH, RubberLogBlock.ResinState.NONE);
            }
        }

        BlockPos crown = origin.above(trunkHeight - 1);
        crownCenters.add(crown);
        int protrusions = 2 + random.nextInt(2);
        boolean[] usedDirections = new boolean[HORIZONTAL_DIRECTIONS.length];
        for (int i = 0; i < protrusions; i++) {
            int index;
            do {
                index = random.nextInt(HORIZONTAL_DIRECTIONS.length);
            } while (usedDirections[index]);
            usedDirections[index] = true;

            BlockPos fork = crown.relative(HORIZONTAL_DIRECTIONS[index]);
            placeLog(level, fork, Direction.NORTH, RubberLogBlock.ResinState.NONE);
            placeLog(level, fork.above(), Direction.NORTH, RubberLogBlock.ResinState.NONE);
            crownCenters.add(fork.above());
        }

        for (BlockPos center : crownCenters) {
            addLeafCrown(level, center);
        }
        return true;
    }

    private static boolean canGrowAt(LevelAccessor level, BlockPos origin, int trunkHeight) {
        if (!isValidSoil(level.getBlockState(origin.below()))) {
            return false;
        }

        for (int y = 0; y <= trunkHeight + 3; y++) {
            int radius = y < trunkHeight - 2 ? 0 : 3;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (!canReplaceForTree(level.getBlockState(origin.offset(x, y, z)))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean isValidSoil(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.PODZOL);
    }

    private static boolean canReplaceForTree(BlockState state) {
        return state.isAir()
                || state.is(ModBlocks.RUBBER_TREE_SAPLING.get())
                || state.is(BlockTags.LEAVES)
                || state.canBeReplaced();
    }

    private static void placeLog(LevelAccessor level, BlockPos pos, Direction resinFace, RubberLogBlock.ResinState resinState) {
        BlockState state = ModBlocks.RUBBER_LOG.get().defaultBlockState()
                .setValue(RubberLogBlock.AXIS, Direction.Axis.Y)
                .setValue(RubberLogBlock.RESIN_FACE, resinFace)
                .setValue(RubberLogBlock.RESIN_STATE, resinState);
        level.setBlock(pos, state, 19);
    }

    private static void addLeafCrown(LevelAccessor level, BlockPos center) {
        for (int y = -2; y <= 2; y++) {
            int radius = switch (Math.abs(y)) {
                case 0 -> 3;
                case 1 -> 2;
                default -> 1;
            };
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (Math.abs(x) + Math.abs(z) > radius + 1) {
                        continue;
                    }
                    BlockPos leafPos = center.offset(x, y, z);
                    if (canReplaceForTree(level.getBlockState(leafPos))) {
                        BlockState leaves = ModBlocks.RUBBER_LEAVES.get().defaultBlockState()
                                .setValue(LeavesBlock.DISTANCE, 1)
                                .setValue(LeavesBlock.PERSISTENT, false);
                        level.setBlock(leafPos, leaves, 19);
                    }
                }
            }
        }
    }
}
