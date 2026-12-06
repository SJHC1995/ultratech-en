package com.halfsword.ultratech.integration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.Map;

/** Tracks per-team domain stability without treating magic as a reagent item. */
public final class ArcaneResourceLedger extends SavedData {
    private static final String DATA_NAME = "ultratech_arcane_resource_ledger";
    private final Map<String, DomainState> teams = new LinkedHashMap<>();

    public static ArcaneResourceLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(ArcaneResourceLedger::load, ArcaneResourceLedger::new, DATA_NAME);
    }

    public static ArcaneResourceLedger load(CompoundTag root) {
        ArcaneResourceLedger ledger = new ArcaneResourceLedger();
        ListTag teams = root.getList("teams", Tag.TAG_COMPOUND);
        for (int index = 0; index < teams.size(); index++) {
            CompoundTag tag = teams.getCompound(index);
            ledger.teams.put(tag.getString("team"), DomainState.load(tag));
        }
        return ledger;
    }

    public DomainState team(String key) {
        return teams.computeIfAbsent(key == null || key.isBlank() ? "solo" : key, ignored -> new DomainState());
    }

    @Override
    public CompoundTag save(CompoundTag root) {
        ListTag list = new ListTag();
        teams.forEach((key, value) -> {
            CompoundTag tag = value.save();
            tag.putString("team", key);
            list.add(tag);
        });
        root.put("teams", list);
        return root;
    }

    public static final class DomainState {
        private int botanicStability = 100;
        private int hematicStability = 100;
        private int draconicStability = 100;

        public int stability(Domain domain) {
            return switch (domain) {
                case BOTANIC -> botanicStability;
                case HEMATIC -> hematicStability;
                case DRACONIC -> draconicStability;
            };
        }

        public boolean consume(Domain domain, int amount) {
            int value = stability(domain);
            if (value < Math.max(0, amount)) return false;
            set(domain, value - Math.max(0, amount));
            return true;
        }

        public void restore(Domain domain, int amount) {
            set(domain, Math.min(100, stability(domain) + Math.max(0, amount)));
        }

        private void set(Domain domain, int value) {
            switch (domain) {
                case BOTANIC -> botanicStability = Math.max(0, Math.min(100, value));
                case HEMATIC -> hematicStability = Math.max(0, Math.min(100, value));
                case DRACONIC -> draconicStability = Math.max(0, Math.min(100, value));
            }
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("botanic", botanicStability);
            tag.putInt("hematic", hematicStability);
            tag.putInt("draconic", draconicStability);
            return tag;
        }

        private static DomainState load(CompoundTag tag) {
            DomainState state = new DomainState();
            state.botanicStability = Math.max(0, Math.min(100, tag.getInt("botanic")));
            state.hematicStability = Math.max(0, Math.min(100, tag.getInt("hematic")));
            state.draconicStability = Math.max(0, Math.min(100, tag.getInt("draconic")));
            return state;
        }
    }

    public enum Domain {
        BOTANIC,
        HEMATIC,
        DRACONIC
    }
}
