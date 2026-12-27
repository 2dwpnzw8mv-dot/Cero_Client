package gg.cero.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.text.Text;

public final class CeroServerSelectScreen extends MultiplayerScreen {
    private boolean contentHover;
    private long rumbleStartedAt = 0L;

    public CeroServerSelectScreen(Screen parent) { super(parent); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        boolean hovering = mouseX > 12 && mouseX < width - 12 && mouseY > 54 && mouseY < height - 42;
        if (hovering && !contentHover) { CeroUiFeedback.playHover(); rumbleStartedAt = System.currentTimeMillis(); }
        contentHover = hovering;

        c.fillGradient(0, 0, width, 56, 0xF00B080D, 0xB90B080D);
        c.fill(0, 54, width, 57, 0xFFFF394F);
        c.fill(8, 60, width - 8, height - 38, 0x221A0B12);
        c.fill(8, 60, 10, height - 38, 0x88FF394F);
        c.fill(width - 10, 60, width - 8, height - 38, 0x55FF394F);
        c.fill(0, 57, 7, height - 30, 0xAFFF394F);
        c.fill(width - 7, 57, width, height - 30, 0xAFFF394F);
        c.fillGradient(0, height - 34, width, height, 0xB90B080D, 0xF00B080D);

        c.fill(16, 9, 18, 45, 0xFFFF394F);
        c.fill(21, 9, 36, 12, 0xFFFF394F);
        c.fill(33, 12, 36, 25, 0xFFFF394F);
        c.fill(21, 24, 34, 27, 0xFFFF394F);
        c.fill(27, 27, 30, 35, 0xFFFF394F);
        c.fill(30, 35, 36, 45, 0xFFFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  MULTIPLAYER"), 47, 12, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("NETWORK HUB"), 47, 28, 0xFFFF6575);
        c.drawTextWithShadow(textRenderer, Text.literal("SERVER BROWSER  •  FIND YOUR NEXT SESSION"), 164, 20, 0xFFC9B7BC);
        if (hovering && System.currentTimeMillis() - rumbleStartedAt < 220) { int age = (int)(System.currentTimeMillis() - rumbleStartedAt); int shake = (int)Math.round(Math.sin(age * 0.17) * 3.0 * (1.0 - age / 220.0)); c.fill(8 + shake, 58, 10 + shake, height - 38, 0xFFFF6575); }

        long pulse = System.currentTimeMillis() / 500L;
        int dot = pulse % 2 == 0 ? 0xFF79E0A6 : 0xFF3E9D70;
        c.fill(width - 156, 18, width - 148, 26, dot);
        c.drawTextWithShadow(textRenderer, Text.literal("NETWORK READY"), width - 142, 18, 0xFFE6D9DC);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY NETWORK INTERFACE  /  MINECRAFT 1.21.11"), 16, height - 22, 0xFFD7C3C8);
        c.drawTextWithShadow(textRenderer, Text.literal("ESC  •  BACK TO MAIN MENU"), Math.max(16, width - 190), height - 22, 0xFFFF8994);
        c.fill(16, height - 29, 92, height - 27, 0xAAFF394F);
        c.fill(width / 2 - 170, height - 36, width / 2 + 170, height - 35, 0x55FF394F);
    }

    @Override public void close() { CeroUiFeedback.playBack(); super.close(); }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() == 0) CeroUiFeedback.playClick();
        return super.mouseClicked(click, doubleClick);
    }
}
