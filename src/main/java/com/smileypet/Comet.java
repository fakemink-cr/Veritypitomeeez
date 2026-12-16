package com.smileypet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Client-only visual effects, a few vanilla particles per tick. */
public class Comet implements ClientModInitializer {
    private int age;
    private int airTicks;
    private int ring = -1;
    private boolean wasSwinging;
    private double ringX, ringY, ringZ;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        ClientLevel level = client.level;
        LocalPlayer player = client.player;
        if (level == null || player == null || client.isPaused()) return;
        if (player.isSpectator() || !player.isAlive()) return;
        age++;

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        double dx = x - player.xo;
        double dz = z - player.zo;
        boolean moving = dx * dx + dz * dz > 0.003;
        float yaw = player.getYRot() * Mth.DEG_TO_RAD;

        // 1. twin comets orbiting while you stand still
        if (!moving && player.onGround() && age % 2 == 0) {
            double a = age * 0.18;
            double h = 0.6 + Math.sin(age * 0.07) * 0.5;
            add(level, ParticleTypes.END_ROD, x + Math.cos(a) * 1.1, y + h, z + Math.sin(a) * 1.1, 0);
            add(level, ParticleTypes.SOUL_FIRE_FLAME, x - Math.cos(a) * 1.1, y + 1.2 - h, z - Math.sin(a) * 1.1, 0);
        }

        // 2. glowing footsteps, left and right in turn
        if (moving && player.onGround() && age % 4 == 0) {
            double side = age % 8 == 0 ? 0.22 : -0.22;
            add(level, ParticleTypes.SOUL_FIRE_FLAME,
                    x + Math.cos(yaw) * side, y + 0.05, z + Math.sin(yaw) * side, 0);
        }

        // 3. shockwave ring after a jump or a fall
        if (!player.onGround()) {
            airTicks++;
        } else {
            if (airTicks > 6 && !player.isInWater()) {
                ring = 0;
                ringX = x;
                ringY = y + 0.1;
                ringZ = z;
            }
            airTicks = 0;
        }
        if (ring >= 0) {
            double radius = 0.5 + ring * 0.35;
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                add(level, ParticleTypes.ELECTRIC_SPARK,
                        ringX + Math.cos(a) * radius, ringY, ringZ + Math.sin(a) * radius, 0);
            }
            if (++ring > 4) ring = -1;
        }

        // 4. slash arc on every swing, 5. star burst when you hit a mob
        if (player.swinging && !wasSwinging) {
            for (int i = -5; i <= 5; i++) {
                double a = yaw + i * 0.16;
                add(level, ParticleTypes.WAX_OFF,
                        x - Math.sin(a) * 1.8, y + 1.2 - i * 0.09, z + Math.cos(a) * 1.8, 0);
            }
            Entity hit = client.crosshairPickEntity;
            if (hit != null) {
                for (int i = 0; i < 14; i++) {
                    level.addParticle(ParticleTypes.FIREWORK,
                            hit.getX(), hit.getY() + hit.getBbHeight() * 0.6, hit.getZ(),
                            player.getRandom().nextGaussian() * 0.12,
                            player.getRandom().nextGaussian() * 0.12,
                            player.getRandom().nextGaussian() * 0.12);
                }
            }
        }
        wasSwinging = player.swinging;

        // 6. fireflies around you at night
        long time = level.getDayTime() % 24000L;
        if (time > 13000L && time < 23000L && age % 10 == 0) {
            add(level, ParticleTypes.FIREFLY,
                    x + (player.getRandom().nextDouble() - 0.5) * 10,
                    y + player.getRandom().nextDouble() * 2.5,
                    z + (player.getRandom().nextDouble() - 0.5) * 10, 0);
        }
    }

    private static void add(ClientLevel level, ParticleOptions type, double x, double y, double z, double up) {
        level.addParticle(type, x, y, z, 0, up, 0);
    }
}
