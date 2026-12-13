package com.halfsword.ultratech.gametest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;

/** Shared per-bake bounded composition of round bodies and actual endpoint sockets. */
final class CopperEndpointStudy {
    private static final int LIMIT = 128;
    private final Map<Integer, List<BakedQuad>> raw;
    private final CopperNormalDiffuseStudy diffuse;
    private final CopperE2Experiment experiment;
    private final Map<Key, List<BakedQuad>> cache = new LinkedHashMap<>(16, .75F, true);

    CopperEndpointStudy(Map<Integer, List<BakedQuad>> raw, CopperE2Experiment experiment) {
        this.raw = Map.copyOf(raw);
        this.experiment = experiment;
        this.diffuse = experiment.normalDiffuse ? new CopperNormalDiffuseStudy(raw) : null;
    }

    synchronized List<BakedQuad> compose(int links, int sockets, int palette, List<BakedQuad> body) {
        if ((sockets & ~links) != 0) throw new IllegalArgumentException("Socket without an enabled link");
        Key key = new Key(links, sockets, palette);
        List<BakedQuad> result = cache.get(key);
        experiment.endpointSelections.incrementAndGet();
        if (result != null) return result;
        Map<Integer, List<BakedQuad>> selected = diffuse != null && palette >= 0
                ? (palette == 0 ? diffuse.ordinary : diffuse.constantAmbient) : raw;
        List<BakedQuad> combined = new ArrayList<>(body);
        for (Direction direction : Direction.values()) {
            if ((sockets & (1 << direction.ordinal())) != 0) combined.addAll(selected.get(direction.ordinal()));
        }
        result = List.copyOf(combined);
        cache.put(key, result);
        if (cache.size() > LIMIT) cache.remove(cache.keySet().iterator().next());
        experiment.endpointCacheEntries = cache.size();
        return result;
    }

    private record Key(int links, int sockets, int palette) {}
}
