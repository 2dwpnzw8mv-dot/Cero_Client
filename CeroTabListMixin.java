package gg.cero.client.mixin;

import gg.cero.client.CeroPresence;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_355;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_355.class)
public abstract class CeroTabListMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void ruby$markRUBYPlayers(class_640 entry, CallbackInfoReturnable<class_2561> cir) {
        if (!CeroPresence.isRuby(entry.method_2966().id())) return;
        class_2561 name = cir.getReturnValue();
        if (name != null) {
            cir.setReturnValue(class_2561.method_43470("◆ ").method_27695(class_124.field_1061, class_124.field_1067).method_10852(name));
        }
    }
}
