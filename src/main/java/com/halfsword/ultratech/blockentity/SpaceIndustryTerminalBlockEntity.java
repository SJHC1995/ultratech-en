package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.energy.CapabilityBigEnergy;
import com.halfsword.ultratech.api.energy.IBigEnergyStorage;
import com.halfsword.ultratech.block.SpaceIndustryTerminalBlock;
import com.halfsword.ultratech.content.MiningRobotKind;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.SpaceIndustryTerminalKind;
import com.halfsword.ultratech.deployment.DeploymentPlan;
import com.halfsword.ultratech.deployment.PlanDataManager;
import com.halfsword.ultratech.deployment.PlanExecutorConfig;
import com.halfsword.ultratech.deployment.PlanExecutorService;
import com.halfsword.ultratech.deployment.PlanStatus;
import com.halfsword.ultratech.menu.SpaceIndustryTerminalMenu;
import com.halfsword.ultratech.recipe.SpaceComputeStationAssemblyRecipe;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModRecipes;
import com.halfsword.ultratech.research.PlayerDeploymentSavedData;
import com.halfsword.ultratech.research.PlayerMiningRobotSavedData;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SpaceIndustryTerminalBlockEntity extends BlockEntity implements MenuProvider {
    public static final int DATA_COUNT = 50;
    private static final int CONVERT_COST = 100;
    private static final BigInteger CONVERT_COMPUTE_COST = BigInteger.valueOf(250L);
    private static final BigInteger ASSEMBLY_ENERGY_CAPACITY = BigInteger.valueOf(1_000_000_000_000L);
    private static final BigInteger ASSEMBLY_ENERGY_TRANSFER = BigInteger.valueOf(50_000_000L);
    private final AssemblyEnergyStorage energyStorage = new AssemblyEnergyStorage(ASSEMBLY_ENERGY_CAPACITY, ASSEMBLY_ENERGY_TRANSFER, ASSEMBLY_ENERGY_TRANSFER);
    private LazyOptional<IEnergyStorage> lazyEnergy = LazyOptional.of(() -> energyStorage);
    private LazyOptional<IBigEnergyStorage> lazyBigEnergy = LazyOptional.of(() -> energyStorage);
    private UUID owner;
    private int selectedBody;

    public SpaceIndustryTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPACE_INDUSTRY_TERMINAL.get(), pos, state);
    }

    public void bindOwner(ServerPlayer player) {
        owner = player.getUUID();
        setChanged();
    }

    public SpaceIndustryTerminalKind kind() {
        Block block = getBlockState().getBlock();
        return block instanceof SpaceIndustryTerminalBlock terminal ? terminal.kind() : SpaceIndustryTerminalKind.SPACE_COMPUTE_MONITOR;
    }

    public void handleButton(ServerPlayer player, int id) {
        bindOwner(player);
        if (id >= 1 && id <= SpaceBody.IMPLEMENTED.size()) {
            int requestedBody = id - 1;
            if (kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR
                    && level instanceof ServerLevel serverLevel) {
                PlayerProbeSavedData.ProbeState probes = PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(player.getUUID());
                if (!PlanDataManager.hasRelay(probes, requestedBody)) {
                    player.displayClientMessage(Component.translatable("message.ultratech.deployment.need_relay"), true);
                    return;
                }
            }
            selectedBody = requestedBody;
            setChanged();
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        PlayerMiningRobotSavedData miningData = PlayerMiningRobotSavedData.get(serverLevel.getServer());
        PlayerMiningRobotSavedData.MiningState mining = miningData.getOrCreate(player.getUUID());
        PlayerProbeSavedData.ProbeState probes = PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(player.getUUID());
        PlayerResearchSavedData researchData = PlayerResearchSavedData.get(serverLevel.getServer());
        PlayerResearchSavedData.PlayerResearch research = researchData.getOrCreate(player.getUUID());
        PlayerDeploymentSavedData deploymentData = PlayerDeploymentSavedData.get(serverLevel.getServer());
        PlayerDeploymentSavedData.PlayerDeploymentData deployment = deploymentData.getOrCreate(player.getUUID());
        syncDeploymentEnergyCache(deployment);
        SpaceIndustryTerminalKind terminalKind = kind();
        if (terminalKind == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_DEPLOYMENT) {
            handleDeploymentButton(player, deploymentData, deployment, researchData, id);
            return;
        }
        if (id >= 20 && id <= 26 && isAssemblyTerminal(terminalKind)) {
            assembleSpacePackage(player, terminalKind, id - 19, research);
            researchData.setDirty();
            setChanged();
            return;
        }
        if (id >= 20 && id <= 26 && terminalKind.deployTerminal()) {
            int tier = id - 19;
            if (terminalKind.stationType() == SpaceIndustryTerminalKind.StationType.GROUND_TRANSFER
                    && !SpaceBody.byIndex(selectedBody).canLand()) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.gas_giant_orbit_only",
                        bodyName(selectedBody)), true);
                return;
            }
            if (terminalKind.stationType() != SpaceIndustryTerminalKind.StationType.SPACE_COMPUTE
                    && terminalKind.stationType() != SpaceIndustryTerminalKind.StationType.CONVERTER
                    && !probes.completed(selectedBody)) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.need_survey", bodyName(selectedBody)), true);
                return;
            }
            if (!wouldStationUpgrade(mining, terminalKind, tier)) {
                return;
            }
            if (terminalKind.stationType() == SpaceIndustryTerminalKind.StationType.SPACE_COMPUTE
                    && !consumeSpaceComputeAssemblyPackage(player, tier)) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.need_assembly_package", tier), true);
                return;
            }
            if (!consumeOrRequest(player, research, stationDeployComputeCost(terminalKind, tier))) {
                researchData.setDirty();
                return;
            }
            int changed = switch (terminalKind.stationType()) {
                case SPACE_COMPUTE -> mining.deploySpaceComputeStation(tier) + mining.deployEarthTransferStation(tier);
                case GROUND_TRANSFER -> mining.deployGroundStation(selectedBody, tier);
                case ORBIT_TRANSFER -> mining.deployOrbitStation(selectedBody, tier);
                case SPACE_COMPUTE_ASSEMBLY -> 0;
                case PROBE_ASSEMBLY -> 0;
                case RELAY_ASSEMBLY -> 0;
                case ASSEMBLY_DEPLOYMENT -> 0;
                case ASSEMBLY_MONITOR -> 0;
                case CONVERTER -> 0;
            };
            miningData.setDirty();
            researchData.setDirty();
            return;
        }
        if (id >= 40 && id < 61 && terminalKind.deployTerminal()
                && (terminalKind.stationType() == SpaceIndustryTerminalKind.StationType.GROUND_TRANSFER
                || terminalKind.stationType() == SpaceIndustryTerminalKind.StationType.ORBIT_TRANSFER)) {
            int offset = id - 40;
            MiningRobotKind robotKind = MiningRobotKind.byIndex(offset / 7);
            int tier = offset % 7 + 1;
            SpaceBody targetBody = SpaceBody.byIndex(selectedBody);
            if (terminalKind.stationType() == SpaceIndustryTerminalKind.StationType.GROUND_TRANSFER
                    && !targetBody.canLand()) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.gas_giant_orbit_only",
                        bodyName(selectedBody)), true);
                return;
            }
            if (targetBody.isOrbitalOnly() && robotKind != MiningRobotKind.GAS) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.gas_giant_gas_only",
                        bodyName(selectedBody)), true);
                return;
            }
            if (!probes.completed(selectedBody)) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.need_survey", bodyName(selectedBody)), true);
                return;
            }
            if (tier < SpaceBody.byIndex(selectedBody).minProbeTier()) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.robot_tier_low", tier, bodyName(selectedBody)), true);
                return;
            }
            if (mining.robots(selectedBody) >= 64) {
                return;
            }
            if (!consumeOrRequest(player, research, robotDeployComputeCost(robotKind, tier))) {
                researchData.setDirty();
                return;
            }
            int deployed = mining.deploy(selectedBody, robotKind, tier, 4);
            if (deployed <= 0) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_industry.robot_tier_low", tier, bodyName(selectedBody)), true);
            }
            miningData.setDirty();
            researchData.setDirty();
            return;
        }
        if (id >= 70 && id <= 72 && terminalKind == SpaceIndustryTerminalKind.VIRTUAL_RESOURCE_CONVERTER) {
            convertVirtualResource(player, mining, research, MiningRobotKind.byIndex(id - 70));
            miningData.setDirty();
            researchData.setDirty();
        }
    }

    public ContainerData createDataFor(UUID viewer) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                UUID target = owner == null ? viewer : owner;
                PlayerMiningRobotSavedData.MiningState mining = lookupMining(target);
                PlayerProbeSavedData.ProbeState probes = lookupProbe(target);
                PlayerResearchSavedData.PlayerResearch research = lookupResearch(target);
                PlayerDeploymentSavedData.PlayerDeploymentData deployment = lookupDeployment(target);
                int body = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, selectedBody));
                Optional<DeploymentPlan> visiblePlan = visibleDeploymentPlan(deployment, body);
                return switch (index) {
                    case 0 -> kind().ordinal();
                    case 1 -> body;
                    case 2 -> mining.spaceComputeStationLevel();
                    case 3 -> mining.earthTransferScale();
                    case 4 -> mining.groundStationLevel(body);
                    case 5 -> mining.orbitStationLevel(body);
                    case 6 -> mining.transferThroughput(body);
                    case 7 -> mining.totalRobots();
                    case 8 -> mining.robots(body, MiningRobotKind.SOLID);
                    case 9 -> mining.robots(body, MiningRobotKind.LIQUID);
                    case 10 -> mining.robots(body, MiningRobotKind.GAS);
                    case 11 -> mining.virtualTransit(body, MiningRobotKind.SOLID);
                    case 12 -> mining.virtualTransit(body, MiningRobotKind.LIQUID);
                    case 13 -> mining.virtualTransit(body, MiningRobotKind.GAS);
                    case 14 -> mining.totalComputeCost();
                    case 15 -> probes.completed(body) ? 1 : 0;
                    case 16 -> mining.totalVirtualTransit(MiningRobotKind.SOLID);
                    case 17 -> mining.totalVirtualTransit(MiningRobotKind.LIQUID);
                    case 18 -> mining.totalVirtualTransit(MiningRobotKind.GAS);
                    case 19 -> compactMantissa(research.computeStored());
                    case 20 -> compactExponent(research.computeStored());
                    case 21 -> compactMantissa(energyStorage.energy());
                    case 22 -> compactExponent(energyStorage.energy());
                    case 23 -> visiblePlan.map(DeploymentPlan::id).orElse(0);
                    case 24 -> visiblePlan.map(plan -> plan.status().ordinal()).orElse(PlanStatus.DRAFT.ordinal());
                    case 25 -> visiblePlan.map(DeploymentPlan::level).orElse(0);
                    case 26 -> visiblePlan.map(DeploymentPlan::progressPercent).orElse(0);
                    case 27 -> visiblePlan.map(DeploymentPlan::stage).orElse(0);
                    case 28 -> visiblePlan.map(DeploymentPlan::step).orElse(0);
                    case 29 -> visiblePlan.map(DeploymentPlan::robotTotal).orElse(0);
                    case 30 -> visiblePlan.map(plan -> plan.robotsAtTier(3)).orElse(0);
                    case 31 -> visiblePlan.map(plan -> plan.robotsAtTier(4)).orElse(0);
                    case 32 -> visiblePlan.map(plan -> plan.robotsAtTier(5)).orElse(0);
                    case 33 -> visiblePlan.map(plan -> plan.robotsAtTier(6)).orElse(0);
                    case 34 -> visiblePlan.map(plan -> plan.robotsAtTier(7)).orElse(0);
                    case 35 -> compactMantissa(visiblePlan.map(DeploymentPlan::computeRequest).orElse(BigInteger.ZERO));
                    case 36 -> compactExponent(visiblePlan.map(DeploymentPlan::computeRequest).orElse(BigInteger.ZERO));
                    case 37 -> compactMantissa(visiblePlan.map(DeploymentPlan::computeAllocated).orElse(BigInteger.ZERO));
                    case 38 -> compactExponent(visiblePlan.map(DeploymentPlan::computeAllocated).orElse(BigInteger.ZERO));
                    case 39 -> compactMantissa(visiblePlan.map(DeploymentPlan::energyRequest).orElse(BigInteger.ZERO));
                    case 40 -> compactExponent(visiblePlan.map(DeploymentPlan::energyRequest).orElse(BigInteger.ZERO));
                    case 41 -> compactMantissa(visiblePlan.map(DeploymentPlan::energyAllocated).orElse(BigInteger.ZERO));
                    case 42 -> compactExponent(visiblePlan.map(DeploymentPlan::energyAllocated).orElse(BigInteger.ZERO));
                    case 43 -> safeSeconds(visiblePlan.map(DeploymentPlan::elapsedSeconds).orElse(0L));
                    case 44 -> safeSeconds(visiblePlan.map(DeploymentPlan::remainingSeconds).orElse(0L));
                    case 45 -> safeSeconds(visiblePlan.map(DeploymentPlan::totalSeconds).orElse(0L));
                    case 46 -> compactMantissa(deployment.feStored());
                    case 47 -> compactExponent(deployment.feStored());
                    case 48 -> visiblePlan.map(plan -> plan.assemblyPackageSubmitted() ? 1 : 0).orElse(0);
                    case 49 -> deploymentValidationCode(target, body);
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };
    }

    private Optional<DeploymentPlan> visibleDeploymentPlan(PlayerDeploymentSavedData.PlayerDeploymentData deployment, int body) {
        if (kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR) {
            return deployment.activePlanForBody(body);
        }
        return deployment.planForBody(body);
    }

    private void handleDeploymentButton(ServerPlayer player, PlayerDeploymentSavedData deploymentData,
                                        PlayerDeploymentSavedData.PlayerDeploymentData deployment,
                                        PlayerResearchSavedData researchData, int id) {
        int body = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, selectedBody));
        if (id >= 20 && id <= 26) {
            int tier = id - 19;
            DeploymentPlan plan = deployment.createDraft(body, tier,
                    PlanDataManager.defaultComputeRequest(body, tier),
                    PlanDataManager.defaultEnergyRequest(body, tier),
                    PlanDataManager.defaultTotalSeconds(body, tier));
            player.displayClientMessage(Component.translatable("message.ultratech.deployment.plan_created", plan.name()), true);
            deploymentData.setDirty();
            setChanged();
            return;
        }
        Optional<DeploymentPlan> plan = deployment.planForBody(body);
        if (plan.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.ultratech.deployment.no_plan"), true);
            return;
        }
        DeploymentPlan current = plan.get();
        switch (id) {
            case 80 -> {
                if (!current.assemblyPackageSubmitted() && !consumeAssemblyClusterPackage(player, current.level())) {
                    player.displayClientMessage(Component.translatable("message.ultratech.deployment.need_cluster_package", current.level()), true);
                    break;
                }
                if (deployment.submitPackage(current.id())) {
                    player.displayClientMessage(Component.translatable("message.ultratech.deployment.package_submitted"), true);
                }
            }
            case 81 -> {
                PlanDataManager.ValidationResult validation = PlanDataManager.validateForActivation(player.server, player.getUUID(), current);
                if (!validation.valid()) {
                    player.displayClientMessage(Component.translatable(validation.messageKey()), true);
                    researchData.setDirty();
                    break;
                }
                if (deployment.activate(current.id())) {
                    PlanExecutorService.submit(player.getUUID(), current);
                    player.displayClientMessage(Component.translatable("message.ultratech.deployment.activated"), true);
                }
            }
            case 82 -> {
                if (deployment.pause(current.id())) {
                    PlanExecutorService.cancel(player.getUUID(), current.id());
                    player.displayClientMessage(Component.translatable("message.ultratech.deployment.paused"), true);
                }
            }
            case 83 -> {
                current.setAccelerated(!current.accelerated());
                player.displayClientMessage(Component.translatable(current.accelerated()
                        ? "message.ultratech.deployment.accelerated"
                        : "message.ultratech.deployment.acceleration_cancelled"), true);
            }
            case 84, 85 -> {
                if (deployment.cancel(current.id())) {
                    PlanExecutorService.cancel(player.getUUID(), current.id());
                    player.displayClientMessage(Component.translatable("message.ultratech.deployment.cancelled"), true);
                }
            }
            default -> {
            }
        }
        deploymentData.setDirty();
        researchData.setDirty();
        setChanged();
    }

    private void syncDeploymentEnergyCache(PlayerDeploymentSavedData.PlayerDeploymentData deployment) {
        BigInteger stored = energyStorage.energy();
        if (stored.signum() <= 0) {
            return;
        }
        BigInteger accepted = deployment.addFe(stored, BigInteger.valueOf(PlanExecutorConfig.FE_CACHE_CAPACITY));
        if (accepted.signum() > 0) {
            energyStorage.extractEnergy(accepted, false);
            setChanged();
        }
    }

    private void convertVirtualResource(ServerPlayer player, PlayerMiningRobotSavedData.MiningState mining,
                                        PlayerResearchSavedData.PlayerResearch research, MiningRobotKind kind) {
        if (mining.totalVirtualTransit(kind) < CONVERT_COST) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_industry.not_enough_virtual", Component.translatable(kind.nameKey())), true);
            return;
        }
        if (!consumeOrRequest(player, research, CONVERT_COMPUTE_COST)) {
            return;
        }
        mining.extractVirtual(kind, CONVERT_COST);
        ItemStack result = switch (kind) {
            case SOLID -> new ItemStack(ModItems.IRON_NICKEL_ALLOY_CHUNK.get());
            case LIQUID -> new ItemStack(ModBlocks.WATER_ICE.get());
            case GAS -> new ItemStack(ModItems.HELIUM3_CAPSULE.get());
        };
        result.setCount(result.getMaxStackSize());
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
    }

    private void assembleSpacePackage(ServerPlayer player, SpaceIndustryTerminalKind terminalKind, int tier, PlayerResearchSavedData.PlayerResearch research) {
        int clampedTier = Math.max(1, Math.min(7, tier));
        Optional<SpaceComputeStationAssemblyRecipe> recipe = player.server.getRecipeManager()
                .getAllRecipesFor(recipeType(terminalKind))
                .stream()
                .filter(candidate -> candidate.tier() == clampedTier)
                .findFirst();
        if (recipe.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_industry.assembly_recipe_missing", clampedTier), true);
            return;
        }
        SpaceComputeStationAssemblyRecipe assemblyRecipe = recipe.get();
        List<ItemStack> simulatedInventory = copyMainInventory(player);
        Optional<SpaceComputeStationAssemblyRecipe.Entry> missing = firstMissingIngredient(simulatedInventory, assemblyRecipe.entries());
        if (missing.isPresent()) {
            SpaceComputeStationAssemblyRecipe.Entry entry = missing.get();
            player.displayClientMessage(Component.translatable("message.ultratech.space_industry.assembly_material_missing",
                    entry.count(), firstIngredientName(entry)), true);
            return;
        }
        BigInteger computeCost = BigInteger.valueOf(assemblyRecipe.computeCost());
        BigInteger energyCost = BigInteger.valueOf(assemblyRecipe.energyCost());
        if (!hasAssemblyEnergy(player, energyCost)) {
            return;
        }
        if (research.computeStored().compareTo(computeCost) < 0) {
            requestMissingCompute(player, research, computeCost);
            return;
        }
        research.consumeNetworkCompute(computeCost);
        energyStorage.extractEnergy(energyCost, false);
        setChanged();
        if (!player.isCreative()) {
            for (SpaceComputeStationAssemblyRecipe.Entry entry : assemblyRecipe.entries()) {
                consumeIngredient(player, entry);
            }
        }
        ItemStack result = assemblyRecipe.getResultItem();
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
        player.displayClientMessage(Component.translatable("message.ultratech.space_industry.assembly_complete", result.getHoverName()), true);
    }

    private static List<ItemStack> copyMainInventory(ServerPlayer player) {
        List<ItemStack> copy = new ArrayList<>(player.getInventory().items.size());
        for (ItemStack stack : player.getInventory().items) {
            copy.add(stack.copy());
        }
        return copy;
    }

    private static Optional<SpaceComputeStationAssemblyRecipe.Entry> firstMissingIngredient(List<ItemStack> simulatedInventory,
                                                                                            List<SpaceComputeStationAssemblyRecipe.Entry> entries) {
        for (SpaceComputeStationAssemblyRecipe.Entry entry : entries) {
            if (!consumeIngredientFromList(simulatedInventory, entry)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    private static boolean consumeIngredientFromList(List<ItemStack> inventory, SpaceComputeStationAssemblyRecipe.Entry entry) {
        int remaining = entry.count();
        for (ItemStack stack : inventory) {
            if (remaining <= 0) {
                return true;
            }
            if (!entry.ingredient().test(stack)) {
                continue;
            }
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
        return remaining <= 0;
    }

    private static boolean isAssemblyTerminal(SpaceIndustryTerminalKind terminalKind) {
        return terminalKind == SpaceIndustryTerminalKind.SPACE_COMPUTE_ASSEMBLY
                || terminalKind == SpaceIndustryTerminalKind.PROBE_ASSEMBLY
                || terminalKind == SpaceIndustryTerminalKind.RELAY_ASSEMBLY;
    }

    private static net.minecraft.world.item.crafting.RecipeType<SpaceComputeStationAssemblyRecipe> recipeType(SpaceIndustryTerminalKind terminalKind) {
        return switch (terminalKind) {
            case PROBE_ASSEMBLY -> ModRecipes.PLANETARY_PROBE_ASSEMBLY_TYPE;
            case RELAY_ASSEMBLY -> ModRecipes.RELAY_SIGNAL_STATION_ASSEMBLY_TYPE;
            default -> ModRecipes.SPACE_COMPUTE_STATION_ASSEMBLY_TYPE;
        };
    }

    private boolean hasAssemblyEnergy(ServerPlayer player, BigInteger amount) {
        if (amount == null || amount.signum() <= 0) {
            return true;
        }
        if (energyStorage.extractEnergy(amount, true).compareTo(amount) < 0) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_industry.need_energy", amount.toString()), true);
            return false;
        }
        return true;
    }

    private static void consumeIngredient(ServerPlayer player, SpaceComputeStationAssemblyRecipe.Entry entry) {
        int remaining = entry.count();
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) {
                return;
            }
            if (!entry.ingredient().test(stack)) {
                continue;
            }
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
    }

    private static Component firstIngredientName(SpaceComputeStationAssemblyRecipe.Entry entry) {
        ItemStack[] stacks = entry.ingredient().getItems();
        return stacks.length > 0 && !stacks[0].isEmpty() ? stacks[0].getHoverName() : Component.translatable("gui.ultratech.space_industry.assembly_unknown_material");
    }

    private static boolean consumeOrRequest(ServerPlayer player, PlayerResearchSavedData.PlayerResearch research, BigInteger amount) {
        if (amount.signum() <= 0 || research.consumeNetworkCompute(amount)) {
            return true;
        }
        requestMissingCompute(player, research, amount);
        return false;
    }

    private static void requestMissingCompute(ServerPlayer player, PlayerResearchSavedData.PlayerResearch research, BigInteger amount) {
        research.restartNetworkComputeRequest("space_industry_terminal:" + player.getUUID(), amount);
        player.displayClientMessage(Component.translatable("message.ultratech.space_industry.need_compute", amount.toString()), true);
    }

    private static BigInteger stationDeployComputeCost(SpaceIndustryTerminalKind terminalKind, int tier) {
        int multiplier = switch (terminalKind.stationType()) {
            case SPACE_COMPUTE -> 1_200;
            case SPACE_COMPUTE_ASSEMBLY -> 1_200;
            case PROBE_ASSEMBLY -> 0;
            case RELAY_ASSEMBLY -> 0;
            case ASSEMBLY_DEPLOYMENT -> 0;
            case GROUND_TRANSFER -> 900;
            case ORBIT_TRANSFER -> 1_000;
            case ASSEMBLY_MONITOR -> 0;
            case CONVERTER -> 0;
        };
        return BigInteger.valueOf((long) multiplier * tier * tier);
    }

    private boolean wouldStationUpgrade(PlayerMiningRobotSavedData.MiningState mining, SpaceIndustryTerminalKind terminalKind, int tier) {
        return switch (terminalKind.stationType()) {
            case SPACE_COMPUTE -> tier > mining.spaceComputeStationLevel() || tier > mining.earthTransferScale();
            case SPACE_COMPUTE_ASSEMBLY -> tier > mining.spaceComputeStationLevel() || tier > mining.earthTransferScale();
            case PROBE_ASSEMBLY -> false;
            case RELAY_ASSEMBLY -> false;
            case ASSEMBLY_DEPLOYMENT -> false;
            case GROUND_TRANSFER -> tier > mining.groundStationLevel(selectedBody);
            case ORBIT_TRANSFER -> tier > mining.orbitStationLevel(selectedBody);
            case ASSEMBLY_MONITOR -> false;
            case CONVERTER -> false;
        };
    }

    private static BigInteger robotDeployComputeCost(MiningRobotKind kind, int tier) {
        int multiplier = switch (kind) {
            case SOLID -> 180;
            case LIQUID -> 220;
            case GAS -> 260;
        };
        return BigInteger.valueOf((long) multiplier * tier * tier);
    }

    private static boolean consumeSpaceComputeAssemblyPackage(ServerPlayer player, int tier) {
        if (player.isCreative()) {
            return true;
        }
        ItemStack required = ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(Math.max(1, Math.min(7, tier))).get().getDefaultInstance();
        for (ItemStack stack : player.getInventory().items) {
            if (ItemStack.isSameItemSameTags(stack, required)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    private static boolean consumeAssemblyClusterPackage(ServerPlayer player, int tier) {
        if (player.isCreative()) {
            return true;
        }
        ItemStack required = ModItems.ASSEMBLY_ROBOT_CLUSTER_ITEMS.get(Math.max(1, Math.min(7, tier))).get().getDefaultInstance();
        for (ItemStack stack : player.getInventory().items) {
            if (ItemStack.isSameItemSameTags(stack, required)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    private PlayerMiningRobotSavedData.MiningState lookupMining(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerMiningRobotSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerMiningRobotSavedData.MiningState();
    }

    private PlayerProbeSavedData.ProbeState lookupProbe(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerProbeSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerProbeSavedData.ProbeState();
    }

    private PlayerResearchSavedData.PlayerResearch lookupResearch(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerResearchSavedData.PlayerResearch();
    }

    private PlayerDeploymentSavedData.PlayerDeploymentData lookupDeployment(UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return PlayerDeploymentSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        }
        return new PlayerDeploymentSavedData.PlayerDeploymentData();
    }

    private int deploymentValidationCode(UUID uuid, int body) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        PlayerDeploymentSavedData.PlayerDeploymentData deployment = PlayerDeploymentSavedData.get(serverLevel.getServer()).getOrCreate(uuid);
        Optional<DeploymentPlan> plan = deployment.planForBody(body);
        PlanDataManager.ValidationResult validation;
        if (kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_DEPLOYMENT) {
            if (plan.isEmpty()) {
                validation = PlanDataManager.ValidationResult.failed("message.ultratech.deployment.no_plan");
            } else {
                validation = plan.get().status() == PlanStatus.ACTIVE
                        ? PlanDataManager.validateRuntimeResources(serverLevel.getServer(), uuid, plan.get())
                        : PlanDataManager.validateForActivation(serverLevel.getServer(), uuid, plan.get());
            }
        } else {
            validation = PlanDataManager.validateMonitor(serverLevel.getServer(), uuid, body);
        }
        if (validation.valid()) {
            return 0;
        }
        return switch (validation.messageKey()) {
            case "message.ultratech.deployment.need_compute" -> 1;
            case "message.ultratech.deployment.need_energy" -> 2;
            case "message.ultratech.deployment.need_package" -> 3;
            case "message.ultratech.deployment.need_survey" -> 4;
            case "message.ultratech.deployment.need_relay" -> 5;
            case "message.ultratech.deployment.body_active_exists" -> 6;
            case "message.ultratech.deployment.no_plan" -> 8;
            default -> 7;
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(kind().titleKey());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            bindOwner(serverPlayer);
        }
        return new SpaceIndustryTerminalMenu(containerId, inventory, this, player.getUUID());
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("selected_body", selectedBody);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
        tag.putString("energy_big", energyStorage.energy().toString());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        selectedBody = tag.getInt("selected_body");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        energyStorage.setEnergy(parseBigInteger(tag.getString("energy_big")));
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyEnergy.invalidate();
        lazyBigEnergy.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return lazyEnergy.cast();
        }
        if (capability == CapabilityBigEnergy.BIG_ENERGY) {
            return lazyBigEnergy.cast();
        }
        return super.getCapability(capability, side);
    }

    private static Component bodyName(int body) {
        return Component.translatable(SpaceBody.byIndex(body).nameKey());
    }

    private static int compactMantissa(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0;
        }
        String digits = value.toString();
        if (digits.length() <= 6) {
            return Integer.parseInt(digits);
        }
        return Integer.parseInt(digits.substring(0, 6));
    }

    private static int compactExponent(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0;
        }
        return Math.max(0, value.toString().length() - 6);
    }

    private static int safeSeconds(long seconds) {
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, seconds));
    }

    private static BigInteger parseBigInteger(String value) {
        try {
            return new BigInteger(value == null || value.isBlank() ? "0" : value);
        } catch (NumberFormatException ignored) {
            return BigInteger.ZERO;
        }
    }

    private class AssemblyEnergyStorage implements IEnergyStorage, IBigEnergyStorage {
        private final BigInteger capacity;
        private final BigInteger maxReceive;
        private final BigInteger maxExtract;
        private BigInteger energy = BigInteger.ZERO;

        AssemblyEnergyStorage(BigInteger capacity, BigInteger maxReceive, BigInteger maxExtract) {
            this.capacity = capacity;
            this.maxReceive = maxReceive;
            this.maxExtract = maxExtract;
        }

        BigInteger energy() {
            return energy;
        }

        void setEnergy(BigInteger energy) {
            if (energy == null || energy.signum() < 0) {
                this.energy = BigInteger.ZERO;
            } else {
                this.energy = energy.min(capacity);
            }
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (maxReceive <= 0 || energy.compareTo(capacity) >= 0) {
                return 0;
            }
            BigInteger accepted = BigInteger.valueOf(maxReceive).min(this.maxReceive).min(capacity.subtract(energy)).min(BigInteger.valueOf(Integer.MAX_VALUE));
            if (!simulate) {
                energy = energy.add(accepted);
                if (accepted.signum() > 0) {
                    SpaceIndustryTerminalBlockEntity.this.setChanged();
                }
            }
            return accepted.intValue();
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (maxExtract <= 0 || energy.signum() <= 0) {
                return 0;
            }
            BigInteger extracted = BigInteger.valueOf(maxExtract).min(this.maxExtract).min(energy).min(BigInteger.valueOf(Integer.MAX_VALUE));
            if (!simulate) {
                energy = energy.subtract(extracted);
                if (extracted.signum() > 0) {
                    SpaceIndustryTerminalBlockEntity.this.setChanged();
                }
            }
            return extracted.intValue();
        }

        @Override
        public int getEnergyStored() {
            return energy.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
        }

        @Override
        public int getMaxEnergyStored() {
            return capacity.min(BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
        }

        @Override
        public boolean canExtract() {
            return maxExtract.signum() > 0;
        }

        @Override
        public boolean canReceive() {
            return maxReceive.signum() > 0;
        }

        @Override
        public BigInteger receiveEnergy(BigInteger maxReceive, boolean simulate) {
            if (maxReceive == null || maxReceive.signum() <= 0 || energy.compareTo(capacity) >= 0) {
                return BigInteger.ZERO;
            }
            BigInteger accepted = maxReceive.min(this.maxReceive).min(capacity.subtract(energy));
            if (!simulate) {
                energy = energy.add(accepted);
                if (accepted.signum() > 0) {
                    SpaceIndustryTerminalBlockEntity.this.setChanged();
                }
            }
            return accepted;
        }

        @Override
        public BigInteger extractEnergy(BigInteger maxExtract, boolean simulate) {
            if (maxExtract == null || maxExtract.signum() <= 0 || energy.signum() <= 0) {
                return BigInteger.ZERO;
            }
            BigInteger extracted = maxExtract.min(this.maxExtract).min(energy);
            if (!simulate) {
                energy = energy.subtract(extracted);
                if (extracted.signum() > 0) {
                    SpaceIndustryTerminalBlockEntity.this.setChanged();
                }
            }
            return extracted;
        }

        @Override
        public BigInteger getEnergyStoredBig() {
            return energy;
        }

        @Override
        public BigInteger getMaxEnergyStoredBig() {
            return capacity;
        }

        @Override
        public boolean canExtractBig() {
            return maxExtract.signum() > 0;
        }

        @Override
        public boolean canReceiveBig() {
            return maxReceive.signum() > 0;
        }
    }
}
