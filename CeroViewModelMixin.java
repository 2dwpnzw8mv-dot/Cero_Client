package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class CeroViewModelMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void cero$applyViewModel(AbstractClientPlayerEntity player, float tickProgress, float pitch,
            Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
            OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        if (!CeroConfig.viewModelEnabled) return;
        matrices.push();
        matrices.translate(CeroConfig.viewModelX, CeroConfig.viewModelY, CeroConfig.viewModelZ);
        float animation = (float) Math.sin(System.nanoTime() / 1_000_000_000.0 * CeroConfig.viewModelAnimationSpeed * 2.0);
        matrices.translate(0.0, animation * 0.003, 0.0);
        matrices.scale(CeroConfig.viewModelScale, CeroConfig.viewModelScale, CeroConfig.viewModelScale);
    }

    @org.spongepowered.asm.mixin.injection.Inject(method = "renderFirstPersonItem", at = @org.spongepowered.asm.mixin.injection.At("RETURN"))
    private void cero$restoreViewModel(AbstractClientPlayerEntity player, float tickProgress, float pitch,
            Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
            OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        if (CeroConfig.viewModelEnabled) matrices.pop();
    }
}
