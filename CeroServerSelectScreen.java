package gg.cero.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Locale;

public final class CeroServerSelectScreen extends MultiplayerScreen {
    private boolean contentHover;
    private long rumbleStartedAt = 0L;

    public CeroServerSelectScreen(Screen parent) { super(parent); }

    private boolean compact() { return width < 700 || height < 520; }
    private int sideWidth() { return compact() ? 142 : 206; }
    private int listX() { return 16; }

    @Override
    protected void init() {
        super.init();
        layoutRubyBrowser();
    }

    @Override
    protected void refreshWidgetPositions() {
        super.refreshWidgetPositions();
        layoutRubyBrowser();
    }

    private void layoutRubyBrowser() {
        if (serverListWidget != null) {
            int left = listX();
            serverListWidget.setPosition(left, 70);
            serverListWidget.setDimensions(Math.max(100, width - sideWidth() - 32), Math.max(100, height - 112));
        }

        int buttonWidth = Math.max(112, sideWidth() - 30);
        int fallback = 0;
        for (Element element : children()) {
            if (!(element instanceof ButtonWidget button)) continue;
            String label = button.getMessage().getString().toLowerCase(Locale.ROOT);
            int order;
            if (label.contains("join") || label.contains("select")) order = 0;
            else if (label.contains("direct")) order = 1;
            else if (label.contains("add")) order = 2;
            else if (label.contains("edit")) order = 3;
            else if (label.contains("delete")) order = 4;
            else if (label.contains("refresh")) order = 5;
            else if (label.contains("cancel") || label.contains("back")) order = 6;
            else order = fallback++;
            button.setWidth(buttonWidth);
            button.setPosition(width - sideWidth() + 12, 88 + order * (compact() ? 34 : 39));
        }
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        // Deliberately suppress Minecraft's panorama/dirt background.
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xFF08070B);
        c.fill(width - sideWidth(), 57, width, height - 34, 0xFF100B11);
        c.fill(width - sideWidth(), 57, width - sideWidth() + 1, height - 34, 0x66FF394F);
        super.render(c, mouseX, mouseY, delta);
        boolean hovering = mouseX > 12 && mouseX < width - sideWidth() - 8 && mouseY > 68 && mouseY < height - 36;
        if (hovering && !contentHover) { CeroUiFeedback.playHover(); rumbleStartedAt = System.currentTimeMillis(); }
        contentHover = hovering;

        c.fillGradient(0, 0, width, 56, 0xF00B080D, 0xB90B080D);
        c.fill(0, 54, width, 57, 0xFFFF394F);
        c.fill(width - sideWidth(), 62, width - sideWidth() + 1, height - 34, 0x884A1B25);
        c.fill(0, height - 34, width, height, 0xB90B080D);

        c.fill(16, 9, 18, 45, 0xFFFF394F);
        c.fill(21, 9, 36, 12, 0xFFFF394F);
        c.fill(33, 12, 36, 25, 0xFFFF394F);
        c.fill(21, 24, 34, 27, 0xFFFF394F);
        c.fill(27, 27, 30, 35, 0xFFFF394F);
        c.fill(30, 35, 36, 45, 0xFFFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  MULTIPLAYER"), 47, 12, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("NETWORK HUB"), 47, 28, 0xFFFF6575);
        c.drawTextWithShadow(textRenderer, Text.literal("SERVER BROWSER  •  FIND YOUR NEXT SESSION"), 18, 55, 0xFFC9B7BC);

        if (hovering && System.currentTimeMillis() - rumbleStartedAt < 220) {
            int age = (int)(System.currentTimeMillis() - rumbleStartedAt);
            int shake = (int)Math.round(Math.sin(age * 0.17) * 3.0 * (1.0 - age / 220.0));
            c.fill(8 + shake, 62, 10 + shake, height - 38, 0xFFFF6575);
        }

        long pulse = System.currentTimeMillis() / 500L;
        int dot = pulse % 2 == 0 ? 0xFF79E0A6 : 0xFF3E9D70;
        c.fill(width - 156, 18, width - 148, 26, dot);
        c.drawTextWithShadow(textRenderer, Text.literal("NETWORK READY"), width - 142, 18, 0xFFE6D9DC);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY NETWORK INTERFACE  /  MINECRAFT 1.21.11"), 16, height - 22, 0xFFD7C3C8);
        c.drawTextWithShadow(textRenderer, Text.literal("ESC  •  BACK TO MAIN MENU"), Math.max(16, width - 190), height - 22, 0xFFFF8994);
        c.fill(16, height - 29, 92, height - 27, 0xAAFF394F);
    }

    @Override public void close() { CeroUiFeedback.playBack(); super.close(); }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() == 0) CeroUiFeedback.playClick();
        return super.mouseClicked(click, doubleClick);
    }
}
