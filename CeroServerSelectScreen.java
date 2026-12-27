package gg.cero.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.text.Text;

public final class CeroServerSelectScreen extends MultiplayerScreen {
    public CeroServerSelectScreen(Screen parent) { super(parent); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.fill(0, 0, width, 48, 0xE90D0A10);
        c.fill(0, 46, width, 49, 0xFFFF394F);
        c.fill(14, 10, 18, 38, 0xFFFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  MULTIPLAYER"), 28, 12, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("SERVER BROWSER  •  CHOOSE YOUR NEXT SESSION"), 28, 27, 0xFFB99EA5);
        c.drawTextWithShadow(textRenderer, Text.literal("ESC  •  BACK TO RUBY"), 14, height - 18, 0xFFFF8994);
    }
}
