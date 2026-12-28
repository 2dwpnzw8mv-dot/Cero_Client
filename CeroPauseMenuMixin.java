package gg.cero.client.mixin;

import gg.cero.client.CeroUiFeedback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class CeroPauseMenuMixin {
    @Inject(method = "initWidgets()V", at = @At("TAIL"))
    private void cero$addDisconnectButton(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null) return;

        ButtonWidget disconnect = ButtonWidget.builder(Text.literal("DISCONNECT"), button -> {
            CeroUiFeedback.playClick();
            client.disconnect(Text.literal("Disconnected"));
        }).dimensions(
                ((CeroScreenAccessor) (Object) this).ruby$getWidth() / 2 - 100,
                ((CeroScreenAccessor) (Object) this).ruby$getHeight() - 28,
                200,
                20
        ).build();

        ((CeroScreenAccessor) (Object) this).ruby$addDrawableChild(disconnect);

        // Keep every pause-menu action aligned with the RUBY menu's left rail.
        for (Element element : ((CeroScreenAccessor) (Object) this).ruby$getChildren()) {
            if (element instanceof ClickableWidget widget) {
                widget.setX(18);
            }
        }
    }
}
