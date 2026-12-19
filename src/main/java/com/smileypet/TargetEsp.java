package com.smileypet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Two glowing drops circle around the mob you hit for a few seconds. Only you can see them. */
public class TargetEsp implements ClientModInitializer {
    private final Display.ItemDisplay[] drops = new Display.ItemDisplay[2];
    private ClientLevel world;
    private LivingEntity target;
    private int until;
    private int age;
    private boolean wasSwinging;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;
        if (level == null || p == null) {
            world = null;
            return;
        }
        if (mc.isPaused()) return;
        if (world != level) {
            world = level;
            clear();
        }
        age++;
        if (!Config.on("esp")) {
            clear();
            return;
        }

        if (p.swinging && !wasSwinging
                && mc.crosshairPickEntity instanceof LivingEntity hit && hit != p && p.distanceTo(hit) < 6.0F) {
            target = hit;
            until = age + Math.round(Config.num("esp.time", 5) * 20);
        }
        wasSwinging = p.swinging;

        if (target == null || age > until || !target.isAlive() || target.isRemoved()) {
            clear();
            return;
        }

        float speed = Config.num("esp.speed", 1);
        double radius = target.getBbWidth() * 0.5 + 0.55 * Config.num("esp.radius", 1);
        for (int i = 0; i < drops.length; i++) {
            double angle = age * 0.16 * speed + i * Math.PI;
            double x = target.getX() + Math.cos(angle) * radius;
            double z = target.getZ() + Math.sin(angle) * radius;
            double y = target.getY() + target.getBbHeight() * 0.55 + Math.sin(age * 0.11 + i * 2.0) * 0.18;
            if (drops[i] == null || drops[i].isRemoved()) {
                drops[i] = spawn(level, i, x, y, z);
                drops[i].setOldPosAndRot();
            }
            drops[i].setPos(x, y, z);
            drops[i].setYRot((float) (-Math.toDegrees(angle)) + 90.0F);
            drops[i].setXRot(Mth.sin(age * 0.2F + i) * 12.0F);
        }
    }

    private void clear() {
        for (int i = 0; i < drops.length; i++) {
            if (drops[i] != null) drops[i].discard();
            drops[i] = null;
        }
        target = null;
    }

    private Display.ItemDisplay spawn(ClientLevel level, int i, double x, double y, double z) {
        Display.ItemDisplay part = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);
        part.setId(-780001 - i);
        part.setPos(x, y, z);
        ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("smileypet", "drop"));
        part.getSlot(0).set(stack);
        level.addEntity(part);
        return part;
    }
}
