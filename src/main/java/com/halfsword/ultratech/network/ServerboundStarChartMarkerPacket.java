package com.halfsword.ultratech.network;

import com.halfsword.ultratech.content.StarChartMarkerStore;
import com.halfsword.ultratech.menu.StarChartMarkerTerminalMenu;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ServerboundStarChartMarkerPacket(BlockPos pos, String body, int slot, String text, String color) {
    public static void encode(ServerboundStarChartMarkerPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeUtf(packet.body, 64);
        buffer.writeVarInt(packet.slot);
        buffer.writeUtf(packet.text, StarChartMarkerStore.MAX_TEXT_LENGTH);
        buffer.writeUtf(packet.color, 16);
    }

    public static ServerboundStarChartMarkerPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundStarChartMarkerPacket(
                buffer.readBlockPos(),
                buffer.readUtf(64),
                buffer.readVarInt(),
                buffer.readUtf(StarChartMarkerStore.MAX_TEXT_LENGTH),
                buffer.readUtf(16));
    }

    public static void handle(ServerboundStarChartMarkerPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.level().isLoaded(packet.pos)) {
                return;
            }
            if (player.blockPosition().distSqr(packet.pos) > 64.0D) {
                return;
            }
            if (!player.level().getBlockState(packet.pos).is(ModBlocks.STAR_CHART_MARKER_TERMINAL.get())) {
                return;
            }
            if (!StarChartMarkerStore.validBody(packet.body) || !StarChartMarkerTerminalMenu.isExplored(player, packet.body)) {
                return;
            }
            if (packet.slot < 0 || packet.slot >= StarChartMarkerStore.MAX_MARKERS_PER_BODY) {
                return;
            }
            StarChartMarkerStore.saveMarker(player, packet.body, packet.slot, packet.text, packet.color);
        });
        context.setPacketHandled(true);
    }
}
