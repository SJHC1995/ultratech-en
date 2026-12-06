package com.halfsword.ultratech.research;

import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.deployment.DeploymentPlan;
import com.halfsword.ultratech.deployment.PlanStatus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PlayerDeploymentSavedData extends SavedData {
    private static final String DATA_NAME = "ultratech_player_deployment_plans";
    private final Map<UUID, PlayerDeploymentData> players = new HashMap<>();

    public static PlayerDeploymentSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PlayerDeploymentSavedData::load, PlayerDeploymentSavedData::new, DATA_NAME);
    }

    public static PlayerDeploymentSavedData load(CompoundTag tag) {
        PlayerDeploymentSavedData data = new PlayerDeploymentSavedData();
        ListTag list = tag.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("uuid")) {
                continue;
            }
            data.players.put(entry.getUUID("uuid"), PlayerDeploymentData.load(entry));
        }
        return data;
    }

    public PlayerDeploymentData getOrCreate(UUID uuid) {
        return players.computeIfAbsent(uuid, ignored -> new PlayerDeploymentData());
    }

    public Collection<Map.Entry<UUID, PlayerDeploymentData>> entries() {
        return players.entrySet();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, PlayerDeploymentData> entry : players.entrySet()) {
            CompoundTag playerTag = entry.getValue().save();
            playerTag.putUUID("uuid", entry.getKey());
            list.add(playerTag);
        }
        tag.put("players", list);
        return tag;
    }

    public static class PlayerDeploymentData {
        private final List<DeploymentPlan> plans = new ArrayList<>();
        private int nextPlanId = 1;
        private BigInteger feStored = BigInteger.ZERO;

        public DeploymentPlan createDraft(int targetPlanet, int tier, BigInteger computeRequest,
                                          BigInteger energyRequest, long totalSeconds) {
            int clampedBody = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, targetPlanet));
            Optional<DeploymentPlan> reusable = plans.stream()
                    .filter(plan -> plan.targetPlanet() == clampedBody)
                    .filter(plan -> plan.status() == PlanStatus.DRAFT || plan.status() == PlanStatus.PENDING || plan.status() == PlanStatus.PAUSED)
                    .max(Comparator.comparingInt(DeploymentPlan::id));
            if (reusable.isPresent()) {
                return reusable.get();
            }
            DeploymentPlan plan = DeploymentPlan.createDefault(nextPlanId++, clampedBody, tier, computeRequest, energyRequest, totalSeconds);
            plans.add(plan);
            return plan;
        }

        public List<DeploymentPlan> plans() {
            return plans;
        }

        public Optional<DeploymentPlan> planById(int id) {
            return plans.stream().filter(plan -> plan.id() == id).findFirst();
        }

        public Optional<DeploymentPlan> activePlan() {
            return plans.stream().filter(plan -> plan.status() == PlanStatus.ACTIVE).findFirst();
        }

        public Optional<DeploymentPlan> planForBody(int body) {
            int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
            return plans.stream()
                    .filter(plan -> plan.targetPlanet() == clamped)
                    .filter(plan -> plan.status() != PlanStatus.CANCELLED)
                    .filter(plan -> plan.status() != PlanStatus.COMPLETED)
                    .max(Comparator.comparingInt(DeploymentPlan::id));
        }

        public Optional<DeploymentPlan> activePlanForBody(int body) {
            int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
            return plans.stream()
                    .filter(plan -> plan.targetPlanet() == clamped)
                    .filter(plan -> plan.status() == PlanStatus.ACTIVE)
                    .findFirst();
        }

        public long activeCountForBody(int body) {
            int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
            return plans.stream()
                    .filter(plan -> plan.targetPlanet() == clamped)
                    .filter(plan -> plan.status() == PlanStatus.ACTIVE)
                    .count();
        }

        public boolean activate(int planId) {
            Optional<DeploymentPlan> selected = planById(planId);
            if (selected.isEmpty() || activePlan().isPresent() || activeCountForBody(selected.get().targetPlanet()) > 0) {
                return false;
            }
            selected.get().setStatus(PlanStatus.ACTIVE);
            return true;
        }

        public boolean pause(int planId) {
            Optional<DeploymentPlan> selected = planById(planId);
            if (selected.isEmpty() || selected.get().status() != PlanStatus.ACTIVE) {
                return false;
            }
            selected.get().setStatus(PlanStatus.PAUSED);
            return true;
        }

        public boolean cancel(int planId) {
            Optional<DeploymentPlan> selected = planById(planId);
            if (selected.isEmpty() || selected.get().status() == PlanStatus.COMPLETED) {
                return false;
            }
            selected.get().setStatus(PlanStatus.CANCELLED);
            return true;
        }

        public boolean submitPackage(int planId) {
            Optional<DeploymentPlan> selected = planById(planId);
            if (selected.isEmpty() || selected.get().status() == PlanStatus.CANCELLED || selected.get().status() == PlanStatus.COMPLETED) {
                return false;
            }
            selected.get().submitAssemblyPackage();
            return true;
        }

        public BigInteger feStored() {
            return feStored;
        }

        public BigInteger addFe(BigInteger amount, BigInteger capacity) {
            if (amount == null || amount.signum() <= 0) {
                return BigInteger.ZERO;
            }
            BigInteger max = capacity == null || capacity.signum() <= 0 ? amount : capacity;
            BigInteger accepted = amount.min(max.subtract(feStored).max(BigInteger.ZERO));
            feStored = feStored.add(accepted);
            return accepted;
        }

        public boolean consumeFe(BigInteger amount) {
            if (amount == null || amount.signum() <= 0) {
                return true;
            }
            if (feStored.compareTo(amount) < 0) {
                return false;
            }
            feStored = feStored.subtract(amount);
            return true;
        }

        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("next_plan_id", nextPlanId);
            tag.putString("fe_stored", feStored.toString());
            ListTag list = new ListTag();
            for (DeploymentPlan plan : plans) {
                list.add(plan.save());
            }
            tag.put("plans", list);
            return tag;
        }

        static PlayerDeploymentData load(CompoundTag tag) {
            PlayerDeploymentData data = new PlayerDeploymentData();
            data.nextPlanId = Math.max(1, tag.getInt("next_plan_id"));
            data.feStored = parseBigInteger(tag.getString("fe_stored"));
            ListTag list = tag.getList("plans", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                DeploymentPlan plan = DeploymentPlan.load(list.getCompound(i));
                data.plans.add(plan);
                data.nextPlanId = Math.max(data.nextPlanId, plan.id() + 1);
            }
            return data;
        }

        private static BigInteger parseBigInteger(String value) {
            try {
                return new BigInteger(value == null || value.isBlank() ? "0" : value).max(BigInteger.ZERO);
            } catch (NumberFormatException ignored) {
                return BigInteger.ZERO;
            }
        }
    }
}
