package com.smileypet.mixin;

import com.smileypet.MyModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the custom model is shown, the local player's armor is not drawn. */
@Mixin(HumanoidMobRenderer.class)
public class ArmorHideMixin {
    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"), require = 0)
    private static void smileypet$hideArmor(LivingEntity entity, HumanoidRenderState state, float partial,
            ItemModelResolver resolver, CallbackInfo ci) {
        if (MyModel.active && entity == Minecraft.getInstance().player) {
            state.headEquipment = ItemStack.EMPTY;
            state.chestEquipment = ItemStack.EMPTY;
            state.legsEquipment = ItemStack.EMPTY;
            state.feetEquipment = ItemStack.EMPTY;
        }
    }
}
