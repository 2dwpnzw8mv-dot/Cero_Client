package gg.cero.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public abstract class CeroLoadingScreenMixin {
    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void ruby$renderBranding(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        long time = System.currentTimeMillis();
        int red = 0xFFFF394F;
        int panelWidth = Math.min(250, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(12, height - 54);

        context.fill(left - 1, top - 1, left + panelWidth + 1, top + 29, 0xAAFF394F);
        context.fill(left, top, left + panelWidth, top + 28, 0xEE100B12);
        context.fill(left + 9, top + 7, left + 12, top + 21, red);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("RUBY"), left + 19, top + 5, 0xFFFFFFFF);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("CLIENT  •  LOADING"), left + 19, top + 16, 0xFFFF8994);

        int trackLeft = left + 9;
        int trackRight = left + panelWidth - 9;
        int trackY = top + 25;
        context.fill(trackLeft, trackY, trackRight, trackY + 2, 0xFF35151F);
        int span = Math.max(1, trackRight - trackLeft);
        int moving = (int)((time / 8L) % (span + 36)) - 36;
        int start = Math.max(trackLeft, trackLeft + moving);
        int end = Math.min(trackRight, start + 36);
        if (end > start) context.fill(start, trackY, end, trackY + 2, red);
    }
}
