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
    private static Text retro(Text text) {
        return text.copy().styled(style -> style.withFont(
            new net.minecraft.text.StyleSpriteSource.Font(Identifier.of("cero", "retro"))));
    }

    private final long openedAt = System.currentTimeMillis();

    public CeroMainMenuScreen() {
        super(retro(Text.literal("CERO CLIENT")));
    }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFF8CCBFF;
            case 2 -> 0xFF8AD8B5;
            case 3 -> 0xFFFFC27A;
            default -> 0xFFB45CFF;
        };
    }

    @Override protected void init() { }

    private boolean compactLayout() { return width < 700 || height < 520; }
    private int buttonLeft() { return compactLayout() ? 18 : Math.max(28, width / 2 - 420); }
    private int buttonTop() { return compactLayout() ? Math.max(112, height / 2 - 92) : height / 2 - 34; }
    private int buttonWidth() { return compactLayout() ? Math.max(170, Math.min(300, width - 36)) : 292; }

    private void rounded(DrawContext c, int x, int y, int w, int h, int color, int r) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        c.fill(x + radius, y, x + w - radius, y + h, color);
        c.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            int inset = (int)Math.ceil(radius - Math.sqrt(radius * radius -
                (radius - row - 0.5) * (radius - row - 0.5)));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            c.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    private void tree(DrawContext c, int x, int base, int scale, int shade) {
        c.fill(x + 7 * scale, base - 44 * scale, x + 12 * scale, base, shade);
        c.fill(x - 5 * scale, base - 48 * scale, x + 24 * scale, base - 29 * scale, shade);
        c.fill(x - 12 * scale, base - 37 * scale, x + 31 * scale, base - 20 * scale, shade);
        c.fill(x - 2 * scale, base - 58 * scale, x + 20 * scale, base - 42 * scale, shade);
    }

    private void drawRainyWorld(DrawContext c, long elapsed) {
        c.fillGradient(0, 0, width, height, 0xFF111321, 0xFF080B12);
        c.fillGradient(0, height / 5, width, height * 3 / 4, 0x302A2850, 0x00101420);

        // Distant blocky forest silhouettes.
        int horizon = height * 3 / 4;
        for (int i = 0; i < 17; i++) {
            int x = i * Math.max(1, width) / 16 - 20;
            int scale = 1 + (i % 3);
            tree(c, x, horizon + (i % 4) * 5, scale, i % 2 == 0 ? 0xFF111521 : 0xFF151827);
        }
        // Dark foreground trees frame the scene.
        tree(c, 28, height + 18, 4, 0xFF080C13);
        tree(c, width - 82, height + 20, 5, 0xFF090D15);
        tree(c, width - 210, height + 12, 3, 0xFF0B1019);

        // Fog layers drifting gently across the forest.
        int drift = (int)((elapsed / 95L) % Math.max(1, width + 260)) - 260;
        for (int i = 0; i < 4; i++) {
            int y = height / 2 + i * Math.max(18, height / 12);
            int x = Math.floorMod(drift + i * 173, Math.max(1, width + 180)) - 90;
            c.fillGradient(x, y, Math.min(width, x + width / 2 + 180), y + 24,
                0x002D3150, 0x283C405B);
        }
        c.fillGradient(0, height / 2, width, height, 0x00101420, 0xB0080B12);

        // Rain streaks, kept lightweight for weaker machines.
        if (!CeroConfig.lowEndMode && CeroConfig.menuDecorations) {
            for (int i = 0; i < 115; i++) {
                int x = Math.floorMod(i * 97 + (int)(elapsed / (i % 4 + 3)), Math.max(1, width));
                int y = Math.floorMod(i * 53 + (int)(elapsed / (i % 5 + 4)), Math.max(1, height));
                c.fill(x, y, x + 1, y + 7 + i % 5, i % 5 == 0 ? 0x668D9BC5 : 0x3C8994B4);
            }
        }
        // Low horizon glow and wet-ground reflections.
        c.fillGradient(0, horizon - 8, width, horizon + 38, 0x003B3B58, 0x38242A42);
        for (int i = 0; i < 9; i++) {
            int x = width * (3 + i % 4) / 7;
            int y = horizon + 18 + i * 7;
            c.fill(x, y, x + 1 + i % 3, y + 1, 0x443E3A59);
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;
        int a = accent();
        drawRainyWorld(c, elapsed);

        // Dark overlay keeps every control readable over the moving scene.
        c.fillGradient(0, 0, width, height, 0x30100D1C, 0x68100C18);

        // Brand and small top-right utility controls.
        rounded(c, 22, 20, 42, 42, 0xD5090B14, 12);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("C")), 43, 32, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO CLIENT")), 78, 24, 0xFFF5EEFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("MINECRAFT 1.21.11")), 79, 42, 0xFFB5A8C8);

        if (!compactLayout()) {
            utility(c, width - 158, 24, "SETTINGS", mouseX, mouseY, a);
            utility(c, width - 76, 24, "EXIT", mouseX, mouseY, a);
        }

        int x = buttonLeft(), y = buttonTop(), w = buttonWidth();
        c.drawTextWithShadow(textRenderer, retro(Text.literal("WELCOME TO")), x + 2, y - 78, 0xFFBEB4D0);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO CLIENT")), x, y - 55, 0xFFFFFFFF);
        rounded(c, x + 2, y - 30, 86, 3, a, 2);

        drawButton(c, x, y, w, 43, "SINGLEPLAYER", "Enter your world", mouseX, mouseY, a, 0);
        drawButton(c, x, y + 52, w, 43, "MULTIPLAYER", "Connect to a server", mouseX, mouseY, a, 1);
        drawButton(c, x, y + 104, w, 43, "SETTINGS", "Customize your game", mouseX, mouseY, a, 2);
        drawButton(c, x, y + 156, w, 43, "COSMETICS", "Your CERO appearance", mouseX, mouseY, a, 3);
        drawButton(c, x, y + 208, w, 43, "QUIT GAME", "Close Minecraft", mouseX, mouseY, a, 4);

        if (!compactLayout()) {
            int panelW = Math.min(350, Math.max(280, width / 3));
            int panelX = width - panelW - 28;
            int panelY = height - 178;
            rounded(c, panelX, panelY, panelW, 146, 0xD9090B14, 18);
            rounded(c, panelX + 14, panelY + 14, 4, 18, a, 2);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO NEWS")), panelX + 28, panelY + 17, 0xFFF2E9FF);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("THE NEW CERO EXPERIENCE")), panelX + 18, panelY + 49, a);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("Fresh visuals. Custom keybinds.")), panelX + 18, panelY + 73, 0xFFE0D9EA);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("More ways to make it yours.")), panelX + 18, panelY + 91, 0xFFB7B0C5);
            rounded(c, panelX + 18, panelY + 117, 112, 3, a, 2);
        }

        rounded(c, 22, height - 37, 164, 22, 0x99090B14, 8);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CERO CLIENT  /  v1.2.7")), 31, height - 30, 0xFFD2C5E7);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("PLAY BETTER. WITH CERO.")), Math.max(22, width - 224), height - 29, 0xFFBCA7E0);
        super.render(c, mouseX, mouseY, delta);
    }

    private void utility(DrawContext c, int x, int y, String label, int mx, int my, int a) {
        boolean hover = mx >= x && mx <= x + 72 && my >= y && my <= y + 34;
        rounded(c, x, y, 72, 34, hover ? 0xE02A1C3B : 0xC90D101A, 10);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal(label)), x + 36, y + 12, hover ? a : 0xFFD5CBE2);
    }

    private void drawButton(DrawContext c, int x, int y, int w, int h, String title, String sub,
                            int mx, int my, int a, int index) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        int slide = hover ? 4 : 0;
        rounded(c, x + slide, y, w - slide, h, hover ? 0xE52B1740 : 0xD90A0C16, 12);
        rounded(c, x + slide, y + 7, 3, h - 14, hover ? a : 0xFF53356D, 2);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 18 + slide, y + 7, 0xFFF8F2FF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(sub)), x + 18 + slide, y + 23, 0xFFB7AFC7);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("›")), x + w - 20, y + 12, hover ? a : 0xFF9383AA);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        int x = buttonLeft(), y = buttonTop(), w = buttonWidth();
        MinecraftClient mc = MinecraftClient.getInstance();

        if (!compactLayout() && my >= 24 && my <= 58) {
            if (mx >= width - 158 && mx <= width - 86) {
                mc.setScreen(new OptionsScreen(this, mc.options));
                return true;
            }
            if (mx >= width - 76 && mx <= width - 4) {
                mc.scheduleStop();
                return true;
            }
        }

        if (mx >= x - 2 && mx <= x + w + 8 && my >= y && my <= y + 251) {
            int index = (int)((my - y) / 52);
            switch (index) {
                case 0 -> mc.setScreen(new SelectWorldScreen(this));
                case 1 -> mc.setScreen(new MultiplayerScreen(this));
                case 2 -> mc.setScreen(new OptionsScreen(this, mc.options));
                case 3 -> mc.setScreen(new CeroScreen());
                case 4 -> mc.scheduleStop();
                default -> { return super.mouseClicked(click, doubleClick); }
            }
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { }
    @Override public boolean shouldPause() { return true; }
}
