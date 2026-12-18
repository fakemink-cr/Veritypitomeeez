package com.smileypet;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class InfoScreen extends Screen {
    private static final String[][] MODS = {
            {"Sodium", "быстрый движок отрисовки, даёт больше всего FPS"},
            {"Lithium", "оптимизация игровой логики"},
            {"FerriteCore", "экономит оперативную память"},
            {"Entity Culling", "не рисует мобов за стенами"},
            {"ImmediatelyFast", "ускоряет интерфейс и текст"},
            {"ModernFix", "быстрый запуск и меньше лагов"},
            {"Iris", "шейдеры, работает вместе с Sodium"}};
    private final Screen parent;

    public InfoScreen(Screen parent) {
        super(Component.literal("Моды для FPS"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(width / 2 - 50, 22 + MODS.length * 14 + 40, 100, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        Ui.shadow(g, width / 2 - 140, 10, 280, MODS.length * 14 + 80, 10);
        Ui.rrect(g, width / 2 - 140, 10, 280, MODS.length * 14 + 80, 10, 0xF01B1E2B, 0xF00E1017);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Ui.text(g, font, "Рекомендуемые моды (Fabric 1.21.11)", width / 2 - 125, 20, 0xFFFFC83D);
        for (int i = 0; i < MODS.length; i++) {
            Ui.text(g, font, MODS[i][0], width / 2 - 125, 38 + i * 14, 0xFFFFFFFF);
            Ui.text(g, font, MODS[i][1], width / 2 - 45, 38 + i * 14, 0xFF8A90A8);
        }
        Ui.text(g, font, "Кладутся в папку mods отдельными файлами", width / 2 - 125, 44 + MODS.length * 14, 0xFF6C7289);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
