package gg.cero.client.mixin;

import gg.cero.client.CeroUiFeedback;
import gg.cero.client.CeroConfig;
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
    private static final long CYCLE_MS = 3200L;
    private static long lastSoundCycle = -1L;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void ruby$renderBranding(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        if (width < 1 || height < 1) return;

        long now = System.currentTimeMillis();
        long cycle = now / CYCLE_MS;
        int phase = (int)(now % CYCLE_MS);
        float crack = clamp((phase - 250f) / 1150f);
        float breakProgress = clamp((phase - 1550f) / 900f);
        float rebuild = clamp((phase - 2650f) / 550f);
        float shakeStrength = phase >= 850 && phase < 2450
                ? (float)Math.sin((phase - 850) * 0.11) * (phase < 1600 ? 1.6f : 3.1f) : 0f;
        int shakeX = Math.round((float)Math.sin(now * 0.071) * shakeStrength);
        int shakeY = Math.round((float)Math.cos(now * 0.083) * shakeStrength * 0.65f);

        // One stone impact per break cycle. It obeys the existing RUBY UI sound toggle.
        if (phase >= 1660 && phase < 1740 && lastSoundCycle != cycle) {
            lastSoundCycle = cycle;
            try { CeroUiFeedback.playLoadingBreak(); } catch (RuntimeException ignored) { }
        }

        // Replace the vanilla Mojang splash composition with a RUBY crimson-sky scene.
        drawRubySky(context, width, height, now, shakeX, shakeY);
        int edge = Math.max(22, Math.min(74, width / 9));
        drawRockWall(context, true, edge, height, crack, breakProgress, rebuild, shakeX, shakeY, now);
        drawRockWall(context, false, edge, height, crack, breakProgress, rebuild, shakeX, shakeY, now);
        drawImpactEffects(context, width, height, now, phase, breakProgress);

        int panelWidth = Math.max(1, Math.min(250, width - 24));
        int left = (width - panelWidth) / 2 + shakeX;
        int top = Math.max(12, height - 58) + shakeY;
        int red = 0xFFFF394F;

        context.fill(left - 1, top - 1, left + panelWidth + 1, top + 32, 0xCCFF394F);
        context.fill(left, top, left + panelWidth, top + 30, 0xF0100B12);
        context.fill(left + 9, top + 7, left + 12, top + 22, red);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("RUBY"), left + 19, top + 5, 0xFFFFFFFF);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("CLIENT  •  LOADING"), left + 19, top + 17, 0xFFFF8994);

        int trackLeft = left + 9;
        int trackRight = left + panelWidth - 9;
        int trackY = top + 26;
        context.fill(trackLeft, trackY, trackRight, trackY + 2, 0xFF35151F);
        int span = Math.max(1, trackRight - trackLeft);
        int moving = (int)((now / 8L) % (span + 36)) - 36;
        int start = Math.max(trackLeft, trackLeft + moving);
        int end = Math.min(trackRight, start + 36);
        if (end > start) context.fill(start, trackY, end, trackY + 2, red);
    }


    private void drawImpactEffects(DrawContext c, int width, int height, long now, int phase, float broken) {
        // A short crimson flash and camera-like streak burst accent each rock-wall impact.
        float flashPower = Math.max(0f, 1f - Math.abs(phase - 1660f) / 145f);
        int flashAlpha = Math.round(flashPower * 58f);
        if (flashAlpha > 0) c.fill(0, 0, width, height, (flashAlpha << 24) | 0x00FF344B);

        if (broken > 0.05f) {
            for (int i = 0; i < (CeroConfig.lowEndMode ? 8 : 18); i++) {
                float delay = (i % 6) * 0.045f;
                float p = clamp((broken - delay) / (1f - delay));
                int y = Math.floorMod(i * 79 + (int)(now / (8 + i % 4)), Math.max(1, height));
                int startX = (i % 2 == 0) ? 0 : width;
                int travel = Math.round((24 + (i % 5) * 31) * p);
                int x = startX == 0 ? travel : width - travel;
                int length = 8 + i % 4 * 8;
                if (startX == 0) c.fill(x, y, Math.min(width, x + length), y + 1, 0x99FF5262);
                else c.fill(Math.max(0, x - length), y, x, y + 1, 0x99FF5262);
            }
        }

        // Floating embers drift upward at different speeds; deterministic positions avoid per-frame allocation.
        for (int i = 0; i < (CeroConfig.lowEndMode ? 8 : 30); i++) {
            int x = Math.floorMod(i * 97 + (int)(now / (18 + i % 7)), Math.max(1, width));
            int y = Math.floorMod(i * 61 - (int)(now / (9 + i % 5)), Math.max(1, height));
            int size = 1 + i % 3;
            int ember = i % 5 == 0 ? 0xFFFF9A72 : 0xCCFF4658;
            c.fill(x - 2, y, x + size + 2, y + 1, 0x44FF394F);
            c.fill(x, y, x + size, y + size, ember);
        }

        // Fine scanlines and edge falloff give the scene a more cinematic, layered finish.
        for (int y = 3; y < height; y += (CeroConfig.lowEndMode ? 14 : 7)) {
            c.fill(0, y, width, y + 1, 0x10000000);
        }
        int vignette = Math.max(8, width / 18);
        c.fillGradient(0, 0, vignette, height, 0x77050009, 0x00050009);
        c.fillGradient(width - vignette, 0, width, height, 0x00050009, 0x77050009);
    }

    private void drawRubySky(DrawContext c, int width, int height, long now, int sx, int sy) {
        c.fillGradient(0, 0, width, height, 0xFF7E101D, 0xFF100910);
        c.fillGradient(0, height / 8, width, height * 3 / 4, 0x99E52A3B, 0x0017070D);

        // Layered storm clouds drift across the crimson sky.
        for (int i = 0; i < (CeroConfig.lowEndMode ? 5 : 9); i++) {
            int y = height / 7 + i * Math.max(9, height / 13) + sy / 2;
            int drift = Math.floorMod((int)(now / (34 + i * 4) + i * 113L), Math.max(1, width + 260)) - 130;
            int cloudW = Math.max(90, width / 2 + (i % 3) * 42);
            c.fillGradient(drift, y, Math.min(width, drift + cloudW), y + 12 + i % 4 * 4,
                    0x00520C18, 0x66700F20);
            c.fill(drift + 18, y + 5, Math.min(width, drift + cloudW - 12), y + 8, 0x557A1726);
        }

        // A dim crimson sun behind a jagged black horizon.
        int sunX = width / 2 + sx;
        int sunY = height * 2 / 5 + sy;
        int sunR = Math.max(14, Math.min(42, width / 12));
        c.fill(sunX - sunR, sunY - sunR, sunX + sunR, sunY + sunR, 0x66FF4052);
        c.fill(sunX - sunR + 4, sunY - sunR + 4, sunX + sunR - 4, sunY + sunR - 4, 0x88C51D32);

        int horizon = height * 3 / 4;
        c.fillGradient(0, horizon - 20, width, height, 0x0013080D, 0xFF08070B);
        for (int i = 0; i < 13; i++) {
            int x = i * width / 12 - 24;
            int peak = horizon - 18 - (i % 4) * 13;
            int w = 30 + (i % 3) * 14;
            c.fill(x, peak, x + w, height, i % 2 == 0 ? 0xFF100B11 : 0xFF191016);
            c.fill(x + w / 3, peak - 12, x + w * 2 / 3, peak, 0xFF100B11);
        }
        c.fillGradient(0, 0, width, height, 0x22080008, 0x66060008);
    }

    private static float clamp(float value) { return Math.max(0f, Math.min(1f, value)); }

    private void drawRockWall(DrawContext c, boolean leftSide, int edge, int height,
                              float crack, float broken, float rebuild, int sx, int sy, long now) {
        int wallWidth = Math.max(12, edge - Math.round(broken * 15f));
        int base = leftSide ? 0 : c.getScaledWindowWidth() - wallWidth;
        int shift = leftSide ? -sx : sx;
        int x = base + shift;
        int dark = 0xFF17151A;
        int mid = 0xFF29252B;
        int light = 0xFF393139;
        int inner = leftSide ? x + wallWidth : x;
        int seam = leftSide ? inner - 2 : inner + 2;

        // Layered, jagged basalt silhouette.
        c.fill(x, 0, x + wallWidth, height, 0xE509080C);
        for (int band = 0; band < 8; band++) {
            int y = band * Math.max(1, height / 8);
            int wobble = (int)(Math.sin(band * 2.1 + now / 430.0) * 3);
            int block = Math.max(4, wallWidth / 4);
            int bx = leftSide ? x + Math.max(0, wobble) : x + Math.max(0, wobble);
            c.fill(bx, y, Math.min(x + wallWidth, bx + block * 3), Math.min(height, y + height / 9 + 2),
                    band % 2 == 0 ? mid : dark);
            c.fill(leftSide ? x + wallWidth - 5 : x, y + 2,
                    leftSide ? x + wallWidth : x + 5, Math.min(height, y + height / 9),
                    light);
        }

        // Red fissures creep toward the outer edge before the stone gives way.
        int crackHeight = Math.round(height * crack);
        if (crackHeight > 0 && broken < 0.92f) {
            for (int i = 0; i < 5; i++) {
                int cy = height / 2 + (i - 2) * Math.max(12, height / 12) + sy;
                int reach = Math.round((wallWidth - 5) * crack);
                int direction = leftSide ? -1 : 1;
                int x1 = seam + (leftSide ? -reach : reach);
                int x2 = seam + (leftSide ? -reach / 2 : reach / 2);
                int y2 = cy + (i % 2 == 0 ? -1 : 1) * (10 + i * 3);
                c.fill(Math.min(seam, x1), cy, Math.max(seam, x1) + 2, cy + 2, 0xFFFF354B);
                c.fill(Math.min(x1, x2), Math.min(cy, y2), Math.max(x1, x2) + 2,
                        Math.max(cy, y2) + 2, 0xFFFF5260);
                c.fill(Math.min(seam, x1), cy - 2, Math.max(seam, x1) + 1, cy + 4, 0x99FF172B);
            }
            // Short glowing splinters make the fracture read clearly at phone scale.
            for (int i = 0; i < 8; i++) {
                int py = Math.floorMod(i * 71 + (int)(now / 19), Math.max(1, height));
                int px = leftSide ? seam - 2 - i % 4 : seam - 1 + i % 4;
                c.fill(px, py, px + 2, py + 5 + i % 4, 0xCCFF4556);
            }
        }

        // Broken rock chunks fly outward and downward, leaving the red-lit fracture visible.
        if (broken > 0f) {
            for (int i = 0; i < 9; i++) {
                float delay = i * 0.075f;
                float p = clamp((broken - delay) / (1f - delay));
                int startY = height / 2 + (i - 4) * Math.max(9, height / 15);
                int outward = Math.round((18 + i % 4 * 12) * p);
                int bx = leftSide ? seam - outward - 7 : seam + outward;
                int by = startY + Math.round(p * (18 + i % 5 * 10)) + sy;
                int size = 4 + i % 5;
                if (p < 1f) {
                    c.fill(bx, by, bx + size, by + size, i % 2 == 0 ? light : mid);
                    c.fill(bx + 1, by + 1, bx + size - 1, by + 2, 0xFFFF4656);
                }
            }
            // Dust motes around both fracture lines.
            for (int i = 0; i < 16; i++) {
                float p = clamp((broken - (i % 6) * 0.035f) / 0.8f);
                int dy = Math.floorMod(i * 53 + (int)(now / 13), Math.max(1, height));
                int travel = Math.round(p * (12 + i % 5 * 8));
                int dx = leftSide ? seam - travel - i % 7 : seam + travel + i % 7;
                int dust = 2 + i % 3;
                c.fill(dx, dy, dx + dust, dy + dust, 0x997C7379);
            }
        }

        // The edge reforms before the next loading-loop fracture.
        if (rebuild > 0f) {
            int restore = Math.round(rebuild * 0x44);
            c.fill(leftSide ? 0 : c.getScaledWindowWidth() - restore, 0,
                    leftSide ? restore : c.getScaledWindowWidth(), height, 0x442B2028);
        }
    }
}
