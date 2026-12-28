package gg.cero.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;\nimport net.minecraft.client.gui.Element;\nimport net.minecraft.client.gui.widget.ClickableWidget;\nimport java.lang.reflect.Method;
import net.minecraft.text.Text;

/** RUBY-branded multiplayer screen that keeps vanilla server-list behavior. */
public final class CeroMultiplayerScreen extends MultiplayerScreen {
    public CeroMultiplayerScreen(Screen parent) {
        super(parent);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF26070B, 0xFF08070B);
        context.fillGradient(0, height / 4, width, height, 0x663F0C15, 0x0008070B);
        context.fill(0, 0, 5, height, 0xFFFF394F);
        context.fill(5, 0, Math.min(width, 330), height, 0x4210090D);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.fill(18, 17, 21, 52, 0xFFFF394F);
        context.drawTextWithShadow(textRenderer, Text.literal("RUBY CLIENT"), 30, 19, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("MULTIPLAYER"), 30, 34, 0xFFFF596A);
        context.drawTextWithShadow(textRenderer, Text.literal("ESC  •  BACK"), 18, height - 22, 0xFFFF8994);
    }
}
