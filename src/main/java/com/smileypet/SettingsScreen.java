package com.smileypet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private record Option(String key, String label, float min, float max, float def) { }

    private final Screen parent;
    private final String id;

    public SettingsScreen(Screen parent, String id, String name) {
        super(Component.literal(name));
        this.parent = parent;
        this.id = id;
    }

    private List<Option> options() {
        List<Option> list = new ArrayList<>();
        if (id.equals("fthelper")) {
            list.add(new Option("quick.delay", "Возврат, тиков", 2, 15, 4));
        } else if (id.equals("pet")) {
            list.add(new Option("pet.side", "Вбок", -3, 3, 1.2F));
            list.add(new Option("pet.front", "Вперёд", -2, 3, 0.9F));
            list.add(new Option("pet.height", "Высота", 0, 3, 1.2F));
        } else if (id.equals("model")) {
            list.add(new Option("model.height", "Высота", -0.5F, 0.5F, 0));
            list.add(new Option("model.swing", "Размах рук и ног", 0, 2, 1));
        } else {
            float[] pos = PvpHud.defaults(id);
            list.add(new Option(id + ".x", "Положение X", 0, 1, pos[0]));
            list.add(new Option(id + ".y", "Положение Y", 0, 1, pos[1]));
            list.add(new Option(id + ".scale", "Размер", 0.5F, 2, 1));
            if (id.equals("warning")) list.add(new Option("warning.limit", "Предупреждать при %", 5, 50, 15));
        }
        return list;
    }

    private boolean isHud() {
        return !id.equals("fthelper") && !id.equals("pet") && !id.equals("model") && !id.equals("fullbright");
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = 34;
        for (Option o : options()) {
            addRenderableWidget(new Slider(x, y, o));
            y += 23;
        }
        if (isHud()) {
            int color = Math.floorMod((int) Config.num(id + ".color", 0), Ui.COLORS.length);
            addRenderableWidget(Button.builder(Component.literal("Цвет: " + Ui.COLOR_NAMES[color]), b -> {
                Config.set(id + ".color", (color + 1) % Ui.COLORS.length);
                rebuildWidgets();
            }).bounds(x, y, 98, 20).build());
            addRenderableWidget(Button.builder(
                    Component.literal("Фон: " + (Config.on(id + ".bg") ? "вкл" : "выкл")), b -> {
                        Config.toggle(id + ".bg");
                        rebuildWidgets();
                    }).bounds(x + 102, y, 98, 20).build());
            y += 23;
        }
        if (id.equals("fthelper")) {
            String[][] items = {{"quick.eye", "Око Эндера"}, {"quick.scrap", "Незер. лом"}, {"quick.sugar", "Сахар"},
                    {"quick.fire", "Огн. шар"}, {"quick.kelp", "Ламинария"}};
            for (int i = 0; i < items.length; i++) {
                String key = items[i][0];
                addRenderableWidget(Button.builder(
                        Component.literal(items[i][1] + ": " + (Config.on(key) ? "вкл" : "выкл")), b -> {
                            Config.toggle(key);
                            rebuildWidgets();
                        }).bounds(x + (i % 2) * 102, y + (i / 2) * 23, 98, 20).build());
            }
            y += 69;
            addRenderableWidget(Button.builder(Component.literal("Назначить клавиши"),
                    b -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options)))
                    .bounds(x, y, 200, 20).build());
            y += 23;
        }
        addRenderableWidget(Button.builder(Component.literal("Сбросить"), b -> {
            for (Option o : options()) Config.remove(o.key());
            Config.remove(id + ".color");
            Config.remove(id + ".bg");
            rebuildWidgets();
        }).bounds(x, y, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(x + 102, y, 98, 20).build());
    }

    // no blur: the HUD and the world stay visible while you tune them
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Ui.shadow(g, width / 2 - 110, 10, 220, 185, 10);
        Ui.rrect(g, width / 2 - 110, 10, 220, 185, 10, 0xF01B1E2B, 0xF00E1017);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 18, 0xFFFFC83D);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class Slider extends AbstractSliderButton {
        private final Option o;

        Slider(int x, int y, Option o) {
            super(x, y, 200, 20, Component.empty(),
                    Math.max(0, Math.min(1, (Config.num(o.key(), o.def()) - o.min()) / (o.max() - o.min()))));
            this.o = o;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            float v = o.min() + (float) value * (o.max() - o.min());
            setMessage(Component.literal(o.label() + ": " + String.format(Locale.ROOT, "%.2f", v)));
        }

        @Override
        protected void applyValue() {
            Config.set(o.key(), o.min() + (float) value * (o.max() - o.min()));
        }
    }
}
