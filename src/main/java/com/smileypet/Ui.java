package com.smileypet;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

public final class Ui {
    public static final int[] COLORS = {0xFFFFC83D, 0xFF4FD8FF, 0xFF7CFF8A, 0xFFFF6B8A, 0xFFB388FF, 0xFFFFFFFF};
    public static final String[] COLOR_NAMES = {"золотой", "голубой", "зелёный", "розовый", "фиолетовый", "белый"};
    private static final Style STYLE = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("smileypet", "ui")));
    private static final int SS = 4; // supersampling: one step = 1/4 of a GUI pixel

    public static int color(String key) {
        int i = (int) Config.num(key + ".color", 0);
        return COLORS[Math.floorMod(i, COLORS.length)];
    }

    private static int lerp(int a, int b, double t) {
        int out = 0;
        for (int shift = 24; shift >= 0; shift -= 8) {
            int ca = a >> shift & 255;
            int cb = b >> shift & 255;
            out |= (int) Math.round(ca + (cb - ca) * t) << shift;
        }
        return out;
    }

    /** Smooth rounded rectangle with a vertical gradient. Corners are drawn at 4x resolution. */
    public static void rrect(GuiGraphics g, float x, float y, float w, float h, float r, int top, int bottom) {
        int X = Math.round(x * SS);
        int Y = Math.round(y * SS);
        int W = Math.round(w * SS);
        int H = Math.round(h * SS);
        int R = Math.min(Math.round(r * SS), Math.min(W, H) / 2);
        if (W <= 0 || H <= 0) return;
        g.pose().pushMatrix();
        g.pose().scale(1.0F / SS, 1.0F / SS);
        for (int i = 0; i < R; i++) {
            double dy = R - i - 0.5;
            int inset = (int) Math.ceil(R - Math.sqrt(R * R - dy * dy));
            g.fill(X + inset, Y + i, X + W - inset, Y + i + 1, lerp(top, bottom, (i + 0.5) / H));
            int j = H - 1 - i;
            g.fill(X + inset, Y + j, X + W - inset, Y + j + 1, lerp(top, bottom, (j + 0.5) / H));
        }
        if (H - 2 * R > 0) {
            g.fillGradient(X, Y + R, X + W, Y + H - R, lerp(top, bottom, (double) R / H),
                    lerp(top, bottom, (double) (H - R) / H));
        }
        g.pose().popMatrix();
    }

    public static Component t(String s) {
        return Component.literal(s).withStyle(STYLE);
    }

    public static int width(Font font, String s) {
        return font.width(t(s));
    }

    public static void text(GuiGraphics g, Font font, String s, int x, int y, int color) {
        g.drawString(font, t(s), x, y, color, false);
    }

    public static int alpha(int color, int a) {
        return (a << 24) | (color & 0xFFFFFF);
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, int color) {
        rrect(g, x, y, w, h, 3, color, color);
    }

    /** Soft drop shadow made of a few translucent layers. */
    public static void shadow(GuiGraphics g, float x, float y, float w, float h, float r) {
        for (int i = 6; i >= 1; i--) {
            rrect(g, x - i, y - i + 2, w + 2 * i, h + 2 * i, r + i, 0x0A000000, 0x0A000000);
        }
    }
}
