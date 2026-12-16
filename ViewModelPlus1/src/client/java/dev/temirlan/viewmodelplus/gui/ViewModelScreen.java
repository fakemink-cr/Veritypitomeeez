package dev.temirlan.viewmodelplus.gui;

import dev.temirlan.viewmodelplus.config.ViewModelConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ViewModelScreen extends Screen {
    private int left;
    private int top;

    public ViewModelScreen() {
        super(Component.literal("ViewModelPlus"));
    }

    @Override
    protected void init() {
        left = this.width / 2 - 150;
        top = this.height / 2 - 105;
        int y = top + 35;
        addHandControls("Main hand", true, y);
        y += 66;
        addHandControls("Off hand", false, y);

        addRenderableWidget(Button.builder(toggleText("Sway Pulse", ViewModelConfig.get().swayPulse),
                b -> {
                    ViewModelConfig.get().swayPulse = !ViewModelConfig.get().swayPulse;
                    ViewModelConfig.save();
                    b.setMessage(toggleText("Sway Pulse", ViewModelConfig.get().swayPulse));
                }).bounds(left, top + 178, 145, 20).build());

        addRenderableWidget(Button.builder(toggleText("Particles", ViewModelConfig.get().particles),
                b -> {
                    ViewModelConfig.get().particles = !ViewModelConfig.get().particles;
                    ViewModelConfig.save();
                    b.setMessage(toggleText("Particles", ViewModelConfig.get().particles));
                }).bounds(left + 155, top + 178, 145, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Opacity: " + percent(ViewModelConfig.get().opacity)),
                b -> {
                    ViewModelConfig.get().opacity -= 0.1f;
                    if (ViewModelConfig.get().opacity < 0.1f) ViewModelConfig.get().opacity = 1.0f;
                    ViewModelConfig.save();
                    b.setMessage(Component.literal("Opacity: " + percent(ViewModelConfig.get().opacity)));
                }).bounds(left, top + 204, 145, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Pulse strength: " + String.format("%.2f", ViewModelConfig.get().pulseStrength)),
                b -> {
                    ViewModelConfig.get().pulseStrength += 0.1f;
                    if (ViewModelConfig.get().pulseStrength > 1.0f) ViewModelConfig.get().pulseStrength = 0.0f;
                    ViewModelConfig.save();
                    b.setMessage(Component.literal("Pulse strength: " + String.format("%.2f", ViewModelConfig.get().pulseStrength)));
                }).bounds(left + 155, top + 204, 145, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 95, top + 232, 110, 20).build());
    }

    private void addHandControls(String label, boolean main, int y) {
        ViewModelConfig.Hand hand = main ? ViewModelConfig.get().mainHand : ViewModelConfig.get().offHand;
        int rowY = y + 12;
        addRenderableWidget(Button.builder(Component.literal(label + " X-"), b -> change(main, 0, -0.05))
                .bounds(left, rowY, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("X+"), b -> change(main, 0, 0.05))
                .bounds(left + 76, rowY, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Y-"), b -> change(main, 1, -0.05))
                .bounds(left + 122, rowY, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Y+"), b -> change(main, 1, 0.05))
                .bounds(left + 168, rowY, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Z-"), b -> change(main, 2, -0.05))
                .bounds(left + 214, rowY, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Z+"), b -> change(main, 2, 0.05))
                .bounds(left + 258, rowY, 42, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Scale -"), b -> scale(main, -0.05))
                .bounds(left + 48, rowY + 24, 90, 18).build());
        addRenderableWidget(Button.builder(Component.literal("Scale +"), b -> scale(main, 0.05))
                .bounds(left + 162, rowY + 24, 90, 18).build());
    }

    private void change(boolean main, int axis, double delta) {
        ViewModelConfig.Hand h = main ? ViewModelConfig.get().mainHand : ViewModelConfig.get().offHand;
        if (axis == 0) h.x = clamp(h.x + delta, -2.0, 2.0);
        if (axis == 1) h.y = clamp(h.y + delta, -2.0, 2.0);
        if (axis == 2) h.z = clamp(h.z + delta, -2.0, 2.0);
        ViewModelConfig.save();
    }

    private void scale(boolean main, double delta) {
        ViewModelConfig.Hand h = main ? ViewModelConfig.get().mainHand : ViewModelConfig.get().offHand;
        h.scale = clamp(h.scale + delta, 0.1, 2.5);
        ViewModelConfig.save();
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int percent(float value) {
        return Math.round(value * 100);
    }

    private static Component toggleText(String name, boolean value) {
        return Component.literal(name + ": " + (value ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, top + 8, 0xFFFFFF);
        graphics.drawString(font, "Main hand offsets / scale", left, top + 35, 0xB0D8FF);
        graphics.drawString(font, "Off hand offsets / scale", left, top + 101, 0xB0D8FF);
        super.render(graphics, mouseX, mouseY, delta);
        ViewModelConfig c = ViewModelConfig.get();
        graphics.drawString(font, String.format("Main: X %.2f  Y %.2f  Z %.2f  Scale %.2f",
                c.mainHand.x, c.mainHand.y, c.mainHand.z, c.mainHand.scale), left, top + 57, 0xFFFFFF);
        graphics.drawString(font, String.format("Off:   X %.2f  Y %.2f  Z %.2f  Scale %.2f",
                c.offHand.x, c.offHand.y, c.offHand.z, c.offHand.scale), left, top + 123, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
