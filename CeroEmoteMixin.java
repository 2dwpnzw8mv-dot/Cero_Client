package gg.cero.client.mixin;

import gg.cero.client.CeroConfig;
import gg.cero.client.CeroEmotes;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_572;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds animated poses to player models while an emote is active. */
@Mixin(class_572.class)
public abstract class CeroEmoteMixin {
    @Shadow @Final public class_630 field_3398; // head
    @Shadow @Final public class_630 field_3391; // body
    @Shadow @Final public class_630 field_3401; // right arm
    @Shadow @Final public class_630 field_27433; // left arm

    @Inject(method = "setAngles", at = @At("TAIL"))
    private void cero$animateEmote(class_10034 state, CallbackInfo ci) {
        if (!CeroConfig.emotesEnabled || !(state instanceof class_10055 playerState)) return;
        int entityId = playerState.field_53528;
        int emote = CeroEmotes.emoteForEntity(entityId);
        if (emote < 0) return;

        float progress = CeroEmotes.progressForEntity(entityId);
        float phase = progress * (float) (Math.PI * 2.0);
        float fade = Math.min(1.0F, Math.min(progress * 8.0F, (1.0F - progress) * 8.0F));
        float wave = (float) Math.sin(phase * 4.0F);
        switch (emote) {
            case 0 -> { // WAVE
                field_3401.field_3654 = -2.65F + wave * 0.28F * fade;
                field_3401.field_3674 = -0.18F;
                field_3401.field_3675 = -0.12F;
                field_3398.field_3675 = 0.12F * fade;
            }
            case 1 -> { // CHEER
                float bounce = (float) Math.sin(phase * 2.0F) * 0.12F * fade;
                field_3401.field_3654 = -2.9F + bounce;
                field_27433.field_3654 = -2.9F - bounce;
                field_3401.field_3674 = -0.28F;
                field_27433.field_3674 = 0.28F;
            }
            case 2 -> { // DANCE
                float sway = (float) Math.sin(phase * 2.0F);
                field_3401.field_3654 = -1.25F + sway * 0.65F * fade;
                field_27433.field_3654 = -1.25F - sway * 0.65F * fade;
                field_3401.field_3674 = -0.5F - sway * 0.25F;
                field_27433.field_3674 = 0.5F + sway * 0.25F;
                field_3391.field_3675 = sway * 0.24F * fade;
                field_3398.field_3675 = -sway * 0.12F * fade;
            }
            case 3 -> { // HEART
                field_3401.field_3654 = -1.75F;
                field_27433.field_3654 = -1.75F;
                field_3401.field_3674 = -0.48F;
                field_27433.field_3674 = 0.48F;
                field_3398.field_3654 = 0.16F * fade;
            }
            default -> {}
        }
    }
}
