package gg.cero.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Emote picker: a card grid that rises into place. */
public final class CeroEmoteWheelScreen extends Screen {
    private final long opened = System.nanoTime();

    public CeroEmoteWheelScreen() { super(Text.literal("RUBY Emotes")); }

    private int cardW() { return Math.min(76, (width - 20) / 6); }
    private int cardH() { return Math.min(34, (height - 50) / 5); }
    private int left() { return (width - cardW() * 6) / 2; }
    private int top() { return (height - cardH() * 5) / 2 + 8; }

    private int hovered(double mx, double my) {
        if (mx < left() || my < top()) return -1;
        int col = (int) (mx - left()) / cardW(), row = (int) (my - top()) / cardH();
        int i = row * 6 + col;
        return col < 6 && i < CeroEmotes.count() ? i : -1;
    }

    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int accent = CeroConfig.accentColor(), cw = cardW(), ch = cardH(), x = left(), y = top();
        float age = (System.nanoTime() - opened) / 1.0e9F;
        c.fillGradient(0, 0, width, height, 0xB0140405, 0xD0080505);
        c.drawCenteredTextWithShadow(textRenderer, "RUBY EMOTES", width / 2, y - 16, accent);
        int hot = hovered(mouseX, mouseY);
        for (int i = 0; i < CeroEmotes.count(); i++) {
            float t = Math.max(0.0F, Math.min(1.0F, (age - i * 0.012F) * 6.0F));
            if (t <= 0.0F) continue;
            int rise = Math.round((1.0F - t) * (1.0F - t) * 24.0F) - (i == hot ? 2 : 0);
            int cx = x + i % 6 * cw + 2, cy = y + i / 6 * ch + 2 + rise;
            CeroTheme.round(c, cx, cy, cw - 4, ch - 4, i == hot ? accent : 0xF01C1D24);
            if (i == CeroConfig.emoteIndex) c.fill(cx + 4, cy + ch - 7, cx + cw - 8, cy + ch - 5, i == hot ? 0xFFFFFFFF : accent);
            c.drawCenteredTextWithShadow(textRenderer, CeroEmotes.name(i), cx + (cw - 4) / 2, cy + (ch - 4) / 2 - 4, 0xFFFFFFFF);
        }
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        int i = hovered(click.x(), click.y());
        if (i >= 0) {
            CeroUiFeedback.playClick();
            CeroEmotes.play(i);
            CeroConfig.save();
        }
        close();
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_X) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
}
