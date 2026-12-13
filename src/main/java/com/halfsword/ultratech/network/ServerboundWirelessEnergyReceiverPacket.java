package com.halfsword.ultratech.network;

import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import com.halfsword.ultratech.menu.WirelessPowerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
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
        context.enqueueWork(() -> handleOnServer(context.getSender(), packet));
        context.setPacketHandled(true);
    }

    /** Validates and applies a decoded request on the server thread. */
    public static void handleOnServer(ServerPlayer player, ServerboundWirelessEnergyReceiverPacket packet) {
        if (packet.action != CYCLE_PRIORITY && packet.action != TOGGLE_STANDBY) {
            return;
        }
        WirelessPowerBlockEntity wireless = WirelessPowerMenu.configurationTarget(player, packet.pos);
        if (wireless != null && wireless.component().isEnergyReceiver()) {
            if (packet.action == CYCLE_PRIORITY) {
                wireless.cycleReceiverPriority();
            } else if (packet.action == TOGGLE_STANDBY) {
                wireless.toggleReceiverStandby();
            }
        }
    }

}
