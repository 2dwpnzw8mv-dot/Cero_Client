package gg.cero.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public final class CeroWorldSelectScreen extends SelectWorldScreen {
    private boolean contentHover;

    public CeroWorldSelectScreen(Screen parent) { super(parent); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        boolean hovering = mouseX > 12 && mouseX < width - 12 && mouseY > 54 && mouseY < height - 42;
        if (hovering && !contentHover) CeroUiFeedback.playHover();
        contentHover = hovering;

        c.fillGradient(0, 0, width, 54, 0xF00B080D, 0xB90B080D);
        c.fill(0, 52, width, 55, 0xFFFF394F);
        c.fill(0, 55, 7, height - 30, 0xAFFF394F);
        c.fill(width - 7, 55, width, height - 30, 0xAFFF394F);
        c.fillGradient(0, height - 34, width, height, 0xB90B080D, 0xF00B080D);

        int glow = 0x22FF394F | 0xFF000000;
        c.fill(16, 9, 18, 43, 0xFFFF394F);
        c.fill(21, 9, 36, 12, 0xFFFF394F);
        c.fill(33, 12, 36, 25, 0xFFFF394F);
        c.fill(21, 24, 34, 27, 0xFFFF394F);
        c.fill(27, 27, 30, 34, 0xFFFF394F);
        c.fill(30, 34, 36, 43, 0xFFFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  SINGLEPLAYER"), 47, 12, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("WORLD SELECT"), 47, 28, 0xFFFF6575);
        c.drawTextWithShadow(textRenderer, Text.literal("LOCAL WORLDS  •  YOUR NEXT ADVENTURE STARTS HERE"), 164, 20, 0xFFC9B7BC);
        c.fill(width - 166, 18, width - 150, 34, 0xFF35131C);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("01"), width - 158, 22, 0xFFFF8994);

        c.drawTextWithShadow(textRenderer, Text.literal("RUBY WORLD ARCHIVE  /  MINECRAFT 1.21.11"), 16, height - 22, 0xFFD7C3C8);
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
