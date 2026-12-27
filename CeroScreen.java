package gg.cero.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CeroScreen extends Screen {
    private static final String[] TABS = {"Overview", "HUD", "Appearance", "Performance"};
    private long openedAt;
    private int selectedTab;

    public CeroScreen() {
        super(Text.literal("CERO Client"));
    }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFF58D6E8;
            case 2 -> 0xFF65D69A;
            case 3 -> 0xFFFFB45E;
            default -> 0xFFAA8BFF;
        };
    }

    private int left() { return Math.max(8, (width - Math.min(540, width - 16)) / 2); }
    private int top() { return Math.max(8, (height - Math.min(370, height - 16)) / 2); }
    private int panelW() { return Math.min(540, width - 16); }
    private int panelH() { return Math.min(370, height - 16); }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = left(), y = top(), w = panelW(), h = panelH(), a = accent();
        float p = CeroConfig.animations ? Math.min(1f, (System.currentTimeMillis() - openedAt) / 220f) : 1f;
        int slide = (int) ((1f - p) * 12f);

        c.fill(0, 0, width, height, 0xB9000000);
        c.fill(x, y + slide, x + w, y + h + slide, 0xFF0B0C11);
        c.fill(x, y + slide, x + w, y + slide + 2, a);
        c.fill(x + 1, y + slide + 1, x + 112, y + h + slide - 1, 0xFF11131B);
        c.fill(x + 112, y + slide + 1, x + 113, y + h + slide - 1, 0xFF242631);

        // Brand header
        c.drawTextWithShadow(textRenderer, Text.literal("C E R O"), x + 18, y + 18 + slide, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("CLIENT"), x + 19, y + 33 + slide, a);
        c.fill(x + 16, y + 53 + slide, x + 96, y + 54 + slide, 0xFF343744);

        // Sidebar
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 72 + i * 34 + slide;
            boolean active = selectedTab == i;
            if (active) {
                c.fill(x + 9, ty - 6, x + 103, ty + 19, 0xFF242633);
                c.fill(x + 9, ty - 6, x + 11, ty + 19, a);
            }
            c.drawTextWithShadow(textRenderer, Text.literal(TABS[i]), x + 19, ty + 1,
                    active ? 0xFFFFFFFF : 0xFF9699A8);
        }

        // Content header
        int cx = x + 132, cw = w - 150;
        c.drawTextWithShadow(textRenderer, Text.literal(TABS[selectedTab].toUpperCase()), cx, y + 19 + slide, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal("PERSONALIZE YOUR CLIENT"), cx, y + 34 + slide, 0xFF9296A7);
        c.fill(cx, y + 54 + slide, x + w - 18, y + 55 + slide, 0xFF30333F);

        if (selectedTab == 0) {
            card(c, cx, y + 70 + slide, cw, 62, "WELCOME BACK", "A cleaner Minecraft experience.", a);
            card(c, cx, y + 144 + slide, cw, 62, "QUICK TIP", "Right Shift opens this interface.", a);
            card(c, cx, y + 218 + slide, cw, 62, "YOUR SETTINGS", "Changes are saved automatically.", a);
        } else if (selectedTab == 1) {
            int ty = y + 68 + slide;
            ty = toggle(c, cx, ty, cw, "FPS counter", CeroConfig.showFps, a);
            ty = toggle(c, cx, ty, cw, "Frame time", CeroConfig.showFrameTime, a);
            ty = toggle(c, cx, ty, cw, "Average FPS", CeroConfig.showAverageFps, a);
            ty = toggle(c, cx, ty, cw, "CPS counter", CeroConfig.showCps, a);
            ty = toggle(c, cx, ty, cw, "Ping display", CeroConfig.showPing, a);
            ty = toggle(c, cx, ty, cw, "Keystrokes", CeroConfig.showKeystrokes, a);
            ty = toggle(c, cx, ty, cw, "Coordinates", CeroConfig.showCoordinates, a);
            toggle(c, cx, ty, cw, "Armor status", CeroConfig.showArmor, a);
        } else if (selectedTab == 2) {
            int ty = y + 70 + slide;
            settingRow(c, cx, ty, cw, "ACCENT COLOR", themeName(CeroConfig.accentTheme), a);
            settingRow(c, cx, ty + 58, cw, "MENU SKY", skyName(CeroConfig.menuSkyTheme), a);
            toggle(c, cx, ty + 116, cw, "Menu decorations", CeroConfig.menuDecorations, a);
            toggle(c, cx, ty + 148, cw, "Animated transitions", CeroConfig.animations, a);
            toggle(c, cx, ty + 180, cw, "Compact HUD", CeroConfig.compactHud, a);
        } else {
            int ty = y + 70 + slide;
            toggle(c, cx, ty, cw, "Reduce particles", CeroConfig.reduceParticles, a);
            card(c, cx, ty + 42, cw, 62, "PERFORMANCE MODE", "Uses Minecraft minimal-particle setting.", a);
            card(c, cx, ty + 116, cw, 62, "NOTE", "Does not change server-side entity or chunk load.", a);
        }

        c.drawTextWithShadow(textRenderer, Text.literal("ESC  CLOSE"), x + w - 84, y + h - 19 + slide, 0xFF777B89);
        c.drawTextWithShadow(textRenderer, Text.literal("CERO  /  1.2"), x + 17, y + h - 20 + slide, 0xFF777B89);
        super.render(c, mouseX, mouseY, delta);
    }

    private String themeName(int id) {
        return switch (id) { case 1 -> "ICE"; case 2 -> "MINT"; case 3 -> "AMBER"; default -> "VIOLET"; };
    }

    private String skyName(int id) {
        return switch (id) { case 1 -> "MIDNIGHT"; case 2 -> "AURORA"; case 3 -> "SUNSET"; default -> "OBSIDIAN"; };
    }

    private void card(DrawContext c, int x, int y, int w, int h, String title, String sub, int a) {
        c.fill(x, y, x + w, y + h, 0xFF151720);
        c.fill(x, y, x + 2, y + h, a);
        c.drawTextWithShadow(textRenderer, Text.literal(title), x + 13, y + 13, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Text.literal(sub), x + 13, y + 31, 0xFF9DA1B0);
    }

    private int toggle(DrawContext c, int x, int y, int w, String label, boolean on, int a) {
        c.fill(x, y, x + w, y + 27, 0xFF151720);
        c.drawTextWithShadow(textRenderer, Text.literal(label), x + 10, y + 9, 0xFFE8EAF2);
        int sx = x + w - 35;
        c.fill(sx, y + 7, sx + 25, y + 20, on ? a : 0xFF424653);
        c.fill(on ? sx + 14 : sx + 2, y + 9, on ? sx + 23 : sx + 11, y + 18, 0xFF0C0D12);
        return y + 31;
    }

    private void settingRow(DrawContext c, int x, int y, int w, String label, String value, int a) {
        c.fill(x, y, x + w, y + 48, 0xFF151720);
        c.drawTextWithShadow(textRenderer, Text.literal(label), x + 10, y + 9, 0xFF9DA1B0);
        c.drawTextWithShadow(textRenderer, Text.literal("<  " + value + "  >"), x + 10, y + 26, a);
        c.drawTextWithShadow(textRenderer, Text.literal("CLICK TO CHANGE"), x + w - 102, y + 27, 0xFF777B89);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y();
        int x = left(), y = top(), w = panelW(), a = accent();
        if (mx >= x + 7 && mx <= x + 108 && my >= y + 65 && my <= y + 177) {
            selectedTab = Math.max(0, Math.min(3, (int) ((my - y - 66) / 34)));
            return true;
        }
        if (selectedTab == 1) {
            int cx = x + 132, cw = w - 150, rowY = y + 68;
            if (mx >= cx && mx <= cx + cw && my >= rowY && my < rowY + 8 * 31) {
                int index = (int) ((my - rowY) / 31);
                switch (index) {
                    case 0 -> CeroConfig.showFps = !CeroConfig.showFps;
                    case 1 -> CeroConfig.showFrameTime = !CeroConfig.showFrameTime;
                    case 2 -> CeroConfig.showAverageFps = !CeroConfig.showAverageFps;
                    case 3 -> CeroConfig.showCps = !CeroConfig.showCps;
                    case 4 -> CeroConfig.showPing = !CeroConfig.showPing;
                    case 5 -> CeroConfig.showKeystrokes = !CeroConfig.showKeystrokes;
                    case 6 -> CeroConfig.showCoordinates = !CeroConfig.showCoordinates;
                    case 7 -> CeroConfig.showArmor = !CeroConfig.showArmor;
                }
                CeroConfig.save();
                return true;
            }
        } else if (selectedTab == 2) {
            int cx = x + 132, cw = w - 150, rowY = y + 70;
            if (mx >= cx && mx <= cx + cw && my >= rowY && my < rowY + 48) {
                CeroConfig.accentTheme = (CeroConfig.accentTheme + 1) % 4;
            } else if (mx >= cx && mx <= cx + cw && my >= rowY + 58 && my < rowY + 106) {
                CeroConfig.menuSkyTheme = (CeroConfig.menuSkyTheme + 1) % 4;
            } else if (mx >= cx && mx <= cx + cw && my >= rowY + 116 && my < rowY + 143) {
                CeroConfig.menuDecorations = !CeroConfig.menuDecorations;
            } else if (mx >= cx && mx <= cx + cw && my >= rowY + 148 && my < rowY + 175) {
                CeroConfig.animations = !CeroConfig.animations;
            } else if (mx >= cx && mx <= cx + cw && my >= rowY + 180 && my < rowY + 207) {
                CeroConfig.compactHud = !CeroConfig.compactHud;
            } else {
                return super.mouseClicked(click, doubleClick);
            }
            CeroConfig.save();
            return true;
        } else if (selectedTab == 3) {
            int cx = x + 132, cw = w - 150, rowY = y + 70;
            if (mx >= cx && mx <= cx + cw && my >= rowY && my < rowY + 27) {
                CeroConfig.reduceParticles = !CeroConfig.reduceParticles;
                CeroConfig.save();
                return true;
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
    public boolean shouldPause() { return false; }
}
