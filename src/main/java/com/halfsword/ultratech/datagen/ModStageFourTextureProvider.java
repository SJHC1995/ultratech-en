package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.content.GearGroupTier;
import com.halfsword.ultratech.content.MiningRobotKind;
import com.halfsword.ultratech.content.PowerCoreType;
import com.halfsword.ultratech.content.PowerLevel;
import com.halfsword.ultratech.content.ProbeTier;
import com.halfsword.ultratech.content.RelayStationTier;
import com.halfsword.ultratech.content.SpaceComputeAssemblyComponent;
import com.halfsword.ultratech.content.SpaceIndustryTerminalKind;
import com.halfsword.ultratech.content.SpaceSuitTier;
import com.halfsword.ultratech.item.AssemblyRobotClusterItem;
import com.halfsword.ultratech.item.SpaceComputeStationAssemblyPackageItem;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public class ModStageFourTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModStageFourTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Texture: transmission shaft, steel rods #A9A9A9 with bronze gear collar #CD7F32.
                saveItem(cachedOutput, "transmission_shaft", image -> {
                    fill(image, 0x00000000);
                    rect(image, 7, 1, 8, 15, 0xFFA9A9A9);
                    rect(image, 6, 1, 9, 15, 0xFF555555);
                    oval(image, 3, 5, 10, 6, 0xFFCD7F32);
                    oval(image, 6, 7, 4, 2, 0xFF2B2B2B);
                    line(image, 5, 5, 12, 5, 0xFFFFD080);
                });
                // Texture: torque wrench, steel head #C0C0C0, dark grip #4A4A4A, bronze torque scale #CD7F32.
                saveItem(cachedOutput, "torque_wrench", image -> {
                    fill(image, 0x00000000);
                    line(image, 3, 13, 12, 4, 0xFF1F1F1F);
                    line(image, 4, 13, 13, 4, 0xFFC0C0C0);
                    rect(image, 10, 2, 14, 4, 0xFFC0C0C0);
                    rect(image, 11, 5, 13, 7, 0xFFCD7F32);
                    rect(image, 2, 12, 5, 14, 0xFF4A4A4A);
                    point(image, 12, 3, 0xFFFFFFFF);
                });
                // Texture: mechanical gearbox idle is supplied by existing machine assets; avoid duplicate generated resources.
                // Texture: mechanical gearbox active, same housing with bright kinetic highlights and sparks.
                saveBlock64(cachedOutput, "mechanical_gearbox_active", image -> gearbox64(image, true));
                // Texture: mechanical gearbox vertical shaft output, bolted bearing cap for top and bottom faces.
                saveBlock64(cachedOutput, "mechanical_gearbox_axis", image -> gearboxAxis64(image));
                for (GearGroupTier tier : GearGroupTier.TIERS) {
                    saveItem(cachedOutput, tier.itemName(), image -> gearGroup(image, tier.colorA(), tier.colorB()));
                }
                // Texture: power monitor, steel frame #4C5661, redstone diode #FF3030, SU meter #46C1FF.
                saveBlock(cachedOutput, "power_monitor", image -> {
                    fill(image, 0xFF22272E);
                    rect(image, 1, 1, 14, 14, 0xFF4C5661);
                    rect(image, 3, 3, 12, 12, 0xFF111820);
                    rect(image, 4, 9, 11, 11, 0xFF46C1FF);
                    rect(image, 4, 5, 6, 7, 0xFFFF3030);
                    rect(image, 9, 5, 11, 7, 0xFFFF3030);
                    line(image, 4, 4, 12, 4, 0xFFAAB4C0);
                });
                // Texture: small UI slider marker used by the gearbox screen.
                saveGui(cachedOutput, "gearbox_slider", image -> {
                    fill(image, 0x00000000);
                    rect(image, 6, 1, 9, 14, 0xFFDAA520);
                    rect(image, 4, 6, 11, 9, 0xFFFFFFFF);
                });
                // Texture: UI status lamp atlas: green, yellow, red industrial lights.
                saveGui(cachedOutput, "gearbox_status_lamps", image -> {
                    fill(image, 0x00000000);
                    oval(image, 1, 4, 4, 4, 0xFF42E878);
                    oval(image, 6, 4, 4, 4, 0xFFFFD34A);
                    oval(image, 11, 4, 4, 4, 0xFFFF3535);
                });
                // Texture: 64x64 GUI planet icons used by probe monitor terminal. Inspired by local references, drawn as original pixel assets.
                saveGui64(cachedOutput, "planet_earth", image -> planetIcon(image, 0xFF113E7A, 0xFF1C7FD1, 0xFFFFFFFF, 0xFF5ED083));
                saveGui64(cachedOutput, "planet_moon", image -> planetIcon(image, 0xFF4E4E4E, 0xFFD7D7D7, 0xFFFFFFFF, 0xFF8A8A8A));
                saveGui64(cachedOutput, "planet_mars", image -> planetIcon(image, 0xFF7A2618, 0xFFD66A42, 0xFFFFB06A, 0xFF4A1610));
                saveGui64(cachedOutput, "planet_mercury", image -> planetIcon(image, 0xFF404348, 0xFFC7B48A, 0xFFE8E0CC, 0xFF77706A));
                saveGui64(cachedOutput, "planet_ceres", image -> planetIcon(image, 0xFF2E3238, 0xFFBFD4E8, 0xFFFFFFFF, 0xFF6F7A86));
                saveGui64(cachedOutput, "planet_vesta", image -> planetIcon(image, 0xFF2A2520, 0xFFA36B42, 0xFFFFD6A0, 0xFF5A4A3E));
                for (SpaceSuitTier tier : SpaceSuitTier.TIERS) {
                    if (tier.level() == 1) {
                        continue;
                    }
                    saveItem(cachedOutput, tier.itemName("helmet"), image -> spaceSuitIcon(image, tier.level(), 0));
                    saveItem(cachedOutput, tier.itemName("chestplate"), image -> spaceSuitIcon(image, tier.level(), 1));
                    saveItem(cachedOutput, tier.itemName("leggings"), image -> spaceSuitIcon(image, tier.level(), 2));
                    saveItem(cachedOutput, tier.itemName("boots"), image -> spaceSuitIcon(image, tier.level(), 3));
                }
                for (PowerCoreType type : PowerCoreType.TYPES) {
                    for (PowerLevel level : PowerLevel.values()) {
                        saveItem32(cachedOutput, type.itemName(level), image -> powerCoreItem32(image, type, level));
                    }
                }
                // Texture: solid rocket fuel, compact ammonium-perchlorate style grain in a sealed red-white booster cartridge.
                saveItem(cachedOutput, "solid_rocket_fuel", image -> solidRocketFuel(image));
                // Texture: entity atlas fallback for the hard-surface UltraTech rocket renderer.
                saveEntity64(cachedOutput, "ultratech_rocket", this::rocketEntityTexture64);
                // Texture: entity atlas fallback for the planetary rover renderer.
                saveEntity64(cachedOutput, "planetary_rover", this::roverEntityTexture64);
                // Texture: item icon for the placeable rocket, wide enough to read as a spacecraft in the creative tab.
                saveItem32(cachedOutput, "ultratech_rocket", this::rocketItemTexture32);
                // Texture: item icon for the placeable planetary rover.
                saveItem(cachedOutput, "planetary_rover", this::roverItemTexture);
                // Texture: creative space instrument deployer, a gold orbital toolkit stamping active probes, relays, and mining robots.
                saveItem(cachedOutput, "creative_space_instrument_deployer", image -> spaceInstrumentControl(image, true));
                // Texture: creative space instrument remover, a red orbital toolkit dissolving deployed probe, relay, and mining robot markers.
                saveItem(cachedOutput, "creative_space_instrument_remover", image -> spaceInstrumentControl(image, false));
                // Texture: relay signal station, folded orbital antenna bus with cyan comms panels.
                for (ProbeTier tier : ProbeTier.TIERS) {
                    if (tier.level() == 1) {
                        continue;
                    }
                    saveItem(cachedOutput, tier.itemName(), image -> planetaryProbe(image, tier.level()));
                }
                for (RelayStationTier tier : RelayStationTier.TIERS) {
                    saveItem(cachedOutput, tier.itemName(), image -> relaySignalStation(image, tier.level()));
                }
                // Texture: probe launch terminal, steel shell with blue trajectory rail and ignition socket.
                saveBlock(cachedOutput, "probe_launch_terminal", image -> probeTerminal(image, 0xFF2E6B8F, 0xFFFFD36A, true));
                saveBlock64(cachedOutput, "probe_launch_terminal_top", image -> terminalTop64(image, 0xFF2E6B8F, 0xFFFFD36A));
                saveBlock64(cachedOutput, "probe_launch_terminal_bottom", image -> terminalBottom64(image, 0xFF2E6B8F, 0xFFFFD36A));
                // Texture: probe monitor terminal, 64x64 pixel deep-space monitor with planets, orbital track, and telemetry bezel.
                saveBlock64(cachedOutput, "probe_monitor_terminal", this::probeMonitorTerminal64);
                saveBlock64(cachedOutput, "probe_monitor_terminal_top", this::probeMonitorTerminalTop);
                saveBlock64(cachedOutput, "probe_monitor_terminal_bottom", this::probeMonitorTerminalBottom);
                // Texture: probe transceiver terminal, radio uplink coils and cyan signal lens.
                saveBlock(cachedOutput, "probe_transceiver_terminal", image -> probeTerminal(image, 0xFF33445F, 0xFF00D8FF, false));
                saveBlock64(cachedOutput, "probe_transceiver_terminal_top", image -> terminalTop64(image, 0xFF33445F, 0xFF00D8FF));
                saveBlock64(cachedOutput, "probe_transceiver_terminal_bottom", image -> terminalBottom64(image, 0xFF33445F, 0xFF00D8FF));
                // Texture: star chart marker terminal, local annotation console with colored star-map pins.
                saveBlock64(cachedOutput, "star_chart_marker_terminal", this::starChartMarkerTerminal64);
                saveBlock64(cachedOutput, "star_chart_marker_terminal_top", image -> terminalTop64(image, 0xFF33445F, 0xFFB56BFF));
                saveBlock64(cachedOutput, "star_chart_marker_terminal_bottom", image -> terminalBottom64(image, 0xFF27313D, 0xFFB56BFF));
                // Texture: relay launch terminal, reinforced launch electronics with relay-bus socket and blue tracking mast.
                saveBlock(cachedOutput, "relay_signal_station_launch_terminal", this::relayLaunchTerminal);
                saveBlock64(cachedOutput, "relay_signal_station_launch_terminal_top", image -> terminalTop64(image, 0xFF46566A, 0xFF57D36A));
                saveBlock64(cachedOutput, "relay_signal_station_launch_terminal_bottom", image -> terminalBottom64(image, 0xFF46566A, 0xFF57D36A));
                // Texture: mining robot collection terminal, virtual-thread mining telemetry with cargo lanes and orbital ore buffers.
                saveBlock64(cachedOutput, "mining_robot_collection_terminal", this::miningRobotCollectionTerminal64);
                saveBlock64(cachedOutput, "mining_robot_collection_terminal_top", image -> terminalTop64(image, 0xFF4E5968, 0xFFFFD36A));
                saveBlock64(cachedOutput, "mining_robot_collection_terminal_bottom", image -> terminalBottom64(image, 0xFF313A45, 0xFFFFD36A));
                // Navigation and collection consoles use the same heavy terminal chassis, with dedicated
                // 64px top access covers and underslung mounting plates instead of inherited flat faces.
                saveBlock64(cachedOutput, "spacecraft_navigation_console_top", image -> terminalTop64(image, 0xFF263B52, 0xFF00B8FF));
                saveBlock64(cachedOutput, "spacecraft_navigation_console_bottom", image -> terminalBottom64(image, 0xFF1A2A3A, 0xFF00B8FF));
                saveBlock64(cachedOutput, "helium3_collector_top", image -> terminalTop64(image, 0xFF3F5360, 0xFF8AE6FF));
                saveBlock64(cachedOutput, "helium3_collector_bottom", image -> terminalBottom64(image, 0xFF26333D, 0xFF8AE6FF));
                for (SpaceIndustryTerminalKind kind : SpaceIndustryTerminalKind.values()) {
                    int accent = switch (kind.stationType()) {
                        case SPACE_COMPUTE, SPACE_COMPUTE_ASSEMBLY -> 0xFF00D8FF;
                        case PROBE_ASSEMBLY -> 0xFF38D7FF;
                        case RELAY_ASSEMBLY -> 0xFF57D36A;
                        case GROUND_TRANSFER -> 0xFF57D36A;
                        case ORBIT_TRANSFER -> 0xFFFFD36A;
                        case ASSEMBLY_DEPLOYMENT -> 0xFF38D7FF;
                        case ASSEMBLY_MONITOR -> 0xFF00D8FF;
                        case CONVERTER -> 0xFFFF8A4A;
                    };
                    if (kind == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR) {
                        saveBlock64(cachedOutput, kind.id(), this::assemblyClusterMonitorTerminal64);
                    } else {
                        saveBlock64(cachedOutput, kind.id(), image -> spaceIndustryTerminal64(image, accent, kind.deployTerminal()));
                    }
                    saveBlock64(cachedOutput, kind.id() + "_top", image -> terminalTop64(image, 0xFF35404C, accent));
                    saveBlock64(cachedOutput, kind.id() + "_bottom", image -> terminalBottom64(image, 0xFF242B34, accent));
                }
                for (MiningRobotKind kind : MiningRobotKind.values()) {
                    for (int tier = 1; tier <= 7; tier++) {
                        final int robotTier = tier;
                        saveItem64(cachedOutput, kind.itemName(robotTier), image -> miningRobotClusterItem64(image, kind, robotTier));
                    }
                }
                for (int tier = 1; tier <= 7; tier++) {
                    final int clusterTier = tier;
                    saveItem64(cachedOutput, AssemblyRobotClusterItem.itemName(clusterTier), image -> assemblyRobotClusterItem64(image, clusterTier));
                }
                saveGui64(cachedOutput, "deployment_status_active", image -> statusLamp64(image, 0xFF57D36A));
                saveGui64(cachedOutput, "deployment_status_paused", image -> statusLamp64(image, 0xFFFFD36A));
                saveGui64(cachedOutput, "deployment_status_idle", image -> statusLamp64(image, 0xFF8AA0B8));
                for (SpaceComputeAssemblyComponent component : SpaceComputeAssemblyComponent.COMPONENTS) {
                    saveItem64(cachedOutput, component.id(), image -> spaceComputeAssemblyComponent64(image, component));
                }
                for (int tier = 1; tier <= 7; tier++) {
                    final int packageTier = tier;
                    saveItem64(cachedOutput, SpaceComputeStationAssemblyPackageItem.itemName(packageTier), image -> spaceComputeAssemblyPackage64(image, packageTier));
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate stage four textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Stage Four Textures";
    }

    private void gearbox(BufferedImage image, boolean active) {
        fill(image, 0xFF15191D);
        rect(image, 1, 1, 14, 14, 0xFF4C5661);
        rect(image, 3, 3, 12, 12, 0xFF20262C);
        gear(image, 5, 5, active ? 0xFFFFB347 : 0xFFCD7F32);
        gear(image, 10, 10, active ? 0xFFFFD36A : 0xFFB87333);
        line(image, 3, 12, 12, 3, active ? 0xFF46C1FF : 0xFF69737F);
        if (active) {
            point(image, 2, 4, 0xFFFFFFAA);
            point(image, 13, 11, 0xFFFFFFAA);
        }
    }

    private void gearbox64(BufferedImage image, boolean active) {
        fill(image, 0xFF15191D);
        rect(image, 2, 2, 61, 61, 0xFF313941);
        rect(image, 5, 5, 58, 58, 0xFF56616B);
        rect(image, 9, 9, 54, 54, 0xFF222931);
        rect(image, 12, 12, 51, 51, 0xFF161C22);
        largeGear(image, 25, 25, 13, active ? 0xFFFFB347 : 0xFFCD7F32, 0xFF4A2A16);
        largeGear(image, 41, 40, 12, active ? 0xFFFFD36A : 0xFFB87333, 0xFF4A2A16);
        largeGear(image, 25, 45, 8, active ? 0xFFFFC05A : 0xFFA66A2A, 0xFF3B2412);
        line(image, 12, 52, 52, 12, active ? 0xFF46C1FF : 0xFF69737F);
        rect(image, 2, 29, 8, 35, 0xFF2A2E35);
        rect(image, 56, 29, 62, 35, 0xFF2A2E35);
        if (active) {
            for (int i = 0; i < 12; i++) {
                int x = 10 + (i * 17) % 46;
                int y = 8 + (i * 23) % 48;
                point(image, x, y, 0xFFFFFFAA);
            }
        }
    }

    private void gearboxAxis64(BufferedImage image) {
        fill(image, 0xFF161B20);
        rect(image, 3, 3, 60, 60, 0xFF505A64);
        rect(image, 8, 8, 55, 55, 0xFF2A3038);
        oval(image, 14, 14, 36, 36, 0xFF737F8C);
        oval(image, 19, 19, 26, 26, 0xFFC0C8D0);
        oval(image, 25, 25, 14, 14, 0xFF20242A);
        rect(image, 29, 2, 35, 61, 0xFF9AA3AD);
        rect(image, 2, 29, 61, 35, 0xFF7F8892);
        oval(image, 8, 8, 6, 6, 0xFF22262B);
        oval(image, 50, 8, 6, 6, 0xFF22262B);
        oval(image, 8, 50, 6, 6, 0xFF22262B);
        oval(image, 50, 50, 6, 6, 0xFF22262B);
        line(image, 17, 17, 47, 47, 0x55FFFFFF);
    }

    private void gearGroup(BufferedImage image, int colorA, int colorB) {
        fill(image, 0x00000000);
        gear(image, 5, 6, withAlpha(colorA));
        gear(image, 10, 10, withAlpha(colorB));
        rect(image, 4, 11, 12, 13, 0xFF3C4148);
        rect(image, 5, 12, 11, 12, 0xFFC8D0D8);
        point(image, 3, 3, 0xFFFFFFFF);
        point(image, 12, 5, 0xAAFFFFFF);
    }

    private void probeTerminal(BufferedImage image, int panelColor, int accentColor, boolean launch) {
        fill(image, 0xFF1A1E24);
        rect(image, 1, 1, 14, 14, 0xFF57616C);
        rect(image, 2, 2, 13, 13, 0xFF2B3138);
        rect(image, 4, 3, 11, 7, 0xFF05080C);
        line(image, 5, 5, 10, 5, accentColor);
        line(image, 8, 3, 8, 7, accentColor);
        rect(image, 3, 9, 12, 12, panelColor);
        rect(image, 4, 10, 5, 11, accentColor);
        rect(image, 10, 10, 11, 11, accentColor);
        if (launch) {
            line(image, 5, 12, 11, 9, accentColor);
            point(image, 12, 8, 0xFFFFFFFF);
        } else {
            line(image, 4, 12, 12, 12, 0x66FFFFFF);
            point(image, 7, 10, 0xFFFFFFFF);
        }
        point(image, 3, 3, 0x99FFFFFF);
    }

    private void probeMonitorTerminal64(BufferedImage image) {
        fill(image, 0xFF090B0F);
        rect(image, 0, 0, 63, 63, 0xFF0A0D12);
        rect(image, 2, 2, 61, 61, 0xFF222A34);
        rect(image, 4, 4, 59, 59, 0xFF5A6570);
        rect(image, 7, 7, 56, 56, 0xFF1C242D);
        rect(image, 10, 9, 53, 39, 0xFF05070C);
        rect(image, 12, 11, 51, 37, 0xFF081526);
        for (int i = 0; i < 54; i++) {
            int x = 14 + (i * 19) % 35;
            int y = 12 + (i * 31) % 23;
            point(image, x, y, i % 6 == 0 ? 0xFFFFFFFF : i % 3 == 0 ? 0xFF6EA8FF : 0xFF2F557A);
        }
        rect(image, 11, 10, 52, 11, 0xFF4F6B82);
        rect(image, 11, 37, 52, 38, 0xFF15283A);
        rect(image, 10, 9, 11, 39, 0xFF7D8792);
        rect(image, 52, 9, 53, 39, 0xFF2A333D);
        oval(image, 15, 24, 10, 10, 0xFF0D5EA8);
        oval(image, 18, 22, 7, 6, 0xFFCFE8FF);
        rect(image, 18, 30, 24, 33, 0xFF1A8CC8);
        oval(image, 44, 18, 9, 9, 0xFFE0D8C8);
        rect(image, 45, 20, 51, 22, 0xFF8A8172);
        point(image, 48, 18, 0xFFFFFFFF);
        line(image, 25, 28, 43, 23, 0xFF00D8FF);
        line(image, 25, 29, 43, 24, 0x6638D7FF);
        rect(image, 34, 25, 37, 28, 0xFFFFD36A);
        rect(image, 37, 27, 40, 30, 0xFFFF8A4A);
        rect(image, 8, 42, 56, 58, 0xFF111820);
        rect(image, 10, 44, 54, 56, 0xFF0B1118);
        for (int y = 45; y <= 55; y += 3) {
            rect(image, 12, y, 28, y, 0xFF57D36A);
            rect(image, 32, y, 47, y, 0xFF00D8FF);
        }
        rect(image, 50, 45, 53, 48, 0xFFFF5555);
        rect(image, 50, 51, 53, 54, 0xFFFFD36A);
        rect(image, 3, 28, 7, 35, 0xFF161C22);
        rect(image, 56, 28, 60, 35, 0xFF161C22);
        rect(image, 1, 29, 4, 34, 0xFF384451);
        rect(image, 59, 29, 62, 34, 0xFF384451);
        for (int bx : new int[]{7, 53}) {
            for (int by : new int[]{7, 53}) {
                oval(image, bx - 2, by - 2, 4, 4, 0xFF101318);
                point(image, bx, by, 0xFFC8D0D8);
            }
        }
        line(image, 13, 13, 50, 13, 0x55FFFFFF);
        line(image, 13, 14, 38, 14, 0x33FFFFFF);
    }

    private void probeMonitorTerminalTop(BufferedImage image) {
        terminalTop64(image, 0xFF4F5964, 0xFF6EA8FF);
        rect(image, 19, 20, 44, 43, 0xFF07111A);
        for (int x = 22; x <= 40; x += 6) {
            rect(image, x, 23, x + 2, 40, 0xFF6EA8FF);
        }
        rect(image, 16, 29, 18, 34, 0xFF00D8FF);
        rect(image, 45, 29, 47, 34, 0xFFFFD36A);
    }

    private void probeMonitorTerminalBottom(BufferedImage image) {
        terminalBottom64(image, 0xFF303A45, 0xFF6EA8FF);
    }

    private void solidRocketFuel(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 5, 1, 11, 14, 0xFF1A1E24);
        rect(image, 6, 2, 10, 13, 0xFFE8E8E8);
        rect(image, 6, 2, 10, 4, 0xFFC43B2F);
        rect(image, 6, 11, 10, 13, 0xFFC43B2F);
        rect(image, 7, 5, 9, 10, 0xFF2B3138);
        point(image, 8, 6, 0xFFFFD36A);
        point(image, 9, 8, 0xFFFF8A4A);
        point(image, 7, 9, 0xFFFFD36A);
        rect(image, 4, 3, 5, 12, 0xFF4C5661);
        rect(image, 11, 3, 12, 12, 0xFF4C5661);
        rect(image, 6, 14, 10, 15, 0xFF2B3138);
        point(image, 7, 2, 0xFFFFFFFF);
    }

    private void rocketEntityTexture64(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 6, 6, 25, 57, 0xFFE7EDF2);
        rect(image, 26, 6, 35, 57, 0xFFBFC8D1);
        rect(image, 36, 6, 57, 57, 0xFF8E98A3);
        rect(image, 8, 8, 23, 12, 0xFFFFFFFF);
        rect(image, 8, 47, 23, 55, 0xFFC8342D);
        rect(image, 26, 10, 35, 20, 0xFF37C9FF);
        rect(image, 38, 8, 55, 14, 0xFFD43C32);
        rect(image, 38, 16, 55, 22, 0xFFFFFFFF);
        rect(image, 38, 24, 55, 30, 0xFFD43C32);
        for (int y = 16; y < 46; y += 6) {
            rect(image, 10, y, 21, y + 1, 0xFF8AA0B8);
        }
    }

    private void rocketItemTexture(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 7, 1, 9, 3, 0xFFC83A32);
        rect(image, 6, 4, 10, 10, 0xFFE8EEF4);
        rect(image, 7, 5, 9, 6, 0xFF35C8FF);
        rect(image, 6, 8, 10, 9, 0xFFC83A32);
        rect(image, 5, 10, 6, 13, 0xFFC83A32);
        rect(image, 10, 10, 11, 13, 0xFFC83A32);
        rect(image, 7, 11, 9, 13, 0xFF2B3138);
        rect(image, 7, 14, 9, 15, 0xFFFF8A4A);
        point(image, 8, 0, 0xFFFFFFFF);
        point(image, 6, 4, 0xFFFFFFFF);
    }

    private void rocketItemTexture32(BufferedImage image) {
        fill(image, 0x00000000);
        // Nose and fuselage.
        rect(image, 14, 2, 17, 4, 0xFFCB3D36);
        rect(image, 12, 5, 19, 19, 0xFF1A222B);
        rect(image, 13, 5, 18, 18, 0xFFE7EDF2);
        rect(image, 15, 6, 17, 17, 0xFFBFC8D1);
        rect(image, 14, 8, 18, 11, 0xFF1686B5);
        rect(image, 15, 8, 17, 9, 0xFF74D7FF);
        rect(image, 13, 15, 18, 18, 0xFFC83A32);
        line(image, 13, 6, 13, 17, 0xFFFFFFFF);
        line(image, 18, 7, 18, 17, 0xFF71808D);
        // Delta wings and boosters.
        rect(image, 8, 16, 12, 21, 0xFF9AA6B2);
        rect(image, 19, 16, 23, 21, 0xFF8B98A5);
        line(image, 7, 21, 13, 18, 0xFFE7EDF2);
        line(image, 24, 21, 18, 18, 0xFFBFC8D1);
        rect(image, 10, 19, 12, 24, 0xFF3A454F);
        rect(image, 19, 19, 21, 24, 0xFF3A454F);
        rect(image, 13, 19, 18, 24, 0xFF242C34);
        // Engines and contained flame.
        rect(image, 11, 24, 13, 26, 0xFF0A1016);
        rect(image, 18, 24, 20, 26, 0xFF0A1016);
        rect(image, 14, 24, 17, 27, 0xFF0A1016);
        rect(image, 12, 27, 12, 29, 0xFFFF8A4A);
        rect(image, 19, 27, 19, 29, 0xFFFF8A4A);
        rect(image, 15, 27, 16, 30, 0xFFFFD36A);
        point(image, 15, 28, 0xFFFFFFFF);
        point(image, 13, 5, 0xFFFFFFFF);
    }

    private void powerCoreItem32(BufferedImage image, PowerCoreType type, PowerLevel level) {
        fill(image, 0x00000000);
        int primary = withAlpha(type.colorA());
        int secondary = withAlpha(type.colorB());
        int rank = level.ordinal() + 1;
        int shell = rank >= 5 ? 0xFFB7C2CE : rank >= 3 ? 0xFF71808D : 0xFF49545F;
        int dark = 0xFF121920;
        int panel = 0xFF1B2631;

        switch (type.id()) {
            case "direct_current_motor" -> dcMotorCore(image, primary, secondary, shell, dark, rank);
            case "servo_motor" -> servoCore(image, primary, secondary, shell, dark, rank);
            case "pulse_driver" -> pulseDriverCore(image, primary, secondary, shell, panel, rank);
            case "vector_driver" -> vectorDriverCore(image, primary, secondary, shell, dark, rank);
            case "plasma_engine" -> plasmaEngineCore(image, primary, secondary, shell, dark, rank);
            case "warp_engine" -> warpEngineCore(image, primary, secondary, shell, dark, rank);
            case "quantum_pulse_core" -> quantumPulseCore(image, primary, secondary, shell, dark, rank);
            case "singularity_compression_core" -> singularityCore(image, primary, secondary, shell, dark, rank);
            default -> dcMotorCore(image, primary, secondary, shell, dark, rank);
        }

        // A common engineering grade rail: every tier keeps the same meaning in every core family.
        rect(image, 5, 27, 26, 29, 0xFF091016);
        for (int index = 0; index < rank; index++) {
            rect(image, 6 + index * 3, 27, 7 + index * 3, 28, primary);
            point(image, 6 + index * 3, 27, 0xFFFFFFFF);
        }
        point(image, 4, 4, 0xFFEAF2FF);
        point(image, 27, 26, 0xFF05080C);
    }

    private void dcMotorCore(BufferedImage image, int primary, int secondary, int shell, int dark, int rank) {
        rect(image, 5, 10, 22, 22, dark);
        oval(image, 5, 10, 13, 13, shell);
        oval(image, 7, 12, 9, 9, primary);
        oval(image, 10, 15, 3, 3, dark);
        rect(image, 17, 11, 22, 21, shell);
        rect(image, 22, 14, 27, 18, secondary);
        rect(image, 26, 15, 29, 17, dark);
        for (int y = 12; y <= 20; y += 3) rect(image, 18, y, 21, y + 1, secondary);
        rect(image, 8, 7, 14, 9, secondary);
        if (rank >= 4) rect(image, 4, 13, 6, 20, shell);
    }

    private void servoCore(BufferedImage image, int primary, int secondary, int shell, int dark, int rank) {
        rect(image, 7, 7, 23, 23, dark);
        rect(image, 8, 8, 22, 22, shell);
        rect(image, 10, 10, 20, 18, primary);
        oval(image, 12, 11, 7, 7, dark);
        oval(image, 14, 13, 3, 3, secondary);
        rect(image, 11, 20, 19, 22, secondary);
        rect(image, 5, 10, 7, 20, dark);
        rect(image, 23, 10, 25, 20, dark);
        for (int x = 11; x <= 19; x += 3) point(image, x, 21, 0xFFFFFFFF);
        if (rank >= 3) rect(image, 12, 4, 18, 7, shell);
        if (rank >= 5) rect(image, 3, 13, 5, 17, secondary);
    }

    private void pulseDriverCore(BufferedImage image, int primary, int secondary, int shell, int panel, int rank) {
        rect(image, 5, 7, 26, 24, 0xFF0A1016);
        rect(image, 6, 8, 25, 23, shell);
        rect(image, 8, 10, 23, 20, panel);
        for (int x = 9; x <= 21; x += 4) {
            rect(image, x, 11, x + 1, 18, primary);
            point(image, x, 10, secondary);
        }
        line(image, 8, 19, 23, 19, secondary);
        rect(image, 4, 12, 6, 20, 0xFF35424E);
        rect(image, 25, 12, 27, 20, 0xFF35424E);
        if (rank >= 4) {
            line(image, 9, 8, 15, 5, primary);
            line(image, 15, 5, 22, 8, secondary);
        }
    }

    private void vectorDriverCore(BufferedImage image, int primary, int secondary, int shell, int dark, int rank) {
        rect(image, 5, 20, 26, 24, dark);
        rect(image, 7, 19, 24, 22, shell);
        line(image, 9, 19, 16, 7, primary);
        line(image, 23, 19, 16, 7, secondary);
        line(image, 10, 20, 16, 10, shell);
        line(image, 22, 20, 16, 10, shell);
        oval(image, 12, 12, 9, 9, dark);
        oval(image, 14, 14, 5, 5, primary);
        rect(image, 14, 4, 18, 9, shell);
        point(image, 16, 13, 0xFFFFFFFF);
        if (rank >= 4) {
            line(image, 4, 11, 12, 17, secondary);
            line(image, 28, 11, 20, 17, primary);
        }
    }

    private void plasmaEngineCore(BufferedImage image, int primary, int secondary, int shell, int dark, int rank) {
        rect(image, 10, 6, 21, 18, dark);
        rect(image, 11, 7, 20, 16, shell);
        oval(image, 12, 8, 7, 6, primary);
        rect(image, 8, 16, 23, 21, dark);
        rect(image, 10, 16, 21, 20, secondary);
        rect(image, 12, 20, 19, 23, 0xFF091016);
        line(image, 14, 23, 16, 27, 0xFFFFD36A);
        line(image, 17, 23, 16, 29, 0xFFFFFFFF);
        line(image, 19, 23, 17, 27, primary);
        rect(image, 7, 9, 10, 14, shell);
        rect(image, 21, 9, 24, 14, shell);
        if (rank >= 5) {
            line(image, 6, 18, 10, 22, secondary);
            line(image, 25, 18, 21, 22, primary);
        }
    }

    private void warpEngineCore(BufferedImage image, int primary, int secondary, int shell, int dark, int rank) {
        oval(image, 5, 5, 22, 22, dark);
        oval(image, 6, 6, 20, 20, shell);
        oval(image, 8, 8, 16, 16, primary);
        oval(image, 11, 11, 10, 10, dark);
        oval(image, 13, 13, 6, 6, secondary);
        rect(image, 14, 14, 17, 17, 0xFFFFFFFF);
        rect(image, 4, 13, 7, 18, shell);
        rect(image, 25, 13, 28, 18, shell);
        if (rank >= 4) {
            line(image, 7, 6, 24, 24, secondary);
            line(image, 24, 6, 7, 24, primary);
        }
    }

    private void quantumPulseCore(BufferedImage image, int primary, int secondary, int shell, int dark, int rank) {
        rect(image, 7, 8, 25, 23, dark);
        rect(image, 8, 9, 24, 22, shell);
        line(image, 16, 8, 10, 20, primary);
        line(image, 16, 8, 22, 20, secondary);
        line(image, 10, 20, 22, 20, primary);
        rect(image, 14, 13, 18, 17, secondary);
        point(image, 16, 14, 0xFFFFFFFF);
        point(image, 15, 16, 0xFFFFFFFF);
        rect(image, 5, 12, 8, 18, shell);
        rect(image, 24, 12, 27, 18, shell);
        if (rank >= 4) {
            point(image, 8, 7, primary);
            point(image, 24, 7, secondary);
            point(image, 8, 23, secondary);
            point(image, 24, 23, primary);
        }
    }

    private void singularityCore(BufferedImage image, int primary, int secondary, int shell, int dark, int rank) {
        rect(image, 6, 6, 25, 25, 0xFF080A0E);
        rect(image, 8, 8, 23, 23, shell);
        rect(image, 10, 10, 21, 21, 0xFF21172B);
        oval(image, 11, 11, 10, 10, dark);
        oval(image, 14, 14, 4, 4, secondary);
        line(image, 8, 8, 23, 23, primary);
        line(image, 23, 8, 8, 23, secondary);
        rect(image, 4, 14, 8, 17, shell);
        rect(image, 23, 14, 27, 17, shell);
        if (rank >= 4) {
            line(image, 5, 6, 10, 10, primary);
            line(image, 27, 6, 22, 10, secondary);
            line(image, 5, 25, 10, 21, secondary);
            line(image, 27, 25, 22, 21, primary);
        }
    }

    private void roverEntityTexture64(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 4, 18, 59, 42, 0xFF515C67);
        rect(image, 8, 22, 55, 38, 0xFFBAC4CE);
        rect(image, 18, 12, 45, 24, 0xFF6B7681);
        rect(image, 21, 14, 42, 20, 0xFF35C8FF);
        rect(image, 5, 45, 21, 59, 0xFF101318);
        rect(image, 43, 45, 59, 59, 0xFF101318);
        rect(image, 9, 49, 17, 55, 0xFF9EA8B2);
        rect(image, 47, 49, 55, 55, 0xFF9EA8B2);
        rect(image, 23, 4, 41, 9, 0xFFDBB15C);
        rect(image, 31, 9, 33, 13, 0xFFB87333);
    }

    private void roverItemTexture(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 3, 7, 12, 11, 0xFF56616B);
        rect(image, 5, 5, 10, 7, 0xFF87919C);
        rect(image, 6, 5, 9, 6, 0xFF35C8FF);
        rect(image, 2, 11, 5, 14, 0xFF111318);
        rect(image, 10, 11, 13, 14, 0xFF111318);
        rect(image, 3, 12, 4, 13, 0xFFBFC8D1);
        rect(image, 11, 12, 12, 13, 0xFFBFC8D1);
        rect(image, 7, 2, 9, 3, 0xFFFFD36A);
        rect(image, 8, 4, 8, 5, 0xFFB87333);
    }

    private void planetaryProbe(BufferedImage image, int tier) {
        fill(image, 0x00000000);
        int accent = tierAccent(tier);
        int hull = tier >= 6 ? 0xFF343D52 : tier >= 3 ? 0xFF4D5968 : 0xFF5E6874;
        rect(image, 5, 4, 10, 11, 0xFF1A1F27);
        rect(image, 6, 5, 9, 10, hull);
        rect(image, 6, 6, 9, 7, accent);
        rect(image, 7, 8, 8, 9, 0xFFEAF2FF);
        rect(image, 3, 7, 5, 8, 0xFF2B3138);
        rect(image, 10, 7, 12, 8, 0xFF2B3138);
        line(image, 2, 4, 5, 7, 0xFFC8D0D8);
        line(image, 13, 4, 10, 7, 0xFFC8D0D8);
        rect(image, 1, 2, 4, 4, tier >= 4 ? accent : 0xFF1D4B6C);
        rect(image, 12, 2, 15, 4, tier >= 4 ? accent : 0xFF1D4B6C);
        rect(image, 6, 12, 9, 13, 0xFF15191F);
        line(image, 8, 1, 8, 4, 0xFFE8E8E8);
        point(image, 8, 0, tier >= 7 ? 0xFFFFF2A0 : 0xFFFFFFFF);
        for (int i = 0; i < tier; i++) {
            point(image, 4 + i, 15, accent);
        }
        if (tier >= 6) {
            line(image, 2, 13, 14, 1, 0x66FFD36A);
        }
    }

    private void relaySignalStation(BufferedImage image, int tier) {
        fill(image, 0x00000000);
        int accent = tierAccent(tier);
        rect(image, 5, 5, 10, 11, 0xFF2E3640);
        rect(image, 6, 6, 9, 10, tier >= 5 ? 0xFF6C7488 : 0xFF56616B);
        rect(image, 6, 7, 9, 8, accent);
        line(image, 2, 3, 6, 7, 0xFFC8D0D8);
        line(image, 13, 3, 9, 7, 0xFFC8D0D8);
        rect(image, 1, 2, 4, 4, tier >= 4 ? accent : 0xFF1C4A6A);
        rect(image, 12, 2, 15, 4, tier >= 4 ? accent : 0xFF1C4A6A);
        rect(image, 1, 5, 4, 6, tier >= 3 ? 0xFF57D36A : 0xFF365A4A);
        rect(image, 12, 5, 15, 6, tier >= 3 ? 0xFF57D36A : 0xFF365A4A);
        line(image, 8, 1, 8, 5, 0xFFE8E8E8);
        point(image, 8, 0, 0xFFFFFFFF);
        rect(image, 6, 12, 9, 14, 0xFF1A1E24);
        point(image, 7, 6, 0xFFFFFFFF);
        for (int i = 0; i < tier; i++) {
            point(image, 4 + i, 15, accent);
        }
        if (tier >= 7) {
            line(image, 1, 14, 14, 1, 0x66FFD36A);
            line(image, 1, 1, 14, 14, 0x6600D8FF);
        }
    }

    private void spaceSuitIcon(BufferedImage image, int tier, int part) {
        fill(image, 0x00000000);
        int accent = switch (Math.max(1, Math.min(9, tier))) {
            case 1 -> 0xFF7FD9FF;
            case 2 -> 0xFF57D36A;
            case 3 -> 0xFFFFD36A;
            case 4 -> 0xFFFF8A4A;
            case 5 -> 0xFFFF6B5F;
            case 6 -> 0xFFBFE7FF;
            case 7 -> 0xFFB58CFF;
            case 8 -> 0xFF7AB0FF;
            default -> 0xFFEAF2FF;
        };
        int shell = tier >= 5 ? 0xFFE8EEF4 : tier >= 3 ? 0xFFC8D0D8 : 0xFFAAB4C0;
        int shade = tier >= 5 ? 0xFF596575 : 0xFF3B4652;
        switch (part) {
            case 0 -> {
                rect(image, 5, 3, 11, 11, 0xFF1A1E24);
                rect(image, 6, 4, 10, 10, shell);
                rect(image, 6, 6, 10, 8, 0xFF07111B);
                rect(image, 7, 6, 9, 7, accent);
            }
            case 1 -> {
                rect(image, 4, 3, 12, 13, 0xFF1A1E24);
                rect(image, 5, 4, 11, 12, shell);
                rect(image, 6, 5, 10, 8, shade);
                rect(image, 7, 6, 9, 7, accent);
                rect(image, 3, 6, 5, 11, shell);
                rect(image, 11, 6, 13, 11, shell);
            }
            case 2 -> {
                rect(image, 5, 3, 11, 13, 0xFF1A1E24);
                rect(image, 6, 4, 10, 12, shell);
                rect(image, 6, 8, 7, 14, shade);
                rect(image, 9, 8, 10, 14, shade);
                rect(image, 7, 5, 9, 6, accent);
            }
            default -> {
                rect(image, 4, 8, 7, 14, 0xFF1A1E24);
                rect(image, 9, 8, 12, 14, 0xFF1A1E24);
                rect(image, 5, 8, 7, 13, shell);
                rect(image, 9, 8, 11, 13, shell);
                rect(image, 5, 12, 7, 14, accent);
                rect(image, 9, 12, 11, 14, accent);
            }
        }
        for (int i = 0; i < Math.min(9, tier); i++) {
            point(image, 3 + i, 1, accent);
        }
        point(image, 6, 4, 0xFFFFFFFF);
    }

    private int tierAccent(int tier) {
        return switch (Math.max(1, Math.min(7, tier))) {
            case 1 -> 0xFF00D8FF;
            case 2 -> 0xFF57D36A;
            case 3 -> 0xFFFFD36A;
            case 4 -> 0xFFFF8A4A;
            case 5 -> 0xFFFF5C7A;
            case 6 -> 0xFFB58CFF;
            default -> 0xFFEAF2FF;
        };
    }

    private void spaceInstrumentControl(BufferedImage image, boolean deploy) {
        fill(image, 0x00000000);
        int accent = deploy ? 0xFF57D36A : 0xFFFF5555;
        int accentDark = deploy ? 0xFF1D7A45 : 0xFF8A2020;
        rect(image, 3, 2, 12, 13, 0xFF1A1E24);
        rect(image, 4, 3, 11, 12, 0xFF56616B);
        rect(image, 5, 4, 10, 8, 0xFF07111B);
        point(image, 6, 5, 0xFFFFFFFF);
        point(image, 9, 5, 0xFF00D8FF);
        line(image, 6, 10, 9, 10, accent);
        line(image, 7, 9, 8, 11, accent);
        oval(image, 1, 1, 5, 5, 0xFFFFD36A);
        point(image, 3, 3, 0xFFFFFFFF);
        rect(image, 11, 9, 14, 12, accentDark);
        rect(image, 12, 10, 13, 11, accent);
        if (deploy) {
            line(image, 2, 14, 14, 2, 0x7757D36A);
            point(image, 14, 2, 0xFFFFFFFF);
        } else {
            line(image, 2, 2, 14, 14, 0x77FF5555);
            line(image, 2, 14, 14, 2, 0x77FF5555);
        }
    }

    private void relayLaunchTerminal(BufferedImage image) {
        fill(image, 0xFF141920);
        rect(image, 1, 1, 14, 14, 0xFF626D78);
        rect(image, 2, 2, 13, 13, 0xFF26313C);
        rect(image, 3, 3, 12, 8, 0xFF05080C);
        line(image, 4, 6, 11, 4, 0xFF00D8FF);
        line(image, 4, 7, 11, 5, 0x664FC3FF);
        rect(image, 4, 10, 11, 12, 0xFF46566A);
        rect(image, 5, 10, 6, 11, 0xFF57D36A);
        rect(image, 9, 10, 10, 11, 0xFF00D8FF);
        line(image, 8, 2, 8, 7, 0xFFE8E8E8);
        point(image, 8, 2, 0xFFFFFFFF);
        point(image, 12, 3, 0xFFFFD36A);
        point(image, 3, 13, 0xFF0A0D10);
    }

    private void miningRobotCollectionTerminal64(BufferedImage image) {
        fill(image, 0xFF070A0E);
        rect(image, 1, 1, 62, 62, 0xFF1B222B);
        rect(image, 4, 4, 59, 59, 0xFF66717C);
        rect(image, 7, 7, 56, 56, 0xFF252D36);
        rect(image, 10, 9, 53, 33, 0xFF07111B);
        rect(image, 12, 11, 51, 31, 0xFF0B1A27);
        for (int i = 0; i < 36; i++) {
            int x = 14 + (i * 17) % 35;
            int y = 13 + (i * 29) % 16;
            point(image, x, y, i % 4 == 0 ? 0xFFEAF2FF : 0xFF416A93);
        }
        oval(image, 16, 17, 9, 9, 0xFFD2D6DB);
        rect(image, 19, 23, 24, 27, 0xFF8C949C);
        oval(image, 40, 16, 8, 8, 0xFFD86B39);
        rect(image, 41, 22, 47, 25, 0xFF7A3320);
        line(image, 25, 23, 39, 20, 0xFFFFD36A);
        line(image, 25, 24, 39, 21, 0x77FFD36A);
        rect(image, 13, 36, 51, 55, 0xFF111820);
        rect(image, 15, 38, 49, 53, 0xFF0B1016);
        for (int row = 0; row < 4; row++) {
            int y = 40 + row * 3;
            rect(image, 17, y, 27 + row * 2, y + 1, 0xFF57D36A);
            rect(image, 34, y, 47, y + 1, row % 2 == 0 ? 0xFF00D8FF : 0xFFFFD36A);
        }
        rect(image, 7, 37, 11, 52, 0xFF394451);
        rect(image, 53, 37, 57, 52, 0xFF394451);
        rect(image, 3, 27, 7, 35, 0xFF111820);
        rect(image, 57, 27, 61, 35, 0xFF111820);
        rect(image, 29, 29, 35, 35, 0xFF1E2630);
        rect(image, 30, 30, 34, 34, 0xFFFFD36A);
        point(image, 32, 32, 0xFFFFFFFF);
        for (int bx : new int[]{8, 56}) {
            for (int by : new int[]{8, 56}) {
                oval(image, bx - 2, by - 2, 4, 4, 0xFF101318);
                point(image, bx, by, 0xFFC8D0D8);
            }
        }
        line(image, 13, 12, 50, 12, 0x55FFFFFF);
        line(image, 13, 13, 36, 13, 0x33FFFFFF);
    }

    private void starChartMarkerTerminal64(BufferedImage image) {
        fill(image, 0xFF070A0F);
        rect(image, 1, 1, 62, 62, 0xFF1B222B);
        rect(image, 4, 4, 59, 59, 0xFF5F6874);
        rect(image, 7, 7, 56, 56, 0xFF202832);
        rect(image, 10, 9, 53, 36, 0xFF05070C);
        rect(image, 12, 11, 51, 34, 0xFF081624);
        for (int i = 0; i < 46; i++) {
            int x = 14 + (i * 17) % 35;
            int y = 13 + (i * 23) % 19;
            point(image, x, y, i % 5 == 0 ? 0xFFEAF2FF : 0xFF355D88);
        }
        oval(image, 17, 17, 9, 9, 0xFF2F7DD1);
        oval(image, 36, 16, 11, 11, 0xFFD7D7D7);
        line(image, 25, 22, 36, 21, 0xFF00D8FF);
        line(image, 25, 23, 36, 22, 0x6600D8FF);
        rect(image, 22, 15, 25, 18, 0xFFFF5555);
        rect(image, 42, 14, 45, 17, 0xFFB56BFF);
        rect(image, 33, 27, 36, 30, 0xFF57D36A);
        rect(image, 11, 39, 52, 56, 0xFF111820);
        rect(image, 13, 41, 50, 54, 0xFF0B1016);
        for (int row = 0; row < 4; row++) {
            int y = 43 + row * 3;
            rect(image, 16, y, 29 + row * 2, y + 1, row % 2 == 0 ? 0xFFB56BFF : 0xFF00D8FF);
            rect(image, 35, y, 48, y + 1, row % 2 == 0 ? 0xFF57D36A : 0xFFFFD36A);
        }
        rect(image, 6, 27, 10, 38, 0xFF394451);
        rect(image, 54, 27, 58, 38, 0xFF394451);
        rect(image, 29, 35, 35, 38, 0xFFB56BFF);
        rect(image, 30, 36, 34, 37, 0xFFEAF2FF);
        for (int bx : new int[]{8, 56}) {
            for (int by : new int[]{8, 56}) {
                oval(image, bx - 2, by - 2, 4, 4, 0xFF101318);
                point(image, bx, by, 0xFFC8D0D8);
            }
        }
        line(image, 13, 12, 50, 12, 0x55FFFFFF);
        line(image, 13, 13, 38, 13, 0x33B56BFF);
    }

    private void spaceIndustryTerminal64(BufferedImage image, int accent, boolean deploy) {
        fill(image, 0xFF080B10);
        rect(image, 1, 1, 62, 62, 0xFF1B222B);
        rect(image, 4, 4, 59, 59, 0xFF66717C);
        rect(image, 7, 7, 56, 56, 0xFF222A33);
        rect(image, 10, 9, 53, 34, 0xFF05070C);
        rect(image, 12, 11, 51, 32, 0xFF071523);
        for (int i = 0; i < 42; i++) {
            int x = 14 + (i * 13) % 35;
            int y = 13 + (i * 19) % 17;
            point(image, x, y, i % 5 == 0 ? 0xFFFFFFFF : 0xFF446A93);
        }
        oval(image, 18, 17, 11, 11, accent);
        oval(image, 35, 15, 13, 13, 0xFFBFC7D0);
        line(image, 28, 22, 35, 21, 0xFFFFFFFF);
        rect(image, 13, 38, 51, 55, 0xFF111820);
        for (int row = 0; row < 4; row++) {
            int y = 41 + row * 3;
            rect(image, 16, y, 30 + row * 4, y + 1, accent);
            rect(image, 36, y, 48, y + 1, row % 2 == 0 ? 0xFF57D36A : 0xFF00D8FF);
        }
        if (deploy) {
            line(image, 15, 35, 49, 35, accent);
            rect(image, 47, 33, 52, 37, accent);
        } else {
            rect(image, 28, 35, 36, 37, accent);
            line(image, 16, 36, 27, 36, 0xFF8AA0B8);
            line(image, 37, 36, 49, 36, 0xFF8AA0B8);
        }
        line(image, 13, 12, 50, 12, 0x55FFFFFF);
    }

    private void assemblyClusterMonitorTerminal64(BufferedImage image) {
        fill(image, 0xFF070A0E);
        rect(image, 0, 0, 63, 63, 0xFF080B10);
        rect(image, 1, 1, 62, 62, 0xFF1B222B);
        rect(image, 4, 4, 59, 59, 0xFF66717C);
        rect(image, 7, 7, 56, 56, 0xFF222A33);
        rect(image, 10, 9, 53, 39, 0xFF05070C);
        rect(image, 12, 11, 51, 37, 0xFF071523);
        for (int i = 0; i < 44; i++) {
            int x = 14 + (i * 17) % 35;
            int y = 12 + (i * 23) % 23;
            point(image, x, y, i % 7 == 0 ? 0xFFEAF2FF : i % 3 == 0 ? 0xFF416A93 : 0xFF1D3A56);
        }

        oval(image, 15, 19, 16, 16, 0xFF2A343F);
        oval(image, 17, 18, 14, 14, 0xFFD7D7D7);
        line(image, 12, 27, 34, 25, 0xFF00D8FF);
        line(image, 12, 28, 34, 26, 0x6600D8FF);
        line(image, 30, 25, 46, 18, 0xFF8AA0B8);
        rect(image, 35, 15, 39, 24, 0xFF101820);
        rect(image, 42, 13, 46, 22, 0xFF101820);
        rect(image, 35, 29, 39, 37, 0xFF101820);
        rect(image, 42, 28, 46, 37, 0xFF101820);
        rect(image, 36, 16, 38, 23, 0xFF00D8FF);
        rect(image, 43, 14, 45, 21, 0xFFFFD36A);
        rect(image, 36, 30, 38, 36, 0xFF57D36A);
        rect(image, 43, 29, 45, 36, 0xFF7FD9FF);
        rect(image, 48, 11, 51, 36, 0xFF0D1118);
        rect(image, 49, 13, 50, 22, 0xFF00D8FF);
        rect(image, 49, 25, 50, 34, 0xFF57D36A);

        rect(image, 9, 42, 54, 58, 0xFF111820);
        rect(image, 11, 44, 52, 56, 0xFF0B1016);
        for (int row = 0; row < 4; row++) {
            int y = 46 + row * 3;
            rect(image, 13, y, 27 + row * 3, y + 1, 0xFF00D8FF);
            rect(image, 33, y, 48 - row, y + 1, row % 2 == 0 ? 0xFF57D36A : 0xFFFFD36A);
        }
        rect(image, 6, 26, 10, 39, 0xFF394451);
        rect(image, 54, 26, 58, 39, 0xFF394451);
        rect(image, 3, 29, 6, 36, 0xFF111820);
        rect(image, 58, 29, 61, 36, 0xFF111820);
        rect(image, 28, 39, 36, 41, 0xFF00D8FF);
        rect(image, 29, 40, 35, 40, 0xFFEAF2FF);
        for (int bx : new int[]{8, 56}) {
            for (int by : new int[]{8, 56}) {
                oval(image, bx - 2, by - 2, 4, 4, 0xFF101318);
                point(image, bx, by, 0xFFC8D0D8);
            }
        }
        line(image, 13, 12, 50, 12, 0x55FFFFFF);
        line(image, 13, 13, 38, 13, 0x3300D8FF);
    }

    private void miningRobotClusterItem64(BufferedImage image, MiningRobotKind kind, int tier) {
        fill(image, 0x00000000);
        int accent = switch (kind) {
            case SOLID -> 0xFFC8C8C8;
            case LIQUID -> 0xFF2F7DD1;
            case GAS -> 0xFF7FD9FF;
        };
        int dark = switch (kind) {
            case SOLID -> 0xFF343A42;
            case LIQUID -> 0xFF173B68;
            case GAS -> 0xFF225A6A;
        };
        roundedPanel64(image, 0xFF0A0F16, 0xFF27313C, dark, accent);
        rect(image, 10, 43, 54, 47, 0xFF111820);
        line(image, 11, 44, 53, 44, accent);
        for (int i = 0; i < 5; i++) {
            int x = 13 + i * 8;
            int y = 24 + (i % 2) * 7;
            robotNode64(image, x, y, accent, tier, i);
            if (i > 0) {
                line(image, x - 8, y - (i % 2 == 0 ? 7 : -7), x, y, 0xAAEAF2FF);
            }
        }
        for (int i = 0; i < tier; i++) {
            rect(image, 12 + i * 6, 52, 15 + i * 6, 56, 0xFFFFD36A);
        }
        rect(image, 44, 10, 54, 20, 0xFF05070C);
        rect(image, 46, 12, 52, 18, accent);
        point(image, 49, 14, 0xFFFFFFFF);
    }

    private void assemblyRobotClusterItem64(BufferedImage image, int tier) {
        fill(image, 0x00000000);
        int accent = tier >= 6 ? 0xFFFFD36A : tier >= 4 ? 0xFF57D36A : 0xFF00D8FF;
        roundedPanel64(image, 0xFF080D14, 0xFF263241, 0xFF101820, accent);
        rect(image, 8, 31, 56, 34, 0xFFEAF2FF);
        rect(image, 30, 10, 34, 54, 0xFFEAF2FF);
        rect(image, 25, 25, 39, 39, 0xFF05070C);
        rect(image, 28, 28, 36, 36, accent);
        for (int i = 0; i < 6; i++) {
            int x = 9 + i * 9;
            int y = i % 2 == 0 ? 17 : 44;
            rect(image, x, y, x + 7, y + 7, 0xFF111820);
            rect(image, x + 1, y + 1, x + 6, y + 6, i < tier ? accent : 0xFF6F7A88);
            line(image, x + 3, y + 7, 32, 32, 0x884EDBFF);
        }
        for (int i = 0; i < tier; i++) {
            point(image, 12 + i * 6, 55, 0xFFFFD36A);
            point(image, 12 + i * 6, 56, 0xFFFFD36A);
        }
        line(image, 12, 12, 52, 12, 0x55FFFFFF);
        line(image, 12, 13, 42, 13, 0x3300D8FF);
    }

    private void statusLamp64(BufferedImage image, int accent) {
        fill(image, 0x00000000);
        for (int i = 0; i < 12; i++) {
            int size = 58 - i * 3;
            int alpha = Math.max(12, 72 - i * 5);
            oval(image, 32 - size / 2, 32 - size / 2, size, size, (alpha << 24) | (accent & 0x00FFFFFF));
        }
        oval(image, 6, 6, 52, 52, 0xFF0B1016);
        oval(image, 10, 10, 44, 44, 0xFF27313C);
        oval(image, 15, 15, 34, 34, accent);
        oval(image, 20, 17, 17, 12, 0x88FFFFFF);
        rect(image, 24, 49, 40, 54, 0xFF0B1016);
        rect(image, 28, 53, 36, 58, 0xFF27313C);
        point(image, 31, 31, 0xFFFFFFFF);
        point(image, 32, 31, 0xFFFFFFFF);
    }

    private void spaceComputeAssemblyComponent64(BufferedImage image, SpaceComputeAssemblyComponent component) {
        fill(image, 0x00000000);
        int dark = component.colorA();
        int accent = component.colorB();
        roundedPanel64(image, 0xFF060A10, 0xFF26313B, dark, accent);
        rect(image, 12, 12, 52, 52, 0xFF080D14);
        rect(image, 14, 14, 50, 50, 0xFF111A24);
        line(image, 16, 18, 48, 18, accent);
        line(image, 16, 45, 48, 45, 0xAA000000 | (accent & 0x00FFFFFF));
        int hash = Math.abs(component.id().hashCode());
        for (int i = 0; i < 6; i++) {
            int x = 17 + i * 6;
            int h = 8 + (hash >> (i * 3) & 7);
            rect(image, x, 38 - h, x + 3, 38, (i & 1) == 0 ? accent : 0xFFEAF2FF);
            rect(image, x, 40, x + 3, 43, 0xFF2A343F);
        }
        if (component.id().contains("antenna") || component.id().contains("comm") || component.id().contains("signal")) {
            line(image, 32, 34, 32, 15, 0xFFEAF2FF);
            line(image, 32, 18, 21, 27, accent);
            line(image, 32, 18, 43, 27, accent);
            line(image, 24, 27, 40, 27, 0x77EAF2FF);
        } else if (component.id().contains("solar")) {
            rect(image, 17, 24, 29, 36, 0xFF07111B);
            rect(image, 35, 24, 47, 36, 0xFF07111B);
            for (int x = 18; x <= 46; x += 4) {
                line(image, x, 25, x, 35, accent);
            }
            line(image, 30, 30, 34, 30, 0xFFEAF2FF);
        } else if (component.id().contains("power") || component.id().contains("battery")) {
            rect(image, 20, 23, 44, 39, 0xFF1A242E);
            rect(image, 23, 26, 41, 36, accent);
            rect(image, 44, 28, 47, 34, 0xFFEAF2FF);
            point(image, 32, 30, 0xFFFFFFFF);
        } else if (component.id().contains("shield") || component.id().contains("layer")) {
            rect(image, 24, 18, 40, 22, accent);
            rect(image, 20, 23, 44, 29, 0xFFEAF2FF);
            rect(image, 23, 30, 41, 42, accent);
        } else if (component.id().contains("thruster") || component.id().contains("tank")) {
            rect(image, 25, 18, 39, 38, 0xFFEAF2FF);
            rect(image, 27, 20, 37, 35, dark);
            rect(image, 23, 39, 41, 44, accent);
            line(image, 28, 45, 24, 51, 0xFFFF8A4A);
            line(image, 36, 45, 40, 51, 0xFFFFD36A);
        } else {
            rect(image, 23, 21, 41, 39, 0xFFEAF2FF);
            rect(image, 26, 24, 38, 36, dark);
            rect(image, 29, 27, 35, 33, accent);
            point(image, 32, 29, 0xFFFFFFFF);
        }
        line(image, 12, 12, 52, 12, 0x55FFFFFF);
    }

    private void spaceComputeAssemblyPackage64(BufferedImage image, int tier) {
        fill(image, 0x00000000);
        int accent = tierAccent(tier);
        roundedPanel64(image, 0xFF05070C, 0xFF202B36, 0xFF0A1118, accent);
        rect(image, 12, 16, 52, 45, 0xFF111820);
        rect(image, 14, 18, 50, 43, 0xFF313C48);
        rect(image, 18, 22, 46, 39, 0xFF0B121A);
        rect(image, 21, 25, 43, 36, accent);
        rect(image, 24, 27, 40, 34, 0xFF07111B);
        line(image, 26, 29, 38, 29, 0xFFEAF2FF);
        line(image, 26, 32, 38, 32, 0xAAEAF2FF);
        rect(image, 10, 46, 54, 50, 0xFF05070C);
        rect(image, 12, 47, 52, 48, accent);
        for (int i = 0; i < tier; i++) {
            int x = 12 + i * 6;
            rect(image, x, 53, x + 3, 57, accent);
            point(image, x + 1, 54, 0xFFFFFFFF);
        }
        rect(image, 16, 12, 22, 15, 0xFFEAF2FF);
        rect(image, 42, 12, 48, 15, 0xFFEAF2FF);
        line(image, 18, 11, 14, 7, accent);
        line(image, 46, 11, 50, 7, accent);
        if (tier >= 6) {
            line(image, 8, 8, 56, 56, 0x55FFD36A);
            line(image, 8, 56, 56, 8, 0x5500D8FF);
        }
    }

    private void roundedPanel64(BufferedImage image, int border, int shell, int panel, int accent) {
        rect(image, 4, 5, 60, 59, border);
        rect(image, 6, 7, 58, 57, shell);
        rect(image, 9, 10, 55, 54, panel);
        line(image, 9, 10, 55, 10, accent);
        line(image, 9, 54, 55, 54, 0xAA000000 | (accent & 0x00FFFFFF));
        point(image, 8, 8, 0x99FFFFFF);
        point(image, 56, 56, 0x99000000);
    }

    private void robotNode64(BufferedImage image, int x, int y, int accent, int tier, int index) {
        int size = 7 + Math.min(3, tier / 2);
        rect(image, x - 1, y - 1, x + size + 1, y + size + 1, 0xFF05070C);
        rect(image, x, y, x + size, y + size, 0xFF56626F);
        rect(image, x + 2, y + 2, x + size - 1, y + size - 1, accent);
        point(image, x + size / 2, y + 2, 0xFFFFFFFF);
        if ((index + tier) % 2 == 0) {
            rect(image, x - 3, y + size / 2, x, y + size / 2 + 1, 0xFFEAF2FF);
            rect(image, x + size, y + size / 2, x + size + 3, y + size / 2 + 1, 0xFFEAF2FF);
        }
    }

    private void terminalTop64(BufferedImage image, int panelColor, int accentColor) {
        fill(image, 0xFF080C12);
        rect(image, 2, 2, 61, 61, 0xFF1B232D);
        rect(image, 5, 5, 58, 58, 0xFF667381);
        rect(image, 8, 8, 55, 55, panelColor);
        rect(image, 12, 12, 51, 51, 0xFF121B25);
        rect(image, 16, 16, 47, 47, 0xFF080E15);
        rect(image, 20, 20, 43, 43, 0xFF1A2732);
        rect(image, 24, 25, 39, 27, accentColor);
        rect(image, 24, 36, 39, 38, accentColor);
        line(image, 18, 31, 45, 31, 0xFF6D7E8F);
        line(image, 18, 32, 45, 32, 0xFF0A0E14);
        rect(image, 9, 25, 13, 38, 0xFF0B1118);
        rect(image, 50, 25, 54, 38, 0xFF0B1118);
        rect(image, 10, 27, 12, 29, accentColor);
        rect(image, 10, 34, 12, 36, accentColor);
        rect(image, 51, 27, 53, 29, accentColor);
        rect(image, 51, 34, 53, 36, accentColor);
        for (int x : new int[]{9, 55}) {
            for (int y : new int[]{9, 55}) {
                oval(image, x - 2, y - 2, 5, 5, 0xFF111820);
                point(image, x, y, 0xFFEAF2FF);
            }
        }
        line(image, 11, 11, 52, 11, 0x55FFFFFF);
        line(image, 11, 52, 52, 52, 0x66000000);
    }

    private void terminalBottom64(BufferedImage image, int panelColor, int accentColor) {
        fill(image, 0xFF06090D);
        rect(image, 2, 2, 61, 61, 0xFF111821);
        rect(image, 5, 5, 58, 58, 0xFF384552);
        rect(image, 9, 9, 54, 54, 0xFF1A222C);
        rect(image, 14, 14, 49, 49, panelColor);
        rect(image, 18, 18, 45, 45, 0xFF0A1016);
        rect(image, 23, 23, 40, 40, 0xFF17212B);
        rect(image, 27, 26, 36, 37, 0xFF060A0F);
        rect(image, 29, 28, 34, 35, accentColor);
        rect(image, 30, 29, 32, 34, 0xFFFFFFFF);
        for (int x : new int[]{8, 52}) {
            for (int y : new int[]{8, 52}) {
                rect(image, x - 4, y - 4, x + 4, y + 4, 0xFF0A0F15);
                rect(image, x - 2, y - 2, x + 2, y + 2, 0xFF556370);
                point(image, x - 1, y - 1, 0xFFEAF2FF);
            }
        }
        rect(image, 10, 45, 53, 49, 0xFF0B1118);
        rect(image, 16, 46, 28, 47, accentColor);
        rect(image, 35, 46, 47, 47, accentColor);
        line(image, 8, 8, 55, 8, 0x55FFFFFF);
        line(image, 8, 55, 55, 55, 0x99000000);
    }

    private void planetIcon(BufferedImage image, int shadow, int base, int highlight, int detail) {
        fill(image, 0x00000000);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(shadow, true));
        graphics.fillOval(4, 4, 56, 56);
        graphics.setColor(new Color(base, true));
        graphics.fillOval(7, 5, 53, 53);
        graphics.setColor(new Color(highlight, true));
        graphics.fillOval(14, 8, 34, 16);
        graphics.setColor(new Color(detail, true));
        graphics.fillOval(13, 29, 26, 8);
        graphics.fillOval(34, 20, 17, 6);
        graphics.fillOval(26, 42, 24, 7);
        graphics.setColor(new Color(0x55000000, true));
        graphics.fillOval(2, 5, 30, 55);
        graphics.setColor(new Color(0x55FFFFFF, true));
        graphics.drawOval(7, 5, 52, 52);
        graphics.dispose();
        for (int i = 0; i < 18; i++) {
            int x = 10 + (i * 11) % 44;
            int y = 11 + (i * 17) % 40;
            if ((x - 32) * (x - 32) + (y - 32) * (y - 32) < 760) {
                point(image, x, y, i % 3 == 0 ? highlight : detail);
            }
        }
    }

    private static int withAlpha(int rgb) {
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }

    private void gear(BufferedImage image, int cx, int cy, int color) {
        rect(image, cx - 1, cy - 4, cx + 1, cy + 4, color);
        rect(image, cx - 4, cy - 1, cx + 4, cy + 1, color);
        oval(image, cx - 3, cy - 3, 6, 6, color);
        oval(image, cx - 1, cy - 1, 2, 2, 0xFF15191D);
    }

    private void largeGear(BufferedImage image, int cx, int cy, int radius, int color, int shadow) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(shadow, true));
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2.0D * i / 8.0D;
            int x = cx + (int) Math.round(Math.cos(angle) * radius);
            int y = cy + (int) Math.round(Math.sin(angle) * radius);
            graphics.fillRect(x - 3, y - 3, 7, 7);
        }
        graphics.setColor(new Color(color, true));
        graphics.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        graphics.setColor(new Color(0xFF11161B, true));
        graphics.fillOval(cx - radius / 3, cy - radius / 3, Math.max(2, radius * 2 / 3), Math.max(2, radius * 2 / 3));
        graphics.dispose();
    }

    private void saveItem(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", painter);
    }

    private void saveItem64(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", 64, painter);
    }

    private void saveItem32(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", 32, painter);
    }

    private void saveBlock(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", painter);
    }

    private void saveBlock64(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", 64, painter);
    }

    private void saveGui(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/gui/" + name + ".png", painter);
    }

    private void saveGui64(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/gui/" + name + ".png", 64, painter);
    }

    private void saveEntity64(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/entity/" + name + ".png", 64, painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, TexturePainter painter) throws IOException {
        save(cachedOutput, relativePath, 16, painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, int size, TexturePainter painter) throws IOException {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.dispose();
        painter.paint(image);
        Path path = output.getOutputFolder().resolve("assets/ultratech/" + relativePath);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static void fill(BufferedImage image, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int w, int h, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillOval(x, y, w, h);
        graphics.dispose();
    }

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int argb) {
        image.setRGB(x, y, argb);
    }

    @FunctionalInterface
    private interface TexturePainter {
        void paint(BufferedImage image);
    }
}
