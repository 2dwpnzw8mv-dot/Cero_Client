package gg.cero.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the RUBY crimson/obsidian theme while leaving vanilla progress UI unobstructed. */
@Mixin(LevelLoadingScreen.class)
public abstract class CeroLoadingScreenMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
    private void ruby$loadingBrand(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        long time = System.currentTimeMillis();

        // Lightweight RUBY loading frame and animated stone-breaking motif.
        context.fillGradient(0, 0, width, 5, 0xFFFF394F, 0xFF711421);
        context.fill(0, 5, 3, Math.max(5, height - 3), 0xAA6D1019);
        context.fill(Math.max(0, width - 3), 5, width, Math.max(5, height - 3), 0xAA6D1019);
        context.fill(3, Math.max(0, height - 3), Math.max(3, width - 3), height, 0xFF260A11);

        int pulse = (int)(Math.sin(time / 260.0) * 2.0);
        context.fill(12, 12, 42 + pulse, 14, 0xFFFF596A);
        context.fill(12, 12, 14, 30, 0xFFFF596A);
        context.fill(Math.max(12, width - 42 - pulse), 12, width - 12, 14, 0xFFFF596A);
        context.fill(width - 14, 12, width - 12, 30, 0xFFFF596A);

        var renderer = MinecraftClient.getInstance().textRenderer;
        context.drawTextWithShadow(renderer, Text.literal("RUBY"), 19, 19, 0xFFFFFFFF);
        context.drawTextWithShadow(renderer, Text.literal("CLIENT"), 52, 19, 0xFFFF596A);

        // A tiny block-cracking animation is drawn with a fixed number of
        // rectangles so it remains cheap even on lower-end machines.
        int centerX = width / 2;
        int centerY = height / 2;
        int blockSize = Math.max(28, Math.min(42, Math.min(width, height) / 12));
        int bx = centerX - blockSize / 2;
        int by = centerY - blockSize / 2;
        int frame = (int)((time / 115L) % 8L);
        context.fill(bx, by, bx + blockSize, by + blockSize, 0xFF55545A);
        context.fill(bx + 3, by + 3, bx + blockSize - 3, by + blockSize - 3, 0xFF77747A);
        context.fill(bx + 5, by + 6, bx + 12, by + 11, 0xFF918C91);
        context.fill(bx + blockSize - 13, by + 8, bx + blockSize - 6, by + 14, 0xFF5D5A60);
        context.fill(bx + 7, by + blockSize - 12, bx + 15, by + blockSize - 7, 0xFF66636A);
        if (frame >= 1) context.fill(bx + blockSize / 2 - 1, by + 4, bx + blockSize / 2 + 1, by + blockSize / 2, 0xFF29272D);
        if (frame >= 2) context.fill(bx + blockSize / 2, by + blockSize / 2 - 1, bx + blockSize - 5, by + blockSize / 2 + 1, 0xFF29272D);
        if (frame >= 3) context.fill(bx + blockSize / 2 - 8, by + blockSize / 2, bx + blockSize / 2 - 6, by + blockSize - 5, 0xFF29272D);
        if (frame >= 4) context.fill(bx + 5, by + blockSize / 2 + 5, bx + blockSize / 2 - 6, by + blockSize / 2 + 7, 0xFF29272D);
        if (frame >= 6) {
            context.fill(bx - 5, by + 5, bx, by + 10, 0xFF9A969D);
            context.fill(bx + blockSize, by + blockSize - 10, bx + blockSize + 5, by + blockSize - 5, 0xFF9A969D);
        }
        context.drawCenteredTextWithShadow(renderer, Text.literal("LOADING RUBY CLIENT"),
                centerX, by + blockSize + 14, 0xFFFF596A);
        context.drawCenteredTextWithShadow(renderer, Text.literal("LOADING WORLD"),
                centerX, by + blockSize + 28, 0xFFBFA8AD);
    }
}
