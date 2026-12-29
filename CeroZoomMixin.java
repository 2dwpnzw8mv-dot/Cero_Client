package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_757.class)
public abstract class CeroZoomMixin {
    @Inject(method = "getFov(Lnet/minecraft/client/render/Camera;FZ)F", at = @At("RETURN"), cancellable = true)
    private void cero$applyZoom(class_4184 camera, float tickProgress, boolean changingFov,
                                CallbackInfoReturnable<Float> cir) {
        if (CeroClient.zoomActive && CeroClient.zoomMultiplier > 1.01F) {
            cir.setReturnValue(Math.max(5.0f, cir.getReturnValue() / CeroClient.zoomMultiplier));
        }
    }
}
