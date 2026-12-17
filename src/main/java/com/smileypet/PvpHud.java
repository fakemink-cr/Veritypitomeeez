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

        // top left: fps, ping, supplies
        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(p.getUUID());
            if (info != null) ping = info.getLatency();
        }
        if (Config.on("fps")) text(g, mc, "FPS: " + mc.getFps(), 4, 4, 0xFFFFFFFF);
        if (Config.on("ping")) text(g, mc, "Пинг: " + ping, 70, 4, 0xFFFFFFFF);
        if (Config.on("supplies")) {
            text(g, mc, "Гэпплы: " + count(p, Items.GOLDEN_APPLE), 4, 16, 0xFFFFD54A);
            text(g, mc, "Тотемы: " + count(p, Items.TOTEM_OF_UNDYING), 4, 28, 0xFF7CFF8A);
            text(g, mc, "Перки: " + count(p, Items.ENDER_PEARL), 4, 40, 0xFF5FE0D0);
        }

        // effect timers
        int y = 56;
        for (MobEffectInstance e : p.getActiveEffects()) {
            if (!Config.on("effects")) break;
            String time = "∞";
            if (!e.isInfiniteDuration()) {
                int s = e.getDuration() / 20;
                time = s / 60 + ":" + String.format("%02d", s % 60);
            }
            String name = e.getEffect().value().getDisplayName().getString();
            text(g, mc, name + " " + (e.getAmplifier() + 1) + "  " + time, 4, y,
                    !e.isInfiniteDuration() && e.getDuration() < 200 ? 0xFFFF5555 : 0xFFDDDDFF);
            y += 11;
        }

        // right side: armor and item in hand with durability
        int x = g.guiWidth() - 52;
        int ay = g.guiHeight() / 2 - 45;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        boolean danger = false;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = p.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                if (Config.on("armor")) g.renderItem(stack, x, ay);
                if (stack.isDamageableItem()) {
                    int percent = 100 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
                    if (percent <= 15) danger = true;
                    int color = percent > 50 ? 0xFF55FF55 : percent > 15 ? 0xFFFFFF55 : 0xFFFF5555;
                    if (Config.on("armor")) text(g, mc, percent + "%", x + 20, ay + 4, color);
                }
            }
            ay += 18;
        }
        if (danger && Config.on("warning")) {
            g.drawCenteredString(mc.font, "СЛОМАЕТСЯ!", g.guiWidth() / 2, g.guiHeight() / 2 + 20, 0xFFFF5555);
        }

        // bottom left: keys and clicks per second
        if (!Config.on("keys")) return;
        int ky = g.guiHeight() - 92;
        key(g, mc, mc.options.keyUp, "W", 26, ky, 20);
        key(g, mc, mc.options.keyLeft, "A", 4, ky + 22, 20);
        key(g, mc, mc.options.keyDown, "S", 26, ky + 22, 20);
        key(g, mc, mc.options.keyRight, "D", 48, ky + 22, 20);
        key(g, mc, mc.options.keyAttack, "ЛКМ " + left.size(), 4, ky + 44, 31);
        key(g, mc, mc.options.keyUse, "ПКМ " + right.size(), 37, ky + 44, 31);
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
        g.fill(x, y, x + w, y + 20, down ? 0xC0FFFFFF : 0x80000000);
        g.drawCenteredString(mc.font, label, x + w / 2, y + 6, down ? 0xFF000000 : 0xFFFFFFFF);
    }

    private static void text(GuiGraphics g, Minecraft mc, String s, int x, int y, int color) {
        g.drawString(mc.font, s, x, y, color);
    }
}
