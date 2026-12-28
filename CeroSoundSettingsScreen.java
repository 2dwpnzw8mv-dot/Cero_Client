package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CeroSoundSettingsScreen extends Screen {
    private final Screen parent;

    public CeroSoundSettingsScreen(Screen parent) {
        super(Text.literal("RUBY SOUND SETTINGS"));
        this.parent = parent;
    }

    private Text mainSoundLabel() {
        return Text.literal("UI SOUNDS: " + (CeroConfig.uiSoundsEnabled ? "ON" : "OFF"));
    }

    private Text hoverSoundLabel() {
        return Text.literal("HOVER SOUNDS: " + (CeroConfig.uiHoverSoundsEnabled ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int top = Math.max(72, height / 2 - 82);
        addDrawableChild(ButtonWidget.builder(mainSoundLabel(), button -> {
            CeroConfig.uiSoundsEnabled = !CeroConfig.uiSoundsEnabled;
            CeroConfig.save();
            button.setMessage(mainSoundLabel());
            CeroUiFeedback.playToggle();
        }).dimensions(center - 105, top, 210, 24).build());

        addDrawableChild(ButtonWidget.builder(hoverSoundLabel(), button -> {
            CeroConfig.uiHoverSoundsEnabled = !CeroConfig.uiHoverSoundsEnabled;
            CeroConfig.save();
            button.setMessage(hoverSoundLabel());
            CeroUiFeedback.playToggle();
        }).dimensions(center - 105, top + 34, 210, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("TEST UI SOUND"), button -> CeroUiFeedback.playTest())
                .dimensions(center - 105, top + 68, 210, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("DONE"), button -> close())
                .dimensions(center - 105, top + 108, 210, 24).build());
        CeroUiFeedback.playOpen();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF21080D, 0xFF08070A);
        context.fill(0, 0, width, 34, 0xEE0D090D);
        context.fill(0, 33, width, 35, 0xFFFF394F);
        int panelWidth = Math.min(420, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(58, height / 2 - 102);
        context.fill(left, top, left + panelWidth, top + 166, 0xD9110D12);
        context.fill(left, top, left + 3, top + 166, 0xFFFF394F);
        context.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  SOUND SETTINGS"), 12, 12, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("CLICK, HOVER AND MENU AUDIO"), width / 2, top + 12, 0xFFFF8994);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("These settings are saved automatically."), width / 2, top + 146, 0xFFBFAEB3);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        CeroUiFeedback.playBack();
        MinecraftClient.getInstance().setScreen(parent);
    }
}
