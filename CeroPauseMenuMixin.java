package gg.cero.client.mixin;

import gg.cero.client.CeroUiFeedback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class CeroPauseMenuMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
    private void ruby$applyMainMenuTheme(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        // Match the RUBY title screen palette without covering or moving vanilla pause controls.
        context.fillGradient(0, 0, width, height, 0x220D0307, 0x3810060A);
        context.fill(0, 0, width, 3, 0xFFFF394F);
        context.fill(0, 3, Math.min(5, width), height, 0xAA6D1019);
        context.fill(Math.max(0, width - 3), 0, width, height, 0x88701824);
        context.fill(5, height - 3, Math.max(5, width - 3), height, 0xCC6D1019);
        context.fill(5, 3, Math.min(width - 3, 165), 4, 0xBFFF5965);
    }

    @Inject(method = "initWidgets()V", at = @At("TAIL"))
    private void cero$addDisconnectButton(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null) return;

        // Add a dedicated bottom action while preserving vanilla's centered button grid.
        ButtonWidget disconnect = ButtonWidget.builder(Text.literal("DISCONNECT"), button -> {
            CeroUiFeedback.playClick();
            client.disconnect(Text.literal("Disconnected"));
        }).dimensions(
                ((gg.cero.client.mixin.CeroScreenAccessor) (Object) this).ruby$getWidth() / 2 - 100,
                ((gg.cero.client.mixin.CeroScreenAccessor) (Object) this).ruby$getHeight() - 28,
                200,
                20
        ).build();

        ((gg.cero.client.mixin.CeroScreenAccessor) (Object) this).ruby$addDrawableChild(disconnect);
    }
}
