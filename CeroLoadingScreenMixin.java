package gg.cero.client.mixin;

import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3928;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds a lightweight RUBY identity layer without covering vanilla world progress. */
@Mixin(class_3928.class)
public abstract class CeroLoadingScreenMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
    private void ruby$loadingBrand(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int width = context.method_51421();
        int height = context.method_51443();
        if (width < 100 || height < 70) return;

        long time = System.currentTimeMillis();
        int pulse = (int) (Math.sin(time / 300.0) * 2.0);
        var renderer = class_310.method_1551().field_1772;

        // Thin frame: the vanilla loading progress remains visible and unobstructed.
        context.method_25294(0, 0, width, 3, 0xFFFF394F);
        context.method_25294(0, height - 2, width, height, 0xFF52131F);
        context.method_25294(0, 3, 2, height - 2, 0xFF52131F);
        context.method_25294(width - 2, 3, width, height - 2, 0xFF52131F);

        context.method_25294(12, 12, 42 + pulse, 14, 0xFFFF596A);
        context.method_25294(12, 12, 14, 30, 0xFFFF596A);
        context.method_27535(renderer, class_2561.method_43470("RUBY CLIENT"), 19, 19, 0xFFFF596A);
        context.method_27535(renderer, class_2561.method_43470("LOADING RUBY CLIENT"), 12,
                height - 19, 0xFFFF8994);

        // Compact stone-breaking loop on the right edge, away from vanilla progress text.
        int blockSize = Math.max(24, Math.min(34, height / 5));
        int bx = width - blockSize - 17;
        int by = Math.max(38, (height - blockSize) / 2);
        int frame = (int) ((time / 130L) % 8L);
        context.method_25294(bx, by, bx + blockSize, by + blockSize, 0xFF55545A);
        context.method_25294(bx + 3, by + 3, bx + blockSize - 3, by + blockSize - 3, 0xFF77747A);
        context.method_25294(bx + 5, by + 6, bx + 11, by + 10, 0xFF918C91);
        context.method_25294(bx + blockSize - 12, by + 7, bx + blockSize - 6, by + 12, 0xFF5D5A60);
        context.method_25294(bx + 7, by + blockSize - 11, bx + 13, by + blockSize - 6, 0xFF66636A);
        if (frame >= 1) context.method_25294(bx + blockSize / 2 - 1, by + 3, bx + blockSize / 2 + 1,
                by + blockSize / 2, 0xFF29272D);
        if (frame >= 2) context.method_25294(bx + blockSize / 2, by + blockSize / 2 - 1,
                bx + blockSize - 4, by + blockSize / 2 + 1, 0xFF29272D);
        if (frame >= 3) context.method_25294(bx + blockSize / 2 - 7, by + blockSize / 2,
                bx + blockSize / 2 - 5, by + blockSize - 4, 0xFF29272D);
        if (frame >= 4) context.method_25294(bx + 4, by + blockSize / 2 + 5,
                bx + blockSize / 2 - 5, by + blockSize / 2 + 7, 0xFF29272D);

        // Small debris flickers around the block in later crack stages.
        if (frame >= 5) {
            int shardY = (int) ((time / 70L) % Math.max(8, blockSize / 2));
            context.method_25294(bx - 4, by + 4 + shardY, bx, by + 7 + shardY, 0xFFAAA5AB);
            context.method_25294(bx + blockSize + 1, by + blockSize - 8 - shardY,
                    bx + blockSize + 5, by + blockSize - 5 - shardY, 0xFFAAA5AB);
        }
    }
}
