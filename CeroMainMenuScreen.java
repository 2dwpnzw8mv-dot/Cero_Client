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
    private long openedAt;

    public CeroMainMenuScreen() { super(Text.literal("CERO Client")); }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFF54D8E8;
            case 2 -> 0xFF62D69B;
            case 3 -> 0xFFFFB65F;
            default -> 0xFF9B7BFF;
        };
    }

    @Override protected void init() { openedAt = System.currentTimeMillis(); }

    private int buttonTop() { return height / 2 - 6; }
    private int buttonLeft() { return Math.max(28, width / 2 - 330); }
    private int buttonWidth() { return Math.min(310, width / 2 - 55); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int a = accent();
        int top = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF0B1B31;
            case 2 -> 0xFF102A2C;
            case 3 -> 0xFF351C35;
            default -> 0xFF151326;
        };
        int bottom = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF070B16;
            case 2 -> 0xFF071512;
            case 3 -> 0xFF130D20;
            default -> 0xFF080910;
        };
        c.fillGradient(0, 0, width, height, top, bottom);
        // Atmospheric glow fields
        c.fillGradient(0, 0, width, height / 3, 0x183E66B8, 0x00000000);
        c.fillGradient(width / 2, height / 4, width, height, 0x00000000, 0x1A8B62C9);
        c.fill(0, 0, width, 2, a);

        if (CeroConfig.menuDecorations && !CeroConfig.lowEndMode) {
            for (int i = 0; i < 95; i++) {
                int sx = Math.floorMod(i * 131 + 47, Math.max(1, width));
                int sy = Math.floorMod(i * 71 + 19, Math.max(1, height));
                int size = i % 13 == 0 ? 2 : 1;
                int alpha = i % 4 == 0 ? 0x77FFFFFF : 0x30FFFFFF;
                c.fill(sx, sy, sx + size, sy + size, alpha);
            }
        }

        // Top navigation
        c.fill(24, 20, 58, 54, a);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("C"), 41, 31, 0xFF090A10);
        c.drawTextWithShadow(textRenderer, Text.literal("CERO"), 70, 24, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT"), 70, 38, a);
        c.drawTextWithShadow(textRenderer, Text.literal("HOME     COMMUNITY     SETTINGS"), 190, 33, 0xFF9AA2B3);
        c.drawTextWithShadow(textRenderer, Text.literal("1.21.11  •  FABRIC"), width - 145, 33, 0xFF858D9D);

        int left = buttonLeft(), bw = buttonWidth(), by = buttonTop();
        int right = Math.min(width - 26, left + bw + 34);
        int rightW = Math.max(170, right - (left + bw + 34));
        // Hero
        c.drawTextWithShadow(textRenderer, Text.literal("YOUR GAME."), left, height / 2 - 155, 0xFFB6BAC7);
        c.drawTextWithShadow(textRenderer, Text.literal("YOUR STYLE."), left, height / 2 - 132, 0xFFFFFFFF);
        c.fill(left, height / 2 - 105, left + 76, height / 2 - 102, a);
        c.drawTextWithShadow(textRenderer, Text.literal("A client experience built around you."), left, height / 2 - 87, 0xFF9CA4B4);

        drawButton(c, left, by, bw, 38, "SINGLEPLAYER", "Enter your world", mouseX, mouseY, a, 0);
        drawButton(c, left, by + 48, bw, 38, "MULTIPLAYER", "Connect to a server", mouseX, mouseY, a, 1);
        drawButton(c, left, by + 96, bw, 38, "OPTIONS", "Customize Minecraft", mouseX, mouseY, a, 2);
        drawButton(c, left, by + 144, bw, 38, "QUIT GAME", "Close Minecraft", mouseX, mouseY, a, 3);

        // Right-side feature panel
        int panelX = left + bw + 34;
        int panelW = Math.max(170, Math.min(360, width - panelX - 28));
        int panelY = height / 2 - 158;
        c.fill(panelX, panelY, panelX + panelW, panelY + 306, 0xC90C1019);
        c.fill(panelX, panelY, panelX + panelW, panelY + 2, a);
        c.drawTextWithShadow(textRenderer, Text.literal("CERO EXPERIENCE"), panelX + 18, panelY + 19, a);
        c.drawTextWithShadow(textRenderer, Text.literal("A cleaner way to play."), panelX + 18, panelY + 41, 0xFFFFFFFF);
        feature(c, panelX + 18, panelY + 78, panelW - 36, "01", "PERSONAL HUD", "Your information, your layout.", a);
        feature(c, panelX + 18, panelY + 143, panelW - 36, "02", "VISUAL THEMES", "Color profiles and atmosphere.", a);
        feature(c, panelX + 18, panelY + 208, panelW - 36, "03", "LIGHTWEIGHT", "Simple client-side options.", a);
        c.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  OPEN CLICKGUI"), panelX + 18, panelY + 279, 0xFF858D9D);

        c.drawTextWithShadow(textRenderer, Text.literal("CERO CLIENT  /  v1.2.4"), 25, height - 24, 0xFF70798A);
        c.drawTextWithShadow(textRenderer, Text.literal("MADE FOR YOUR MINECRAFT"), width - 205, height - 24, 0xFF70798A);
        super.render(c, mouseX, mouseY, delta);
    }

    private void drawButton(DrawContext c, int x, int y, int w, int h, String title, String sub,
                            int mx, int my, int a, int index) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        c.fill(x, y, x + w, y + h, hover ? 0xFF252B3A : 0xFF151A25);
        c.fill(x, y, x + 3, y + h, hover ? a : 0xFF343B4A);
        c.drawTextWithShadow(textRenderer, Text.literal(title), x + 15, y + 7, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal(sub), x + 15, y + 21, 0xFF929BAC);
        c.drawTextWithShadow(textRenderer, Text.literal("›"), x + w - 22, y + 11, hover ? a : 0xFF7F8899);
    }

    private void feature(DrawContext c, int x, int y, int w, String number, String title, String sub, int a) {
        c.fill(x, y, x + w, y + 53, 0xFF151A25);
        c.drawTextWithShadow(textRenderer, Text.literal(number), x + 10, y + 9, a);
        c.drawTextWithShadow(textRenderer, Text.literal(title), x + 42, y + 8, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal(sub), x + 42, y + 26, 0xFF929BAC);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        int x = buttonLeft(), y = buttonTop(), w = buttonWidth();
        if (mx >= x && mx <= x + w && my >= y && my <= y + 182) {
            int index = (int) ((my - y) / 48);
            MinecraftClient mc = MinecraftClient.getInstance();
            switch (index) {
                case 0 -> mc.setScreen(new SelectWorldScreen(this));
                case 1 -> mc.setScreen(new MultiplayerScreen(this));
                case 2 -> mc.setScreen(new OptionsScreen(this, mc.options));
                case 3 -> mc.scheduleStop();
            }
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public void close() { }
    @Override public boolean shouldPause() { return true; }
}
