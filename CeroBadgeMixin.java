package gg.cero.client.mixin;

import gg.cero.client.CeroPresence;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class CeroBadgeMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void cero$badge(CallbackInfoReturnable<Text> cir) {
        if (CeroPresence.isRuby(((PlayerEntity) (Object) this).getUuid())) {
            cir.setReturnValue(Text.empty().append(cir.getReturnValue())
                    .append(Text.literal(" ◆").formatted(Formatting.RED)));
        }
    }
}
