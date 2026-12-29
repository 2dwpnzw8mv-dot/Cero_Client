package gg.cero.client.mixin;

import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntryListWidget.class)
public abstract class CeroThemeListMixin {
    @Inject(method = "drawMenuListBackground", at = @At("HEAD"), cancellable = true)
    private void cero$list(DrawContext c, CallbackInfo ci) {
        ClickableWidget list = (ClickableWidget) (Object) this;
        c.fill(list.getX(), list.getY(), list.getX() + list.getWidth(), list.getY() + list.getHeight(), 0xB0111217);
        ci.cancel();
    }
}
