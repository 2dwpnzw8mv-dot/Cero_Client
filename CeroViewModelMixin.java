package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_759.class)
public abstract class CeroViewModelMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void cero$applyViewModel(class_742 player, float tickProgress, float pitch,
            class_1268 hand, float swingProgress, class_1799 item, float equipProgress, class_4587 matrices,
            class_11659 queue, int light, CallbackInfo ci) {
        if (!CeroConfig.viewModelEnabled) return;
        matrices.method_22903();
        matrices.method_46416(CeroConfig.viewModelX, CeroConfig.viewModelY, CeroConfig.viewModelZ);
        float animation = (float) Math.sin(System.nanoTime() / 1_000_000_000.0 * CeroConfig.viewModelAnimationSpeed * 2.0);
        matrices.method_22904(0.0, animation * 0.003, 0.0);
        matrices.method_22905(CeroConfig.viewModelScale, CeroConfig.viewModelScale, CeroConfig.viewModelScale);
    }

    @org.spongepowered.asm.mixin.injection.Inject(method = "renderFirstPersonItem", at = @org.spongepowered.asm.mixin.injection.At("RETURN"))
    private void cero$restoreViewModel(class_742 player, float tickProgress, float pitch,
            class_1268 hand, float swingProgress, class_1799 item, float equipProgress, class_4587 matrices,
            class_11659 queue, int light, CallbackInfo ci) {
        if (CeroConfig.viewModelEnabled) matrices.method_22909();
    }
}
