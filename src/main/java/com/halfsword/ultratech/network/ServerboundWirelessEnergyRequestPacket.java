package com.halfsword.ultratech.network;

import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.menu.WirelessPowerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ServerboundWirelessEnergyRequestPacket(BlockPos pos, long deltaFe) {
    public static void encode(ServerboundWirelessEnergyRequestPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeVarLong(packet.deltaFe);
    }

    public static ServerboundWirelessEnergyRequestPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundWirelessEnergyRequestPacket(buffer.readBlockPos(), buffer.readVarLong());
    }

    public static void handle(ServerboundWirelessEnergyRequestPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> handleOnServer(context.getSender(), packet));
        context.setPacketHandled(true);
    }

    /** Validates and applies a decoded request on the server thread. */
    public static void handleOnServer(ServerPlayer player, ServerboundWirelessEnergyRequestPacket packet) {
        WirelessPowerBlockEntity wireless = WirelessPowerMenu.configurationTarget(player, packet.pos);
        if (wireless != null && wireless.component() == WirelessPowerComponent.ENERGY_REQUEST_TERMINAL) {
            wireless.adjustTargetRequestFe(packet.deltaFe);
        }
    }

}
