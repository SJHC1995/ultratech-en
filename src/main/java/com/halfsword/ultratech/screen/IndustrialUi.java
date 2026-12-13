package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.util.IndustrialPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

/** Stateless primitives. Coordinates are GUI units in the caller's current pose. */
final class IndustrialUi {
    static final int WELL = 0xFF10191F, EDGE = 0xFF435562, TEXT = 0xFFE1E8ED, DIM = 0xFFA3B4BF;
    static final int IN = 0xFF7DBDDD, OUT = 0xFF78CEB8, GOLD = 0xFFE5B572;

    private IndustrialUi() {}

    static Component label(String key, Object... args) {
        return Component.translatable("gui.ultratech.instrument." + key, args);
    }

    static void frame(GuiGraphics g, int x, int y, int width, int height, int top, int bottom) {
        g.fill(x, y, x+width, y+height, 0xFF091014);
        g.fill(x+1, y+1, x+width-1, y+height-1, EDGE);
        g.fill(x+2, y+2, x+width-2, y+height-2, 0xFF1D2932);
        g.fill(x+6, y+top, x+width-6, y+bottom, WELL);
        g.fill(x+6, y+top, x+width-6, y+top+1, EDGE);
    }

    static void slots(GuiGraphics g, int x, int y, Iterable<Slot> slots, int center, int inventoryY) {
        for (Slot slot : slots) {
            int sx = x + slot.x, sy = y + slot.y;
            int rim = slot.y >= inventoryY ? EDGE : slot.x < center ? 0xFF48768E : 0xFF467B70;
            g.fill(sx-1, sy-1, sx+17, sy+17, rim);
            g.fill(sx, sy, sx+17, sy+17, 0xFF090F13);
            g.fill(sx, sy, sx+16, sy+16, 0xFF13202A);
        }
    }

    static String fit(Font font, String text, int width) {
        if (font.width(text) <= width) return text;
        int limit = width - font.width("...");
        return limit < 0 ? "" : font.plainSubstrByWidth(text, limit) + "...";
    }

    static void header(GuiGraphics g, Font font, Component title, String state, int left, int right, int y) {
        int color = switch (state) {
            case "running" -> 0xFF000000 | IndustrialPalette.RUNNING;
            case "blocked" -> 0xFF000000 | IndustrialPalette.BLOCKED;
            case "no_power" -> 0xFFEF8979;
            default -> DIM;
        };
        String status = fit(font, label(state).getString(), (right-left)/2);
        int x = right - font.width(status);
        g.drawString(font, status, x, y, color, false);
        g.fill(x-9, y+2, x-5, y+6, color);
        g.drawString(font, fit(font, title.getString(), x-left-16), left, y, TEXT, false);
    }

    static void readout(GuiGraphics g, Font font, Component name, String value, int x, int y, int width, int color) {
        int right = x + width - font.width(value);
        g.drawString(font, fit(font, name.getString(), right-x-6), x, y, TEXT, false);
        g.drawString(font, value, right, y, color, false);
    }

    static int pixels(int amount, int capacity, int extent) {
        if (capacity <= 0 || amount <= 0 || extent <= 0) return 0;
        return (int) Math.max(1L, Math.min(extent, (long) amount * extent / capacity));
    }

    static void energy(GuiGraphics g, Font font, int x, int y, int width, int amount, int capacity) {
        String value = amount + " / " + capacity + " FE";
        int right = x + width - font.width(value);
        int bar = Math.min(88, right - x - 8);
        if (bar > 0) {
            g.fill(x-1, y+2, x+bar+1, y+9, WELL);
            g.fill(x, y+3, x+pixels(amount, capacity, bar), y+8, GOLD);
            for (int i = 1; i < 8; i++) {
                int tick = x + bar*i/8;
                g.fill(tick, y+3, tick+1, y+8, WELL);
            }
        }
        g.drawString(font, value, right, y, GOLD, false);
    }

    /** Tile a 16-unit column from its base. Never leak tint or clipping into the next widget. */
    @SuppressWarnings("deprecation")
    static void fluid(GuiGraphics g, FluidStack fluid, int x, int bottom, int height) {
        if (fluid.isEmpty() || height <= 0) return;
        var extension = IClientFluidTypeExtensions.of(fluid.getFluid());
        var texture = extension.getStillTexture(fluid);
        if (texture == null) return;
        var sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
        int tint = extension.getTintColor(fluid);
        g.enableScissor(x, bottom-height, x+16, bottom);
        try {
            g.setColor(((tint>>16)&255)/255f, ((tint>>8)&255)/255f, (tint&255)/255f, (tint>>>24)/255f);
            for (int offset = 0; offset < height; offset += 16) g.blit(x, bottom-16-offset, 0, 16, 16, sprite);
        } finally {
            g.setColor(1, 1, 1, 1);
            g.disableScissor();
        }
    }
}
