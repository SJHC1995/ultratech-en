package com.halfsword.ultratech.event;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.EasterEggBlock;
import com.halfsword.ultratech.block.IndustrialCropBlock;
import com.halfsword.ultratech.block.MechanicalGearboxBlock;
import com.halfsword.ultratech.block.StageMachineBlock;
import com.halfsword.ultratech.block.WoodenFluidPipeBlock;
import com.halfsword.ultratech.entity.EasterEggCreatureEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModEntityTypes;
import com.halfsword.ultratech.registry.ModItems;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = UltraTech.MODID)
@SuppressWarnings({"deprecation", "removal"})
public final class EasterEggEvents {
    private static final List<PendingMouse> PENDING_MICE = new ArrayList<>();
    private static final Object2LongOpenHashMap<UUID> IDLE_TICKS = new Object2LongOpenHashMap<>();
    private static final Object2LongOpenHashMap<UUID> PIPE_CLICKS = new Object2LongOpenHashMap<>();

    private EasterEggEvents() {
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getPlacedBlock().getBlock() != net.minecraft.world.level.block.Blocks.HAY_BLOCK) {
            return;
        }
        BlockPos origin = event.getPos();
        boolean gearboxNearby = BlockPos.betweenClosedStream(origin.offset(-2, -1, -2), origin.offset(2, 1, 2))
                .anyMatch(pos -> level.getBlockState(pos).getBlock() instanceof MechanicalGearboxBlock);
        if (gearboxNearby && level.random.nextFloat() < 0.05F) {
            PENDING_MICE.add(new PendingMouse(level.dimension(), origin.immutable(), level.getGameTime() + 600L));
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockState state = event.getState();
        if (state.getBlock() instanceof IndustrialCropBlock crop && crop.getAge(state) >= crop.getMaxAge()) {
            if (level.getBiome(event.getPos()).value().getBaseTemperature() > 1.5F && level.random.nextFloat() < 0.01F) {
                event.setCanceled(true);
                level.setBlockAndUpdate(event.getPos(), level.dimension() == Level.NETHER
                        ? ModBlocks.CHARRED_CACTUS.get().defaultBlockState()
                        : ModBlocks.STEAM_CACTUS.get().defaultBlockState());
            }
            return;
        }
        if (event.getPos().getY() < 30 && !(state.getBlock() instanceof EasterEggBlock) && level.random.nextFloat() < 0.005F) {
            event.setCanceled(true);
            level.setBlockAndUpdate(event.getPos(), ModBlocks.LEGACY_TECH_WRECK.get().defaultBlockState());
            player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.legacy_found"), true);
        }
    }

    @SubscribeEvent
    public static void onPipeClick(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)
                || !(level.getBlockState(event.getPos()).getBlock() instanceof WoodenFluidPipeBlock)) {
            return;
        }
        UUID id = player.getUUID();
        long now = level.getGameTime();
        long packed = PIPE_CLICKS.getOrDefault(id, 0L);
        long previousTick = packed >>> 2;
        int count = (int) (packed & 3L);
        if (now - previousTick > 40) {
            count = 0;
        }
        count++;
        PIPE_CLICKS.put(id, (now << 2) | Math.min(count, 3));
        if (count == 1 && level.random.nextFloat() < 0.005F) {
            player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.pipe_knock")
                    .withStyle(ChatFormatting.AQUA), true);
        }
        if (count >= 3) {
            EasterEggCreatureEntity ghost = ModEntityTypes.PIPE_GHOST.get().create(level);
            if (ghost != null) {
                ghost.moveTo(event.getPos().getX() + 0.5D, event.getPos().getY() + 1.0D, event.getPos().getZ() + 0.5D);
                level.addFreshEntity(ghost);
            }
            PIPE_CLICKS.removeLong(id);
        }
    }

    @SubscribeEvent
    public static void onCraft(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        ItemStack crafted = event.getCrafting();
        String path = crafted.getItem().builtInRegistryHolder().key().location().getPath();
        if ((path.contains("quantum") || path.contains("fusion") || path.contains("nihility") || path.contains("singularity"))
                && player.getRandom().nextFloat() < 0.02F) {
            crafted.shrink(crafted.getCount());
            player.getInventory().add(new ItemStack(ModBlocks.BUGGED_MACHINE.get()));
            player.displayClientMessage(Component.literal("Build output replaced by Programming Error Block.")
                    .withStyle(ChatFormatting.YELLOW), false);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        ServerLevel level = player.serverLevel();
        long ticks = IDLE_TICKS.getOrDefault(player.getUUID(), 0L);
        if (player.containerMenu != player.inventoryMenu || player.getDeltaMovement().horizontalDistanceSqr() > 0.0004D) {
            IDLE_TICKS.removeLong(player.getUUID());
            return;
        }
        ticks++;
        IDLE_TICKS.put(player.getUUID(), ticks);
        if (ticks >= 12_000L && ticks % 200L == 0L && level.random.nextFloat() < 0.20F && hasAdvancedMachine(level, player.blockPosition())) {
            EasterEggCreatureEntity cat = ModEntityTypes.INDUSTRIAL_CAT.get().create(level);
            if (cat != null) {
                cat.moveTo(player.getX() + 1.5D, player.getY(), player.getZ() + 1.5D);
                level.addFreshEntity(cat);
                player.displayClientMessage(Component.translatable("message.ultratech.easter_egg.industrial_cat_arrived"), true);
            }
            IDLE_TICKS.removeLong(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        PENDING_MICE.removeIf(pending -> {
            ServerLevel level = event.getServer().getLevel(pending.dimension());
            if (level == null || level.getGameTime() < pending.executeAt()) {
                return false;
            }
            EasterEggCreatureEntity mouse = ModEntityTypes.GEAR_MOUSE.get().create(level);
            if (mouse != null) {
                mouse.moveTo(pending.pos().getX() + 0.5D, pending.pos().getY() + 1.0D, pending.pos().getZ() + 0.5D);
                level.addFreshEntity(mouse);
            }
            return true;
        });
    }

    private static boolean hasAdvancedMachine(ServerLevel level, BlockPos origin) {
        return BlockPos.betweenClosedStream(origin.offset(-5, -3, -5), origin.offset(5, 3, 5))
                .map(level::getBlockState)
                .map(BlockState::getBlock)
                .anyMatch(block -> block instanceof StageMachineBlock machine && machine.machine().stage() >= 5);
    }

    private record PendingMouse(net.minecraft.resources.ResourceKey<Level> dimension, BlockPos pos, long executeAt) {
    }
}
