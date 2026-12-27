package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CeroScreen extends Screen {
    private long openedAt;
    private int selectedTab = 0;
    private static final String[] TABS = {"Overview", "HUD", "Interface"};

    public CeroScreen() {
        super(Text.literal("CERO Client"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        renderBackground(c, mouseX, mouseY, delta);
        float progress = CeroConfig.animations
                ? Math.min(1.0f, (System.currentTimeMillis() - openedAt) / 220.0f)
                : 1.0f;
        float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
        int panelW = Math.min(430, width - 24);
        int panelH = Math.min(278, height - 24);
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2 + (int)((1.0f - eased) * 12);

        c.fill(0, 0, width, height, 0x99000000);
        c.fill(left, top, left + panelW, top + panelH, 0xFF090909);
        c.fill(left, top, left + panelW, top + 1, 0xFF444444);
        c.fill(left, top + panelH - 1, left + panelW, top + panelH, 0xFF333333);
        c.fill(left, top, left + 1, top + panelH, 0xFF333333);
        c.fill(left + panelW - 1, top, left + panelW, top + panelH, 0xFF333333);

        c.fill(left, top, left + 112, top + panelH, 0xFF101010);
        c.drawTextWithShadow(textRenderer, Text.literal("CERO"), left + 16, top + 17, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT  /  1.21.11"), left + 16, top + 31, 0xFF888888);
        c.fill(left + 12, top + 49, left + 100, top + 50, 0xFF333333);

        for (int i = 0; i < TABS.length; i++) {
            int tabY = top + 62 + i * 27;
            boolean active = selectedTab == i;
            if (active) {
                c.fill(left + 9, tabY - 5, left + 103, tabY + 16, 0xFF292929);
                c.fill(left + 9, tabY - 5, left + 11, tabY + 16, 0xFFFFFFFF);
            }
            c.drawTextWithShadow(textRenderer, Text.literal(TABS[i]), left + 19, tabY, active ? 0xFFFFFFFF : 0xFF999999);
        }

        int contentX = left + 132;
        int contentW = panelW - 150;
        c.drawTextWithShadow(textRenderer, Text.literal(TABS[selectedTab]), contentX, top + 18, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("Clean visuals. Your way."), contentX, top + 32, 0xFF888888);
        c.fill(contentX, top + 49, left + panelW - 16, top + 50, 0xFF333333);

        if (selectedTab == 0) {
            card(c, contentX, top + 62, contentW, 48, "CERO CLIENT", "Monochrome HUD and quality-of-life tools");
            card(c, contentX, top + 120, contentW, 48, "MENU KEY", "Right Shift");
            card(c, contentX, top + 178, contentW, 48, "CONFIG", "Settings save automatically");
        } else if (selectedTab == 1) {
            int y = top + 61;
            y = toggle(c, contentX, y, contentW, "FPS counter", CeroConfig.showFps);
            y = toggle(c, contentX, y, contentW, "CPS counter", CeroConfig.showCps);
            y = toggle(c, contentX, y, contentW, "Ping display", CeroConfig.showPing);
            y = toggle(c, contentX, y, contentW, "Keystrokes", CeroConfig.showKeystrokes);
            y = toggle(c, contentX, y, contentW, "Coordinates", CeroConfig.showCoordinates);
            toggle(c, contentX, y, contentW, "Armor status", CeroConfig.showArmor);
        } else {
            int y = top + 61;
            y = toggle(c, contentX, y, contentW, "Animated transitions", CeroConfig.animations);
            toggle(c, contentX, y, contentW, "Compact HUD", CeroConfig.compactHud);
        }

        c.drawTextWithShadow(textRenderer, Text.literal("ESC  CLOSE"), left + panelW - 83, top + panelH - 17, 0xFF777777);
        super.render(c, mouseX, mouseY, delta);
    }

    private void card(DrawContext c, int x, int y, int w, int h, String title, String subtitle) {
        c.fill(x, y, x + w, y + h, 0xFF151515);
        c.fill(x, y, x + w, y + 1, 0xFF303030);
        c.drawTextWithShadow(textRenderer, Text.literal(title), x + 10, y + 10, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal(subtitle), x + 10, y + 25, 0xFF999999);
    }

    private int toggle(DrawContext c, int x, int y, int w, String label, boolean enabled) {
        c.fill(x, y, x + w, y + 24, 0xFF151515);
        c.drawTextWithShadow(textRenderer, Text.literal(label), x + 9, y + 8, 0xFFEAEAEA);
        int tx = x + w - 34;
        c.fill(tx, y + 6, tx + 25, y + 18, enabled ? 0xFFEEEEEE : 0xFF444444);
        c.fill(enabled ? tx + 14 : tx + 2, y + 8, enabled ? tx + 23 : tx + 11, y + 16,
                enabled ? 0xFF111111 : 0xFFBBBBBB);
        return y + 28;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int panelW = Math.min(430, width - 24);
        int panelH = Math.min(278, height - 24);
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2;
        if (mouseX >= left + 8 && mouseX <= left + 108 && mouseY >= top + 55 && mouseY <= top + 145) {
            selectedTab = Math.max(0, Math.min(2, (int)((mouseY - top - 57) / 27)));
            return true;
        }
        if (selectedTab == 1 || selectedTab == 2) {
            int contentX = left + 132;
            int contentW = panelW - 150;
            int y = top + 61;
            int count = selectedTab == 1 ? 6 : 2;
            for (int i = 0; i < count; i++, y += 28) {
                if (mouseX >= contentX && mouseX <= contentX + contentW && mouseY >= y && mouseY <= y + 24) {
                    if (selectedTab == 1) {
                        switch (i) {
                            case 0 -> CeroConfig.showFps = !CeroConfig.showFps;
                            case 1 -> CeroConfig.showCps = !CeroConfig.showCps;
                            case 2 -> CeroConfig.showPing = !CeroConfig.showPing;
                            case 3 -> CeroConfig.showKeystrokes = !CeroConfig.showKeystrokes;
                            case 4 -> CeroConfig.showCoordinates = !CeroConfig.showCoordinates;
                            case 5 -> CeroConfig.showArmor = !CeroConfig.showArmor;
                        }
                    } else {
                        if (i == 0) CeroConfig.animations = !CeroConfig.animations;
                        if (i == 1) CeroConfig.compactHud = !CeroConfig.compactHud;
                    }
                    CeroConfig.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        CeroConfig.save();
        MinecraftClient.getInstance().setScreen(null);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
