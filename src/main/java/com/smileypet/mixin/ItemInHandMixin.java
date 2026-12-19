package com.smileypet.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.smileypet.HandConfig;
import com.smileypet.Swing;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandMixin {
    private static int smileypet$hand(LivingEntity entity, ItemDisplayContext context) {
        boolean left = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        boolean mainLeft = entity.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT;
        return left == mainLeft ? 0 : 1;
    }

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void smileypet$move(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
            PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.pushPose();
        if (!context.firstPerson()) return;
        float[] v = HandConfig.values[smileypet$hand(entity, context)];
        pose.translate(v[0], v[1], v[2]);
        pose.scale(v[3], v[3], v[3]);
    }

    @Inject(method = "applyItemArmAttackTransform", at = @At("HEAD"), cancellable = true, require = 0)
    private void smileypet$swing(PoseStack pose, net.minecraft.world.entity.HumanoidArm arm, float swing,
            CallbackInfo ci) {
        if (Swing.apply(pose, arm == net.minecraft.world.entity.HumanoidArm.RIGHT, swing)) ci.cancel();
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void smileypet$restore(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
            PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
