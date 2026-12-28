package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Controls the proportions of RUBY's own panels without changing game resolution. */
public final class CeroDisplaySettingsScreen extends Screen {
    private final Screen parent;
    private static final String[] MODES = {"AUTO / DEVICE", "16:9 WIDE", "16:10", "4:3 CLASSIC", "3:2"};
    public CeroDisplaySettingsScreen(Screen parent) {
        super(Text.literal("RUBY DISPLAY SETTINGS"));
        this.parent = parent;
    }
    @Override protected void init() { CeroUiFeedback.playOpen(); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int pw = Math.min(430, width - 24), ph = 238;
        int x = (width - pw) / 2, y = Math.max(12, (height - ph) / 2);
        c.fillGradient(0, 0, width, height, 0xFF21080D, 0xFF08070A);
        c.fill(x - 4, y - 4, x + pw + 4, y + ph + 4, 0x44FF394F);
        c.fill(x, y, x + pw, y + ph, 0xF5101118);
        c.fill(x, y, x + pw, y + 3, 0xFFFF394F);
        c.drawTextWithShadow(textRenderer, Text.literal("RUBY  /  DISPLAY"), x + 18, y + 16, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("UI ASPECT RATIO MANAGER"), x + 18, y + 34, 0xFFFF8994);
        c.drawTextWithShadow(textRenderer, Text.literal("Choose how RUBY panels fit your screen."), x + 18, y + 62, 0xFFD4C3C8);
        c.drawTextWithShadow(textRenderer, Text.literal("This does not change Minecraft's resolution."), x + 18, y + 78, 0xFF9F9297);

        c.drawTextWithShadow(textRenderer, Text.literal("ACTIVE PROFILE: " + MODES[Math.max(0, Math.min(MODES.length - 1, CeroConfig.uiAspectRatioMode))]), x + 18, y + 94, 0xFFFF8994);\n\n        int rowY = y + 108;
        for (int i = 0; i < MODES.length; i++) {
            int bx = x + 18 + (i % 2) * ((pw - 46) / 2 + 10);
            int by = rowY + (i / 2) * 34;
            int bw = (pw - 46) / 2;
            boolean active = CeroConfig.uiAspectRatioMode == i;
            c.fill(bx, by, bx + bw, by + 27, active ? 0xFF76202E : 0xFF28171E);
            if (active) c.fill(bx, by, bx + 3, by + 27, 0xFFFF5265);
            c.drawCenteredTextWithShadow(textRenderer, Text.literal(MODES[i]), bx + bw / 2, by + 9, active ? 0xFFFFFFFF : 0xFFCBBBC0);
        }
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("TAP A PRESET TO APPLY  •  ESC TO RETURN"), width / 2, y + ph - 22, 0xFFFF8994);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() != 0) return super.mouseClicked(click, doubleClick);
        int pw = Math.min(430, width - 24), x = (width - pw) / 2;
        int rowY = Math.max(12, (height - 238) / 2) + 108;
        int bw = (pw - 46) / 2;
        for (int i = 0; i < MODES.length; i++) {
            int bx = x + 18 + (i % 2) * (bw + 10);
            int by = rowY + (i / 2) * 34;
            if (click.x() >= bx && click.x() <= bx + bw && click.y() >= by && click.y() <= by + 27) {
                CeroConfig.uiAspectRatioMode = i;
                CeroConfig.save();
                CeroUiFeedback.playToggle();
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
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
