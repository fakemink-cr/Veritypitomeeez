package com.smileypet;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class HandMenu implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandConfig.load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.smileypet.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("smileypet", "hands"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new MainScreen());
            }
        });
    }
}
