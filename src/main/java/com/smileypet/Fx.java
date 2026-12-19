package com.smileypet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;

/** Spawns particles directly, so the "particles" video option (Minimal, Decreased) cannot hide them. */
public final class Fx {
    public static void particle(Minecraft mc, ParticleOptions options,
            double x, double y, double z, double vx, double vy, double vz) {
        Particle particle = mc.particleEngine.createParticle(options, x, y, z, vx, vy, vz);
        if (particle != null) mc.particleEngine.add(particle);
    }
}
