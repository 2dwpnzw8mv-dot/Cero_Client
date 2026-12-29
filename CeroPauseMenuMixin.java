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
        // Establish a full RUBY pause-screen surface before Minecraft draws its functional controls.
        context.fillGradient(0, 0, width, height, 0xCC09070B, 0xD910080D);
        int panelW = Math.min(520, Math.max(300, width - 28));
        int panelX = (width - panelW) / 2;
        context.fill(panelX, 10, panelX + panelW, 47, 0xE91B1018);
        context.fill(panelX, 10, panelX + panelW, 12, 0xFFFF394F);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, Text.literal("RUBY CLIENT  /  PAUSED"), width / 2, 23, 0xFFFF6374);
        context.fill(panelX, height - 8, panelX + panelW, height - 6, 0xFF6D1019);
        context.fill(0, 0, width, 3, 0xFFFF394F);
        context.fill(0, 3, Math.min(5, width), height, 0xAA6D1019);
        context.fill(Math.max(0, width - 3), 0, width, height, 0x88701824);
        context.fill(5, height - 3, Math.max(5, width - 3), height, 0xCC6D1019);
        context.fill(5, 3, Math.min(width - 3, 165), 4, 0xBFFF5965);

        // Restyle the real vanilla buttons in-place. Their original click callbacks and
        // accessibility narration remain intact; only their visual surface is replaced.
        var renderer = MinecraftClient.getInstance().textRenderer;
        for (var element : ((GameMenuScreen) (Object) this).children()) {
            if (!(element instanceof ButtonWidget button)) continue;
            int bx = button.getX();
            int by = button.getY();
            int bw = button.getWidth();
            int bh = button.getHeight();
            boolean hovered = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
            int edge = hovered ? 0xFFFF7180 : 0xFF8C2637;
            int face = hovered ? 0xFF49202A : 0xFF21151D;
            context.fill(bx - 3, by - 2, bx + bw + 3, by + bh + 2, edge);
            context.fill(bx - 2, by - 1, bx + bw + 2, by + bh + 1, face);
            context.fill(bx - 2, by - 1, bx + bw + 2, by, 0xFFFF5668);
            context.drawCenteredTextWithShadow(renderer, button.getMessage(), bx + bw / 2, by + (bh - 8) / 2, hovered ? 0xFFFFFFFF : 0xFFF3E8EB);
        }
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
