package com.halfsword.ultratech.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

import java.util.Optional;
import java.util.UUID;

/**
 * Contract scheduler independent of the AE2 API. An optional AE2 adapter can
 * reserve and deliver real pattern inputs while this service protects caps,
 * restart recovery and player-visible queue states.
 */
public final class ProductionContractService {
    private static final long DEFAULT_TIMEOUT_TICKS = 1_200L;

    private ProductionContractService() {
    }

    public static Optional<ProductionContract> reserve(MinecraftServer server, String teamKey, String recipeId,
                                                       BlockPos machinePos, int requestedTier) {
        TeamIndustrialData data = TeamIndustrialData.get(server);
        TeamIndustrialData.TeamState team = data.team(teamKey);
        if (!team.hasContractCapacity()) return Optional.empty();
        ProductionContract contract = ProductionContract.reserve(team.teamKey(), recipeId, machinePos,
                Math.min(team.controllerTier(), Math.max(0, requestedTier)),
                server.overworld().getGameTime(), DEFAULT_TIMEOUT_TICKS);
        team.putContract(contract);
        data.setDirty();
        return Optional.of(contract);
    }

    public static void transition(MinecraftServer server, String teamKey, UUID contractId,
                                  ProductionContract.State state, String status) {
        TeamIndustrialData data = TeamIndustrialData.get(server);
        ProductionContract contract = data.team(teamKey).contract(contractId);
        if (contract == null) return;
        contract.transition(state, status, server.overworld().getGameTime(), DEFAULT_TIMEOUT_TICKS);
        data.setDirty();
    }

    public static void tick(MinecraftServer server) {
        TeamIndustrialData data = TeamIndustrialData.get(server);
        long gameTime = server.overworld().getGameTime();
        data.teams().forEach(team -> team.pruneTerminalContracts(gameTime));
        data.setDirty();
    }
}
