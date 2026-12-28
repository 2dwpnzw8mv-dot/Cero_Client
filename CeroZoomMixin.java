package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class CeroZoomMixin {
    @Inject(method = "getFov(Lnet/minecraft/client/render/Camera;FZ)F", at = @At("RETURN"), cancellable = true)
    private void cero$applyZoom(Camera camera, float tickProgress, boolean changingFov,
                                CallbackInfoReturnable<Float> cir) {
        if (CeroClient.zoomActive && CeroClient.zoomMultiplier > 1.01F) {
            cir.setReturnValue(Math.max(5.0f, cir.getReturnValue() / CeroClient.zoomMultiplier));
        }
    }
}
