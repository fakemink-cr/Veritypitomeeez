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
import net.minecraft.world.phys.Vec3;

public class SmileyPet implements ClientModInitializer {
    private Display.ItemDisplay pet;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        ClientLevel level = client.level;
        LocalPlayer player = client.player;
        if (level == null || player == null) {
            pet = null;
            return;
        }
        if (client.isPaused()) return;

        if (!Config.on("pet")) {
            if (pet != null) pet.discard();
            pet = null;
            return;
        }

        float rad = player.yBodyRot * Mth.DEG_TO_RAD;
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);
        // 1.2 blocks to the right, 0.9 blocks ahead
        Vec3 target = new Vec3(
                player.getX() - cos * Config.num("pet.side", 1.2F) - sin * Config.num("pet.front", 0.9F),
                player.getY() + Config.num("pet.height", 1.2F) + Math.sin(level.getGameTime() * 0.12) * 0.12,
                player.getZ() - sin * Config.num("pet.side", 1.2F) + cos * Config.num("pet.front", 0.9F));

        if (pet == null || pet.level() != level || pet.isRemoved()) {
            spawn(level, target);
        }

        Vec3 now = pet.position();
        Vec3 next = now.distanceTo(target) > 10 ? target : now.lerp(target, 0.2);
        pet.setPos(next.x, next.y, next.z);

        // turn the face towards the player
        float wanted = (float) (Math.atan2(-(player.getX() - next.x), player.getZ() - next.z) * Mth.RAD_TO_DEG);
        pet.setYRot(pet.getYRot() + Mth.wrapDegrees(wanted - pet.getYRot()));
    }

    private void spawn(ClientLevel level, Vec3 at) {
        pet = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);
        pet.setId(-777001); // negative id: never clashes with server entities
        pet.setPos(at.x, at.y, at.z);
        pet.setOldPosAndRot();

        ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("smileypet", "smiley"));
        pet.getSlot(0).set(stack);

        level.addEntity(pet);
    }
}
