package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.joml.Vector4f;

@Mixin(FogRenderer.class)
public abstract class CeroFogMixin {
    @Shadow private static boolean fogEnabled;

    @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At("HEAD"))
    private void ruby$setFogState(Camera camera, int viewDistance, RenderTickCounter tickCounter,
            float skyDarkness, ClientWorld world, CallbackInfoReturnable<Vector4f> cir) {
        fogEnabled = !CeroConfig.noFog;
    }
}
