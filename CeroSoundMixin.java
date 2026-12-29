package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import net.minecraft.class_1144;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1144.class)
public abstract class CeroSoundMixin {
    private static boolean ruby$isCaveAmbience(class_1113 sound) {
        return CeroConfig.removeCaveAmbience && sound != null
                && sound.method_4775().method_12832().startsWith("ambient.cave");
    }

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;",
            at = @At("HEAD"), cancellable = true)
    private void ruby$filterCaveAmbience(class_1113 sound, CallbackInfoReturnable<class_1140.class_11518> cir) {
        if (ruby$isCaveAmbience(sound)) cir.setReturnValue(null);
    }

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V", at = @At("HEAD"), cancellable = true)
    private void ruby$filterDelayedCaveAmbience(class_1113 sound, int delay, CallbackInfo ci) {
        if (ruby$isCaveAmbience(sound)) ci.cancel();
    }
}
