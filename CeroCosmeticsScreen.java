package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.text.Text;

public final class CeroCosmeticsScreen extends Screen {
    private static final String[] SLOTS = {"HEAD", "FACE", "BACK", "EXTRA", "COLOR"};
    private static final int[] TAG = {0xFFFF5668, 0xFFFFC83D, 0xFF4FC3F7, 0xFF9CCC65, 0xFFB388FF};
    private final Screen parent;

    public CeroCosmeticsScreen(Screen parent) {
        super(Text.literal("RUBY COSMETICS"));
        this.parent = parent;
    }

    private int panelW() { return Math.min(440, width - 16); }
    private int panelH() { return Math.min(220, height - 16); }
    private int left() { return (width - panelW()) / 2; }
    private int top() { return (height - panelH()) / 2; }
    private int listW() { return panelW() * 55 / 100; }

    private static String[] options(int slot) {
        return switch (slot) {
            case 0 -> CeroCosmetics.HEAD;
            case 1 -> CeroCosmetics.FACE;
            case 2 -> CeroCosmetics.BACK;
            case 3 -> CeroCosmetics.EXTRA;
            default -> CeroCosmetics.COLOR_NAMES;
        };
    }
    private static int get(int slot) {
        return switch (slot) {
            case 0 -> CeroConfig.headCosmetic;
            case 1 -> CeroConfig.faceCosmetic;
            case 2 -> CeroConfig.backCosmetic;
            case 3 -> CeroConfig.extraCosmetic;
            default -> CeroConfig.cosmeticColor;
        };
    }
    private static void set(int slot, int v) {
        switch (slot) {
            case 0 -> CeroConfig.headCosmetic = v;
            case 1 -> CeroConfig.faceCosmetic = v;
            case 2 -> CeroConfig.backCosmetic = v;
            case 3 -> CeroConfig.extraCosmetic = v;
            default -> CeroConfig.cosmeticColor = v;
        }
    }
    private int rowH() { return Math.min(34, (panelH() - 36) / SLOTS.length); }

    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = left(), y = top(), w = panelW(), h = panelH(), lw = listW();
        c.fill(0, 0, width, height, 0xB0140814);
        c.fill(x, y, x + w, y + h, 0xF41B1420);
        c.fill(x, y, x + w, y + 2, 0xFFFF3B52);
        c.drawTextWithShadow(textRenderer, "COSMETICS  (tap < or >)", x + 12, y + 12, 0xFFFFFFFF);
        for (int i = 0; i < SLOTS.length; i++) {
            int yy = y + 28 + i * rowH(), mid = yy + (rowH() - 3) / 2 - 4;
            c.fill(x + 12, yy, x + lw, yy + rowH() - 3, 0xFF2A2030);
            c.fill(x + 12, yy, x + 15, yy + rowH() - 3, TAG[i]);
            c.drawTextWithShadow(textRenderer, "<", x + 62, mid, TAG[i]);
            c.drawTextWithShadow(textRenderer, ">", x + lw - 12, mid, TAG[i]);
            c.drawCenteredTextWithShadow(textRenderer, options(i)[get(i)], x + (62 + lw) / 2, mid, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, SLOTS[i], x + 20, mid, TAG[i]);
        }
        int px = x + lw + 10, pr = x + w - 12;
        c.fillGradient(px, y + 28, pr, y + h - 10, 0xFF3A2452, 0xFF1C2A48);
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            InventoryScreen.drawEntity(c, px, y + 28, pr, y + h - 10, Math.max(30, (h - 60) / 3), 0.0625F, mouseX, mouseY, mc.player);
        } else {
            c.drawCenteredTextWithShadow(textRenderer, "Join a world to preview", (px + pr) / 2, y + h / 2, 0xFFD8CCE0);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        int x = left(), y = top(), lw = listW();
        for (int i = 0; i < SLOTS.length; i++) {
            int yy = y + 28 + i * rowH();
            if (mx >= x + 12 && mx < x + lw && my >= yy && my < yy + rowH() - 3) {
                int n = options(i).length;
                set(i, Math.floorMod(get(i) + (mx < x + (62 + lw) / 2.0 ? -1 : 1), n));
                CeroConfig.save();
                CeroUiFeedback.playClick();
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { MinecraftClient.getInstance().setScreen(parent); }
    @Override public boolean shouldPause() { return true; }
}
