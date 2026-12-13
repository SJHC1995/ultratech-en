package com.halfsword.ultratech.util;

import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import java.util.Arrays;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.client.model.data.ModelProperty;

/** Immutable render-only snapshot. Transport counters never belong in this key. */
public final class ConduitVisualState {
    public static final ModelProperty<ConduitVisualState> PROPERTY = new ModelProperty<>();
    public static final ConduitVisualState EMPTY = read(new CompoundTag());
    private final int[] tiers;
    private final int[] modes;
    private final int[] links;
    private final int[] endpoints;
    private final int gasOffsetFaces;
    private final int gasMachineFaces;
    private final int fluidOffsetFaces;
    private final int fluidMachineFaces;
    private final int electricMachineFaces;

    public ConduitVisualState(int[] tiers, int[] modes, int[] links, int[] endpoints) {
        this(tiers, modes, links, endpoints, 0,
                endpoints.length > ConduitKind.GAS.ordinal() ? endpoints[ConduitKind.GAS.ordinal()] : 0);
    }

    public ConduitVisualState(int[] tiers, int[] modes, int[] links, int[] endpoints,
                              int gasOffsetFaces, int gasMachineFaces) {
        this(tiers,modes,links,endpoints,gasOffsetFaces,gasMachineFaces,0,
                endpoints.length>ConduitKind.FLUID.ordinal()?endpoints[ConduitKind.FLUID.ordinal()]:0);
    }

    public ConduitVisualState(int[] tiers,int[] modes,int[] links,int[] endpoints,
                              int gasOffsetFaces,int gasMachineFaces,int fluidOffsetFaces,int fluidMachineFaces) {
        this(tiers,modes,links,endpoints,gasOffsetFaces,gasMachineFaces,fluidOffsetFaces,fluidMachineFaces,0);
    }

    public ConduitVisualState(int[] tiers,int[] modes,int[] links,int[] endpoints,
                              int gasOffsetFaces,int gasMachineFaces,int fluidOffsetFaces,int fluidMachineFaces,
                              int electricMachineFaces) {
        this.tiers = new int[ConduitKind.values().length];
        this.modes = new int[Direction.values().length];
        this.links = new int[this.tiers.length];
        this.endpoints = new int[this.tiers.length];
        Arrays.fill(this.tiers, -1);
        int enabled = 0;
        for (Direction face : Direction.values()) {
            int mode = face.ordinal() < modes.length ? modes[face.ordinal()] : SideModeBlockEntity.MODE_BOTH;
            this.modes[face.ordinal()] = SideModeBlockEntity.clampMode(mode);
            if (this.modes[face.ordinal()] != SideModeBlockEntity.MODE_DISABLED) enabled |= bit(face);
        }
        int count = 0;
        for (ConduitKind kind : ConduitKind.values()) {
            int i = kind.ordinal();
            int tier = i < tiers.length ? tiers[i] : -1;
            if (tier < 0 || tier >= ConduitTier.TIERS.size() || !kind.isAvailableFor(ConduitTier.TIERS.get(tier)) || count >= 4) continue;
            this.tiers[i] = tier;
            this.links[i] = (i < links.length ? links[i] : 0) & enabled & 63;
            this.endpoints[i] = (i < endpoints.length ? endpoints[i] : 0) & this.links[i];
            count++;
        }
        this.gasOffsetFaces = (count > 1 ? 63 : gasOffsetFaces) & links(ConduitKind.GAS);
        this.gasMachineFaces = gasMachineFaces & endpoints(ConduitKind.GAS) & ~this.gasOffsetFaces;
        this.fluidOffsetFaces = (count > 1 ? 63 : fluidOffsetFaces) & links(ConduitKind.FLUID);
        this.fluidMachineFaces = fluidMachineFaces & endpoints(ConduitKind.FLUID) & ~this.fluidOffsetFaces;
        this.electricMachineFaces=electricMachineFaces & endpoints(ConduitKind.ELECTRIC);
    }

    public int tier(ConduitKind kind) { return tiers[kind.ordinal()]; }
    public int links(ConduitKind kind) { return links[kind.ordinal()]; }
    public int endpoints(ConduitKind kind) { return endpoints[kind.ordinal()]; }
    public int mode(Direction face) { return modes[face.ordinal()]; }
    public int count() { return (int) Arrays.stream(tiers).filter(t -> t >= 0).count(); }
    public int gasOffsetFaces() { return gasOffsetFaces; }
    public int gasMachineFaces() { return gasMachineFaces; }
    public int electricMachineFaces() { return electricMachineFaces; }
    public int pipeOffsetFaces(ConduitKind kind) { return kind==ConduitKind.GAS?gasOffsetFaces:kind==ConduitKind.FLUID?fluidOffsetFaces:0; }
    public int pipeMachineFaces(ConduitKind kind) { return kind==ConduitKind.GAS?gasMachineFaces:kind==ConduitKind.FLUID?fluidMachineFaces:0; }
    public static int bit(Direction face) { return 1 << face.ordinal(); }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("conduit_tiers", tiers.clone());
        tag.putIntArray("side_modes", modes.clone());
        tag.putIntArray("visual_links", links.clone());
        tag.putIntArray("visual_endpoints", endpoints.clone());
        tag.putInt("visual_gas_offset_faces", gasOffsetFaces);
        tag.putInt("visual_gas_machine_faces", gasMachineFaces);
        tag.putInt("visual_fluid_offset_faces", fluidOffsetFaces);
        tag.putInt("visual_fluid_machine_faces", fluidMachineFaces);
        tag.putInt("visual_electric_machine_faces", electricMachineFaces);
        return tag;
    }

    public static ConduitVisualState read(CompoundTag tag) {
        return new ConduitVisualState(tag.getIntArray("conduit_tiers"), tag.getIntArray("side_modes"),
                tag.getIntArray("visual_links"), tag.getIntArray("visual_endpoints"),
                tag.getInt("visual_gas_offset_faces"), tag.contains("visual_gas_machine_faces")
                    ? tag.getInt("visual_gas_machine_faces") : oldEndpoints(tag,ConduitKind.GAS),
                tag.getInt("visual_fluid_offset_faces"),tag.contains("visual_fluid_machine_faces")
                    ? tag.getInt("visual_fluid_machine_faces") : oldEndpoints(tag,ConduitKind.FLUID),
                tag.getInt("visual_electric_machine_faces"));
    }

    private static int oldEndpoints(CompoundTag tag,ConduitKind kind) {
        int[] old = tag.getIntArray("visual_endpoints");
        return old.length > kind.ordinal() ? old[kind.ordinal()] : 0;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ConduitVisualState state && Arrays.equals(tiers, state.tiers)
                && Arrays.equals(modes, state.modes) && Arrays.equals(links, state.links)
                && Arrays.equals(endpoints, state.endpoints)
                && gasOffsetFaces == state.gasOffsetFaces && gasMachineFaces == state.gasMachineFaces
                && fluidOffsetFaces==state.fluidOffsetFaces && fluidMachineFaces==state.fluidMachineFaces
                && electricMachineFaces==state.electricMachineFaces;
    }

    @Override
    public int hashCode() {
        int hash = Arrays.hashCode(tiers);
        hash = 31 * hash + Arrays.hashCode(modes);
        hash = 31 * hash + Arrays.hashCode(links);
        hash = 31 * hash + Arrays.hashCode(endpoints);
        hash = 31 * hash + gasOffsetFaces;
        hash=31*hash+gasMachineFaces;hash=31*hash+fluidOffsetFaces;
        hash=31*hash+fluidMachineFaces;
        return 31*hash+electricMachineFaces;
    }
}
