package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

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
        c.fillGradient(0, 0, width, height, client.world == null ? 0xFF2B0A16 : 0xB02B0A16, client.world == null ? 0xFF09080E : 0xE009080E);
        if (side() > 0) {
            c.fill(0, 0, side(), height, 0xE0100B10);
            c.fill(side() - 2, 0, side(), height, 0xFFFF3B52);
            CeroLogo.draw(c, 29, 18, 2);
            c.drawCenteredTextWithShadow(textRenderer, "RUBY", side() / 2, 58, 0xFFFF6374);
            c.drawCenteredTextWithShadow(textRenderer, "CLIENT", side() / 2, 70, 0xFFFFFFFF);
        }
        c.drawTextWithShadow(textRenderer, heading(), rect(0)[0], 18, 0xFFFFFFFF);
        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            int[] r = rect(i);
            boolean hover = inside(r, mouseX, mouseY);
            int x = r[0], y = r[1] - (hover ? 1 : 0), w = r[2], h = r[3];
            c.fill(x, y, x + w, y + h, hover ? 0xFF2E1F2A : 0xE61A141B);
            if (i == 0) c.fillGradient(x, y, x + w, y + h, 0xFFD3132F, 0xFF5A0A1C);
            c.fill(x, y + h - 2, x + (hover ? w : 24), y + h, t.color());
            boolean two = h >= 28;
            c.drawTextWithShadow(textRenderer, t.title(), x + 10, y + (two ? h / 2 - 10 : (h - 8) / 2), 0xFFFFFFFF);
            if (two) c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(t.sub(), w - 16), x + 10, y + h / 2 + 2, i == 0 ? 0xFFFFD0D6 : 0xFFA99CA8);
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
