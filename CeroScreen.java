package gg.cero.client;


import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CeroScreen extends Screen {
    private static Text retro(Text text) {
        return text;
    }

    private static final String[] TABS = {"OVERVIEW", "HUD", "VISUALS", "PERFORMANCE", "VIEWMODEL", "KEYBINDS", "CROSSHAIR", "EXTRAS"};
    private long openedAt;
    private long closingAt;
    private boolean closing;
    private int selectedTab;
    private float lastRenderScale = 1f;

    public CeroScreen() { super(retro(Text.literal("RUBY Client"))); }

    private int accent() {
        return switch (CeroConfig.accentTheme) {
            case 1 -> 0xFFFF7777;
            case 2 -> 0xFFFF5555;
            case 3 -> 0xFFCC3333;
            default -> 0xFFFF3B52;
        };
    }

    private boolean compactLayout() { return width < 620 || height < 500; }
    private int railWidth() { return compactLayout() ? 104 : 158; }
    private int contentOffset() { return compactLayout() ? 122 : 184; }
    private int panelX() { return Math.max(6, (width - Math.min(820, width - 12)) / 2); }
    private int panelY() { return Math.max(8, (height - Math.min(500, height - 16)) / 2); }
    private int panelW() { return Math.min(820, width - 12); }
    private int panelH() { return Math.min(500, height - 12); }

    @Override protected void init() { openedAt = System.currentTimeMillis(); closing = false; closingAt = 0L; }

    private void rounded(DrawContext c, int x, int y, int w, int h, int color, int r) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        c.fill(x + radius, y, x + w - radius, y + h, color);
        c.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            int inset = (int)Math.ceil(radius - Math.sqrt(radius * radius - (radius - row - 0.5) * (radius - row - 0.5)));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            c.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = panelX(), y = panelY(), w = panelW(), h = panelH(), a = accent();
        long now = System.currentTimeMillis();
        float open = CeroConfig.animations && !CeroConfig.lowEndMode ? Math.min(1f, (now - openedAt) / 210f) : 1f;
        float close = closing ? Math.min(1f, (now - closingAt) / 150f) : 0f;
        float progress = closing ? 1f - close : open;
        float eased = 1f - (float)Math.pow(1f - progress, 3);
        if (closing && close >= 1f) { MinecraftClient.getInstance().setScreen(null); return; }
        c.fill(0, 0, width, height, 0xC9000000);
        c.getMatrices().pushMatrix();
        float deviceScale = Math.min(1f, Math.max(0.58f, (height - 18f) / 500f));
        float scale = deviceScale * (0.94f + 0.06f * eased);
        lastRenderScale = scale;
        c.getMatrices().translate(width / 2f, height / 2f);
        c.getMatrices().scale(scale, scale);
        c.getMatrices().translate(-width / 2f, -height / 2f);
        int lift = (int)((1f - eased) * 8f);
        // Layered crimson bloom, kept subtle so text and toggles stay crisp.
        rounded(c, x - 9, y + lift - 9, w + 18, h + 18, (a & 0x00FFFFFF) | 0x10000000, 29);
        rounded(c, x - 6, y + lift - 6, w + 12, h + 12, (a & 0x00FFFFFF) | 0x20000000, 26);
        rounded(c, x - 3, y + lift - 3, w + 6, h + 6, (a & 0x00FFFFFF) | 0x50000000, 24);
        rounded(c, x - 1, y + lift - 1, w + 2, h + 2, (a & 0x00FFFFFF) | 0xB0101118, 22);
        rounded(c, x, y + lift, w, h, 0xFF111219, 21);
        rounded(c, x + 1, y + lift + 1, railWidth(), h - 2, 0xFF210D13, 20);
        c.fill(x + railWidth(), y + lift + 8, x + railWidth() + 1, y + h + lift - 8, 0xFF4A1B25);
        rounded(c, x + 10, y + lift, w - 20, 2, a, 1);

        // Brand rail
        c.fill(x + 18, y + 19 + lift, x + 48, y + 49 + lift, 0xFF0D0E14);
        c.fill(x + 23, y + 23 + lift, x + 43, y + 28 + lift, 0xFFFFFFFF);
        c.fill(x + 20, y + 27 + lift, x + 26, y + 41 + lift, 0xFFFFFFFF);
        c.fill(x + 23, y + 40 + lift, x + 43, y + 45 + lift, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("RUBY")), x + 58, y + 22 + lift, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("CLIENT")), x + 58, y + 36 + lift, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("FABRIC  •  1.21.11")), x + 18, y + 63 + lift, 0xFF9293A4);
        c.fill(x + 18, y + 82 + lift, x + 139, y + 83 + lift, 0xFF4A1B25);

        String[] glyphs = {"⌂", "▦", "◈", "⚙", "◇", "⌨", "✣", "✦"};
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 98 + i * 36 + lift;
            boolean active = selectedTab == i;
            boolean hover = mouseX >= x + 10 && mouseX <= x + 147 && mouseY >= ty - 7 && mouseY <= ty + 29;
            if (active || hover) {
                c.fill(x + 8, ty - 9, x + 149, ty + 31, active ? 0x35FF394F : 0x18FF394F);
                c.fill(x + 10, ty - 7, x + 147, ty + 29, active ? 0xFF3A121B : 0xFF351018);
            }
            if (active) c.fill(x + 10, ty - 7, x + 13, ty + 29, a);
            c.drawTextWithShadow(textRenderer, retro(Text.literal(glyphs[i])), x + 23, ty + 4, active ? a : 0xFF858697);
            String tabLabel = compactLayout() ? new String[]{"HOME", "HUD", "VISUAL", "PERF", "VMODEL", "KEYS", "AIM", "EXTRA"}[i] : TABS[i];
            c.drawTextWithShadow(textRenderer, retro(Text.literal(tabLabel)), x + (compactLayout() ? 43 : 48), ty + 5, active ? 0xFFFFFFFF : 0xFFC2C1CE);
        }
        c.fill(x + 18, y + h - 53 + lift, x + 139, y + h - 52 + lift, 0xFF4A1B25);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("RIGHT SHIFT")), x + 18, y + h - 39 + lift, 0xFFB8B7C4);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("TOGGLE MENU")), x + 18, y + h - 25 + lift, 0xFF777887);

        int cx = x + contentOffset(), cw = w - contentOffset() - 22;
        c.drawTextWithShadow(textRenderer, retro(Text.literal(TABS[selectedTab])), cx, y + 22 + lift, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("MODULES  /  CUSTOMIZE YOUR GAME")), cx, y + 39 + lift, 0xFFAAA9B8);
        c.fill(cx, y + 61 + lift, x + w - 22, y + 62 + lift, 0xFF481722);

        if (selectedTab == 0) {
            rounded(c, cx, y + 79 + lift, cw, 98, 0xFF1D0B10, 16);
            rounded(c, cx, y + 79 + lift, 3, 98, a, 2);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("WELCOME TO RUBY")), cx + 18, y + 98 + lift, a);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("A cleaner way to play Minecraft.")), cx + 18, y + 121 + lift, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("Your modules. Your style. Your control.")), cx + 18, y + 141 + lift, 0xFFB1B0BE);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("SELECT A CATEGORY ON THE LEFT TO GET STARTED")), cx + 2, y + 202 + lift, 0xFF9292A2);
            homeCard(c, cx, y + 230 + lift, (cw - 12) / 2, 86, "HUD STUDIO", "Build a clean on-screen layout.", "01", a);
            homeCard(c, cx + (cw - 12) / 2 + 12, y + 230 + lift, (cw - 12) / 2, 86, "VISUAL LAB", "Tune colors and atmosphere.", "02", a);
            homeCard(c, cx, y + 328 + lift, (cw - 12) / 2, 86, "PERFORMANCE", "Keep visuals lightweight.", "03", a);
            homeCard(c, cx + (cw - 12) / 2 + 12, y + 328 + lift, (cw - 12) / 2, 86, "QUICK ACCESS", "Right Shift opens this menu.", "04", a);
        } else if (selectedTab == 1) {
            module(c, cx, y + 80 + lift, (cw - 12) / 2, "FPS COUNTER", "Live frames per second", CeroConfig.showFps, a);
            module(c, cx + (cw - 12) / 2 + 12, y + 80 + lift, (cw - 12) / 2, "FRAME TIME", "Frame pacing in milliseconds", CeroConfig.showFrameTime, a);
            module(c, cx, y + 137 + lift, (cw - 12) / 2, "AVERAGE FPS", "Rolling performance average", CeroConfig.showAverageFps, a);
            module(c, cx + (cw - 12) / 2 + 12, y + 137 + lift, (cw - 12) / 2, "CPS COUNTER", "Clicks per second", CeroConfig.showCps, a);
            module(c, cx, y + 194 + lift, (cw - 12) / 2, "PING DISPLAY", "Connection latency", CeroConfig.showPing, a);
            module(c, cx + (cw - 12) / 2 + 12, y + 194 + lift, (cw - 12) / 2, "KEYSTROKES", "Show movement keys", CeroConfig.showKeystrokes, a);
            module(c, cx, y + 251 + lift, (cw - 12) / 2, "COORDINATES", "Player position", CeroConfig.showCoordinates, a);
            module(c, cx + (cw - 12) / 2 + 12, y + 251 + lift, (cw - 12) / 2, "ARMOR STATUS", "Equipment durability", CeroConfig.showArmor, a);
            module(c, cx, y + 308 + lift, (cw - 12) / 2, "SPACE BAR", "Show jump input", CeroConfig.showKeySpace, a);
            module(c, cx + (cw - 12) / 2 + 12, y + 308 + lift, (cw - 12) / 2, "MOUSE BUTTONS", "Show LMB and RMB", CeroConfig.showKeyMouseButtons, a);
            rounded(c, cx, y + 371 + lift, Math.min(220, cw), 28, 0xFF4B1721, 13);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("✥  EDIT HUD LAYOUT")), cx + 12, y + 381 + lift, a);
        } else if (selectedTab == 2) {
            setting(c, cx, y + 82 + lift, cw, "ACCENT PROFILE", themeName(CeroConfig.accentTheme), "CLICK TO CYCLE COLOR", a);
            setting(c, cx, y + 143 + lift, cw, "WORLD / MENU SKY", skyName(CeroConfig.menuSkyTheme), "CLICK TO CYCLE PALETTE", a);
            setting(c, cx, y + 375 + lift, cw, "ASPECT RATIO PRESET", aspectRatioName(CeroConfig.aspectRatioMode), "CLICK TO RESIZE WINDOW", a);
            module(c, cx, y + 204 + lift, cw, "MENU PARTICLES", "Decorative stars and ambient details", CeroConfig.menuDecorations, a);
            module(c, cx, y + 261 + lift, cw, "UI ANIMATIONS", "Smooth panel transitions", CeroConfig.animations, a);
            module(c, cx, y + 318 + lift, cw, "COMPACT HUD", "Reduce widget spacing", CeroConfig.compactHud, a);
        } else if (selectedTab == 3) {
            module(c, cx, y + 80 + lift, cw, "ATOM / LOW-END MODE", "Caps view distance at 6, simulation distance at 4 and minimizes particles", CeroConfig.lowEndMode, a);
            module(c, cx, y + 132 + lift, cw, "MINIMAL PARTICLES", "Reduce particle rendering", CeroConfig.reduceParticles, a);
            module(c, cx, y + 184 + lift, cw, "CLOUDS OFF", "Disable clouds while playing", CeroConfig.disableClouds, a);
            module(c, cx, y + 236 + lift, cw, "ENTITY SHADOWS OFF", "Disable entity shadow rendering", CeroConfig.disableEntityShadows, a);
            module(c, cx, y + 288 + lift, cw, "VOICE STATUS INDICATOR", "Show whether Simple Voice Chat is installed", CeroConfig.showVoiceIndicator, a);
            module(c, cx, y + 340 + lift, cw, "FULLBRIGHT", "Maximum brightness; restores prior gamma when off", CeroConfig.fullBright, a);
        } else if (selectedTab == 4) {
            module(c, cx, y + 82 + lift, cw, "VIEWMODEL CUSTOMIZATION", "Apply first-person item position and scale", CeroConfig.viewModelEnabled, a);
            valueControl(c, cx, y + 139 + lift, cw, "HORIZONTAL", CeroConfig.viewModelX, a);
            valueControl(c, cx, y + 200 + lift, cw, "VERTICAL", CeroConfig.viewModelY, a);
            valueControl(c, cx, y + 261 + lift, cw, "DEPTH", CeroConfig.viewModelZ, a);
            valueControl(c, cx, y + 322 + lift, cw, "VIEWMODEL SIZE", CeroConfig.viewModelScale, a);
            valueControl(c, cx, y + 383 + lift, cw, "ANIMATION SPEED", CeroConfig.viewModelAnimationSpeed, a);
        } else if (selectedTab == 5) {
            rounded(c, cx, y + 82 + lift, cw, 70, 0xFF1D0B10, 14);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("FREELOOK")), cx + 15, y + 96 + lift, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("CAMERA LOOKS AROUND WITHOUT TURNING YOUR PLAYER")), cx + 15, y + 119 + lift, 0xFFB7A5AA);
            c.drawTextWithShadow(textRenderer, retro(CeroClient.freelookKey.getBoundKeyLocalizedText()), cx + cw - 72, y + 96 + lift, a);
            rounded(c, cx, y + 162 + lift, cw, 70, 0xFF211016, 14);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("ZOOM")), cx + 15, y + 176 + lift, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("HOLD TO ZOOM  •  SCROLL TO CHANGE MAGNIFICATION")), cx + 15, y + 199 + lift, 0xFFB7A5AA);
            c.drawTextWithShadow(textRenderer, retro(CeroClient.zoomKey.getBoundKeyLocalizedText()), cx + cw - 72, y + 176 + lift, a);
            rounded(c, cx, y + 242 + lift, cw, 70, 0xFF211016, 14);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("OPEN RUBY MENU")), cx + 15, y + 256 + lift, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, retro(Text.literal("CHANGE ALL CLIENT KEYS IN MINECRAFT CONTROLS")), cx + 15, y + 279 + lift, 0xFFB7A5AA);
            c.drawTextWithShadow(textRenderer, retro(CeroClient.openMenuKey.getBoundKeyLocalizedText()), cx + cw - 72, y + 256 + lift, a);
            rounded(c, cx, y + 328 + lift, Math.min(270, cw), 34, a, 15);
            c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("EDIT KEYBINDS IN CONTROLS")), cx + Math.min(270, cw) / 2, y + 340 + lift, 0xFF111219);
        } else if (selectedTab == 6) {
            module(c, cx, y + 80 + lift, cw, "CUSTOM CROSSHAIR", "Replace the vanilla crosshair", CeroConfig.customCrosshair, a);
            module(c, cx, y + 132 + lift, cw, "RED ON PLAYER", "Turn red while aiming at a player", CeroConfig.crosshairTargetColor, a);
            setting(c, cx, y + 184 + lift, cw, "CROSSHAIR STYLE", new String[]{"PLUS", "DOT", "OPEN PLUS"}[CeroConfig.crosshairStyle], "CLICK TO CHANGE", a);
            setting(c, cx, y + 241 + lift, cw, "CROSSHAIR COLOR", new String[]{"RUBY", "WHITE", "GREEN", "CYAN", "GOLD"}[CeroConfig.crosshairColor], "CLICK TO CHANGE", a);
            intControl(c, cx, y + 298 + lift, cw, "SIZE", CeroConfig.crosshairSize, a);
            intControl(c, cx, y + 355 + lift, cw, "THICKNESS", CeroConfig.crosshairThickness, a);
            intControl(c, cx, y + 412 + lift, cw, "GAP", CeroConfig.crosshairGap, a);
        } else {
            module(c, cx, y + 80 + lift, cw, "NO PARTICLES", "Reduce in-world particles to minimum", CeroConfig.noParticles, a);
            module(c, cx, y + 132 + lift, cw, "NO FOG", "Disable distance fog", CeroConfig.noFog, a);
            module(c, cx, y + 184 + lift, cw, "NO LAVA OVERLAY", "Hide the first-person lava overlay", CeroConfig.noLavaOverlay, a);
            module(c, cx, y + 236 + lift, cw, "NO WATER OVERLAY", "Hide the underwater screen overlay", CeroConfig.noWaterOverlay, a);
            module(c, cx, y + 288 + lift, cw, "REMOVE CAVE AMBIENCE", "Mute cave ambience sound events", CeroConfig.removeCaveAmbience, a);
            module(c, cx, y + 340 + lift, cw, "INVENTORY HUD", "Show your hotbar items on screen", CeroConfig.showInventoryHud, a);
            module(c, cx, y + 392 + lift, cw, "POTION HUD", "Show active effects and duration", CeroConfig.showPotionHud, a);
        }

        c.drawTextWithShadow(textRenderer, retro(Text.literal("RUBY CLIENT  •  MODULE SETTINGS")), cx, y + h - 24 + lift, 0xFF9998A8);
        rounded(c, x + w - 30, y + 10 + lift, 20, 20, 0xFF321018, 10);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("×")), x + w - 20, y + 15 + lift, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal("ESC  CLOSE")), x + w - 91, y + h - 24 + lift, 0xFFAAA9B8);
        super.render(c, mouseX, mouseY, delta);
        c.getMatrices().popMatrix();
    }

    private void homeCard(DrawContext c, int x, int y, int w, int h, String title, String sub, String number, int a) {
        rounded(c, x, y, w, h, 0xFF1B1218, 14);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(number)), x + w - 25, y + 12, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 13, y + 20, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(sub)), x + 13, y + 43, 0xFFAAA9B7);
        c.fill(x + 13, y + h - 12, x + 43, y + h - 10, a);
    }

    private void module(DrawContext c, int x, int y, int w, String title, String sub, boolean enabled, int a) {
        rounded(c, x, y, w, 49, 0xFF1B1218, 13);
        rounded(c, x + 1, y + 1, w - 2, 47, 0xFF171116, 12);
        c.fill(x + 10, y + 9, x + 12, y + 40, enabled ? a : 0xFF59303A);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 19, y + 9, 0xFFF7F1F3);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(sub)), x + 19, y + 27, 0xFFB7A7AC);
        int sx = x + w - 43;
        rounded(c, sx, y + 16, 30, 16, enabled ? 0xFF9C2B3A : 0xFF493039, 8);
        rounded(c, enabled ? sx + 16 : sx + 2, y + 18, 12, 12, 0xFFF7EDEF, 6);
    }

    private void setting(DrawContext c, int x, int y, int w, String title, String value, String hint, int a) {
        rounded(c, x, y, w, 52, 0xFF1B1218, 12);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 13, y + 8, 0xFFB4B2C0);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(value)), x + 13, y + 27, a);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(hint)), x + w - 150, y + 29, 0xFF82818F);
    }

    private void valueControl(DrawContext c, int x, int y, int w, String title, float value, int a) {
        rounded(c, x, y, w, 52, 0xFF1D0B10, 12);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 13, y + 8, 0xFFB4B2C0);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(String.format(java.util.Locale.ROOT, "%.2f", value))), x + 13, y + 27, a);
        int bx = x + w - 82;
        rounded(c, bx, y + 10, 30, 30, 0xFF321018, 9);
        rounded(c, bx + 38, y + 10, 30, 30, 0xFF5A202B, 9);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("-")), bx + 15, y + 19, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("+")), bx + 53, y + 19, 0xFFFFFFFF);
    }

    private void intControl(DrawContext c, int x, int y, int w, String title, int value, int a) {
        rounded(c, x, y, w, 52, 0xFF1D0B10, 12);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(title)), x + 13, y + 8, 0xFFB4B2C0);
        c.drawTextWithShadow(textRenderer, retro(Text.literal(Integer.toString(value))), x + 13, y + 27, a);
        int bx = x + w - 82;
        rounded(c, bx, y + 10, 30, 30, 0xFF321018, 9);
        rounded(c, bx + 38, y + 10, 30, 30, 0xFF5A202B, 9);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("-")), bx + 15, y + 19, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, retro(Text.literal("+")), bx + 53, y + 19, 0xFFFFFFFF);
    }

    private String themeName(int id) {
        return switch (id) { case 1 -> "CRIMSON"; case 2 -> "ROSE"; case 3 -> "CHERRY"; default -> "RUBY RED"; };
    }
    private String skyName(int id) {
        return switch (id) { case 1 -> "MIDNIGHT"; case 2 -> "AURORA"; case 3 -> "SUNSET"; default -> "OBSIDIAN"; };
    }
    private String aspectRatioName(int id) {
        return switch (id) { case 1 -> "16:9"; case 2 -> "16:10"; case 3 -> "4:3"; case 4 -> "21:9"; default -> "OFF"; };
    }
    private static boolean supportsDesktopWindowResizing() {
        String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        String runtime = System.getProperty("java.runtime.name", "").toLowerCase(java.util.Locale.ROOT);
        String vm = System.getProperty("java.vm.name", "").toLowerCase(java.util.Locale.ROOT);

        // GLFW window resizing is desktop-only. Amethyst/iOS and Android use
        // their own surface management and may not implement these GLFW calls.
        if (os.contains("ios") || os.contains("iphone") || runtime.contains("android")
                || vm.contains("dalvik") || vm.contains("art")) return false;
        if (!(os.contains("windows") || os.contains("mac") || os.contains("linux"))) return false;

        // Some mobile launchers report iOS as "Mac OS X" and ship a reduced
        // GLFW shim. Check the actual runtime API before invoking desktop-only
        // window management methods, otherwise the client crashes with
        // NoSuchMethodError during its first tick.
        try {
            GLFW.class.getMethod("glfwSetWindowAspectRatio", long.class, int.class, int.class);
            GLFW.class.getMethod("glfwSetWindowSize", long.class, int.class, int.class);
            return true;
        } catch (NoSuchMethodException | LinkageError unavailable) {
            return false;
        }
    }

    static void applyAspectRatioPreset() {
        if (!supportsDesktopWindowResizing()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        long handle = mc.getWindow().getHandle();
        if (handle == 0L) return;
        if (CeroConfig.aspectRatioMode == 0) {
            GLFW.glfwSetWindowAspectRatio(handle, GLFW.GLFW_DONT_CARE, GLFW.GLFW_DONT_CARE);
            return;
        }
        int numerator = switch (CeroConfig.aspectRatioMode) {
            case 1 -> 16;
            case 2 -> 16;
            case 3 -> 4;
            case 4 -> 21;
            default -> 0;
        };
        int denominator = switch (CeroConfig.aspectRatioMode) {
            case 1 -> 9;
            case 2 -> 10;
            case 3 -> 3;
            case 4 -> 9;
            default -> 0;
        };
        if (numerator <= 0 || denominator <= 0) return;

        int windowWidth = mc.getWindow().getWidth();
        int windowHeight = mc.getWindow().getHeight();
        if (windowWidth <= 0 || windowHeight <= 0) return;

        // Set the constraint first, then resize using the current logical window
        // width. Keep the user's width and calculate the matching height.
        GLFW.glfwSetWindowAspectRatio(handle, numerator, denominator);
        int targetHeight = Math.max(360, Math.round(windowWidth * (float) denominator / numerator));
        GLFW.glfwSetWindowSize(handle, windowWidth, targetHeight);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        CeroUiFeedback.playClick();
        double mx = width / 2.0 + (click.x() - width / 2.0) / Math.max(0.01f, lastRenderScale);
        double my = height / 2.0 + (click.y() - height / 2.0) / Math.max(0.01f, lastRenderScale);
        int x = panelX(), y = panelY(), w = panelW();
        if (mx >= x + w - 34 && mx <= x + w - 7 && my >= y + 7 && my <= y + 36) { close(); return true; }
        if (mx >= x + 10 && mx <= x + railWidth() - 11 && my >= y + 91 && my <= y + 91 + TABS.length * 36) {
            selectedTab = Math.max(0, Math.min(7, (int) ((my - y - 91) / 36)));
            return true;
        }
        int cx = x + contentOffset(), cw = w - contentOffset() - 22;
        if (selectedTab == 5 && mx >= cx && mx <= cx + Math.min(270, cw) && my >= y + 328 && my <= y + 362) {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.setScreen(new OptionsScreen(this, mc.options));
            return true;
        }
        if (selectedTab == 1 && mx >= cx && mx <= cx + cw && my >= y + 371 && my <= y + 403) {
            MinecraftClient.getInstance().setScreen(new CeroHudEditorScreen());
            return true;
        }
        if (selectedTab == 1 && mx >= cx && mx <= cx + cw) {
            int row = (int) ((my - (y + 80)) / 57);
            if (row >= 0 && row < 5) {
                boolean right = mx >= cx + (cw / 2);
                int index = row * 2 + (right ? 1 : 0);
                switch (index) {
                    case 0 -> CeroConfig.showFps = !CeroConfig.showFps;
                    case 1 -> CeroConfig.showFrameTime = !CeroConfig.showFrameTime;
                    case 2 -> CeroConfig.showAverageFps = !CeroConfig.showAverageFps;
                    case 3 -> CeroConfig.showCps = !CeroConfig.showCps;
                    case 4 -> CeroConfig.showPing = !CeroConfig.showPing;
                    case 5 -> CeroConfig.showKeystrokes = !CeroConfig.showKeystrokes;
                    case 6 -> CeroConfig.showCoordinates = !CeroConfig.showCoordinates;
                    case 7 -> CeroConfig.showArmor = !CeroConfig.showArmor;
                    case 8 -> CeroConfig.showKeySpace = !CeroConfig.showKeySpace;
                    case 9 -> CeroConfig.showKeyMouseButtons = !CeroConfig.showKeyMouseButtons;
                }
                CeroConfig.save(); return true;
            }
        } else if (selectedTab == 2 && mx >= cx && mx <= cx + cw) {
            if (my >= y + 82 && my < y + 134) CeroConfig.accentTheme = (CeroConfig.accentTheme + 1) % 4;
            else if (my >= y + 143 && my < y + 195) CeroConfig.menuSkyTheme = (CeroConfig.menuSkyTheme + 1) % 4;
            else if (my >= y + 375 && my < y + 427) {
                CeroConfig.aspectRatioMode = (CeroConfig.aspectRatioMode + 1) % 5;
                CeroConfig.save();
                applyAspectRatioPreset();
                return true;
            }
            else if (my >= y + 204 && my < y + 253) CeroConfig.menuDecorations = !CeroConfig.menuDecorations;
            else if (my >= y + 261 && my < y + 310) CeroConfig.animations = !CeroConfig.animations;
            else if (my >= y + 318 && my < y + 367) CeroConfig.compactHud = !CeroConfig.compactHud;
            else return super.mouseClicked(click, doubleClick);
            CeroConfig.save(); return true;
        } else if (selectedTab == 3 && mx >= cx && mx <= cx + cw) {
            if (my >= y + 80 && my < y + 128) CeroConfig.lowEndMode = !CeroConfig.lowEndMode;
            else if (my >= y + 132 && my < y + 180) CeroConfig.reduceParticles = !CeroConfig.reduceParticles;
            else if (my >= y + 184 && my < y + 232) CeroConfig.disableClouds = !CeroConfig.disableClouds;
            else if (my >= y + 236 && my < y + 284) CeroConfig.disableEntityShadows = !CeroConfig.disableEntityShadows;
            else if (my >= y + 288 && my < y + 336) CeroConfig.showVoiceIndicator = !CeroConfig.showVoiceIndicator;
            else if (my >= y + 340 && my < y + 388) CeroConfig.fullBright = !CeroConfig.fullBright;
            else return super.mouseClicked(click, doubleClick);
            CeroConfig.save(); return true;
        } else if (selectedTab == 4 && mx >= cx && mx <= cx + cw) {
            if (my >= y + 82 && my < y + 131) CeroConfig.viewModelEnabled = !CeroConfig.viewModelEnabled;
            else if (my >= y + 139 && my < y + 191) CeroConfig.viewModelX = adjustValue(CeroConfig.viewModelX, mx, cx + cw - 82, -1.5f, 1.5f, 0.05f);
            else if (my >= y + 200 && my < y + 252) CeroConfig.viewModelY = adjustValue(CeroConfig.viewModelY, mx, cx + cw - 82, -1.5f, 1.5f, 0.05f);
            else if (my >= y + 261 && my < y + 313) CeroConfig.viewModelZ = adjustValue(CeroConfig.viewModelZ, mx, cx + cw - 82, -1.5f, 1.5f, 0.05f);
            else if (my >= y + 322 && my < y + 374) CeroConfig.viewModelScale = adjustValue(CeroConfig.viewModelScale, mx, cx + cw - 82, 0.5f, 1.5f, 0.05f);
            else if (my >= y + 383 && my < y + 435) CeroConfig.viewModelAnimationSpeed = adjustValue(CeroConfig.viewModelAnimationSpeed, mx, cx + cw - 82, 0.25f, 3.0f, 0.25f);
            else return super.mouseClicked(click, doubleClick);
            CeroConfig.save(); return true;
        } else if (selectedTab == 6 && mx >= cx && mx <= cx + cw) {
            if (my >= y + 80 && my < y + 128) CeroConfig.customCrosshair = !CeroConfig.customCrosshair;
            else if (my >= y + 132 && my < y + 180) CeroConfig.crosshairTargetColor = !CeroConfig.crosshairTargetColor;
            else if (my >= y + 184 && my < y + 236) CeroConfig.crosshairStyle = (CeroConfig.crosshairStyle + 1) % 3;
            else if (my >= y + 241 && my < y + 293) CeroConfig.crosshairColor = (CeroConfig.crosshairColor + 1) % 5;
            else if (my >= y + 298 && my < y + 350) CeroConfig.crosshairSize = adjustInt(CeroConfig.crosshairSize, mx, cx + cw - 82, 2, 14);
            else if (my >= y + 355 && my < y + 407) CeroConfig.crosshairThickness = adjustInt(CeroConfig.crosshairThickness, mx, cx + cw - 82, 1, 5);
            else if (my >= y + 412 && my < y + 464) CeroConfig.crosshairGap = adjustInt(CeroConfig.crosshairGap, mx, cx + cw - 82, 0, 8);
            else return super.mouseClicked(click, doubleClick);
            CeroConfig.save(); return true;
        } else if (selectedTab == 7 && mx >= cx && mx <= cx + cw) {
            if (my >= y + 80 && my < y + 128) CeroConfig.noParticles = !CeroConfig.noParticles;
            else if (my >= y + 132 && my < y + 180) CeroConfig.noFog = !CeroConfig.noFog;
            else if (my >= y + 184 && my < y + 232) CeroConfig.noLavaOverlay = !CeroConfig.noLavaOverlay;
            else if (my >= y + 236 && my < y + 284) CeroConfig.noWaterOverlay = !CeroConfig.noWaterOverlay;
            else if (my >= y + 288 && my < y + 336) CeroConfig.removeCaveAmbience = !CeroConfig.removeCaveAmbience;
            else if (my >= y + 340 && my < y + 388) CeroConfig.showInventoryHud = !CeroConfig.showInventoryHud;
            else if (my >= y + 392 && my < y + 440) CeroConfig.showPotionHud = !CeroConfig.showPotionHud;
            else return super.mouseClicked(click, doubleClick);
            CeroConfig.save(); return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    private int adjustInt(int value, double mouseX, int buttonX, int min, int max) {
        return Math.max(min, Math.min(max, value + (mouseX < buttonX + 34 ? -1 : 1)));
    }

    private float adjustValue(float value, double mouseX, int buttonX, float min, float max, float step) {
        float next = mouseX < buttonX + 34 ? value - step : value + step;
        return Math.max(min, Math.min(max, Math.round(next * 100f) / 100f));
    }

    @Override public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE || input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }
    @Override public void close() {
        if (!closing) { closing = true; closingAt = System.currentTimeMillis(); }
        CeroConfig.save();
    }
    @Override public boolean shouldPause() { return false; }
}
