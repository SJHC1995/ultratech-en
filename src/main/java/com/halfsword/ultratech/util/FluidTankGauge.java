package com.halfsword.ultratech.util;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraftforge.fluids.FluidStack;

/** Model-unit contract for flat, recessed sight gauges. Does not change collision. */
public final class FluidTankGauge {
    public static final double BOTTOM = 3.5;
    public static final double HEIGHT = 9.0;
    public static final double MIN_PARTIAL = 0.5;
    public static final double MAX_PARTIAL = 8.5;
    public static final double INNER = 11.625;
    public static final double OUTER = 14.125;
    public static final double OVERLAP = 0.03;
    public static final double LEFT_U = OUTER + OVERLAP;
    public static final double RIGHT_U = INNER - OVERLAP;

    /** Left/right are as seen from outside; bottom-left to bottom-right to top-right winds outward. */
    public record Gauge(Direction facing, double leftX, double leftZ, double rightX, double rightZ) {}
    private FluidTankGauge() {}

    public static double displayHeightPx(int amount, int capacity) {
        if (amount <= 0 || capacity <= 0) return 0;
        if (amount >= capacity) return HEIGHT;
        return Math.max(MIN_PARTIAL, Math.min(MAX_PARTIAL, HEIGHT * ((double) amount / capacity)));
    }

    public static double bottomPx() { return BOTTOM - OVERLAP; }
    public static double topPx(double height) {
        return BOTTOM + height + (height >= HEIGHT ? OVERLAP : 0);
    }

    /** Presentation only. Renderers own these samples, never the server or saved NBT. */
    public static final class Motion {
        private FluidStack identity = FluidStack.EMPTY;
        private double start, target, changedAt, seenAt;
        private static final double DURATION = 2;

        public double sample(FluidStack snapshot, int capacity, double now) {
            double next = displayHeightPx(snapshot.getAmount(), capacity);
            if (next == 0 || next == HEIGHT || !snapshot.isFluidEqual(identity)
                    || now < seenAt || now - seenAt > DURATION) {
                start = target = next;
                changedAt = now;
                identity = snapshot;
            } else if (next != target) {
                start = Math.max(MIN_PARTIAL, Math.min(MAX_PARTIAL, read(now)));
                target = next;
                changedAt = now;
            }
            seenAt = now;
            return read(now);
        }

        private double read(double now) {
            double t = Math.min(1, Math.max(0, (now - changedAt) / DURATION));
            return start + (target - start) * t;
        }
    }

    static Map<Direction, Gauge> build(double plane) {
        var gauges = new EnumMap<Direction, Gauge>(Direction.class);
        double lx = LEFT_U, lz = plane, rx = RIGHT_U, rz = plane;
        Direction facing = Direction.NORTH;
        for (int turn = 0; turn < 4; turn++) {
            gauges.put(facing, new Gauge(facing, lx, lz, rx, rz));
            double oldLx = lx, oldRx = rx;
            lx = 16 - lz; lz = oldLx;
            rx = 16 - rz; rz = oldRx;
            facing = facing.getClockWise();
        }
        return Map.copyOf(gauges);
    }
}
