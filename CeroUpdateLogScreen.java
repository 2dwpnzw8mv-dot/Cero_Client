package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** In-client release notes for RUBY Client. */
public final class CeroUpdateLogScreen extends Screen {
    private final Screen parent;
    public CeroUpdateLogScreen(Screen parent) {
        super(Text.literal("RUBY UPDATE LOG"));
        this.parent = parent;
    }

    @Override protected void init() { CeroUiFeedback.playOpen(); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int panelW = Math.min(520, width - 24);
        int panelH = Math.min(390, height - 24);
        int x = (width - panelW) / 2, y = (height - panelH) / 2;
        c.fillGradient(0, 0, width, height, 0xFF21080D, 0xFF08070A);
        c.fill(x - 4, y - 4, x + panelW + 4, y + panelH + 4, 0x55FF394F);
        c.fill(x, y, x + panelW, y + panelH, 0xF5101118);
        c.fill(x, y, x + panelW, y + 3, 0xFFFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  UPDATE LOG"), x + 18, y + 16, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("RELEASE NOTES  •  WHAT'S NEW"), x + 18, y + 34, 0xFFFF8994);

        int cy = y + 68;
        c.fill(x + 16, cy, x + panelW - 16, cy + 104, 0xFF211219);
        c.fill(x + 16, cy, x + 19, cy + 104, 0xFFFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("1.3.5  /  CURRENT UPDATE"), x + 30, cy + 10, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("• Restore LEAVE SERVER in the multiplayer pause menu"), x + 30, cy + 29, 0xFFE2D4D8);
        c.drawTextWithShadow(textRenderer, Text.literal("• Disconnect returns to the multiplayer server list"), x + 30, cy + 45, 0xFFE2D4D8);
        c.drawTextWithShadow(textRenderer, Text.literal("• Loading scene gains impact flashes and ember trails"), x + 30, cy + 61, 0xFFE2D4D8);
        c.drawTextWithShadow(textRenderer, Text.literal("• Aspect presets now resize the RUBY settings panel"), x + 30, cy + 77, 0xFFE2D4D8);

        cy += 119;
        c.fill(x + 16, cy, x + panelW - 16, cy + 86, 0xFF17151B);
        c.drawTextWithShadow(textRenderer, Text.literal("1.3.0  /  PREVIOUS RELEASE"), x + 30, cy + 12, 0xFFFF8994);
        c.drawTextWithShadow(textRenderer, Text.literal("• RUBY red-and-black menu foundation"), x + 30, cy + 32, 0xFFE2D4D8);
        c.drawTextWithShadow(textRenderer, Text.literal("• HUD, visuals, performance and viewmodel panels"), x + 30, cy + 48, 0xFFE2D4D8);
        c.drawTextWithShadow(textRenderer, Text.literal("• Initial UI sound toggles and sound test"), x + 30, cy + 64, 0xFFE2D4D8);

        c.drawCenteredTextWithShadow(textRenderer, Text.literal("ESC  /  BACK"), width / 2, y + panelH - 22, 0xFFFF8994);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() == 0) CeroUiFeedback.playClick();
        close();
        return true;
    }
    @Override public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(input);
    }
    @Override public void close() {
        CeroUiFeedback.playBack();
        MinecraftClient.getInstance().setScreen(parent);
    }
}
