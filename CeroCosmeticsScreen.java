package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class CeroCosmeticsScreen extends Screen {
    private static Text retro(Text text) {
        return text;
    }

    private final Screen parent;
    private long openedAt;

    public CeroCosmeticsScreen(Screen parent) {
        super(retro(Text.literal("RUBY COSMETICS")));
        this.parent = parent;
    }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFFFF7777;
            case 2 -> 0xFFFF5555;
            case 3 -> 0xFFCC3333;
            default -> 0xFFFF3B52;
        };
    }

    private void rounded(DrawContext c, int x, int y, int w, int h, int color, int r) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        c.fill(x + radius, y, x + w - radius, y + h, color);
        c.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            int inset = (int)Math.ceil(radius - Math.sqrt(radius * radius - (radius - row - .5) * (radius - row - .5)));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            c.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    @Override protected void init() { openedAt = System.currentTimeMillis(); }

    private void card(DrawContext c, int x, int y, int w, String title, String value, String sub, int color, boolean selected) {
        if (selected) {
            rounded(c, x - 3, y - 3, w + 6, 68, (color & 0x00FFFFFF) | 0x30000000, 15);
            rounded(c, x - 1, y - 1, w + 2, 64, (color & 0x00FFFFFF) | 0x50000000, 13);
        }
        rounded(c, x, y, w, 62, selected ? 0xFF4A1721 : 0xFF1B1C28, 12);
        rounded(c, x + 12, y + 13, 35, 35, color, 9);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 58, y + 12, 0xFFF4F0FA);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(value)), x + 58, y + 29, selected ? color : 0xFFD2CDDE);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(sub)), x + 58, y + 46, 0xFF9995A8);
        if (selected) rounded(c, x + w - 22, y + 18, 8, 26, color, 4);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int a = accent();
        c.fillGradient(0, 0, width, height, 0xFF171722, 0xFF090A11);
        long pulse = System.currentTimeMillis() - openedAt;
        c.fillGradient(0, 0, width, height, 0x184B3A72, 0x00101018);
        int w = Math.min(760, width - 24), h = Math.min(450, height - 24);
        int x = (width - w) / 2, y = (height - h) / 2;
        rounded(c, x, y, w, h, 0xF010111A, 20);
        rounded(c, x + 18, y + 18, 4, 44, a, 2);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("RUBY COSMETICS")), x + 34, y + 20, 0xFFF7F3FF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("MAKE YOUR CLIENT FEEL LIKE YOURS")), x + 34, y + 41, 0xFFAAA5BC);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("ESC  /  BACK")), x + w - 112, y + 27, 0xFFFF9AA8);
        // Decorative RUBY banner motif for the cosmetics panel.
        rounded(c, x + w - 164, y + 53, 104, 4, a, 2);
        rounded(c, x + w - 164, y + 61, 76, 3, 0xFF6B2635, 2);
        c.fill(x + 20, y + 73, x + w - 20, y + 74, 0xFF4A1B25);

        int left = x + 24, top = y + 92, gap = 12;
        int colW = (w - 60) / 2;
        c.drawTextWithShadow(textRenderer, retro(Text.literal("ACCENT COLLECTION")), left, top, 0xFFBDB8CD);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("SCENE THEMES")), left + colW + gap, top, 0xFFBDB8CD);
        String[] accents = {"RUBY RED", "CRIMSON", "ROSE", "CHERRY"};
        int[] colors = {0xFFFF3B52, 0xFFDF5265, 0xFFFF7788, 0xFF8F1D32};
        String[] skies = {"RUBY NIGHT", "CRIMSON FOG", "RED AURORA", "CHERRY DUSK"};
        int[] skyColors = {0xFFB72E45, 0xFFDF5265, 0xFFFF7788, 0xFF8F1D32};
        for (int i = 0; i < 4; i++) {
            int yy = top + 20 + i * 72;
            card(c, left, yy, colW, "PROFILE  0" + (i + 1), accents[i], "CLIENT ACCENT", colors[i], CeroConfig.accentTheme == i);
            card(c, left + colW + gap, yy, colW, "WORLD  0" + (i + 1), skies[i], "MENU ATMOSPHERE", skyColors[i], CeroConfig.menuSkyTheme == i);
        }

        int bottomY = y + h - 58;
        rounded(c, left, bottomY, colW, 38, CeroConfig.showWings ? 0xFF4A1721 : 0xFF1B1C28, 10);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("WINGS")), left + 12, bottomY + 6, 0xFFF2EEF9);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(CeroConfig.showWings ? "EQUIPPED" : "OFF")), left + 12, bottomY + 21, CeroConfig.showWings ? a : 0xFF9995A8);
        rounded(c, left + colW - 42, bottomY + 10, 30, 16, CeroConfig.showWings ? a : 0xFF444451, 8);
        String[] headNames = {"NONE", "CHRISTMAS HAT", "ELF HAT", "REINDEER EARS"};
        rounded(c, left + colW + gap, bottomY, colW, 38, CeroConfig.headCosmetic == 0 ? 0xFF1B1C28 : 0xFF4A1721, 10);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("HEADWEAR")), left + colW + gap + 12, bottomY + 6, 0xFFF2EEF9);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(headNames[CeroConfig.headCosmetic])), left + colW + gap + 12, bottomY + 21, a);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        CeroUiFeedback.playClick();
        double mx = click.x(), my = click.y();
        int w = Math.min(760, width - 24), h = Math.min(450, height - 24);
        int x = (width - w) / 2, y = (height - h) / 2;
        int left = x + 24, top = y + 92, gap = 12, colW = (w - 60) / 2;
        for (int i = 0; i < 4; i++) {
            int yy = top + 20 + i * 72;
            if (mx >= left && mx <= left + colW && my >= yy && my <= yy + 62) {
                CeroConfig.accentTheme = i; CeroConfig.save(); return true;
            }
            if (mx >= left + colW + gap && mx <= left + 2 * colW + gap && my >= yy && my <= yy + 62) {
                CeroConfig.menuSkyTheme = i; CeroConfig.save(); return true;
            }
        }
        int bottomY = y + h - 58;
        if (mx >= left && mx <= left + colW && my >= bottomY && my <= bottomY + 38) {
            CeroConfig.showWings = !CeroConfig.showWings; CeroConfig.save(); return true;
        }
        if (mx >= left + colW + gap && mx <= left + 2 * colW + gap && my >= bottomY && my <= bottomY + 38) {
            CeroConfig.headCosmetic = (CeroConfig.headCosmetic + 1) % 4; CeroConfig.save(); return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { MinecraftClient.getInstance().setScreen(parent); }
    @Override public boolean shouldPause() { return true; }
}
