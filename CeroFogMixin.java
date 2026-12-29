package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_758;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.joml.Vector4f;

@Mixin(class_758.class)
public abstract class CeroFogMixin {
    @Shadow private static boolean fogEnabled;

    @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At("HEAD"))
    private void ruby$setFogState(class_4184 camera, int viewDistance, class_9779 tickCounter,
            float skyDarkness, class_638 world, CallbackInfoReturnable<Vector4f> cir) {
        fogEnabled = !CeroConfig.noFog;
    }
}
