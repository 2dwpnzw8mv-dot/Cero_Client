package gg.cero.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CeroMainMenuScreen extends Screen {
    private static final int MUTED = 0xFF9693A3;

    public CeroMainMenuScreen() {
        super(Text.literal("CERO Client"));
    }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFF58D6E8;
            case 2 -> 0xFF65D69A;
            case 3 -> 0xFFFFB45E;
            default -> 0xFFAA8BFF;
        };
    }

    @Override
    protected void init() {
        int center = width / 2;
        int buttonWidth = Math.min(230, width - 40);
        int left = center - buttonWidth / 2;
        int top = height / 2 - 4;

        addDrawableChild(ButtonWidget.builder(Text.literal("SINGLEPLAYER"),
                button -> client.setScreen(new SelectWorldScreen(this)))
                .dimensions(left, top, buttonWidth, 24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("MULTIPLAYER"),
                button -> client.setScreen(new MultiplayerScreen(this)))
                .dimensions(left, top + 31, buttonWidth, 24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("OPTIONS"),
                button -> client.setScreen(new OptionsScreen(this, client.options)))
                .dimensions(left, top + 62, buttonWidth, 24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("QUIT"),
                button -> client.scheduleStop())
                .dimensions(left, top + 93, buttonWidth, 24).build());
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int accent = accent();
        int topColor = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF071526;
            case 2 -> 0xFF102B2C;
            case 3 -> 0xFF321B2B;
            default -> 0xFF11101F;
        };
        int bottomColor = switch (CeroConfig.menuSkyTheme) {
            case 1 -> 0xFF080B16;
            case 2 -> 0xFF081613;
            case 3 -> 0xFF120D1C;
            default -> 0xFF07070C;
        };
        c.fillGradient(0, 0, width, height, topColor, bottomColor);
        c.fill(0, 0, width, 3, accent);

        if (CeroConfig.menuDecorations) {
            // Lightweight deterministic stars; no random allocation per frame.
            for (int i = 0; i < 54; i++) {
                int sx = Math.floorMod(i * 97 + 31, Math.max(1, width));
                int sy = Math.floorMod(i * 53 + 17, Math.max(1, height));
                int size = (i % 9 == 0) ? 2 : 1;
                int alpha = (i % 3 == 0) ? 0x66FFFFFF : 0x35FFFFFF;
                c.fill(sx, sy, sx + size, sy + size, alpha);
            }
            c.fill(width / 2 - 70, height / 2 - 103, width / 2 + 70, height / 2 - 102, 0x228888FF);
            c.fill(width / 2 - 52, height / 2 - 98, width / 2 + 52, height / 2 - 97, 0x228888FF);
        }

        int center = width / 2;
        int panelWidth = Math.min(430, width - 24);
        int panelLeft = center - panelWidth / 2;
        int panelTop = height / 2 - 139;
        int panelBottom = Math.min(height - 12, height / 2 + 139);

        c.fill(panelLeft, panelTop, panelLeft + panelWidth, panelBottom, 0xE8090A10);
        c.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 1, 0x55FFFFFF);
        c.fill(panelLeft, panelTop, panelLeft + 3, panelBottom, accent());

        c.drawCenteredTextWithShadow(textRenderer, Text.literal("C E R O"),
                center, panelTop + 24, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("CLIENT  /  1.21.11"),
                center, panelTop + 43, MUTED);
        c.fill(center - 42, panelTop + 62, center + 42, panelTop + 63, accent());
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("YOUR WORLD. YOUR WAY."),
                center, panelTop + 77, 0xFFE7E4F0);

        super.render(c, mouseX, mouseY, delta);

        c.drawCenteredTextWithShadow(textRenderer, Text.literal("CERO CLIENT"),
                center, panelBottom - 27, 0xFF777382);
        c.drawTextWithShadow(textRenderer, Text.literal("v1.2.0"),
                panelLeft + 12, panelBottom - 13, MUTED);
        c.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLICKGUI"),
                panelLeft + panelWidth - 137, panelBottom - 13, MUTED);
    }

    @Override
    public void close() {
        // Keep the branded menu as the main entry point.
    }

    @Override
    public boolean shouldPause() {
        return true;
    }
}
