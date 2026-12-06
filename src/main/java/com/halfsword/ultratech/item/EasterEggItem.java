package com.halfsword.ultratech.item;

import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class EasterEggItem extends Item {
    public enum Kind {
        STEAM_CACTUS_JUICE,
        CHARRED_CACTUS_SLICE,
        VOID_RECEIPT,
        SIGNAL_FLARE
    }

    private final Kind kind;

    public EasterEggItem(Kind kind, Properties properties) {
        super(withFood(kind, properties));
        this.kind = kind;
    }

    private static Properties withFood(Kind kind, Properties properties) {
        if (kind == Kind.STEAM_CACTUS_JUICE) {
            return properties.food(new FoodProperties.Builder().nutrition(1).saturationMod(0.1F).alwaysEat().build());
        }
        if (kind == Kind.CHARRED_CACTUS_SLICE) {
            return properties.food(new FoodProperties.Builder().nutrition(2).saturationMod(0.15F).alwaysEat().build());
        }
        return properties;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            if (kind == Kind.STEAM_CACTUS_JUICE) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
                player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.cactus_taunt")
                        .withStyle(ChatFormatting.GREEN), true);
            } else if (kind == Kind.CHARRED_CACTUS_SLICE) {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0));
                player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.charred_cactus_ready")
                        .withStyle(ChatFormatting.GOLD), true);
            }
        }
        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && kind == Kind.VOID_RECEIPT) {
            player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.void_receipt")
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return InteractionResultHolder.success(stack);
        }
        return super.use(level, player, hand);
    }

    @Override
    public net.minecraft.world.InteractionResult useOn(UseOnContext context) {
        if (kind != Kind.SIGNAL_FLARE || context.getLevel().isClientSide) {
            return super.useOn(context);
        }
        ServerLevel level = (ServerLevel) context.getLevel();
        Player player = context.getPlayer();
        BlockPos target = context.getClickedPos().above();
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D,
                80, 0.35D, 8.0D, 0.35D, 0.04D);
        if (level.random.nextFloat() < 0.10F) {
            BlockPos cratePos = target;
            while (cratePos.getY() < level.getMaxBuildHeight() - 1 && !level.getBlockState(cratePos).canBeReplaced()) {
                cratePos = cratePos.above();
            }
            BlockState crate = ModBlocks.MANTLE_CARGO_CRATE.get().defaultBlockState();
            level.setBlockAndUpdate(cratePos, crate);
            level.playSound(null, cratePos, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.BLOCKS, 0.9F, 1.15F);
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.mantle_drop"), true);
            }
        }
        if (player == null || !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return net.minecraft.world.InteractionResult.CONSUME;
    }

    public static Properties collectibleProperties() {
        return new Properties().stacksTo(64).rarity(net.minecraft.world.item.Rarity.UNCOMMON);
    }
}
