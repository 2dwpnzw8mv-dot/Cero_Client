package gg.cero.client.mixin;

import gg.cero.client.CeroLogo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws RUBY branding over Minecraft's initial resource-loading splash.
 * The vanilla render method must run to completion so its reload progress and
 * transition to the title screen continue normally.
 */
@Mixin(SplashOverlay.class)
public abstract class CeroSplashOverlayMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
    private void ruby$drawSplash(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int w = context.getScaledWindowWidth();
        int h = context.getScaledWindowHeight();
        if (w < 1 || h < 1) return;

        long now = System.currentTimeMillis();
        float phase = (now % 1400L) / 1400.0f;
        int accent = 0xFFFF465B;

        // Full-screen overlay preserves the RUBY look while vanilla updates
        // and completes the underlying SplashOverlay lifecycle.
        context.fill(0, 0, w, h, 0xFF09070B);
        context.fill(0, 0, w, 3, accent);
        context.fill(0, h - 3, w, h, 0xFF581522);

        int panelW = Math.min(360, Math.max(220, w - 36));
        int panelH = 112;
        int left = (w - panelW) / 2;
        int top = (h - panelH) / 2;
        context.fill(left, top, left + panelW, top + panelH, 0xE9161018);
        context.fill(left, top, left + panelW, top + 2, accent);
        context.fill(left, top + panelH - 2, left + panelW, top + panelH, 0xFF6E1C2A);

        if (top >= 56) CeroLogo.draw(context, w / 2 - 24, top - 54, 3);

        var renderer = MinecraftClient.getInstance().textRenderer;
        context.drawCenteredTextWithShadow(renderer, Text.literal("RUBY CLIENT"), w / 2, top + 22, 0xFFFF6374);
        context.drawCenteredTextWithShadow(renderer, Text.literal("INITIALIZING YOUR EXPERIENCE"), w / 2, top + 45, 0xFFE9E2E6);
        context.drawCenteredTextWithShadow(renderer, Text.literal("PLEASE WAIT"), w / 2, top + 65, 0xFF9F9299);

        int barW = panelW - 56;
        int barX = left + 28;
        int barY = top + 88;
        context.fill(barX, barY, barX + barW, barY + 4, 0xFF38232B);
        int segment = Math.max(24, barW / 4);
        int segmentX = barX + Math.round((barW - segment) * phase);
        context.fill(segmentX, barY, segmentX + segment, barY + 4, accent);
    }
}
