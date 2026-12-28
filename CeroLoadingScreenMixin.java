package gg.cero.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the RUBY Nether-rock frame without covering Minecraft's progress text/bar. */
@Mixin(LevelLoadingScreen.class)
public abstract class CeroLoadingScreenMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
    private void ruby$loadingBrand(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        long time = System.currentTimeMillis();
        int pulse = (int)(Math.sin(time / 180.0) * 3.0);
        int rock = 0xFF170B10;
        // Keep the center clear so the vanilla loading title and progress bar remain readable.
        context.fill(0, 0, Math.min(34, width / 7), height, rock);
        context.fill(Math.max(0, width - 34), 0, width, height, rock);
        context.fill(0, 0, Math.min(22, width / 9), height, 0xAA08070B);
        context.fill(Math.max(0, width - 22), 0, width, height, 0xAA08070B);
        int left = 24 + pulse, right = width - 24 - pulse;
        for (int i = 0; i < 5; i++) {
            int y = height / 5 + i * Math.max(1, height / 7);
            context.fill(left, y, left + 4 + (i % 3) * 3, y + 15 + (i % 2) * 8, 0xFF2B1119);
            context.fill(right - 4 - (i % 3) * 3, y + 8, right, y + 24 + (i % 2) * 7, 0xFF2B1119);
        }
        // Thin glowing fissures and a few inward-moving fragments.
        context.fill(left + 7, height / 3, left + 9, height / 3 + 38, 0xBFFF394F);
        context.fill(right - 9, height / 2, right - 7, height / 2 + 34, 0xBFFF394F);
        for (int i = 0; i < 6; i++) {
            int y = Math.floorMod((int)(time / 22L + i * 47L), Math.max(1, height));
            int drift = Math.floorMod((int)(time / 35L + i * 19L), 14);
            context.fill(34 + drift, y, 38 + drift, y + 3, 0xAA9C2638);
            context.fill(Math.max(0, width - 38 - drift), y + 12, Math.max(1, width - 34 - drift), y + 15, 0xAA9C2638);
        }
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                net.minecraft.text.Text.literal("RUBY CLIENT"), 12, 10, 0xFFFF596A);
    }
}
