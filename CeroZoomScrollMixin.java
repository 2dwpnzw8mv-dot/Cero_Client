package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class CeroZoomScrollMixin {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "onMouseScroll(JDD)V", at = @At("HEAD"), cancellable = true)
    private void cero$adjustZoom(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (CeroClient.zoomKey != null && CeroClient.zoomKey.isPressed() && client.currentScreen == null && vertical != 0.0) {
            CeroClient.zoomTargetMultiplier = Math.max(1.0f, Math.min(8.0f,
                    CeroClient.zoomTargetMultiplier + (vertical > 0 ? 0.25f : -0.25f)));
            ci.cancel();
        }
    }
}
