package com.halfsword.ultratech.network;

import com.halfsword.ultratech.client.state.ClientSpaceTravelState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ClientboundSpaceTravelStatePacket(boolean active, boolean returning, String body, long ticks, long duration) {
    public static void encode(ClientboundSpaceTravelStatePacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.active);
        buffer.writeBoolean(packet.returning);
        buffer.writeUtf(packet.body == null ? "" : packet.body, 32);
        buffer.writeLong(packet.ticks);
        buffer.writeLong(packet.duration);
    }

    public static ClientboundSpaceTravelStatePacket decode(FriendlyByteBuf buffer) {
        return new ClientboundSpaceTravelStatePacket(
                buffer.readBoolean(),
                buffer.readBoolean(),
                buffer.readUtf(32),
                buffer.readLong(),
                buffer.readLong());
    }

    public static void handle(ClientboundSpaceTravelStatePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientSpaceTravelState.apply(packet.active, packet.returning, packet.body, packet.ticks, packet.duration)));
        context.setPacketHandled(true);
    }
}
