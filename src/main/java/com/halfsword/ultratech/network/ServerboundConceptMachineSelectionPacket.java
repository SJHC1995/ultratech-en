package com.halfsword.ultratech.network;

import com.halfsword.ultratech.blockentity.ConceptMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ServerboundConceptMachineSelectionPacket(BlockPos pos, int selection) {
    public static void encode(ServerboundConceptMachineSelectionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeVarInt(packet.selection);
    }

    public static ServerboundConceptMachineSelectionPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundConceptMachineSelectionPacket(buffer.readBlockPos(), buffer.readVarInt());
    }

    public static void handle(ServerboundConceptMachineSelectionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.level().isLoaded(packet.pos)
                    || player.blockPosition().distSqr(packet.pos) > 64.0D) return;
            BlockEntity entity = player.level().getBlockEntity(packet.pos);
            if (entity instanceof ConceptMachineBlockEntity machine) {
                machine.setSelectedVariant(packet.selection);
            }
        });
        context.setPacketHandled(true);
    }
}
