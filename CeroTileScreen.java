package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/** Shared dashboard layout for the main and pause menus: sidebar brand, hero tile, tile grid. */
public abstract class CeroTileScreen extends Screen {
    protected record Tile(String title, String sub, int color, Runnable action) {}
    protected final List<Tile> tiles = new ArrayList<>();

    protected CeroTileScreen(String title) { super(Text.literal(title)); }

    protected abstract String heading();
    protected abstract void addTiles(MinecraftClient mc);

    @Override protected void init() { tiles.clear(); addTiles(MinecraftClient.getInstance()); }

    private int side() { return width < 380 ? 0 : 90; }
    /** x, y, w, h of a tile. Tile 0 is the wide hero. */
    private int[] rect(int i) {
        int x = side() + 12, w = Math.min(width - x - 12, 420), y = 34;
        x += Math.max(0, (width - x - 12 - w) / 2);
        int rows = Math.max(1, (tiles.size()) / 2);
        int h = Math.min(40, (height - y - 8) / (rows + 1) - 6);
        if (i == 0) return new int[]{x, y, w, h + 6};
        int k = i - 1, half = (w - 6) / 2;
        boolean alone = k % 2 == 0 && i == tiles.size() - 1;
        return new int[]{x + (k % 2) * (half + 6), y + h + 12 + (k / 2) * (h + 6), alone ? w : half, h};
    }

    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        float t = CeroVisuals.animSeconds();
        int accent = CeroConfig.accentColor() & 0xFFFFFF;
        int accentDark = CeroVisuals.scale(accent, 0.28F);
        int accentDeep = CeroVisuals.scale(accent, 0.12F);
        float pulse = 0.5F + 0.5F * MathHelper.sin(t * 1.2F);

        boolean inWorld = client.world != null;
        int top = CeroVisuals.withAlpha(255, inWorld ? accentDeep : CeroVisuals.scale(accent, 0.17F));
        int bottom = inWorld ? 0xD00E0708 : 0xF00E0708;
        c.fillGradient(0, 0, width, height, top, bottom);

        // Drifting ambient motes for the animated dashboard.
        if (CeroConfig.uiAnimations) {
            for (int i = 0; i < 22; i++) {
                float seed = i * 0.6180339F;
                float speed = 0.04F + (i % 5) * 0.012F;
                float px = ((seed * width + t * 14F * ((i % 3) - 1)) % width + width) % width;
                float py = ((seed * height * 1.7F - t * 26F * speed * 12F) % height + height) % height;
                int alpha = (int) (26 + 34 * (0.5F + 0.5F * MathHelper.sin(t * 1.7F + i * 1.3F)));
                int size = (i % 4 == 0) ? 2 : 1;
                c.fill((int) px, (int) py, (int) px + size, (int) py + size, (alpha << 24) | accent);
            }
        }

        if (side() > 0) {
            c.fillGradient(0, 0, side(), height, 0xF0130A0A, 0xF00D0607);
            c.fill(side() - 2, 0, side(), height, (255 << 24) | accent);
            c.fill(side() - 4, 0, side() - 2, height, ((int) (30 + 40 * pulse) << 24) | accent);
            CeroLogo.draw(c, 29, 18, 2);
            c.drawCenteredTextWithShadow(textRenderer, "RUBY", side() / 2, 58, accent);
            c.drawCenteredTextWithShadow(textRenderer, "CLIENT", side() / 2, 70, 0xFFFFFFFF);
            c.fill(16, 86, side() - 16, 87, 0x33FFFFFF);
            c.drawCenteredTextWithShadow(textRenderer, "v3.0.0", side() / 2, 94, 0xFF9A898A);
            int dotY = height - 32;
            c.fill(side() / 2 - 3, dotY, side() / 2 + 3, dotY + 6, CeroVisuals.withAlpha(160 + (int) (80 * pulse), accent));
            c.drawCenteredTextWithShadow(textRenderer, "VISUALS", side() / 2, dotY + 12, 0xFF7A6A6B);
        }

        int headingColor = CeroVisuals.mix(0xFFFFFF, accent, 0.15F + 0.25F * pulse);
        c.drawTextWithShadow(textRenderer, heading(), rect(0)[0], 16, 0xFF000000 | headingColor);
        c.fill(rect(0)[0], 28, rect(0)[0] + 42, 30, (255 << 24) | accent);

        for (int i = 0; i < tiles.size(); i++) {
            Tile tile = tiles.get(i);
            int[] r = rect(i);
            boolean hover = inside(r, mouseX, mouseY);
            int x = r[0], y = r[1] - (hover ? 1 : 0), w = r[2], h = r[3];

            if (hover) {
                c.fill(x - 1, y - 1, x + w + 1, y + h + 1, (55 << 24) | accent);
                int glow = (int) (22 + 26 * pulse);
                c.fill(x - 3, y - 2, x + w + 3, y - 1, (glow << 24) | accent);
                c.fill(x - 3, y + h + 1, x + w + 3, y + h + 2, (glow << 24) | accent);
            }

            if (i == 0) {
                c.fillGradient(x, y, x + w, y + h, CeroVisuals.withAlpha(255, accent), CeroVisuals.withAlpha(255, accentDark));
                // Slow sheen sweeping across the hero tile.
                if (CeroConfig.uiAnimations) {
                    float sweep = (t * 0.35F) % 1.0F;
                    int sx = x + (int) (sweep * (w + 60)) - 60;
                    if (sx + 60 > x && sx < x + w) {
                        int x0 = Math.max(x, sx), x1 = Math.min(x + w, sx + 60);
                        if (x1 > x0) c.fillGradient(x0, y, x1, y + h, 0x00FFFFFF, 0x28FFFFFF);
                    }
                }
            } else {
                int fillTop = hover ? CeroVisuals.withAlpha(240, CeroVisuals.mix(0x1E1213, accent, 0.22F)) : 0xE61B1313;
                int fillBottom = hover ? CeroVisuals.withAlpha(236, CeroVisuals.mix(0x140C0C, accent, 0.10F)) : 0xD8120A0A;
                c.fillGradient(x, y, x + w, y + h, fillTop, fillBottom);
                CeroTheme.round(c, x, y, w, h, hover ? (0x90 << 24) | accent : 0x33FFFFFF);
            }

            int barColor = hover ? 0xFFFFFFFF : (CeroVisuals.mix(tile.color() & 0xFFFFFF, accent, 0.4F) | 0xFF000000);
            c.fill(x, y + h - 2, x + (hover ? w : 24), y + h, barColor);
            if (hover && i != 0) c.fill(x, y + h - 3, x + w, y + h - 2, (0x55 << 24) | accent);

            boolean two = h >= 28;
            c.drawTextWithShadow(textRenderer, tile.title(), x + 10, y + (two ? h / 2 - 10 : (h - 8) / 2), 0xFFFFFFFF);
            if (two) {
                int subColor = i == 0 ? 0xFFFFDFE1 : (hover ? 0xFFFFFFFF : 0xFFA99A9B);
                c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(tile.sub(), w - 16), x + 10, y + h / 2 + 2, subColor);
            }
        }
    }

    private static boolean inside(int[] r, double x, double y) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        for (int i = 0; i < tiles.size(); i++) {
            if (inside(rect(i), click.x(), click.y())) {
                CeroUiFeedback.playClick();
                tiles.get(i).action().run();
                return true;
            }
        }
        return false;
    }
}
