package com.halfsword.ultratech.network;

import com.halfsword.ultratech.blockentity.ResearchTerminalBlockEntity;
import com.halfsword.ultratech.menu.ResearchTerminalMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Selects and starts one concrete machine blueprint at a research terminal. */
public record ServerboundResearchSelectionPacket(BlockPos pos, String researchId) {
    private static final int MAX_RESEARCH_ID_LENGTH = 128;

    public static void encode(ServerboundResearchSelectionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeUtf(packet.researchId == null ? "" : packet.researchId, MAX_RESEARCH_ID_LENGTH);
    }

    public static ServerboundResearchSelectionPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundResearchSelectionPacket(buffer.readBlockPos(), buffer.readUtf(MAX_RESEARCH_ID_LENGTH));
    }

    public static void handle(ServerboundResearchSelectionPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !(player.containerMenu instanceof ResearchTerminalMenu menu)
                    || !menu.terminalPosition().equals(packet.pos) || !player.level().isLoaded(packet.pos)
                    || player.blockPosition().distSqr(packet.pos) > 64.0D) {
                return;
            }
            BlockEntity entity = player.level().getBlockEntity(packet.pos);
            if (entity instanceof ResearchTerminalBlockEntity terminal) {
                terminal.requestResearch(player, packet.researchId);
            }
        });
        context.setPacketHandled(true);
    }
}
