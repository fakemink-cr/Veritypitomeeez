package com.smileypet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;

public class MyModel implements ClientModInitializer {
    private static final String[] NAMES = {"guy_body", "guy_arm_r", "guy_arm_l", "guy_leg_r", "guy_leg_l"};
    // joint of every part in blocks: right, up, forward
    private static final double[][] JOINTS = {
            {0, 12 / 16.0, 0}, {8 / 16.0, 16 / 16.0, 0}, {-8 / 16.0, 16 / 16.0, 0},
            {4 / 16.0, 6.7 / 16.0, 0}, {-4 / 16.0, 6.7 / 16.0, 0}};

    private final Display.ItemDisplay[] parts = new Display.ItemDisplay[NAMES.length];
    public static boolean active;
    private ClientLevel world;
    private float phase;
    private float swing;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        ClientLevel level = client.level;
        LocalPlayer player = client.player;
        if (level == null || player == null) {
            active = false;
            world = null;
            return;
        }
        if (client.isPaused()) return;

        if (world != level) {
            world = level;
            for (int i = 0; i < parts.length; i++) parts[i] = null;
        }

        boolean realInvisible = player.hasEffect(MobEffects.INVISIBILITY) || player.isSpectator();
        boolean show = Config.on("model") && !client.options.getCameraType().isFirstPerson() && !realInvisible
                && !player.isSleeping() && player.isAlive();

        // hide the normal skin only while our model is on screen
        player.setInvisible(show || realInvisible);
        active = show;

        if (!show) {
            for (int i = 0; i < parts.length; i++) {
                if (parts[i] != null) parts[i].discard();
                parts[i] = null;
            }
            return;
        }

        double dx = player.getX() - player.xo;
        double dz = player.getZ() - player.zo;
        float speed = (float) Math.sqrt(dx * dx + dz * dz);
        swing += (Math.min(speed * 250.0F, 45.0F) - swing) * 0.4F;
        phase += Math.min(speed * 3.0F, 0.9F);
        float step = Mth.sin(phase) * swing * Config.num("model.swing", 1);
        float hit = Mth.sin(player.getAttackAnim(1.0F) * Mth.PI) * 90.0F;
        float[] pitch = {0, step - hit, -step, -step, step};

        float yaw = player.yBodyRot;
        double r = yaw * Mth.DEG_TO_RAD;
        double s = Math.sin(r);
        double c = Math.cos(r);
        double sneak = player.isCrouching() ? 0.2 : 0;

        for (int i = 0; i < parts.length; i++) {
            double right = JOINTS[i][0];
            double px = player.getX() - c * right;
            double py = player.getY() + Config.num("model.height", 0) + JOINTS[i][1] - (i < 3 ? sneak : 0);
            double pz = player.getZ() - s * right;

            Display.ItemDisplay part = parts[i];
            if (part == null || part.isRemoved()) {
                part = spawn(level, i, px, py, pz);
                part.setYRot(yaw);
                part.setXRot(pitch[i]);
                part.setOldPosAndRot();
                parts[i] = part;
            }
            part.setPos(px, py, pz);
            part.setYRot(part.getYRot() + Mth.wrapDegrees(yaw - part.getYRot()));
            part.setXRot(pitch[i]);
        }
    }

    private Display.ItemDisplay spawn(ClientLevel level, int i, double x, double y, double z) {
        Display.ItemDisplay part = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);
        part.setId(-778001 - i); // negative ids never clash with server entities
        part.setPos(x, y, z);

        ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("smileypet", NAMES[i]));
        part.getSlot(0).set(stack);

        level.addEntity(part);
        return part;
    }
}
