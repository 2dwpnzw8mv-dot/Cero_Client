package gg.cero.client;

import net.minecraft.client.gui.DrawContext;

/** Pixel-art ruby with an R, matching assets/cero/icon.png. */
public final class CeroLogo {
    private static final String[] ART = {
            "................",
            "....oooooooo....",
            "...ohhhhhhhho...",
            "..ohrrrrrrrrdo..",
            ".ohrWWWWWWrrrdo.",
            "ohrrWWrrrWWrrrdo",
            "ohrrWWrrrWWrrrdo",
            "ohrrWWWWWWrrrrdo",
            "ohrrWWrWWrrrrrdo",
            ".ohrWWrrWWrrrdo.",
            "..orWWrrrWWrdo..",
            "...orrrrrrrdo...",
            "....orrrrrdo....",
            ".....orrrdo.....",
            "......ordo......",
            ".......oo......."
    };

    private CeroLogo() {}

    public static void draw(DrawContext c, int x, int y, int scale) {
        for (int row = 0; row < ART.length; row++) {
            for (int i = 0; i < ART[row].length(); i++) {
                int color = switch (ART[row].charAt(i)) {
                    case 'o' -> 0xFF3A0610;
                    case 'h' -> 0xFFFF7A88;
                    case 'r' -> 0xFFD3132F;
                    case 'd' -> 0xFF8C0A1F;
                    case 'W' -> 0xFFFFFFFF;
                    default -> 0;
                };
                if (color != 0) c.fill(x + i * scale, y + row * scale, x + (i + 1) * scale, y + (row + 1) * scale, color);
            }
        }
    }
}
