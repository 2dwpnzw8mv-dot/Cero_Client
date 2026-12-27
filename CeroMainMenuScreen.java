package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public final class CeroMainMenuScreen extends Screen {
    private final Screen parent;
    private final long openedAt = System.currentTimeMillis();
    private int lastHovered = -1;
    private int rumbleIndex = -1;
    private long rumbleStartedAt = 0L;

    public CeroMainMenuScreen() { this(null); }
    public CeroMainMenuScreen(Screen parent) {
        super(Text.literal("RUBY CLIENT"));
        this.parent = parent;
    }

    @Override protected void init() { lastHovered = -1; CeroUiFeedback.playOpen(); }

    private boolean compact() { return width < 700 || height < 520; }
    private int accent() { return 0xFFFF394F; }
    private int menuX() { return compact() ? 18 : 42; }
    private int menuY() { return compact() ? Math.max(76, height / 2 - 165) : Math.max(170, height / 2 - 170); }
    private int menuW() { return compact() ? Math.min(286, width - 36) : 292; }
    private int buttonH() { return compact() ? 34 : 42; }
    private int buttonGap() { return compact() ? 11 : 17; }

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
        for (int i = 0; i < 17; i++) {
            int x = i * Math.max(1, width) / 16 - 30;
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
        for (int i = 0; i < 6; i++) {
            int bandY = height / 3 + i * Math.max(12, height / 16);
            int bandX = Math.floorMod((int)(phase + i * 197L), Math.max(1, width + 340)) - 170;
            c.fillGradient(bandX, bandY, Math.min(width, bandX + width / 2 + 220), bandY + 30,
                    0x006D1821, 0x386C1722);
        }

        // Stylized red rain; short streaks, no graphic imagery.
        if (!CeroConfig.lowEndMode) {
            for (int i = 0; i < 115; i++) {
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
        float intro = Math.min(1.0f, elapsed / 260.0f);
        c.fill(0, 0, width, height, (int)(0x66000000 * (1.0f - intro)));
        int x = menuX(), y = menuY(), w = menuW(), bh = buttonH(), gap = buttonGap();
        int a = accent();
        int hoveredIndex = -1;
        for (int i = 0; i < 6; i++) {
            int yy = y + i * (bh + gap);
            if (mouseX >= x && mouseX <= x + w && mouseY >= yy && mouseY <= yy + bh) { hoveredIndex = i; break; }
        }
        if (hoveredIndex != lastHovered) {
            if (hoveredIndex >= 0) {
                CeroUiFeedback.playHover();
                rumbleIndex = hoveredIndex;
                rumbleStartedAt = System.currentTimeMillis();
            }
            lastHovered = hoveredIndex;
        }

        // Pixel-cut RUBY R insignia — no legacy C mark.
        int pulse = (int)(Math.sin(elapsed / 260.0) * 2.0);
        c.fill(x, y - 66, x + 5, y - 11, a);
        c.fill(x + 5, y - 66, x + 27, y - 61, a);
        c.fill(x + 22, y - 61, x + 27, y - 43, a);
        c.fill(x + 5, y - 45, x + 25, y - 40, a);
        c.fill(x + 14, y - 40, x + 20, y - 29, a);
        c.fill(x + 20, y - 29, x + 27, y - 11, a);
        c.fill(x - 3, y - 69, x + 31, y - 67, 0x44FF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY"), x + 38, y - 67, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT"), x + 38, y - 48, a);
        c.drawTextWithShadow(textRenderer, Text.literal("THE NETHER IS YOURS"), x + 38, y - 25, 0xFFB9A3A8);
        c.fill(x + 37, y - 14 + pulse, x + 110, y - 12 + pulse, 0xAAFF394F);

        String[] labels = {"SINGLEPLAYER", "MULTIPLAYER", "CLIENT SETTINGS", "COSMETICS", "OPTIONS", "UPDATE LOG"};
        String[] hints = {"Enter a world", "Find a server", "Modules and HUD", "Personalize Ruby", "Game settings", "What changed in RUBY"};
        for (int i = 0; i < labels.length; i++) {
            int yy = y + i * (bh + gap);
            boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= yy && mouseY <= yy + bh;
            long rumbleAge = System.currentTimeMillis() - rumbleStartedAt;
            int shake = hover && rumbleIndex == i && rumbleAge < 230
                    ? (int)Math.round(Math.sin(rumbleAge * 0.16) * 4.0 * (1.0 - rumbleAge / 230.0)) : 0;
            int bx = x + shake;
            if (hover) {
                rounded(c, bx - 3, yy - 3, w + 6, bh + 6, 0x35FF394F, 11);
                rounded(c, bx - 1, yy - 1, w + 2, bh + 2, 0x45FF394F, 10);
            }
            rounded(c, bx + (hover ? 4 : 0), yy, w - (hover ? 4 : 0), bh,
                    hover ? 0xF0A51D2A : 0xD9161015, 8);
            c.fill(bx + 11, yy + 7, bx + 13, yy + bh - 7, hover ? 0xFFFF6572 : 0xFF6D2530);
            c.drawTextWithShadow(textRenderer, Text.literal(labels[i]), bx + 23 + (hover ? 3 : 0),
                    yy + (compact() ? 5 : 7), 0xFFF7F0F1);
            if (!compact()) {
                c.drawTextWithShadow(textRenderer, Text.literal(hints[i]), bx + 23 + (hover ? 3 : 0),
                        yy + 23, 0xFFB39DA2);
            }
            c.drawTextWithShadow(textRenderer, Text.literal("›"), bx + w - 18, yy + (bh / 2 - 4), hover ? a : 0xFF9B5962);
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

        int quitX = width - 154;
        boolean quitHover = mouseX >= quitX && mouseX <= width - 18 && mouseY >= 16 && mouseY <= 54;
        rounded(c, quitX - (quitHover ? 3 : 0), 16, 136 + (quitHover ? 3 : 0), 36,
                quitHover ? 0xFFFF394F : 0xDD321018, 9);
        c.fill(quitX + 9, 23, quitX + 12, 45, quitHover ? 0xFFFFFFFF : 0xFFFF6575);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("QUIT GAME"), quitX + 76, 29,
                quitHover ? 0xFFFFFFFF : 0xFFE8DDE0);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY CLIENT  /  FABRIC 1.21.11"), 18, height - 23, 0xFFC2AEB2);
        c.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLIENT MENU"), Math.max(18, width - 210), height - 23, 0xFFFF8994);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() != 0) return super.mouseClicked(click, doubleClick);
        CeroUiFeedback.playClick();
        double mx = click.x(), my = click.y();
        int x = menuX(), y = menuY(), w = menuW(), bh = buttonH(), gap = buttonGap();
        if (mx >= width - 154 && mx <= width - 18 && my >= 16 && my <= 54) {
            MinecraftClient.getInstance().scheduleStop();
            return true;
        }
        if (mx >= x && mx <= x + w) {
            int index = (int)((my - y) / (bh + gap));
            if (index >= 0 && index < 7) {
                int rowY = y + index * (bh + gap);
                if (my < rowY || my > rowY + bh) return super.mouseClicked(click, doubleClick);
                MinecraftClient mc = MinecraftClient.getInstance();
                switch (index) {
                    case 0 -> mc.setScreen(new CeroWorldSelectScreen(this));
                    case 1 -> mc.setScreen(new CeroServerSelectScreen(this));
                    case 2 -> mc.setScreen(new CeroScreen());
                    case 3 -> mc.setScreen(new CeroCosmeticsScreen(this));
                    case 4 -> mc.setScreen(new CeroOptionsScreen(this, mc.options));
                    case 5 -> mc.setScreen(new CeroUpdateLogScreen(this));
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { if (parent != null) MinecraftClient.getInstance().setScreen(parent);
        CeroUiFeedback.playBack(); }
    @Override public boolean shouldPause() { return true; }
}
