package com.smileypet;

import java.util.ArrayDeque;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Information only HUD: it never aims, clicks or moves for the player. */
public class PvpHud implements ClientModInitializer {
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
            case "ping" -> new float[] {0.16F, 0.01F};
            case "supplies" -> new float[] {0.01F, 0.12F};
            case "effects" -> new float[] {0.01F, 0.42F};
            case "armor" -> new float[] {0.99F, 0.5F};
            case "warning" -> new float[] {0.5F, 0.68F};
            default -> new float[] {0.01F, 0.97F};
        };
    }

    /** Draws the card of one element and leaves the matrix at its top left corner. */
    private static void begin(GuiGraphics g, String id, int w, int h) {
        float[] def = defaults(id);
        float scale = Config.num(id + ".scale", 1);
        float x = Config.num(id + ".x", def[0]) * (g.guiWidth() - w * scale);
        float y = Config.num(id + ".y", def[1]) * (g.guiHeight() - h * scale);
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        if (Config.on(id + ".bg")) {
            Ui.rrect(g, 0, 0, w, h, 4, 0xC01B1E2B, 0xC00E1017);
            Ui.rrect(g, 3, 4, 2, h - 8, 1, Ui.color(id), Ui.color(id));
        }
    }

    private static void end(GuiGraphics g) {
        g.pose().popMatrix();
    }

    private static void line(GuiGraphics g, Minecraft mc, String id, String s) {
        if (!Config.on(id)) return;
        begin(g, id, Ui.width(mc.font, s) + 14, 16);
        text(g, mc, s, 8, 4, Ui.color(id));
        end(g);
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

        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(p.getUUID());
            if (info != null) ping = info.getLatency();
        }
        line(g, mc, "fps", "FPS " + mc.getFps());
        line(g, mc, "ping", "Пинг " + ping + " мс");

        if (Config.on("supplies")) {
            begin(g, "supplies", 62, 76);
            Item[] items = {Items.GOLDEN_APPLE, Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL, Items.ENDER_EYE};
            for (int i = 0; i < items.length; i++) {
                g.renderItem(new ItemStack(items[i]), 8, 4 + i * 18);
                text(g, mc, "x" + count(p, items[i]), 30, 8 + i * 18, Ui.color("supplies"));
            }
            end(g);
        }

        java.util.List<MobEffectInstance> shown = new java.util.ArrayList<>();
        for (MobEffectInstance e : p.getActiveEffects()) {
            if (Config.on("fullbright") && e.getEffect().is(net.minecraft.world.effect.MobEffects.NIGHT_VISION)) continue;
            shown.add(e);
        }
        if (Config.on("effects") && !shown.isEmpty()) {
            begin(g, "effects", 130, shown.size() * 11 + 8);
            int y = 5;
            for (MobEffectInstance e : shown) {
                String time = "∞";
                if (!e.isInfiniteDuration()) {
                    int s = e.getDuration() / 20;
                    time = s / 60 + ":" + String.format("%02d", s % 60);
                }
                String name = e.getEffect().value().getDisplayName().getString();
                boolean ending = !e.isInfiniteDuration() && e.getDuration() < 200;
                text(g, mc, name + " " + (e.getAmplifier() + 1) + "  " + time, 8, y,
                        ending ? 0xFFFF5555 : Ui.color("effects"));
                y += 11;
            }
            end(g);
        }

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        float limit = Config.num("warning.limit", 15);
        boolean danger = false;
        if (Config.on("armor")) begin(g, "armor", 60, 96);
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = p.getItemBySlot(slots[i]);
            if (stack.isEmpty()) continue;
            if (Config.on("armor")) g.renderItem(stack, 6, 4 + i * 18);
            if (!stack.isDamageableItem()) continue;
            int percent = 100 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
            if (percent <= limit) danger = true;
            if (Config.on("armor")) {
                int color = percent > 50 ? 0xFF55FF55 : percent > limit ? 0xFFFFFF55 : 0xFFFF5555;
                text(g, mc, percent + "%", 28, 8 + i * 18, color);
            }
        }
        if (Config.on("armor")) end(g);
        if (danger) line(g, mc, "warning", "⚠ Скоро сломается!");

        if (Config.on("keys")) {
            begin(g, "keys", 72, 72);
            key(g, mc, mc.options.keyUp, "W", 26, 4, 20);
            key(g, mc, mc.options.keyLeft, "A", 4, 26, 20);
            key(g, mc, mc.options.keyDown, "S", 26, 26, 20);
            key(g, mc, mc.options.keyRight, "D", 48, 26, 20);
            key(g, mc, mc.options.keyAttack, "Л " + left.size(), 4, 48, 31);
            key(g, mc, mc.options.keyUse, "П " + right.size(), 37, 48, 31);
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
        Ui.panel(g, x, y, w, 20, down ? Ui.color("keys") : 0xA0262936);
        Ui.text(g, mc.font, label, x + w / 2 - Ui.width(mc.font, label) / 2, y + 6, down ? 0xFF111111 : 0xFFFFFFFF);
    }

    private static void text(GuiGraphics g, Minecraft mc, String s, int x, int y, int color) {
        Ui.text(g, mc.font, s, x, y, color);
    }
}
