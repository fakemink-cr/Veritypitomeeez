package com.smileypet;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

/** Replacement of the first person hit animation. t goes from 0 to 1 during one swing. */
public final class Swing {
    public static final String[] NAMES = {"Обычная", "Выпад вперёд", "Удар вбок", "Наклон",
            "Сверху вниз", "Кувырок", "Апперкот", "Маятник"};

    /** Returns true when the vanilla animation must be skipped. */
    public static boolean apply(PoseStack p, boolean right, float t) {
        if (!Config.on("swing")) return false;
        int mode = Math.round(Config.num("swing.mode", 1));
        if (mode <= 0 || mode >= NAMES.length) return false;
        float a = Config.num("swing.amount", 1);
        float side = right ? 1 : -1;
        float g = Mth.sin(Mth.sqrt(t) * (float) Math.PI);
        float f = Mth.sin(t * t * (float) Math.PI);
        switch (mode) {
            case 1 -> {
                p.translate(0, 0, -0.6F * g * a);
                p.mulPose(Axis.XP.rotationDegrees(-12 * g * a));
            }
            case 2 -> {
                p.mulPose(Axis.ZP.rotationDegrees(side * 60 * g * a));
                p.mulPose(Axis.YP.rotationDegrees(side * -35 * f * a));
            }
            case 3 -> {
                p.mulPose(Axis.XP.rotationDegrees(-35 * g * a));
                p.mulPose(Axis.ZP.rotationDegrees(side * -40 * g * a));
            }
            case 4 -> {
                p.translate(0, 0.1F * g * a, -0.2F * g * a);
                p.mulPose(Axis.XP.rotationDegrees(-110 * g * a));
            }
            case 5 -> p.mulPose(Axis.XP.rotationDegrees(-360 * t * a));
            case 6 -> {
                p.translate(0, -0.1F * g * a, -0.3F * g * a);
                p.mulPose(Axis.XP.rotationDegrees(70 * g * a));
            }
            default -> p.mulPose(Axis.ZP.rotationDegrees(side * 50 * Mth.sin(t * (float) Math.PI * 2) * a));
        }
        return true;
    }
}
