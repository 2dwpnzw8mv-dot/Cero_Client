package gg.cero.client.mixin;

import gg.cero.client.CeroPresence;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class CeroNameTagMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void ruby$markRUBYNameTag(Entity entity, CallbackInfoReturnable<Text> cir) {
        if (!(entity instanceof PlayerEntity player) || !CeroPresence.isRuby(player.getUuid())) return;
        Text name = cir.getReturnValue();
        if (name != null) {
            cir.setReturnValue(name.copy().append(
                    Text.literal(" ◆").formatted(Formatting.RED, Formatting.BOLD)
            ));
        }
    }
}
