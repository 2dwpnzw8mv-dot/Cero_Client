package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class CeroOverlayMixin {
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void ruby$hideWaterOverlay(MinecraftClient client, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        if (CeroConfig.noWaterOverlay) ci.cancel();
    }

    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void ruby$hideFireOverlay(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
            Sprite sprite, CallbackInfo ci) {
        if (CeroConfig.noLavaOverlay) ci.cancel();
    }
}
