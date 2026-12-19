package com.smileypet.mixin;

import com.smileypet.Swords;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shows the chosen sword style instead of the model of the netherite sword (display only). */
@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "get", at = @At("RETURN"), cancellable = true, require = 0)
    private void smileypet$swordModel(DataComponentType<?> type, CallbackInfoReturnable<Object> cir) {
        if (type == DataComponents.ITEM_MODEL && Swords.active()
                && ((ItemStack) (Object) this).is(Items.NETHERITE_SWORD)) {
            cir.setReturnValue(Swords.model());
        }
    }
}
