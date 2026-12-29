package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies the configured speed to the actual vanilla hand-swing duration. */
@Mixin(class_1309.class)
public abstract class CeroSwingMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void cero$scaleHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
        float speed = CeroConfig.viewModelAnimationSpeed;
        if (!Float.isFinite(speed) || speed <= 0.0F) return;
        int vanillaDuration = cir.getReturnValue();
        cir.setReturnValue(Math.max(1, Math.round(vanillaDuration / speed)));
    }
}
