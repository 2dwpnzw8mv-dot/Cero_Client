package gg.cero.client;

import net.minecraft.client.gui.DrawContext;

/** One look for every screen: cut-gem corners on a dark ruby backdrop. */
public final class CeroTheme {
    public static final int RED = 0xFFFF2B3D, INK = 0xF2120A0D, TEXT = 0xFFF8EEF0, MUTED = 0xFFA08A8F;

    private CeroTheme() {}

    /** A box with its corners cut off like a gemstone. */
    public static void round(DrawContext c, int x, int y, int w, int h, int color) {
        int cut = Math.max(1, Math.min(5, Math.min(w, h) / 3));
        for (int i = 0; i < cut; i++) {
            c.fill(x + cut - i, y + i, x + w - cut + i, y + i + 1, color);
            c.fill(x + cut - i, y + h - 1 - i, x + w - cut + i, y + h - i, color);
        }
        c.fill(x, y + cut, x + w, y + h - cut, color);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        round(c, x - 1, y - 1, w + 2, h + 2, 0xB0FF2B3D);
        round(c, x, y, w, h, INK);
    }

    public static void backdrop(DrawContext c, int w, int h) {
        c.fillGradient(0, 0, w, h, 0xFF1C060B, 0xFF070405);
        if (CeroConfig.lowEndMode) return;
        double time = (System.currentTimeMillis() % 600_000L) / 1000.0;
        // Slow slanted shards of light.
        for (int i = 0; i < 4; i++) {
            int base = (int) ((i * (w / 3.0) + time * (6 + i * 3)) % (w + 200)) - 100;
            int thick = 14 + i * 9;
            for (int y = 0; y < h; y += 3) {
                int x = base - y / 2;
                c.fill(x, y, x + thick, y + 3, 0x14FF2B3D);
            }
        }
    }
}
