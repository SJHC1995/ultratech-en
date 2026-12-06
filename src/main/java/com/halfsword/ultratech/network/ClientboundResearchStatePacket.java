package com.halfsword.ultratech.network;

import com.halfsword.ultratech.client.state.ClientResearchState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;

public record ClientboundResearchStatePacket(String activeResearchId, Set<String> researchedBlueprints) {
    private static final int MAX_RESEARCH_IDS = 8_192;
    private static final int MAX_RESEARCH_ID_LENGTH = 128;

    public static void encode(ClientboundResearchStatePacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.activeResearchId == null ? "" : packet.activeResearchId, MAX_RESEARCH_ID_LENGTH);
        buffer.writeVarInt(packet.researchedBlueprints.size());
        for (String id : packet.researchedBlueprints) {
            buffer.writeUtf(id, MAX_RESEARCH_ID_LENGTH);
        }
    }

    public static ClientboundResearchStatePacket decode(FriendlyByteBuf buffer) {
        String activeId = buffer.readUtf(MAX_RESEARCH_ID_LENGTH);
        int count = Math.min(MAX_RESEARCH_IDS, buffer.readVarInt());
        Set<String> researched = new LinkedHashSet<>();
        for (int index = 0; index < count; index++) {
            researched.add(buffer.readUtf(MAX_RESEARCH_ID_LENGTH));
        }
        return new ClientboundResearchStatePacket(activeId, researched);
    }

    public static void handle(ClientboundResearchStatePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientResearchState.apply(packet.activeResearchId, packet.researchedBlueprints)));
        context.setPacketHandled(true);
    }
}
