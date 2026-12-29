package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import net.minecraft.class_310;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_312.class)
public abstract class CeroFreelookMouseMixin {
    @Shadow @Final private class_310 client;
    @Unique private float cero$playerYaw;
    @Unique private float cero$playerPitch;

    @Inject(method = "updateMouse(D)V", at = @At("HEAD"))
    private void cero$capturePlayerRotation(double timeDelta, CallbackInfo ci) {
        if (CeroClient.freelookActive && client.field_1724 != null) {
            cero$playerYaw = client.field_1724.method_36454();
            cero$playerPitch = client.field_1724.method_36455();
        }
    }

    @Inject(method = "updateMouse(D)V", at = @At("TAIL"))
    private void cero$keepPlayerRotation(double timeDelta, CallbackInfo ci) {
        if (CeroClient.freelookActive && client.field_1724 != null) {
            float changedYaw = client.field_1724.method_36454();
            float changedPitch = client.field_1724.method_36455();
            CeroClient.freelookYaw += net.minecraft.class_3532.method_15393(changedYaw - cero$playerYaw);
            CeroClient.freelookPitch = net.minecraft.class_3532.method_15363(
                    CeroClient.freelookPitch + (changedPitch - cero$playerPitch), -90.0f, 90.0f);
            client.field_1724.method_36456(cero$playerYaw);
            client.field_1724.method_36457(cero$playerPitch);
        }
    }
}
