package gg.cero.client.mixin;

import gg.cero.client.CeroHud;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public abstract class CeroCrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void ruby$replaceVanillaCrosshair(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
        if (CeroHud.shouldReplaceVanillaCrosshair()) {
            ci.cancel();
        }
    }
}
