package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CeroFreelookCameraMixin {
    @Inject(method = "setRotation(FF)V", at = @At("HEAD"))
    private void ruby$updateFreelookInterpolation(float yaw, float pitch, CallbackInfo ci) {
        CeroClient.updateFreelookRenderRotation();
    }

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float cero$freelookYaw(float yaw) {
        return CeroClient.freelookActive ? CeroClient.freelookRenderYaw : yaw;
    }

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float cero$freelookPitch(float pitch) {
        return CeroClient.freelookActive ? CeroClient.freelookRenderPitch : pitch;
    }
}
