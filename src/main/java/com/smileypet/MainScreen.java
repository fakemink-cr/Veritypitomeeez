package com.smileypet;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

public class MainScreen extends Screen {
    private static final String[][] SWITCHES = {
            {"fps", "FPS"}, {"ping", "Пинг"}, {"supplies", "Счётчики"}, {"effects", "Эффекты"},
            {"armor", "Броня"}, {"warning", "Поломка"}, {"keys", "Клавиши/CPS"}, {"quick", "QuickItems"},
            {"pet", "Питомец"}, {"model", "Моя модель"}};

    public MainScreen() {
        super(Component.literal("SmileyPet: главное меню"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 152;
        for (int i = 0; i < SWITCHES.length; i++) {
            String key = SWITCHES[i][0];
            String label = SWITCHES[i][1] + ": " + (Config.on(key) ? "вкл" : "выкл");
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                Config.toggle(key);
                rebuildWidgets();
            }).bounds(x + (i % 2) * 154, 32 + (i / 2) * 22, 150, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("ViewModel (руки)"),
                b -> minecraft.setScreen(new HandScreen(this))).bounds(x, 148, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Клавиши"),
                b -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options)))
                .bounds(x + 154, 148, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(width / 2 - 75, 174, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 14, 0xFFFFD54A);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
