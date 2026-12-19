package com.smileypet;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

/** Lowers only performance related video options. Language, sound, FOV, GUI scale and keys are never touched. */
public final class Optimizer {
    public static void sync(Minecraft mc) {
        if (Config.on("optimization")) apply(mc);
        else restore(mc);
    }

    public static void apply(Minecraft mc) {
        Options o = mc.options;
        if (Config.num("opt.saved", 0) < 1) {
            Config.set("opt.b.render", o.renderDistance().get());
            Config.set("opt.b.sim", o.simulationDistance().get());
            Config.set("opt.b.fps", o.framerateLimit().get());
            Config.set("opt.b.particles", o.particles().get().ordinal());
            Config.set("opt.b.clouds", o.cloudStatus().get().ordinal());
            Config.set("opt.b.shadows", o.entityShadows().get() ? 1 : 0);
            Config.set("opt.b.vsync", o.enableVsync().get() ? 1 : 0);
            Config.set("opt.b.blend", o.biomeBlendRadius().get());
            Config.set("opt.b.entdist", o.entityDistanceScaling().get().floatValue());
            Config.set("opt.saved", 1);
        }
        o.renderDistance().set(Math.round(Config.num("opt.render", 8)));
        o.simulationDistance().set(Math.round(Config.num("opt.sim", 6)));
        o.framerateLimit().set(Math.round(Config.num("opt.fps", 260)));
        if (Config.on("opt.particles")) o.particles().set(ParticleStatus.MINIMAL);
        if (Config.on("opt.clouds")) o.cloudStatus().set(CloudStatus.OFF);
        if (Config.on("opt.shadows")) o.entityShadows().set(false);
        if (Config.on("opt.vsync")) o.enableVsync().set(false);
        if (Config.on("opt.blend")) o.biomeBlendRadius().set(0);
        if (Config.on("opt.entdist")) o.entityDistanceScaling().set(0.5D);
        o.save();
        Config.save();
    }

    public static void restore(Minecraft mc) {
        if (Config.num("opt.saved", 0) < 1) return;
        Options o = mc.options;
        o.renderDistance().set(Math.round(Config.num("opt.b.render", 12)));
        o.simulationDistance().set(Math.round(Config.num("opt.b.sim", 12)));
        o.framerateLimit().set(Math.round(Config.num("opt.b.fps", 120)));
        o.particles().set(ParticleStatus.values()[Math.round(Config.num("opt.b.particles", 0))]);
        o.cloudStatus().set(CloudStatus.values()[Math.round(Config.num("opt.b.clouds", 0))]);
        o.entityShadows().set(Config.num("opt.b.shadows", 1) > 0);
        o.enableVsync().set(Config.num("opt.b.vsync", 1) > 0);
        o.biomeBlendRadius().set(Math.round(Config.num("opt.b.blend", 2)));
        o.entityDistanceScaling().set((double) Config.num("opt.b.entdist", 1));
        Config.set("opt.saved", 0);
        o.save();
        Config.save();
    }
}
