package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class CeroMainMenuScreen extends Screen {
    private static Text retro(Text text) {
        return text.copy().styled(style -> style.withFont(new net.minecraft.text.StyleSpriteSource.Font(Identifier.of("cero", "retro"))));
    }

    private final Screen parent;
    private final long openedAt = System.currentTimeMillis();

    public CeroMainMenuScreen() { this(null); }
    public CeroMainMenuScreen(Screen parent) {
        super(retro(Text.literal("CERO CLIENT")));
        this.parent = parent;
    }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFF8CCBFF;
            case 2 -> 0xFF83E0BD;
            case 3 -> 0xFFFFC47D;
            default -> 0xFFB59BFF;
        };
    }

    private boolean compact() { return width < 760 || height < 520; }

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

    private void tree(DrawContext c, int x, int base, int scale, int color) {
        c.fill(x + 7 * scale, base - 44 * scale, x + 12 * scale, base, color);
        c.fill(x - 7 * scale, base - 47 * scale, x + 26 * scale, base - 28 * scale, color);
        c.fill(x - 13 * scale, base - 35 * scale, x + 32 * scale, base - 18 * scale, color);
        c.fill(x - 2 * scale, base - 58 * scale, x + 21 * scale, base - 42 * scale, color);
    }

    private void background(DrawContext c, long elapsed) {
        int top = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF111B30;
            case 2 -> 0xFF102A2A;
            case 3 -> 0xFF38251F;
            default -> 0xFF191724;
        };
        int bottom = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF090D18;
            case 2 -> 0xFF071614;
            case 3 -> 0xFF170F18;
            default -> 0xFF0A0B12;
        };
        c.fillGradient(0, 0, width, height, top, bottom);
        c.fillGradient(0, height / 4, width, height * 3 / 4, 0x344C4568, 0x00101420);
        int horizon = height * 3 / 4;
        for (int i = 0; i < 18; i++) {
            int x = i * Math.max(1, width) / 17 - 22;
            tree(c, x, horizon + (i % 4) * 5, 1 + i % 3, i % 2 == 0 ? 0xFF14151E : 0xFF1B1C28);
        }
        tree(c, 20, height + 18, 4, 0xFF0A0B11);
        tree(c, width - 68, height + 18, 5, 0xFF0A0B11);
        int drift = (int)((elapsed / 100L) % Math.max(1, width + 260)) - 260;
        for (int i = 0; i < 5; i++) {
            int y = height / 2 + i * Math.max(15, height / 13);
            int x = Math.floorMod(drift + i * 191, Math.max(1, width + 200)) - 100;
            c.fillGradient(x, y, Math.min(width, x + width / 2 + 190), y + 28, 0x003A3B55, 0x284B4664);
        }
        c.fillGradient(0, horizon - 12, width, height, 0x00101018, 0xC0090A10);
        if (CeroConfig.menuDecorations && !CeroConfig.lowEndMode) {
            for (int i = 0; i < 100; i++) {
                int x = Math.floorMod(i * 97 + (int)(elapsed / (i % 4 + 3)), Math.max(1, width));
                int y = Math.floorMod(i * 53 + (int)(elapsed / (i % 5 + 4)), Math.max(1, height));
                c.fill(x, y, x + 1, y + 7 + i % 4, i % 5 == 0 ? 0x667E91B8 : 0x3C9A8AB4);
            }
        }
        c.fillGradient(0, 0, width, height, 0x18100F1C, 0x50100F1A);
    }

    private int panelX() { return compact() ? 16 : Math.max(34, width / 2 - 440); }
    private int panelY() { return compact() ? Math.max(86, height / 2 - 190) : Math.max(100, height / 2 - 205); }
    private int panelW() { return compact() ? width - 32 : Math.min(900, width - 68); }
    private int panelH() { return compact() ? Math.min(420, height - panelY() - 22) : Math.min(420, height - 140); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;
        int a = accent();
        background(c, elapsed);
        int x = panelX(), y = panelY(), w = panelW(), h = panelH();
        rounded(c, x, y, w, h, 0xD90E1019, 22);
        rounded(c, x + 1, y + 1, w - 2, h - 2, 0x351F2030, 21);
        c.fill(x + 22, y + 20, x + 26, y + 54, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO CLIENT")), x + 40, y + 22, 0xFFF7F3FF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("DAWN-INSPIRED CLIENT EXPERIENCE")), x + 40, y + 42, 0xFFB8B1C9);
        rounded(c, x + w - 145, y + 22, 112, 25, 0xFF242333, 10);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("FABRIC 1.21.11")), x + w - 89, y + 31, a);

        int bx = x + 28;
        int by = y + 91;
        int bw = compact() ? Math.min(300, w - 56) : 330;
        c.drawTextWithShadow(textRenderer, retro(Text.literal("WELCOME BACK")), bx + 2, by - 29, 0xFFB8B3C9);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("MAKE THE GAME YOURS.")), bx + 2, by - 10, 0xFFFFFFFF);
        String[] labels = {"SINGLEPLAYER", "MULTIPLAYER", "CERO CLIENT", "COSMETICS", "OPTIONS", "QUIT GAME"};
        String[] hints = {"Play a saved world", "Join your favourite server", "Modules and settings", "Style your CERO client", "Minecraft settings", "Close the game"};
        int gap = 7, bh = compact() ? 39 : 43;
        for (int i = 0; i < labels.length; i++) {
            int yy = by + i * (bh + gap);
            boolean hover = mouseX >= bx && mouseX <= bx + bw && mouseY >= yy && mouseY <= yy + bh;
            rounded(c, bx + (hover ? 4 : 0), yy, bw - (hover ? 4 : 0), bh,
                    hover ? 0xEF302D42 : 0xD91A1B27, 11);
            rounded(c, bx + 11, yy + 8, 3, bh - 16, hover ? a : 0xFF65558F, 2);
            c.drawTextWithShadow(textRenderer, retro(Text.literal(labels[i])), bx + 25 + (hover ? 4 : 0), yy + 8, 0xFFF5F1FC);
            c.drawTextWithShadow(textRenderer, retro(Text.literal(hints[i])), bx + 25 + (hover ? 4 : 0), yy + 24, 0xFFAAA6BA);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("›")), bx + bw - 20, yy + 13, hover ? a : 0xFFB5A0FF);
        }

        if (!compact()) {
            int rx = x + 400, rw = w - 428;
            rounded(c, rx, by - 2, rw, 166, 0xB91B1C29, 17);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("THE CERO EXPERIENCE")), rx + 20, by + 17, a);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("BUILT AROUND YOUR PLAYSTYLE")), rx + 20, by + 43, 0xFFF4F0FA);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("Performance controls")), rx + 20, by + 78, 0xFFBDB8CC);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("Custom HUD and keybinds")), rx + 20, by + 98, 0xFFBDB8CC);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("Visual themes and cosmetics")), rx + 20, by + 118, 0xFFBDB8CC);
            rounded(c, rx + 20, by + 145, Math.min(132, rw - 40), 3, a, 2);

            int infoY = by + 184;
            rounded(c, rx, infoY, rw, 94, 0xA914151F, 15);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("QUICK CONTROLS")), rx + 18, infoY + 16, 0xFFF2EFF8);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("RIGHT SHIFT  /  CLIENT MENU")), rx + 18, infoY + 40, 0xFFB7A7E9);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("V  /  FREELOOK      Z  /  ZOOM")), rx + 18, infoY + 61, 0xFFBDB8CC);
        }
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO CLIENT  •  v1.2.8")), 25, height - 24, 0xFFD0CADD);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("PLAY  /  CUSTOMIZE  /  REPEAT")), Math.max(25, width - 240), height - 24, 0xFFB9A7FF);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        int x = panelX(), y = panelY(), bx = x + 28;
        int bw = compact() ? Math.min(300, panelW() - 56) : 330;
        int by = y + 91, bh = compact() ? 39 : 43, gap = 7;
        if (mx >= bx && mx <= bx + bw) {
            int index = (int)((my - by) / (bh + gap));
            if (index >= 0 && index < 6) {
                int rowY = by + index * (bh + gap);
                if (my < rowY || my > rowY + bh) return super.mouseClicked(click, doubleClick);
                MinecraftClient mc = MinecraftClient.getInstance();
                switch (index) {
                    case 0 -> mc.setScreen(new SelectWorldScreen(this));
                    case 1 -> mc.setScreen(new MultiplayerScreen(this));
                    case 2 -> mc.setScreen(new CeroScreen());
                    case 3 -> mc.setScreen(new CeroCosmeticsScreen(this));
                    case 4 -> mc.setScreen(new OptionsScreen(this, mc.options));
                    case 5 -> mc.scheduleStop();
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { if (parent != null) MinecraftClient.getInstance().setScreen(parent); }
    @Override public boolean shouldPause() { return true; }
}
