package com.halfsword.ultratech.research;

import com.halfsword.ultratech.content.SpaceBody;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

public final class SpaceInstrumentDeployment {
    public static final int ALL_BODIES = -1;
    private static final int CREATIVE_RELAY_TIER = 7;

    private SpaceInstrumentDeployment() {
    }

    public static Result apply(MinecraftServer server, Collection<ServerPlayer> players, int bodyIndex, boolean deploy) {
        PlayerProbeSavedData probeData = PlayerProbeSavedData.get(server);
        PlayerMiningRobotSavedData miningData = PlayerMiningRobotSavedData.get(server);
        int probeChanges = 0;
        int relayChanges = 0;
        int robotChanges = 0;
        for (ServerPlayer player : players) {
            int playerProbeChanges = 0;
            int playerRelayChanges = 0;
            int playerRobotChanges = 0;
            PlayerProbeSavedData.ProbeState probes = probeData.getOrCreate(player.getUUID());
            PlayerMiningRobotSavedData.MiningState mining = miningData.getOrCreate(player.getUUID());
            List<SpaceBody> bodies = bodiesFor(bodyIndex);
            if (deploy) {
                playerRelayChanges += probes.ensureEarthRelay(CREATIVE_RELAY_TIER);
                for (SpaceBody body : bodies) {
                    int beforeRelay = probes.relayCount(body.index());
                    int beforePower = probes.relayPower(body.index());
                    playerProbeChanges += probes.deployInstrumentsForBody(body.index(), CREATIVE_RELAY_TIER);
                    if (probes.relayCount(body.index()) != beforeRelay || probes.relayPower(body.index()) != beforePower) {
                        playerRelayChanges++;
                    }
                    playerRobotChanges += mining.deployToLimit(body.index());
                    if (body.canLand()) {
                        playerRobotChanges += mining.deployGroundStation(body.index(), CREATIVE_RELAY_TIER);
                    }
                    playerRobotChanges += mining.deployOrbitStation(body.index(), CREATIVE_RELAY_TIER);
                }
                playerRobotChanges += mining.deploySpaceComputeStation(CREATIVE_RELAY_TIER);
                playerRobotChanges += mining.deployEarthTransferStation(CREATIVE_RELAY_TIER);
            } else {
                if (bodyIndex == ALL_BODIES) {
                    playerRelayChanges += probes.clearEarthRelay();
                    playerRobotChanges += mining.clearAll();
                }
                for (SpaceBody body : bodies) {
                    int beforeRelay = probes.relayCount(body.index());
                    int beforePower = probes.relayPower(body.index());
                    playerProbeChanges += probes.clearInstrumentsForBody(body.index());
                    if (beforeRelay != 0 || beforePower != 0) {
                        playerRelayChanges++;
                    }
                    if (bodyIndex != ALL_BODIES) {
                        playerRobotChanges += mining.clearBody(body.index());
                    }
                }
            }
            probeChanges += playerProbeChanges;
            relayChanges += playerRelayChanges;
            robotChanges += playerRobotChanges;
            player.displayClientMessage(resultMessage(deploy, bodyIndex, playerProbeChanges, playerRelayChanges, playerRobotChanges), true);
        }
        probeData.setDirty();
        miningData.setDirty();
        return new Result(players.size(), bodyIndex, deploy, probeChanges, relayChanges, robotChanges);
    }

    public static List<SpaceBody> bodiesFor(int bodyIndex) {
        if (bodyIndex == ALL_BODIES) {
            return SpaceBody.IMPLEMENTED;
        }
        return List.of(SpaceBody.byIndex(bodyIndex));
    }

    public static Component targetName(int bodyIndex) {
        if (bodyIndex == ALL_BODIES) {
            return Component.translatable("message.ultratech.space_instruments.target.all");
        }
        return Component.translatable(SpaceBody.byIndex(bodyIndex).nameKey());
    }

    public static Component resultMessage(boolean deploy, int bodyIndex, int probeChanges, int relayChanges, int robotChanges) {
        return Component.translatable(deploy
                        ? "message.ultratech.space_instruments.deploy.self"
                        : "message.ultratech.space_instruments.remove.self",
                targetName(bodyIndex), probeChanges, relayChanges, robotChanges);
    }

    public record Result(int players, int bodyIndex, boolean deploy, int probeChanges, int relayChanges, int robotChanges) {
        public Component sourceMessage() {
            return Component.translatable(deploy
                            ? "message.ultratech.space_instruments.deploy.success"
                            : "message.ultratech.space_instruments.remove.success",
                    targetName(bodyIndex), players, probeChanges, relayChanges, robotChanges);
        }
    }
}
