package gg.cero.client.mixin;

import gg.cero.client.CeroTheme;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public abstract class CeroThemeButtonMixin {
    @Inject(method = "drawButton", at = @At("HEAD"), cancellable = true)
    private void cero$button(DrawContext c, CallbackInfo ci) {
        ClickableWidget b = (ClickableWidget) (Object) this;
        boolean lit = b.active && b.isSelected();
        CeroTheme.round(c, b.getX(), b.getY(), b.getWidth(), b.getHeight(),
                lit ? 0xFF4A1824 : b.active ? 0xF01C1D24 : 0x901C1D24);
        if (lit) c.fill(b.getX() + 3, b.getY() + b.getHeight() - 2, b.getX() + b.getWidth() - 3, b.getY() + b.getHeight(), 0xFFFF3B52);
        ci.cancel();
    }
}
