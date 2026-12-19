package com.smileypet;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** One key press: take the item, use it once, put everything back. */
public class QuickItems implements ClientModInitializer {
    private static final String[] IDS = {"eye", "scrap", "sugar", "fire", "kelp"};
    private static final int[] DEFAULTS = {
            GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_G, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N};
    private static final Item[][] ITEMS = {
            {Items.ENDER_EYE}, {Items.NETHERITE_SCRAP}, {Items.SUGAR},
            {Items.FIRE_CHARGE}, {Items.DRIED_KELP, Items.KELP}};

    private final KeyMapping[] keys = new KeyMapping[IDS.length];
    private int wait;
    private int oldSlot;
    private int swappedFrom = -1;
    private int swappedTo;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("smileypet", "items"));
        for (int i = 0; i < IDS.length; i++) {
            keys[i] = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                    "key.smileypet." + IDS[i], InputConstants.Type.KEYSYM, DEFAULTS[i], category));
        }
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.gameMode == null) {
            wait = 0;
            swappedFrom = -1;
            return;
        }
        if (wait > 0) {
            if (--wait == 0) restore(mc, p);
            for (KeyMapping key : keys) while (key.consumeClick()) { }
            return;
        }
        for (int i = 0; i < keys.length; i++) {
            boolean pressed = false;
            while (keys[i].consumeClick()) pressed = true;
            if (pressed && Config.on("fthelper") && Config.on("quick." + IDS[i]) && wait == 0 && mc.screen == null && p.containerMenu == p.inventoryMenu) {
                use(mc, p, ITEMS[i]);
            }
        }
    }

    private void use(Minecraft mc, LocalPlayer p, Item[] wanted) {
        int found = -1;
        for (Item item : wanted) {
            for (int s = 0; s < 36 && found < 0; s++) {
                if (p.getInventory().getItem(s).is(item)) found = s;
            }
        }
        if (found < 0) return;

        oldSlot = p.getInventory().getSelectedSlot();
        swappedFrom = -1;
        if (found < 9) {
            p.getInventory().setSelectedSlot(found);
        } else {
            swappedFrom = found;
            swappedTo = oldSlot;
            mc.gameMode.handleInventoryMouseClick(
                    p.inventoryMenu.containerId, found, oldSlot, ClickType.SWAP, p);
        }
        mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
        p.swing(InteractionHand.MAIN_HAND);
        wait = Math.round(Config.num("quick.delay", 4));
    }

    private void restore(Minecraft mc, LocalPlayer p) {
        if (swappedFrom >= 0) {
            mc.gameMode.handleInventoryMouseClick(
                    p.inventoryMenu.containerId, swappedFrom, swappedTo, ClickType.SWAP, p);
            swappedFrom = -1;
        }
        p.getInventory().setSelectedSlot(oldSlot);
    }
}
