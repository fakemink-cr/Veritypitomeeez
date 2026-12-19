package com.smileypet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Two neon blue drops circle on a tilted ring around the mob you hit. Only you can see them. */
public class TargetEsp implements ClientModInitializer {
    private static final float[] SIZES = {0.5F, 0.75F, 1.0F, 1.5F, 2.0F};
    private final Display.ItemDisplay[] drops = new Display.ItemDisplay[2];
    private ClientLevel world;
    private LivingEntity target;
    private int until;
    private int age;
    private int sizeIndex = -1;
    private boolean wasSwinging;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static int closestSize() {
        float wanted = Config.num("esp.size", 1);
        int best = 0;
        for (int i = 1; i < SIZES.length; i++) {
            if (Math.abs(SIZES[i] - wanted) < Math.abs(SIZES[best] - wanted)) best = i;
        }
        return best;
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

        int size = closestSize();
        if (size != sizeIndex) {
            for (int i = 0; i < drops.length; i++) {
                if (drops[i] != null) drops[i].discard();
                drops[i] = null;
            }
            sizeIndex = size;
        }

        // tilted ring that slowly turns around the target
        double speed = 0.17 * Config.num("esp.speed", 1);
        double radius = target.getBbWidth() * 0.5 + 0.3 * Config.num("esp.radius", 1);
        double tilt = 0.75;
        double turn = age * 0.012;
        double ux = Math.cos(turn);
        double uz = Math.sin(turn);
        double wx = -Math.sin(turn) * Math.cos(tilt);
        double wz = Math.cos(turn) * Math.cos(tilt);
        double wy = Math.sin(tilt);
        double cx = target.getX();
        double cy = target.getY() + target.getBbHeight() * 0.55;
        double cz = target.getZ();

        for (int i = 0; i < drops.length; i++) {
            double a = age * speed + i * Math.PI;
            double x = cx + radius * (Math.cos(a) * ux + Math.sin(a) * wx);
            double y = cy + radius * (Math.sin(a) * wy);
            double z = cz + radius * (Math.cos(a) * uz + Math.sin(a) * wz);
            if (drops[i] == null || drops[i].isRemoved()) {
                drops[i] = spawn(level, i, x, y, z);
                drops[i].setOldPosAndRot();
            }
            drops[i].setPos(x, y, z);
            double tx = -Math.sin(a) * ux + Math.cos(a) * wx;
            double tz = -Math.sin(a) * uz + Math.cos(a) * wz;
            drops[i].setYRot((float) Math.toDegrees(Math.atan2(-tx, tz)));
            drops[i].setXRot((float) (Math.cos(a) * wy * 40.0));
            if (age % 2 == 0) {
                Fx.particle(mc, ParticleTypes.SOUL_FIRE_FLAME, x, y - 0.1, z, 0, 0.01, 0);
            }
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
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("smileypet", "drop_" + sizeIndex));
        part.getSlot(0).set(stack);
        level.addEntity(part);
        return part;
    }
}
