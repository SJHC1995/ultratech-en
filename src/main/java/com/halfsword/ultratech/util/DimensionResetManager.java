package com.halfsword.ultratech.util;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Mod.EventBusSubscriber(modid = UltraTech.MODID)
public final class DimensionResetManager {
    private static final String QUEUE_FILE = "ultratech_dimension_reset_queue.txt";

    private DimensionResetManager() {
    }

    public static void scheduleReset(MinecraftServer server, ResourceLocation dimension) throws IOException {
        Path queue = queueFile(server);
        Set<String> queued = readQueue(server);
        queued.add(dimension.toString());
        Files.write(queue, queued, StandardCharsets.UTF_8);
    }

    public static void clearQueue(MinecraftServer server) throws IOException {
        Files.deleteIfExists(queueFile(server));
    }

    public static Set<String> readQueue(MinecraftServer server) throws IOException {
        Path queue = queueFile(server);
        if (!Files.exists(queue)) {
            return new LinkedHashSet<>();
        }
        List<String> lines = Files.readAllLines(queue, StandardCharsets.UTF_8);
        Set<String> queued = new LinkedHashSet<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && ResourceLocation.tryParse(trimmed) != null) {
                queued.add(trimmed);
            }
        }
        return queued;
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        MinecraftServer server = event.getServer();
        Set<String> queued;
        try {
            queued = readQueue(server);
        } catch (IOException ignored) {
            return;
        }
        if (queued.isEmpty()) {
            return;
        }
        Path root = server.getWorldPath(LevelResource.ROOT).normalize().toAbsolutePath();
        for (String id : queued) {
            ResourceLocation dimension = ResourceLocation.tryParse(id);
            if (dimension == null) {
                continue;
            }
            try {
                deleteDimensionData(root, dimension);
            } catch (IOException ignored) {
                // Keep deleting the rest; the queue is cleared only after this shutdown pass.
            }
        }
        try {
            Files.deleteIfExists(queueFile(server));
        } catch (IOException ignored) {
        }
    }

    private static void deleteDimensionData(Path root, ResourceLocation dimension) throws IOException {
        if (dimension.equals(Level.OVERWORLD.location())) {
            deleteChild(root, "region");
            deleteChild(root, "poi");
            deleteChild(root, "entities");
            return;
        }
        if (dimension.equals(Level.NETHER.location())) {
            deleteChild(root, "DIM-1");
            return;
        }
        if (dimension.equals(Level.END.location())) {
            deleteChild(root, "DIM1");
            return;
        }
        Path dimensionPath = root.resolve("dimensions").resolve(dimension.getNamespace()).resolve(dimension.getPath()).normalize().toAbsolutePath();
        deletePathSafely(root, dimensionPath);
    }

    private static void deleteChild(Path root, String child) throws IOException {
        deletePathSafely(root, root.resolve(child).normalize().toAbsolutePath());
    }

    private static void deletePathSafely(Path root, Path target) throws IOException {
        if (!target.startsWith(root) || target.equals(root) || !Files.exists(target)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(target)) {
            for (Path path : walk.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }

    private static Path queueFile(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve(QUEUE_FILE);
    }
}
