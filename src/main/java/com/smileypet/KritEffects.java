package com.smileypet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Blood splash on the mob or player you hit. Client side only. */
public class KritEffects implements ClientModInitializer {
    private static final DustParticleOptions DARK = new DustParticleOptions(0x8A0610, 1.2F);
    private static final DustParticleOptions BRIGHT = new DustParticleOptions(0xD8101C, 1.0F);
    private static final DustParticleOptions MIST = new DustParticleOptions(0xA00812, 0.7F);

    private int age;
    private boolean wasSwinging;
    private LivingEntity target;
    private int attackAge;
    private boolean crit;
    private boolean done;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;
        if (level == null || p == null || mc.isPaused()) {
            target = null;
            return;
        }
        age++;
        if (!Config.on("krit")) return;

        if (p.swinging && !wasSwinging
                && mc.crosshairPickEntity instanceof LivingEntity hit && hit != p && p.distanceTo(hit) < 6.0F) {
            target = hit;
            attackAge = age;
            done = false;
            crit = p.fallDistance > 0.0F && !p.onGround() && !p.onClimbable() && !p.isInWater();
        }
        wasSwinging = p.swinging;

        if (target == null) return;
        if (age - attackAge > 14 || !target.isAlive()) {
            target = null;
        } else if (!done && target.hurtTime > 0) {
            done = true;
            Vec3 away = target.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            splash(mc, target.position(), target.getBbWidth(), target.getBbHeight(), away, crit);
        }
    }

    /** Shows the effect two blocks in front of you, so it can be checked without a fight. */
    public static void test(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (mc.level == null || p == null) return;
        Vec3 look = p.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 base = p.position().add(flat.scale(2.5));
        splash(mc, base, 0.6, 1.8, flat, true);
    }

    private static void splash(Minecraft mc, Vec3 base, double width, double height, Vec3 away, boolean crit) {
        RandomSource r = mc.player.getRandom();
        float amount = Config.num("krit.amount", 1);
        int drops = Math.round((crit ? 38 : 20) * amount);
        for (int i = 0; i < drops; i++) {
            double x = base.x + (r.nextDouble() - 0.5) * width;
            double y = base.y + height * (0.25 + 0.65 * r.nextDouble());
            double z = base.z + (r.nextDouble() - 0.5) * width;
            double speed = 0.12 + 0.3 * r.nextDouble();
            double vx = away.x * speed + r.nextGaussian() * 0.09;
            double vy = 0.08 + 0.28 * r.nextDouble();
            double vz = away.z * speed + r.nextGaussian() * 0.09;
            BlockParticleOption chunk = new BlockParticleOption(ParticleTypes.BLOCK,
                    i % 3 == 0 ? Blocks.NETHER_WART_BLOCK.defaultBlockState() : Blocks.REDSTONE_BLOCK.defaultBlockState());
            Fx.particle(mc, chunk, x, y, z, vx, vy, vz);
            Fx.particle(mc, i % 2 == 0 ? DARK : BRIGHT, x, y, z, vx * 0.6, vy * 0.7, vz * 0.6);
        }
        int mist = Math.round(14 * amount);
        for (int i = 0; i < mist; i++) {
            double x = base.x + (r.nextDouble() - 0.5) * width;
            double y = base.y + height * (0.3 + 0.6 * r.nextDouble());
            double z = base.z + (r.nextDouble() - 0.5) * width;
            Fx.particle(mc, MIST, x, y, z, r.nextGaussian() * 0.04, 0.02 + r.nextDouble() * 0.05, r.nextGaussian() * 0.04);
            if (i % 3 == 0) {
                Fx.particle(mc, ParticleTypes.CRIMSON_SPORE, base.x, base.y + height * 0.6, base.z,
                        r.nextGaussian() * 0.15, 0.05 + r.nextDouble() * 0.1, r.nextGaussian() * 0.15);
            }
        }
        if (crit) {
            for (int i = 0; i < 12; i++) {
                Fx.particle(mc, ParticleTypes.CRIT, base.x, base.y + height * 0.6, base.z,
                        r.nextGaussian() * 0.5, r.nextDouble() * 0.5, r.nextGaussian() * 0.5);
            }
        }
    }
}
