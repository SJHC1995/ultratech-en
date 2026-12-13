package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.block.CentrifugeBlock;
import com.halfsword.ultratech.block.InstrumentedProcessMachineBlock;
import java.util.Arrays;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerData;

/** Stable button/data indices. Only explicit input/output faces participate in active transfer. */
public final class ProcessPorts implements ContainerData {
    public static final int DEFAULT = 0, INPUT = 1, OUTPUT = 2, CLOSED = 3;
    public static final int ITEMS = 0, FLUIDS = 6;
    public static final int PULL_ITEMS = 12, PUSH_ITEMS = 13, PULL_FLUID = 14, PUSH_FLUID = 15;
    public static final int SIGNAL = 16, PAUSED = 17, SIZE = 18;
    public static final int IGNORE = 0, HIGH = 1, LOW = 2;
    private final int[] values = new int[SIZE];
    private final boolean hasExhaust;

    public static boolean supports(String id) {
        return InstrumentedProcessMachineBlock.supports(id) || CentrifugeBlock.ID.equals(id);
    }

    ProcessPorts(boolean hasExhaust) { this.hasExhaust = hasExhaust; }

    @Override public int getCount() { return SIZE; }
    @Override public int get(int id) { return values[id]; }
    @Override public void set(int id, int value) { /* Read-only server projection. */ }

    int mode(int channel, Direction face) { return values[channel + face.ordinal()]; }

    boolean cycle(int id) {
        if (id < 0 || id >= PAUSED || (!hasExhaust && id == PUSH_FLUID)) return false;
        int n = (values[id] + 1) % (id < PULL_ITEMS ? 4 : id == SIGNAL ? 3 : 2);
        values[id] = !hasExhaust && id >= FLUIDS && id < PULL_ITEMS && n == OUTPUT ? CLOSED : n;
        return true;
    }

    boolean automatic() {
        return (values[PULL_ITEMS] | values[PUSH_ITEMS] | values[PULL_FLUID] | values[PUSH_FLUID]) != 0;
    }

    boolean paused(boolean powered) {
        boolean blocked = values[SIGNAL] == HIGH ? !powered : values[SIGNAL] == LOW && powered;
        values[PAUSED] = blocked ? 1 : 0;
        return blocked;
    }

    void save(CompoundTag tag) { tag.putIntArray("process_ports", Arrays.copyOf(values, PAUSED)); }

    void load(CompoundTag tag) {
        Arrays.fill(values, DEFAULT);
        int[] stored = tag.getIntArray("process_ports");
        for (int i = 0; i < Math.min(stored.length, PAUSED); i++) {
            int max = i < PULL_ITEMS ? CLOSED : i == SIGNAL ? LOW : 1;
            if (stored[i] < 0 || stored[i] > max) continue;
            if (!hasExhaust && (i == PUSH_FLUID || (i >= FLUIDS && i < PULL_ITEMS && stored[i] == OUTPUT))) continue;
            values[i] = stored[i];
        }
    }
}
