package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.render.Camera;

@Mixin(Camera.class)
public abstract class CeroFreelookCameraMixin {
    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float cero$freelookYaw(float yaw) {
        return CeroClient.freelookActive ? CeroClient.freelookRenderYaw : yaw;
    }

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float cero$freelookPitch(float pitch) {
        return CeroClient.freelookActive ? CeroClient.freelookRenderPitch : pitch;
    }
}
