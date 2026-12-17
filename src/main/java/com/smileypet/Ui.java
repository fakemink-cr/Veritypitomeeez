package com.smileypet;

import net.minecraft.client.gui.GuiGraphics;

public final class Ui {
    public static final int[] COLORS = {0xFFFFC83D, 0xFF4FD8FF, 0xFF7CFF8A, 0xFFFF6B8A, 0xFFB388FF, 0xFFFFFFFF};
    public static final String[] COLOR_NAMES = {"золотой", "голубой", "зелёный", "розовый", "фиолетовый", "белый"};

    public static int color(String key) {
        int i = (int) Config.num(key + ".color", 0);
        return COLORS[Math.floorMod(i, COLORS.length)];
    }

    /** Rectangle with softened corners. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
}
