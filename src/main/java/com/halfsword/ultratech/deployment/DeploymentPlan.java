package com.halfsword.ultratech.deployment;

import com.halfsword.ultratech.content.SpaceBody;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class DeploymentPlan {
    public static final int PROGRESS_COMPLETE = 1_000_000;
    private static final int MAX_LOG_LINES = 16;

    private int id;
    private String name = "";
    private int targetPlanet;
    private DeploymentType type = DeploymentType.ASSEMBLY_CLUSTER;
    private PlanStatus status = PlanStatus.DRAFT;
    private int probeTier = 1;
    private int relayTier = 1;
    private int assemblyPackageTier = 1;
    private int level = 1;
    private int stage = 1;
    private int step = 1;
    private int progressMicro;
    private int robotTotal = 128;
    private final int[] robotsByTier = new int[7];
    private BigInteger computeRequest = BigInteger.ZERO;
    private BigInteger computeAllocated = BigInteger.ZERO;
    private BigInteger energyRequest = BigInteger.ZERO;
    private BigInteger energyAllocated = BigInteger.ZERO;
    private long elapsedSeconds;
    private long totalSeconds;
    private boolean assemblyPackageSubmitted;
    private boolean accelerated;
    private final List<String> logs = new ArrayList<>();

    public static DeploymentPlan createDefault(int id, int targetPlanet, int tier, BigInteger computeRequest,
                                               BigInteger energyRequest, long totalSeconds) {
        DeploymentPlan plan = new DeploymentPlan();
        plan.id = id;
        plan.targetPlanet = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, targetPlanet));
        plan.probeTier = tier;
        plan.relayTier = tier;
        plan.assemblyPackageTier = tier;
        plan.level = Math.max(1, Math.min(7, tier));
        plan.name = "UT-DP-" + String.format("%04d", id);
        plan.computeRequest = positive(computeRequest);
        plan.energyRequest = positive(energyRequest);
        plan.totalSeconds = Math.max(1L, totalSeconds);
        plan.robotsByTier[2] = 32;
        plan.robotsByTier[3] = 64;
        plan.robotsByTier[4] = 32;
        plan.log("created");
        return plan;
    }

    public int id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int targetPlanet() {
        return targetPlanet;
    }

    public DeploymentType type() {
        return type;
    }

    public PlanStatus status() {
        return status;
    }

    public void setStatus(PlanStatus status) {
        this.status = status == null ? PlanStatus.DRAFT : status;
        log(this.status.name().toLowerCase());
    }

    public int probeTier() {
        return probeTier;
    }

    public int relayTier() {
        return relayTier;
    }

    public int assemblyPackageTier() {
        return assemblyPackageTier;
    }

    public int level() {
        return level;
    }

    public PlanLevel planLevel() {
        return PlanLevel.byTier(level);
    }

    public int stage() {
        return stage;
    }

    public int step() {
        return step;
    }

    public int progressMicro() {
        return progressMicro;
    }

    public int progressPercent() {
        return Math.max(0, Math.min(100, progressMicro / 10_000));
    }

    public int robotTotal() {
        return robotTotal;
    }

    public int robotsAtTier(int tier) {
        int index = Math.max(1, Math.min(7, tier)) - 1;
        return robotsByTier[index];
    }

    public BigInteger computeRequest() {
        return computeRequest;
    }

    public BigInteger computeAllocated() {
        return computeAllocated;
    }

    public BigInteger energyRequest() {
        return energyRequest;
    }

    public BigInteger energyAllocated() {
        return energyAllocated;
    }

    public long elapsedSeconds() {
        return elapsedSeconds;
    }

    public long totalSeconds() {
        return totalSeconds;
    }

    public long remainingSeconds() {
        return Math.max(0L, totalSeconds - elapsedSeconds);
    }

    public boolean assemblyPackageSubmitted() {
        return assemblyPackageSubmitted;
    }

    public void submitAssemblyPackage() {
        assemblyPackageSubmitted = true;
        if (status == PlanStatus.DRAFT) {
            setStatus(PlanStatus.PENDING);
        } else {
            log("package_submitted");
        }
    }

    public boolean accelerated() {
        return accelerated;
    }

    public void setAccelerated(boolean accelerated) {
        this.accelerated = accelerated;
    }

    public String currentStepKey() {
        return switch (Math.max(1, Math.min(5, stage))) {
            case 1 -> "gui.ultratech.deployment.step.material_sync";
            case 2 -> "gui.ultratech.deployment.step.frame_deploy";
            case 3 -> "gui.ultratech.deployment.step.energy_nodes";
            case 4 -> "gui.ultratech.deployment.step.control_bus";
            default -> "gui.ultratech.deployment.step.calibration";
        };
    }

    public void advance(int progressMicroPerExecution, BigInteger computeAllocated, BigInteger energyAllocated) {
        if (status != PlanStatus.ACTIVE) {
            return;
        }
        int gain = Math.max(0, progressMicroPerExecution);
        this.computeAllocated = positive(computeAllocated);
        this.energyAllocated = positive(energyAllocated);
        progressMicro = Math.min(PROGRESS_COMPLETE, progressMicro + gain);
        elapsedSeconds++;
        stage = Math.max(1, Math.min(5, progressMicro / 200_000 + 1));
        step = Math.max(1, Math.min(5, stage));
        if (progressMicro >= PROGRESS_COMPLETE) {
            status = PlanStatus.COMPLETED;
            log("completed");
        }
    }

    public void log(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        logs.add(message);
        while (logs.size() > MAX_LOG_LINES) {
            logs.remove(0);
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("id", id);
        tag.putString("name", name);
        tag.putInt("target_planet", targetPlanet);
        tag.putInt("type", type.ordinal());
        tag.putInt("status", status.ordinal());
        tag.putInt("probe_tier", probeTier);
        tag.putInt("relay_tier", relayTier);
        tag.putInt("assembly_package_tier", assemblyPackageTier);
        tag.putInt("level", level);
        tag.putInt("stage", stage);
        tag.putInt("step", step);
        tag.putInt("progress_micro", progressMicro);
        tag.putInt("robot_total", robotTotal);
        tag.putIntArray("robots_by_tier", robotsByTier);
        tag.putString("compute_request", computeRequest.toString());
        tag.putString("compute_allocated", computeAllocated.toString());
        tag.putString("energy_request", energyRequest.toString());
        tag.putString("energy_allocated", energyAllocated.toString());
        tag.putLong("elapsed_seconds", elapsedSeconds);
        tag.putLong("total_seconds", totalSeconds);
        tag.putBoolean("assembly_package_submitted", assemblyPackageSubmitted);
        tag.putBoolean("accelerated", accelerated);
        ListTag logList = new ListTag();
        for (String line : logs) {
            logList.add(StringTag.valueOf(line));
        }
        tag.put("logs", logList);
        return tag;
    }

    public static DeploymentPlan load(CompoundTag tag) {
        DeploymentPlan plan = new DeploymentPlan();
        plan.id = tag.getInt("id");
        plan.name = tag.getString("name");
        plan.targetPlanet = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, tag.getInt("target_planet")));
        plan.type = DeploymentType.byOrdinal(tag.getInt("type"));
        plan.status = PlanStatus.byOrdinal(tag.getInt("status"));
        plan.probeTier = Math.max(1, Math.min(7, tag.getInt("probe_tier")));
        plan.relayTier = Math.max(1, Math.min(7, tag.getInt("relay_tier")));
        plan.assemblyPackageTier = Math.max(1, Math.min(7, tag.getInt("assembly_package_tier")));
        plan.level = Math.max(1, Math.min(7, tag.getInt("level")));
        plan.stage = Math.max(1, Math.min(5, tag.getInt("stage")));
        plan.step = Math.max(1, Math.min(5, tag.getInt("step")));
        plan.progressMicro = Math.max(0, Math.min(PROGRESS_COMPLETE, tag.getInt("progress_micro")));
        plan.robotTotal = Math.max(0, tag.getInt("robot_total"));
        int[] tiers = tag.getIntArray("robots_by_tier");
        for (int i = 0; i < Math.min(plan.robotsByTier.length, tiers.length); i++) {
            plan.robotsByTier[i] = Math.max(0, tiers[i]);
        }
        plan.computeRequest = parseBigInteger(tag.getString("compute_request"));
        plan.computeAllocated = parseBigInteger(tag.getString("compute_allocated"));
        plan.energyRequest = parseBigInteger(tag.getString("energy_request"));
        plan.energyAllocated = parseBigInteger(tag.getString("energy_allocated"));
        plan.elapsedSeconds = Math.max(0L, tag.getLong("elapsed_seconds"));
        plan.totalSeconds = Math.max(1L, tag.getLong("total_seconds"));
        plan.assemblyPackageSubmitted = tag.getBoolean("assembly_package_submitted");
        plan.accelerated = tag.getBoolean("accelerated");
        ListTag logList = tag.getList("logs", Tag.TAG_STRING);
        for (int i = 0; i < logList.size(); i++) {
            plan.log(logList.getString(i));
        }
        return plan;
    }

    private static BigInteger positive(BigInteger value) {
        return value == null || value.signum() < 0 ? BigInteger.ZERO : value;
    }

    private static BigInteger parseBigInteger(String value) {
        try {
            return new BigInteger(value == null || value.isBlank() ? "0" : value).max(BigInteger.ZERO);
        } catch (NumberFormatException ignored) {
            return BigInteger.ZERO;
        }
    }
}
