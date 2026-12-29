package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.class_2874;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Overrides the lightmap brightness curve itself. Night-vision strength alone
 * only affects the potion overlay and does not illuminate unlit world geometry.
 */
@Mixin(class_765.class)
public abstract class CeroFullBrightMixin {
    @Inject(method = "getBrightness(Lnet/minecraft/world/dimension/DimensionType;I)F",
            at = @At("HEAD"), cancellable = true)
    private static void cero$fullBright(class_2874 type, int lightLevel,
                                        CallbackInfoReturnable<Float> cir) {
        if (CeroConfig.fullBright) cir.setReturnValue(1.0F);
    }

    @Inject(method = "getBrightness(FI)F", at = @At("HEAD"), cancellable = true)
    private static void cero$fullBright(float ambientLight, int lightLevel,
                                        CallbackInfoReturnable<Float> cir) {
        if (CeroConfig.fullBright) cir.setReturnValue(1.0F);
    }
}
