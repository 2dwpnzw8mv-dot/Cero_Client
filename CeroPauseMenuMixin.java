package gg.cero.client.mixin;

import gg.cero.client.CeroUiFeedback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class CeroPauseMenuMixin {
    @Shadow public int width;
    @Shadow public int height;

    @Shadow
    protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T drawableElement);

    @Inject(method = "initWidgets()V", at = @At("TAIL"))
    private void cero$addDisconnectButton(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null) return;

        ButtonWidget disconnect = ButtonWidget.builder(Text.literal("DISCONNECT"), button -> {
            CeroUiFeedback.playClick();
            // Use MinecraftClient's public disconnect API instead of invoking
            // GameMenuScreen's private, version-sensitive disconnect method.
            client.disconnect(Text.literal("Disconnected"));
        }).dimensions(width / 2 - 100, height - 28, 200, 20).build();
        addDrawableChild(disconnect);
    }
}
