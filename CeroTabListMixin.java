package gg.cero.client.mixin;

import gg.cero.client.CeroPresence;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public abstract class CeroTabListMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void ruby$markRUBYPlayers(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        if (!CeroPresence.isRuby(entry.getProfile().getId())) return;
        Text name = cir.getReturnValue();
        if (name != null) {
            cir.setReturnValue(Text.literal("◆ ").formatted(Formatting.RED, Formatting.BOLD).append(name));
        }
    }
}
