package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;

import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CeroPauseScreen extends Screen {
    private final long openedAt = System.currentTimeMillis();
    private int lastHovered = -1;
    private long rumbleStartedAt = 0L;

    public CeroPauseScreen() {
        super(Text.literal("RUBY MENU"));
    }

    private int panelWidth() { return Math.min(390, width - 28); }
    private int panelHeight() { return Math.min(350, height - 24); }
    private int panelX() { return (width - panelWidth()) / 2; }
    private int panelY() { return (height - panelHeight()) / 2; }
    private int buttonY(int index) { return panelY() + 104 + index * 56; }

    private void rounded(DrawContext c, int x, int y, int w, int h, int color, int radius) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(1, Math.min(radius, Math.min(w, h) / 2));
        c.fill(x + r, y, x + w - r, y + h, color);
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int row = 0; row < r; row++) {
            int inset = (int) Math.ceil(r - Math.sqrt(r * r - (r - row - .5) * (r - row - .5)));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            c.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;
        float fade = Math.min(1f, elapsed / 170f);
        int x = panelX(), y = panelY(), w = panelWidth(), h = panelHeight();
        int accent = 0xFFFF394F;
        c.fill(0, 0, width, height, (int)(0x99000000 * fade));
        rounded(c, x - 7, y - 7, w + 14, h + 14, 0x24FF394F, 22);
        rounded(c, x - 3, y - 3, w + 6, h + 6, 0x60FF394F, 19);
        rounded(c, x, y, w, h, 0xF4101118, 17);
        rounded(c, x + 1, y + 1, w - 2, h - 2, 0xFF171018, 16);
        c.fill(x + 18, y + 15, x + 22, y + 62, accent);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY"), x + 34, y + 16, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT"), x + 34, y + 34, accent);
        c.drawTextWithShadow(textRenderer, Text.literal("GAME PAUSED"), x + 18, y + 78, 0xFFE8DDE0);
        c.drawTextWithShadow(textRenderer,
                Text.literal(MinecraftClient.getInstance().isInSingleplayer() ? "SINGLEPLAYER WORLD" : "MULTIPLAYER SESSION"),
                x + 18, y + 94, 0xFF9F8990);

        String[] labels = {"RESUME GAME", "RUBY CLIENT MENU", "OPTIONS", MinecraftClient.getInstance().isInSingleplayer() ? "SAVE & QUIT" : "DISCONNECT"};
        int hovered = -1;
        for (int i = 0; i < labels.length; i++) {
            int by = buttonY(i);
            boolean hover = mouseX >= x + 18 && mouseX <= x + w - 18 && mouseY >= by && mouseY <= by + 40;
            if (hover) hovered = i;
            long age = System.currentTimeMillis() - rumbleStartedAt;
            int shake = hover && lastHovered == i && age < 230 ? (int)Math.round(Math.sin(age * 0.16) * 4.0 * (1.0 - age / 230.0)) : 0;
            rounded(c, x + 18 + shake, by, w - 36, 40, hover ? 0xFF8F202F : 0xFF29151C, 8);
            if (hover) c.fill(x + 18 + shake, by + 6, x + 21 + shake, by + 34, 0xFFFF7885);
            c.drawCenteredTextWithShadow(textRenderer, Text.literal(labels[i]), x + w / 2 + shake, by + 15, hover ? 0xFFFFFFFF : 0xFFE2D4D8);
            c.drawTextWithShadow(textRenderer, Text.literal("›"), x + w - 35 + shake, by + 14, accent);
        }
        if (hovered != lastHovered) { if (hovered >= 0) { CeroUiFeedback.playHover(); rumbleStartedAt = System.currentTimeMillis(); } lastHovered = hovered; }
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("ESC  •  BACK TO GAME"), width / 2, y + h - 19, 0xFF9D8990);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        CeroUiFeedback.playClick();
        int x = panelX(), w = panelWidth();
        if (click.x() < x + 18 || click.x() > x + w - 18) return super.mouseClicked(click, doubleClick);
        for (int i = 0; i < 4; i++) {
            int by = buttonY(i);
            if (click.y() < by || click.y() > by + 40) continue;
            MinecraftClient client = MinecraftClient.getInstance();
            switch (i) {
                case 0 -> client.setScreen(null);
                case 1 -> client.setScreen(new CeroScreen());
                case 2 -> client.setScreen(new CeroOptionsScreen(this, client.options));
                case 3 -> client.disconnect(new TitleScreen(), false);
            }
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override public void close() { CeroUiFeedback.playBack(); MinecraftClient.getInstance().setScreen(null); }
    @Override public boolean shouldPause() { return true; }
}
