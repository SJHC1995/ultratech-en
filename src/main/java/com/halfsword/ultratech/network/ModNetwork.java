package com.halfsword.ultratech.network;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    private static int nextPacketId;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            UltraTech.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(nextPacketId++,
                ClientboundSpaceTravelStatePacket.class,
                ClientboundSpaceTravelStatePacket::encode,
                ClientboundSpaceTravelStatePacket::decode,
                ClientboundSpaceTravelStatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextPacketId++,
                ServerboundWirelessEnergyRequestPacket.class,
                ServerboundWirelessEnergyRequestPacket::encode,
                ServerboundWirelessEnergyRequestPacket::decode,
                ServerboundWirelessEnergyRequestPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextPacketId++,
                ServerboundWirelessEnergyReceiverPacket.class,
                ServerboundWirelessEnergyReceiverPacket::encode,
                ServerboundWirelessEnergyReceiverPacket::decode,
                ServerboundWirelessEnergyReceiverPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextPacketId++,
                ServerboundStarChartMarkerPacket.class,
                ServerboundStarChartMarkerPacket::encode,
                ServerboundStarChartMarkerPacket::decode,
                ServerboundStarChartMarkerPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextPacketId++,
                ServerboundConceptMachineSelectionPacket.class,
                ServerboundConceptMachineSelectionPacket::encode,
                ServerboundConceptMachineSelectionPacket::decode,
                ServerboundConceptMachineSelectionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextPacketId++,
                ServerboundCosmicMegamachineSelectionPacket.class,
                ServerboundCosmicMegamachineSelectionPacket::encode,
                ServerboundCosmicMegamachineSelectionPacket::decode,
                ServerboundCosmicMegamachineSelectionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextPacketId++,
                ServerboundResearchSelectionPacket.class,
                ServerboundResearchSelectionPacket::encode,
                ServerboundResearchSelectionPacket::decode,
                ServerboundResearchSelectionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextPacketId++,
                ClientboundResearchStatePacket.class,
                ClientboundResearchStatePacket::encode,
                ClientboundResearchStatePacket::decode,
                ClientboundResearchStatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendSpaceTravelState(ServerPlayer player, boolean active, boolean returning, String body, long ticks, long duration) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new ClientboundSpaceTravelStatePacket(active, returning, body, ticks, duration));
    }

    public static void sendResearchState(ServerPlayer player, String activeResearchId, java.util.Set<String> researchedBlueprints) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new ClientboundResearchStatePacket(activeResearchId, researchedBlueprints));
    }
}
