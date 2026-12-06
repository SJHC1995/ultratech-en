package com.halfsword.ultratech.item;

import com.halfsword.ultratech.api.energy.CapabilityBigEnergy;
import com.halfsword.ultratech.api.energy.IBigEnergyStorage;
import com.halfsword.ultratech.ruins.RuinExplorationSavedData;
import com.halfsword.ultratech.ruins.RuinLocator;
import com.halfsword.ultratech.ruins.RuinSite;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class ArchaeologicalScannerItem extends Item {
    public static final BigInteger SCAN_COST = BigInteger.valueOf(5_000_000_000L);
    private final int tier;

    public ArchaeologicalScannerItem(int tier, Properties properties) {
        super(properties.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));
        this.tier = tier;
    }

    public int tier() {
        return tier;
    }

    public int range() {
        return 6_400 + (tier - 1) * 3_200;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        RuinSite site = RuinLocator.nearest(serverLevel, player.blockPosition(), range());
        if (site == null) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.ruins.scanner_no_signal")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.success(stack);
        }
        if (!serverPlayer.getAbilities().instabuild && !consumeNearbyBigEnergy(serverLevel, player.blockPosition(), SCAN_COST)) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.ruins.scanner_need_energy", SCAN_COST)
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        RuinExplorationSavedData.get(serverLevel.getServer()).discover(serverPlayer.getUUID(), site);
        long dx = site.x() - player.getBlockX();
        long dz = site.z() - player.getBlockZ();
        long distance = Math.round(Math.sqrt(dx * dx + dz * dz));
        String direction = direction(dx, dz);
        stack.getOrCreateTag().putInt("ruin_target_x", site.x());
        stack.getOrCreateTag().putInt("ruin_target_z", site.z());
        stack.getOrCreateTag().putString("ruin_target_planet", site.planet().id());
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.ruins.scanner_target",
                Component.translatable("ruin.ultratech." + site.planet().id()), direction, distance, site.x(), site.z())
                .withStyle(ChatFormatting.AQUA), false);
        return InteractionResultHolder.success(stack);
    }

    private static boolean consumeNearbyBigEnergy(ServerLevel level, BlockPos origin, BigInteger cost) {
        List<IBigEnergyStorage> storages = new ArrayList<>();
        BigInteger available = BigInteger.ZERO;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -4, -8), origin.offset(8, 4, 8))) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity == null) {
                continue;
            }
            IBigEnergyStorage energy = entity.getCapability(CapabilityBigEnergy.BIG_ENERGY).orElse(null);
            if (energy == null || !energy.canExtractBig()) {
                continue;
            }
            storages.add(energy);
            BigInteger extracted = energy.extractEnergy(cost.subtract(available), true);
            available = available.add(extracted);
            if (available.compareTo(cost) >= 0) {
                break;
            }
        }
        if (available.compareTo(cost) < 0) {
            return false;
        }

        BigInteger remaining = cost;
        for (IBigEnergyStorage energy : storages) {
            BigInteger extracted = energy.extractEnergy(remaining, false);
            remaining = remaining.subtract(extracted);
            if (remaining.signum() <= 0) {
                return true;
            }
        }
        return false;
    }

    private static String direction(long dx, long dz) {
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx > 0 ? "E" : "W";
        }
        return dz > 0 ? "S" : "N";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.archaeological_scanner.range", range()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.archaeological_scanner.cost", SCAN_COST).withStyle(ChatFormatting.GOLD));
        if (stack.hasTag() && stack.getTag().contains("ruin_target_x")) {
            tooltip.add(Component.translatable("tooltip.ultratech.archaeological_scanner.target",
                    stack.getTag().getString("ruin_target_planet"),
                    stack.getTag().getInt("ruin_target_x"), stack.getTag().getInt("ruin_target_z"))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
