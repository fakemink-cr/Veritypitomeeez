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

    private static final String[][] OPT_TOGGLES = {
            {"opt.particles", "Мин. частицы"}, {"opt.clouds", "Без облаков"}, {"opt.shadows", "Без теней"},
            {"opt.vsync", "Без VSync"}, {"opt.blend", "Без сглаж. биомов"}, {"opt.entdist", "Дальность мобов"}};
    private static final String[][] QUICK = {{"quick.eye", "Око Эндера"}, {"quick.scrap", "Незер. лом"},
            {"quick.sugar", "Сахар"}, {"quick.fire", "Огн. шар"}, {"quick.kelp", "Ламинария"}};

    private final Screen parent;
    private final String id;
    private int panelH = 185;

    public SettingsScreen(Screen parent, String id, String name) {
        super(Component.literal(name));
        this.parent = parent;
        this.id = id;
    }

    private boolean isHud() {
        return List.of("fps", "ping", "supplies", "effects", "armor", "warning", "keys", "invhud").contains(id);
    }

    private List<Option> options() {
        List<Option> list = new ArrayList<>();
        switch (id) {
            case "fthelper" -> list.add(new Option("quick.delay", "Возврат, тиков", 2, 15, 4));
            case "pet" -> {
                list.add(new Option("pet.side", "Вбок", -3, 3, 1.2F));
                list.add(new Option("pet.front", "Вперёд", -2, 3, 0.9F));
                list.add(new Option("pet.height", "Высота", 0, 3, 1.2F));
            }
            case "model" -> {
                list.add(new Option("model.height", "Высота", -0.5F, 0.5F, 0));
                list.add(new Option("model.swing", "Размах рук и ног", 0, 2, 1));
            }
            case "krit" -> list.add(new Option("krit.amount", "Количество крови", 0.3F, 3, 1));
            case "esp" -> {
                list.add(new Option("esp.time", "Время, секунд", 2, 10, 5));
                list.add(new Option("esp.speed", "Скорость вращения", 0.4F, 3, 1));
                list.add(new Option("esp.radius", "Расстояние до цели", 0.5F, 2, 1));
                list.add(new Option("esp.size", "Размер капель", 0.5F, 2, 1));
            }
            case "swing" -> list.add(new Option("swing.amount", "Сила анимации", 0.3F, 2, 1));
            case "hudstyle" -> {
                list.add(new Option("hud.opacity", "Прозрачность фона", 0.2F, 1, 0.85F));
                list.add(new Option("hud.radius", "Скругление", 0, 8, 5));
                list.add(new Option("hud.scale", "Общий размер", 0.6F, 1.6F, 1));
            }
            case "optimization" -> {
                list.add(new Option("opt.render", "Дальность прорисовки", 4, 24, 8));
                list.add(new Option("opt.sim", "Дальность симуляции", 5, 24, 6));
                list.add(new Option("opt.fps", "Лимит FPS (260 = без)", 30, 260, 260));
            }
            default -> {
                if (isHud()) {
                    float[] pos = PvpHud.defaults(id);
                    list.add(new Option(id + ".x", "Положение X", 0, 1, pos[0]));
                    list.add(new Option(id + ".y", "Положение Y", 0, 1, pos[1]));
                    list.add(new Option(id + ".scale", "Размер", 0.5F, 2, 1));
                    if (id.equals("warning")) list.add(new Option("warning.limit", "Предупреждать при %", 5, 50, 15));
                }
            }
        }
        return list;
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
        if (id.equals("swing")) {
            int mode = Math.round(Config.num("swing.mode", 1));
            mode = Math.floorMod(mode, Swing.NAMES.length);
            int current = mode;
            addRenderableWidget(Button.builder(Component.literal("Анимация: " + Swing.NAMES[current]), b -> {
                Config.set("swing.mode", (current + 1) % Swing.NAMES.length);
                rebuildWidgets();
            }).bounds(x, y, 200, 20).build());
            y += 23;
        }
        if (id.equals("krit")) {
            addRenderableWidget(Button.builder(Component.literal("Проверить эффект"),
                    b -> KritEffects.test(minecraft)).bounds(x, y, 200, 20).build());
            y += 23;
        }
        if (id.equals("fthelper")) {
            y = toggles(QUICK, x, y);
            addRenderableWidget(Button.builder(Component.literal("Назначить клавиши"),
                    b -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options)))
                    .bounds(x, y, 200, 20).build());
            y += 23;
        }
        if (id.equals("optimization")) {
            y = toggles(OPT_TOGGLES, x, y);
            addRenderableWidget(Button.builder(Component.literal("Моды для FPS"),
                    b -> minecraft.setScreen(new InfoScreen(this))).bounds(x, y, 200, 20).build());
            y += 23;
        }
        addRenderableWidget(Button.builder(Component.literal("Сбросить"), b -> {
            for (Option o : options()) Config.remove(o.key());
            Config.remove(id + ".color");
            Config.remove(id + ".mode");
            Config.remove(id + ".bg");
            rebuildWidgets();
        }).bounds(x, y, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(x + 102, y, 98, 20).build());
        panelH = y + 20;
    }

    private int toggles(String[][] items, int x, int y) {
        for (int i = 0; i < items.length; i++) {
            String key = items[i][0];
            addRenderableWidget(Button.builder(
                    Component.literal(items[i][1] + ": " + (Config.on(key) ? "вкл" : "выкл")), b -> {
                        Config.toggle(key);
                        rebuildWidgets();
                    }).bounds(x + (i % 2) * 102, y + (i / 2) * 23, 98, 20).build());
        }
        return y + ((items.length + 1) / 2) * 23;
    }

    // no blur: the HUD and the world stay visible while you tune them
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Ui.window(g, width / 2 - 110, 10, 220, panelH);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        Ui.text(g, font, title.getString(), width / 2 - Ui.width(font, title.getString()) / 2, 18, 0xFFFFC83D);
    }

    @Override
    public void onClose() {
        Config.save();
        if (id.equals("optimization") && Config.on("optimization")) Optimizer.apply(minecraft);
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
