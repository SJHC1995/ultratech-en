package com.halfsword.ultratech.item;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Mod.EventBusSubscriber(modid = UltraTech.MODID)
public class OrbitalAscentDeviceItem extends Item {
    private static final String ACTIVE_TAG = "ultratech_orbital_ascent_active";
    private static final String START_Y_TAG = "ultratech_orbital_ascent_start_y";
    private static final String TICKS_TAG = "ultratech_orbital_ascent_ticks";
    public static final String CREATIVE_SPACEFLIGHT_TAG = "ultratech_creative_spaceflight";
    public static final String FLIGHT_STRENGTH_TAG = "ultratech_flight_strength";
    private static final double TARGET_Y = 1000.0D;
    private static final double MIN_SPEED = 0.42D;
    private static final double MAX_SPEED = 7.5D;
    private static final int MAX_ASCENT_TICKS = 20 * 45;

    public OrbitalAscentDeviceItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        markCreativeSpaceflight(stack);
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!stack.getOrCreateTag().getBoolean(CREATIVE_SPACEFLIGHT_TAG)) {
            markCreativeSpaceflight(stack);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(stack);
        }

        CompoundTag data = serverPlayer.getPersistentData();
        if (serverPlayer.isShiftKeyDown()) {
            clearAscent(data);
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.orbital_ascent_device.cancelled").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.success(stack);
        }
        if (serverPlayer.getY() >= TARGET_Y) {
            serverPlayer.displayClientMessage(Component.translatable("message.ultratech.orbital_ascent_device.already_high").withStyle(ChatFormatting.AQUA), true);
            return InteractionResultHolder.success(stack);
        }

        data.putBoolean(ACTIVE_TAG, true);
        data.putDouble(START_Y_TAG, serverPlayer.getY());
        data.putInt(TICKS_TAG, 0);
        serverPlayer.resetFallDistance();
        serverPlayer.displayClientMessage(Component.translatable("message.ultratech.orbital_ascent_device.started").withStyle(ChatFormatting.AQUA), true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.orbital_ascent_device.role").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.ultratech.orbital_ascent_device.curve").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.ultratech.orbital_ascent_device.use").withStyle(ChatFormatting.GRAY));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(ACTIVE_TAG)) {
            return;
        }

        int ticks = data.getInt(TICKS_TAG) + 1;
        data.putInt(TICKS_TAG, ticks);
        if (player.getY() >= TARGET_Y || ticks > MAX_ASCENT_TICKS || player.isPassenger()) {
            finishAscent(player, data);
            return;
        }

        double startY = data.contains(START_Y_TAG) ? data.getDouble(START_Y_TAG) : player.getY();
        double totalDistance = Math.max(1.0D, TARGET_Y - startY);
        double progress = 1.0D - Math.max(0.0D, Math.min(1.0D, (TARGET_Y - player.getY()) / totalDistance));
        double exponential = (Math.exp(progress * 2.0D) - 1.0D) / (Math.exp(2.0D) - 1.0D);
        double speed = MIN_SPEED + (MAX_SPEED - MIN_SPEED) * exponential;
        double remaining = TARGET_Y - player.getY();
        double verticalSpeed = Math.min(speed, Math.max(0.08D, remaining * 0.45D));
        Vec3 movement = player.getDeltaMovement();
        player.setDeltaMovement(movement.x * 0.72D, verticalSpeed, movement.z * 0.72D);
        player.hurtMarked = true;
        player.resetFallDistance();

        if (player.level() instanceof ServerLevel serverLevel && ticks % 3 == 0) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.2D, player.getZ(), 6, 0.35D, 0.1D, 0.35D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() - 0.4D, player.getZ(), 5, 0.25D, 0.05D, 0.25D, 0.03D);
        }
    }

    private static void finishAscent(ServerPlayer player, CompoundTag data) {
        clearAscent(data);
        Vec3 movement = player.getDeltaMovement();
        player.setDeltaMovement(movement.x * 0.4D, 0.02D, movement.z * 0.4D);
        player.hurtMarked = true;
        player.resetFallDistance();
        player.displayClientMessage(Component.translatable("message.ultratech.orbital_ascent_device.finished").withStyle(ChatFormatting.AQUA), true);
    }

    private static void clearAscent(CompoundTag data) {
        data.remove(ACTIVE_TAG);
        data.remove(START_Y_TAG);
        data.remove(TICKS_TAG);
    }

    public static boolean isCreativeSpaceflight(ItemStack stack) {
        return !stack.hasTag()
                || stack.getOrCreateTag().getBoolean(CREATIVE_SPACEFLIGHT_TAG)
                || stack.getOrCreateTag().getInt(FLIGHT_STRENGTH_TAG) >= 1_000_000;
    }

    private static void markCreativeSpaceflight(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(CREATIVE_SPACEFLIGHT_TAG, true);
        tag.putInt(FLIGHT_STRENGTH_TAG, 1_000_000);
    }
}
