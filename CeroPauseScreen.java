package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CeroPauseScreen extends Screen {
    private int lastHovered = -1;
    private long rumbleStartedAt = 0L;
    private int lastTopHover = 0;

    public CeroPauseScreen() { super(Text.literal("RUBY MENU")); }

    private boolean compact() { return width < 700 || height < 520; }
    private int menuX() { return compact() ? 18 : 42; }
    private int menuW() { return compact() ? Math.min(286, width - 36) : 292; }
    private int buttonH() { return compact() ? 34 : 42; }
    private int buttonGap() { return compact() ? 11 : 17; }
    private int menuY() { return compact() ? Math.max(86, height / 2 - 105) : Math.max(150, height / 2 - 105); }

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

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int accent = 0xFFFF394F;
        c.fillGradient(0, 0, width, height, 0xFF21070C, 0xFF08070B);
        c.fillGradient(0, height / 3, width, height, 0x553F0B14, 0xCC07070A);
        c.fill(0, 0, compact() ? width : 390, height, 0x6609070B);
        c.fill(compact() ? width - 2 : 388, 0, compact() ? width : 390, height, 0x55FF394F);

        int x = menuX(), y = menuY(), w = menuW(), bh = buttonH(), gap = buttonGap();
        c.fill(x, y - 66, x + 5, y - 11, accent);
        c.fill(x + 5, y - 66, x + 27, y - 61, accent);
        c.fill(x + 22, y - 61, x + 27, y - 43, accent);
        c.fill(x + 5, y - 45, x + 25, y - 40, accent);
        c.fill(x + 14, y - 40, x + 20, y - 29, accent);
        c.fill(x + 20, y - 29, x + 27, y - 11, accent);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY"), x + 38, y - 67, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT"), x + 38, y - 48, accent);
        c.drawTextWithShadow(textRenderer, Text.literal("THE NETHER IS YOURS"), x + 38, y - 25, 0xFFB9A3A8);

        String[] labels = {"RESUME GAME", "RUBY CLIENT MENU", "OPTIONS"};
        String[] hints = {"Return to your world", "Modules, HUD and visuals", "Minecraft settings"};
        int hovered = -1;
        for (int i = 0; i < labels.length; i++) {
            int by = y + i * (bh + gap);
            boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= by && mouseY <= by + bh;
            if (hover) hovered = i;
            long age = System.currentTimeMillis() - rumbleStartedAt;
            int shake = hover && lastHovered == i && age < 230
                    ? (int)Math.round(Math.sin(age * 0.16) * 4.0 * (1.0 - age / 230.0)) : 0;
            rounded(c, x + shake, by, w, bh, hover ? 0xF0A51D2A : 0xD9161015, 8);
            c.fill(x + 11 + shake, by + 7, x + 13 + shake, by + bh - 7, hover ? 0xFFFF6572 : 0xFF6D2530);
            c.drawTextWithShadow(textRenderer, Text.literal(labels[i]), x + 23 + shake,
                    by + (compact() ? 5 : 7), 0xFFF7F0F1);
            if (!compact()) c.drawTextWithShadow(textRenderer, Text.literal(hints[i]), x + 23 + shake, by + 23, 0xFFB39DA2);
            c.drawTextWithShadow(textRenderer, Text.literal("›"), x + w - 18 + shake, by + bh / 2 - 4, hover ? accent : 0xFF9B5962);
        }
        if (hovered != lastHovered) {
            if (hovered >= 0) { CeroUiFeedback.playHover(); rumbleStartedAt = System.currentTimeMillis(); }
            lastHovered = hovered;
        }

        int quitX = width - 166;
        boolean topHover = mouseX >= quitX && mouseX <= width - 18 && mouseY >= 16 && mouseY <= 54;
        rounded(c, quitX, 16, 148, 36, topHover ? 0xFFFF394F : 0xDD321018, 9);
        c.fill(quitX + 9, 23, quitX + 12, 45, topHover ? 0xFFFFFFFF : 0xFFFF6575);
        String quitLabel = MinecraftClient.getInstance().isInSingleplayer() ? "SAVE & QUIT" : "DISCONNECT";
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(quitLabel), quitX + 82, 29,
                topHover ? 0xFFFFFFFF : 0xFFE8DDE0);
        if (topHover && lastTopHover == 0) CeroUiFeedback.playHover();
        lastTopHover = topHover ? 1 : 0;

        if (!compact()) {
            int rx = Math.max(x + w + 70, width / 2 - 15);
            int ry = Math.max(100, height / 2 - 80);
            c.drawTextWithShadow(textRenderer, Text.literal("GAME"), rx, ry, 0xFFBFA8AD);
            c.drawTextWithShadow(textRenderer, Text.literal("PAUSED"), rx - 3, ry + 30, 0xFFFFFFFF);
            c.fill(rx, ry + 67, rx + 190, ry + 69, 0xAFFF394F);
            c.drawTextWithShadow(textRenderer,
                    Text.literal(MinecraftClient.getInstance().isInSingleplayer() ? "SINGLEPLAYER WORLD" : "MULTIPLAYER SESSION"),
                    rx, ry + 87, 0xFFD1BEC2);
            c.drawTextWithShadow(textRenderer, Text.literal("RUBY CLIENT  /  FABRIC 1.21.11"), rx, ry + 109, 0xFF9D8A90);
        }
        c.drawTextWithShadow(textRenderer, Text.literal("ESC  •  BACK TO GAME"), 18, height - 23, 0xFFFF8994);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() != 0) return super.mouseClicked(click, doubleClick);
        CeroUiFeedback.playClick();
        int quitX = width - 166;
        if (click.x() >= quitX && click.x() <= width - 18 && click.y() >= 16 && click.y() <= 54) {
            MinecraftClient.getInstance().disconnect(new TitleScreen(), false);
            return true;
        }
        int x = menuX(), y = menuY(), w = menuW(), bh = buttonH(), gap = buttonGap();
        if (click.x() < x || click.x() > x + w) return super.mouseClicked(click, doubleClick);
        int index = (int)((click.y() - y) / (bh + gap));
        if (index < 0 || index >= 3) return super.mouseClicked(click, doubleClick);
        int rowY = y + index * (bh + gap);
        if (click.y() < rowY || click.y() > rowY + bh) return super.mouseClicked(click, doubleClick);
        MinecraftClient client = MinecraftClient.getInstance();
        switch (index) {
            case 0 -> client.setScreen(null);
            case 1 -> client.setScreen(new CeroScreen());
            case 2 -> client.setScreen(new OptionsScreen(this, client.options));
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override public void close() { CeroUiFeedback.playBack(); MinecraftClient.getInstance().setScreen(null); }
    @Override public boolean shouldPause() { return true; }
}
