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

        // Clean obsidian frame, matching the title and pause menus.
        context.fillGradient(0, 0, width, 5, 0xFFFF394F, 0xFF711421);
        context.fill(0, 5, 3, Math.max(5, height - 3), 0xAA6D1019);
        context.fill(Math.max(0, width - 3), 5, width, Math.max(5, height - 3), 0xAA6D1019);
        context.fill(3, Math.max(0, height - 3), Math.max(3, width - 3), height, 0xFF260A11);

        // Small corner accents; no particles or expensive per-frame geometry.
        int pulse = (int)(Math.sin(time / 260.0) * 2.0);
        context.fill(12, 12, 42 + pulse, 14, 0xFFFF596A);
        context.fill(12, 12, 14, 30, 0xFFFF596A);
        context.fill(Math.max(12, width - 42 - pulse), 12, width - 12, 14, 0xFFFF596A);
        context.fill(width - 14, 12, width - 12, 30, 0xFFFF596A);

        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("RUBY"), 19, 19, 0xFFFFFFFF);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("CLIENT"), 52, 19, 0xFFFF596A);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("LOADING WORLD"), Math.max(12, width - 112), height - 18, 0xFFBFA8AD);
    }
}
