package com.halfsword.ultratech.network;

import com.halfsword.ultratech.blockentity.CosmicMegamachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ServerboundCosmicMegamachineSelectionPacket(BlockPos pos, int interval) {
    public static void encode(ServerboundCosmicMegamachineSelectionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeVarInt(packet.interval);
    }

    public static ServerboundCosmicMegamachineSelectionPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundCosmicMegamachineSelectionPacket(buffer.readBlockPos(), buffer.readVarInt());
    }

    public static void handle(ServerboundCosmicMegamachineSelectionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.level().isLoaded(packet.pos)
                    || player.blockPosition().distSqr(packet.pos) > 64.0D) return;
            BlockEntity entity = player.level().getBlockEntity(packet.pos);
            if (entity instanceof CosmicMegamachineBlockEntity machine) {
                machine.setInterval(packet.interval);
            }
        });
        context.setPacketHandled(true);
    }
}
