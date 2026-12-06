package com.halfsword.ultratech.ruins;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Optional;

public class RuinExplorationSavedData extends SavedData {
    private static final String DATA_NAME = UltraTech.MODID + "_ruin_exploration";
    private final Set<String> generatedChunkParts = new HashSet<>();
    private final Map<UUID, Set<String>> discoveredSites = new HashMap<>();
    private final Map<UUID, Set<String>> exploredSites = new HashMap<>();

    public static RuinExplorationSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(RuinExplorationSavedData::load,
                RuinExplorationSavedData::new, DATA_NAME);
    }

    public boolean markChunkGenerated(String key) {
        if (!generatedChunkParts.add(key)) {
            return false;
        }
        setDirty();
        return true;
    }

    public void discover(UUID player, RuinSite site) {
        discoveredSites.computeIfAbsent(player, unused -> new HashSet<>()).add(site.id());
        setDirty();
    }

    public void explore(UUID player, RuinSite site) {
        discover(player, site);
        exploredSites.computeIfAbsent(player, unused -> new HashSet<>()).add(site.id());
        setDirty();
    }

    public int discovered(UUID player, RuinPlanet planet) {
        return count(discoveredSites.get(player), planet);
    }

    public int explored(UUID player, RuinPlanet planet) {
        return count(exploredSites.get(player), planet);
    }

    public Optional<RuinSite> firstDiscovered(ServerLevel level, UUID player, RuinPlanet planet) {
        Set<String> sites = discoveredSites.get(player);
        if (sites == null) {
            return Optional.empty();
        }
        return sites.stream()
                .filter(site -> site.startsWith(planet.id() + ":"))
                .sorted()
                .map(site -> parse(level, planet, site))
                .flatMap(Optional::stream)
                .map(site -> RuinLocator.atSurface(level, site))
                .findFirst();
    }

    private static int count(Set<String> sites, RuinPlanet planet) {
        if (sites == null) {
            return 0;
        }
        String prefix = planet.id() + ":";
        return (int) sites.stream().filter(site -> site.startsWith(prefix)).count();
    }

    private static Optional<RuinSite> parse(ServerLevel level, RuinPlanet planet, String id) {
        String[] parts = id.split(":");
        if (parts.length != 4 || !parts[0].equals(planet.id())) {
            return Optional.empty();
        }
        try {
            return Optional.of(RuinLocator.site(level.getSeed(), planet,
                    Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3])));
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("generated", writeSet(generatedChunkParts));
        tag.put("discovered", writePlayers(discoveredSites));
        tag.put("explored", writePlayers(exploredSites));
        return tag;
    }

    private static RuinExplorationSavedData load(CompoundTag tag) {
        RuinExplorationSavedData data = new RuinExplorationSavedData();
        readSet(tag.getList("generated", 8), data.generatedChunkParts);
        readPlayers(tag.getList("discovered", 10), data.discoveredSites);
        readPlayers(tag.getList("explored", 10), data.exploredSites);
        return data;
    }

    private static ListTag writeSet(Set<String> values) {
        ListTag list = new ListTag();
        values.forEach(value -> list.add(StringTag.valueOf(value)));
        return list;
    }

    private static ListTag writePlayers(Map<UUID, Set<String>> values) {
        ListTag list = new ListTag();
        values.forEach((player, sites) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("player", player);
            entry.put("sites", writeSet(sites));
            list.add(entry);
        });
        return list;
    }

    private static void readSet(ListTag list, Set<String> target) {
        list.forEach(value -> target.add(value.getAsString()));
    }

    private static void readPlayers(ListTag list, Map<UUID, Set<String>> target) {
        list.forEach(value -> {
            if (value instanceof CompoundTag entry && entry.hasUUID("player")) {
                Set<String> sites = new HashSet<>();
                readSet(entry.getList("sites", 8), sites);
                target.put(entry.getUUID("player"), sites);
            }
        });
    }
}
