package dev.temirlan.viewmodelplus.mixin;

import dev.temirlan.viewmodelplus.config.ViewModelConfig;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void viewmodelplus$applyViewModel(
            AbstractClientPlayer player,
            float partialTick,
            float pitch,
            InteractionHand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int packedLight,
            CallbackInfo ci
    ) {
        if (item.isEmpty()) return;

        ViewModelConfig config = ViewModelConfig.get();
        boolean main = hand == InteractionHand.MAIN_HAND;
        ViewModelConfig.Hand settings = main ? config.mainHand : config.offHand;

        poseStack.translate(settings.x, settings.y, settings.z);
        poseStack.scale((float) settings.scale, (float) settings.scale, (float) settings.scale);

        // Custom ViewModel feature: Sway Pulse — smooth idle oscillation.
        if (config.swayPulse) {
            float time = player.tickCount + partialTick;
            float strength = config.pulseStrength;
            float sway = Mth.sin(time * 0.075f) * strength;
            float pulse = Mth.sin(time * 0.11f) * strength * 0.012f;
            poseStack.translate(0.0, pulse, 0.0);
            poseStack.mulPose(Axis.YP.rotationDegrees(sway * 1.8f));
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.cos(time * 0.06f) * strength * 1.2f));
        }
    }
}
