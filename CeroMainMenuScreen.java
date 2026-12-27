package gg.cero.client;


import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public final class CeroMainMenuScreen extends Screen {
    private static Text retro(Text text) { return text.copy().styled(style -> style.withFont(new net.minecraft.text.StyleSpriteSource.Font(Identifier.of("cero", "retro")))); }

    private final long openedAt = System.currentTimeMillis();

    public CeroMainMenuScreen() { super(retro(Text.literal("CERO Client"))); }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFF8CCBFF;
            case 2 -> 0xFF8AD8B5;
            case 3 -> 0xFFFFC27A;
            default -> 0xFF8FB8FF;
        };
    }

    @Override protected void init() { }

    private boolean compactLayout() { return width < 650 || height < 500; }
    private int buttonTop() { return compactLayout() ? Math.max(86, height / 2 - 102) : height / 2 - 15; }
    private int buttonLeft() { return compactLayout() ? Math.max(12, width / 2 - Math.min(286, width - 24) / 2) : Math.max(24, width / 2 - 300); }
    private int buttonWidth() { return compactLayout() ? Math.max(120, width - 24) : Math.min(286, width / 2 - 45); }

    private void rounded(DrawContext c, int x, int y, int w, int h, int color, int r) {
        int radius = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        c.fill(x + radius, y, x + w - radius, y + h, color);
        c.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            int inset = (int)Math.ceil(radius - Math.sqrt(radius * radius - (radius - row - 0.5) * (radius - row - 0.5)));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            c.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int a = accent();
        int top = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF182536; case 2 -> 0xFF1A2A30; case 3 -> 0xFF2A2434; default -> 0xFF1B202A;
        };
        int bottom = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF0D131D; case 2 -> 0xFF0E171D; case 3 -> 0xFF12151F; default -> 0xFF0D1118;
        };
        c.fillGradient(0, 0, width, height, top, bottom);
        c.fillGradient(0, 0, width, height / 3, 0x183E66B8, 0x00000000);

        if (CeroConfig.menuDecorations && !CeroConfig.lowEndMode) {
            for (int i = 0; i < 70; i++) {
                int sx = Math.floorMod(i * 131 + 47, Math.max(1, width));
                int drift = (int)((elapsed / (i % 4 + 5)) % Math.max(1, height));
                int sy = Math.floorMod(i * 71 + 19 - drift, Math.max(1, height));
                int size = i % 13 == 0 ? 2 : 1;
                c.fill(sx, sy, sx + size, sy + size, i % 4 == 0 ? 0x77FFFFFF : 0x30FFFFFF);
            }
        }

        // Floating top navigation and circular CERO mark.
        rounded(c, 18, 14, width - 36, 54, 0xD0141C27, 22);
        rounded(c, 28, 21, 38, 38, 0xFF080A10, 10);
        c.fill(36, 27, 58, 33, 0xFFFFFFFF);
        c.fill(32, 31, 39, 47, 0xFFFFFFFF);
        c.fill(36, 45, 58, 51, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO")), 76, 25, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CLIENT")), 76, 40, a);

        int navY = 35;
        if (!compactLayout()) {
            c.drawTextWithShadow(textRenderer, retro(Text.literal("PLAY")), width / 2 - 100, navY, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("COMMUNITY")), width / 2 - 42, navY, 0xFF9AA2B3);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("SETTINGS")), width / 2 + 65, navY, 0xFF9AA2B3);
            rounded(c, width - 119, 25, 88, 32, 0xFF202B39, 16);
            c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("1.21.11")), width - 75, 36, 0xFFB9C0CF);
        }

        int left = buttonLeft(), bw = buttonWidth(), by = buttonTop();
        int panelX = compactLayout() ? width + 10 : left + bw + 30;
        int panelW = Math.max(170, Math.min(340, width - panelX - 25));

        if (!compactLayout()) {
        c.drawTextWithShadow(textRenderer, retro(Text.literal("YOUR GAME.")), left + 2, height / 2 - 151, 0xFFB6BAC7);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("YOUR STYLE.")), left + 2, height / 2 - 128, 0xFFFFFFFF);
        rounded(c, left + 2, height / 2 - 103, 62, 3, a, 2);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("A client experience built around you.")), left + 2, height / 2 - 88, 0xFFAAB6C7);

        drawButton(c, left, by, bw, 42, "SINGLEPLAYER", "Enter your world", mouseX, mouseY, a);
        drawButton(c, left, by + 52, bw, 42, "MULTIPLAYER", "Connect to a server", mouseX, mouseY, a);
        drawButton(c, left, by + 104, bw, 42, "OPTIONS", "Customize Minecraft", mouseX, mouseY, a);
        drawButton(c, left, by + 156, bw, 42, "QUIT GAME", "Close Minecraft", mouseX, mouseY, a);

        rounded(c, panelX, height / 2 - 155, panelW, 306, 0xC90C1019, 22);
        rounded(c, panelX + 17, height / 2 - 136, 42, 42, 0x30222222 | (a & 0x00FFFFFF), 21);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("✦")), panelX + 38, height / 2 - 122, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO EXPERIENCE")), panelX + 18, height / 2 - 78, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("A cleaner way to play.")), panelX + 18, height / 2 - 56, 0xFFFFFFFF);
        feature(c, panelX + 16, height / 2 - 20, panelW - 32, "01", "PERSONAL HUD", "Your information, your layout.", a);
        feature(c, panelX + 16, height / 2 + 45, panelW - 32, "02", "VISUAL THEMES", "Color profiles and atmosphere.", a);
        feature(c, panelX + 16, height / 2 + 110, panelW - 32, "03", "LIGHTWEIGHT", "Simple client-side options.", a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("RIGHT SHIFT  •  OPEN CLICKGUI")), panelX + 18, height / 2 + 133, 0xFF858D9D);
        } else {
            c.drawTextWithShadow(textRenderer, retro(Text.literal("YOUR GAME. YOUR STYLE.")), left + 2, 73, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("Choose where to play")), left + 2, 92, 0xFFAAB6C7);
            drawButton(c, left, by, bw, 42, "SINGLEPLAYER", "Enter your world", mouseX, mouseY, a);
            drawButton(c, left, by + 52, bw, 42, "MULTIPLAYER", "Connect to a server", mouseX, mouseY, a);
            drawButton(c, left, by + 104, bw, 42, "OPTIONS", "Customize Minecraft", mouseX, mouseY, a);
            drawButton(c, left, by + 156, bw, 42, "QUIT GAME", "Close Minecraft", mouseX, mouseY, a);
            rounded(c, left, by + 211, bw, 38, 0xD0141C27, 14);
            c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("RIGHT SHIFT  •  CERO MENU")), left + bw / 2, by + 225, a);
        }

        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO CLIENT  /  v1.2.7")), 25, height - 24, 0xFF70798A);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("MADE FOR YOUR MINECRAFT")), width - 205, height - 24, 0xFF70798A);
        super.render(c, mouseX, mouseY, delta);
    }

    private void drawButton(DrawContext c, int x, int y, int w, int h, String title, String sub,
                            int mx, int my, int a) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        rounded(c, x, y, w, h, hover ? 0xFF2A3748 : 0xD9161B27, 19);
        rounded(c, x + 8, y + 8, 3, h - 16, hover ? a : 0xFF3A4859, 2);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 22, y + 8, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(sub)), x + 22, y + 23, 0xFF9EADBF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("›")), x + w - 22, y + 12, hover ? a : 0xFF7F8899);
    }

    private void feature(DrawContext c, int x, int y, int w, String number, String title, String sub, int a) {
        rounded(c, x, y, w, 53, 0xFF151A25, 14);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(number)), x + 10, y + 9, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 42, y + 8, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(sub)), x + 42, y + 26, 0xFF9EADBF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        int x = buttonLeft(), y = buttonTop(), w = buttonWidth();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (compactLayout()) {
            if (mx >= x && mx <= x + w && my >= y + 211 && my <= y + 249) {
                mc.setScreen(new CeroScreen());
                return true;
            }
        } else {
            int panelX = x + w + 30;
            int panelW = Math.max(170, Math.min(340, width - panelX - 25));
            if (mx >= panelX + 12 && mx <= panelX + panelW - 12 && my >= height / 2 + 125 && my <= height / 2 + 151) {
                mc.setScreen(new CeroScreen());
                return true;
            }
        }
        if (mx >= x && mx <= x + w && my >= y && my <= y + 205) {
            int index = (int)((my - y) / 52);
            switch (index) {
                case 0 -> mc.setScreen(new SelectWorldScreen(this));
                case 1 -> mc.setScreen(new MultiplayerScreen(this));
                case 2 -> mc.setScreen(new OptionsScreen(this, mc.options));
                case 3 -> mc.scheduleStop();
            }
            return true;
        }
        if (my >= 14 && my <= 68 && mx >= width / 2 + 55 && mx <= width / 2 + 140) {
            mc.setScreen(new OptionsScreen(this, mc.options));
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { }
    @Override public boolean shouldPause() { return true; }
}
