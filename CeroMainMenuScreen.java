package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public final class CeroMainMenuScreen extends Screen {
    private final Screen parent;
    private final long openedAt = System.currentTimeMillis();
    private int lastHoveredButton = -1;

    public CeroMainMenuScreen() { this(null); }
    public CeroMainMenuScreen(Screen parent) {
        super(Text.literal("RUBY CLIENT"));
        this.parent = parent;
    }

    private boolean compact() { return width < 700 || height < 520; }
    private int accent() { return 0xFFFF394F; }
    private int menuX() { return compact() ? 18 : 42; }
    private int menuY() { return compact() ? Math.max(76, height / 2 - 145) : Math.max(170, height / 2 - 170); }
    private int menuW() { return compact() ? Math.min(286, width - 36) : 292; }
    private int buttonH() { return compact() ? 34 : 42; }
    private int buttonGap() { return compact() ? 5 : 8; }

    private void rounded(DrawContext c, int x, int y, int w, int h, int color, int radius) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(1, Math.min(radius, Math.min(w, h) / 2));
        c.fill(x + r, y, x + w - r, y + h, color);
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int row = 0; row < r; row++) {
            int inset = (int)Math.ceil(r - Math.sqrt(r * r - (r - row - .5) * (r - row - .5)));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            c.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    private void basaltSpire(DrawContext c, int x, int base, int scale, int color) {
        c.fill(x - 5 * scale, base - 72 * scale, x + 7 * scale, base, color);
        c.fill(x - 12 * scale, base - 51 * scale, x + 15 * scale, base - 8 * scale, color);
        c.fill(x - 19 * scale, base - 30 * scale, x + 21 * scale, base, color);
    }

    private void background(DrawContext c, long elapsed) {
        c.fillGradient(0, 0, width, height, 0xFF26070B, 0xFF08070B);
        c.fillGradient(0, height / 5, width, height * 4 / 5, 0xAA6D1019, 0x00200A10);
        int horizon = height * 3 / 4;
        c.fillGradient(0, horizon - 65, width, height, 0x003C0A11, 0xFF09070A);

        // Nether basalt ridges and distant fortress silhouettes.
        for (int i = 0; i < 12; i++) {
            int x = i * Math.max(1, width) / 11 - 30;
            int scale = 1 + (i % 3);
            basaltSpire(c, x, horizon + (i % 4) * 7, scale, i % 2 == 0 ? 0xFF160D13 : 0xFF211016);
        }
        for (int i = 0; i < 5; i++) {
            int x = width / 2 + i * 110 - 260;
            c.fill(x, horizon - 85 - (i % 2) * 24, x + 54, horizon - 76 - (i % 2) * 24, 0xFF170C12);
            c.fill(x + 8, horizon - 76 - (i % 2) * 24, x + 16, horizon - 12, 0xFF170C12);
            c.fill(x + 38, horizon - 76 - (i % 2) * 24, x + 46, horizon - 12, 0xFF170C12);
        }

        // Lava glow below the horizon and slow-moving fog bands.
        c.fillGradient(0, horizon - 8, width, horizon + 28, 0x00FF392F, 0x663D0A12);
        long phase = elapsed / 24L;
        for (int i = 0; i < (CeroConfig.lowEndMode ? 0 : 4); i++) {
            int bandY = height / 3 + i * Math.max(12, height / 16);
            int bandX = Math.floorMod((int)(phase + i * 197L), Math.max(1, width + 340)) - 170;
            c.fillGradient(bandX, bandY, Math.min(width, bandX + width / 2 + 220), bandY + 30,
                    0x006D1821, 0x386C1722);
        }

        // Stylized red rain; short streaks, no graphic imagery.
        if (!CeroConfig.lowEndMode) {
            for (int i = 0; i < 48; i++) {
                int x = Math.floorMod(i * 83 + (int)(elapsed / (i % 5 + 2)), Math.max(1, width));
                int y = Math.floorMod(i * 47 + (int)(elapsed / (i % 4 + 2)) * 3, Math.max(1, height));
                int color = i % 7 == 0 ? 0xBFFF5965 : 0x66C42A3B;
                c.fill(x, y, x + 1, y + 5 + i % 7, color);
            }
        }

        c.fillGradient(0, 0, width, height, 0x4010060A, 0x6810070D);
        c.fill(0, 0, compact() ? width : 390, height, 0x7209070B);
        c.fill(compact() ? width - 2 : 388, 0, compact() ? width : 390, height, 0x55FF394F);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;
        background(c, elapsed);
        int x = menuX(), y = menuY(), w = menuW(), bh = buttonH(), gap = buttonGap();
        int a = accent();

        // Brand and status in a fixed left-side column.
        c.fill(x, y - 66, x + 4, y - 13, a);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY"), x + 15, y - 67, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT"), x + 15, y - 48, a);
        c.drawTextWithShadow(textRenderer, Text.literal("THE NETHER IS YOURS"), x + 15, y - 25, 0xFFB9A3A8);

        String[] labels = {"SINGLEPLAYER", "MULTIPLAYER", "CLIENT SETTINGS", "COSMETICS", "OPTIONS"};
        String[] hints = {"Enter a world", "Find a server", "Modules and HUD", "Personalize Ruby", "Game settings"};
        for (int i = 0; i < labels.length; i++) {
            int yy = y + i * (bh + gap);
            boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= yy && mouseY <= yy + bh;
            if (hover && lastHoveredButton != i) {
                CeroUiFeedback.playHover();
                lastHoveredButton = i;
            } else if (!hover && lastHoveredButton == i) {
                lastHoveredButton = -1;
            }
            if (hover) {
                int glow = 0x20 + (int)(Math.sin(elapsed / 115.0) * 10.0 + 10.0);
                rounded(c, x - 4, yy - 4, w + 8, bh + 8, (glow << 24) | 0x00FF394F, 12);
                rounded(c, x - 1, yy - 1, w + 2, bh + 2, 0x55FF394F, 10);
                c.fill(x + w - 4, yy + 5, x + w - 2, yy + bh - 5, 0xFFFF6572);
            }
            rounded(c, x + (hover ? 4 : 0), yy, w - (hover ? 4 : 0), bh,
                    hover ? 0xF0A51D2A : 0xD9161015, 8);
            c.fill(x + 11, yy + 7, x + 13, yy + bh - 7, hover ? 0xFFFF6572 : 0xFF6D2530);
            c.drawTextWithShadow(textRenderer, Text.literal(labels[i]), x + 23 + (hover ? 3 : 0),
                    yy + (compact() ? 5 : 7), 0xFFF7F0F1);
            if (!compact()) {
                c.drawTextWithShadow(textRenderer, Text.literal(hints[i]), x + 23 + (hover ? 3 : 0),
                        yy + 23, 0xFFB39DA2);
            }
            c.drawTextWithShadow(textRenderer, Text.literal("›"), x + w - 18, yy + (bh / 2 - 4), hover ? a : 0xFF9B5962);
        }

        if (!compact()) {
            int rx = Math.max(x + w + 70, width / 2 - 15);
            int ry = Math.max(100, height / 2 - 90);
            c.drawTextWithShadow(textRenderer, Text.literal("ENTER THE"), rx, ry, 0xFFBFA8AD);
            c.drawTextWithShadow(textRenderer, Text.literal("CRIMSON"), rx - 3, ry + 24, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, Text.literal("REALM"), rx - 3, ry + 52, a);
            c.fill(rx, ry + 84, rx + 210, ry + 86, 0xAFFF394F);
            c.drawTextWithShadow(textRenderer, Text.literal("A client built around your playstyle."), rx, ry + 101, 0xFFD1BEC2);
            c.drawTextWithShadow(textRenderer, Text.literal("CUSTOM HUD  •  FREELOOK  •  ZOOM"), rx, ry + 122, 0xFF9D8A90);
        }

        c.drawTextWithShadow(textRenderer, Text.literal("RUBY CLIENT  /  FABRIC 1.21.11"), 18, height - 35, 0xFFC2AEB2);
        c.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLIENT MENU"), 18, height - 21, 0xFFFF8994);
        int quitX = width - 154;
        boolean quitHover = mouseX >= quitX && mouseX <= quitX + 136 && mouseY >= 18 && mouseY <= 48;
        if (quitHover && lastHoveredButton != 5) { CeroUiFeedback.playHover(); lastHoveredButton = 5; }
        else if (!quitHover && lastHoveredButton == 5) lastHoveredButton = -1;
        rounded(c, quitX, 18, 136, 30, quitHover ? 0xF0A51D2A : 0xD9161015, 8);
        c.fill(quitX + 10, 25, quitX + 12, 41, a);
        c.drawTextWithShadow(textRenderer, Text.literal("QUIT GAME"), quitX + 22, 28, 0xFFF7F0F1);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        int x = menuX(), y = menuY(), w = menuW(), bh = buttonH(), gap = buttonGap();
        int quitX = width - 154;
        if (mx >= quitX && mx <= quitX + 136 && my >= 18 && my <= 48) {
            CeroUiFeedback.playClick();
            MinecraftClient.getInstance().scheduleStop();
            return true;
        }
        if (mx >= x && mx <= x + w) {
            int index = (int)((my - y) / (bh + gap));
            if (index >= 0 && index < 5) {
                int rowY = y + index * (bh + gap);
                if (my < rowY || my > rowY + bh) return super.mouseClicked(click, doubleClick);
                CeroUiFeedback.playClick();
                MinecraftClient mc = MinecraftClient.getInstance();
                switch (index) {
                    case 0 -> mc.setScreen(new SelectWorldScreen(this));
                    case 1 -> mc.setScreen(new CeroMultiplayerScreen(this));
                    case 2 -> mc.setScreen(new CeroScreen());
                    case 3 -> mc.setScreen(new CeroCosmeticsScreen(this));
                    case 4 -> mc.setScreen(new OptionsScreen(this, mc.options));
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { if (parent != null) MinecraftClient.getInstance().setScreen(parent); }
    @Override public boolean shouldPause() { return true; }
}
