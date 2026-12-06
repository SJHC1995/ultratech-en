package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.item.StarChartItem;

import java.util.Map;

public record OrbitParameters(double altitudeKm, double velocityKmPerSecond, double inclinationDegrees,
                              int orbitSeconds) {
    public static final int TIME_COMPRESSION = 1000;

    private static final OrbitParameters FALLBACK = new OrbitParameters(120.0D, 1.62D, 6.0D, 5400);
    private static final Map<String, OrbitParameters> BY_BODY = Map.ofEntries(
            Map.entry(StarChartItem.BODY_MOON, new OrbitParameters(110.0D, 1.62D, 5.1D, 7200)),
            Map.entry(StarChartItem.BODY_MERCURY, new OrbitParameters(180.0D, 3.05D, 7.0D, 6100)),
            Map.entry(StarChartItem.BODY_VENUS, new OrbitParameters(260.0D, 7.20D, 3.4D, 5300)),
            Map.entry(StarChartItem.BODY_MARS, new OrbitParameters(220.0D, 3.35D, 5.6D, 6500)),
            Map.entry(StarChartItem.BODY_CERES, new OrbitParameters(90.0D, 0.36D, 10.6D, 9200)),
            Map.entry(StarChartItem.BODY_VESTA, new OrbitParameters(80.0D, 0.31D, 7.1D, 8600)),
            Map.entry(StarChartItem.BODY_IO, new OrbitParameters(160.0D, 1.55D, 2.2D, 7400)),
            Map.entry(StarChartItem.BODY_JUPITER, new OrbitParameters(4200.0D, 17.8D, 1.3D, 11800)),
            Map.entry(StarChartItem.BODY_SATURN, new OrbitParameters(5800.0D, 14.6D, 2.5D, 13200)),
            Map.entry(StarChartItem.BODY_URANUS, new OrbitParameters(3200.0D, 9.1D, 97.8D, 15000)),
            Map.entry(StarChartItem.BODY_NEPTUNE, new OrbitParameters(3600.0D, 10.0D, 28.3D, 15600)),
            Map.entry(StarChartItem.BODY_PLUTO, new OrbitParameters(70.0D, 0.24D, 17.2D, 12000))
    );

    public static OrbitParameters forBody(String body) {
        return BY_BODY.getOrDefault(body, FALLBACK);
    }

    public double compressedOrbitTicks() {
        return Math.max(20.0D, orbitSeconds * 20.0D / TIME_COMPRESSION);
    }
}
