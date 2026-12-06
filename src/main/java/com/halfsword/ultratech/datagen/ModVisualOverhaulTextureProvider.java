package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.SealMaterial;
import com.halfsword.ultratech.content.SpaceIndustryTerminalKind;
import com.halfsword.ultratech.content.SpaceSuitTier;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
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
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the baseline visual-overhaul assets into the generated resource
 * pack. Authored textures in {@code src/main/resources} intentionally retain
 * priority so a reviewed texture-rework asset is never overwritten by a later
 * {@code runData} invocation.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class ModVisualOverhaulTextureProvider implements DataProvider {
    private static final Set<String> STAGE_MACHINE_IDS = Set.of(
            "low_pressure_boiler", "high_pressure_boiler", "steam_turbine", "stirling_engine",
            "piston_combustion_engine", "turbo_combustion_engine", "gas_turbine",
            "thermoelectric_generator", "dc_converter_station", "ac_substation_tower",
            "photovoltaic_matrix", "solar_thermal_collector", "fission_reactor",
            "breeder_reactor", "molten_salt_reactor", "deuterium_fusion_reactor",
            "helium_fusion_reactor", "proton_accelerator", "tokamak_ring", "laser_fusion_chamber",
            "muon_generator", "strange_matter_compressor", "degenerate_matter_generator",
            "antimatter_collector", "casimir_extractor", "singularity_generator",
            "void_energy_siphon", "cosmic_gate", "nihility_engine", "genesis_core"
    );

    private static final List<String> FIXED_SPACE_TERMINALS = List.of(
            "probe_launch_terminal", "probe_monitor_terminal", "probe_transceiver_terminal",
            "star_chart_marker_terminal", "relay_signal_station_launch_terminal",
            "mining_robot_collection_terminal", "spacecraft_navigation_console", "helium3_collector"
    );

    @SuppressWarnings("unused")
    private final PackOutput output;

    public ModVisualOverhaulTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                paintFoundationItems(cachedOutput);
                paintSpaceComponents(cachedOutput);
                paintStarshipAssets(cachedOutput);
                paintSealSeries(cachedOutput);
                paintSpaceSuits(cachedOutput);
                paintStageMachines(cachedOutput);
                paintSpaceTerminals(cachedOutput);
                paintSpiralAuxiliaries(cachedOutput);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to repaint UltraTech authored textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Authored Visual Overhaul";
    }

    private void paintFoundationItems(CachedOutput output) throws IOException {
        saveItem(output, "wooden_frame", this::woodenFrame);
        saveItem(output, "wooden_gear", this::woodenGear);
        saveItem(output, "rubber_tree_fruit", this::rubberFruit);
        saveItem(output, "stone_millstone", this::millstone);
        saveItem(output, "wooden_rotor", this::woodenRotor);
        saveItem(output, "wet_gear", this::wetGear);
        saveItem(output, "quantum_alloy_gear", this::quantumAlloyGear);
        saveItem(output, "quantum_gear_group", this::quantumGearGroup);
        saveItem(output, "oil_shale_chunk", this::oilShaleChunk);
        saveBlock(output, "oil_shale_ore", this::oilShaleOre);
    }

    private void paintSpaceComponents(CachedOutput output) throws IOException {
        saveItem(output, "solar_wing", image -> solarWing(image, 0xFF4C92D8, 0xFFD4B65E, 1));
        saveItem(output, "thermal_solar_wing", image -> solarWing(image, 0xFFE4903B, 0xFFF5D56A, 2));
        saveItem(output, "radiation_hardened_solar_wing", image -> solarWing(image, 0xFF67B6B9, 0xFFB5E5DC, 3));
        saveItem(output, "superconducting_solar_wing", image -> solarWing(image, 0xFF739CFF, 0xFFE5F3FF, 4));
        saveItem(output, "quantum_solar_wing", image -> solarWing(image, 0xFF7C58E7, 0xFFFFD36A, 5));
        saveItem(output, "void_solar_wing", image -> solarWing(image, 0xFF4D167D, 0xFFC56CFF, 6));
        saveItem(output, "propellant_tank", this::propellantTank);
        saveItem(output, "attitude_thruster", this::attitudeThruster);

        saveItem(output, "copper_cable_harness", image -> cableHarness(image, 0xFFC8793F, 1));
        saveItem(output, "silver_plated_cable_harness", image -> cableHarness(image, 0xFFE8EFF8, 2));
        saveItem(output, "radiation_hardened_cable_harness", image -> cableHarness(image, 0xFF63D4BE, 3));
        saveItem(output, "superconducting_cable_harness", image -> cableHarness(image, 0xFF72B8FF, 4));
        saveItem(output, "quantum_cable_harness", image -> cableHarness(image, 0xFFC068FF, 5));
        saveItem(output, "void_cable_harness", image -> cableHarness(image, 0xFF9B63E7, 6));
    }

    private void paintStarshipAssets(CachedOutput output) throws IOException {
        saveTexture(output, "textures/entity/spaceship/hull.png", 512, 512, this::starshipHull);
    }

    private void starshipHull(BufferedImage image) {
        fill(image, 0xFF111A23);
        for (int y = 0; y < 256; y += 16) {
            for (int x = 0; x < 256; x += 16) {
                int variation = ((x / 16) * 5 + (y / 16) * 3) % 4;
                int base = switch (variation) {
                    case 0 -> 0xFF526774;
                    case 1 -> 0xFF435866;
                    case 2 -> 0xFF364B59;
                    default -> 0xFF2C404E;
                };
                hullPlate(image, x, y, x + 15, y + 15, base, lighten(base, 36), darken(base, 32));
            }
        }

        hullPlate(image, 0, 0, 91, 19, 0xFF72838D, 0xFFC9D5D7, 0xFF344852);
        hullPlate(image, 0, 22, 79, 39, 0xFF4A5C68, 0xFF9CB0B8, 0xFF202E37);
        hullPlate(image, 0, 42, 79, 59, 0xFF3B4F5C, 0xFF829AA5, 0xFF192A35);
        hullPlate(image, 0, 62, 79, 79, 0xFF657985, 0xFFB5C8CE, 0xFF2D414C);
        hullPlate(image, 0, 82, 79, 99, 0xFF2E4657, 0xFF6994AA, 0xFF101E2A);

        rect(image, 96, 0, 159, 47, 0xFF0A2438);
        rect(image, 98, 2, 157, 45, 0xFF123A56);
        for (int x = 102; x < 156; x += 9) {
            line(image, x, 4, x, 43, 0xFF2E7194);
            line(image, x + 1, 4, x + 1, 43, 0xFF78E7FF);
        }
        for (int y = 7; y < 43; y += 9) {
            line(image, 99, y, 156, y, 0xFF235876);
        }
        line(image, 101, 5, 151, 5, 0xFFE8FBFF);
        line(image, 100, 43, 156, 43, 0xFF071520);

        hullPlate(image, 96, 50, 159, 91, 0xFF354A57, 0xFF91AAB3, 0xFF15242D);
        hullPlate(image, 96, 94, 159, 121, 0xFF253743, 0xFF748F9C, 0xFF101A21);
        hullPlate(image, 170, 0, 215, 101, 0xFF202E37, 0xFF8CA2A9, 0xFF0B1218);
        for (int y = 6; y < 97; y += 10) {
            rect(image, 174, y, 211, y + 2, 0xFF536D78);
            rect(image, 180, y + 3, 205, y + 4, 0xFF101820);
        }
        rect(image, 218, 0, 255, 23, 0xFF1C5F88);
        rect(image, 220, 2, 253, 8, 0xFFEAFBFF);
        rect(image, 218, 25, 255, 46, 0xFF0C2942);
        rect(image, 220, 27, 253, 32, 0xFF45DFFF);
        rect(image, 220, 35, 253, 44, 0xFF1B78A1);
        rect(image, 224, 0, 383, 127, 0xFF07567E);
        for (int y = 4; y < 124; y += 12) {
            line(image, 226, y, 381, y, 0xFF159BD2);
        }
        rect(image, 226, 42, 381, 84, 0xFF29C7F5);
        rect(image, 226, 54, 381, 72, 0xFFBDF7FF);
        line(image, 226, 63, 381, 63, 0xFFFFFFFF);

        hullPlate(image, 0, 124, 63, 155, 0xFF314753, 0xFF77909A, 0xFF14242C);
        hullPlate(image, 64, 124, 127, 155, 0xFF2B404C, 0xFF6B858F, 0xFF111E27);
        hullPlate(image, 128, 124, 191, 155, 0xFF354B57, 0xFF8098A2, 0xFF172731);
        hullPlate(image, 0, 168, 95, 211, 0xFF354752, 0xFF9EB1B6, 0xFF17232B);
        hullPlate(image, 96, 168, 159, 211, 0xFF26343E, 0xFF788F99, 0xFF101A20);
        hullPlate(image, 0, 220, 95, 251, 0xFF314550, 0xFF78929B, 0xFF14232B);
        hullPlate(image, 96, 220, 191, 251, 0xFF293E49, 0xFF6D8791, 0xFF101D25);

        rect(image, 220, 64, 255, 83, 0xFF162C3C);
        rect(image, 222, 66, 228, 81, 0xFF64D9F0);
        rect(image, 230, 67, 253, 71, 0xFFF2C85F);
        rect(image, 230, 75, 249, 79, 0xFF315260);
    }

    private void hullPlate(BufferedImage image, int left, int top, int right, int bottom,
                           int base, int highlight, int shadow) {
        rect(image, left, top, right, bottom, base);
        line(image, left + 1, top + 1, right - 1, top + 1, highlight);
        line(image, left + 1, bottom - 1, right - 1, bottom - 1, shadow);
        for (int x = left + 5; x < right; x += 8) {
            line(image, x, top + 2, x, bottom - 2, darken(base, 22));
            point(image, x + 1, top + 3, 0xFFEAF6F7);
        }
    }

    private void paintSealSeries(CachedOutput output) throws IOException {
        for (SealMaterial material : SealMaterial.MATERIALS) {
            for (PressureLevel pressure : PressureLevel.LEVELS) {
                saveItem(output, material.itemName(pressure),
                        image -> seal(image, material.colorA(), material.colorB(), pressure.color(), pressure.tier()));
            }
        }
        saveItem(output, "ceramic_seal_ring", image -> seal(image, 0xFFE9E8DE, 0xFFB8C8D8, 0xFF5AA8FF, 3));
        saveItem(output, "metal_seal_ring", image -> seal(image, 0xFF202025, 0xFF9A9388, 0xFFFFB342, 4));
        saveItem(output, "cryogenic_seal", image -> seal(image, 0xFF325477, 0xFFC8F2FF, 0xFF79D8FF, 5));
        saveItem(output, "cosmic_seal", image -> seal(image, 0xFF1D1733, 0xFFC991FF, 0xFFFFD36A, 6));
    }

    private void paintSpaceSuits(CachedOutput output) throws IOException {
        for (SpaceSuitTier tier : SpaceSuitTier.TIERS) {
            saveItem(output, tier.itemName("helmet"), image -> spaceSuit(image, tier, SuitPart.HELMET));
            saveItem(output, tier.itemName("chestplate"), image -> spaceSuit(image, tier, SuitPart.CHESTPLATE));
            saveItem(output, tier.itemName("leggings"), image -> spaceSuit(image, tier, SuitPart.LEGGINGS));
            saveItem(output, tier.itemName("boots"), image -> spaceSuit(image, tier, SuitPart.BOOTS));
        }
    }

    private void paintStageMachines(CachedOutput output) throws IOException {
        for (StageMachine machine : StageMachine.MACHINES) {
            if (!STAGE_MACHINE_IDS.contains(machine.id())) {
                continue;
            }
            saveBlock(output, machine.id(), image -> stageFace(image, machine, Face.FRONT));
            saveBlock(output, machine.id() + "_left", image -> stageFace(image, machine, Face.LEFT));
            saveBlock(output, machine.id() + "_right", image -> stageFace(image, machine, Face.RIGHT));
            saveBlock(output, machine.id() + "_back", image -> stageFace(image, machine, Face.BACK));
            saveBlock(output, machine.id() + "_top", image -> stageFace(image, machine, Face.TOP));
            saveBlock(output, machine.id() + "_bottom", image -> stageFace(image, machine, Face.BOTTOM));
        }
    }

    private void paintSpaceTerminals(CachedOutput output) throws IOException {
        for (SpaceIndustryTerminalKind kind : SpaceIndustryTerminalKind.values()) {
            paintTerminal(output, kind.id(), terminalAccent(kind.id()), kind.stationType().ordinal());
        }
        for (int index = 0; index < FIXED_SPACE_TERMINALS.size(); index++) {
            String id = FIXED_SPACE_TERMINALS.get(index);
            paintTerminal(output, id, terminalAccent(id), index + 3);
        }
    }

    private void paintSpiralAuxiliaries(CachedOutput output) throws IOException {
        for (SpiralAuxiliaryKind kind : SpiralAuxiliaryKind.values()) {
            int accent = switch (kind) {
                case MECHANICAL_ASSIST_MODULE -> 0xFFD8A744;
                case THERMAL_PREHEATER_MODULE -> 0xFFFF7052;
                case COMBUSTION_STABILIZER_MODULE -> 0xFFEF9B42;
                case GRID_REGULATOR_MODULE -> 0xFF5FB7FF;
                case CRYOGENIC_RECIRCULATION_MODULE -> 0xFF8BE8FF;
                case SINGULARITY_RETROFIT_MODULE -> 0xFFC17AFF;
            };
            saveBlock(output, kind.id(), image -> spiralAuxiliary(image, accent));
        }
    }

    private void spiralAuxiliary(BufferedImage image, int accent) {
        fill(image, 0xFF141C24);
        rect(image, 5, 5, 58, 58, 0xFF34424C);
        rect(image, 8, 8, 55, 55, 0xFF10171E);
        for (int x = 12; x <= 48; x += 12) {
            rect(image, x, 12, x + 5, 52, 0xFF263540);
            rect(image, x + 1, 14, x + 2, 50, accent);
        }
        oval(image, 20, 20, 24, 24, 0xFF05090D);
        oval(image, 24, 24, 16, 16, accent);
        oval(image, 29, 29, 6, 6, 0xFFF2FBFF);
        for (int x : new int[]{9, 51}) {
            for (int y : new int[]{9, 51}) {
                oval(image, x, y, 5, 5, 0xFF091016);
            }
        }
    }

    private void paintTerminal(CachedOutput output, String id, int accent, int variant) throws IOException {
        saveBlock(output, id, image -> terminalFace(image, accent, variant, Face.FRONT));
        saveBlock(output, id + "_left", image -> terminalFace(image, accent, variant, Face.LEFT));
        saveBlock(output, id + "_right", image -> terminalFace(image, accent, variant, Face.RIGHT));
        saveBlock(output, id + "_back", image -> terminalFace(image, accent, variant, Face.BACK));
        saveBlock(output, id + "_top", image -> terminalFace(image, accent, variant, Face.TOP));
        saveBlock(output, id + "_bottom", image -> terminalFace(image, accent, variant, Face.BOTTOM));
    }

    private void woodenFrame(BufferedImage image) {
        clear(image);
        shadow(image, 8, 10, 47, 45);
        plank(image, 9, 7, 47, 12, 0xFF8B552A, 0xFFCF9250);
        plank(image, 9, 51, 47, 56, 0xFF6C3D1E, 0xFFBD7C42);
        plank(image, 7, 11, 12, 52, 0xFF74421F, 0xFFC08042);
        plank(image, 51, 11, 56, 52, 0xFF653718, 0xFFB8733C);
        rect(image, 14, 14, 49, 49, 0x00000000);
        rect(image, 11, 11, 15, 15, 0xFF3E2818);
        rect(image, 48, 11, 52, 15, 0xFF3E2818);
        rect(image, 11, 48, 15, 52, 0xFF3E2818);
        rect(image, 48, 48, 52, 52, 0xFF3E2818);
        for (int i = 0; i < 4; i++) {
            oval(image, 12 + i % 2 * 37, 12 + i / 2 * 37, 3, 3, 0xFFE8C998);
        }
    }

    private void woodenGear(BufferedImage image) {
        clear(image);
        gearTeeth(image, 32, 32, 23, 7, 0xFF543017);
        gearTeeth(image, 32, 31, 20, 7, 0xFF9A5A2B);
        oval(image, 15, 14, 34, 34, 0xFFB97537);
        oval(image, 18, 17, 28, 28, 0xFF9A5A2B);
        for (int r = 0; r < 4; r++) {
            arcLine(image, 32, 31, 8 + r * 3, 0xFFCD8B4A, r * 3);
        }
        oval(image, 25, 24, 14, 14, 0xFF4A2A14);
        oval(image, 28, 27, 8, 8, 0xFF20242A);
        rect(image, 30, 28, 34, 34, 0xFFD4D9D8);
        point(image, 31, 29, 0xFFFFFFFF);
    }

    private void rubberFruit(BufferedImage image) {
        clear(image);
        line(image, 33, 7, 29, 19, 0xFF597433);
        line(image, 33, 8, 40, 13, 0xFF7DA144);
        oval(image, 26, 9, 15, 10, 0xFF668D38);
        oval(image, 14, 20, 22, 28, 0xFF617E29);
        oval(image, 28, 19, 22, 29, 0xFF779B34);
        oval(image, 21, 27, 23, 24, 0xFF88A842);
        oval(image, 17, 23, 16, 23, 0xFF506D25);
        oval(image, 31, 23, 15, 23, 0xFF607B2C);
        line(image, 25, 22, 32, 48, 0xFFB9CE74);
        line(image, 34, 21, 31, 49, 0xFF3F5720);
        oval(image, 25, 24, 7, 11, 0x66FFFFFF);
        point(image, 20, 30, 0xFFD2E58A);
        point(image, 38, 27, 0xFFD9EA8D);
    }

    private void millstone(BufferedImage image) {
        clear(image);
        oval(image, 7, 9, 50, 45, 0xFF3D4247);
        oval(image, 9, 7, 47, 45, 0xFF747C80);
        oval(image, 13, 11, 39, 37, 0xFF9AA0A1);
        oval(image, 18, 16, 29, 27, 0xFF7D8588);
        oval(image, 25, 23, 14, 14, 0xFF373C41);
        oval(image, 28, 26, 8, 8, 0xFF171A1D);
        for (int i = 0; i < 12; i++) {
            int x = 14 + (i * 13) % 34;
            int y = 14 + (i * 17) % 29;
            point(image, x, y, i % 3 == 0 ? 0xFFCBCFCB : 0xFF5C6568);
        }
        arcLine(image, 32, 30, 18, 0xFFCED5D5, 2);
        arcLine(image, 32, 30, 12, 0xFF545C60, 8);
        line(image, 12, 40, 27, 45, 0x66000000);
    }

    private void woodenRotor(BufferedImage image) {
        clear(image);
        for (int blade = 0; blade < 6; blade++) {
            double angle = Math.PI * 2D * blade / 6D;
            int x = 32 + (int) Math.round(Math.cos(angle) * 18);
            int y = 32 + (int) Math.round(Math.sin(angle) * 18);
            wideLine(image, 32, 32, x, y, 8, 0xFF5E351B);
            wideLine(image, 31, 31, x - (int) Math.round(Math.sin(angle) * 2), y + (int) Math.round(Math.cos(angle) * 2), 4, 0xFFB2743B);
            line(image, 33, 31, x, y, 0xFFE4B66A);
        }
        oval(image, 19, 19, 26, 26, 0xFF2C333A);
        oval(image, 22, 22, 20, 20, 0xFFB9C4C8);
        oval(image, 26, 26, 12, 12, 0xFF4D5861);
        rect(image, 30, 26, 34, 38, 0xFF68727A);
        line(image, 31, 27, 31, 37, 0xFFFFFFFF);
    }

    private void wetGear(BufferedImage image) {
        clear(image);
        gearTeeth(image, 32, 32, 23, 8, 0xFF263A48);
        gearTeeth(image, 32, 31, 20, 8, 0xFF527C8B);
        oval(image, 15, 14, 34, 34, 0xFF688E9D);
        oval(image, 18, 17, 28, 28, 0xFF3E6677);
        arcLine(image, 32, 31, 15, 0xFFA5E8F5, 3);
        arcLine(image, 32, 31, 10, 0xFF77BECF, 9);
        oval(image, 25, 24, 14, 14, 0xFF1A2A34);
        oval(image, 28, 27, 8, 8, 0xFF0A1319);
        for (int i = 0; i < 4; i++) {
            oval(image, 18 + i * 8, 10 + (i & 1) * 31, 4, 7, 0xAA9DEBFF);
        }
    }

    private void quantumAlloyGear(BufferedImage image) {
        clear(image);
        shadow(image, 8, 12, 48, 40);
        gearTeeth(image, 32, 32, 23, 10, 0xFF171428);
        gearTeeth(image, 32, 31, 20, 10, 0xFF5A2E92);
        oval(image, 15, 14, 34, 34, 0xFF43306C);
        oval(image, 18, 17, 28, 28, 0xFF251D3E);
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI * 2D * i / 10D;
            int x = 32 + (int) Math.round(Math.cos(angle) * 13);
            int y = 31 + (int) Math.round(Math.sin(angle) * 13);
            line(image, 32, 31, x, y, i % 2 == 0 ? 0xFF40E2FF : 0xFFC86DFF);
        }
        oval(image, 23, 22, 18, 18, 0xFF0B1320);
        oval(image, 27, 26, 10, 10, 0xFF171E36);
        rect(image, 30, 25, 34, 37, 0xFF6CF1FF);
        rect(image, 25, 30, 39, 34, 0xFFC56CFF);
        point(image, 31, 29, 0xFFFFFFFF);
        arcLine(image, 32, 31, 17, 0xFF8CF6FF, 4);
    }

    private void quantumGearGroup(BufferedImage image) {
        clear(image);
        shadow(image, 5, 18, 54, 35);
        gearTeeth(image, 23, 34, 15, 8, 0xFF281C48);
        oval(image, 10, 21, 27, 27, 0xFF55358C);
        oval(image, 15, 26, 17, 17, 0xFF15192B);
        gearTeeth(image, 42, 28, 16, 9, 0xFF1B2242);
        oval(image, 29, 15, 28, 28, 0xFF35648B);
        oval(image, 34, 20, 18, 18, 0xFF111727);
        oval(image, 39, 25, 8, 8, 0xFF78EFFF);
        for (int i = 0; i < 5; i++) {
            int y = 19 + i * 6;
            line(image, 24, y, 43, y - 4, i % 2 == 0 ? 0xFF74EDFF : 0xFFC56CFF);
        }
        rect(image, 16, 47, 48, 51, 0xFF101522);
        for (int x = 18; x <= 43; x += 6) {
            rect(image, x, 48, x + 3, 50, x % 12 == 0 ? 0xFF7AF3FF : 0xFFC56CFF);
        }
        point(image, 18, 24, 0xFFFFFFFF);
        point(image, 41, 19, 0xFFFFFFFF);
    }

    private void oilShaleChunk(BufferedImage image) {
        clear(image);
        shadow(image, 11, 36, 42, 14);
        int[] x = {12, 22, 43, 54, 49, 33, 17};
        int[] y = {24, 12, 16, 31, 47, 53, 44};
        polygon(image, x, y, 0xFF202225);
        int[] innerX = {16, 24, 42, 50, 45, 33, 20};
        int[] innerY = {25, 17, 20, 31, 43, 48, 40};
        polygon(image, innerX, innerY, 0xFF3B3D40);
        for (int layer = 0; layer < 5; layer++) {
            int layerY = 23 + layer * 5;
            line(image, 17 + layer % 2, layerY, 48 - layer % 3, layerY - 3,
                    layer % 2 == 0 ? 0xFF161719 : 0xFF6B6660);
        }
        line(image, 22, 18, 31, 47, 0xFF14100F);
        line(image, 41, 20, 36, 47, 0xFF120D0B);
        oval(image, 34, 27, 6, 8, 0xFF9A642C);
        oval(image, 36, 28, 3, 4, 0xFFFFC065);
        point(image, 24, 20, 0xFFA4A29B);
    }

    private void oilShaleOre(BufferedImage image) {
        fill(image, 0xFF34373A);
        for (int y = 2; y < 64; y += 7) {
            int shift = (y / 7 % 2) * 5;
            line(image, -5 + shift, y, 63, y - 9, 0xFF25272A);
            line(image, -2 + shift, y + 2, 63, y - 7, 0xFF55595A);
            line(image, 4 + shift, y + 4, 57, y - 4, 0xFF1A1B1D);
        }
        int[][] seams = {
                {8, 16, 23, 31}, {38, 7, 31, 26}, {48, 25, 38, 45},
                {15, 42, 29, 56}, {54, 46, 45, 62}
        };
        for (int[] seam : seams) {
            wideLine(image, seam[0], seam[1], seam[2], seam[3], 5, 0xFF151211);
            wideLine(image, seam[0] + 1, seam[1], seam[2] + 1, seam[3] - 1, 2, 0xFF5F3A1D);
        }
        for (int i = 0; i < 8; i++) {
            int x = 7 + (i * 17) % 50;
            int y = 11 + (i * 23) % 47;
            oval(image, x, y, 3 + i % 3, 3 + i % 2, i % 3 == 0 ? 0xFFC47A32 : 0xFF0E0F10);
            if (i % 3 == 0) {
                point(image, x + 1, y + 1, 0xFFFFCE72);
            }
        }
        line(image, 2, 2, 61, 2, 0xFF73787A);
        line(image, 2, 61, 61, 61, 0xFF17181A);
    }

    private void solarWing(BufferedImage image, int panel, int trim, int tier) {
        clear(image);
        shadow(image, 6, 25, 52, 19);
        rect(image, 5, 21, 27, 42, 0xFF111B26);
        rect(image, 37, 21, 59, 42, 0xFF111B26);
        rect(image, 7, 23, 25, 40, panel);
        rect(image, 39, 23, 57, 40, panel);
        for (int x : new int[]{10, 16, 22, 42, 48, 54}) {
            line(image, x, 24, x, 39, darken(panel, 58));
        }
        for (int y : new int[]{28, 34}) {
            line(image, 8, y, 24, y, lighten(panel, 45));
            line(image, 40, y, 56, y, lighten(panel, 45));
        }
        rect(image, 27, 27, 37, 36, 0xFF2B3948);
        rect(image, 29, 29, 35, 34, trim);
        rect(image, 30, 30, 34, 32, 0xFFFFFFFF);
        line(image, 6, 21, 26, 21, trim);
        line(image, 38, 21, 58, 21, trim);
        line(image, 6, 42, 26, 42, darken(trim, 50));
        line(image, 38, 42, 58, 42, darken(trim, 50));
        for (int i = 0; i < tier; i++) {
            point(image, 11 + i * 6, 47, trim);
        }
    }

    private void propellantTank(BufferedImage image) {
        clear(image);
        shadow(image, 18, 9, 29, 47);
        oval(image, 18, 8, 29, 11, 0xFF9CA9B3);
        rect(image, 18, 13, 46, 47, 0xFF52606B);
        rect(image, 21, 15, 43, 45, 0xFF73838D);
        rect(image, 25, 16, 30, 44, 0xFF37515A);
        line(image, 22, 16, 42, 16, 0xFFE6F2F5);
        rect(image, 18, 28, 46, 33, 0xFF252F36);
        for (int x = 20; x < 45; x += 8) {
            line(image, x, 32, x + 6, 29, 0xFFF0C944);
        }
        oval(image, 25, 23, 14, 14, 0xFF182128);
        oval(image, 27, 25, 10, 10, 0xFF57D36A);
        rect(image, 29, 3, 35, 12, 0xFFB9C4C8);
        rect(image, 27, 5, 37, 8, 0xFF6C7982);
        oval(image, 30, 5, 4, 4, 0xFFFFFFFF);
        oval(image, 18, 43, 29, 10, 0xFF414D55);
    }

    private void attitudeThruster(BufferedImage image) {
        clear(image);
        shadow(image, 11, 21, 42, 26);
        rect(image, 12, 24, 42, 40, 0xFF3F4C58);
        rect(image, 15, 26, 39, 38, 0xFF71808B);
        oval(image, 37, 19, 19, 26, 0xFF1E2A33);
        oval(image, 40, 22, 15, 20, 0xFF8798A2);
        oval(image, 43, 25, 11, 14, 0xFF202A33);
        oval(image, 46, 28, 7, 8, 0xFFFF8A3D);
        rect(image, 8, 28, 15, 36, 0xFF9DA8AE);
        rect(image, 5, 30, 10, 34, 0xFF424D56);
        line(image, 17, 27, 36, 27, 0xFFFFFFFF);
        line(image, 45, 32, 58, 32, 0x66FFCA78);
    }

    private void cableHarness(BufferedImage image, int accent, int tier) {
        clear(image);
        shadow(image, 8, 13, 48, 40);
        for (int wire = 0; wire < 4; wire++) {
            int color = switch (wire) {
                case 0 -> accent;
                case 1 -> lighten(accent, 38);
                case 2 -> darken(accent, 42);
                default -> 0xFFDAA64C;
            };
            int y = 19 + wire * 7;
            wideLine(image, 11, y, 51, y + ((wire & 1) == 0 ? 5 : -5), 4, 0xFF111820);
            wideLine(image, 12, y - 1, 50, y + ((wire & 1) == 0 ? 4 : -6), 2, color);
        }
        for (int x : new int[]{18, 32, 45}) {
            rect(image, x, 14, x + 3, 47, 0xFF252D35);
            line(image, x + 1, 15, x + 1, 46, 0xFFB5C2C9);
        }
        rect(image, 5, 19, 12, 39, 0xFF5C6872);
        rect(image, 52, 18, 59, 39, 0xFF5C6872);
        rect(image, 7, 22, 10, 36, accent);
        rect(image, 54, 21, 57, 36, accent);
        for (int i = 0; i < tier; i++) {
            point(image, 11 + i * 7, 52, accent);
        }
    }

    private void seal(BufferedImage image, int materialA, int materialB, int pressureColor, int pressureTier) {
        clear(image);
        oval(image, 8, 8, 48, 48, 0xFF10151B);
        oval(image, 10, 8, 44, 44, darken(materialA, 28));
        oval(image, 13, 11, 38, 38, materialA);
        oval(image, 18, 16, 28, 28, materialB);
        oval(image, 21, 19, 22, 22, darken(materialA, 62));
        oval(image, 24, 22, 16, 16, 0x00000000);
        arcLine(image, 32, 30, 17, pressureColor, 2);
        arcLine(image, 32, 30, 13, lighten(pressureColor, 40), 7);
        for (int i = 0; i < pressureTier; i++) {
            rect(image, 16 + i * 5, 48, 19 + i * 5, 51, pressureColor);
        }
        point(image, 21, 18, 0xFFFFFFFF);
        point(image, 23, 17, 0xAAFFFFFF);
    }

    private void spaceSuit(BufferedImage image, SpaceSuitTier tier, SuitPart part) {
        clear(image);
        int shell = suitShell(tier.level());
        int accent = suitAccent(tier.level());
        int secondary = tier.level() >= 7 ? 0xFFB8F4FF : 0xFFBAC7CE;
        switch (part) {
            case HELMET -> {
                shadow(image, 16, 10, 32, 39);
                oval(image, 16, 9, 32, 33, 0xFF101820);
                oval(image, 18, 11, 28, 29, shell);
                oval(image, 22, 14, 21, 15, 0xFF18364B);
                oval(image, 24, 15, 17, 11, accent);
                line(image, 25, 16, 39, 16, 0xAAFFFFFF);
                rect(image, 18, 29, 46, 38, secondary);
                rect(image, 22, 31, 42, 36, shell);
                rect(image, 28, 33, 36, 35, accent);
                rect(image, 14, 23, 19, 34, shell);
                rect(image, 45, 23, 50, 34, shell);
            }
            case CHESTPLATE -> {
                shadow(image, 14, 11, 36, 44);
                rect(image, 18, 12, 45, 48, 0xFF101820);
                rect(image, 20, 13, 43, 46, shell);
                rect(image, 23, 16, 40, 30, secondary);
                rect(image, 25, 18, 38, 28, 0xFF16232D);
                rect(image, 27, 20, 35, 25, accent);
                point(image, 29, 21, 0xFFFFFFFF);
                rect(image, 13, 18, 20, 42, shell);
                rect(image, 43, 18, 50, 42, shell);
                rect(image, 15, 23, 18, 36, accent);
                rect(image, 45, 23, 48, 36, accent);
                rect(image, 23, 33, 40, 44, darken(shell, 28));
                line(image, 24, 34, 39, 34, 0xFFFFFFFF);
                if (tier.level() >= 5) {
                    rect(image, 46, 29, 53, 43, secondary);
                    rect(image, 48, 31, 51, 40, accent);
                }
            }
            case LEGGINGS -> {
                shadow(image, 18, 10, 29, 46);
                rect(image, 20, 11, 43, 25, shell);
                rect(image, 23, 13, 40, 22, secondary);
                rect(image, 20, 23, 30, 52, shell);
                rect(image, 34, 23, 44, 52, shell);
                rect(image, 22, 29, 28, 40, accent);
                rect(image, 36, 29, 42, 40, accent);
                rect(image, 22, 43, 29, 52, darken(shell, 38));
                rect(image, 35, 43, 42, 52, darken(shell, 38));
                line(image, 24, 26, 24, 49, 0xAAFFFFFF);
                line(image, 38, 26, 38, 49, 0xAAFFFFFF);
            }
            case BOOTS -> {
                shadow(image, 10, 28, 44, 25);
                rect(image, 16, 20, 28, 43, shell);
                rect(image, 36, 20, 48, 43, shell);
                rect(image, 18, 23, 26, 35, accent);
                rect(image, 38, 23, 46, 35, accent);
                rect(image, 10, 40, 30, 51, darken(shell, 42));
                rect(image, 34, 40, 54, 51, darken(shell, 42));
                rect(image, 12, 43, 28, 47, secondary);
                rect(image, 36, 43, 52, 47, secondary);
                line(image, 11, 50, 29, 50, accent);
                line(image, 35, 50, 53, 50, accent);
            }
        }
        if (tier.level() >= 7) {
            line(image, 12, 10, 52, 52, 0x3378E7FF);
            line(image, 52, 10, 12, 52, 0x338A5CFF);
        }
    }

    private void stageFace(BufferedImage image, StageMachine machine, Face face) {
        int shell = opaque(machine.colorA());
        int accent = opaque(machine.colorB());
        machineChassis(image, shell, accent);
        if (machine.stage() >= 25) {
            endgameFace(image, machine, shell, accent, face);
            cornerBolts(image, 8, 8, 55, 55);
            return;
        }
        switch (face) {
            case FRONT -> stageFront(image, machine, shell, accent);
            case LEFT -> stageLeft(image, machine, shell, accent);
            case RIGHT -> stageRight(image, machine, shell, accent);
            case BACK -> stageBack(image, machine, shell, accent);
            case TOP -> stageTop(image, machine, shell, accent);
            case BOTTOM -> stageBottom(image, machine, shell, accent);
        }
        cornerBolts(image, 8, 8, 55, 55);
    }

    private void endgameFace(BufferedImage image, StageMachine machine, int shell, int accent, Face face) {
        switch (face) {
            case FRONT -> {
                rect(image, 11, 11, 52, 52, darken(shell, 44));
                rect(image, 14, 14, 49, 49, 0xFF08101A);
                endgameCore(image, machine, shell, accent, 32, 31, 15);
                rect(image, 15, 52, 48, 55, darken(shell, 80));
                line(image, 18, 53, 46, 53, accent);
            }
            case LEFT -> {
                // Field-service face: a recessed cryogenic/containment manifold with a live energy spine.
                rect(image, 10, 11, 35, 53, darken(shell, 54));
                rect(image, 13, 14, 32, 50, 0xFF080E17);
                for (int y = 17; y <= 46; y += 6) {
                    rect(image, 16, y, 29, y + 2, lighten(shell, 17));
                    point(image, 18, y, accent);
                }
                rect(image, 39, 11, 51, 53, darken(accent, 58));
                rect(image, 42, 14, 48, 50, accent);
                for (int y = 18; y <= 44; y += 9) {
                    oval(image, 39, y, 12, 12, 0xFF060B12);
                    oval(image, 42, y + 3, 6, 6, lighten(accent, 36));
                    point(image, 44, y + 4, 0xFFFFFFFF);
                }
                endgameGlyph(image, machine, 22, 32, accent);
                labelBars(image, 16, 15, accent, machine.stage());
            }
            case RIGHT -> {
                // Power-bus face: terminals at the top, then a diagonal superconducting field lattice.
                rect(image, 10, 12, 53, 25, 0xFF070D15);
                for (int x = 14; x <= 47; x += 8) {
                    oval(image, x, 15, 6, 6, accent);
                    point(image, x + 2, 16, 0xFFFFFFFF);
                }
                rect(image, 11, 31, 52, 52, darken(shell, 62));
                rect(image, 14, 34, 49, 49, 0xFF070D14);
                for (int x = 15; x <= 42; x += 7) {
                    line(image, x, 47, x + 12, 35, accent);
                    line(image, x + 1, 48, x + 13, 36, darken(accent, 58));
                }
                oval(image, 22, 38, 17, 8, darken(shell, 80));
                endgameGlyph(image, machine, 30, 42, lighten(accent, 38));
                rect(image, 7, 28, 10, 54, accent);
            }
            case BACK -> {
                // Rear heat/field exchanger with distinct input and output couplers.
                rect(image, 9, 10, 54, 39, darken(shell, 70));
                rect(image, 12, 13, 51, 36, 0xFF050A10);
                for (int y = 15; y <= 33; y += 4) {
                    rect(image, 15, y, 48, y + 1, lighten(shell, 18));
                    line(image, 15, y + 2, 48, y + 2, 0xFF010306);
                }
                for (int x = 17; x <= 46; x += 10) {
                    point(image, x, 17, accent);
                    point(image, x, 31, accent);
                }
                coupling(image, 15, 44, shell, accent, true);
                coupling(image, 38, 44, shell, accent, false);
                rect(image, 10, 55, 53, 57, darken(shell, 92));
                line(image, 15, 55, 34, 55, accent);
            }
            case TOP -> {
                // The top is the exposed containment field: nested halo rings plus a machine-specific glyph.
                rect(image, 10, 10, 53, 53, darken(shell, 48));
                rect(image, 13, 13, 50, 50, 0xFF07101A);
                for (int radius : new int[]{28, 20, 12}) {
                    oval(image, 32 - radius / 2, 32 - radius / 2, radius, radius,
                            radius == 20 ? accent : darken(shell, 65));
                }
                oval(image, 25, 25, 14, 14, 0xFF05080E);
                endgameGlyph(image, machine, 32, 32, lighten(accent, 44));
                for (int x : new int[]{15, 47}) {
                    for (int y : new int[]{15, 47}) {
                        oval(image, x - 2, y - 2, 5, 5, 0xFF080D12);
                        point(image, x, y, 0xFFFFFFFF);
                    }
                }
            }
            case BOTTOM -> {
                // Underside: shielded anchor plate and a compact field coupler.
                rect(image, 8, 8, 55, 55, 0xFF080D13);
                rect(image, 12, 12, 51, 51, darken(shell, 58));
                rect(image, 17, 17, 46, 46, 0xFF101923);
                octagon(image, 32, 32, 12, 0xFF05090F);
                octagon(image, 32, 32, 8, accent);
                endgameGlyph(image, machine, 32, 32, 0xFFFFFFFF);
                for (int x : new int[]{11, 47}) {
                    for (int y : new int[]{11, 47}) {
                        rect(image, x - 4, y - 4, x + 4, y + 4, 0xFF05090E);
                        rect(image, x - 2, y - 2, x + 2, y + 2, 0xFF52616D);
                    }
                }
                rect(image, 15, 45, 49, 48, 0xFF05090F);
                line(image, 18, 46, 29, 46, accent);
                line(image, 35, 46, 46, 46, accent);
            }
        }
    }

    private void endgameCore(BufferedImage image, StageMachine machine, int shell, int accent,
                             int centerX, int centerY, int radius) {
        switch (machine.id()) {
            case "muon_generator" -> {
                for (int r : new int[]{30, 22, 14}) {
                    oval(image, centerX - r / 2, centerY - r / 2, r, r, r == 22 ? accent : darken(shell, 62));
                }
                for (int x = centerX - 14; x <= centerX + 14; x += 7) {
                    line(image, x, centerY - 8, x + 5, centerY + 8, lighten(accent, 42));
                }
            }
            case "strange_matter_compressor" -> {
                octagon(image, centerX, centerY, radius, darken(shell, 65));
                for (int inset = 0; inset < 3; inset++) {
                    rect(image, centerX - 13 + inset * 4, centerY - 13 + inset * 4,
                            centerX + 13 - inset * 4, centerY + 13 - inset * 4,
                            inset == 1 ? accent : darken(accent, 62));
                }
            }
            case "degenerate_matter_generator" -> {
                for (int r : new int[]{30, 20, 10}) {
                    octagon(image, centerX, centerY, r / 2, r == 20 ? accent : lighten(shell, 26));
                }
                line(image, centerX - 15, centerY, centerX + 15, centerY, 0xFFFFFFFF);
                line(image, centerX, centerY - 15, centerX, centerY + 15, 0xFFFFFFFF);
            }
            case "antimatter_collector" -> {
                oval(image, centerX - 16, centerY - 16, 32, 32, darken(accent, 58));
                oval(image, centerX - 12, centerY - 12, 24, 24, accent);
                oval(image, centerX - 8, centerY - 8, 16, 16, 0xFF080A12);
                line(image, centerX - 14, centerY - 14, centerX + 14, centerY + 14, 0xFFFFFFFF);
                line(image, centerX + 14, centerY - 14, centerX - 14, centerY + 14, lighten(accent, 52));
            }
            case "casimir_extractor" -> {
                rect(image, centerX - 15, centerY - 12, centerX - 6, centerY + 12, lighten(shell, 32));
                rect(image, centerX + 6, centerY - 12, centerX + 15, centerY + 12, lighten(shell, 32));
                rect(image, centerX - 4, centerY - 11, centerX + 4, centerY + 11, accent);
                for (int y = centerY - 8; y <= centerY + 8; y += 4) {
                    line(image, centerX - 5, y, centerX + 5, y, 0xFFFFFFFF);
                }
            }
            case "singularity_generator" -> {
                for (int r : new int[]{32, 24, 16}) {
                    oval(image, centerX - r / 2, centerY - r / 2, r, r, r == 24 ? 0xFFFFFFFF : darken(shell, 64));
                }
                oval(image, centerX - 7, centerY - 7, 14, 14, 0xFF000000);
                point(image, centerX - 3, centerY - 3, 0xFFFFFFFF);
            }
            case "void_energy_siphon" -> {
                oval(image, centerX - 16, centerY - 16, 32, 32, 0xFF03060E);
                for (int offset = -12; offset <= 12; offset += 6) {
                    line(image, centerX - 15, centerY + offset, centerX + 14, centerY - offset, accent);
                }
                oval(image, centerX - 5, centerY - 5, 10, 10, lighten(accent, 42));
            }
            case "cosmic_gate" -> {
                octagon(image, centerX, centerY, 17, 0xFF1A2451);
                octagon(image, centerX, centerY, 12, accent);
                octagon(image, centerX, centerY, 8, 0xFF091020);
                for (int i = 0; i < 8; i++) {
                    double angle = Math.PI * 2D * i / 8D;
                    point(image, centerX + (int) (Math.cos(angle) * 15), centerY + (int) (Math.sin(angle) * 15), 0xFFFFFFFF);
                }
            }
            case "nihility_engine" -> {
                for (int r : new int[]{30, 20, 10}) {
                    oval(image, centerX - r / 2, centerY - r / 2, r, r, r == 20 ? 0xFFFFFFFF : 0xFF050509);
                }
                for (int i = 0; i < 6; i++) {
                    double angle = Math.PI * 2D * i / 6D;
                    line(image, centerX, centerY,
                            centerX + (int) (Math.cos(angle) * 14),
                            centerY + (int) (Math.sin(angle) * 14), darken(accent, 26));
                }
            }
            case "genesis_core" -> {
                octagon(image, centerX, centerY, 17, lighten(shell, 18));
                octagon(image, centerX, centerY, 12, accent);
                octagon(image, centerX, centerY, 7, 0xFFFFE9A8);
                line(image, centerX - 15, centerY - 15, centerX + 15, centerY + 15, 0xFF72F7FF);
                line(image, centerX + 15, centerY - 15, centerX - 15, centerY + 15, 0xFFFFD36A);
            }
            default -> {
                octagon(image, centerX, centerY, radius, shell);
                octagon(image, centerX, centerY, radius - 5, accent);
            }
        }
    }

    private void endgameGlyph(BufferedImage image, StageMachine machine, int x, int y, int color) {
        switch (machine.id()) {
            case "casimir_extractor" -> {
                line(image, x - 4, y - 5, x - 4, y + 5, color);
                line(image, x + 4, y - 5, x + 4, y + 5, color);
            }
            case "cosmic_gate" -> {
                point(image, x, y - 5, color);
                point(image, x - 5, y, color);
                point(image, x + 5, y, color);
                point(image, x, y + 5, color);
                point(image, x, y, 0xFFFFFFFF);
            }
            case "void_energy_siphon", "nihility_engine" -> {
                oval(image, x - 4, y - 4, 8, 8, 0xFF04060B);
                point(image, x, y, color);
            }
            default -> {
                line(image, x - 4, y, x + 4, y, color);
                line(image, x, y - 4, x, y + 4, color);
                point(image, x, y, 0xFFFFFFFF);
            }
        }
    }

    private void stageFront(BufferedImage image, StageMachine machine, int shell, int accent) {
        switch (machine.family()) {
            case "steam" -> {
                oval(image, 13, 15, 38, 35, darken(shell, 42));
                oval(image, 17, 18, 30, 29, shell);
                oval(image, 23, 23, 18, 18, 0xFF111820);
                if (machine.id().contains("boiler")) {
                    rect(image, 19, 41, 45, 48, darken(shell, 68));
                    rect(image, 28, 10, 36, 18, accent);
                    rect(image, 29, 8, 35, 12, 0xFFB9C6CC);
                    for (int x = 20; x < 45; x += 6) {
                        rect(image, x, 31, x + 2, 43, accent);
                    }
                } else if (machine.id().contains("turbine")) {
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI * 2D * i / 8D;
                        line(image, 32, 32, 32 + (int) (Math.cos(a) * 14), 32 + (int) (Math.sin(a) * 14), accent);
                    }
                } else {
                    rect(image, 13, 43, 51, 49, 0xFF202830);
                    for (int x = 16; x < 50; x += 7) {
                        rect(image, x, 45, x + 4, 47, accent);
                    }
                }
            }
            case "combustion" -> {
                rect(image, 12, 16, 52, 48, darken(shell, 32));
                for (int x = 16; x <= 42; x += 9) {
                    oval(image, x, 22, 8, 16, 0xFF111820);
                    oval(image, x + 2, 24, 4, 12, accent);
                }
                rect(image, 14, 40, 50, 46, 0xFF1A2027);
                line(image, 16, 19, 48, 19, 0xFFE4E9EC);
                if (machine.id().contains("gas_turbine") || machine.id().contains("turbo")) {
                    oval(image, 39, 13, 14, 14, 0xFF252D34);
                    oval(image, 42, 16, 8, 8, accent);
                }
            }
            case "electric" -> {
                rect(image, 12, 12, 52, 52, 0xFF111A24);
                rect(image, 15, 15, 49, 49, darken(shell, 32));
                for (int x = 18; x <= 42; x += 8) {
                    rect(image, x, 21, x + 4, 43, accent);
                    point(image, x + 1, 23, 0xFFFFFFFF);
                }
                line(image, 18, 19, 46, 19, 0xFFEAF2FF);
                line(image, 18, 45, 46, 45, 0xFF0A0E13);
            }
            case "nuclear" -> {
                rect(image, 13, 13, 51, 51, darken(shell, 48));
                octagon(image, 32, 32, 17, shell);
                octagon(image, 32, 32, 12, accent);
                oval(image, 26, 26, 12, 12, 0xFF111820);
                for (int i = 0; i < 3; i++) {
                    double a = Math.PI * 2D * i / 3D - Math.PI / 2D;
                    oval(image, 31 + (int) (Math.cos(a) * 9), 31 + (int) (Math.sin(a) * 9), 5, 5, accent);
                }
            }
            default -> {
                rect(image, 12, 12, 52, 52, darken(shell, 44));
                if (machine.id().contains("accelerator")) {
                    rect(image, 13, 27, 51, 37, 0xFF111820);
                    for (int x = 16; x < 50; x += 8) {
                        oval(image, x, 25, 8, 14, accent);
                    }
                } else if (machine.id().contains("tokamak")) {
                    oval(image, 14, 14, 36, 36, accent);
                    oval(image, 20, 20, 24, 24, 0xFF111820);
                    oval(image, 25, 25, 14, 14, shell);
                } else {
                    octagon(image, 32, 32, 18, shell);
                    octagon(image, 32, 32, 12, accent);
                    oval(image, 27, 27, 10, 10, 0xFFECFAFF);
                }
            }
        }
        rect(image, 14, 54, 50, 56, accent);
    }

    private void stageLeft(BufferedImage image, StageMachine machine, int shell, int accent) {
        rect(image, 11, 11, 36, 53, darken(shell, 54));
        rect(image, 14, 14, 33, 50, 0xFF101820);
        for (int y = 18; y < 48; y += 6) {
            rect(image, 17, y, 30, y + 2, lighten(shell, 15));
        }
        rect(image, 40, 12, 51, 52, darken(accent, 45));
        rect(image, 43, 15, 48, 49, accent);
        for (int y = 18; y < 48; y += 10) {
            oval(image, 40, y, 11, 11, 0xFF111820);
            oval(image, 43, y + 3, 5, 5, accent);
        }
        labelBars(image, 16, 15, accent, machine.stage());
    }

    private void stageRight(BufferedImage image, StageMachine machine, int shell, int accent) {
        rect(image, 10, 12, 53, 25, 0xFF101820);
        for (int x = 14; x < 49; x += 9) {
            oval(image, x, 15, 6, 6, accent);
            point(image, x + 2, 16, 0xFFFFFFFF);
        }
        rect(image, 11, 31, 52, 52, darken(shell, 60));
        rect(image, 14, 34, 49, 49, 0xFF0B1117);
        for (int x = 16; x < 47; x += 8) {
            line(image, x, 47, x + 10, 36, accent);
            line(image, x + 1, 47, x + 11, 37, darken(accent, 55));
        }
        rect(image, 7, 27, 10, 54, accent);
        labelBars(image, 16, 34, accent, machine.stage() + 4);
    }

    private void stageBack(BufferedImage image, StageMachine machine, int shell, int accent) {
        rect(image, 10, 11, 53, 40, darken(shell, 66));
        rect(image, 13, 14, 50, 37, 0xFF090E14);
        for (int y = 16; y < 36; y += 4) {
            rect(image, 16, y, 47, y + 1, lighten(shell, 12));
            line(image, 16, y + 2, 47, y + 2, 0xFF020305);
        }
        for (int x = 17; x < 47; x += 10) {
            line(image, x, 14, x, 37, darken(shell, 28));
        }
        coupling(image, 15, 44, shell, accent, true);
        coupling(image, 38, 44, shell, accent, false);
        rect(image, 11, 55, 52, 57, darken(shell, 94));
        rect(image, 15, 55, 34, 55, accent);
    }

    private void stageTop(BufferedImage image, StageMachine machine, int shell, int accent) {
        rect(image, 10, 10, 53, 53, darken(shell, 46));
        rect(image, 13, 13, 50, 50, shell);
        if (machine.family().equals("electric")) {
            for (int x = 17; x <= 43; x += 9) {
                rect(image, x, 17, x + 5, 45, 0xFF152638);
                line(image, x + 1, 18, x + 1, 44, accent);
            }
        } else if (machine.family().equals("nuclear") || machine.family().equals("fusion")) {
            for (int r = 0; r < 3; r++) {
                oval(image, 18 + r * 4, 18 + r * 4, 28 - r * 8, 28 - r * 8, r == 1 ? accent : darken(shell, 62));
            }
            rect(image, 29, 12, 35, 22, 0xFFC6D1D6);
        } else {
            oval(image, 19, 19, 26, 26, darken(shell, 62));
            oval(image, 23, 23, 18, 18, accent);
            rect(image, 29, 11, 35, 25, 0xFFC3CCD0);
        }
        for (int x : new int[]{15, 47}) {
            for (int y : new int[]{15, 47}) {
                oval(image, x - 2, y - 2, 5, 5, 0xFF111820);
                point(image, x, y, 0xFFE8F0F2);
            }
        }
    }

    private void stageBottom(BufferedImage image, StageMachine machine, int shell, int accent) {
        rect(image, 8, 8, 55, 55, 0xFF10151B);
        rect(image, 12, 12, 51, 51, darken(shell, 55));
        rect(image, 17, 17, 46, 46, 0xFF18222B);
        rect(image, 25, 25, 38, 38, 0xFF070B10);
        rect(image, 28, 27, 35, 36, accent);
        for (int x : new int[]{11, 47}) {
            for (int y : new int[]{11, 47}) {
                rect(image, x - 4, y - 4, x + 4, y + 4, 0xFF070B10);
                rect(image, x - 2, y - 2, x + 2, y + 2, 0xFF57636C);
            }
        }
        rect(image, 15, 44, 49, 48, 0xFF080D12);
        rect(image, 18, 45, 29, 46, accent);
        rect(image, 35, 45, 46, 46, accent);
    }

    private void terminalFace(BufferedImage image, int accent, int variant, Face face) {
        terminalChassis(image, accent);
        switch (face) {
            case FRONT -> {
                rect(image, 10, 10, 53, 41, 0xFF050A10);
                rect(image, 13, 13, 50, 38, 0xFF0B1A29);
                terminalDisplay(image, accent, variant);
                rect(image, 11, 45, 52, 55, 0xFF111A23);
                for (int x = 14; x <= 46; x += 8) {
                    rect(image, x, 48, x + 4, 52, (x / 8 + variant) % 2 == 0 ? accent : 0xFF8DA0AF);
                }
            }
            case LEFT -> {
                rect(image, 10, 12, 32, 52, 0xFF101A23);
                for (int y = 16; y < 48; y += 6) {
                    rect(image, 14, y, 29, y + 2, 0xFF566674);
                }
                rect(image, 38, 12, 50, 52, 0xFF0A1118);
                rect(image, 41, 15, 47, 49, accent);
                for (int y = 18; y < 48; y += 9) {
                    oval(image, 39, y, 10, 10, 0xFF121A21);
                    oval(image, 42, y + 3, 4, 4, 0xFFEAF2FF);
                }
            }
            case RIGHT -> {
                rect(image, 10, 13, 53, 25, 0xFF0A1119);
                for (int x = 14; x < 49; x += 8) {
                    oval(image, x, 16, 5, 5, accent);
                }
                rect(image, 12, 31, 51, 52, 0xFF101820);
                for (int x = 16; x < 47; x += 7) {
                    line(image, x, 47, x + 8, 36, accent);
                }
                rect(image, 8, 29, 10, 53, accent);
            }
            case BACK -> {
                rect(image, 11, 12, 52, 39, 0xFF090E14);
                for (int y = 15; y < 37; y += 4) {
                    rect(image, 15, y, 48, y + 1, 0xFF56636E);
                }
                coupling(image, 15, 44, 0xFF384653, accent, true);
                coupling(image, 38, 44, 0xFF384653, accent, false);
                rect(image, 10, 55, 53, 57, 0xFF0A0D12);
                rect(image, 15, 55, 35, 55, accent);
            }
            case TOP -> {
                rect(image, 11, 11, 52, 52, 0xFF202B35);
                rect(image, 14, 14, 49, 49, 0xFF0B121A);
                rect(image, 19, 19, 44, 44, 0xFF182531);
                rect(image, 23, 23, 40, 40, 0xFF0A1017);
                rect(image, 27, 24, 36, 28, accent);
                rect(image, 27, 35, 36, 39, accent);
                line(image, 19, 32, 44, 32, 0xFF71808B);
                rect(image, 16, 28, 20, 36, 0xFF101820);
                rect(image, 44, 28, 48, 36, 0xFF101820);
                point(image, 18, 30, 0xFFFFFFFF);
                point(image, 46, 34, 0xFFFFFFFF);
            }
            case BOTTOM -> {
                rect(image, 9, 9, 54, 54, 0xFF131B23);
                rect(image, 14, 14, 49, 49, 0xFF090F15);
                rect(image, 22, 22, 41, 41, 0xFF1E2A34);
                rect(image, 28, 26, 35, 37, accent);
                rect(image, 30, 28, 33, 34, 0xFFFFFFFF);
                for (int x : new int[]{14, 48}) {
                    for (int y : new int[]{14, 48}) {
                        rect(image, x - 3, y - 3, x + 3, y + 3, 0xFF596774);
                    }
                }
                rect(image, 14, 45, 49, 49, 0xFF080D12);
                rect(image, 17, 46, 29, 47, accent);
                rect(image, 35, 46, 47, 47, accent);
            }
        }
        cornerBolts(image, 8, 8, 55, 55);
    }

    private void terminalDisplay(BufferedImage image, int accent, int variant) {
        for (int i = 0; i < 25; i++) {
            int x = 16 + (i * 11 + variant * 3) % 32;
            int y = 16 + (i * 17 + variant * 5) % 15;
            point(image, x, y, i % 5 == 0 ? 0xFFFFFFFF : darken(accent, 28));
        }
        if ((variant & 1) == 0) {
            oval(image, 18, 18, 12, 12, accent);
            line(image, 29, 24, 43, 19, 0xFFEAF2FF);
            line(image, 29, 25, 43, 30, accent);
        } else {
            rect(image, 20, 19, 9, 15, accent);
            rect(image, 34, 16, 5, 18, 0xFF778A98);
            rect(image, 42, 21, 5, 13, accent);
        }
        line(image, 15, 37, 48, 37, 0xFF3E5365);
    }

    private int terminalAccent(String id) {
        if (id.contains("launch") || id.contains("orbit")) {
            return 0xFFFFC85A;
        }
        if (id.contains("relay") || id.contains("ground")) {
            return 0xFF61D889;
        }
        if (id.contains("marker")) {
            return 0xFFC57AFF;
        }
        if (id.contains("helium")) {
            return 0xFF8CE9FF;
        }
        if (id.contains("mining")) {
            return 0xFFFFB85B;
        }
        if (id.contains("converter")) {
            return 0xFFFF884D;
        }
        return 0xFF38D7FF;
    }

    private int suitShell(int tier) {
        return switch (tier) {
            case 1 -> 0xFF667985;
            case 2 -> 0xFF596C77;
            case 3 -> 0xFF485B62;
            case 4 -> 0xFF54657A;
            case 5 -> 0xFF6A674B;
            case 6 -> 0xFF8E6551;
            case 7 -> 0xFF51497C;
            case 8 -> 0xFF355B78;
            default -> 0xFF2D2744;
        };
    }

    private int suitAccent(int tier) {
        return switch (tier) {
            case 1 -> 0xFF58B9E8;
            case 2 -> 0xFF82D6FF;
            case 3 -> 0xFFB0E47A;
            case 4 -> 0xFF65C9FF;
            case 5 -> 0xFFDDC35A;
            case 6 -> 0xFFFF9B58;
            case 7 -> 0xFFC67AFF;
            case 8 -> 0xFF65F2FF;
            default -> 0xFFE3C3FF;
        };
    }

    private void machineChassis(BufferedImage image, int shell, int accent) {
        fill(image, 0xFF070A0E);
        rect(image, 2, 2, 61, 61, darken(shell, 96));
        rect(image, 4, 4, 59, 59, darken(shell, 44));
        rect(image, 7, 7, 56, 56, shell);
        line(image, 7, 7, 56, 7, lighten(shell, 42));
        line(image, 7, 56, 56, 56, darken(shell, 72));
        rect(image, 6, 28, 8, 35, darken(accent, 18));
        rect(image, 55, 28, 57, 35, accent);
    }

    private void terminalChassis(BufferedImage image, int accent) {
        fill(image, 0xFF060A0F);
        rect(image, 2, 2, 61, 61, 0xFF111A23);
        rect(image, 4, 4, 59, 59, 0xFF4D5C69);
        rect(image, 7, 7, 56, 56, 0xFF26323D);
        line(image, 7, 7, 56, 7, 0xFF9AABB6);
        line(image, 7, 56, 56, 56, 0xFF0B1016);
        rect(image, 7, 27, 9, 36, accent);
        rect(image, 55, 27, 57, 36, accent);
    }

    private void coupling(BufferedImage image, int x, int y, int shell, int accent, boolean input) {
        rect(image, x, y, x + 11, y + 11, darken(shell, 68));
        rect(image, x + 2, y + 2, x + 9, y + 9, lighten(shell, 18));
        oval(image, x + 3, y + 3, 6, 6, 0xFF070B10);
        oval(image, x + 5, y + 5, 2, 2, input ? accent : lighten(accent, 58));
    }

    private void labelBars(BufferedImage image, int x, int y, int accent, int seed) {
        int width = 5 + seed % 8;
        rect(image, x, y, x + width, y + 1, accent);
        rect(image, x, y + 4, x + width + 7, y + 5, darken(accent, 30));
        rect(image, x, y + 8, x + Math.max(2, width - 2), y + 9, 0xFFB8C4D0);
    }

    private void cornerBolts(BufferedImage image, int left, int top, int right, int bottom) {
        for (int x : new int[]{left, right}) {
            for (int y : new int[]{top, bottom}) {
                oval(image, x - 2, y - 2, 5, 5, 0xFF10151B);
                oval(image, x - 1, y - 1, 3, 3, 0xFFC8D2D7);
                point(image, x - 1, y - 1, 0xFFFFFFFF);
            }
        }
    }

    private void gearTeeth(BufferedImage image, int cx, int cy, int radius, int teeth, int color) {
        for (int i = 0; i < teeth; i++) {
            double angle = Math.PI * 2D * i / teeth;
            int x = cx + (int) Math.round(Math.cos(angle) * radius);
            int y = cy + (int) Math.round(Math.sin(angle) * radius);
            rect(image, x - 3, y - 3, x + 3, y + 3, color);
        }
    }

    private void octagon(BufferedImage image, int cx, int cy, int radius, int color) {
        int d = (int) Math.round(radius * 0.72D);
        int[] x = {cx - d, cx + d, cx + radius, cx + radius, cx + d, cx - d, cx - radius, cx - radius};
        int[] y = {cy - radius, cy - radius, cy - d, cy + d, cy + radius, cy + radius, cy + d, cy - d};
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillPolygon(x, y, x.length);
        graphics.dispose();
    }

    private void arcLine(BufferedImage image, int cx, int cy, int radius, int color, int offset) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.drawArc(cx - radius, cy - radius, radius * 2, radius * 2, 200 + offset * 8, 115);
        graphics.dispose();
    }

    private void plank(BufferedImage image, int x1, int y1, int x2, int y2, int base, int highlight) {
        rect(image, x1, y1, x2, y2, base);
        line(image, x1 + 1, y1 + 1, x2 - 1, y1 + 1, highlight);
        line(image, x1 + 2, y2 - 1, x2 - 1, y2 - 1, darken(base, 35));
        for (int i = 0; i < 4; i++) {
            int x = x1 + 3 + (i * 11) % Math.max(4, x2 - x1 - 3);
            int y = y1 + 2 + (i * 7) % Math.max(3, y2 - y1 - 2);
            line(image, x, y, Math.min(x2 - 2, x + 7), Math.min(y2 - 2, y + 1), darken(base, 23));
        }
    }

    private void shadow(BufferedImage image, int x, int y, int width, int height) {
        oval(image, x, y, width, height, 0x44000000);
    }

    private void wideLine(BufferedImage image, int x1, int y1, int x2, int y2, int width, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.setStroke(new java.awt.BasicStroke(width, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private void saveItem(CachedOutput cachedOutput, String id, Painter painter) throws IOException {
        save(cachedOutput, "textures/item/" + id + ".png", painter);
    }

    private void saveBlock(CachedOutput cachedOutput, String id, Painter painter) throws IOException {
        save(cachedOutput, "textures/block/" + id + ".png", painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, Painter painter) throws IOException {
        saveTexture(cachedOutput, relativePath, 64, 64, painter);
    }

    private void saveTexture(CachedOutput cachedOutput, String relativePath, int width, int height, Painter painter)
            throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.dispose();
        painter.paint(image);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        Path generatedPath = output.getOutputFolder().resolve("assets/ultratech")
                .resolve(relativePath);
        cachedOutput.writeIfNeeded(generatedPath, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static int opaque(int color) {
        return 0xFF000000 | (color & 0x00FFFFFF);
    }

    private static int lighten(int color, int amount) {
        return 0xFF000000
                | (Math.min(255, ((color >> 16) & 0xFF) + amount) << 16)
                | (Math.min(255, ((color >> 8) & 0xFF) + amount) << 8)
                | Math.min(255, (color & 0xFF) + amount);
    }

    private static int darken(int color, int amount) {
        return 0xFF000000
                | (Math.max(0, ((color >> 16) & 0xFF) - amount) << 16)
                | (Math.max(0, ((color >> 8) & 0xFF) - amount) << 8)
                | Math.max(0, (color & 0xFF) - amount);
    }

    private static void clear(BufferedImage image) {
        Graphics2D graphics = image.createGraphics();
        graphics.setBackground(new Color(0, true));
        graphics.clearRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();
    }

    private static void fill(BufferedImage image, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int width, int height, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillOval(x, y, width, height);
        graphics.dispose();
    }

    private static void polygon(BufferedImage image, int[] x, int[] y, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillPolygon(x, y, x.length);
        graphics.dispose();
    }

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int color) {
        if (x >= 0 && x < image.getWidth() && y >= 0 && y < image.getHeight()) {
            image.setRGB(x, y, color);
        }
    }

    private enum Face {
        FRONT, LEFT, RIGHT, BACK, TOP, BOTTOM
    }

    private enum SuitPart {
        HELMET, CHESTPLATE, LEGGINGS, BOOTS
    }

    @FunctionalInterface
    private interface Painter {
        void paint(BufferedImage image);
    }
}
