package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public abstract class CeroSoundMixin {
    private static boolean ruby$isCaveAmbience(SoundInstance sound) {
        return CeroConfig.removeCaveAmbience && sound != null
                && sound.getId().getPath().startsWith("ambient.cave");
    }

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;",
            at = @At("HEAD"), cancellable = true)
    private void ruby$filterCaveAmbience(SoundInstance sound, CallbackInfoReturnable<SoundSystem.PlayResult> cir) {
        if (ruby$isCaveAmbience(sound)) cir.setReturnValue(null);
    }

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V", at = @At("HEAD"), cancellable = true)
    private void ruby$filterDelayedCaveAmbience(SoundInstance sound, int delay, CallbackInfo ci) {
        if (ruby$isCaveAmbience(sound)) ci.cancel();
    }
}
