package com.smileypet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Client side only: keeps a hidden night vision effect on the local player. */
public class Fullbright implements ClientModInitializer {
    private boolean added;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null) {
            added = false;
            return;
        }
        if (Config.on("fullbright") || NoBadEffects.recent > 0) {
            MobEffectInstance now = p.getEffect(MobEffects.NIGHT_VISION);
            if (now == null || now.getDuration() < 400) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0, true, false, false));
                added = true;
            }
        } else if (added) {
            p.removeEffect(MobEffects.NIGHT_VISION);
            added = false;
        }
    }
}
