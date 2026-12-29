package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.class_1058;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4603.class)
public abstract class CeroOverlayMixin {
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void ruby$hideWaterOverlay(class_310 client, class_4587 matrices,
            class_4597 vertexConsumers, CallbackInfo ci) {
        if (CeroConfig.noWaterOverlay) ci.cancel();
    }

    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void ruby$hideFireOverlay(class_4587 matrices, class_4597 vertexConsumers,
            class_1058 sprite, CallbackInfo ci) {
        if (CeroConfig.noLavaOverlay) ci.cancel();
    }
}
