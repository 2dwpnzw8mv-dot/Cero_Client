package gg.cero.client;

import net.minecraft.util.math.MathHelper;

/** Shared palette maths for the visual systems (sky, weather, HUD, blade). */
public final class CeroVisuals {
    private CeroVisuals() {}

    public record Palette(int sky, int horizon, int accent, float day, float night) {}

    public static int rgb(int r, int g, int b) {
        return ((clamp(r) & 0xFF) << 16) | ((clamp(g) & 0xFF) << 8) | (clamp(b) & 0xFF);
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }

    public static int withAlpha(int alpha, int rgb) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0xFFFFFF);
    }

    public static int scale(int rgb, float mul) {
        int r = clamp(Math.round(((rgb >> 16) & 0xFF) * mul));
        int g = clamp(Math.round(((rgb >> 8) & 0xFF) * mul));
        int b = clamp(Math.round((rgb & 0xFF) * mul));
        return (r << 16) | (g << 8) | b;
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0F, Math.min(1F, t));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = clamp(Math.round(MathHelper.lerp(t, ar, br)));
        int g = clamp(Math.round(MathHelper.lerp(t, ag, bg)));
        int bl = clamp(Math.round(MathHelper.lerp(t, ab, bb)));
        return (r << 16) | (g << 8) | bl;
    }

    /** Linearly interpolates two ARGB colours, alpha included. */
    public static int mixArgb(int a, int b, float t) {
        t = Math.max(0F, Math.min(1F, t));
        int aa = (a >>> 24), ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24), br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int al = Math.round(MathHelper.lerp(t, aa, ba));
        int r = Math.round(MathHelper.lerp(t, ar, br));
        int g = Math.round(MathHelper.lerp(t, ag, bg));
        int bl = Math.round(MathHelper.lerp(t, ab, bb));
        return (clamp(al) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(bl);
    }

    public static int hsv(float hue, float sat, float val) {
        return MathHelper.hsvToRgb(((hue % 1F) + 1F) % 1F, Math.max(0F, Math.min(1F, sat)), Math.max(0F, Math.min(1F, val))) & 0xFFFFFF;
    }

    public static float animSeconds() {
        return CeroConfig.uiAnimations ? (System.currentTimeMillis() % 3_600_000L) / 1000F : 0F;
    }

    /**
     * Resolves the active sky palette. Returns {@code null} when no world sky override is active
     * (worldSky == NORMAL), in which case vanilla sky colours are left untouched.
     */
    public static Palette palette(float sunAngle, float rainGradient) {
        int preset = CeroConfig.worldSky;
        if (preset <= 0) return null;

        float day = 0.5F + 0.5F * MathHelper.sin(sunAngle);
        day = Math.max(0F, Math.min(1F, day));
        float night = 1.0F - day;

        int sky, horizon, accent;
        switch (preset) {
            case 1 -> { sky = 0x0A1230; horizon = 0x1B2A8B; accent = 0x5FA8FF; }              // MIDNIGHT
            case 2 -> { sky = 0x061B26; horizon = 0x0E7A6A; accent = 0x46FFB0; }              // AURORA
            case 3 -> { sky = 0x3A1030; horizon = 0xFF6A3D; accent = 0xFFB347; }              // SUNSET
            case 4 -> { sky = 0x3B1F5E; horizon = 0xFF8FD1; accent = 0xFFB3E6; }              // CANDY
            case 5 -> { sky = 0x1E060C; horizon = 0x8C1029; accent = 0xFF2E4E; }              // RUBY
            case 6 -> { sky = 0x140A33; horizon = 0x5A2BB8; accent = 0xB06BFF; }              // PURPLE
            case 7 -> {                                                                        // RAINBOW
                float hue = (float) ((System.currentTimeMillis() % 12000L) / 12000.0);
                sky = hsv(hue, 0.72F, 0.24F);
                horizon = hsv(hue + 0.12F, 0.75F, 0.78F);
                accent = hsv(hue + 0.33F, 0.85F, 1.0F);
            }
            case 8 -> {                                                                        // CUSTOM
                accent = CeroConfig.skyAccentRgb();
                sky = scale(accent, 0.32F);
                horizon = mix(accent, 0xFFFFFF, 0.25F);
            }
            case 9 -> { sky = 0x0B0524; horizon = 0x3B1C8C; accent = 0xD86BFF; }              // GALAXY
            case 10 -> { sky = 0x04261A; horizon = 0x12A06A; accent = 0x7CFFC4; }             // EMERALD
            case 11 -> { sky = 0x6B3A6E; horizon = 0xFFC2D8; accent = 0xFF8FBE; }             // SAKURA
            case 12 -> { sky = 0x2A0204; horizon = 0xC4160C; accent = 0xFF5A36; }             // BLOOD MOON
            case 13 -> { sky = 0x0A3A6E; horizon = 0x4FD0E8; accent = 0x9BF2FF; }             // OCEAN
            default -> { sky = 0x061B26; horizon = 0x0E7A6A; accent = 0x46FFB0; }
        }

        float bright = 1.0F;
        float starMul = 1.0F;
        if (CeroConfig.skyReactive) {
            bright = MathHelper.lerp(day, 0.55F, 1.0F);
            starMul = MathHelper.lerp(night, 0.2F, 1.0F);
            // Flatten colours into a cooler night tone while keeping the palette's hue.
            sky = mix(sky, 0x02030A, night * 0.35F);
        }
        float weather = Math.max(0F, Math.min(1F, rainGradient));
        sky = scale(sky, bright * (1.0F - weather * 0.35F));
        horizon = scale(horizon, bright * (1.0F - weather * 0.3F));
        return new Palette(sky, horizon, accent, day, night);
    }

    /** Palette used by HUD/blade effects; always non-null even with no sky override. */
    public static Palette hudPalette() {
        int accent;
        if (CeroConfig.worldSky == 8) accent = CeroConfig.skyAccentRgb();
        else {
            Palette p = palette((float) Math.PI * 0.5F, 0F);
            accent = p != null ? p.accent() : (CeroConfig.accentColor() & 0xFFFFFF);
        }
        return new Palette(scale(accent, 0.35F), mix(accent, 0xFFFFFF, 0.3F), accent, 1.0F, 0.0F);
    }
}
