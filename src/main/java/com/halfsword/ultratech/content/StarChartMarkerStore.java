package com.halfsword.ultratech.content;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

public final class StarChartMarkerStore {
    public static final String ROOT_TAG = "ultratech_star_chart_markers";
    public static final int MAX_MARKERS_PER_BODY = 3;
    public static final int MAX_TEXT_LENGTH = 50;
    public static final String[] COLORS = {"red", "blue", "green", "yellow", "purple", "white"};

    private StarChartMarkerStore() {
    }

    public static CompoundTag copyMarkers(Player player) {
        CompoundTag persistent = player.getPersistentData();
        return persistent.contains(ROOT_TAG, Tag.TAG_COMPOUND) ? persistent.getCompound(ROOT_TAG).copy() : new CompoundTag();
    }

    public static ListTag markersFor(CompoundTag root, String body) {
        if (root.contains(body, Tag.TAG_LIST)) {
            return root.getList(body, Tag.TAG_COMPOUND);
        }
        return new ListTag();
    }

    public static CompoundTag markerAt(CompoundTag root, String body, int slot) {
        ListTag markers = markersFor(root, body);
        if (slot >= 0 && slot < markers.size()) {
            return markers.getCompound(slot);
        }
        return new CompoundTag();
    }

    public static void saveMarker(Player player, String body, int slot, String text, String color) {
        CompoundTag root = player.getPersistentData().getCompound(ROOT_TAG).copy();
        saveMarker(root, body, slot, text, color);
        player.getPersistentData().put(ROOT_TAG, root);
    }

    public static void saveMarker(CompoundTag root, String body, int slot, String text, String color) {
        if (!validBody(body)) {
            return;
        }
        int index = Math.max(0, Math.min(MAX_MARKERS_PER_BODY - 1, slot));
        String cleanText = text == null ? "" : text.strip();
        if (cleanText.length() > MAX_TEXT_LENGTH) {
            cleanText = cleanText.substring(0, MAX_TEXT_LENGTH);
        }
        String cleanColor = validColor(color) ? color : "white";
        ListTag oldList = markersFor(root, body);
        ListTag nextList = new ListTag();
        for (int i = 0; i < MAX_MARKERS_PER_BODY; i++) {
            CompoundTag marker = i < oldList.size() ? oldList.getCompound(i).copy() : new CompoundTag();
            if (i == index) {
                marker = new CompoundTag();
                if (!cleanText.isBlank()) {
                    marker.putString("text", cleanText);
                    marker.putString("color", cleanColor);
                }
            }
            if (marker.contains("text")) {
                nextList.add(marker);
            } else if (i < index) {
                nextList.add(new CompoundTag());
            }
        }
        trimTrailingEmpty(nextList);
        if (nextList.isEmpty()) {
            root.remove(body);
        } else {
            root.put(body, nextList);
        }
    }

    public static boolean validBody(String body) {
        if ("earth".equals(body)) {
            return true;
        }
        for (SpaceBody spaceBody : SpaceBody.IMPLEMENTED) {
            if (spaceBody.chartBody().equals(body)) {
                return true;
            }
        }
        return false;
    }

    public static boolean validColor(String color) {
        for (String allowed : COLORS) {
            if (allowed.equals(color)) {
                return true;
            }
        }
        return false;
    }

    public static int colorArgb(String color) {
        return switch (color) {
            case "red" -> 0xFFFF5A5A;
            case "blue" -> 0xFF5ACDFF;
            case "green" -> 0xFF57D36A;
            case "yellow" -> 0xFFFFD36A;
            case "purple" -> 0xFFC264FF;
            default -> 0xFFEAF2FF;
        };
    }

    private static void trimTrailingEmpty(ListTag list) {
        while (!list.isEmpty() && !list.getCompound(list.size() - 1).contains("text")) {
            list.remove(list.size() - 1);
        }
    }
}
