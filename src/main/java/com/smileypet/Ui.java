package com.smileypet;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Plain Minecraft style drawing: flat rectangles and the normal pixel font. */
public final class Ui {
    public static final int[] COLORS = {0xFFFFC83D, 0xFF4FD8FF, 0xFF7CFF8A, 0xFFFF6B8A, 0xFFB388FF, 0xFFFFFFFF};
    public static final String[] COLOR_NAMES = {"золотой", "голубой", "зелёный", "розовый", "фиолетовый", "белый"};

    public static int color(String key) {
        int i = (int) Config.num(key + ".color", 0);
        return COLORS[Math.floorMod(i, COLORS.length)];
    }

    public static Component t(String s) {
        return Component.literal(s);
    }

    public static int width(Font font, String s) {
        return font.width(s);
    }

    public static void text(GuiGraphics g, Font font, String s, int x, int y, int color) {
        g.drawString(font, s, x, y, color, true);
    }

    public static int alpha(int color, int a) {
        return (a << 24) | (color & 0xFFFFFF);
    }

    /** Flat rectangle with a vertical gradient (the radius is ignored on purpose). */
    public static void rrect(GuiGraphics g, float x, float y, float w, float h, float r, int top, int bottom) {
        int x1 = Math.round(x);
        int y1 = Math.round(y);
        int x2 = Math.round(x + w);
        int y2 = Math.round(y + h);
        if (x2 <= x1 || y2 <= y1) return;
        if (top == bottom) g.fill(x1, y1, x2, y2, top);
        else g.fillGradient(x1, y1, x2, y2, top, bottom);
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    /** Window in the style of the vanilla tooltip. */
    public static void window(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xF0100010);
        g.fillGradient(x, y, x + 1, y + h, 0x505000FF, 0x5028007F);
        g.fillGradient(x + w - 1, y, x + w, y + h, 0x505000FF, 0x5028007F);
        g.fill(x, y, x + w, y + 1, 0x505000FF);
        g.fill(x, y + h - 1, x + w, y + h, 0x5028007F);
    }

    public static void shadow(GuiGraphics g, float x, float y, float w, float h, float r) {
    }
}
