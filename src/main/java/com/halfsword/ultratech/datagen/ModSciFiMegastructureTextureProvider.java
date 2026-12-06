package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public final class ModSciFiMegastructureTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModSciFiMegastructureTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (SciFiMegastructureKind kind : SciFiMegastructureKind.values()) {
                    int accent = accent(kind);
                    saveControllerFaces(cachedOutput, kind.id(), accent);
                }
                save(cachedOutput, "item/compressed_iron_block", image -> material(image, 0xFF8593A5, 0xFFC9D4E2));
                save(cachedOutput, "item/compressed_alloy_block", image -> material(image, 0xFF394A68, 0xFF77A8F6));
                save(cachedOutput, "item/quantum_densified_matter", image -> material(image, 0xFF172B52, 0xFF5FD7FF));
                save(cachedOutput, "item/strange_matter_precursor", image -> material(image, 0xFF38214A, 0xFFEA8BFF));
                save(cachedOutput, "item/spacetime_anchor", image -> material(image, 0xFF313979, 0xFFFF89DC));
                save(cachedOutput, "item/rift_stabilization_crystal", image -> material(image, 0xFF2E2B70, 0xFF94B5FF));
                save(cachedOutput, "item/spatial_distortion_lens", image -> material(image, 0xFF23324A, 0xFFB891FF));
                save(cachedOutput, "item/reconstructed_matter", image -> material(image, 0xFF325247, 0xFF8BFFD0));
                save(cachedOutput, "item/waste_particle", image -> material(image, 0xFF393940, 0xFFA9A9B2));
                save(cachedOutput, "item/dimensional_crystal", image -> material(image, 0xFF3B266E, 0xFFDB81FF));
                save(cachedOutput, "item/higher_dimensional_particle", image -> material(image, 0xFF21445C, 0xFF88FCFF));
                save(cachedOutput, "item/stargate_coordinate_data", image -> material(image, 0xFF534022, 0xFFFFD36C));
                save(cachedOutput, "item/graviton_beam", image -> material(image, 0xFF1D4D84, 0xFFB8E9FF));
                save(cachedOutput, "item/gravity_direction_matrix", image -> material(image, 0xFF1A2A58, 0xFF76C6FF));
                save(cachedOutput, "item/heavy_element_nucleus", image -> material(image, 0xFF4A344A, 0xFFFFAC72));
                save(cachedOutput, "item/casimir_crystal", image -> material(image, 0xFF284558, 0xFFA6F7FF));
                save(cachedOutput, "item/time_crystal_ingot", image -> material(image, 0xFF1E4D85, 0xFF82C6FF));
                save(cachedOutput, "item/time_shift_field", image -> material(image, 0xFF3A2675, 0xFFB395FF));
                save(cachedOutput, "item/strange_matter_droplet", image -> material(image, 0xFF1B5A4B, 0xFF7CFFC5));
                save(cachedOutput, "item/anomalous_particle", image -> material(image, 0xFF60425D, 0xFFFF91D5));
                save(cachedOutput, "item/micro_singularity_core", image -> material(image, 0xFF100B22, 0xFF8E7CFF));
                save(cachedOutput, "item/vacuum_shard", image -> material(image, 0xFF2C153D, 0xFFD379FF));
                save(cachedOutput, "item/cosmic_string_fragment", image -> material(image, 0xFF5D201A, 0xFFFFAE70));
                save(cachedOutput, "item/magnetic_monopole", image -> material(image, 0xFF3F1D25, 0xFFFF6472));
                save(cachedOutput, "item/ultimate_topological_composite", image -> material(image, 0xFF4E263E, 0xFFFFC06B));
                save(cachedOutput, "item/causal_loop", image -> material(image, 0xFF6A4524, 0xFFFFE58C));
                save(cachedOutput, "item/folded_membrane_fragment", image -> material(image, 0xFF20242F, 0xFFF3F7FF));
                save(cachedOutput, "item/pure_state_matter", image -> material(image, 0xFFE0ECF4, 0xFFFFFFFF));
                save(cachedOutput, "item/parallel_universe_data", image -> material(image, 0xFF254A83, 0xFF8FD2FF));
                save(cachedOutput, "item/closed_loop_space_node", image -> material(image, 0xFF512A6E, 0xFFFF92D7));
                save(cachedOutput, "item/space_topology_crystal", image -> material(image, 0xFF4A2B78, 0xFFA683FF));
                save(cachedOutput, "item/negative_mass_particle", image -> material(image, 0xFF180711, 0xFFB50D45));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate sci-fi megastructure textures", exception);
            }
        });
    }

    private static void controller(BufferedImage image, int accent) {
        fill(image, 0xFF11161D);
        rect(image, 1, 1, 14, 14, 0xFF344150);
        rect(image, 3, 3, 12, 12, 0xFF17202B);
        rect(image, 4, 4, 11, 11, shade(accent, 0.32F));
        for (int x = 4; x <= 11; x += 3) line(image, x, 4, x, 11, accent);
        for (int y = 4; y <= 11; y += 3) line(image, 4, y, 11, y, accent);
        oval(image, 6, 6, 4, 4, accent);
        point(image, 7, 7, 0xFFFFFFFF);
        line(image, 2, 2, 13, 2, 0xFFBFD0E4);
        line(image, 2, 13, 13, 13, 0xFF080B0F);
    }

    private void saveControllerFaces(CachedOutput cachedOutput, String id, int accent) throws IOException {
        save(cachedOutput, "block/" + id, image -> controller(image, accent));
        save(cachedOutput, "block/" + id + "_left", image -> controller(image, shade(accent, 0.82F)));
        save(cachedOutput, "block/" + id + "_right", image -> controller(image, shade(accent, 0.70F)));
        save(cachedOutput, "block/" + id + "_back", image -> controller(image, shade(accent, 0.58F)));
        save(cachedOutput, "block/" + id + "_top", image -> controller(image, shade(accent, 1.08F)));
        save(cachedOutput, "block/" + id + "_bottom", image -> controller(image, shade(accent, 0.42F)));
    }

    private static void material(BufferedImage image, int shell, int accent) {
        fill(image, 0x00000000);
        rect(image, 3, 3, 12, 12, shade(shell, 0.65F));
        rect(image, 4, 4, 11, 11, shell);
        rect(image, 5, 5, 10, 10, shade(accent, 0.50F));
        line(image, 4, 4, 11, 4, accent);
        line(image, 4, 11, 11, 11, shade(shell, 0.30F));
        point(image, 5, 5, 0xFFFFFFFF);
    }

    private void save(CachedOutput cachedOutput, String relativePath, Painter painter) throws IOException {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        painter.paint(image);
        Path path = output.getOutputFolder().resolve("assets/ultratech/textures/" + relativePath + ".png");
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static int accent(SciFiMegastructureKind kind) {
        return switch (kind) {
            case QUANTUM_COMPRESSION_WORKSHOP -> 0xFF5CCBFF;
            case SPACETIME_RIFT_STABILIZER -> 0xFFC17EFF;
            case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> 0xFF879BFF;
            case HYPERDIMENSIONAL_ENERGY_WELL -> 0xFFD37BFF;
            case STARGATE_ARRAY -> 0xFFFFD36B;
            case GRAVITY_WELL_ANCHOR -> 0xFF6BBEFF;
            case CASIMIR_INDUSTRIAL_ARRAY -> 0xFFA4F6FF;
            case TIME_CRYSTAL_STABILIZER -> 0xFF73B8FF;
            case STRANGE_MATTER_CULTIVATION_RING -> 0xFF73FFBC;
            case ARTIFICIAL_SINGULARITY_FABRICATOR -> 0xFF7D5CFF;
            case VACUUM_DECAY_TRIGGER_ARRAY -> 0xFFB55CFF;
            case TOPOLOGICAL_DEFECT_MINE -> 0xFFFF8E64;
            case CAUSALITY_RESETTER -> 0xFFFFD888;
            case DIMENSIONAL_FOLDING_ENGINE -> 0xFFF0F6FF;
            case INFORMATION_MATERIALIZATION_REACTOR -> 0xFFFFFFFF;
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> 0xFF8BC8FF;
            case SPACETIME_WEAVING_LOOM -> 0xFFFF80C8;
            case NEGATIVE_ENERGY_FACTORY -> 0xFF5A0A20;
        };
    }

    private static void fill(BufferedImage image, int argb) { rect(image, 0, 0, 15, 15, argb); }
    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }
    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }
    private static void oval(BufferedImage image, int x, int y, int width, int height, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillOval(x, y, width, height);
        graphics.dispose();
    }
    private static void point(BufferedImage image, int x, int y, int argb) { image.setRGB(x, y, argb); }
    private static int shade(int argb, float factor) {
        int a = argb >>> 24 & 255;
        int r = Math.min(255, Math.round((argb >>> 16 & 255) * factor));
        int g = Math.min(255, Math.round((argb >>> 8 & 255) * factor));
        int b = Math.min(255, Math.round((argb & 255) * factor));
        return a << 24 | r << 16 | g << 8 | b;
    }

    @FunctionalInterface
    private interface Painter { void paint(BufferedImage image); }

    @Override
    public String getName() {
        return "UltraTech Sci-Fi Megastructure Textures";
    }
}
