package com.smileypet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;

/**
 * Client side only: Blindness and Darkness (the Warden effect) are removed from the local player
 * before they can darken the screen. Removing them twice per tick leaves no visible flash.
 */
public class NoBadEffects implements ClientModInitializer {
    /** Ticks left of the automatic extra light after a dark effect was removed. */
    public static int recent;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(this::clean);
        ClientTickEvents.END_CLIENT_TICK.register(this::clean);
    }

    private void clean(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null) {
            recent = 0;
            return;
        }
        if (recent > 0) recent--;
        if (!Config.on("nobad")) return;
        boolean removed = p.removeEffect(MobEffects.BLINDNESS);
        removed |= p.removeEffect(MobEffects.DARKNESS);
        if (removed) recent = 200;
    }
}
