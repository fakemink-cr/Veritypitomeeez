package dev.temirlan.viewmodelplus;

import dev.temirlan.viewmodelplus.config.ViewModelConfig;
import dev.temirlan.viewmodelplus.gui.ViewModelScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public final class ViewModelPlusClient implements ClientModInitializer {
    public static final String MOD_ID = "viewmodelplus";
    private static KeyMapping openMenuKey;
    private static int particleTicker;

    @Override
    public void onInitializeClient() {
        ViewModelConfig.load();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.viewmodelplus.open_menu",
                GLFW.GLFW_KEY_V,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ViewModelScreen());
                } else if (client.screen instanceof ViewModelScreen) {
                    client.setScreen(null);
                }
            }

            if (client.player != null && client.level != null && ViewModelConfig.get().particles) {
                if (++particleTicker >= 5) {
                    particleTicker = 0;
                    var p = client.player;
                    double angle = p.tickCount * 0.18;
                    double radius = 0.55;
                    double x = p.getX() + Math.cos(angle) * radius;
                    double z = p.getZ() + Math.sin(angle) * radius;
                    client.level.addParticle(ParticleTypes.END_ROD,
                            x, p.getY() + 1.0 + Math.sin(angle * 1.7) * 0.18, z,
                            0.0, 0.015, 0.0);
                }
            }
        });
    }
}
