package com.smileypet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Realistic blood: small 3D droplets with physics that leave splatters on floors and walls.
 * Everything is drawn by client side display entities, so only you see it.
 */
public class KritEffects implements ClientModInitializer {
    private static final int MAX_BLOBS = 170;
    private static final int MAX_DECALS = 45;
    private static KritEffects instance;
    private static int nextId = -790000;
    private final Map<String, ItemStack> stacks = new HashMap<>();
    private final List<Blob> blobs = new ArrayList<>();

    private ClientLevel world;
    private int age;
    private boolean wasSwinging;
    private LivingEntity target;
    private Vec3 hitPos;
    private int attackAge;
    private boolean crit;
    private boolean done;

    private static final class Blob {
        Display.ItemDisplay entity;
        Vec3 pos;
        Vec3 vel = Vec3.ZERO;
        int age;
        int life;
        boolean decal;
        int dryAt;
        String dryModel;
    }

    @Override
    public void onInitializeClient() {
        instance = this;
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;
        if (level == null || p == null) {
            clearAll();
            world = null;
            return;
        }
        if (mc.isPaused()) return;
        if (world != level) {
            clearAll();
            world = level;
        }
        age++;
        updateBlobs(level);
        if (!Config.on("krit")) return;

        if (p.swinging && !wasSwinging
                && mc.crosshairPickEntity instanceof LivingEntity hit && hit != p && p.distanceTo(hit) < 6.0F) {
            target = hit;
            attackAge = age;
            done = false;
            hitPos = mc.hitResult instanceof EntityHitResult e ? e.getLocation()
                    : hit.position().add(0, hit.getBbHeight() * 0.65, 0);
            crit = p.fallDistance > 0.0F && !p.onGround() && !p.onClimbable() && !p.isInWater();
        }
        wasSwinging = p.swinging;

        if (target == null) return;
        if (age - attackAge > 14 || !target.isAlive()) {
            target = null;
        } else if (!done && (target.hurtTime > 0 || (age - attackAge >= 6 && p.distanceTo(target) < 4.5F))) {
            done = true;
            Vec3 away = target.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            Vec3 at = target.hurtTime > 0 ? hitPos : target.position().add(0, target.getBbHeight() * 0.65, 0);
            splash(level, p.getRandom(), at, away, crit, target.hurtTime > 0 ? 1.0F : 0.6F);
        }
    }

    /** Shows the effect in front of you, so it can be checked without a fight. */
    public static void test(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (instance == null || mc.level == null || p == null) return;
        Vec3 look = p.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 at = p.position().add(flat.scale(2.5)).add(0, 1.2, 0);
        instance.world = mc.level;
        instance.splash(mc.level, p.getRandom(), at, flat, true, 1.0F);
    }

    private void splash(ClientLevel level, RandomSource r, Vec3 at, Vec3 away, boolean crit, float strength) {
        float amount = Config.num("krit.amount", 1) * strength;
        int drops = Math.round((crit ? 26 : 14) * amount);
        for (int i = 0; i < drops; i++) {
            double speed = 0.14 + 0.38 * r.nextDouble();
            Vec3 v = new Vec3(away.x * speed + r.nextGaussian() * 0.10, 0.04 + 0.28 * r.nextDouble(),
                    away.z * speed + r.nextGaussian() * 0.10);
            spawn(level, r.nextInt(3) == 0 ? "blood_b" : "blood_a", at, v, 50 + r.nextInt(30));
        }
        if (crit) {
            for (int i = 0; i < Math.round(8 * amount); i++) {
                Vec3 v = new Vec3(away.x * (0.5 + 0.4 * r.nextDouble()) + r.nextGaussian() * 0.04,
                        0.1 + 0.2 * r.nextDouble(), away.z * (0.5 + 0.4 * r.nextDouble()) + r.nextGaussian() * 0.04);
                spawn(level, "blood_a", at, v, 60);
            }
        }
        int mist = Math.round((crit ? 22 : 12) * amount);
        for (int i = 0; i < mist; i++) {
            Vec3 v = new Vec3(r.nextGaussian() * 0.12 + away.x * 0.1, r.nextDouble() * 0.2,
                    r.nextGaussian() * 0.12 + away.z * 0.1);
            spawn(level, "blood_c", at, v, 10 + r.nextInt(10));
        }
    }

    private void spawn(ClientLevel level, String model, Vec3 pos, Vec3 vel, int life) {
        Blob b = new Blob();
        b.entity = create(level, model, pos);
        b.pos = pos;
        b.vel = vel;
        b.life = life;
        blobs.add(b);
        if (blobs.size() > MAX_BLOBS) removeOldest(false);
    }

    private Display.ItemDisplay create(ClientLevel level, String model, Vec3 pos) {
        Display.ItemDisplay e = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);
        e.setId(nextId--);
        e.setPos(pos.x, pos.y, pos.z);
        ItemStack stack = stacks.computeIfAbsent(model, m -> {
            ItemStack s = new ItemStack(Items.STICK);
            s.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("smileypet", m));
            return s;
        });
        e.getSlot(0).set(stack);
        level.addEntity(e);
        e.setOldPosAndRot();
        return e;
    }

    private void removeOldest(boolean decal) {
        for (Iterator<Blob> it = blobs.iterator(); it.hasNext();) {
            Blob b = it.next();
            if (b.decal == decal) {
                b.entity.discard();
                it.remove();
                return;
            }
        }
    }

    private void clearAll() {
        for (Blob b : blobs) b.entity.discard();
        blobs.clear();
        target = null;
    }

    private static boolean solid(ClientLevel level, Vec3 v) {
        BlockPos bp = BlockPos.containing(v.x, v.y, v.z);
        BlockState state = level.getBlockState(bp);
        return !state.getCollisionShape(level, bp).isEmpty();
    }

    private void updateBlobs(ClientLevel level) {
        for (Iterator<Blob> it = blobs.iterator(); it.hasNext();) {
            Blob b = it.next();
            b.age++;
            if (b.entity.isRemoved()) {
                it.remove();
                continue;
            }
            if (b.decal) {
                if (b.dryModel != null && b.age == b.dryAt) {
                    b.entity.getSlot(0).set(stacks.computeIfAbsent(b.dryModel, m -> {
                        ItemStack s = new ItemStack(Items.STICK);
                        s.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("smileypet", m));
                        return s;
                    }));
                }
                if (b.age > b.life) {
                    b.entity.discard();
                    it.remove();
                }
                continue;
            }
            if (b.age > b.life) {
                b.entity.discard();
                it.remove();
                continue;
            }
            Vec3 next = b.pos.add(b.vel);
            if (solid(level, next)) {
                hit(level, b, next);
                b.entity.discard();
                it.remove();
                continue;
            }
            b.pos = next;
            b.vel = new Vec3(b.vel.x * 0.985, b.vel.y - 0.05, b.vel.z * 0.985);
            b.entity.setPos(next.x, next.y, next.z);
            // stretch the droplet along its flight direction
            double len = b.vel.length();
            if (len > 0.001) {
                b.entity.setYRot((float) Math.toDegrees(Math.atan2(-b.vel.x, b.vel.z)));
                b.entity.setXRot((float) Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, b.vel.y / len)))));
            }
        }
    }

    /** A droplet touched a block: leave a splatter on that surface. */
    private void hit(ClientLevel level, Blob b, Vec3 next) {
        RandomSource r = level.getRandom();
        if (r.nextFloat() > 0.7F || b.life < 30) return;
        Vec3 o = b.pos;
        int shape = r.nextInt(4);
        String fresh = "splat_" + shape + "_fresh";
        String dry = "splat_" + shape + "_dry";
        Vec3 at;
        float yaw;
        float pitch;
        if (solid(level, new Vec3(o.x, next.y, o.z))) {
            if (b.vel.y >= 0) return;
            BlockPos bp = BlockPos.containing(next.x, next.y, next.z);
            VoxelShape shapeAt = level.getBlockState(bp).getCollisionShape(level, bp);
            double top = bp.getY() + shapeAt.max(Direction.Axis.Y);
            at = new Vec3(next.x, top + 0.012 + r.nextDouble() * 0.012, next.z);
            yaw = r.nextFloat() * 360.0F;
            pitch = 0;
        } else if (solid(level, new Vec3(next.x, o.y, o.z))) {
            double sign = b.vel.x > 0 ? -1 : 1;
            double wall = b.vel.x > 0 ? Math.floor(next.x) : Math.floor(next.x) + 1;
            at = new Vec3(wall + sign * (0.012 + r.nextDouble() * 0.012), next.y, o.z);
            yaw = (float) Math.toDegrees(Math.atan2(-sign, 0));
            pitch = 90;
        } else {
            double sign = b.vel.z > 0 ? -1 : 1;
            double wall = b.vel.z > 0 ? Math.floor(next.z) : Math.floor(next.z) + 1;
            at = new Vec3(o.x, next.y, wall + sign * (0.012 + r.nextDouble() * 0.012));
            yaw = (float) Math.toDegrees(Math.atan2(0, sign));
            pitch = 90;
        }
        int decals = 0;
        for (Blob x : blobs) if (x.decal) decals++;
        if (decals >= MAX_DECALS) removeOldest(true);

        Blob d = new Blob();
        d.entity = create(level, fresh, at);
        d.entity.setYRot(yaw);
        d.entity.setXRot(pitch);
        d.entity.setOldPosAndRot();
        d.pos = at;
        d.decal = true;
        d.life = 220 + r.nextInt(160);
        d.dryAt = (int) (d.life * 0.55);
        d.dryModel = dry;
        blobs.add(d);
    }
}
