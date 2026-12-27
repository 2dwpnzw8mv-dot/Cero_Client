package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CeroMainMenuScreen extends Screen {
    private static final int PANEL = 0xE809090D;
    private static final int PANEL_LIGHT = 0xFF15151D;
    private static final int ACCENT = 0xFF9B7BFF;
    private static final int MUTED = 0xFF9693A3;

    public CeroMainMenuScreen() {
        super(Text.literal("CERO Client"));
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
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF090910, 0xFF050507);
        context.fill(0, 0, width, 3, ACCENT);

        int center = width / 2;
        int panelWidth = Math.min(430, width - 24);
        int panelLeft = center - panelWidth / 2;
        int panelTop = height / 2 - 139;
        int panelBottom = Math.min(height - 12, height / 2 + 139);

        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelBottom, PANEL);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 1, 0x55FFFFFF);
        context.fill(panelLeft, panelTop, panelLeft + 3, panelBottom, ACCENT);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("C E R O"),
                center, panelTop + 24, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("CLIENT  /  1.21.11"),
                center, panelTop + 43, MUTED);
        context.fill(center - 42, panelTop + 62, center + 42, panelTop + 63, ACCENT);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("YOUR WORLD. YOUR WAY."),
                center, panelTop + 77, 0xFFE7E4F0);

        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("CERO CLIENT"),
                center, panelBottom - 27, 0xFF777382);
        context.drawTextWithShadow(textRenderer, Text.literal("v1.0.0"),
                panelLeft + 12, panelBottom - 13, MUTED);
        context.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLICKGUI"),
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
