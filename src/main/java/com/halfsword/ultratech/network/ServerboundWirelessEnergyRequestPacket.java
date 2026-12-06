package com.halfsword.ultratech.network;

import com.halfsword.ultratech.blockentity.WirelessPowerBlockEntity;
import com.halfsword.ultratech.content.WirelessPowerComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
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
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.level().isLoaded(packet.pos)) {
                return;
            }
            if (player.blockPosition().distSqr(packet.pos) > 64.0D) {
                return;
            }
            BlockEntity blockEntity = player.level().getBlockEntity(packet.pos);
            if (blockEntity instanceof WirelessPowerBlockEntity wireless && wireless.component() == WirelessPowerComponent.ENERGY_REQUEST_TERMINAL) {
                wireless.setOwner(player);
                wireless.setTargetRequestFe(wireless.targetRequestFe() + packet.deltaFe);
            }
        });
        context.setPacketHandled(true);
    }
}
