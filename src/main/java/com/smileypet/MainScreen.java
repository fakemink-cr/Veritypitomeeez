package com.smileypet;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MainScreen extends Screen {
    private static final String[] TABS = {"Visual", "Utilities", "PvP"};
    private static final String[] TAB_INFO = {"Внешний вид", "Полезные показатели", "Для боёв"};
    private static final String[][][] CARDS = {
            {{"model", "Моя модель"}, {"pet", "Питомец"}, {"viewmodel", "ViewModel"},
                    {"armor", "Броня"}, {"effects", "Эффекты"}},
            {{"fps", "FPS"}, {"ping", "Пинг"}, {"supplies", "Расходники"}},
            {{"keys", "Клавиши и CPS"}, {"warning", "Поломка брони"}, {"quick.eye", "Око Эндера"},
                    {"quick.scrap", "Незеритовый лом"}, {"quick.sugar", "Сахар"},
                    {"quick.fire", "Огненный шар"}, {"quick.kelp", "Ламинария"}}};
    private static int tab;

    public MainScreen() {
        super(Component.literal("SmileyPet"));
    }

    private int left() {
        return width / 2 - 180;
    }

    private int top() {
        return height / 2 - 100;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta); // blurred world behind the window
        int x = left();
        int y = top();
        Ui.shadow(g, x, y, 360, 200, 10);
        Ui.rrect(g, x, y, 360, 200, 10, 0xF01B1E2B, 0xF00E1017);
        Ui.rrect(g, x + 6, y + 6, 92, 188, 8, 0xFF232736, 0xFF171A25);
        Ui.rrect(g, x + 106, y + 26, 248, 1, 0.5F, 0x00FFC83D, 0xFFFFC83D);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = left();
        int y = top();
        g.drawString(font, "SmileyPet", x + 18, y + 16, 0xFFFFC83D, false);
        g.drawString(font, "v1.0", x + 18, y + 27, 0xFF6C7289, false);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 46 + i * 28;
            boolean active = i == tab;
            boolean hover = inside(mouseX, mouseY, x + 12, ty, 80, 22);
            if (active) Ui.rrect(g, x + 12, ty, 80, 22, 7, 0xFF3A3F57, 0xFF2B2F44);
            else if (hover) Ui.rrect(g, x + 12, ty, 80, 22, 7, 0xFF2A2E40, 0xFF2A2E40);
            if (active) Ui.rrect(g, x + 12, ty + 5, 2.5F, 12, 1.2F, 0xFFFFC83D, 0xFFFFC83D);
            g.drawString(font, TABS[i], x + 24, ty + 7, active ? 0xFFFFFFFF : 0xFF9BA1B8, false);
        }
        g.drawString(font, "Right Shift", x + 18, y + 180, 0xFF565C73, false);

        g.drawString(font, TABS[tab], x + 114, y + 10, 0xFFFFFFFF, false);
        g.drawString(font, TAB_INFO[tab] + "   ·   ЛКМ вкл/выкл   ПКМ настройки", x + 114, y + 19, 0xFF7A8098, false);

        for (int i = 0; i < CARDS[tab].length; i++) {
            String key = CARDS[tab][i][0];
            int cx = cardX(i);
            int cy = cardY(i);
            boolean hover = inside(mouseX, mouseY, cx, cy, 118, 34);
            boolean open = key.equals("viewmodel");
            boolean on = open || Config.on(key);
            Ui.rrect(g, cx, cy, 118, 34, 8, hover ? 0xFF2E3348 : 0xFF252A3B, hover ? 0xFF262A3C : 0xFF1E2230);
            g.drawString(font, CARDS[tab][i][1], cx + 10, cy + 8, 0xFFFFFFFF, false);
            g.drawString(font, open ? "Открыть" : on ? "Включено" : "Выключено", cx + 10, cy + 20,
                    open ? 0xFFFFC83D : on ? 0xFF7CFF8A : 0xFF6C7289, false);
            if (!open) {
                Ui.rrect(g, cx + 88, cy + 11, 24, 12, 6, on ? 0xFF58E27A : 0xFF4A5068, on ? 0xFF2FB955 : 0xFF3A3F55);
                Ui.rrect(g, cx + (on ? 101 : 91), cy + 13, 8, 8, 4, 0xFFFFFFFF, 0xFFE6E8F0);
            }
        }
    }

    private int cardX(int i) {
        return left() + 108 + (i % 2) * 124;
    }

    private int cardY(int i) {
        return top() + 36 + (i / 2) * 40;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, left() + 12, top() + 46 + i * 28, 80, 22)) {
                tab = i;
                return true;
            }
        }
        for (int i = 0; i < CARDS[tab].length; i++) {
            if (!inside(mx, my, cardX(i), cardY(i), 118, 34)) continue;
            String key = CARDS[tab][i][0];
            if (key.equals("viewmodel")) {
                minecraft.setScreen(new HandScreen(this));
            } else if (event.button() == 1) {
                minecraft.setScreen(new SettingsScreen(this, key, CARDS[tab][i][1]));
            } else if (event.button() == 0) {
                Config.toggle(key);
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
