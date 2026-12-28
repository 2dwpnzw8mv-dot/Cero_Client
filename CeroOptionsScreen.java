package gg.cero.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.text.Text;

public final class CeroOptionsScreen extends OptionsScreen {
    public CeroOptionsScreen(Screen parent, GameOptions options) { super(parent, options); }

    @Override protected void init() {
        super.init();
        addDrawableChild(ButtonWidget.builder(Text.literal("RUBY UI SOUNDS"), button ->
                net.minecraft.client.MinecraftClient.getInstance().setScreen(new CeroSoundSettingsScreen(this)))
                .dimensions(Math.max(8, width - 154), height - 30, 146, 20).build());
        CeroUiFeedback.playOpen();
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.fill(0, 0, width, 28, 0xD90B080D);
        c.fill(0, 27, width, 29, 0xFFFF394F);
        c.fill(0, 0, 4, height, 0xAAFF394F);
        c.fill(width - 4, 0, width, height, 0xAAFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  OPTIONS"), 12, 10, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("GAME CONFIGURATION"), Math.max(160, width - 170), 10, 0xFFFF8994);
        c.fill(12, height - 18, 64, height - 16, 0xAAFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY CLIENT  •  SETTINGS"), 12, height - 12, 0xFFD7C3C8);
    }
}
