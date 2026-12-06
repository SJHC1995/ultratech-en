package com.halfsword.ultratech.deployment;

import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.research.PlayerDeploymentSavedData;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.server.MinecraftServer;

import java.math.BigInteger;
import java.util.Optional;
import java.util.UUID;

public final class PlanDataManager {
    public static ValidationResult validateForActivation(MinecraftServer server, UUID playerId, DeploymentPlan plan) {
        PlayerDeploymentSavedData.PlayerDeploymentData deployment = PlayerDeploymentSavedData.get(server).getOrCreate(playerId);
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(server).getOrCreate(playerId);
        PlayerProbeSavedData.ProbeState probes = PlayerProbeSavedData.get(server).getOrCreate(playerId);
        if (plan == null) {
            return ValidationResult.failed("message.ultratech.deployment.no_plan");
        }
        int body = plan.targetPlanet();
        if (deployment.activePlan().isPresent()) {
            return ValidationResult.failed("message.ultratech.deployment.player_active_exists");
        }
        if (deployment.activeCountForBody(body) > 0) {
            return ValidationResult.failed("message.ultratech.deployment.body_active_exists");
        }
        if (!plan.assemblyPackageSubmitted()) {
            return ValidationResult.failed("message.ultratech.deployment.need_package");
        }
        if (!probes.completed(body)) {
            return ValidationResult.failed("message.ultratech.deployment.need_survey");
        }
        if (!hasRelay(probes, body)) {
            return ValidationResult.failed("message.ultratech.deployment.need_relay");
        }
        if (research.computeStored().compareTo(plan.computeRequest()) < 0) {
            research.refreshNetworkComputeRequest(activationComputeSource(plan),
                    plan.computeRequest().subtract(research.computeStored()).max(BigInteger.ZERO));
            return ValidationResult.failed("message.ultratech.deployment.need_compute");
        }
        research.clearNetworkComputeRequest(activationComputeSource(plan));
        if (deployment.feStored().compareTo(plan.energyRequest()) < 0) {
            return ValidationResult.failed("message.ultratech.deployment.need_energy");
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateMonitor(MinecraftServer server, UUID playerId, int body) {
        PlayerDeploymentSavedData.PlayerDeploymentData deployment = PlayerDeploymentSavedData.get(server).getOrCreate(playerId);
        PlayerProbeSavedData.ProbeState probes = PlayerProbeSavedData.get(server).getOrCreate(playerId);
        if (!hasRelay(probes, body)) {
            return ValidationResult.failed("message.ultratech.deployment.need_relay");
        }
        long active = deployment.activeCountForBody(body);
        if (active == 0) {
            return ValidationResult.failed("message.ultratech.deployment.wait_start");
        }
        if (active > 1) {
            return ValidationResult.failed("message.ultratech.deployment.body_active_exists");
        }
        Optional<DeploymentPlan> plan = deployment.activePlanForBody(body);
        if (plan.isEmpty()) {
            return ValidationResult.failed("message.ultratech.deployment.wait_start");
        }
        return validateRuntimeResources(server, playerId, plan.get());
    }

    public static ValidationResult validateRuntimeResources(MinecraftServer server, UUID playerId, DeploymentPlan plan) {
        PlayerDeploymentSavedData.PlayerDeploymentData deployment = PlayerDeploymentSavedData.get(server).getOrCreate(playerId);
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(server).getOrCreate(playerId);
        PlayerProbeSavedData.ProbeState probes = PlayerProbeSavedData.get(server).getOrCreate(playerId);
        if (plan.status() != PlanStatus.ACTIVE) {
            research.clearNetworkComputeRequest(runtimeComputeSource(plan));
            return ValidationResult.failed("message.ultratech.deployment.wait_start");
        }
        if (deployment.activeCountForBody(plan.targetPlanet()) != 1) {
            return ValidationResult.failed("message.ultratech.deployment.body_active_exists");
        }
        if (!plan.assemblyPackageSubmitted()) {
            return ValidationResult.failed("message.ultratech.deployment.need_package");
        }
        if (!probes.completed(plan.targetPlanet())) {
            return ValidationResult.failed("message.ultratech.deployment.need_survey");
        }
        if (!hasRelay(probes, plan.targetPlanet())) {
            return ValidationResult.failed("message.ultratech.deployment.need_relay");
        }
        BigInteger computeCost = computeCostPerExecution(plan);
        BigInteger energyCost = energyCostPerExecution(plan);
        if (research.computeStored().compareTo(computeCost) < 0) {
            research.refreshNetworkComputeRequest(runtimeComputeSource(plan),
                    computeCost.subtract(research.computeStored()).max(BigInteger.ZERO));
            return ValidationResult.failed("message.ultratech.deployment.need_compute");
        }
        research.clearNetworkComputeRequest(runtimeComputeSource(plan));
        if (deployment.feStored().compareTo(energyCost) < 0) {
            return ValidationResult.failed("message.ultratech.deployment.need_energy");
        }
        return ValidationResult.ok();
    }

    public static boolean advancePlan(MinecraftServer server, UUID playerId, int planId) {
        PlayerDeploymentSavedData deploymentData = PlayerDeploymentSavedData.get(server);
        PlayerDeploymentSavedData.PlayerDeploymentData deployment = deploymentData.getOrCreate(playerId);
        Optional<DeploymentPlan> planOptional = deployment.planById(planId);
        if (planOptional.isEmpty()) {
            return false;
        }
        DeploymentPlan plan = planOptional.get();
        if (plan.status() != PlanStatus.ACTIVE) {
            return false;
        }
        ValidationResult validation = validateRuntimeResources(server, playerId, plan);
        if (!validation.valid()) {
            plan.log(validation.messageKey());
            deploymentData.setDirty();
            return true;
        }
        PlayerResearchSavedData researchData = PlayerResearchSavedData.get(server);
        PlayerResearchSavedData.PlayerResearch research = researchData.getOrCreate(playerId);
        BigInteger computeCost = computeCostPerExecution(plan);
        BigInteger energyCost = energyCostPerExecution(plan);
        if (!research.consumeNetworkCompute(computeCost) || !deployment.consumeFe(energyCost)) {
            plan.log("resource_starved");
            deploymentData.setDirty();
            researchData.setDirty();
            return true;
        }
        int progress = progressPerExecution(plan);
        if (plan.accelerated()) {
            progress = (int) Math.round(progress * PlanExecutorConfig.ACCELERATION_MULTIPLIER);
        }
        plan.advance(progress, computeCost, energyCost);
        if (plan.status() != PlanStatus.ACTIVE) {
            research.clearNetworkComputeRequest(runtimeComputeSource(plan));
        }
        deploymentData.setDirty();
        researchData.setDirty();
        return true;
    }

    public static BigInteger defaultComputeRequest(int body, int tier) {
        long base = PlanExecutorConfig.BASE_COMPUTE_REQUEST;
        return BigInteger.valueOf(base)
                .multiply(BigInteger.valueOf(Math.max(1, tier)))
                .multiply(BigInteger.valueOf(Math.max(1, SpaceBody.byIndex(body).minProbeTier())));
    }

    public static BigInteger defaultEnergyRequest(int body, int tier) {
        long base = PlanExecutorConfig.BASE_ENERGY_REQUEST;
        return BigInteger.valueOf(base)
                .multiply(BigInteger.valueOf(Math.max(1, tier)))
                .multiply(BigInteger.valueOf(Math.max(1, SpaceBody.byIndex(body).minRelayTier())));
    }

    public static long defaultTotalSeconds(int body, int tier) {
        long base = PlanExecutorConfig.BASE_TOTAL_SECONDS;
        int difficulty = Math.max(1, SpaceBody.byIndex(body).minProbeTier());
        return Math.max(1L, base * difficulty / Math.max(1, tier));
    }

    public static boolean hasRelay(PlayerProbeSavedData.ProbeState probes, int body) {
        int clamped = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        return clamped == 0 ? probes.earthRelayCount() > 0 || probes.relayCount(0) > 0 : probes.relayCount(clamped) > 0;
    }

    private static BigInteger computeCostPerExecution(DeploymentPlan plan) {
        BigInteger amortized = plan.computeRequest().divide(BigInteger.valueOf(Math.max(1L, plan.totalSeconds())));
        BigInteger floor = BigInteger.valueOf(PlanExecutorConfig.COMPUTE_COST_PER_EXECUTION)
                .multiply(BigInteger.valueOf(Math.max(1, plan.level())));
        return amortized.max(floor);
    }

    private static BigInteger energyCostPerExecution(DeploymentPlan plan) {
        BigInteger amortized = plan.energyRequest().divide(BigInteger.valueOf(Math.max(1L, plan.totalSeconds())));
        BigInteger floor = BigInteger.valueOf(PlanExecutorConfig.ENERGY_COST_PER_EXECUTION)
                .multiply(BigInteger.valueOf(Math.max(1, plan.level())));
        return amortized.max(floor);
    }

    private static int progressPerExecution(DeploymentPlan plan) {
        long plannedSeconds = Math.max(1L, plan.totalSeconds());
        long computed = Math.max(1L, DeploymentPlan.PROGRESS_COMPLETE / plannedSeconds);
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, computed));
    }

    private static String activationComputeSource(DeploymentPlan plan) {
        return "deployment_activation:" + plan.targetPlanet();
    }

    private static String runtimeComputeSource(DeploymentPlan plan) {
        return "deployment_plan:" + plan.id();
    }

    private PlanDataManager() {
    }

    public record ValidationResult(boolean valid, String messageKey) {
        public static ValidationResult ok() {
            return new ValidationResult(true, "message.ultratech.deployment.ok");
        }

        public static ValidationResult failed(String messageKey) {
            return new ValidationResult(false, messageKey);
        }
    }
}
