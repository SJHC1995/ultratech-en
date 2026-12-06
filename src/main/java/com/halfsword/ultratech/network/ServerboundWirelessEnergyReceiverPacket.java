package com.halfsword.ultratech.network;

import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ServerboundWirelessEnergyReceiverPacket(BlockPos pos, int action) {
    public static final int CYCLE_PRIORITY = 0;
    public static final int TOGGLE_STANDBY = 1;

    public static void encode(ServerboundWirelessEnergyReceiverPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeVarInt(packet.action);
    }

    public static ServerboundWirelessEnergyReceiverPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundWirelessEnergyReceiverPacket(buffer.readBlockPos(), buffer.readVarInt());
    }

    public static void handle(ServerboundWirelessEnergyReceiverPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.level().isLoaded(packet.pos) || player.blockPosition().distSqr(packet.pos) > 64.0D) {
                return;
            }
            BlockEntity blockEntity = player.level().getBlockEntity(packet.pos);
            if (blockEntity instanceof WirelessPowerBlockEntity wireless && wireless.component().isEnergyReceiver()) {
                wireless.setOwner(player);
                if (packet.action == CYCLE_PRIORITY) {
                    wireless.cycleReceiverPriority();
                } else if (packet.action == TOGGLE_STANDBY) {
                    wireless.toggleReceiverStandby();
                }
            }
        });
        context.setPacketHandled(true);
    }
}
