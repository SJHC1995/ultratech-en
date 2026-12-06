package com.halfsword.ultratech.world;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.LunarFacilityBlockEntity;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.item.OxygenTankItem;
import com.halfsword.ultratech.item.OrbitalAscentDeviceItem;
import com.halfsword.ultratech.item.StarChartItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.Locale;
import java.util.Optional;

@Mod.EventBusSubscriber(modid = UltraTech.MODID)
public final class SpaceTransitionHandler {
    private static final String COUNTDOWN_TAG = "ultratech_space_transition_ticks";
    private static final String MODE_TAG = "ultratech_space_transition_mode";
    private static final String LUNAR_RETURN_STABLE_TICKS_TAG = "ultratech_lunar_return_stable_ticks";
    private static final String SATURN_ORBIT_MODE_TAG = "ultratech_saturn_orbit_mode";
    public static final String SPACE_TRAVEL_ACTIVE_TAG = "ultratech_space_travel_active";
    public static final String SPACE_TRAVEL_RETURN_TAG = "ultratech_space_travel_return";
    public static final String SPACE_TRAVEL_BODY_TAG = "ultratech_space_travel_body";
    public static final String SPACE_TRAVEL_TICKS_TAG = "ultratech_space_travel_ticks";
    public static final String SPACE_TRAVEL_DURATION_TAG = "ultratech_space_travel_duration";
    private static final String SPACE_TRAVEL_TARGET_X_TAG = "ultratech_space_travel_target_x";
    private static final String SPACE_TRAVEL_TARGET_Z_TAG = "ultratech_space_travel_target_z";
    private static final String SPACE_TRAVEL_RETURN_X_TAG = "ultratech_space_travel_return_x";
    private static final String SPACE_TRAVEL_RETURN_Z_TAG = "ultratech_space_travel_return_z";
    private static final String SPACE_PRELOAD_ACTIVE_TAG = "ultratech_space_preload_active";
    private static final String SPACE_PRELOAD_RETURN_TAG = "ultratech_space_preload_return";
    private static final String SPACE_PRELOAD_BODY_TAG = "ultratech_space_preload_body";
    private static final String SPACE_PRELOAD_CENTER_X_TAG = "ultratech_space_preload_center_x";
    private static final String SPACE_PRELOAD_CENTER_Z_TAG = "ultratech_space_preload_center_z";
    private static final String SPACE_PRELOAD_CURSOR_TAG = "ultratech_space_preload_cursor";
    private static final double SPACE_ENTRY_Y = 1000.0D;
    private static final int TRANSITION_TICKS = 100;
    private static final double SPACE_HOLD_Y = 192.0D;
    private static final double SATURN_ORBIT_Y = 192.0D;
    private static final double SATURN_ORBIT_MIN_Y = 160.0D;
    private static final double SATURN_ORBIT_MAX_Y = 224.0D;
    private static final int MOON_ARRIVAL_Y = -48;
    private static final double LUNAR_RETURN_Y = 1000.0D;
    private static final double LUNAR_RETURN_RESET_Y = 950.0D;
    private static final double LUNAR_RETURN_MAX_ASCENT_SPEED = 0.08D;
    private static final int LUNAR_RETURN_REQUIRED_STABLE_TICKS = 20;
    private static final int OVERWORLD_RETURN_Y = 320;
    private static final int PLANET_ARRIVAL_Y = 400;
    private static final int VENUS_ARRIVAL_Y = 500;
    private static final int PLANET_PRELOAD_CHUNK_SIDE = 16;
    private static final int PLANET_PRELOAD_CHUNKS_PER_TICK = 4;
    private static final double SPACE_PATH_START_X = 0.5D;
    private static final double SPACE_PATH_START_Z = 0.5D;
    private static final double SPACE_PATH_ARC_HEIGHT = 72.0D;
    private static final int MODE_TO_MOON = 1;
    private static final int MODE_TO_OVERWORLD = 2;
    private static final int MODE_TO_MARS = 3;
    private static final int MODE_TO_MERCURY = 4;
    private static final int MODE_TO_SPACE = 10;
    private static final int MODE_RETURN_TO_SPACE = 11;

    private SpaceTransitionHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        if (!isSaturnDimension(player.level()) && player.getPersistentData().getBoolean(SATURN_ORBIT_MODE_TAG)) {
            player.getPersistentData().remove(SATURN_ORBIT_MODE_TAG);
        }

        if (isSpaceDimension(player.level())) {
            handleSpaceTravel(player);
            return;
        }

        if (isLunarDimension(player.level())) {
            applyMoonAtmosphere(player);
            enforceMoonVacuum(player);
            enforceMoonTemperature(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isMartianDimension(player.level())) {
            applyMarsAtmosphere(player);
            enforceMarsAtmosphere(player);
            enforceMarsTemperatureAndDust(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isMercurianDimension(player.level())) {
            applyMercuryAtmosphere(player);
            enforceMercuryAtmosphere(player);
            enforceMercuryTemperatureAndHazards(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isVenusianDimension(player.level())) {
            applyVenusAtmosphere(player);
            enforceVenusAtmosphere(player);
            enforceVenusTemperatureAndPressure(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isCeresDimension(player.level())) {
            applyCeresAtmosphere(player);
            enforceCeresAtmosphere(player);
            enforceCeresTemperatureAndHazards(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isVestaDimension(player.level())) {
            applyVestaAtmosphere(player);
            enforceVestaAtmosphere(player);
            enforceVestaTemperatureAndHazards(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isSaturnDimension(player.level())) {
            applySaturnOrbitObservation(player);
            handlePlanetReturn(player);
            return;
        }

        if (isUranusDimension(player.level())) {
            applyUranusAtmosphere(player);
            enforceUranusTemperature(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isNeptuneDimension(player.level())) {
            applyNeptuneAtmosphere(player);
            enforceNeptuneStorms(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isPlutoDimension(player.level())) {
            applyPlutoAtmosphere(player);
            enforcePlutoAtmosphere(player);
            enforcePlutoTemperature(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (isIonianDimension(player.level())) {
            applyIoAtmosphere(player);
            enforceIoAtmosphere(player);
            enforceIoTemperatureAndCorrosion(player);
            spawnIoSulfurVents(player);
            evaporateNearbyMoonFluids(player);
            handlePlanetReturn(player);
            return;
        }

        if (!player.level().dimension().equals(Level.OVERWORLD)) {
            clearTransition(player);
            return;
        }

        if (player.getY() < SPACE_ENTRY_Y) {
            clearTransition(player);
            return;
        }

        Optional<ItemStack> chart = findBoundStarChart(player);
        boolean hasCore = player.getInventory().contains(ModItems.SPACECRAFT_NAVIGATION_CORE.get().getDefaultInstance());
        if (chart.isEmpty() || !hasCore) {
            clearTransition(player);
            if (player.tickCount % 40 == 0) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_transition.need_navigation").withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }

        String targetBody = StarChartItem.targetBody(chart.get());
        if (!isBodyOpen(targetBody)) {
            clearTransition(player);
            if (player.tickCount % 40 == 0) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_transition.destination_locked",
                        Component.translatable(StarChartItem.bodyTranslationKey(targetBody))).withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }
        int ticks = advanceTransition(player, MODE_TO_SPACE, "message.ultratech.space_transition.aligning");
        if (ticks >= TRANSITION_TICKS) {
            beginSpaceTravel(player, chart.get(), targetBody, false);
        }
    }

    private static void handlePlanetReturn(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (player.getY() < LUNAR_RETURN_RESET_Y) {
            if (player.getPersistentData().getInt(MODE_TAG) == MODE_TO_OVERWORLD) {
                clearTransition(player);
            }
            data.remove(LUNAR_RETURN_STABLE_TICKS_TAG);
            return;
        }

        if (player.getY() < LUNAR_RETURN_Y || player.getDeltaMovement().y > LUNAR_RETURN_MAX_ASCENT_SPEED) {
            if (data.getInt(MODE_TAG) == MODE_TO_OVERWORLD) {
                clearTransition(player);
            }
            data.remove(LUNAR_RETURN_STABLE_TICKS_TAG);
            return;
        }

        int stableTicks = data.getInt(LUNAR_RETURN_STABLE_TICKS_TAG) + 1;
        data.putInt(LUNAR_RETURN_STABLE_TICKS_TAG, stableTicks);
        if (stableTicks < LUNAR_RETURN_REQUIRED_STABLE_TICKS) {
            if (data.getInt(MODE_TAG) == MODE_TO_OVERWORLD) {
                clearTransitionCountdown(player);
            }
            return;
        }

        Optional<ItemStack> chart = findBoundStarChart(player);
        boolean hasCore = player.getInventory().contains(ModItems.SPACECRAFT_NAVIGATION_CORE.get().getDefaultInstance());
        if (chart.isEmpty() || !hasCore) {
            clearTransition(player);
            if (player.tickCount % 40 == 0) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_transition.need_return_navigation").withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }
        String currentBody = bodyForDimension(player.level());
        int ticks = advanceTransition(player, MODE_RETURN_TO_SPACE, "message.ultratech.space_transition.returning");
        if (ticks >= TRANSITION_TICKS) {
            beginSpaceTravel(player, chart.get(), currentBody, true);
        }
    }

    private static void handleSpaceTravel(ServerPlayer player) {
        applySpaceTransit(player);
        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(SPACE_TRAVEL_ACTIVE_TAG)) {
            if (player.tickCount % 80 == 0) {
                player.displayClientMessage(Component.translatable("message.ultratech.space_transition.space_idle").withStyle(ChatFormatting.YELLOW), true);
            }
            return;
        }

        String body = data.getString(SPACE_TRAVEL_BODY_TAG);
        long ticks = data.getLong(SPACE_TRAVEL_TICKS_TAG) + 1L;
        long duration = correctedSpaceTravelDurationTicks(player, body, data);
        advanceArrivalChunkPreload(player);
        data.putLong(SPACE_TRAVEL_TICKS_TAG, ticks);
        data.putLong(SPACE_TRAVEL_DURATION_TAG, duration);
        driveSpaceTransit(player, ticks, duration, body, data.getBoolean(SPACE_TRAVEL_RETURN_TAG));
        ModNetwork.sendSpaceTravelState(player, true, data.getBoolean(SPACE_TRAVEL_RETURN_TAG), body, ticks, duration);
        if (ticks == 1L || ticks % 200L == 0L || ticks + 200L >= duration) {
            String percent = String.format(Locale.ROOT, "%.2f", Math.min(100.0D, ticks * 100.0D / duration));
            player.displayClientMessage(Component.translatable(data.getBoolean(SPACE_TRAVEL_RETURN_TAG)
                    ? "message.ultratech.space_transition.space_return_progress"
                    : "message.ultratech.space_transition.space_progress",
                    Component.translatable(StarChartItem.bodyTranslationKey(body)), percent).withStyle(ChatFormatting.AQUA), true);
        }
        if (ticks < duration) {
            return;
        }

        Optional<ItemStack> chart = findBoundStarChart(player);
        if (data.getBoolean(SPACE_TRAVEL_RETURN_TAG)) {
            if (chart.isPresent()) {
                teleportToOverworld(player, chart.get());
            } else {
                teleportToStoredOverworld(player);
            }
            return;
        }

        if (chart.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.need_navigation").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        if (StarChartItem.BODY_MERCURY.equals(body)) {
            teleportToMercury(player, chart.get());
        } else if (StarChartItem.BODY_VENUS.equals(body)) {
            teleportToVenus(player, chart.get());
        } else if (StarChartItem.BODY_CERES.equals(body)) {
            teleportToCeres(player, chart.get());
        } else if (StarChartItem.BODY_VESTA.equals(body)) {
            teleportToVesta(player, chart.get());
        } else if (StarChartItem.BODY_SATURN.equals(body)) {
            player.displayClientMessage(Component.translatable("message.ultratech.advanced_star_chart.saturn_forbidden").withStyle(ChatFormatting.GOLD), true);
            teleportToOverworld(player, chart.get());
        } else if (StarChartItem.BODY_URANUS.equals(body)) {
            teleportToOuterPlanet(player, chart.get(), player.server.getLevel(UltraTechDimensions.URANIAN), 29,
                    "message.ultratech.space_transition.uranus_missing", "message.ultratech.space_transition.arrived_uranus", ChatFormatting.AQUA);
        } else if (StarChartItem.BODY_NEPTUNE.equals(body)) {
            teleportToOuterPlanet(player, chart.get(), player.server.getLevel(UltraTechDimensions.NEPTUNIAN), 29,
                    "message.ultratech.space_transition.neptune_missing", "message.ultratech.space_transition.arrived_neptune", ChatFormatting.BLUE);
        } else if (StarChartItem.BODY_PLUTO.equals(body)) {
            teleportToOuterPlanet(player, chart.get(), player.server.getLevel(UltraTechDimensions.PLUTONIAN), 30,
                    "message.ultratech.space_transition.pluto_missing", "message.ultratech.space_transition.arrived_pluto", ChatFormatting.LIGHT_PURPLE);
        } else if (StarChartItem.BODY_IO.equals(body)) {
            teleportToOuterPlanet(player, chart.get(), player.server.getLevel(UltraTechDimensions.IONIAN), 28,
                    "message.ultratech.space_transition.io_missing", "message.ultratech.space_transition.arrived_io", ChatFormatting.YELLOW);
        } else if (StarChartItem.BODY_MARS.equals(body)) {
            teleportToMars(player, chart.get());
        } else if (StarChartItem.BODY_MOON.equals(body)) {
            teleportToMoon(player, chart.get());
        } else {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.destination_locked",
                    Component.translatable(StarChartItem.bodyTranslationKey(body))).withStyle(ChatFormatting.YELLOW), true);
            teleportToOverworld(player, chart.get());
        }
    }

    private static Optional<ItemStack> findBoundStarChart(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof StarChartItem && StarChartItem.isSpacecraftCalibrated(stack)) {
                return Optional.of(stack);
            }
        }
        return Optional.empty();
    }

    private static void teleportToMoon(ServerPlayer player, ItemStack chart) {
        if (!hasResearchStage(player, 20)) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", 20).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        ServerLevel moon = player.server.getLevel(UltraTechDimensions.LUNAR);
        if (moon == null) {
            moon = player.server.getLevel(UltraTechDimensions.MOON);
        }
        if (moon == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.moon_missing").withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        int x = StarChartItem.targetX(chart);
        int z = StarChartItem.targetZ(chart);
        BlockPos safePos = findSpaceArrival(moon, x, z);
        ensureArrivalCenterChunk(moon, safePos);
        player.teleportTo(moon, safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_moon", safePos.getX(), safePos.getZ()).withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    private static void teleportToMars(ServerPlayer player, ItemStack chart) {
        if (!hasResearchStage(player, 24)) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", 24).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        ServerLevel mars = player.server.getLevel(UltraTechDimensions.MARTIAN);
        if (mars == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.mars_missing").withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        int x = StarChartItem.targetX(chart);
        int z = StarChartItem.targetZ(chart);
        BlockPos safePos = findSpaceArrival(mars, x, z);
        ensureArrivalCenterChunk(mars, safePos);
        player.teleportTo(mars, safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_mars", safePos.getX(), safePos.getZ()).withStyle(ChatFormatting.GOLD), true);
    }

    private static void teleportToMercury(ServerPlayer player, ItemStack chart) {
        if (!hasResearchStage(player, 23)) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", 23).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        ServerLevel mercury = player.server.getLevel(UltraTechDimensions.MERCURIAN);
        if (mercury == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.mercury_missing").withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        int x = StarChartItem.targetX(chart);
        int z = StarChartItem.targetZ(chart);
        BlockPos safePos = findSpaceArrival(mercury, x, z);
        ensureArrivalCenterChunk(mercury, safePos);
        player.teleportTo(mercury, safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_mercury", safePos.getX(), safePos.getZ()).withStyle(ChatFormatting.YELLOW), true);
    }

    private static void teleportToVenus(ServerPlayer player, ItemStack chart) {
        if (!hasResearchStage(player, 28)) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", 28).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        ServerLevel venus = player.server.getLevel(UltraTechDimensions.VENUSIAN);
        if (venus == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.venus_missing").withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        int x = StarChartItem.targetX(chart);
        int z = StarChartItem.targetZ(chart);
        BlockPos safePos = findVenusArrival(x, z);
        ensureArrivalCenterChunk(venus, safePos);
        player.teleportTo(venus, safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 0, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_venus", safePos.getX(), safePos.getZ()).withStyle(ChatFormatting.GOLD), true);
    }

    private static void teleportToCeres(ServerPlayer player, ItemStack chart) {
        if (!hasResearchStage(player, 27)) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", 27).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        ServerLevel ceres = player.server.getLevel(UltraTechDimensions.CERES);
        if (ceres == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.ceres_missing").withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        int x = StarChartItem.targetX(chart);
        int z = StarChartItem.targetZ(chart);
        BlockPos safePos = findSpaceArrival(ceres, x, z);
        ensureArrivalCenterChunk(ceres, safePos);
        player.teleportTo(ceres, safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 0, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_ceres", safePos.getX(), safePos.getZ()).withStyle(ChatFormatting.AQUA), true);
    }

    private static void teleportToVesta(ServerPlayer player, ItemStack chart) {
        if (!hasResearchStage(player, 27)) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", 27).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        ServerLevel vesta = player.server.getLevel(UltraTechDimensions.VESTA);
        if (vesta == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.vesta_missing").withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        int x = StarChartItem.targetX(chart);
        int z = StarChartItem.targetZ(chart);
        BlockPos safePos = findSpaceArrival(vesta, x, z);
        ensureArrivalCenterChunk(vesta, safePos);
        player.teleportTo(vesta, safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 1, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_vesta", safePos.getX(), safePos.getZ()).withStyle(ChatFormatting.GOLD), true);
    }

    private static void teleportToOuterPlanet(ServerPlayer player, ItemStack chart, ServerLevel targetLevel, int researchStage,
                                              String missingKey, String arrivedKey, ChatFormatting color) {
        if (!hasResearchStage(player, researchStage)) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.research_required", researchStage).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        if (targetLevel == null) {
            player.displayClientMessage(Component.translatable(missingKey).withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        int x = StarChartItem.targetX(chart);
        int z = StarChartItem.targetZ(chart);
        BlockPos safePos = findSpaceArrival(targetLevel, x, z);
        ensureArrivalCenterChunk(targetLevel, safePos);
        player.teleportTo(targetLevel, safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900, 1, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable(arrivedKey, safePos.getX(), safePos.getZ()).withStyle(color), true);
    }

    private static void teleportToOverworld(ServerPlayer player, ItemStack chart) {
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            clearTransition(player);
            return;
        }
        int x = StarChartItem.returnX(chart);
        int z = StarChartItem.returnZ(chart);
        int y = Math.max(OVERWORLD_RETURN_Y, overworld.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 32);
        player.teleportTo(overworld, x + 0.5D, y, z + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_overworld", x, z).withStyle(ChatFormatting.GREEN), true);
    }

    private static void teleportToStoredOverworld(ServerPlayer player) {
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        int x = data.getInt(SPACE_TRAVEL_RETURN_X_TAG);
        int z = data.getInt(SPACE_TRAVEL_RETURN_Z_TAG);
        int y = Math.max(OVERWORLD_RETURN_Y, overworld.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 32);
        player.teleportTo(overworld, x + 0.5D, y, z + 0.5D, Collections.emptySet(), player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false, false));
        clearSpaceTravel(player);
        clearTransition(player);
        player.displayClientMessage(Component.translatable("message.ultratech.space_transition.arrived_overworld", x, z).withStyle(ChatFormatting.GREEN), true);
    }

    private static void beginSpaceTravel(ServerPlayer player, ItemStack chart, String body, boolean returning) {
        ServerLevel space = player.server.getLevel(UltraTechDimensions.SPACE);
        if (space == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.space_transition.space_missing").withStyle(ChatFormatting.RED), true);
            clearTransition(player);
            return;
        }
        CompoundTag data = player.getPersistentData();
        data.putBoolean(SPACE_TRAVEL_ACTIVE_TAG, true);
        data.putBoolean(SPACE_TRAVEL_RETURN_TAG, returning);
        data.putString(SPACE_TRAVEL_BODY_TAG, body);
        data.putLong(SPACE_TRAVEL_TICKS_TAG, 0L);
        data.putLong(SPACE_TRAVEL_DURATION_TAG, spaceTravelDurationTicks(body, player));
        data.putInt(SPACE_TRAVEL_TARGET_X_TAG, StarChartItem.targetX(chart));
        data.putInt(SPACE_TRAVEL_TARGET_Z_TAG, StarChartItem.targetZ(chart));
        data.putInt(SPACE_TRAVEL_RETURN_X_TAG, StarChartItem.returnX(chart));
        data.putInt(SPACE_TRAVEL_RETURN_Z_TAG, StarChartItem.returnZ(chart));
        startArrivalChunkPreload(player, chart, body, returning);
        clearTransitionCountdown(player);
        data.remove(LUNAR_RETURN_STABLE_TICKS_TAG);
        player.teleportTo(space, SPACE_PATH_START_X, SPACE_HOLD_Y, SPACE_PATH_START_Z, Collections.emptySet(), player.getYRot(), player.getXRot());
        ModNetwork.sendSpaceTravelState(player, true, returning, body, 0L, data.getLong(SPACE_TRAVEL_DURATION_TAG));
        player.resetFallDistance();
        player.displayClientMessage(Component.translatable(returning
                ? "message.ultratech.space_transition.entered_space_return"
                : "message.ultratech.space_transition.entered_space",
                Component.translatable(StarChartItem.bodyTranslationKey(body))).withStyle(ChatFormatting.AQUA), true);
    }

    private static int advanceTransition(ServerPlayer player, int mode, String messageKey) {
        CompoundTag data = player.getPersistentData();
        if (data.getInt(MODE_TAG) != mode) {
            data.putInt(COUNTDOWN_TAG, 0);
            data.putInt(MODE_TAG, mode);
        }
        int ticks = data.getInt(COUNTDOWN_TAG) + 1;
        data.putInt(COUNTDOWN_TAG, ticks);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false, false));
        if (ticks == 1 || ticks % 20 == 0) {
            int percent = Math.min(100, ticks * 100 / TRANSITION_TICKS);
            player.displayClientMessage(Component.translatable(messageKey, percent).withStyle(ChatFormatting.AQUA), true);
        }
        return ticks;
    }

    private static BlockPos findSafeMoonLanding(ServerLevel moon, int x, int z) {
        return findSafeSpaceLanding(moon, x, z);
    }

    private static BlockPos findSpaceArrival(ServerLevel level, int x, int z) {
        return new BlockPos(x, PLANET_ARRIVAL_Y, z);
    }

    private static BlockPos findVenusArrival(int x, int z) {
        return new BlockPos(x, VENUS_ARRIVAL_Y, z);
    }

    private static void ensureArrivalCenterChunk(ServerLevel level, BlockPos center) {
        level.getChunk(center.getX() >> 4, center.getZ() >> 4);
    }

    private static void startArrivalChunkPreload(ServerPlayer player, ItemStack chart, String body, boolean returning) {
        ServerLevel targetLevel = arrivalPreloadLevel(player, body, returning);
        if (targetLevel == null) {
            clearArrivalChunkPreload(player);
            return;
        }
        CompoundTag data = player.getPersistentData();
        data.putBoolean(SPACE_PRELOAD_ACTIVE_TAG, true);
        data.putBoolean(SPACE_PRELOAD_RETURN_TAG, returning);
        data.putString(SPACE_PRELOAD_BODY_TAG, body);
        data.putInt(SPACE_PRELOAD_CENTER_X_TAG, returning ? StarChartItem.returnX(chart) : StarChartItem.targetX(chart));
        data.putInt(SPACE_PRELOAD_CENTER_Z_TAG, returning ? StarChartItem.returnZ(chart) : StarChartItem.targetZ(chart));
        data.putInt(SPACE_PRELOAD_CURSOR_TAG, 0);
    }

    private static void advanceArrivalChunkPreload(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(SPACE_PRELOAD_ACTIVE_TAG)) {
            return;
        }
        ServerLevel targetLevel = arrivalPreloadLevel(player, data.getString(SPACE_PRELOAD_BODY_TAG), data.getBoolean(SPACE_PRELOAD_RETURN_TAG));
        if (targetLevel == null) {
            clearArrivalChunkPreload(player);
            return;
        }
        int total = PLANET_PRELOAD_CHUNK_SIDE * PLANET_PRELOAD_CHUNK_SIDE;
        int cursor = Math.max(0, Math.min(total, data.getInt(SPACE_PRELOAD_CURSOR_TAG)));
        if (cursor >= total) {
            data.putBoolean(SPACE_PRELOAD_ACTIVE_TAG, false);
            return;
        }
        int centerChunkX = data.getInt(SPACE_PRELOAD_CENTER_X_TAG) >> 4;
        int centerChunkZ = data.getInt(SPACE_PRELOAD_CENTER_Z_TAG) >> 4;
        int minOffset = -PLANET_PRELOAD_CHUNK_SIDE / 2;
        int end = Math.min(total, cursor + PLANET_PRELOAD_CHUNKS_PER_TICK);
        for (int index = cursor; index < end; index++) {
            int dx = index % PLANET_PRELOAD_CHUNK_SIDE;
            int dz = index / PLANET_PRELOAD_CHUNK_SIDE;
            targetLevel.getChunk(centerChunkX + minOffset + dx, centerChunkZ + minOffset + dz);
        }
        data.putInt(SPACE_PRELOAD_CURSOR_TAG, end);
        if (end >= total) {
            data.putBoolean(SPACE_PRELOAD_ACTIVE_TAG, false);
        }
    }

    private static ServerLevel arrivalPreloadLevel(ServerPlayer player, String body, boolean returning) {
        if (returning) {
            return player.server.getLevel(Level.OVERWORLD);
        }
        if (StarChartItem.BODY_MERCURY.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.MERCURIAN);
        }
        if (StarChartItem.BODY_VENUS.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.VENUSIAN);
        }
        if (StarChartItem.BODY_CERES.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.CERES);
        }
        if (StarChartItem.BODY_VESTA.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.VESTA);
        }
        if (StarChartItem.BODY_SATURN.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.SATURNIAN);
        }
        if (StarChartItem.BODY_URANUS.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.URANIAN);
        }
        if (StarChartItem.BODY_NEPTUNE.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.NEPTUNIAN);
        }
        if (StarChartItem.BODY_PLUTO.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.PLUTONIAN);
        }
        if (StarChartItem.BODY_IO.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.IONIAN);
        }
        if (StarChartItem.BODY_MARS.equals(body)) {
            return player.server.getLevel(UltraTechDimensions.MARTIAN);
        }
        ServerLevel lunar = player.server.getLevel(UltraTechDimensions.LUNAR);
        return lunar == null ? player.server.getLevel(UltraTechDimensions.MOON) : lunar;
    }

    private static void clearArrivalChunkPreload(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        data.remove(SPACE_PRELOAD_ACTIVE_TAG);
        data.remove(SPACE_PRELOAD_RETURN_TAG);
        data.remove(SPACE_PRELOAD_BODY_TAG);
        data.remove(SPACE_PRELOAD_CENTER_X_TAG);
        data.remove(SPACE_PRELOAD_CENTER_Z_TAG);
        data.remove(SPACE_PRELOAD_CURSOR_TAG);
    }

    private static BlockPos findSafeSpaceLanding(ServerLevel moon, int x, int z) {
        int top = moon.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        int y = top <= moon.getMinBuildHeight() + 2 ? MOON_ARRIVAL_Y : top + 1;
        y = Mth.clamp(y, moon.getMinBuildHeight() + 4, moon.getMaxBuildHeight() - 2);
        return new BlockPos(x, y, z);
    }

    private static void applyMoonAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 5, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false, false));
    }

    private static void applySpaceTransit(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 1, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false, false));
        player.resetFallDistance();
        if (player.getY() < 48.0D || player.getY() > 340.0D) {
            player.teleportTo(player.serverLevel(), player.getX(), SPACE_HOLD_Y, player.getZ(), Collections.emptySet(), player.getYRot(), player.getXRot());
        }
    }

    private static void driveSpaceTransit(ServerPlayer player, long ticks, long duration, String body, boolean returning) {
        double progress = Mth.clamp(ticks / (double) Math.max(1L, duration), 0.0D, 1.0D);
        double nextProgress = Mth.clamp((ticks + 1L) / (double) Math.max(1L, duration), 0.0D, 1.0D);
        double eased = smoothCruiseProgress(progress);
        double nextEased = smoothCruiseProgress(nextProgress);
        double distance = spacePathDistanceForBody(body);
        double targetX = spacePathX(eased, body, returning);
        double targetY = SPACE_HOLD_Y + Math.sin(eased * Math.PI) * SPACE_PATH_ARC_HEIGHT;
        double targetZ = SPACE_PATH_START_Z + distance * eased;
        double nextX = spacePathX(nextEased, body, returning);
        double nextZ = SPACE_PATH_START_Z + distance * nextEased;
        double dx = nextX - targetX;
        double dz = nextZ - targetZ;
        float yaw = Math.abs(dx) + Math.abs(dz) < 1.0E-4D
                ? player.getYRot()
                : (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;

        player.teleportTo(player.serverLevel(), targetX, targetY, targetZ, Collections.emptySet(), yaw, 0.0F);
        player.setDeltaMovement(nextX - targetX, Math.sin(nextEased * Math.PI) * SPACE_PATH_ARC_HEIGHT - Math.sin(eased * Math.PI) * SPACE_PATH_ARC_HEIGHT, nextZ - targetZ);
        player.hurtMarked = true;
        player.resetFallDistance();
    }

    private static double smoothCruiseProgress(double progress) {
        double clamped = Mth.clamp(progress, 0.0D, 1.0D);
        return clamped * clamped * (3.0D - 2.0D * clamped);
    }

    private static double spacePathX(double easedProgress, String body, boolean returning) {
        double arc = switch (body) {
            case StarChartItem.BODY_MERCURY -> 180.0D;
            case StarChartItem.BODY_VENUS -> 150.0D;
            case StarChartItem.BODY_MARS -> 240.0D;
            case StarChartItem.BODY_CERES -> 300.0D;
            case StarChartItem.BODY_VESTA -> 310.0D;
            case StarChartItem.BODY_JUPITER -> 360.0D;
            case StarChartItem.BODY_IO -> 380.0D;
            case StarChartItem.BODY_SATURN -> 420.0D;
            case StarChartItem.BODY_URANUS -> 500.0D;
            case StarChartItem.BODY_NEPTUNE -> 560.0D;
            case StarChartItem.BODY_PLUTO -> 640.0D;
            default -> 110.0D;
        };
        double side = returning ? -1.0D : 1.0D;
        return SPACE_PATH_START_X + Math.sin(easedProgress * Math.PI * 2.0D) * arc * side;
    }

    public static double spacePathDistanceForBody(String body) {
        return switch (body) {
            case StarChartItem.BODY_MERCURY -> 7_200.0D;
            case StarChartItem.BODY_VENUS -> 5_200.0D;
            case StarChartItem.BODY_MARS -> 9_600.0D;
            case StarChartItem.BODY_CERES -> 13_800.0D;
            case StarChartItem.BODY_VESTA -> 14_200.0D;
            case StarChartItem.BODY_JUPITER -> 16_000.0D;
            case StarChartItem.BODY_IO -> 16_800.0D;
            case StarChartItem.BODY_SATURN -> 22_000.0D;
            case StarChartItem.BODY_URANUS -> 30_000.0D;
            case StarChartItem.BODY_NEPTUNE -> 38_000.0D;
            case StarChartItem.BODY_PLUTO -> 44_000.0D;
            default -> 2_400.0D;
        };
    }

    private static void enforceMoonVacuum(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        ItemStack tank = findOxygenTank(player);
        if (!protectedBySuit || tank.isEmpty()) {
            if (player.tickCount % 40 == 0) {
                player.hurt(player.damageSources().drown(), 1.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.moon.no_oxygen").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (player.tickCount % 200 == 0 && !OxygenTankItem.consume(tank, 1)) {
            player.hurt(player.damageSources().drown(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.oxygen_depleted").withStyle(ChatFormatting.RED), true);
        }
    }

    private static void applyMarsAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 1, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false, false));
        if (isMarsDustStorm(player.serverLevel())) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, true, false, false));
        }
    }

    private static void applyMercuryAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 1, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false, false));
    }

    private static void applyVenusAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, true, false, false));
    }

    private static void applyCeresAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 5, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 1, true, false, false));
    }

    private static void applyVestaAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 6, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 1, true, false, false));
    }

    private static void applySaturnOrbitObservation(ServerPlayer player) {
        player.getPersistentData().putBoolean(SATURN_ORBIT_MODE_TAG, true);
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 1, true, false, false));
        if (player.getY() < SATURN_ORBIT_MIN_Y || player.getY() > SATURN_ORBIT_MAX_Y) {
            player.teleportTo(player.serverLevel(), player.getX(), SATURN_ORBIT_Y, player.getZ(),
                    Collections.emptySet(), player.getYRot(), player.getXRot());
        }
        player.setDeltaMovement(player.getDeltaMovement().x, Math.max(-0.02D, player.getDeltaMovement().y),
                player.getDeltaMovement().z);
        player.resetFallDistance();
        if (player.tickCount % 240 == 0) {
            player.displayClientMessage(Component.translatable("message.ultratech.saturn.orbit_mode").withStyle(ChatFormatting.AQUA), true);
        }
    }

    private static void applyUranusAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false, false));
    }

    private static void applyNeptuneAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, true, false, false));
    }

    private static void applyPlutoAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 80, 5, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 1, true, false, false));
    }

    private static void enforceMarsAtmosphere(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        ItemStack tank = findOxygenTank(player);
        int oxygenInterval = isMarsDustStorm(player.serverLevel()) ? 100 : 200;
        if (!protectedBySuit || tank.isEmpty()) {
            if (player.tickCount % 200 == 0) {
                player.hurt(player.damageSources().drown(), 1.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.mars.thin_atmosphere").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (player.tickCount % oxygenInterval == 0 && !OxygenTankItem.consume(tank, 1)) {
            player.hurt(player.damageSources().drown(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.oxygen_depleted").withStyle(ChatFormatting.RED), true);
        }
    }

    private static void enforceMercuryAtmosphere(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        ItemStack tank = findOxygenTank(player);
        if (!protectedBySuit || tank.isEmpty()) {
            if (player.tickCount % 30 == 0) {
                player.hurt(player.damageSources().drown(), 1.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.mercury.no_oxygen").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (player.tickCount % 160 == 0 && !OxygenTankItem.consume(tank, 1)) {
            player.hurt(player.damageSources().drown(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.oxygen_depleted").withStyle(ChatFormatting.RED), true);
        }
    }

    private static void enforceVenusAtmosphere(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingTier5InsulatedSpaceSuit(player) || isProtectedByNearbyBase(player);
        ItemStack tank = findOxygenTank(player);
        if (!protectedBySuit || tank.isEmpty()) {
            if (player.tickCount % 20 == 0) {
                player.hurt(player.damageSources().drown(), 2.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.venus.pressure_no_suit").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (player.tickCount % 200 == 0 && !OxygenTankItem.consume(tank, 1)) {
            player.hurt(player.damageSources().drown(), 2.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.oxygen_depleted").withStyle(ChatFormatting.RED), true);
        }
    }

    private static void enforceCeresAtmosphere(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        ItemStack tank = findOxygenTank(player);
        if (!protectedBySuit || tank.isEmpty()) {
            if (player.tickCount % 40 == 0) {
                player.hurt(player.damageSources().drown(), 1.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.ceres.no_oxygen").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (player.tickCount % 200 == 0 && !OxygenTankItem.consume(tank, 1)) {
            player.hurt(player.damageSources().drown(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.oxygen_depleted").withStyle(ChatFormatting.RED), true);
        }
    }

    private static void enforceVestaAtmosphere(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        ItemStack tank = findOxygenTank(player);
        if (!protectedBySuit || tank.isEmpty()) {
            if (player.tickCount % 40 == 0) {
                player.hurt(player.damageSources().drown(), 1.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.vesta.no_oxygen").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (player.tickCount % 200 == 0 && !OxygenTankItem.consume(tank, 1)) {
            player.hurt(player.damageSources().drown(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.oxygen_depleted").withStyle(ChatFormatting.RED), true);
        }
    }

    private static void enforcePlutoAtmosphere(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        ItemStack tank = findOxygenTank(player);
        if (!protectedBySuit || tank.isEmpty()) {
            if (player.tickCount % 40 == 0) {
                player.hurt(player.damageSources().drown(), 1.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.pluto.no_oxygen").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (player.tickCount % 200 == 0 && !OxygenTankItem.consume(tank, 1)) {
            player.hurt(player.damageSources().drown(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.oxygen_depleted").withStyle(ChatFormatting.RED), true);
        }
    }

    private static void enforceMarsTemperatureAndDust(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || isWearingSpaceSuit(player) || isProtectedByNearbyBase(player)) {
            return;
        }
        int skyLight = player.serverLevel().getBrightness(net.minecraft.world.level.LightLayer.SKY, player.blockPosition());
        if (skyLight <= 4 && player.tickCount % 100 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.mars.frozen").withStyle(ChatFormatting.AQUA), true);
        }
        if (isMarsDustStorm(player.serverLevel()) && player.serverLevel().canSeeSky(player.blockPosition()) && player.tickCount % 200 == 0) {
            player.hurt(player.damageSources().cactus(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.mars.dust_storm").withStyle(ChatFormatting.GOLD), true);
        }
    }

    private static void enforceMercuryTemperatureAndHazards(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        int skyLight = player.serverLevel().getBrightness(net.minecraft.world.level.LightLayer.SKY, player.blockPosition());
        boolean shaded = !player.serverLevel().canSeeSky(player.blockPosition());
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        if (!protectedBySuit) {
            if (skyLight >= 14 && !shaded && player.tickCount % 40 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_COOLER.get())) {
                player.hurt(player.damageSources().hotFloor(), 2.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.mercury.overheated").withStyle(ChatFormatting.GOLD), true);
            } else if (skyLight <= 2 && player.tickCount % 40 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
                player.hurt(player.damageSources().freeze(), 2.0F);
                player.displayClientMessage(Component.translatable("message.ultratech.mercury.frozen").withStyle(ChatFormatting.AQUA), true);
            }
        }
        if (skyLight >= 14 && !shaded && player.tickCount % 100 == 0) {
            player.hurt(player.damageSources().magic(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.mercury.solar_wind").withStyle(ChatFormatting.YELLOW), true);
        }
        if (player.serverLevel().canSeeSky(player.blockPosition()) && player.tickCount % 2000 == 0
                && player.getRandom().nextFloat() < 0.01F) {
            player.hurt(player.damageSources().fallingBlock(player), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.mercury.micrometeorite").withStyle(ChatFormatting.GRAY), true);
        }
    }

    private static void enforceVenusTemperatureAndPressure(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingTier5InsulatedSpaceSuit(player) || isProtectedByNearbyBase(player);
        if (!protectedBySuit && player.tickCount % 20 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_COOLER.get())) {
            player.hurt(player.damageSources().hotFloor(), 3.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.venus.overheated").withStyle(ChatFormatting.GOLD), true);
        }
        if (player.getY() > 300.0D && player.serverLevel().canSeeSky(player.blockPosition()) && player.tickCount % 60 == 0) {
            player.hurt(player.damageSources().magic(), protectedBySuit ? 0.5F : 2.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.venus.acid_cloud").withStyle(ChatFormatting.YELLOW), true);
            damageHeldAndArmor(player, protectedBySuit ? 1 : 2);
        }
    }

    private static void enforceCeresTemperatureAndHazards(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        if (!protectedBySuit && player.tickCount % 100 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.ceres.frozen").withStyle(ChatFormatting.AQUA), true);
        }
        if (player.serverLevel().canSeeSky(player.blockPosition()) && player.tickCount % 4000 == 0
                && player.getRandom().nextFloat() < 0.01F) {
            player.hurt(player.damageSources().fallingBlock(player), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.ceres.micrometeorite").withStyle(ChatFormatting.GRAY), true);
        }
    }

    private static void enforceVestaTemperatureAndHazards(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingSpaceSuit(player) || isProtectedByNearbyBase(player);
        if (!protectedBySuit && player.tickCount % 100 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.vesta.frozen").withStyle(ChatFormatting.AQUA), true);
        }
        if (player.serverLevel().canSeeSky(player.blockPosition()) && player.tickCount % 4000 == 0
                && player.getRandom().nextFloat() < 0.01F) {
            player.hurt(player.damageSources().fallingBlock(player), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.vesta.micrometeorite").withStyle(ChatFormatting.GRAY), true);
        }
    }

    private static void enforceUranusTemperature(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || isWearingSpaceSuit(player) || isProtectedByNearbyBase(player)) {
            return;
        }
        if (player.tickCount % 60 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.uranus.frozen").withStyle(ChatFormatting.AQUA), true);
        }
    }

    private static void enforceNeptuneStorms(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean protectedBySuit = isWearingTier5InsulatedSpaceSuit(player) || isProtectedByNearbyBase(player);
        if (!protectedBySuit && player.serverLevel().canSeeSky(player.blockPosition()) && player.tickCount % 40 == 0) {
            player.hurt(player.damageSources().cactus(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.neptune.wind_pressure").withStyle(ChatFormatting.BLUE), true);
        }
        if (!protectedBySuit && player.tickCount % 80 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.neptune.frozen").withStyle(ChatFormatting.AQUA), true);
        }
    }

    private static void enforcePlutoTemperature(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || isWearingSpaceSuit(player) || isProtectedByNearbyBase(player)) {
            return;
        }
        if (player.tickCount % 60 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.pluto.frozen").withStyle(ChatFormatting.AQUA), true);
        }
    }

    private static void applyIoAtmosphere(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 2, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false, false));
    }

    private static void enforceIoAtmosphere(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || isWearingSpaceSuit(player) || isProtectedByNearbyBase(player)) {
            return;
        }
        if (player.tickCount % 40 == 0) {
            player.hurt(player.damageSources().drown(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.io.no_suit").withStyle(ChatFormatting.YELLOW), true);
        }
    }

    private static void enforceIoTemperatureAndCorrosion(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || isProtectedByNearbyBase(player)) {
            return;
        }
        boolean daySide = player.serverLevel().getDayTime() % 24000L < 12000L;
        if (!isWearingSpaceSuit(player) && player.tickCount % 60 == 0) {
            player.hurt(daySide ? player.damageSources().hotFloor() : player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable(daySide ? "message.ultratech.io.overheated" : "message.ultratech.io.frozen")
                    .withStyle(daySide ? ChatFormatting.GOLD : ChatFormatting.AQUA), true);
        }
        if (!isWearingTier5InsulatedSpaceSuit(player) && player.serverLevel().canSeeSky(player.blockPosition()) && player.tickCount % 80 == 0) {
            player.hurt(player.damageSources().cactus(), 1.0F);
            damageHeldAndArmor(player, 1);
            player.displayClientMessage(Component.translatable("message.ultratech.io.corrosion").withStyle(ChatFormatting.GREEN), true);
        }
    }

    private static void spawnIoSulfurVents(ServerPlayer player) {
        if (player.tickCount % 10 != 0) {
            return;
        }
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        for (int i = 0; i < 3; i++) {
            int dx = Mth.floor(Math.sin((player.tickCount + i * 31) * 0.37D) * 5.0D);
            int dz = Mth.floor(Math.cos((player.tickCount + i * 47) * 0.29D) * 5.0D);
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, center.offset(dx, 0, dz));
            BlockState state = level.getBlockState(surface.below());
            if (state.is(ModBlocks.IONIAN_SULFUR_BLOCK.get()) || state.is(ModBlocks.IONIAN_VOLCANIC_GLASS.get())) {
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, surface.getX() + 0.5D, surface.getY() + 0.1D, surface.getZ() + 0.5D,
                        2, 0.18D, 0.4D, 0.18D, 0.015D);
            }
        }
    }

    private static void enforceMoonTemperature(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || isWearingSpaceSuit(player) || isProtectedByNearbyBase(player)) {
            return;
        }
        int skyLight = player.serverLevel().getBrightness(net.minecraft.world.level.LightLayer.SKY, player.blockPosition());
        boolean shaded = !player.serverLevel().canSeeSky(player.blockPosition());
        if (skyLight >= 12 && !shaded && player.tickCount % 100 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_COOLER.get())) {
            player.hurt(player.damageSources().hotFloor(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.overheated").withStyle(ChatFormatting.GOLD), true);
        } else if (skyLight <= 4 && player.tickCount % 60 == 0 && !isNearPoweredFacility(player, ModBlocks.LUNAR_HEATER.get())) {
            player.hurt(player.damageSources().freeze(), 1.0F);
            player.displayClientMessage(Component.translatable("message.ultratech.moon.frozen").withStyle(ChatFormatting.AQUA), true);
        }
    }

    private static boolean isWearingSpaceSuit(ServerPlayer player) {
        for (java.util.Map<ArmorItem.Type, net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item>> suit : ModItems.SPACE_SUIT_ITEMS.values()) {
            if (player.getItemBySlot(EquipmentSlot.HEAD).is(suit.get(ArmorItem.Type.HELMET).get())
                    && player.getItemBySlot(EquipmentSlot.CHEST).is(suit.get(ArmorItem.Type.CHESTPLATE).get())
                    && player.getItemBySlot(EquipmentSlot.LEGS).is(suit.get(ArmorItem.Type.LEGGINGS).get())
                    && player.getItemBySlot(EquipmentSlot.FEET).is(suit.get(ArmorItem.Type.BOOTS).get())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWearingTier5InsulatedSpaceSuit(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.TIER5_INSULATED_SPACE_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.TIER5_INSULATED_SPACE_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.TIER5_INSULATED_SPACE_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.TIER5_INSULATED_SPACE_BOOTS.get());
    }

    private static void damageHeldAndArmor(ServerPlayer player, int amount) {
        player.getMainHandItem().hurtAndBreak(amount, player, broken -> broken.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                stack.hurtAndBreak(amount, player, broken -> broken.broadcastBreakEvent(slot));
            }
        }
    }

    private static ItemStack findOxygenTank(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.OXYGEN_TANK.get())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void evaporateNearbyMoonFluids(ServerPlayer player) {
        if (player.tickCount % 10 != 0) {
            return;
        }
        BlockPos center = player.blockPosition();
        ServerLevel level = player.serverLevel();
        BlockPos.betweenClosed(center.offset(-4, -3, -4), center.offset(4, 3, 4)).forEach(pos -> {
            if (level.getFluidState(pos).is(Fluids.WATER) || level.getFluidState(pos).is(Fluids.LAVA)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
        });
    }

    private static boolean isLunarDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.LUNAR) || level.dimension().equals(UltraTechDimensions.MOON);
    }

    private static boolean isSpaceDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.SPACE);
    }

    private static boolean isMartianDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.MARTIAN);
    }

    private static boolean isMercurianDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.MERCURIAN);
    }

    private static boolean isVenusianDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.VENUSIAN);
    }

    private static boolean isCeresDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.CERES);
    }

    private static boolean isVestaDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.VESTA);
    }

    private static boolean isSaturnDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.SATURNIAN);
    }

    private static boolean isUranusDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.URANIAN);
    }

    private static boolean isNeptuneDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.NEPTUNIAN);
    }

    private static boolean isPlutoDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.PLUTONIAN);
    }

    private static boolean isIonianDimension(Level level) {
        return level.dimension().equals(UltraTechDimensions.IONIAN);
    }

    private static String bodyForDimension(Level level) {
        if (isSaturnDimension(level)) {
            return StarChartItem.BODY_SATURN;
        }
        if (isUranusDimension(level)) {
            return StarChartItem.BODY_URANUS;
        }
        if (isNeptuneDimension(level)) {
            return StarChartItem.BODY_NEPTUNE;
        }
        if (isPlutoDimension(level)) {
            return StarChartItem.BODY_PLUTO;
        }
        if (isIonianDimension(level)) {
            return StarChartItem.BODY_IO;
        }
        if (isMercurianDimension(level)) {
            return StarChartItem.BODY_MERCURY;
        }
        if (isMartianDimension(level)) {
            return StarChartItem.BODY_MARS;
        }
        if (isVenusianDimension(level)) {
            return StarChartItem.BODY_VENUS;
        }
        if (isCeresDimension(level)) {
            return StarChartItem.BODY_CERES;
        }
        if (isVestaDimension(level)) {
            return StarChartItem.BODY_VESTA;
        }
        return StarChartItem.BODY_MOON;
    }

    private static boolean isBodyOpen(String body) {
        return StarChartItem.BODY_MOON.equals(body)
                || StarChartItem.BODY_MARS.equals(body)
                || StarChartItem.BODY_MERCURY.equals(body)
                || StarChartItem.BODY_VENUS.equals(body)
                || StarChartItem.BODY_CERES.equals(body)
                || StarChartItem.BODY_VESTA.equals(body)
                || StarChartItem.BODY_IO.equals(body)
                || StarChartItem.BODY_SATURN.equals(body)
                || StarChartItem.BODY_URANUS.equals(body)
                || StarChartItem.BODY_NEPTUNE.equals(body)
                || StarChartItem.BODY_PLUTO.equals(body);
    }

    @SubscribeEvent
    public static void onSaturnOrbitBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isSaturnDimension(player.level())) {
            return;
        }
        if (isSaturnOrbitalDeployable(event.getPlacedBlock().getBlock())) {
            return;
        }
        event.setCanceled(true);
        player.displayClientMessage(Component.translatable("message.ultratech.saturn.block_placement_forbidden").withStyle(ChatFormatting.GOLD), true);
    }

    @SubscribeEvent
    public static void onSaturnOrbitRightClick(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof ServerPlayer player)
                || !isSaturnDimension(player.level()) || !(event.getItemStack().getItem() instanceof BlockItem blockItem)) {
            return;
        }
        Block block = blockItem.getBlock();
        if (!isSaturnOrbitalDeployable(block)) {
            event.setCanceled(true);
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            player.displayClientMessage(Component.translatable("message.ultratech.saturn.block_placement_forbidden").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        Vec3 deploymentPoint = player.getEyePosition().add(player.getLookAngle().scale(3.0D));
        BlockPos deploymentPos = BlockPos.containing(deploymentPoint);
        if (!event.getLevel().isEmptyBlock(deploymentPos)) {
            event.setCanceled(true);
            event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            return;
        }
        BlockState state = block.defaultBlockState();
        if (event.getLevel().setBlock(deploymentPos, state, 3)) {
            block.setPlacedBy(event.getLevel(), deploymentPos, state, player, event.getItemStack());
            if (!player.isCreative()) {
                event.getItemStack().shrink(1);
            }
            event.setCanceled(true);
            event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            player.displayClientMessage(Component.translatable("message.ultratech.saturn.orbit_deployed").withStyle(ChatFormatting.AQUA), true);
        }
    }

    private static boolean isSaturnOrbitalDeployable(Block block) {
        return block == ModBlocks.ATMOSPHERIC_EXTRACTOR.get()
                || block == ModBlocks.HELIUM3_COLLECTOR.get()
                || block == ModBlocks.PROBE_LAUNCH_TERMINAL.get()
                || block == ModBlocks.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get()
                || block == ModBlocks.PLANET_ORBIT_TRANSFER_STATION_DEPLOY_TERMINAL.get()
                || block == ModBlocks.PLANET_ORBIT_TRANSFER_STATION_MONITOR_TERMINAL.get();
    }

    private static long spaceTravelDurationTicks(String body, ServerPlayer player) {
        if (hasCreativeSpaceflight(player)) {
            return creativeFiveLightSpeedTicks(body, player);
        }
        int strength = spacecraftStrength(player);
        long base = switch (body) {
            case StarChartItem.BODY_MERCURY -> 63_792_000L;
            case StarChartItem.BODY_VENUS -> 20_736_000L;
            case StarChartItem.BODY_MARS -> 29_376_000L;
            case StarChartItem.BODY_CERES -> 151_200_000L;
            case StarChartItem.BODY_VESTA -> 158_400_000L;
            case StarChartItem.BODY_JUPITER -> 310_000_000L;
            case StarChartItem.BODY_IO -> 315_000_000L;
            case StarChartItem.BODY_SATURN -> 572_000_000L;
            case StarChartItem.BODY_URANUS -> 1_150_000_000L;
            case StarChartItem.BODY_NEPTUNE -> 1_800_000_000L;
            case StarChartItem.BODY_PLUTO -> 2_100_000_000L;
            default -> 144_000L;
        };
        return Math.max(2_400L, base / Math.max(1, strength));
    }

    private static long correctedSpaceTravelDurationTicks(ServerPlayer player, String body, CompoundTag data) {
        long stored = Math.max(1L, data.getLong(SPACE_TRAVEL_DURATION_TAG));
        long expected = spaceTravelDurationTicks(body, player);
        if (hasCreativeSpaceflight(player)) {
            return Math.min(stored, expected);
        }
        return stored;
    }

    private static long creativeFiveLightSpeedTicks(String body, ServerPlayer player) {
        if (StarChartItem.BODY_MARS.equals(body)) {
            return earthMarsFiveLightSpeedTicks(player);
        }
        return switch (body) {
            case StarChartItem.BODY_MERCURY -> 1_224L;
            case StarChartItem.BODY_VENUS -> 548L;
            case StarChartItem.BODY_CERES -> 5_604L;
            case StarChartItem.BODY_VESTA -> 5_870L;
            case StarChartItem.BODY_JUPITER -> 8_380L;
            case StarChartItem.BODY_IO -> 8_580L;
            case StarChartItem.BODY_SATURN -> 17_080L;
            case StarChartItem.BODY_URANUS -> 36_300L;
            case StarChartItem.BODY_NEPTUNE -> 58_036L;
            case StarChartItem.BODY_PLUTO -> 66_712L;
            default -> 100L;
        };
    }

    private static long earthMarsFiveLightSpeedTicks(ServerPlayer player) {
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        long time = overworld == null ? player.serverLevel().getGameTime() : overworld.getGameTime();
        long synodicPeriod = 780L * 24_000L;
        double phase = (Math.floorMod(time, synodicPeriod) / (double) synodicPeriod) * Math.PI * 2.0D;
        double oppositionToConjunction = (1.0D - Math.cos(phase)) * 0.5D;
        long nearestTicks = 36L * 20L;
        long farthestTicks = 264L * 20L;
        return Math.round(nearestTicks + (farthestTicks - nearestTicks) * oppositionToConjunction);
    }


    private static int spacecraftStrength(ServerPlayer player) {
        int strength = 1;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ORBITAL_ASCENT_DEVICE.get())) {
                int stackStrength = stack.hasTag() && stack.getOrCreateTag().contains(OrbitalAscentDeviceItem.FLIGHT_STRENGTH_TAG)
                        ? stack.getOrCreateTag().getInt(OrbitalAscentDeviceItem.FLIGHT_STRENGTH_TAG)
                        : 1;
                strength = Math.max(strength, stackStrength);
            }
        }
        return strength;
    }

    private static boolean hasCreativeSpaceflight(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return true;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ORBITAL_ASCENT_DEVICE.get()) && OrbitalAscentDeviceItem.isCreativeSpaceflight(stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isMarsDustStorm(ServerLevel level) {
        long day = level.getDayTime() / 24000L;
        long cycle = Math.floorMod(day + 3L, 17L);
        return cycle >= 10L && cycle <= 13L;
    }

    private static boolean hasResearchStage(ServerPlayer player, int stage) {
        if (player.isCreative() || player.isSpectator()) {
            return true;
        }
        PlayerResearchSavedData.PlayerResearch research = PlayerResearchSavedData.get(player.server).getOrCreate(player.getUUID());
        return research.unlockedStage() >= stage;
    }

    private static boolean isProtectedByNearbyBase(ServerPlayer player) {
        return isNearFacility(player, ModBlocks.SEALED_LUNAR_BASE_BLOCK.get());
    }

    private static boolean isNearFacility(ServerPlayer player, net.minecraft.world.level.block.Block block) {
        BlockPos center = player.blockPosition();
        ServerLevel level = player.serverLevel();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -3, -5), center.offset(5, 3, 5))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(block)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNearPoweredFacility(ServerPlayer player, net.minecraft.world.level.block.Block block) {
        BlockPos center = player.blockPosition();
        ServerLevel level = player.serverLevel();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -3, -5), center.offset(5, 3, 5))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(block) && LunarFacilityBlockEntity.consumeProtectionEnergy(level, pos)) {
                return true;
            }
        }
        return false;
    }

    private static void clearTransition(ServerPlayer player) {
        clearTransitionCountdown(player);
        player.getPersistentData().remove(LUNAR_RETURN_STABLE_TICKS_TAG);
    }

    private static void clearTransitionCountdown(ServerPlayer player) {
        player.getPersistentData().remove(COUNTDOWN_TAG);
        player.getPersistentData().remove(MODE_TAG);
    }

    private static void clearSpaceTravel(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        data.remove(SPACE_TRAVEL_ACTIVE_TAG);
        data.remove(SPACE_TRAVEL_RETURN_TAG);
        data.remove(SPACE_TRAVEL_BODY_TAG);
        data.remove(SPACE_TRAVEL_TICKS_TAG);
        data.remove(SPACE_TRAVEL_DURATION_TAG);
        data.remove(SPACE_TRAVEL_TARGET_X_TAG);
        data.remove(SPACE_TRAVEL_TARGET_Z_TAG);
        data.remove(SPACE_TRAVEL_RETURN_X_TAG);
        data.remove(SPACE_TRAVEL_RETURN_Z_TAG);
        clearArrivalChunkPreload(player);
        ModNetwork.sendSpaceTravelState(player, false, false, "", 0L, 1L);
    }
}
