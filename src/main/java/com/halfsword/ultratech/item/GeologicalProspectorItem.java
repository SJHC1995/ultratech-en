package com.halfsword.ultratech.item;

import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@SuppressWarnings({"deprecation", "removal"})

public class GeologicalProspectorItem extends Item {
    private static final int HORIZONTAL_RADIUS = 128;
    private static final int MIN_Y = 10;
    private static final int MAX_Y = 80;
    private static final int STEP = 4;

    public GeologicalProspectorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        BlockPos origin = player.blockPosition();
        ScanResult result = scan(serverLevel, origin);
        if (result.found()) {
            player.displayClientMessage(Component.translatable("message.ultratech.geological_prospector.found",
                    result.distance(), direction(origin, result.pos()), result.name()), true);
            serverLevel.playSound(null, origin, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.7F, 1.4F);
        } else {
            player.displayClientMessage(Component.translatable("message.ultratech.geological_prospector.none"), true);
            serverLevel.playSound(null, origin, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6F, 0.8F);
        }

        stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
        player.getCooldowns().addCooldown(this, 40);
        return InteractionResultHolder.success(stack);
    }

    private ScanResult scan(ServerLevel level, BlockPos origin) {
        BlockPos nearest = null;
        String nearestName = "";
        int nearestDistance = Integer.MAX_VALUE;
        int minY = Math.max(level.getMinBuildHeight(), MIN_Y);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, MAX_Y);

        for (int dx = -HORIZONTAL_RADIUS; dx <= HORIZONTAL_RADIUS; dx += STEP) {
            for (int dz = -HORIZONTAL_RADIUS; dz <= HORIZONTAL_RADIUS; dz += STEP) {
                BlockPos column = origin.offset(dx, 0, dz);
                if (!level.hasChunkAt(column)) {
                    continue;
                }
                for (int y = minY; y <= maxY; y += STEP) {
                    BlockPos pos = new BlockPos(column.getX(), y, column.getZ());
                    String deposit = depositName(level.getBlockState(pos));
                    if (deposit.isEmpty()) {
                        continue;
                    }
                    int distance = Math.floorDiv((int) Math.sqrt(origin.distSqr(pos)), 1);
                    if (distance < nearestDistance) {
                        nearest = pos;
                        nearestName = deposit;
                        nearestDistance = distance;
                    }
                }
            }
        }
        return nearest == null ? ScanResult.none() : new ScanResult(nearest, nearestDistance, nearestName);
    }

    private String depositName(BlockState state) {
        Block block = state.getBlock();
        if (block == ModBlocks.OIL_SAND_ORE.get()) {
            return Component.translatable("block.ultratech.oil_sand_ore").getString();
        }
        if (block == ModBlocks.OIL_SHALE_ORE.get()) {
            return Component.translatable("block.ultratech.oil_shale_ore").getString();
        }
        if (block == ModFluids.FLUID_SETS.get("crude_oil").block.get()) {
            return Component.translatable("block.ultratech.crude_oil_fluid").getString();
        }
        if (block == ModFluids.FLUID_SETS.get("heavy_crude_oil").block.get()) {
            return Component.translatable("block.ultratech.heavy_crude_oil_fluid").getString();
        }
        return "";
    }

    private String direction(BlockPos origin, BlockPos target) {
        int dx = target.getX() - origin.getX();
        int dz = target.getZ() - origin.getZ();
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx > 0 ? "E" : "W";
        }
        return dz > 0 ? "S" : "N";
    }

    private record ScanResult(BlockPos pos, int distance, String name) {
        private static ScanResult none() {
            return new ScanResult(BlockPos.ZERO, 0, "");
        }

        private boolean found() {
            return !name.isEmpty();
        }
    }
}
