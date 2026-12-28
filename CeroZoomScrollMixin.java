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
            int currentStep = Math.round(CeroClient.zoomTargetMultiplier);
            int nextStep = Math.max(1, Math.min(4, currentStep + (vertical > 0 ? 1 : -1)));
            CeroClient.zoomTargetMultiplier = nextStep;
            ci.cancel();
        }
    }
}
