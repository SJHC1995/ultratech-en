package com.halfsword.ultratech.integration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Server-owned team state for subnet bindings, contracts and remote leases. */
public final class TeamIndustrialData extends SavedData {
    private static final String DATA_NAME = "ultratech_team_industrial";
    public static final int DATA_VERSION = 1;
    private final Map<String, TeamState> teams = new LinkedHashMap<>();

    public static TeamIndustrialData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(TeamIndustrialData::load, TeamIndustrialData::new, DATA_NAME);
    }

    public static TeamIndustrialData load(CompoundTag root) {
        TeamIndustrialData data = new TeamIndustrialData();
        ListTag list = root.getList("teams", Tag.TAG_COMPOUND);
        for (int index = 0; index < list.size(); index++) {
            TeamState state = TeamState.load(list.getCompound(index));
            if (!state.teamKey().isBlank()) data.teams.put(state.teamKey(), state);
        }
        return data;
    }

    public TeamState team(String teamKey) {
        return teams.computeIfAbsent(teamKey == null || teamKey.isBlank() ? "solo" : teamKey, TeamState::new);
    }

    public List<TeamState> teams() {
        return List.copyOf(teams.values());
    }

    @Override
    public CompoundTag save(CompoundTag root) {
        root.putInt("data_version", DATA_VERSION);
        ListTag list = new ListTag();
        teams.values().forEach(state -> list.add(state.save()));
        root.put("teams", list);
        return root;
    }

    public static final class TeamState {
        private final String teamKey;
        private int controllerTier;
        private int remoteLeases;
        private final Map<UUID, IndustrialNetworkBinding> bindings = new LinkedHashMap<>();
        private final Map<UUID, ProductionContract> contracts = new LinkedHashMap<>();

        private TeamState(String teamKey) {
            this.teamKey = teamKey;
        }

        public String teamKey() { return teamKey; }
        public int controllerTier() { return controllerTier; }
        public void setControllerTier(int tier) { controllerTier = Math.max(0, Math.min(2, tier)); }
        public int contractCap() { return switch (controllerTier) { case 1 -> 16; case 2 -> 64; default -> 4; }; }
        public int remoteLeases() { return remoteLeases; }
        public boolean tryAddRemoteLease() {
            if (remoteLeases >= 8) return false;
            remoteLeases++;
            return true;
        }
        public void removeRemoteLease() { remoteLeases = Math.max(0, remoteLeases - 1); }
        public Map<UUID, IndustrialNetworkBinding> bindings() { return Map.copyOf(bindings); }
        public Map<UUID, ProductionContract> contracts() { return Map.copyOf(contracts); }
        public long activeContracts() { return contracts.values().stream().filter(contract -> !contract.terminal()).count(); }
        public boolean hasContractCapacity() { return activeContracts() < contractCap(); }
        public void bind(IndustrialNetworkBinding binding) { bindings.put(binding.networkId(), binding); }
        public void putContract(ProductionContract contract) { contracts.put(contract.id(), contract); }
        public ProductionContract contract(UUID id) { return contracts.get(id); }
        public void pruneTerminalContracts(long gameTime) {
            contracts.values().forEach(contract -> contract.expireIfNecessary(gameTime));
            contracts.entrySet().removeIf(entry -> entry.getValue().terminal()
                    && gameTime > entry.getValue().save().getLong("expires") + 24_000L);
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("team", teamKey);
            tag.putInt("controller_tier", controllerTier);
            tag.putInt("remote_leases", remoteLeases);
            ListTag bindingList = new ListTag();
            bindings.values().forEach(binding -> bindingList.add(binding.save()));
            tag.put("bindings", bindingList);
            ListTag contractList = new ListTag();
            contracts.values().forEach(contract -> contractList.add(contract.save()));
            tag.put("contracts", contractList);
            return tag;
        }

        private static TeamState load(CompoundTag tag) {
            TeamState state = new TeamState(tag.getString("team"));
            state.controllerTier = Math.max(0, Math.min(2, tag.getInt("controller_tier")));
            state.remoteLeases = Math.max(0, Math.min(8, tag.getInt("remote_leases")));
            ListTag bindingList = tag.getList("bindings", Tag.TAG_COMPOUND);
            for (int index = 0; index < bindingList.size(); index++) {
                IndustrialNetworkBinding binding = IndustrialNetworkBinding.load(bindingList.getCompound(index));
                state.bindings.put(binding.networkId(), binding);
            }
            ListTag contractList = tag.getList("contracts", Tag.TAG_COMPOUND);
            for (int index = 0; index < contractList.size(); index++) {
                ProductionContract contract = ProductionContract.load(contractList.getCompound(index));
                state.contracts.put(contract.id(), contract);
            }
            return state;
        }
    }
}
