package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class CeroFullBrightMixin {
    @Inject(method = "getNightVisionStrength", at = @At("HEAD"), cancellable = true)
    private static void cero$fullBright(LivingEntity entity, float tickProgress,
                                        CallbackInfoReturnable<Float> cir) {
        if (CeroConfig.fullBright) cir.setReturnValue(1.0F);
    }
}