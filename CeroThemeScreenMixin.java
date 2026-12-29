package gg.cero.client.mixin;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class CeroThemeScreenMixin {
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void cero$background(DrawContext c, float delta, CallbackInfo ci) {
        c.fillGradient(0, 0, c.getScaledWindowWidth(), c.getScaledWindowHeight(), 0xFF2B0A16, 0xFF09080E);
        ci.cancel();
    }

    @Inject(method = "renderDarkening(Lnet/minecraft/client/gui/DrawContext;IIII)V", at = @At("HEAD"), cancellable = true)
    private void cero$darkening(DrawContext c, int x, int y, int w, int h, CallbackInfo ci) {
        c.fill(x, y, x + w, y + h, 0x8C0D0910);
        ci.cancel();
    }
}
