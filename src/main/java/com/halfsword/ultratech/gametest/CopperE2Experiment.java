package com.halfsword.ultratech.gametest;

import com.google.gson.JsonObject;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Development-only E2 settings and explicit resource reload; no world tick hook. */
@Mod.EventBusSubscriber(modid = "ultratech", value = Dist.CLIENT)
final class CopperE2Experiment {
    static final AtomicInteger GENERATION = new AtomicInteger();
    static volatile CopperE2Experiment current;
    final int generation = GENERATION.incrementAndGet();
    final String label;
    final boolean aoOff, shadeOff, normalDiffuse, smoothSweeps;
    final String quadAO;
    final AtomicInteger aoTrue = new AtomicInteger(), aoFalse = new AtomicInteger();
    final AtomicInteger normalSelections = new AtomicInteger(), normalFallbacks = new AtomicInteger();
    final AtomicInteger paletteBits = new AtomicInteger();
    int lists, quads;
    int smoothVertices, hardVertices, untouchedJunctionQuads;
    final AtomicInteger endpointSelections = new AtomicInteger(), endpointFallbacks = new AtomicInteger();
    volatile int endpointCacheEntries;
    volatile boolean complete;
    volatile String failure = "";

    private CopperE2Experiment(Properties p) {
        label = p.getProperty("case", "baseline");
        if (!label.matches("[a-zA-Z0-9_-]{1,80}")) throw new IllegalArgumentException("Invalid E2 case label");
        aoOff = bool(p, "ao_off", false);
        shadeOff = bool(p, "shade_off", Integer.getInteger("ultratech.copperShadingMode", 0) == 1);
        quadAO = p.getProperty("quad_ao", "keep");
        if (!java.util.Set.of("keep", "true", "false").contains(quadAO)) throw new IllegalArgumentException("Invalid quad_ao");
        normalDiffuse = bool(p, "normal_diffuse", false);
        smoothSweeps = bool(p, "smooth_sweeps", false);
        if (smoothSweeps && !normalDiffuse) throw new IllegalArgumentException("E4 requires continuous diffuse");
        if (normalDiffuse && (aoOff || shadeOff || !quadAO.equals("keep")))
            throw new IllegalArgumentException("E3 must isolate diffuse from the other E2 controls");
    }

    private static boolean bool(Properties p, String name, boolean fallback) {
        String value = p.getProperty(name, Boolean.toString(fallback));
        if (!value.equals("true") && !value.equals("false")) throw new IllegalArgumentException(name);
        return Boolean.parseBoolean(value);
    }

    static CopperE2Experiment load() {
        Properties p = new Properties();
        Path file = Path.of("copper-e2.properties");
        try { if (Files.exists(file)) try (var in = Files.newInputStream(file)) { p.load(in); } }
        catch (java.io.IOException e) { throw new IllegalStateException(e); }
        CopperE2Experiment result = new CopperE2Experiment(p);
        current = result;
        return result;
    }

    boolean outerAO(boolean original) {
        boolean value = !aoOff && original;
        (value ? aoTrue : aoFalse).incrementAndGet();
        return value;
    }

    static void snapshot() {
        var e = current;
        if (e == null) return;
        JsonObject j = new JsonObject();
        j.addProperty("case", e.label); j.addProperty("generation", e.generation);
        j.addProperty("ao_off", e.aoOff); j.addProperty("shade_off", e.shadeOff);
        j.addProperty("quad_ao", e.quadAO); j.addProperty("reload_complete", e.complete);
        j.addProperty("normal_diffuse", e.normalDiffuse);
        j.addProperty("smooth_sweeps", e.smoothSweeps);
        j.addProperty("endpoint_selections", e.endpointSelections.get());
        j.addProperty("endpoint_fallbacks", e.endpointFallbacks.get());
        j.addProperty("endpoint_cache_entries", e.endpointCacheEntries);
        j.addProperty("smooth_vertices", e.smoothVertices);
        j.addProperty("hard_vertices", e.hardVertices);
        j.addProperty("untouched_junction_quads", e.untouchedJunctionQuads);
        j.addProperty("normal_selections", e.normalSelections.get());
        j.addProperty("normal_fallbacks", e.normalFallbacks.get());
        j.addProperty("normal_palette_bits", e.paletteBits.get());
        j.addProperty("normal_cache_lists", e.normalDiffuse ? 128 : 0);
        j.addProperty("failure", e.failure); j.addProperty("cache_lists", e.lists); j.addProperty("quads", e.quads);
        j.addProperty("outer_ao_true_calls", e.aoTrue.get()); j.addProperty("outer_ao_false_calls", e.aoFalse.get());
        j.addProperty("smooth_lighting", Minecraft.useAmbientOcclusion());
        j.addProperty("forge_pipeline", net.minecraftforge.common.ForgeConfig.CLIENT.experimentalForgeLightPipelineEnabled.get());
        try { Files.writeString(Path.of("copper-e2-status.json"), new GsonBuilder().setPrettyPrinting().create().toJson(j)); }
        catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        if (!Boolean.getBoolean("ultratech.copperNetworkStudy")) return;
        event.getDispatcher().register(Commands.literal("copper_e2_reload").executes(context -> {
            Minecraft.getInstance().reloadResourcePacks().whenComplete((unused, failure) -> {
                if (current != null) { current.complete = failure == null; current.failure = failure == null ? "" : failure.toString(); }
                snapshot();
            });
            return 1;
        }));
        event.getDispatcher().register(Commands.literal("copper_e2_status").executes(context -> { snapshot(); return 1; }));
    }
}
