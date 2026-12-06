package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.StarChartMarkerStore;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

public class StarChartMarkerTerminalMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final CompoundTag markerSnapshot;
    private final int exploredBits;

    public StarChartMarkerTerminalMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos(), readMarkers(buffer), buffer.readVarInt());
    }

    public StarChartMarkerTerminalMenu(int containerId, Inventory inventory, BlockPos pos) {
        this(containerId, inventory, pos, StarChartMarkerStore.copyMarkers(inventory.player), exploredBits(inventory.player));
    }

    private StarChartMarkerTerminalMenu(int containerId, Inventory inventory, BlockPos pos, CompoundTag markerSnapshot, int exploredBits) {
        super(ModMenuTypes.STAR_CHART_MARKER_TERMINAL.get(), containerId);
        this.pos = pos;
        this.markerSnapshot = markerSnapshot == null ? new CompoundTag() : markerSnapshot;
        this.exploredBits = exploredBits;
    }

    private static CompoundTag readMarkers(FriendlyByteBuf buffer) {
        CompoundTag tag = buffer.readNbt();
        return tag == null ? new CompoundTag() : tag;
    }

    public static int exploredBits(Player player) {
        int bits = 1;
        if (player instanceof ServerPlayer serverPlayer) {
            PlayerProbeSavedData.ProbeState probe = PlayerProbeSavedData.get(serverPlayer.server).getOrCreate(player.getUUID());
            for (SpaceBody body : SpaceBody.IMPLEMENTED) {
                if (probe.completed(body.index())) {
                    bits |= 1 << (body.index() + 1);
                }
            }
        }
        return bits;
    }

    public static boolean isExplored(Player player, String body) {
        return isExplored(exploredBits(player), body);
    }

    public boolean explored(String body) {
        return isExplored(exploredBits, body);
    }

    public static boolean isExplored(int exploredBits, String body) {
        if ("earth".equals(body)) {
            return true;
        }
        for (SpaceBody spaceBody : SpaceBody.IMPLEMENTED) {
            if (spaceBody.chartBody().equals(body)) {
                return (exploredBits & (1 << (spaceBody.index() + 1))) != 0;
            }
        }
        return false;
    }

    public CompoundTag markers() {
        return markerSnapshot;
    }

    public BlockPos pos() {
        return pos;
    }

    public void updateLocalMarker(String body, int slot, String text, String color) {
        StarChartMarkerStore.saveMarker(markerSnapshot, body, slot, text, color);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(player.level(), pos), player, ModBlocks.STAR_CHART_MARKER_TERMINAL.get());
    }
}
