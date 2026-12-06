package com.halfsword.ultratech.block;

import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@SuppressWarnings({"deprecation", "removal"})

public final class EasterEggBlock extends Block {
    @SuppressWarnings({"deprecation", "removal"})
    public enum Kind {
        STEAM_CACTUS, CHARRED_CACTUS, BUGGED_MACHINE, LEGACY_WRECK, WILD_CALCULATOR,
        CAT_ORE, CAT_PAW_PRINT, MANTLE_CARGO_CRATE, DAMAGED_CONSOLE, RUSTY_SAFE, MINING_ROBOT
    }

    private final Kind kind;

    public EasterEggBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel server = (ServerLevel) level;
        switch (kind) {
            case STEAM_CACTUS -> {
                server.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D,
                        18, 0.25D, 0.35D, 0.25D, 0.04D);
                popResource(level, pos, new ItemStack(ModItems.DISTILLED_CACTUS_JUICE.get()));
                server.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.65F, 1.35F);
            }
            case CHARRED_CACTUS -> {
                server.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D,
                        24, 0.35D, 0.55D, 0.35D, 0.06D);
                popResource(level, pos, new ItemStack(ModItems.CHARRED_CACTUS_SLICE.get()));
                server.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            case BUGGED_MACHINE -> player.displayClientMessage(Component.literal("Segmentation Fault (core dumped)")
                    .withStyle(ChatFormatting.YELLOW), true);
            case LEGACY_WRECK -> player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.legacy_wreck")
                    .withStyle(ChatFormatting.GRAY), true);
            case WILD_CALCULATOR -> {
                int value = server.random.nextInt(10_000);
                boolean accurate = server.random.nextInt(1_000) == 0;
                player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.calculator_result",
                        accurate ? "42" : Integer.toString(value)), true);
                if (accurate) {
                    popResource(level, pos, new ItemStack(ModItems.PERFECT_CALCULATOR.get()));
                    level.destroyBlock(pos, false);
                }
            }
            case CAT_ORE -> server.playSound(null, pos, SoundEvents.CAT_AMBIENT, SoundSource.BLOCKS, 0.8F, 1.0F);
            case MANTLE_CARGO_CRATE -> {
                float roll = server.random.nextFloat();
                ItemStack reward = roll < 0.5F ? new ItemStack(ModItems.STEEL_INGOT.get(), 4 + server.random.nextInt(5))
                        : roll < 0.8F ? new ItemStack(ModItems.BASIC_CIRCUIT.get(), 1 + server.random.nextInt(3))
                        : roll < 0.95F ? new ItemStack(ModItems.MANTLE_COAT.get())
                        : new ItemStack(ModItems.MANTLE_LOGISTICS_NOTE.get());
                popResource(level, pos, reward);
                server.playSound(null, pos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.9F, 0.9F);
                level.destroyBlock(pos, false);
            }
            case DAMAGED_CONSOLE -> player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.ruin_console")
                    .withStyle(ChatFormatting.GRAY), true);
            case RUSTY_SAFE -> player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.rusty_safe")
                    .withStyle(ChatFormatting.GRAY), true);
            case MINING_ROBOT -> player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.mining_robot")
                    .withStyle(ChatFormatting.DARK_GRAY), true);
            default -> {
            }
        }
        return InteractionResult.CONSUME;
    }
}
