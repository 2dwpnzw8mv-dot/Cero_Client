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

    private int panelWidth() {
        return Math.max(240, Math.min(430, width - 24));
    }

    private int panelHeight() {
        return Math.min(340, Math.max(220, height - 24));
    }

    private int panelLeft() {
        return (width - panelWidth()) / 2;
    }

    private int panelTop() {
        return (height - panelHeight()) / 2;
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int panelW = panelWidth();
        int panelH = panelHeight();
        int left = panelLeft();
        int baseTop = panelTop();

        float progress = CeroConfig.animations
                ? Math.min(1.0f, (System.currentTimeMillis() - openedAt) / 240.0f)
                : 1.0f;
        float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
        int top = baseTop + (int) ((1.0f - eased) * 10);

        c.fill(0, 0, width, height, 0xB8000000);
        drawCornerGlow(c, left, top, panelW, panelH);

        c.fill(left, top, left + panelW, top + panelH, 0xFF080808);
        c.fill(left + 1, top + 1, left + panelW - 1, top + 2, 0x66FFFFFF);
        c.fill(left, top, left + panelW, top + 1, 0xFFE8E8E8);
        c.fill(left, top + panelH - 1, left + panelW, top + panelH, 0xFF777777);
        c.fill(left, top, left + 1, top + panelH, 0xFF777777);
        c.fill(left + panelW - 1, top, left + panelW, top + panelH, 0xFF777777);

        c.fill(left + 1, top + 1, left + 116, top + panelH - 1, 0xFF101010);
        c.drawTextWithShadow(textRenderer, Text.literal("C E R O"), left + 15, top + 16, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT  /  1.21.11"), left + 15, top + 31, 0xFF999999);
        c.fill(left + 12, top + 49, left + 104, top + 50, 0xFF3A3A3A);

        for (int i = 0; i < TABS.length; i++) {
            int tabY = top + 63 + i * 29;
            boolean active = selectedTab == i;
            if (active) {
                c.fill(left + 9, tabY - 5, left + 106, tabY + 17, 0xFF252525);
                c.fill(left + 9, tabY - 5, left + 11, tabY + 17, 0xFFFFFFFF);
            }
            c.drawTextWithShadow(textRenderer, Text.literal(TABS[i]), left + 19, tabY,
                    active ? 0xFFFFFFFF : 0xFF999999);
        }

        int contentX = left + 132;
        int contentW = Math.max(80, panelW - 150);
        c.drawTextWithShadow(textRenderer, Text.literal(TABS[selectedTab].toUpperCase()),
                contentX, top + 17, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("YOUR CLIENT. YOUR RULES."),
                contentX, top + 32, 0xFF999999);
        c.fill(contentX, top + 49, left + panelW - 16, top + 50, 0xFF393939);

        if (selectedTab == 0) {
            card(c, contentX, top + 62, contentW, 48, "WELCOME TO CERO", "Minimal. Smooth. Yours.");
            card(c, contentX, top + 120, contentW, 48, "OPEN MENU", "Right Shift  /  Change in Controls");
            card(c, contentX, top + 178, contentW, 48, "HUD MODULES", "Everything starts disabled");
        } else if (selectedTab == 1) {
            int y = top + 61;
            y = toggle(c, contentX, y, contentW, "FPS counter", CeroConfig.showFps);
            y = toggle(c, contentX, y, contentW, "Frame time (ms)", CeroConfig.showFrameTime);
            y = toggle(c, contentX, y, contentW, "Average FPS (rolling)", CeroConfig.showAverageFps);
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

        c.drawTextWithShadow(textRenderer, Text.literal("ESC  CLOSE"),
                left + panelW - 83, top + panelH - 17, 0xFF888888);
        super.render(c, mouseX, mouseY, delta);
    }

    private void drawCornerGlow(DrawContext c, int x, int y, int w, int h) {
        int[] glow = {0x10FFFFFF, 0x18FFFFFF, 0x22FFFFFF, 0x30FFFFFF};
        for (int i = 0; i < glow.length; i++) {
            int inset = i * 2;
            int len = 22 - i * 3;
            int color = glow[i];
            c.fill(x + inset, y + inset, x + inset + len, y + inset + 1, color);
            c.fill(x + inset, y + inset, x + inset + 1, y + inset + len, color);
            c.fill(x + w - inset - len, y + inset, x + w - inset, y + inset + 1, color);
            c.fill(x + w - inset - 1, y + inset, x + w - inset, y + inset + len, color);
            c.fill(x + inset, y + h - inset - 1, x + inset + len, y + h - inset, color);
            c.fill(x + inset, y + h - inset - len, x + inset + 1, y + h - inset, color);
            c.fill(x + w - inset - len, y + h - inset - 1, x + w - inset, y + h - inset, color);
            c.fill(x + w - inset - 1, y + h - inset - len, x + w - inset, y + h - inset, color);
        }
    }

    private void card(DrawContext c, int x, int y, int w, int h, String title, String subtitle) {
        c.fill(x, y, x + w, y + h, 0xFF141414);
        c.fill(x, y, x + w, y + 1, 0xFF444444);
        c.drawTextWithShadow(textRenderer, Text.literal(title), x + 10, y + 10, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal(subtitle), x + 10, y + 25, 0xFFAAAAAA);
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
        int left = panelLeft();
        int top = panelTop();
        int panelW = panelWidth();

        if (mouseX >= left + 8 && mouseX <= left + 110
                && mouseY >= top + 55 && mouseY <= top + 145) {
            selectedTab = Math.max(0, Math.min(2, (int) ((mouseY - top - 57) / 29)));
            return true;
        }

        if (selectedTab == 1 || selectedTab == 2) {
            int contentX = left + 132;
            int contentW = Math.max(80, panelW - 150);
            int y = top + 61;
            int count = selectedTab == 1 ? 8 : 2;
            for (int i = 0; i < count; i++, y += 28) {
                if (mouseX >= contentX && mouseX <= contentX + contentW
                        && mouseY >= y && mouseY <= y + 24) {
                    if (selectedTab == 1) {
                        switch (i) {
                            case 0 -> CeroConfig.showFps = !CeroConfig.showFps;
                            case 1 -> CeroConfig.showFrameTime = !CeroConfig.showFrameTime;
                            case 2 -> CeroConfig.showAverageFps = !CeroConfig.showAverageFps;
                            case 3 -> CeroConfig.showCps = !CeroConfig.showCps;
                            case 4 -> CeroConfig.showPing = !CeroConfig.showPing;
                            case 5 -> CeroConfig.showKeystrokes = !CeroConfig.showKeystrokes;
                            case 6 -> CeroConfig.showCoordinates = !CeroConfig.showCoordinates;
                            case 7 -> CeroConfig.showArmor = !CeroConfig.showArmor;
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
