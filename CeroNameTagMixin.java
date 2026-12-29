package gg.cero.client.mixin;

import gg.cero.client.CeroPresence;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_897.class)
public abstract class CeroNameTagMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void ruby$markRUBYNameTag(class_1297 entity, CallbackInfoReturnable<class_2561> cir) {
        if (!(entity instanceof class_1657 player) || !CeroPresence.isRuby(player.method_5667())) return;
        class_2561 name = cir.getReturnValue();
        if (name != null) {
            cir.setReturnValue(name.method_27661().method_10852(
                    class_2561.method_43470(" ◆").method_27695(class_124.field_1061, class_124.field_1067)
            ));
        }
    }
}
