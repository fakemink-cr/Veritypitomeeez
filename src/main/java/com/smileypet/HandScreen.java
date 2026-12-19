package com.smileypet;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HandScreen extends Screen {
    private static final String[] LABELS = {"X (вбок)", "Y (вверх)", "Z (ближе)", "Размер"};
    private static final float[] MIN = {-1, -1, -1, 0.2F};
    private static final float[] MAX = {1, 1, 1, 2};
    private int hand;

    private final Screen parent;

    public HandScreen(Screen parent) {
        super(Component.literal("ViewModel"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 90;
        addRenderableWidget(Button.builder(Component.literal(hand == 0 ? "Рука: основная" : "Рука: вторая"), b -> {
            hand = 1 - hand;
            rebuildWidgets();
        }).bounds(x, 24, 180, 20).build());

        for (int i = 0; i < 4; i++) addRenderableWidget(new Slider(x, 48 + i * 24, hand, i));

        addRenderableWidget(Button.builder(Component.literal("Сбросить"), b -> {
            float[] v = HandConfig.values[hand];
            v[0] = 0;
            v[1] = 0;
            v[2] = 0;
            v[3] = 1;
            HandConfig.glint[hand] = false;
            rebuildWidgets();
        }).bounds(x, 168, 88, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(x + 92, 168, 88, 20).build());
    }

    // no blur and no darkening, so the hands stay visible while you tune them
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Ui.window(g, width / 2 - 100, 10, 200, 190);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Ui.text(g, font, "ViewModel", width / 2 - Ui.width(font, "ViewModel") / 2, 17, 0xFFFFC83D);
        Ui.text(g, font, "Контур руки: в настройках шейдера", width / 2 - 90, 190, 0xFF6C7289);
    }

    @Override
    public void onClose() {
        HandConfig.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class Slider extends AbstractSliderButton {
        private final int hand;
        private final int index;

        Slider(int x, int y, int hand, int index) {
            super(x, y, 180, 20, Component.empty(),
                    (HandConfig.values[hand][index] - MIN[index]) / (MAX[index] - MIN[index]));
            this.hand = hand;
            this.index = index;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            float v = MIN[index] + (float) value * (MAX[index] - MIN[index]);
            setMessage(Component.literal(LABELS[index] + ": " + String.format(Locale.ROOT, "%.2f", v)));
        }

        @Override
        protected void applyValue() {
            HandConfig.values[hand][index] = MIN[index] + (float) value * (MAX[index] - MIN[index]);
        }
    }
}
