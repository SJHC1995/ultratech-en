package com.halfsword.ultratech.deployment;

import com.halfsword.ultratech.research.PlayerDeploymentSavedData;
import net.minecraft.server.MinecraftServer;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class PlanExecutorService {
    private static final Map<PlanLevel, ScheduledThreadPoolExecutor> EXECUTORS = new EnumMap<>(PlanLevel.class);
    private static final Map<PlanKey, ScheduledFuture<?>> FUTURES = new ConcurrentHashMap<>();
    private static MinecraftServer server;

    public static synchronized void start(MinecraftServer minecraftServer) {
        shutdown();
        server = minecraftServer;
        for (PlanLevel level : PlanLevel.values()) {
            ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(PlanExecutorConfig.threadsFor(level), runnable -> {
                Thread thread = new Thread(runnable, "UltraTech-Deployment-" + level.name());
                thread.setDaemon(true);
                return thread;
            });
            executor.setRemoveOnCancelPolicy(true);
            EXECUTORS.put(level, executor);
        }
        PlayerDeploymentSavedData data = PlayerDeploymentSavedData.get(minecraftServer);
        for (Map.Entry<UUID, PlayerDeploymentSavedData.PlayerDeploymentData> entry : data.entries()) {
            entry.getValue().plans().stream()
                    .filter(plan -> plan.status() == PlanStatus.ACTIVE)
                    .forEach(plan -> submit(entry.getKey(), plan));
        }
    }

    public static synchronized void shutdown() {
        for (ScheduledFuture<?> future : FUTURES.values()) {
            future.cancel(false);
        }
        FUTURES.clear();
        for (ScheduledThreadPoolExecutor executor : EXECUTORS.values()) {
            executor.shutdownNow();
        }
        EXECUTORS.clear();
        server = null;
    }

    public static void submit(UUID playerId, DeploymentPlan plan) {
        if (server == null || playerId == null || plan == null) {
            return;
        }
        PlanKey key = new PlanKey(playerId, plan.id());
        cancel(playerId, plan.id());
        ScheduledThreadPoolExecutor executor = EXECUTORS.getOrDefault(plan.planLevel(), EXECUTORS.get(PlanLevel.L1));
        if (executor == null) {
            return;
        }
        ScheduledFuture<?> future = executor.scheduleAtFixedRate(() -> {
            MinecraftServer current = server;
            if (current == null) {
                return;
            }
            current.execute(() -> {
                boolean keep = PlanDataManager.advancePlan(current, playerId, plan.id());
                if (!keep) {
                    cancel(playerId, plan.id());
                }
                PlayerDeploymentSavedData.PlayerDeploymentData data = PlayerDeploymentSavedData.get(current).getOrCreate(playerId);
                data.planById(plan.id()).ifPresent(updated -> {
                    if (updated.status() == PlanStatus.COMPLETED || updated.status() == PlanStatus.CANCELLED || updated.status() == PlanStatus.PAUSED) {
                        cancel(playerId, plan.id());
                    }
                });
            });
        }, 1L, 1L, TimeUnit.SECONDS);
        FUTURES.put(key, future);
    }

    public static void cancel(UUID playerId, int planId) {
        ScheduledFuture<?> future = FUTURES.remove(new PlanKey(playerId, planId));
        if (future != null) {
            future.cancel(false);
        }
    }

    private record PlanKey(UUID playerId, int planId) {
    }

    private PlanExecutorService() {
    }
}
