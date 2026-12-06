package com.halfsword.ultratech.ruins;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltraTech.MODID)
public final class RuinWorldEvents {
    private RuinWorldEvents() {
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
            PlanetaryRuinGenerator.generateChunkPart(level, chunk);
        }
    }

    @SubscribeEvent
    public static void onRuinBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer().level() instanceof ServerLevel level)) {
            return;
        }
        if (!isRuinBlock(event.getState().getBlock())) {
            return;
        }
        Player player = event.getPlayer();
        boolean excavator = player.getMainHandItem().is(ModItems.RUINS_EXCAVATOR.get());
        if (!excavator && !player.getAbilities().instabuild) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.ultratech.ruins.excavator_required")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (event.getState().is(ModBlocks.ANCIENT_CORE.get())) {
            RuinSite site = RuinLocator.nearest(level, event.getPos(), 96);
            if (site != null) {
                net.minecraft.world.level.block.Block.popResource(level, event.getPos(),
                        new net.minecraft.world.item.ItemStack(site.planet().artifacts().get(site.variant() % site.planet().artifacts().size()).get(), 2));
                net.minecraft.world.level.block.Block.popResource(level, event.getPos(),
                        new net.minecraft.world.item.ItemStack(ModItems.UNANALYSED_ARTIFACT.get(), 2));
                RuinExplorationSavedData.get(level.getServer()).explore(player.getUUID(), site);
                player.displayClientMessage(Component.translatable("message.ultratech.ruins.core_recovered",
                        Component.translatable("ruin.ultratech." + site.planet().id())).withStyle(ChatFormatting.AQUA), true);
            }
        }
    }

    private static boolean isRuinBlock(net.minecraft.world.level.block.Block block) {
        return block == ModBlocks.WEATHERED_METAL_BLOCK.get()
                || block == ModBlocks.WEATHERED_GLASS.get()
                || block == ModBlocks.ANCIENT_STEEL.get()
                || block == ModBlocks.ANCIENT_CIRCUITRY.get()
                || block == ModBlocks.ANCIENT_CORE.get()
                || block == ModBlocks.ANCIENT_LOCKED_DOOR.get();
    }
}
