package com.smileypet;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MainScreen extends Screen {
    private static final String[] TABS = {"HUD", "ViewModel", "QuickItems", "Питомец", "Модель"};
    private static final String[][][] CARDS = {
            {{"fps", "FPS"}, {"ping", "Пинг"}, {"supplies", "Расходники"}, {"effects", "Эффекты"},
                    {"armor", "Броня"}, {"warning", "Поломка брони"}, {"keys", "Клавиши и CPS"}},
            {{"viewmodel", "Руки и предмет"}},
            {{"quick.eye", "Око Эндера"}, {"quick.scrap", "Незеритовый лом"}, {"quick.sugar", "Сахар"},
                    {"quick.fire", "Огненный шар"}, {"quick.kelp", "Ламинария"}},
            {{"pet", "Смайлик"}},
            {{"model", "Моя модель"}}};
    private static int tab;

    public MainScreen() {
        super(Component.literal("SmileyPet"));
    }

    private int left() {
        return width / 2 - 165;
    }

    private int top() {
        return height / 2 - 90;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x60000000);
        Ui.panel(g, left(), top(), 330, 180, 0xF0121319);
        Ui.panel(g, left() + 4, top() + 24, 82, 152, 0xFF1A1C25);
        g.fill(left() + 8, top() + 20, left() + 322, top() + 21, 0xFFFFC83D);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(font, "SmileyPet", left() + 10, top() + 8, 0xFFFFC83D);
        g.drawString(font, "ЛКМ вкл/выкл  ПКМ настройки", left() + 100, top() + 8, 0xFF8A8FA3);

        for (int i = 0; i < TABS.length; i++) {
            int y = top() + 30 + i * 24;
            boolean hover = inside(mouseX, mouseY, left() + 8, y, 74, 20);
            Ui.panel(g, left() + 8, y, 74, 20, i == tab ? 0xFF343849 : hover ? 0xFF262936 : 0xFF1A1C25);
            if (i == tab) g.fill(left() + 8, y + 3, left() + 10, y + 17, 0xFFFFC83D);
            g.drawString(font, TABS[i], left() + 15, y + 6, i == tab ? 0xFFFFFFFF : 0xFFAEB3C6);
        }

        for (int i = 0; i < CARDS[tab].length; i++) {
            String key = CARDS[tab][i][0];
            int x = cardX(i);
            int y = cardY(i);
            boolean on = key.equals("viewmodel") || Config.on(key);
            Ui.panel(g, x, y, 114, 32, inside(mouseX, mouseY, x, y, 114, 32) ? 0xFF2D3040 : 0xFF1E202B);
            g.drawString(font, CARDS[tab][i][1], x + 8, y + 6, 0xFFFFFFFF);
            g.drawString(font, on ? "● включено" : "○ выключено", x + 8, y + 18, on ? 0xFF7CFF8A : 0xFF777C90);
        }
    }

    private int cardX(int i) {
        return left() + 92 + (i % 2) * 118;
    }

    private int cardY(int i) {
        return top() + 28 + (i / 2) * 36;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, left() + 8, top() + 30 + i * 24, 74, 20)) {
                tab = i;
                return true;
            }
        }
        for (int i = 0; i < CARDS[tab].length; i++) {
            if (!inside(mx, my, cardX(i), cardY(i), 114, 32)) continue;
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
