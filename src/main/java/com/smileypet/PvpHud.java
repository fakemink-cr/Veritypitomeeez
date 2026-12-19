package com.smileypet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Information only HUD: it never aims, clicks or moves for the player. */
public class PvpHud implements ClientModInitializer {
    private static final int DIM = 0xFF8A90A8;
    private final ArrayDeque<Long> left = new ArrayDeque<>();
    private final ArrayDeque<Long> right = new ArrayDeque<>();
    private boolean leftWas;
    private boolean rightWas;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("smileypet", "pvp_hud"), this::render);
    }

    public static float[] defaults(String id) {
        return switch (id) {
            case "fps" -> new float[] {0.01F, 0.01F};
            case "ping" -> new float[] {0.14F, 0.01F};
            case "supplies" -> new float[] {0.01F, 0.1F};
            case "effects" -> new float[] {0.01F, 0.42F};
            case "armor" -> new float[] {0.99F, 0.45F};
            case "invhud" -> new float[] {0.5F, 0.7F};
            case "warning" -> new float[] {0.5F, 0.68F};
            default -> new float[] {0.01F, 0.97F};
        };
    }

    /** Opens the card of one element; the matrix stays moved until end(). */
    private static void begin(GuiGraphics g, String id, int w, int h, int accent) {
        float[] def = defaults(id);
        float scale = Config.num(id + ".scale", 1) * Config.num("hud.scale", 1);
        float x = Config.num(id + ".x", def[0]) * (g.guiWidth() - w * scale);
        float y = Config.num(id + ".y", def[1]) * (g.guiHeight() - h * scale);
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        if (Config.on(id + ".bg")) {
            float radius = Config.num("hud.radius", 5);
            int a = Math.round(Config.num("hud.opacity", 0.85F) * 255) & 255;
            Ui.rrect(g, -1, -1, w + 2, h + 2, radius + 1, Ui.alpha(accent, 0x80), Ui.alpha(accent, 0x28));
            Ui.rrect(g, 0, 0, w, h, radius, Ui.alpha(0x1D2030, a), Ui.alpha(0x0E1017, a));
        }
    }

    private static void begin(GuiGraphics g, String id, int w, int h) {
        begin(g, id, w, h, Ui.color(id));
    }

    private static void end(GuiGraphics g) {
        g.pose().popMatrix();
    }

    private static int good(float value, float great, float ok, boolean higherIsBetter) {
        boolean top = higherIsBetter ? value >= great : value <= great;
        boolean mid = higherIsBetter ? value >= ok : value <= ok;
        return top ? 0xFF58E27A : mid ? 0xFFFFD54A : 0xFFFF5F5F;
    }

    private void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;

        long now = System.currentTimeMillis();
        boolean l = mc.options.keyAttack.isDown();
        boolean r = mc.options.keyUse.isDown();
        if (l && !leftWas) left.add(now);
        if (r && !rightWas) right.add(now);
        leftWas = l;
        rightWas = r;
        while (!left.isEmpty() && now - left.peek() > 1000) left.poll();
        while (!right.isEmpty() && now - right.peek() > 1000) right.poll();

        if (Config.on("fps")) {
            int fps = mc.getFps();
            int color = good(fps, 100, 50, true);
            String value = String.valueOf(fps);
            begin(g, "fps", 30 + Ui.width(mc.font, "FPS") + Ui.width(mc.font, value), 18);
            Ui.rrect(g, 7, 7, 4, 4, 2, color, color);
            Ui.text(g, mc.font, "FPS", 16, 5, DIM);
            Ui.text(g, mc.font, value, 20 + Ui.width(mc.font, "FPS"), 5, color);
            end(g);
        }

        if (Config.on("ping")) {
            int ping = 0;
            if (mc.getConnection() != null) {
                PlayerInfo info = mc.getConnection().getPlayerInfo(p.getUUID());
                if (info != null) ping = info.getLatency();
            }
            int color = good(ping, 60, 130, false);
            int lit = ping < 60 ? 4 : ping < 100 ? 3 : ping < 160 ? 2 : 1;
            String value = ping + " мс";
            begin(g, "ping", 34 + Ui.width(mc.font, value), 18);
            for (int i = 0; i < 4; i++) {
                int c = i < lit ? color : 0xFF3A3F55;
                Ui.rrect(g, 8 + i * 3.5F, 13 - (i + 1) * 2, 2.5F, (i + 1) * 2, 1, c, c);
            }
            Ui.text(g, mc.font, value, 26, 5, color);
            end(g);
        }

        if (Config.on("supplies")) {
            begin(g, "supplies", 62, 4 * 19 + 6);
            Item[] items = {Items.GOLDEN_APPLE, Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL, Items.ENDER_EYE};
            for (int i = 0; i < items.length; i++) {
                g.renderItem(new ItemStack(items[i]), 6, 5 + i * 19);
                Ui.text(g, mc.font, "x" + count(p, items[i]), 28, 9 + i * 19, Ui.color("supplies"));
            }
            end(g);
        }

        List<MobEffectInstance> shown = new ArrayList<>();
        for (MobEffectInstance e : p.getActiveEffects()) {
            if (Config.on("fullbright") && e.getEffect().is(MobEffects.NIGHT_VISION)) continue;
            shown.add(e);
        }
        if (Config.on("effects") && !shown.isEmpty()) {
            begin(g, "effects", 140, shown.size() * 13 + 8);
            int y = 6;
            for (MobEffectInstance e : shown) {
                String time = "∞";
                if (!e.isInfiniteDuration()) {
                    int s = e.getDuration() / 20;
                    time = s / 60 + ":" + String.format("%02d", s % 60);
                }
                String name = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1);
                boolean ending = !e.isInfiniteDuration() && e.getDuration() < 200;
                Ui.text(g, mc.font, name, 8, y, ending ? 0xFFFF6B6B : Ui.color("effects"));
                Ui.text(g, mc.font, time, 132 - Ui.width(mc.font, time), y, ending ? 0xFFFF6B6B : DIM);
                y += 13;
            }
            end(g);
        }

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        float limit = Config.num("warning.limit", 15);
        boolean danger = false;
        boolean any = false;
        for (EquipmentSlot slot : slots) {
            if (!p.getItemBySlot(slot).isEmpty()) any = true;
        }
        if (Config.on("armor") && any) begin(g, "armor", 78, 5 * 19 + 6);
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = p.getItemBySlot(slots[i]);
            if (stack.isEmpty()) continue;
            int rowY = 5 + i * 19;
            if (Config.on("armor")) g.renderItem(stack, 6, rowY);
            if (!stack.isDamageableItem()) continue;
            int percent = 100 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
            if (percent <= limit) danger = true;
            if (Config.on("armor")) {
                int color = percent > 50 ? 0xFF58E27A : percent > limit ? 0xFFFFD54A : 0xFFFF5F5F;
                Ui.text(g, mc.font, percent + "%", 28, rowY, color);
                Ui.rrect(g, 28, rowY + 11, 44, 3, 1.5F, 0xFF2A2E40, 0xFF2A2E40);
                Ui.rrect(g, 28, rowY + 11, Math.max(3, 44 * percent / 100F), 3, 1.5F, color, color);
            }
        }
        if (Config.on("armor") && any) end(g);

        if (danger && Config.on("warning")) {
            String s = "Скоро сломается!";
            int pulse = 0xA0 + (int) (0x5F * (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 220.0)));
            begin(g, "warning", Ui.width(mc.font, s) + 34, 22, Ui.alpha(0xFF4D4D, pulse));
            Ui.rrect(g, 9, 8, 6, 6, 3, 0xFFFF5F5F, 0xFFFF5F5F);
            Ui.text(g, mc.font, s, 22, 6, 0xFFFF8A8A);
            end(g);
        }

        if (Config.on("invhud")) {
            begin(g, "invhud", 9 * 18 + 8, 3 * 18 + 8);
            for (int i = 0; i < 27; i++) {
                int sx = 4 + (i % 9) * 18;
                int sy = 4 + (i / 9) * 18;
                g.fill(sx, sy, sx + 16, sy + 16, 0x50000000);
                ItemStack stack = p.getInventory().getItem(9 + i);
                if (!stack.isEmpty()) {
                    g.renderItem(stack, sx, sy);
                    g.renderItemDecorations(mc.font, stack, sx, sy);
                }
            }
            end(g);
        }

        if (Config.on("keys")) {
            begin(g, "keys", 76, 76);
            key(g, mc, mc.options.keyUp, "W", 28, 5, 20);
            key(g, mc, mc.options.keyLeft, "A", 5, 28, 20);
            key(g, mc, mc.options.keyDown, "S", 28, 28, 20);
            key(g, mc, mc.options.keyRight, "D", 51, 28, 20);
            key(g, mc, mc.options.keyAttack, "ЛКМ " + left.size(), 5, 51, 32);
            key(g, mc, mc.options.keyUse, "ПКМ " + right.size(), 39, 51, 32);
            end(g);
        }
    }

    private static int count(LocalPlayer p, Item item) {
        int total = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack stack = p.getInventory().getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping key, String label, int x, int y, int w) {
        boolean down = key.isDown();
        int accent = Ui.color("keys");
        if (down) Ui.rrect(g, x - 1, y - 1, w + 2, 22, 6, Ui.alpha(accent, 0x70), Ui.alpha(accent, 0x30));
        Ui.rrect(g, x, y, w, 20, 5, down ? accent : 0xFF2A2E40, down ? Ui.alpha(accent, 0xE0) : 0xFF20232F);
        Ui.text(g, mc.font, label, x + w / 2 - Ui.width(mc.font, label) / 2, y + 5,
                down ? 0xFF14151C : 0xFFE6E8F0);
    }
}
