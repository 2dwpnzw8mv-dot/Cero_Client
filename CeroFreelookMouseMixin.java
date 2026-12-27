package gg.cero.client.mixin;

import gg.cero.client.CeroClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class CeroFreelookMouseMixin {
    @Shadow @Final private MinecraftClient client;
    @Unique private float cero$playerYaw;
    @Unique private float cero$playerPitch;

    @Inject(method = "updateMouse(D)V", at = @At("HEAD"))
    private void cero$capturePlayerRotation(double timeDelta, CallbackInfo ci) {
        if (CeroClient.freelookActive && client.player != null) {
            cero$playerYaw = client.player.getYaw();
            cero$playerPitch = client.player.getPitch();
        }
    }

    @Inject(method = "updateMouse(D)V", at = @At("TAIL"))
    private void cero$keepPlayerRotation(double timeDelta, CallbackInfo ci) {
        if (CeroClient.freelookActive && client.player != null) {
            float changedYaw = client.player.getYaw();
            float changedPitch = client.player.getPitch();
            CeroClient.freelookYaw += net.minecraft.util.math.MathHelper.wrapDegrees(changedYaw - cero$playerYaw);
            CeroClient.freelookPitch = net.minecraft.util.math.MathHelper.clamp(
                    CeroClient.freelookPitch + (changedPitch - cero$playerPitch), -90.0f, 90.0f);
            client.player.setYaw(cero$playerYaw);
            client.player.setPitch(cero$playerPitch);
        }
    }
}
