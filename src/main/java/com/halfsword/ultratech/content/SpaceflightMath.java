package com.halfsword.ultratech.content;

import com.halfsword.ultratech.item.StarChartItem;

public final class SpaceflightMath {
    public static final int MC_SECONDS_PER_REAL_SECOND = 72;
    public static final int TICKS_PER_MC_SECOND = 20;
    public static final int MIN_VENUS_TIER = 3;

    private SpaceflightMath() {
    }

    public static long bodyDistanceKm(int body) {
        return SpaceBody.byIndex(body).distanceKm();
    }

    public static long bodyDistanceKm(String body) {
        return SpaceBody.byChartBody(body).distanceKm();
    }

    public static long travelTicks(long distanceKm, double speedKmPerSecond) {
        if (speedKmPerSecond <= 0.0D) {
            return Long.MAX_VALUE;
        }
        double realSeconds = distanceKm / speedKmPerSecond;
        double ticks = realSeconds * MC_SECONDS_PER_REAL_SECOND * TICKS_PER_MC_SECOND;
        return Math.max(1L, Math.min(Long.MAX_VALUE, (long) Math.ceil(ticks)));
    }

    public static double speedOfLightMultiplier(String body, long gameTime, long travelDurationTicks,
                                                boolean creativeSpaceflight) {
        if (creativeSpaceflight) {
            return 5.0D;
        }
        long referenceTicks = creativeFiveLightSpeedTicks(body, gameTime);
        long duration = Math.max(1L, travelDurationTicks);
        return Math.max(0.0001D, Math.min(4.999D, 5.0D * referenceTicks / duration));
    }

    private static long creativeFiveLightSpeedTicks(String body, long gameTime) {
        if (StarChartItem.BODY_MARS.equals(body)) {
            long synodicPeriod = 780L * 24_000L;
            double phase = (Math.floorMod(gameTime, synodicPeriod) / (double) synodicPeriod) * Math.PI * 2.0D;
            double oppositionToConjunction = (1.0D - Math.cos(phase)) * 0.5D;
            long nearestTicks = 36L * TICKS_PER_MC_SECOND;
            long farthestTicks = 264L * TICKS_PER_MC_SECOND;
            return Math.round(nearestTicks + (farthestTicks - nearestTicks) * oppositionToConjunction);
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

    public static String formatMcDuration(long ticks) {
        long seconds = Math.max(0L, ticks / TICKS_PER_MC_SECOND);
        long days = seconds / 86400L;
        seconds %= 86400L;
        long hours = seconds / 3600L;
        seconds %= 3600L;
        long minutes = seconds / 60L;
        seconds %= 60L;
        if (days > 0L) {
            return days + "d " + hours + "h " + minutes + "m " + seconds + "s";
        }
        if (hours > 0L) {
            return hours + "h " + minutes + "m " + seconds + "s";
        }
        return minutes + "m " + seconds + "s";
    }
}
