package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public final class CeroMainMenuScreen extends Screen {
    private static final String[] ITEMS = {"SINGLEPLAYER", "MULTIPLAYER", "MODS", "COSMETICS", "OPTIONS", "QUIT"};
    private static final String[] HINTS = {"Your worlds", "Join a server"};
    private final Screen parent;
    private final long opened = System.nanoTime();
    private final float[] lift = new float[6];
    private long last;

    public CeroMainMenuScreen() { this(null); }
    public CeroMainMenuScreen(Screen parent) { super(Text.literal("RUBY Client")); this.parent = parent; }

    private int total() { return Math.min(320, width - 24); }
    private int left() { return (width - total()) / 2; }
    private int bigY() { return Math.max(62, height / 2 - 24); }
    private int bigH() { return Math.min(58, height - bigY() - 46); }
    private int[] box(int i) {
        if (i < 2) return new int[]{left() + i * (total() / 2 + 3), bigY(), total() / 2 - 3, bigH()};
        int w = (total() - 18) / 4;
        return new int[]{left() + (i - 2) * (w + 6), bigY() + bigH() + 8, w, 22};
    }

    @Override public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float time = (now - opened) / 1.0e9F;
        float ease = last == 0L ? 1.0F : 1.0F - (float) Math.exp(-(now - last) / 1.0e9F * 14.0F);
        last = now;
        CeroTheme.backdrop(c, width, height);

        float in = Math.min(1.0F, time * 2.5F);
        int drop = Math.round((1.0F - in) * (1.0F - in) * -30.0F);
        CeroLogo.draw(c, width / 2 - 16, bigY() - 62 + drop, 2);
        c.drawCenteredTextWithShadow(textRenderer, "R U B Y   C L I E N T", width / 2, bigY() - 24 + drop, CeroTheme.TEXT);
        int line = Math.round(60 * in);
        c.fill(width / 2 - line, bigY() - 12, width / 2 + line, bigY() - 11, CeroTheme.RED);

        for (int i = 0; i < ITEMS.length; i++) {
            int[] b = box(i);
            boolean hot = mouseX >= b[0] && mouseX < b[0] + b[2] && mouseY >= b[1] && mouseY < b[1] + b[3];
            lift[i] += ((hot ? 1.0F : 0.0F) - lift[i]) * ease;
            float k = Math.max(0.0F, Math.min(1.0F, (time - 0.1F - i * 0.07F) * 4.0F));
            if (k <= 0.0F) continue;
            int y = b[1] - Math.round(lift[i] * 3) + Math.round((1 - k) * (1 - k) * 40);
            CeroTheme.round(c, b[0] - 1, y - 1, b[2] + 2, b[3] + 2, hot ? CeroTheme.RED : 0x60FF2B3D);
            CeroTheme.round(c, b[0], y, b[2], b[3], 0xFF000000 | CeroVisuals.mix(0x140A0D, 0x6E0C17, lift[i]));
            int ty = i < 2 ? y + b[3] / 2 - 10 : y + 7;
            c.drawCenteredTextWithShadow(textRenderer, ITEMS[i], b[0] + b[2] / 2, ty, CeroTheme.TEXT);
            if (i < 2) c.drawCenteredTextWithShadow(textRenderer, HINTS[i], b[0] + b[2] / 2, ty + 13, CeroTheme.MUTED);
        }
        c.drawTextWithShadow(textRenderer, MinecraftClient.getInstance().getSession().getUsername(), 6, height - 12, CeroTheme.MUTED);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        for (int i = 0; i < ITEMS.length; i++) {
            int[] b = box(i);
            if (click.x() < b[0] || click.x() >= b[0] + b[2] || click.y() < b[1] - 3 || click.y() >= b[1] + b[3]) continue;
            CeroUiFeedback.playClick();
            switch (i) {
                case 0 -> mc.setScreen(new SelectWorldScreen(this));
                case 1 -> mc.setScreen(new CeroMultiplayerScreen(this));
                case 2 -> mc.setScreen(new CeroScreen());
                case 3 -> mc.setScreen(new CeroCosmeticsScreen(this));
                case 4 -> mc.setScreen(new OptionsScreen(this, mc.options));
                default -> mc.scheduleStop();
            }
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override public boolean shouldCloseOnEsc() { return parent != null; }
    @Override public void close() { if (parent != null) MinecraftClient.getInstance().setScreen(parent); }
    @Override public boolean shouldPause() { return true; }
}
