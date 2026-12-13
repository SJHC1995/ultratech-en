package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.content.StorageBoxTier;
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

public class ModStageFiveTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModStageFiveTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Texture: copper boiler shell, rolled cylindrical copper #B87333 with riveted seams and heat patina.
                saveItem(cachedOutput, "copper_boiler_shell", image -> {
                    fill(image, 0x00000000);
                    rect(image, 4, 2, 11, 13, 0xFF7A3F1D);
                    rect(image, 5, 1, 10, 14, 0xFFB87333);
                    rect(image, 6, 1, 8, 14, 0xFFD89455);
                    line(image, 10, 2, 10, 13, 0xFF5C2C15);
                    line(image, 5, 4, 10, 4, 0xFF6FB5A8);
                    line(image, 5, 11, 10, 11, 0xFF6FB5A8);
                    for (int y = 3; y <= 12; y += 3) {
                        point(image, 10, y, 0xFFFFD0A0);
                    }
                });
                // Texture: copper pipe, burnished copper tube #CD7F32 with dark bore and edge highlight.
                saveItem(cachedOutput, "copper_pipe", image -> pipeItem(image, 0xFFCD7F32, 0xFF7A3F1D, 0xFFFFC47A));
                // Texture: safety valve, brass pressure valve #FFD700 with redstone indicator lens.
                saveItem(cachedOutput, "safety_valve", image -> {
                    fill(image, 0x00000000);
                    rect(image, 6, 3, 9, 13, 0xFFB87333);
                    rect(image, 4, 6, 11, 9, 0xFFFFD700);
                    oval(image, 3, 2, 10, 5, 0xFFE0A92F);
                    oval(image, 6, 3, 4, 3, 0xFFFF3030);
                    line(image, 5, 2, 11, 2, 0xFFFFFF99);
                    point(image, 8, 4, 0xFFFFFFFF);
                });
                // Texture: steam piston, steel cylinder with copper sleeve and black connecting rod.
                saveItem(cachedOutput, "steam_piston", image -> {
                    fill(image, 0x00000000);
                    rect(image, 3, 5, 11, 11, 0xFF4B535A);
                    rect(image, 4, 4, 10, 10, 0xFFC0C0C0);
                    rect(image, 5, 5, 9, 9, 0xFFE5E5E5);
                    rect(image, 1, 7, 4, 8, 0xFF2B2B2B);
                    rect(image, 10, 7, 14, 8, 0xFF2B2B2B);
                    rect(image, 6, 11, 8, 14, 0xFFCD7F32);
                    point(image, 5, 5, 0xFFFFFFFF);
                });

                // Texture: low pressure boiler active, copper boiler body, glowing firebox, live steam and piston accent.
                saveBlock(cachedOutput, "low_pressure_boiler_active", image -> boiler(image, true, false));
                // Texture: low pressure boiler preheating, amber firebox and blue-gray steam gauge while pressure rises.
                saveBlock(cachedOutput, "low_pressure_boiler_preheating", image -> boiler(image, false, true));
                // Texture: L1 low pressure steam turbine, blue-gray shroud, bolted intake grille and axial rotor.
                steamTurbine(cachedOutput, "low_pressure_steam_turbine", 0xFF5F6B78, 0xFF7CCBFF, false);
                // Texture: SU power pipe body, thermal-style dark insulated conduit with hot copper seams.
                saveBlock(cachedOutput, "strain_energy_pipe_pipe", image -> {
                    fill(image, 0xFF23272C);
                    rect(image, 0, 3, 15, 12, 0xFF15191D);
                    rect(image, 0, 5, 15, 10, 0xFF3B3F46);
                    rect(image, 0, 6, 15, 8, 0xFF4B535A);
                    line(image, 0, 4, 15, 4, 0xFF9AA6B2);
                    line(image, 0, 10, 15, 10, 0xFF06080A);
                    line(image, 0, 6, 15, 6, 0xFFB87333);
                    line(image, 0, 9, 15, 9, 0xFF7A3F1D);
                    for (int x = 1; x < 16; x += 4) {
                        point(image, x, 5, 0xFFFFC47A);
                        point(image, x, 9, 0xFF2B1208);
                    }
                });
                // Texture: SU power pipe inner shaft, Create-like bronze rotating axle with diagonal highlights.
                saveBlock(cachedOutput, "strain_energy_pipe_shaft", image -> {
                    fill(image, 0xFF6A3D13);
                    rect(image, 0, 5, 15, 10, 0xFF8B5A1E);
                    rect(image, 0, 6, 15, 8, 0xFFC58A32);
                    line(image, 0, 5, 15, 5, 0xFFFFD36A);
                    line(image, 0, 10, 15, 10, 0xFF3A210B);
                    for (int x = -8; x < 16; x += 4) {
                        line(image, x, 10, x + 5, 5, 0xFF432A10);
                        line(image, x + 1, 10, x + 6, 5, 0xFFFFC47A);
                    }
                });
                // Texture: SU power pipe collar, bolted gunmetal compression ring with copper gasket.
                saveBlock(cachedOutput, "strain_energy_pipe_collar", image -> {
                    fill(image, 0xFF12161A);
                    rect(image, 0, 0, 15, 15, 0xFF343A42);
                    rect(image, 2, 2, 13, 13, 0xFF5E6872);
                    rect(image, 4, 4, 11, 11, 0xFF242A30);
                    rect(image, 5, 5, 10, 10, 0xFFB87333);
                    rect(image, 6, 6, 9, 9, 0xFF111820);
                    point(image, 2, 2, 0xFFDCE6F0);
                    point(image, 13, 2, 0xFFDCE6F0);
                    point(image, 2, 13, 0xFF080A0C);
                    point(image, 13, 13, 0xFF080A0C);
                    line(image, 4, 3, 11, 3, 0xFFAAB4C0);
                });
                // Texture: SU power pipe end, steel collar with bronze kinetic aperture and cyan flow core.
                saveBlock(cachedOutput, "strain_energy_pipe_end", image -> {
                    fill(image, 0x00000000);
                    oval(image, 1, 1, 14, 14, 0xFF23272C);
                    oval(image, 2, 2, 12, 12, 0xFF5E6872);
                    oval(image, 4, 4, 8, 8, 0xFFB87333);
                    oval(image, 5, 5, 6, 6, 0xFF5C3511);
                    oval(image, 6, 6, 4, 4, 0xFF111820);
                    line(image, 4, 3, 11, 3, 0xFFAAB4C0);
                    line(image, 4, 12, 11, 12, 0xFF06080A);
                    point(image, 7, 7, 0xFF46C1FF);
                    point(image, 8, 8, 0xFFFFFFFF);
                    point(image, 3, 3, 0xFFFFFFFF);
                    point(image, 12, 12, 0xFF050607);
                });
                // Texture: reinforced and resonant SU pipe tiers, upgraded collars and high-throughput shaft materials.
                strainPipeTextureSet(cachedOutput, "reinforced_strain_energy_pipe", 0xFF5D6670, 0xFFD8DEE6, 0xFFB8C4D0, 0xFFEAF2FF, 0xFF8A93A0, 0xFFFFA64A);
                strainPipeTextureSet(cachedOutput, "resonant_strain_energy_pipe", 0xFF202844, 0xFF78F7FF, 0xFF6D7BFF, 0xFFFFC8FF, 0xFF8D6CFF, 0xFF78F7FF);
                // Texture: tiered fluid storage tanks with a common pressure-vessel chassis and tier color bands.
                fluidTankTexture(cachedOutput, "basic_fluid_tank", 0xFF6B747D, 0xFF46A8FF);
                fluidTankTexture(cachedOutput, "advanced_fluid_tank", 0xFF8B6A2E, 0xFF42E878);
                fluidTankTexture(cachedOutput, "elite_fluid_tank", 0xFF7E4EB8, 0xFFB879FF);
                fluidTankTexture(cachedOutput, "ultimate_fluid_tank", 0xFFD8DEE6, 0xFFFFD34A);
                fluidTankTexture(cachedOutput, "singularity_fluid_tank", 0xFF202844, 0xFFFF78D8);
                fluidTankTexture(cachedOutput, "spacetime_fluid_tank", 0xFF284D70, 0xFF78F7FF);
                fluidTankTexture(cachedOutput, "cosmic_fluid_tank", 0xFF5A3A91, 0xFFFFC8FF);
                fluidTankTexture(cachedOutput, "nihility_fluid_tank", 0xFF161018, 0xFFB000FF);
                // Texture: EnderIO-style conduit bundle, compact dark service spine with four color-coded conduits,
                // bolted metal collars, glass highlights and distinct terminal ports.
                saveBlock(cachedOutput, "conduit_bundle_side", image -> {
                    fill(image, 0x00000000);
                    rect(image, 4, 4, 11, 11, 0xFF070A0F);
                    rect(image, 5, 5, 10, 10, 0xFF151C27);
                    rect(image, 6, 6, 9, 9, 0xFF263343);
                    line(image, 0, 4, 15, 4, 0xFF303A46);
                    line(image, 0, 11, 15, 11, 0xFF030507);
                    line(image, 4, 0, 4, 15, 0xFF303A46);
                    line(image, 11, 0, 11, 15, 0xFF030507);
                    line(image, 0, 6, 15, 6, 0xFFFFD34A);
                    line(image, 0, 8, 15, 8, 0xFF46A8FF);
                    line(image, 6, 0, 6, 15, 0xFFFF6A25);
                    line(image, 8, 0, 8, 15, 0xFF42E878);
                    line(image, 1, 5, 14, 5, 0x88FFFFFF);
                    line(image, 5, 1, 5, 14, 0x66FFFFFF);
                    rect(image, 3, 3, 5, 5, 0xFF5E6872);
                    rect(image, 10, 3, 12, 5, 0xFF5E6872);
                    rect(image, 3, 10, 5, 12, 0xFF2D3540);
                    rect(image, 10, 10, 12, 12, 0xFF2D3540);
                    point(image, 4, 4, 0xFFEAF2FF);
                    point(image, 11, 4, 0xFFB8C4D0);
                    point(image, 4, 11, 0xFF050607);
                    point(image, 11, 11, 0xFF050607);
                    point(image, 7, 7, 0xFFB8FFFF);
                    point(image, 8, 8, 0xFFFFFFFF);
                });
                saveBlock(cachedOutput, "conduit_bundle_end", image -> {
                    fill(image, 0x00000000);
                    oval(image, 1, 1, 14, 14, 0xFF05070B);
                    oval(image, 2, 2, 12, 12, 0xFF2B3440);
                    oval(image, 3, 3, 10, 10, 0xFF111923);
                    rect(image, 6, 1, 9, 14, 0xFF3E4955);
                    rect(image, 1, 6, 14, 9, 0xFF3E4955);
                    oval(image, 5, 5, 6, 6, 0xFF263343);
                    oval(image, 6, 6, 4, 4, 0xFF070A0F);
                    rect(image, 4, 4, 5, 5, 0xFFFFD34A);
                    rect(image, 10, 4, 11, 5, 0xFF46A8FF);
                    rect(image, 4, 10, 5, 11, 0xFFFF6A25);
                    rect(image, 10, 10, 11, 11, 0xFF42E878);
                    point(image, 2, 2, 0xFFEAF2FF);
                    point(image, 13, 2, 0xFFB8C4D0);
                    point(image, 2, 13, 0xFF050607);
                    point(image, 13, 13, 0xFF050607);
                    point(image, 7, 7, 0xFF78F7FF);
                    point(image, 8, 8, 0xFFFFFFFF);
                });
                // Neutral empty bundle clamp: no implied installed conduit or powered state.
                saveItem32(cachedOutput, "conduit_bundle", this::conduitBundleIcon32);
                // Texture: creative energy core, a 32px containment cage around a stabilized singularity.
                saveBlock32(cachedOutput, "creative_energy_core", this::creativeEnergyCore32);
                for (ConduitTier tier : ConduitTier.TIERS) {
                    for (ConduitKind kind : ConduitKind.values()) {
                        if (kind.isAvailableFor(tier)) {
                            conduitItemTexture(cachedOutput, kind.itemName(tier), tier.color(), kind);
                        }
                    }
                }
                for (StorageBoxTier tier : StorageBoxTier.TIERS) {
                    storageBoxTexture(cachedOutput, tier.blockName(), tier.color());
                }
                creativeFluidTankTexture(cachedOutput, "creative_infinite_water_tank", 0xFF2E5C96, 0xFF2E9BFF);
                creativeFluidTankTexture(cachedOutput, "creative_infinite_lava_tank", 0xFF7A2C10, 0xFFFF6A00);
                for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
                    creativeFluidTankTexture(cachedOutput, "creative_infinite_" + fluid.id() + "_tank", 0xFF6D35A8, colorFromString(fluid.id()));
                }
                // Texture: boiler GUI icon strip, water droplet, flame, thermometer and pressure lamp.
                saveGui(cachedOutput, "boiler_status_icons", image -> {
                    fill(image, 0x00000000);
                    oval(image, 1, 5, 4, 6, 0xFF46A8FF);
                    point(image, 3, 3, 0xFF90D8FF);
                    rect(image, 6, 5, 8, 11, 0xFFFF6A25);
                    point(image, 7, 4, 0xFFFFD34A);
                    rect(image, 10, 3, 11, 12, 0xFFC0C0C0);
                    rect(image, 10, 8, 11, 12, 0xFFFF3535);
                    oval(image, 13, 5, 3, 3, 0xFF42E878);
                });
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate stage five textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Stage Five Textures";
    }

    private void creativeEnergyCore32(BufferedImage image) {
        fill(image, 0xFF06090E);
        rect(image, 1, 1, 30, 30, 0xFF111923);
        rect(image, 3, 3, 28, 28, 0xFF263241);
        rect(image, 5, 5, 26, 26, 0xFF0B111A);

        // Four armored containment arms.
        rect(image, 13, 3, 18, 10, 0xFF657384);
        rect(image, 13, 22, 18, 28, 0xFF4C5968);
        rect(image, 3, 13, 10, 18, 0xFF657384);
        rect(image, 22, 13, 28, 18, 0xFF4C5968);
        rect(image, 14, 4, 17, 9, 0xFFAFBED0);
        rect(image, 4, 14, 9, 17, 0xFFAFBED0);

        // Diagonal magnetic struts frame the reactor core.
        line(image, 6, 6, 13, 13, 0xFF873CBE);
        line(image, 25, 6, 18, 13, 0xFF78D7FF);
        line(image, 6, 25, 13, 18, 0xFF78D7FF);
        line(image, 25, 25, 18, 18, 0xFF873CBE);
        line(image, 8, 7, 13, 12, 0xFFCF8CFF);
        line(image, 23, 7, 18, 12, 0xFFE1FBFF);

        oval(image, 9, 9, 14, 14, 0xFF39204E);
        oval(image, 11, 11, 10, 10, 0xFF120C1F);
        oval(image, 13, 13, 6, 6, 0xFF7E44E8);
        oval(image, 14, 14, 4, 4, 0xFF61DFFF);
        point(image, 15, 14, 0xFFFFFFFF);
        point(image, 16, 15, 0xFFFFFFFF);

        // Service lights make the creative source read as an engineered power device, not a flat rune.
        rect(image, 7, 27, 11, 28, 0xFF5E19A7);
        rect(image, 13, 27, 18, 28, 0xFF38D8FF);
        rect(image, 20, 27, 24, 28, 0xFFB95CFF);
        point(image, 4, 4, 0xFFFFFFFF);
        point(image, 27, 4, 0xFFB8ECFF);
        point(image, 4, 27, 0xFF1A2130);
        point(image, 27, 27, 0xFF030507);
    }

    private void boiler(BufferedImage image, boolean active, boolean preheating) {
        fill(image, 0xFF16110E);
        rect(image, 1, 2, 14, 14, 0xFF2A1F18);
        rect(image, 3, 2, 12, 11, 0xFF7A3F1D);
        rect(image, 4, 1, 11, 12, 0xFFB87333);
        rect(image, 5, 2, 8, 11, 0xFFD89455);
        rect(image, 2, 10, 13, 14, 0xFF3B3F46);
        rect(image, 5, 11, 10, 14, active ? 0xFFFF6A25 : preheating ? 0xFFFFB347 : 0xFF3A2620);
        rect(image, 12, 0, 14, 4, 0xFF4B535A);
        point(image, 13, 0, active ? 0xDDFFFFFF : 0x6688BBDD);
        oval(image, 2, 3, 5, 5, 0xFF242A30);
        oval(image, 3, 4, 3, 3, active ? 0xFF42E878 : preheating ? 0xFFFFD34A : 0xFF6A7480);
        line(image, 10, 3, 10, 10, 0xFF5C2C15);
        line(image, 1, 14, 14, 14, 0xFFAAB4C0);
        if (active) {
            point(image, 3, 1, 0x88FFFFFF);
            point(image, 13, 5, 0x88FFFFFF);
        }
    }

    private void pipeItem(BufferedImage image, int body, int shadow, int highlight) {
        fill(image, 0x00000000);
        rect(image, 2, 6, 13, 9, shadow);
        rect(image, 2, 5, 13, 8, body);
        rect(image, 3, 5, 12, 5, highlight);
        oval(image, 1, 4, 5, 6, shadow);
        oval(image, 2, 5, 3, 4, 0xFF1C1510);
        oval(image, 10, 4, 5, 6, shadow);
        oval(image, 11, 5, 3, 4, 0xFF1C1510);
    }

    private void steamTurbine(CachedOutput cachedOutput, String id, int casing, int accent, boolean highPressure) throws IOException {
        saveBlock(cachedOutput, id, image -> turbineSide(image, casing, accent, highPressure));
        saveBlock(cachedOutput, id + "_active", image -> turbineSide(image, casing, accent, highPressure));
        saveBlock(cachedOutput, id + "_top", image -> {
            fill(image, darken(casing, 64));
            rect(image, 1, 1, 14, 14, darken(casing, 28));
            rect(image, 3, 3, 12, 12, casing);
            oval(image, 3, 3, 10, 10, 0xFF151A20);
            oval(image, 5, 5, 6, 6, accent);
            rect(image, 7, 2, 8, 13, darken(accent, 48));
            rect(image, 2, 7, 13, 8, darken(accent, 48));
            line(image, 4, 4, 11, 11, 0xAAFFFFFF);
            line(image, 11, 4, 4, 11, 0xAA050607);
            point(image, 2, 2, 0xFFFFFFFF);
            point(image, 13, 13, 0xFF050607);
        });
        saveBlock(cachedOutput, id + "_bottom", image -> {
            fill(image, darken(casing, 88));
            rect(image, 0, 0, 15, 15, darken(casing, 58));
            rect(image, 2, 2, 13, 13, darken(casing, 24));
            rect(image, 4, 4, 11, 11, 0xFF101418);
            line(image, 3, 3, 12, 3, lighten(casing, 36));
            line(image, 3, 12, 12, 12, 0xFF050607);
        });
    }

    private void turbineSide(BufferedImage image, int casing, int accent, boolean highPressure) {
        fill(image, 0xFF101418);
        rect(image, 1, 1, 14, 14, darken(casing, 46));
        rect(image, 2, 2, 13, 13, casing);
        rect(image, 3, 3, 12, 12, darken(casing, 22));
        rect(image, 4, 4, 11, 11, 0xFF151A20);
        oval(image, 3, 3, 10, 10, darken(accent, 72));
        oval(image, 5, 5, 6, 6, 0xFF101418);
        rect(image, 0, 5, 3, 10, highPressure ? 0xFFA9B1BA : 0xFFB87333);
        rect(image, 12, 6, 15, 9, 0xFF2A3038);
        line(image, 1, 2, 14, 2, lighten(casing, 58));
        line(image, 1, 14, 14, 14, 0xFF050607);
        for (int x = 4; x <= 11; x += 3) {
            line(image, x, 4, x, 11, 0x665E6872);
        }
        point(image, 2, 2, 0xFFFFFFFF);
        point(image, 13, 13, 0xFF050607);
    }

    private void strainPipeTextureSet(CachedOutput cachedOutput, String prefix, int pipeBody, int pipeHighlight,
                                      int shaftBody, int shaftHighlight, int collarCore, int glow) throws IOException {
        saveBlock(cachedOutput, prefix + "_pipe", image -> {
            fill(image, 0xFF15191D);
            rect(image, 0, 3, 15, 12, 0xFF101418);
            rect(image, 0, 5, 15, 10, pipeBody);
            rect(image, 0, 6, 15, 8, lighten(pipeBody, 24));
            line(image, 0, 4, 15, 4, pipeHighlight);
            line(image, 0, 10, 15, 10, 0xFF050607);
            line(image, 0, 6, 15, 6, glow);
            for (int x = 1; x < 16; x += 4) {
                point(image, x, 5, pipeHighlight);
                point(image, x, 9, 0xFF07090B);
            }
        });
        saveBlock(cachedOutput, prefix + "_shaft", image -> {
            fill(image, darken(shaftBody, 48));
            rect(image, 0, 5, 15, 10, darken(shaftBody, 24));
            rect(image, 0, 6, 15, 8, shaftBody);
            line(image, 0, 5, 15, 5, shaftHighlight);
            line(image, 0, 10, 15, 10, 0xFF06080A);
            for (int x = -8; x < 16; x += 4) {
                line(image, x, 10, x + 5, 5, darken(shaftBody, 72));
                line(image, x + 1, 10, x + 6, 5, shaftHighlight);
            }
        });
        saveBlock(cachedOutput, prefix + "_collar", image -> {
            fill(image, 0xFF101418);
            rect(image, 0, 0, 15, 15, darken(pipeBody, 32));
            rect(image, 2, 2, 13, 13, pipeBody);
            rect(image, 4, 4, 11, 11, 0xFF20262C);
            rect(image, 5, 5, 10, 10, collarCore);
            rect(image, 6, 6, 9, 9, 0xFF101820);
            point(image, 2, 2, 0xFFFFFFFF);
            point(image, 13, 2, pipeHighlight);
            point(image, 2, 13, 0xFF050607);
            point(image, 13, 13, 0xFF050607);
            line(image, 4, 3, 11, 3, pipeHighlight);
        });
        saveBlock(cachedOutput, prefix + "_end", image -> {
            fill(image, 0x00000000);
            oval(image, 1, 1, 14, 14, 0xFF15191D);
            oval(image, 2, 2, 12, 12, pipeBody);
            oval(image, 4, 4, 8, 8, collarCore);
            oval(image, 5, 5, 6, 6, darken(collarCore, 48));
            oval(image, 6, 6, 4, 4, 0xFF111820);
            line(image, 4, 3, 11, 3, pipeHighlight);
            point(image, 7, 7, glow);
            point(image, 8, 8, 0xFFFFFFFF);
        });
    }

    private void fluidTankTexture(CachedOutput cachedOutput, String name, int frame, int fluidColor) throws IOException {
        int darkFrame = darken(frame, 64);
        int lightFrame = lighten(frame, 72);
        saveBlock32(cachedOutput, name, image -> {
            fill(image, 0xFF10161C);
            rect(image, 1, 2, 30, 29, 0xFF070B0F);
            rect(image, 2, 3, 29, 28, darkFrame);
            rect(image, 3, 4, 28, 27, frame);
            rect(image, 5, 5, 26, 26, 0xFF17222B);
            rect(image, 7, 7, 24, 24, 0xFF081018);
            rect(image, 9, 8, 21, 23, 0xFF10212D);
            rect(image, 10, 15, 20, 22, fluidColor);
            line(image, 10, 15, 20, 15, lighten(fluidColor, 96));
            line(image, 10, 22, 20, 22, darken(fluidColor, 64));
            rect(image, 5, 6, 7, 25, darken(frame, 20));
            rect(image, 24, 6, 26, 25, darken(frame, 44));
            rect(image, 7, 4, 24, 6, lightFrame);
            rect(image, 7, 25, 24, 27, darken(frame, 82));
            rect(image, 12, 5, 19, 7, 0xFF0A1016);
            rect(image, 13, 5, 18, 5, 0xFFC6D3DF);
            for (int y = 9; y <= 22; y += 3) {
                rect(image, 22, y, 24, y, 0xFFD6E8FF);
            }
            point(image, 6, 6, 0xFFFFFFFF);
            point(image, 25, 25, 0xFF040609);
        });
        saveBlock32(cachedOutput, name + "_top", image -> {
            fill(image, darken(frame, 80));
            rect(image, 2, 2, 29, 29, darken(frame, 40));
            rect(image, 4, 4, 27, 27, frame);
            rect(image, 7, 7, 24, 24, 0xFF0B121A);
            rect(image, 9, 9, 22, 22, fluidColor);
            rect(image, 11, 11, 20, 20, darken(fluidColor, 34));
            line(image, 4, 4, 27, 4, lightFrame);
            line(image, 4, 27, 27, 27, 0xFF05070B);
            line(image, 15, 4, 15, 27, lighten(frame, 48));
            line(image, 16, 4, 16, 27, darken(frame, 48));
            point(image, 5, 5, 0xFFFFFFFF);
            point(image, 26, 26, 0xFF040609);
        });
        saveBlock32(cachedOutput, name + "_bottom", image -> {
            fill(image, darken(frame, 96));
            rect(image, 2, 2, 29, 29, darken(frame, 60));
            rect(image, 5, 5, 26, 26, darken(frame, 26));
            rect(image, 8, 8, 23, 23, darken(fluidColor, 80));
            rect(image, 12, 12, 19, 19, darken(frame, 90));
            line(image, 5, 5, 26, 5, lighten(frame, 32));
            line(image, 5, 26, 26, 26, 0xFF030405);
            point(image, 6, 6, lighten(frame, 80));
            point(image, 25, 25, 0xFF030405);
        });
    }

    private void conduitBundleIcon32(BufferedImage image) {
        fill(image, 0x00000000);
        // Broad U silhouette stays readable after 32 -> 16 px item downsampling.
        polygon(image, new int[]{3,8,12,12,9,3}, new int[]{6,3,5,23,28,25}, 0xFF121A21);
        polygon(image, new int[]{5,8,10,10,8,5}, new int[]{7,5,6,23,25,23}, 0xFF758794);
        line(image, 5,7,5,22,0xFFB7C6CF);
        polygon(image, new int[]{20,24,28,28,24,20}, new int[]{5,3,6,25,29,26}, 0xFF121A21);
        polygon(image, new int[]{22,24,26,26,24,22}, new int[]{7,5,7,23,26,24}, 0xFF758794);
        line(image, 22,7,22,22,0xFFB7C6CF);
        polygon(image, new int[]{7,12,25,27,23,7}, new int[]{23,20,21,25,29,27}, 0xFF121A21);
        polygon(image, new int[]{9,13,24,25,22,9}, new int[]{23,22,23,25,27,25}, 0xFF697B87);
        line(image, 10,23,23,23,0xFFA7BAC6);
        rect(image, 7,8,10,10,0xFF34434E);
        rect(image, 23,8,26,10,0xFF34434E);
        point(image, 8,8,0xFFD1DCE2);
        point(image, 24,8,0xFFD1DCE2);
        point(image, 11,25,0xFF26343F);
        point(image, 22,25,0xFF26343F);
    }

    private void conduitItemTexture(CachedOutput cachedOutput, String name, int tierColor, ConduitKind kind) throws IOException {
        int frame = tierColor | 0xFF000000;
        int signal = kind.color() | 0xFF000000;
        saveItem32(cachedOutput, name, image -> {
            fill(image, 0x00000000);
            polygon(image, new int[]{3, 7, 29, 25}, new int[]{25, 29, 11, 3}, 0xFF080B0E);
            polygon(image, new int[]{5, 8, 27, 24}, new int[]{24, 27, 8, 5}, darken(frame, 72));
            polygon(image, new int[]{7, 9, 26, 24}, new int[]{23, 25, 9, 7}, frame);
            polygon(image, new int[]{8, 10, 25, 23}, new int[]{21, 23, 10, 8}, lighten(frame, 42));
            polygon(image, new int[]{8, 10, 25, 23}, new int[]{24, 26, 11, 9}, darken(frame, 54));
            polygon(image, new int[]{8, 10, 24, 22}, new int[]{21, 23, 9, 7}, 0xFF11161B);
            polygon(image, new int[]{10, 12, 23, 21}, new int[]{20, 22, 11, 9}, darken(signal, 56));
            polygon(image, new int[]{11, 13, 22, 20}, new int[]{19, 21, 12, 10}, signal);
            polygon(image, new int[]{12, 13, 21, 20}, new int[]{18, 19, 13, 12}, lighten(signal, 72));

            conduitCollar(image, 8, 22, frame);
            conduitCollar(image, 22, 8, frame);

            polygon(image, new int[]{3, 6, 8, 5}, new int[]{24, 27, 25, 22}, darken(frame, 96));
            polygon(image, new int[]{24, 27, 29, 26}, new int[]{10, 13, 11, 8}, darken(frame, 96));
            polygon(image, new int[]{4, 6, 7, 5}, new int[]{25, 27, 25, 23}, lighten(frame, 42));
            polygon(image, new int[]{25, 27, 28, 26}, new int[]{9, 11, 9, 7}, lighten(frame, 42));

            rect(image, 13, 13, 18, 18, 0xFF0A0E12);
            rect(image, 14, 14, 17, 17, darken(frame, 56));
            conduitKindMarker(image, kind.id(), signal);
            point(image, 8, 22, 0xFFEAF2FF);
            point(image, 24, 8, 0xFFEAF2FF);
            point(image, 6, 26, 0xFF050607);
            point(image, 27, 9, 0xFF050607);
        });
    }

    private void creativeFluidTankTexture(CachedOutput cachedOutput, String name, int frame, int fluidColor) throws IOException {
        int darkFrame = 0xFF18212B;
        int lightFrame = 0xFF75899D;
        saveBlock32(cachedOutput, name, image -> {
            fill(image, 0xFF0B1016);
            rect(image, 1, 2, 30, 29, 0xFF05080C);
            rect(image, 2, 3, 29, 28, darkFrame);
            rect(image, 3, 4, 28, 27, 0xFF344454);
            rect(image, 5, 5, 26, 26, 0xFF101A23);
            rect(image, 7, 7, 24, 24, 0xFF071018);
            rect(image, 9, 8, 21, 23, 0xFF11212C);
            rect(image, 10, 15, 20, 22, fluidColor);
            line(image, 10, 15, 20, 15, lighten(fluidColor, 96));
            line(image, 10, 22, 20, 22, darken(fluidColor, 64));
            rect(image, 5, 6, 7, 25, 0xFF222E3A);
            rect(image, 24, 6, 26, 25, 0xFF121A22);
            rect(image, 7, 4, 24, 6, lightFrame);
            rect(image, 7, 25, 24, 27, 0xFF070B10);
            rect(image, 12, 5, 19, 7, fluidColor);
            for (int y = 9; y <= 22; y += 3) {
                rect(image, 22, y, 24, y, 0xFFD6E8FF);
            }
            point(image, 6, 6, 0xFFEAF6FF);
            point(image, 25, 25, 0xFF040609);

            // A small embossed infinity plate marks the creative supply while preserving the common tank chassis.
            oval(image, 11, 9, 5, 4, 0xFFEAF6FF);
            oval(image, 16, 9, 5, 4, 0xFFEAF6FF);
            rect(image, 13, 10, 18, 11, 0xFFEAF6FF);
            oval(image, 12, 10, 2, 2, 0xFF11212C);
            oval(image, 18, 10, 2, 2, 0xFF11212C);
        });
        saveBlock32(cachedOutput, name + "_top", image -> {
            fill(image, darken(frame, 80));
            rect(image, 2, 2, 29, 29, darken(frame, 40));
            rect(image, 4, 4, 27, 27, frame);
            rect(image, 7, 7, 24, 24, 0xFF0B121A);
            rect(image, 9, 9, 22, 22, fluidColor);
            rect(image, 11, 11, 20, 20, darken(fluidColor, 34));
            line(image, 4, 4, 27, 4, lightFrame);
            line(image, 4, 27, 27, 27, 0xFF05070B);
            line(image, 15, 4, 15, 27, lighten(frame, 48));
            line(image, 16, 4, 16, 27, darken(frame, 48));
            point(image, 5, 5, 0xFFFFFFFF);
            point(image, 26, 26, 0xFF040609);
        });
        saveBlock32(cachedOutput, name + "_bottom", image -> {
            fill(image, darken(frame, 96));
            rect(image, 2, 2, 29, 29, darken(frame, 60));
            rect(image, 5, 5, 26, 26, darken(frame, 26));
            rect(image, 8, 8, 23, 23, darken(fluidColor, 80));
            rect(image, 12, 12, 19, 19, darken(frame, 90));
            line(image, 5, 5, 26, 5, lighten(frame, 32));
            line(image, 5, 26, 26, 26, 0xFF030405);
            point(image, 6, 6, lighten(frame, 80));
            point(image, 25, 25, 0xFF030405);
        });
    }

    private static void conduitCollar(BufferedImage image, int centerX, int centerY, int frame) {
        polygon(image, new int[]{centerX - 5, centerX - 2, centerX + 3, centerX, centerX - 3, centerX - 6},
                new int[]{centerY - 2, centerY - 5, centerY, centerY + 3, centerY + 3, centerY},
                0xFF080B0E);
        polygon(image, new int[]{centerX - 4, centerX - 1, centerX + 2, centerX - 1, centerX - 4, centerX - 5},
                new int[]{centerY - 2, centerY - 4, centerY - 1, centerY + 2, centerY + 1, centerY},
                darken(frame, 30));
        polygon(image, new int[]{centerX - 4, centerX - 1, centerX + 2, centerX + 1, centerX - 2, centerX - 5},
                new int[]{centerY - 3, centerY - 4, centerY - 1, centerY, centerY - 1, centerY},
                lighten(frame, 64));
        point(image, centerX - 3, centerY - 1, 0xFFEAF2FF);
        point(image, centerX + 1, centerY + 1, 0xFF050607);
    }

    private static void conduitKindMarker(BufferedImage image, String kindId, int signal) {
        switch (kindId) {
            case "item" -> {
                rect(image, 15, 15, 16, 16, signal);
                point(image, 15, 14, lighten(signal, 72));
            }
            case "strain" -> {
                point(image, 15, 14, signal);
                point(image, 16, 15, signal);
                point(image, 15, 16, signal);
                point(image, 16, 17, lighten(signal, 72));
            }
            case "electric" -> {
                point(image, 16, 14, signal);
                point(image, 15, 15, signal);
                point(image, 16, 16, signal);
                point(image, 15, 17, lighten(signal, 72));
            }
            case "thermal" -> {
                line(image, 15, 14, 15, 17, signal);
                line(image, 17, 14, 17, 17, lighten(signal, 48));
            }
            case "advanced_energy" -> {
                line(image, 14, 16, 17, 16, signal);
                line(image, 16, 14, 16, 17, lighten(signal, 64));
            }
            case "fluid" -> {
                point(image, 16, 14, lighten(signal, 72));
                rect(image, 15, 15, 16, 17, signal);
            }
            case "gas" -> {
                point(image, 15, 15, signal);
                point(image, 17, 15, lighten(signal, 48));
                point(image, 16, 17, signal);
            }
            case "redstone" -> {
                point(image, 16, 14, signal);
                point(image, 15, 15, signal);
                point(image, 17, 15, signal);
                point(image, 16, 16, lighten(signal, 72));
            }
            default -> rect(image, 15, 15, 16, 16, signal);
        }
    }

    private void storageBoxTexture(CachedOutput cachedOutput, String name, int color) throws IOException {
        int frame = color | 0xFF000000;
        saveBlock(cachedOutput, name, image -> {
            fill(image, darken(frame, 72));
            rect(image, 1, 1, 14, 14, frame);
            rect(image, 3, 3, 12, 12, darken(frame, 36));
            rect(image, 4, 4, 11, 11, 0xFF151B22);
            line(image, 4, 6, 11, 6, lighten(frame, 64));
            line(image, 4, 9, 11, 9, lighten(frame, 32));
            rect(image, 6, 2, 9, 4, 0xFFB8FFFF);
            point(image, 2, 2, 0xFFFFFFFF);
            point(image, 13, 13, 0xFF050607);
        });
        saveBlock(cachedOutput, name + "_top", image -> {
            fill(image, darken(frame, 80));
            rect(image, 1, 1, 14, 14, darken(frame, 20));
            rect(image, 3, 3, 12, 12, frame);
            line(image, 3, 5, 12, 5, lighten(frame, 72));
            line(image, 3, 8, 12, 8, lighten(frame, 48));
            line(image, 3, 11, 12, 11, darken(frame, 48));
            rect(image, 6, 6, 9, 9, 0xFFB8FFFF);
            point(image, 2, 2, 0xFFFFFFFF);
            point(image, 13, 13, 0xFF050607);
        });
        saveBlock(cachedOutput, name + "_bottom", image -> {
            fill(image, darken(frame, 100));
            rect(image, 0, 0, 15, 15, darken(frame, 72));
            rect(image, 2, 2, 13, 13, darken(frame, 40));
            line(image, 2, 2, 13, 13, darken(frame, 96));
            line(image, 13, 2, 2, 13, darken(frame, 96));
            rect(image, 6, 6, 9, 9, 0xFF111820);
            point(image, 3, 3, lighten(frame, 48));
            point(image, 12, 12, 0xFF030405);
        });
    }

    private static int colorFromString(String value) {
        int hash = value.hashCode();
        int r = 80 + Math.abs(hash & 0x7F);
        int g = 80 + Math.abs((hash >> 8) & 0x7F);
        int b = 100 + Math.abs((hash >> 16) & 0x7F);
        return 0xFF000000 | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    private static int lighten(int argb, int amount) {
        int a = argb & 0xFF000000;
        int r = Math.min(255, ((argb >> 16) & 0xFF) + amount);
        int g = Math.min(255, ((argb >> 8) & 0xFF) + amount);
        int b = Math.min(255, (argb & 0xFF) + amount);
        return a | (r << 16) | (g << 8) | b;
    }

    private static int darken(int argb, int amount) {
        int a = argb & 0xFF000000;
        int r = Math.max(0, ((argb >> 16) & 0xFF) - amount);
        int g = Math.max(0, ((argb >> 8) & 0xFF) - amount);
        int b = Math.max(0, (argb & 0xFF) - amount);
        return a | (r << 16) | (g << 8) | b;
    }

    private void saveItem(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", painter);
    }

    private void saveItem32(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", 32, painter);
    }

    private void saveBlock(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", painter);
    }

    private void saveBlock32(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", 32, painter);
    }

    private void saveGui(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/gui/" + name + ".png", painter);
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

    private static void polygon(BufferedImage image, int[] xCoordinates, int[] yCoordinates, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillPolygon(xCoordinates, yCoordinates, xCoordinates.length);
        graphics.dispose();
    }

    @FunctionalInterface
    private interface TexturePainter {
        void paint(BufferedImage image);
    }
}
