package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import net.minecraft.class_1297;
import net.minecraft.class_2394;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_702.class)
public abstract class CeroParticleMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void ruby$blockParticle(class_2394 effect, double x, double y, double z,
            double vx, double vy, double vz, CallbackInfoReturnable<class_703> cir) {
        if (CeroConfig.noParticles) cir.setReturnValue(null);
    }

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void ruby$blockCreatedParticle(class_703 particle, CallbackInfo ci) {
        if (CeroConfig.noParticles) ci.cancel();
    }

    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;)V",
            at = @At("HEAD"), cancellable = true)
    private void ruby$blockEmitter(class_1297 entity, class_2394 effect, CallbackInfo ci) {
        if (CeroConfig.noParticles) ci.cancel();
    }

    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V",
            at = @At("HEAD"), cancellable = true)
    private void ruby$blockEmitterWithAge(class_1297 entity, class_2394 effect, int maxAge, CallbackInfo ci) {
        if (CeroConfig.noParticles) ci.cancel();
    }
}
